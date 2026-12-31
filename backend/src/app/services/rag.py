import asyncio
import json
import logging
from pathlib import Path
from typing import Any

from langchain_community.vectorstores import FAISS
from langchain_core.documents import Document
from langchain_core.embeddings import Embeddings
from langchain_openai import OpenAIEmbeddings
from langchain_text_splitters import (
    MarkdownHeaderTextSplitter,
    RecursiveCharacterTextSplitter,
)
from pydantic import SecretStr

from app.config import Settings
from app.domain.rag import CultivationChunk
from app.utils.response import utc_timestamp

logger = logging.getLogger(__name__)

_HEADERS_TO_SPLIT_ON: list[tuple[str, str]] = [
    ("#", "h1"),
    ("##", "h2"),
    ("###", "h3"),
]
_MANIFEST_FILENAME = "index_manifest.json"


class FastEmbedEmbeddings(Embeddings):
    """Lightweight ONNX-based LangChain Embeddings adapter powered by `fastembed` (no PyTorch)."""

    def __init__(
        self,
        *,
        model_name: str,
        cache_dir: str | None = None,
        threads: int = 2,
    ) -> None:
        from fastembed import TextEmbedding

        self._model_name = model_name
        kwargs: dict[str, Any] = {"model_name": model_name, "threads": threads}
        if cache_dir:
            kwargs["cache_dir"] = cache_dir
        self._model = TextEmbedding(**kwargs)

    def embed_documents(self, texts: list[str]) -> list[list[float]]:
        if not texts:
            return []
        return [[float(x) for x in vec.tolist()] for vec in self._model.embed(texts)]

    def embed_query(self, text: str) -> list[float]:
        vectors = list(self._model.query_embed(text))
        return [float(x) for x in vectors[0].tolist()]


def build_rag_embeddings(settings: Settings) -> Embeddings:
    """Build the configured lightweight embedding model (local ONNX FastEmbed or API)."""
    if settings.rag_embedding_provider == "openai":
        api_key = settings.rag_embedding_api_key.strip() or settings.deepseek_api_key.strip()
        if not api_key:
            raise RuntimeError(
                "RAG_EMBEDDING_API_KEY is required when RAG_EMBEDDING_PROVIDER=openai"
            )
        kwargs: dict[str, Any] = {
            "model": settings.rag_embedding_model,
            "api_key": SecretStr(api_key),
            "check_embedding_ctx_length": False,
        }
        base_url = settings.rag_embedding_base_url.strip() or settings.deepseek_base_url.strip()
        if base_url:
            kwargs["base_url"] = base_url
        return OpenAIEmbeddings(**kwargs)

    cache_dir = settings.rag_fastembed_cache_dir.strip() or None
    return FastEmbedEmbeddings(
        model_name=settings.rag_fastembed_model,
        cache_dir=cache_dir,
    )


def resolve_project_path(raw_path: str) -> Path:
    """Resolve a configured relative path against cwd or the backend project root."""
    candidate = Path(raw_path)
    if candidate.is_absolute():
        return candidate
    cwd_path = Path.cwd() / candidate
    if cwd_path.exists():
        return cwd_path
    project_root = Path(__file__).resolve().parents[3]
    root_path = project_root / candidate
    if root_path.exists():
        return root_path
    return cwd_path


