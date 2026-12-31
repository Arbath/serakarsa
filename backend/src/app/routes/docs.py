from fastapi import APIRouter

from app.handlers.docs import api_docs_handler, home_web_handler, openapi_yaml_handler

router = APIRouter(include_in_schema=False)

router.add_api_route("/", home_web_handler, methods=["GET"])
router.add_api_route("/api", api_docs_handler, methods=["GET"])
router.add_api_route("/openapi.yaml", openapi_yaml_handler, methods=["GET"])
