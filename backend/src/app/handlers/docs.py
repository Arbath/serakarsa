from pathlib import Path

import yaml
from fastapi import Request
from fastapi.responses import HTMLResponse, Response

_FALLBACK_HOME_HTML = """\
<!doctype html>
<html lang="id">
  <head>
    <meta charset="utf-8" />
    <title>Serakarsa — Sera AI Agent</title>
    <meta name="viewport" content="width=device-width, initial-scale=1" />
  </head>
  <body>
    <main>
      <h1>Serakarsa — Sera AI Agent</h1>
      <p>Berkas index.html tidak ditemukan. Lihat dokumentasi di <a href="/api">/api</a>.</p>
    </main>
  </body>
</html>
"""

_FALLBACK_DOCS_HTML = """\
<!doctype html>
<html lang="id">
  <head>
    <meta charset="utf-8" />
    <title>Serakarsa API Reference</title>
    <meta name="viewport" content="width=device-width, initial-scale=1" />
  </head>
  <body>
    <div id="app"></div>
    <script src="https://cdn.jsdelivr.net/npm/@scalar/api-reference"></script>
    <script>
      Scalar.createApiReference("#app", {
        url: "/openapi.yaml",
        layout: "modern",
      });
    </script>
  </body>
</html>
"""


def _find_static_file(filename: str) -> Path | None:
    """Locate a project-root static file in either the working directory or source tree."""
    for base in (Path.cwd(), Path(__file__).resolve().parents[3]):
        candidate = base / filename
        if candidate.is_file():
            return candidate
    return None


async def home_web_handler() -> HTMLResponse:
    """Serve `index.html` containing the Serakarsa web login and Sera chatbot at `/`."""
    index_path = _find_static_file("index.html")
    content = index_path.read_text(encoding="utf-8") if index_path else _FALLBACK_HOME_HTML
    return HTMLResponse(content=content)


async def api_docs_handler() -> HTMLResponse:
    """Serve `docs.html` rendering the Scalar API reference at `/api`."""
    docs_path = _find_static_file("docs.html")
    content = docs_path.read_text(encoding="utf-8") if docs_path else _FALLBACK_DOCS_HTML
    return HTMLResponse(content=content)


async def openapi_yaml_handler(request: Request) -> Response:
    """Serve the OpenAPI specification in YAML format at `/openapi.yaml`."""
    spec_path = _find_static_file("openapi.yaml")
    if spec_path is not None:
        yaml_content = spec_path.read_text(encoding="utf-8")
    else:
        yaml_content = yaml.safe_dump(
            request.app.openapi(),
            sort_keys=False,
            allow_unicode=True,
            width=100,
        )
    return Response(content=yaml_content, media_type="application/yaml")