def load_and_split_knowledge_documents(
    knowledge_dir: Path,
    *,
    chunk_size: int = 750,
    chunk_overlap: int = 120,
) -> list[Document]:
    """Read `*.md` SOP files and split via MarkdownHeader + RecursiveCharacter splitters."""
    if not knowledge_dir.is_dir():
        raise FileNotFoundError(f"Knowledge directory not found: {knowledge_dir}")

    md_files = sorted(knowledge_dir.glob("*.md"))
    if not md_files:
        raise FileNotFoundError(f"No Markdown (*.md) files found in {knowledge_dir}")

    header_splitter = MarkdownHeaderTextSplitter(
        headers_to_split_on=_HEADERS_TO_SPLIT_ON,
        strip_headers=False,
    )
    text_splitter = RecursiveCharacterTextSplitter(
        chunk_size=chunk_size,
        chunk_overlap=chunk_overlap,
        separators=["\n\n", "\n", ". ", " ", ""],
    )

    chunks: list[Document] = []
    for md_path in md_files:
        raw_text = md_path.read_text(encoding="utf-8").strip()
        if not raw_text:
            continue

        crop_name = md_path.stem.strip().lower()
        header_docs = header_splitter.split_text(raw_text)
        split_docs = text_splitter.split_documents(header_docs)

        for idx, doc in enumerate(split_docs):
            h1 = str(doc.metadata.get("h1") or "").strip()
            h2 = str(doc.metadata.get("h2") or "").strip()
            h3 = str(doc.metadata.get("h3") or "").strip()
            section_parts = [part for part in (h2, h3) if part]
            section = " > ".join(section_parts) if section_parts else (h1 or crop_name)

            chunks.append(
                Document(
                    page_content=doc.page_content.strip(),
                    metadata={
                        "crop": crop_name,
                        "source": md_path.name,
                        "section": section,
                        "title": h1 or crop_name,
                        "chunk_index": idx,
                    },
                )
            )
    return chunks


