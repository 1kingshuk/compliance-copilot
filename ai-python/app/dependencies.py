from typing import Annotated

import httpx
from fastapi import Depends, Request

from app.clients.core_java import CoreJavaClient


def get_core_java_client(request: Request) -> CoreJavaClient:
    client: httpx.AsyncClient = request.app.state.http_client
    return CoreJavaClient(client)


CoreJavaClientDependency = Annotated[
    CoreJavaClient,
    Depends(get_core_java_client),
]
