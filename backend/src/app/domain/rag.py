from dataclasses import dataclass
from typing import Protocol


@dataclass(frozen=True, slots=True)
class CultivationChunk:
    """Single retrieved chunk from the Serakarsa cultivation SOP knowledge base."""

    content: str
    crop: str
    source: str
    section: str
    score: float | None = None


class CultivationRetriever(Protocol):
    """Storage-agnostic contract for searching cultivation SOP documents.

    Decouples Sera tools and agent orchestration from the underlying vector store
    so local FAISS can later be swapped for PostgreSQL `pgvector` without touching
    agent or tool logic.
    """

    async def search(
        self,
        query: str,
        *,
        crop: str | None = None,
        top_k: int | None = None,
    ) -> list[CultivationChunk]: ...

    def available_crops(self) -> list[str]: ...
