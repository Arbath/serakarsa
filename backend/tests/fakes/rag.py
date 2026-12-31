import hashlib
import math
import re

from langchain_core.embeddings import Embeddings

from app.domain.rag import CultivationChunk


class DeterministicHashEmbeddings(Embeddings):
    """Zero-dependency deterministic bag-of-words hash embeddings for fast FAISS tests."""

    def __init__(self, *, dim: int = 64) -> None:
        self._dim = dim

    def _embed(self, text: str) -> list[float]:
        vec = [0.0] * self._dim
        tokens = re.findall(r"[a-z0-9]+", text.lower())
        for token in tokens:
            digest = hashlib.sha256(token.encode("utf-8")).digest()
            idx = int.from_bytes(digest[:2], "big") % self._dim
            sign = 1.0 if digest[2] % 2 == 0 else -1.0
            vec[idx] += sign
        norm = math.sqrt(sum(v * v for v in vec)) or 1.0
        return [v / norm for v in vec]

    def embed_documents(self, texts: list[str]) -> list[list[float]]:
        return [self._embed(text) for text in texts]

    def embed_query(self, text: str) -> list[float]:
        return self._embed(text)


class FakeCultivationRetriever:
    """In-memory fake implementing `CultivationRetriever` for Sera agent tests."""

    def __init__(self, chunks: list[CultivationChunk] | None = None) -> None:
        self._chunks = chunks or [
            CultivationChunk(
                content=(
                    "Fase generatif cabai: suhu 24-29 C, kelembapan tanah pemicu irigasi < 50%."
                ),
                crop="cabai",
                source="cabai.md",
                section="Ambang Batas Sensor per Fase Tanam > Fase Generatif",
                score=0.12,
            ),
            CultivationChunk(
                content="Fase pematangan melon: kelembapan tanah 45-60%, pemicu pompa < 42%.",
                crop="melon",
                source="melon.md",
                section="Ambang Batas Sensor per Fase Tanam > Fase Pematangan",
                score=0.15,
            ),
            CultivationChunk(
                content=(
                    "Bayam fase vegetatif: suhu 22-28 C, "
                    "kelembapan tanah 65-80%, pompa 120-180 detik."
                ),
                crop="bayam",
                source="bayam.md",
                section="Aturan Rekomendasi Aksi Aktuator Relay > Pompa Irigasi",
                score=0.18,
            ),
        ]

    def available_crops(self) -> list[str]:
        return sorted({chunk.crop for chunk in self._chunks})

    async def search(
        self,
        query: str,
        *,
        crop: str | None = None,
        top_k: int | None = None,
    ) -> list[CultivationChunk]:
        q_tokens = set(re.findall(r"[a-z0-9]+", query.lower()))
        candidates = self._chunks
        if crop:
            norm_crop = crop.strip().lower()
            candidates = [c for c in candidates if c.crop == norm_crop]

        def _overlap(chunk: CultivationChunk) -> int:
            c_tokens = set(re.findall(r"[a-z0-9]+", (chunk.content + " " + chunk.section).lower()))
            return len(q_tokens & c_tokens)

        ranked = sorted(candidates, key=_overlap, reverse=True)
        limit = top_k or 4
        return ranked[:limit]
