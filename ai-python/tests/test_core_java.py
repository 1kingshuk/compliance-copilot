import httpx
import pytest
import respx

from app.clients.core_java import CoreJavaClient
from app.exceptions import ResourceNotFoundError, UpstreamServiceError


@pytest.mark.asyncio
async def test_get_account_transactions_sends_limit() -> None:
    with respx.mock(base_url="http://core-java") as router:
        route = router.get(
            "/api/accounts/account-1/transactions",
            params={"limit": "7"},
        ).mock(return_value=httpx.Response(200, json=[]))

        async with httpx.AsyncClient(base_url="http://core-java") as http_client:
            result = await CoreJavaClient(http_client).get_account_transactions(
                "account-1",
                limit=7,
            )

    assert result == []
    assert route.called


@pytest.mark.asyncio
async def test_get_policies_sends_active_only_in_contract_casing() -> None:
    with respx.mock(base_url="http://core-java") as router:
        route = router.get(
            "/api/policies",
            params={"activeOnly": "true"},
        ).mock(return_value=httpx.Response(200, json=[]))

        async with httpx.AsyncClient(base_url="http://core-java") as http_client:
            await CoreJavaClient(http_client).get_policies()

    assert route.called


@pytest.mark.asyncio
async def test_404_raises_resource_not_found() -> None:
    with respx.mock(base_url="http://core-java") as router:
        router.get("/api/transactions/transaction-1").mock(
            return_value=httpx.Response(404)
        )

        async with httpx.AsyncClient(base_url="http://core-java") as http_client:
            with pytest.raises(ResourceNotFoundError, match="transaction-1"):
                await CoreJavaClient(http_client).get_transaction("transaction-1")


@pytest.mark.asyncio
@pytest.mark.parametrize(
    "error",
    [httpx.ConnectError("connection failed"), httpx.ReadTimeout("request timed out")],
)
async def test_network_errors_raise_upstream_service_error(
    error: httpx.RequestError,
) -> None:
    with respx.mock(base_url="http://core-java") as router:
        router.get("/health").mock(side_effect=error)

        async with httpx.AsyncClient(base_url="http://core-java") as http_client:
            with pytest.raises(UpstreamServiceError):
                await CoreJavaClient(http_client).check_health()


@pytest.mark.asyncio
async def test_5xx_raises_upstream_service_error_with_status() -> None:
    with respx.mock(base_url="http://core-java") as router:
        router.get("/health").mock(return_value=httpx.Response(503))

        async with httpx.AsyncClient(base_url="http://core-java") as http_client:
            with pytest.raises(UpstreamServiceError) as error:
                await CoreJavaClient(http_client).check_health()

    assert error.value.status_code == 503
