from unittest.mock import AsyncMock, Mock

import pytest
from fastapi.testclient import TestClient

from app.dependencies import get_core_java_client
from app.exceptions import ResourceNotFoundError, UpstreamServiceError
from app.main import app


@pytest.mark.parametrize(
    ("error", "status_code"),
    [
        (ResourceNotFoundError("health status", "core-java"), 404),
        (UpstreamServiceError(), 503),
    ],
)
def test_health_maps_core_java_errors(error: Exception, status_code: int) -> None:
    core_java = Mock()
    core_java.check_health = AsyncMock(side_effect=error)
    app.dependency_overrides[get_core_java_client] = lambda: core_java

    try:
        with TestClient(app) as client:
            response = client.get("/health")
    finally:
        app.dependency_overrides.clear()

    assert response.status_code == status_code


def test_health_returns_core_java_status() -> None:
    core_java = Mock()
    core_java.check_health = AsyncMock(return_value={"status": "UP"})
    app.dependency_overrides[get_core_java_client] = lambda: core_java

    try:
        with TestClient(app) as client:
            response = client.get("/health")
    finally:
        app.dependency_overrides.clear()

    assert response.status_code == 200
    assert response.json() == {"status": "ok", "core_java": "UP"}
