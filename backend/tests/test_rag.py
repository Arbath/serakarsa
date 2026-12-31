from datetime import datetime
from pathlib import Path
from zoneinfo import ZoneInfo

from app.config import Settings
from app.domain.entities import UserRecord
from app.models.auth import AuthenticatedUser
from app.services.agent_prompts import build_sera_system_prompt
from app.services.agent_tools import (
    AgentServicesScopeFactory,
    NativeAgentActionExecutor,
    build_sera_tools,
)
from app.services.rag import (
    FaissCultivationRetriever,
    build_faiss_index,
    load_and_split_knowledge_documents,
)
from tests.fakes.agent import FakePendingApprovalStore
from tests.fakes.rag import DeterministicHashEmbeddings, FakeCultivationRetriever

_BACKEND_ROOT = Path(__file__).resolve().parent.parent
_KNOWLEDGE_DIR = _BACKEND_ROOT / "knowledge"


def test_knowledge_markdown_guides_exist_and_have_required_sections() -> None:
    expected_files = ("cabai.md", "bayam.md", "melon.md")
    for filename in expected_files:
        path = _KNOWLEDGE_DIR / filename
        assert path.is_file(), f"Missing SOP file: {filename}"
        content = path.read_text(encoding="utf-8")
        assert "## Profil Komoditas & Lingkungan Greenhouse" in content
        assert "## Ambang Batas Sensor per Fase Tanam" in content
        assert "## Aturan Rekomendasi Aksi Aktuator Relay" in content
        assert "## Penanganan Anomali Umum" in content


def test_load_and_split_knowledge_documents_preserves_metadata() -> None:
    docs = load_and_split_knowledge_documents(_KNOWLEDGE_DIR, chunk_size=750, chunk_overlap=120)
    assert len(docs) >= 12
    crops = {doc.metadata["crop"] for doc in docs}
    assert crops == {"bayam", "cabai", "melon"}
    for doc in docs:
        assert doc.metadata["source"].endswith(".md")
        assert doc.metadata["section"]
        assert doc.page_content.strip()


async def test_faiss_build_load_and_crop_filtered_search(tmp_path: Path) -> None:
    embeddings = DeterministicHashEmbeddings()
    index_dir = tmp_path / "rag_index"

    manifest = build_faiss_index(
        _KNOWLEDGE_DIR,
        index_dir,
        embeddings=embeddings,
        embedding_provider="test-hash",
        embedding_model="deterministic-64",
    )
    assert set(manifest["crops"]) == {"bayam", "cabai", "melon"}
    assert (index_dir / "index.faiss").is_file()
    assert (index_dir / "index.pkl").is_file()
    assert (index_dir / "index_manifest.json").is_file()

    retriever = FaissCultivationRetriever.from_local(
        index_dir, embeddings=embeddings, default_top_k=3
    )
    assert retriever.available_crops() == ["bayam", "cabai", "melon"]

    # Filtered search for cabai only returns cabai chunks
    cabai_results = await retriever.search("suhu udara fase generatif cabai", crop="cabai")
    assert cabai_results
    assert all(chunk.crop == "cabai" for chunk in cabai_results)
    assert all(chunk.source == "cabai.md" for chunk in cabai_results)

    # Alias normalization ("melon premium" -> "melon")
    melon_results = await retriever.search("pematangan brix pompa irigasi", crop="melon premium")
    assert melon_results
    assert all(chunk.crop == "melon" for chunk in melon_results)


async def test_load_or_build_automatically_creates_missing_index(tmp_path: Path) -> None:
    index_dir = tmp_path / "auto_index"
    settings = Settings(
        rag_enabled=True,
        rag_knowledge_dir=str(_KNOWLEDGE_DIR),
        rag_index_dir=str(index_dir),
    )
    retriever = FaissCultivationRetriever.load_or_build(
        settings,
        embeddings=DeterministicHashEmbeddings(),
    )
    assert (index_dir / "index.faiss").is_file()
    results = await retriever.search("bayam layu kekeringan media", crop="bayam", top_k=2)
    assert len(results) >= 1
    assert all(r.crop == "bayam" for r in results)


async def test_search_cultivation_guide_tool_registered_and_callable(
    active_user: UserRecord,
    agent_services_scope: AgentServicesScopeFactory,
    agent_approval_store: FakePendingApprovalStore,
    agent_executor: NativeAgentActionExecutor,
    rag_retriever: FakeCultivationRetriever,
) -> None:
    actor = AuthenticatedUser(
        user_id=active_user.id,
        email=active_user.email,
        role=active_user.role,
    )
    prompt = build_sera_system_prompt(
        datetime(2026, 12, 31, 9, 30, tzinfo=ZoneInfo("Asia/Jakarta")),
        actor,
    )
    assert "search_cultivation_guide" in prompt

    tools = {
        t.name: t
        for t in build_sera_tools(
            actor=actor,
            message_id="msg-rag-1",
            services_scope=agent_services_scope,
            approvals=agent_approval_store,
            executor=agent_executor,
            tz=ZoneInfo("Asia/Jakarta"),
            approval_ttl_seconds=300,
            rag_retriever=rag_retriever,
        )
    }
    assert "search_cultivation_guide" in tools

    output = await tools["search_cultivation_guide"].ainvoke(
        {"query": "suhu dan kelembapan tanah cabai generatif", "crop": "cabai"}
    )
    assert "REFERENSI SOP BUDIDAYA SERAKARSA" in output
    assert "cabai.md" in output
    assert "Fase Generatif" in output

    # Unknown crop returns informative empty response listing available crops
    empty_output = await tools["search_cultivation_guide"].ainvoke(
        {"query": "suhu ideal", "crop": "stroberi"}
    )
    assert "KOSONG" in empty_output
    assert "cabai" in empty_output
