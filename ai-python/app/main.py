from collections.abc import AsyncGenerator
from contextlib import asynccontextmanager

import httpx
from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse

from app.config import get_settings
from app.dependencies import get_core_java_client
from app.exceptions import ResourceNotFoundError, UpstreamServiceError
from app.routers import health

__all__ = ["app", "get_core_java_client"]


@asynccontextmanager
async def lifespan(app: FastAPI) -> AsyncGenerator[None, None]:
    settings = get_settings()
    async with httpx.AsyncClient(
        base_url=settings.core_java_base_url,
        timeout=httpx.Timeout(settings.http_timeout_seconds),
    ) as client:
        app.state.http_client = client
        yield


app = FastAPI(title="Compliance Copilot AI", lifespan=lifespan)
app.include_router(health.router)


@app.exception_handler(ResourceNotFoundError)
async def resource_not_found_handler(
    _request: Request,
    exc: ResourceNotFoundError,
) -> JSONResponse:
    return JSONResponse(status_code=404, content={"detail": str(exc)})


@app.exception_handler(UpstreamServiceError)
async def upstream_service_error_handler(
    _request: Request,
    exc: UpstreamServiceError,
) -> JSONResponse:
    return JSONResponse(status_code=503, content={"detail": str(exc)})
