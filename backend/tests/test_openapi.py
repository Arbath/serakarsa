from pathlib import Path

import httpx
import yaml

from app.config import Settings
from app.main import create_app


def test_openapi_yaml_matches_app_spec(test_settings: Settings) -> None:
    spec_path = Path(__file__).resolve().parent.parent / "openapi.yaml"
    assert spec_path.exists()

    with spec_path.open(encoding="utf-8") as file:
        file_spec = yaml.safe_load(file)

    app_spec = create_app(settings=Settings()).openapi()
    assert file_spec == app_spec

    # Verify security scheme is Bearer JWT only (no API key schemes)
    security_schemes = file_spec["components"]["securitySchemes"]
    assert list(security_schemes.keys()) == ["bearerAuth"]
    assert security_schemes["bearerAuth"]["type"] == "http"
    assert security_schemes["bearerAuth"]["scheme"] == "bearer"

    # Verify scope: Auth, User, Notification, Device, Health — no Payment, File, jwt/verify, credit
    paths = file_spec["paths"]
    assert "/api/auth/login" in paths
    assert "/api/auth/jwt/verify" not in paths
    assert "/api/user/me" in paths
    assert "/api/user/notifications" in paths
    assert "/api/user/devices" in paths
    assert "/api/user/credit" not in paths
    assert not any(path.startswith("/api/payment") for path in paths)
    assert not any(path.startswith("/api/uploads") for path in paths)

    schemas = file_spec["components"]["schemas"]
    assert "credit" not in schemas["UserRes"]["properties"]
    assert "HTTPValidationError" not in schemas
    assert "ValidationError" not in schemas

    # Smoke-check test settings app also generates cleanly
    assert create_app(settings=test_settings).openapi()["openapi"] == "3.1.0"


async def test_home_serves_index_html_and_openapi_yaml(client: httpx.AsyncClient) -> None:
    home_res = await client.get("/")
    assert home_res.status_code == 200
    assert "text/html" in home_res.headers["content-type"]
    assert "Serakarsa" in home_res.text
    assert "/api/auth/login" in home_res.text
    assert "/api/agent/chat" in home_res.text
    assert 'id="toggle-password"' in home_res.text

    docs_res = await client.get("/api")
    assert docs_res.status_code == 200
    assert "text/html" in docs_res.headers["content-type"]
    assert "/openapi.yaml" in docs_res.text
    assert "Scalar.createApiReference" in docs_res.text

    yaml_res = await client.get("/openapi.yaml")
    assert yaml_res.status_code == 200
    assert "yaml" in yaml_res.headers["content-type"]
    parsed = yaml.safe_load(yaml_res.text)
    assert parsed["openapi"] == "3.1.0"
    assert "/api/auth/login" in parsed["paths"]
    assert "/api/agent/chat" in parsed["paths"]
