#!/usr/bin/env python3
"""Build the local FAISS cultivation SOP index from `backend/knowledge/*.md`."""

import argparse
import asyncio
import sys
from pathlib import Path

# Allow running directly via `python scripts/build_rag_index.py`
_PROJECT_ROOT = Path(__file__).resolve().parents[1]
_SRC_DIR = _PROJECT_ROOT / "src"
if str(_SRC_DIR) not in sys.path:
    sys.path.insert(0, str(_SRC_DIR))

from app.config import get_settings  # noqa: E402
from app.services.rag import (  # noqa: E402
    FaissCultivationRetriever,
    build_faiss_index,
    build_rag_embeddings,
    resolve_project_path,
)


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Bangun indeks FAISS lokal dari panduan budidaya di backend/knowledge/.",
    )
    parser.add_argument(
        "--knowledge-dir",
        default=None,
        help="Direktori sumber dokumen Markdown (default dari RAG_KNOWLEDGE_DIR / 'knowledge').",
    )
    parser.add_argument(
        "--index-dir",
        default=None,
        help="Direktori tujuan indeks FAISS (default dari RAG_INDEX_DIR / 'rag_index').",
    )
    parser.add_argument(
        "--test-query",
        default=None,
        help="Opsional: jalankan kueri uji singkat setelah build selesai.",
    )
    parser.add_argument(
        "--crop",
        default=None,
        help="Opsional: filter komoditas untuk --test-query (mis. cabai, bayam, melon).",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    settings = get_settings()

    knowledge_dir = resolve_project_path(args.knowledge_dir or settings.rag_knowledge_dir)
    index_dir = resolve_project_path(args.index_dir or settings.rag_index_dir)

    print(f"[RAG] Memuat model embedding ({settings.rag_embedding_provider})...")
    embeddings = build_rag_embeddings(settings)

    model_name = (
        settings.rag_embedding_model
        if settings.rag_embedding_provider == "openai"
        else settings.rag_fastembed_model
    )

    print(f"[RAG] Membaca dokumen dari: {knowledge_dir}")
    manifest = build_faiss_index(
        knowledge_dir,
        index_dir,
        embeddings=embeddings,
        chunk_size=settings.rag_chunk_size,
        chunk_overlap=settings.rag_chunk_overlap,
        embedding_provider=settings.rag_embedding_provider,
        embedding_model=model_name,
    )
    print(
        f"[RAG] Indeks FAISS berhasil dibangun di {index_dir}\n"
        f"      Komoditas : {', '.join(manifest['crops'])}\n"
        f"      Total chunk: {manifest['chunk_count']}\n"
        f"      Model     : {manifest['embedding_provider']} ({manifest['embedding_model']})"
    )

    if args.test_query:
        retriever = FaissCultivationRetriever.from_local(
            index_dir,
            embeddings=embeddings,
            default_top_k=settings.rag_top_k,
        )
        results = asyncio.run(retriever.search(args.test_query, crop=args.crop, top_k=3))
        print(f"\n[RAG] Hasil uji query '{args.test_query}' (crop={args.crop or 'semua'}):")
        for idx, chunk in enumerate(results, start=1):
            preview = chunk.content.replace("\n", " ")[:180]
            print(
                f"  {idx}. [{chunk.source} | {chunk.section}] "
                f"(crop={chunk.crop}, score={chunk.score:.4f})\n     {preview}..."
            )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
