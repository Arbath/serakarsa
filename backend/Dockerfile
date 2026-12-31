# syntax=docker/dockerfile:1.7

FROM python:3.13-slim AS builder

WORKDIR /app

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_DISABLE_PIP_VERSION_CHECK=1

RUN python -m venv /opt/venv
ENV PATH="/opt/venv/bin:$PATH"

COPY requirements.txt ./
RUN pip install --no-cache-dir -r requirements.txt

COPY pyproject.toml README.md ./
COPY src/ ./src/
COPY knowledge/ ./knowledge/
COPY scripts/ ./scripts/
RUN pip install --no-cache-dir --no-deps .

# Pre-build indeks FAISS lokal & cache model ONNX ringan saat image build
ENV RAG_EMBEDDING_PROVIDER="fastembed" \
    RAG_FASTEMBED_CACHE_DIR="/app/.cache/fastembed" \
    RAG_KNOWLEDGE_DIR="/app/knowledge" \
    RAG_INDEX_DIR="/app/rag_index"
RUN python scripts/build_rag_index.py


FROM python:3.13-slim AS runtime

WORKDIR /app

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PATH="/opt/venv/bin:$PATH" \
    APP_HOST="0.0.0.0" \
    APP_PORT="8000" \
    RAG_FASTEMBED_CACHE_DIR="/app/.cache/fastembed" \
    RAG_KNOWLEDGE_DIR="/app/knowledge" \
    RAG_INDEX_DIR="/app/rag_index"

RUN groupadd --system appuser \
    && useradd --system --gid appuser --home /app --shell /sbin/nologin appuser

COPY --from=builder /opt/venv /opt/venv
COPY --from=builder --chown=appuser:appuser /app/rag_index ./rag_index/
COPY --from=builder --chown=appuser:appuser /app/.cache/fastembed ./.cache/fastembed/
COPY --chown=appuser:appuser alembic.ini index.html docs.html openapi.yaml ./
COPY --chown=appuser:appuser alembic/ ./alembic/
COPY --chown=appuser:appuser knowledge/ ./knowledge/
COPY --chown=appuser:appuser scripts/ ./scripts/
COPY --chown=appuser:appuser src/ ./src/

USER appuser

EXPOSE 8000

HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
    CMD python -c "import os, urllib.request; urllib.request.urlopen(f'http://127.0.0.1:{os.environ.get(\"APP_PORT\", \"8000\")}/health', timeout=3)" || exit 1

CMD ["sh", "-c", "exec uvicorn app.main:app --host ${APP_HOST:-0.0.0.0} --port ${APP_PORT:-8000}"]
