from typing import Any

import httpx

from app.exceptions import ResourceNotFoundError, UpstreamServiceError


class CoreJavaClient:
    def __init__(self, client: httpx.AsyncClient) -> None:
        self._client = client

    async def check_health(self) -> dict[str, Any]:
        return await self._get(
            "/", resource="health status", resource_id="core-java"
        )

    async def get_transaction(self, transaction_id: str) -> dict[str, Any]:
        return await self._get(
            f"/api/transactions/{transaction_id}",
            resource="transaction",
            resource_id=transaction_id,
        )

    async def get_account_transactions(
        self,
        account_id: str,
        limit: int = 20,
    ) -> list[dict[str, Any]]:
        return await self._get(
            f"/api/accounts/{account_id}/transactions",
            resource="account",
            resource_id=account_id,
            params={"limit": limit},
        )

    async def get_policies(self, active_only: bool = True) -> list[dict[str, Any]]:
        return await self._get(
            "/api/policies",
            resource="policies",
            resource_id="policy list",
            params={"activeOnly": str(active_only).lower()},
        )

    async def _get(
        self,
        path: str,
        *,
        resource: str,
        resource_id: str,
        params: dict[str, str | int | bool] | None = None,
    ) -> Any:
        try:
            response = await self._client.get(path, params=params)
        except httpx.RequestError as exc:
            raise UpstreamServiceError() from exc

        if response.status_code == httpx.codes.NOT_FOUND:
            raise ResourceNotFoundError(resource, resource_id)
        if response.is_server_error:
            raise UpstreamServiceError(status_code=response.status_code)

        response.raise_for_status()
        return response.json()
