from pathlib import Path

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

    # Verify scope: Auth, User, Health only — no Payment, File, jwt/verify, or credit
    paths = file_spec["paths"]
    assert "/api/auth/login" in paths
    assert "/api/auth/jwt/verify" not in paths
    assert "/api/user/me" in paths
    assert "/api/user/credit" not in paths
    assert not any(path.startswith("/api/payment") for path in paths)
    assert not any(path.startswith("/api/uploads") for path in paths)

    schemas = file_spec["components"]["schemas"]
    assert "credit" not in schemas["UserRes"]["properties"]
    assert "HTTPValidationError" not in schemas
    assert "ValidationError" not in schemas

    # Smoke-check test settings app also generates cleanly
    assert create_app(settings=test_settings).openapi()["openapi"] == "3.1.0"