def build_faiss_index(
    knowledge_dir: Path,
    index_dir: Path,
    *,
    embeddings: Embeddings,
    chunk_size: int = 750,
    chunk_overlap: int = 120,
    embedding_provider: str = "fastembed",
    embedding_model: str = "",
) -> dict[str, Any]:
    """Ingest Markdown guides into a local FAISS index directory and write a manifest."""
    docs = load_and_split_knowledge_documents(
        knowledge_dir,
        chunk_size=chunk_size,
        chunk_overlap=chunk_overlap,
    )
    vectorstore = FAISS.from_documents(docs, embeddings)
    index_dir.mkdir(parents=True, exist_ok=True)
    vectorstore.save_local(str(index_dir))

    crops = sorted({str(doc.metadata["crop"]) for doc in docs})
    manifest = {
        "crops": crops,
        "chunk_count": len(docs),
        "sources": sorted({str(doc.metadata["source"]) for doc in docs}),
        "embedding_provider": embedding_provider,
        "embedding_model": embedding_model,
        "chunk_size": chunk_size,
        "chunk_overlap": chunk_overlap,
        "built_at": utc_timestamp(),
    }
    (index_dir / _MANIFEST_FILENAME).write_text(
        json.dumps(manifest, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    return manifest


class FaissCultivationRetriever:
    """Local FAISS adapter implementing `CultivationRetriever`."""

    def __init__(
        self,
        *,
        vectorstore: FAISS,
        crops: list[str],
        default_top_k: int = 4,
    ) -> None:
        self._vectorstore = vectorstore
        self._crops = sorted({crop.lower() for crop in crops if crop})
        self._default_top_k = max(1, default_top_k)

    @classmethod
    def from_local(
        cls,
        index_dir: Path,
        *,
        embeddings: Embeddings,
        default_top_k: int = 4,
    ) -> "FaissCultivationRetriever":
        """Load an existing FAISS index directory into memory."""
        vectorstore = FAISS.load_local(
            str(index_dir),
            embeddings,
            allow_dangerous_deserialization=True,
        )
        crops = cls._extract_crops(index_dir, vectorstore)
        return cls(vectorstore=vectorstore, crops=crops, default_top_k=default_top_k)

    @classmethod
    def load_or_build(
        cls,
        settings: Settings,
        *,
        embeddings: Embeddings | None = None,
    ) -> "FaissCultivationRetriever":
        """Load the FAISS index once at startup, building it automatically if missing."""
        resolved_embeddings = embeddings or build_rag_embeddings(settings)
        index_dir = resolve_project_path(settings.rag_index_dir)
        faiss_file = index_dir / "index.faiss"
        expected_model = (
            settings.rag_embedding_model
            if settings.rag_embedding_provider == "openai"
            else settings.rag_fastembed_model
        )

        needs_build = not faiss_file.is_file()
        if not needs_build and embeddings is None:
            manifest_path = index_dir / _MANIFEST_FILENAME
            if manifest_path.is_file():
                try:
                    existing_manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
                    if (
                        existing_manifest.get("embedding_provider")
                        != settings.rag_embedding_provider
                        or existing_manifest.get("embedding_model") != expected_model
                    ):
                        logger.info(
                            "FAISS manifest (%s/%s) differs from config (%s/%s); rebuilding...",
                            existing_manifest.get("embedding_provider"),
                            existing_manifest.get("embedding_model"),
                            settings.rag_embedding_provider,
                            expected_model,
                        )
                        needs_build = True
                except (ValueError, OSError):
                    needs_build = True

        if needs_build:
            knowledge_dir = resolve_project_path(settings.rag_knowledge_dir)
            logger.info(
                "Building FAISS RAG index at %s from %s...",
                index_dir,
                knowledge_dir,
            )
            manifest = build_faiss_index(
                knowledge_dir,
                index_dir,
                embeddings=resolved_embeddings,
                chunk_size=settings.rag_chunk_size,
                chunk_overlap=settings.rag_chunk_overlap,
                embedding_provider=settings.rag_embedding_provider,
                embedding_model=expected_model,
            )
            logger.info(
                "Built FAISS RAG index (%d chunks, crops=%s)",
                manifest["chunk_count"],
                manifest["crops"],
            )

        retriever = cls.from_local(
            index_dir,
            embeddings=resolved_embeddings,
            default_top_k=settings.rag_top_k,
        )
        logger.info(
            "Loaded local FAISS RAG index from %s (crops=%s)",
            index_dir,
            retriever.available_crops(),
        )
        return retriever

    @staticmethod
    def _extract_crops(index_dir: Path, vectorstore: FAISS) -> list[str]:
        manifest_path = index_dir / _MANIFEST_FILENAME
        if manifest_path.is_file():
            try:
                data = json.loads(manifest_path.read_text(encoding="utf-8"))
                crops = data.get("crops")
                if isinstance(crops, list):
                    return [str(c).lower() for c in crops]
            except (ValueError, OSError):
                logger.warning("Could not read RAG manifest at %s", manifest_path)

        docstore_dict = getattr(vectorstore.docstore, "_dict", {})
        found = {
            str(doc.metadata.get("crop", "")).lower()
            for doc in docstore_dict.values()
            if isinstance(doc, Document) and doc.metadata.get("crop")
        }
        return sorted(found)

    def available_crops(self) -> list[str]:
        return list(self._crops)

    def _normalize_crop(self, crop: str | None) -> str | None:
        if not crop:
            return None
        cleaned = crop.strip().lower()
        if not cleaned:
            return None
        if cleaned in self._crops:
            return cleaned
        for known in self._crops:
            if known in cleaned or cleaned in known:
                return known
        return cleaned

    def _search_sync(
        self,
        query: str,
        *,
        crop: str | None,
        top_k: int,
    ) -> list[CultivationChunk]:
        normalized_crop = self._normalize_crop(crop)
        search_kwargs: dict[str, Any] = {"k": top_k}
        if normalized_crop is not None:
            search_kwargs["filter"] = {"crop": normalized_crop}
            search_kwargs["fetch_k"] = max(top_k * 6, 24)

        results = self._vectorstore.similarity_search_with_score(query, **search_kwargs)
        chunks: list[CultivationChunk] = []
        for doc, raw_score in results:
            chunks.append(
                CultivationChunk(
                    content=doc.page_content,
                    crop=str(doc.metadata.get("crop", "unknown")),
                    source=str(doc.metadata.get("source", "unknown")),
                    section=str(doc.metadata.get("section", "Umum")),
                    score=float(raw_score),
                )
            )
        return chunks

    async def search(
        self,
        query: str,
        *,
        crop: str | None = None,
        top_k: int | None = None,
    ) -> list[CultivationChunk]:
        k = max(1, top_k if top_k is not None else self._default_top_k)
        return await asyncio.to_thread(self._search_sync, query, crop=crop, top_k=k)
