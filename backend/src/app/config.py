from functools import lru_cache
from typing import Literal

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Application settings loaded from environment variables and `.env`."""

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )

    app_name: str = "Serakarsa"
    app_env: Literal["development", "staging", "production", "test"] = "development"
    app_host: str = "0.0.0.0"
    app_port: int = 8000
    cors_origins: list[str] = Field(
        default_factory=lambda: ["http://localhost:3000", "http://localhost:8080"]
    )

    secret_key: str = ""
    algorithm: str = "HS256"
    access_token_expire_minutes: int = 60
    refresh_token_expire_days: int = 7

    database_url: str = ""

    redis_url: str = "redis://localhost:6379/0"
    otp_expire_seconds: int = 300
    otp_rate_limit_max_attempts: int = 5
    otp_rate_limit_window_seconds: int = 300

    smtp_host: str = ""
    smtp_port: int = 587
    smtp_username: str = ""
    smtp_password: str = ""
    smtp_from_email: str = "noreply@serakarsa.local"
    smtp_use_tls: bool = True

    firebase_credentials_path: str = ""
    firebase_credentials_json: str = ""

    deepseek_api_key: str = ""
    deepseek_model: str = "DeepSeek-V4.1-Flash-1214"
    deepseek_base_url: str = "https://api.deepseek.com/v1"

    # Konfigurasi AI Agent (Sera)
    agent_timezone: str = "Asia/Jakarta"
    agent_llm_temperature: float = 0.2
    agent_llm_timeout_seconds: float = 60.0
    agent_redis_key_prefix: str = "agent"
    agent_history_ttl_seconds: int = 86_400
    agent_history_max_messages: int = 40
    agent_event_replay_ttl_seconds: int = 3_600
    agent_run_lock_ttl_seconds: int = 180
    agent_approval_ttl_seconds: int = 600
    agent_run_timeout_seconds: float = 120.0
    agent_recursion_limit: int = 25
    agent_sse_heartbeat_seconds: float = 15.0

    # Konfigurasi RAG (FAISS Lokal — modular agar siap migrasi ke pgvector)
    rag_enabled: bool = True
    rag_knowledge_dir: str = "knowledge"
    rag_index_dir: str = "rag_index"
    rag_embedding_provider: Literal["fastembed", "openai"] = "fastembed"
    rag_fastembed_model: str = "sentence-transformers/paraphrase-multilingual-MiniLM-L12-v2"
    rag_fastembed_cache_dir: str = ""
    rag_embedding_api_key: str = ""
    rag_embedding_base_url: str = ""
    rag_embedding_model: str = "text-embedding-3-small"
    rag_chunk_size: int = 750
    rag_chunk_overlap: int = 120
    rag_top_k: int = 4

    iot_api_key: str = ""

    # Konfigurasi MQTT Broker (default Mosquitto WSS)
    mqtt_host: str = ""
    mqtt_port: int = 443
    mqtt_user: str = ""
    mqtt_password: str = ""
    mqtt_transport: Literal["websockets", "tcp"] = "websockets"
    mqtt_use_tls: bool = True
    mqtt_ws_path: str = "/mqtt"
    mqtt_keepalive: int = 30
    mqtt_reconnect_delay_seconds: float = 3.0

    # Konfigurasi Celery + Redis Relay Scheduler
    celery_broker_url: str = ""
    celery_result_backend: str = ""
    scheduler_poll_interval_seconds: float = 15.0

    @property
    def resolved_celery_broker_url(self) -> str:
        """Return Celery broker URL, defaulting to REDIS_URL when unset."""
        return self.celery_broker_url.strip() or self.redis_url.strip()

    @property
    def resolved_celery_result_backend(self) -> str:
        """Return Celery result backend URL, defaulting to broker URL when unset."""
        return self.celery_result_backend.strip() or self.resolved_celery_broker_url

    @property
    def async_database_url(self) -> str:
        """Return a PostgreSQL URL normalized for the asyncpg driver."""
        url = self.database_url.strip()
        if url.startswith("postgresql+asyncpg://"):
            return url
        if url.startswith("postgresql://"):
            return url.replace("postgresql://", "postgresql+asyncpg://", 1)
        if url.startswith("postgres://"):
            return url.replace("postgres://", "postgresql+asyncpg://", 1)
        return url


@lru_cache
def get_settings() -> Settings:
    """Return a cached Settings instance."""
    return Settings()
