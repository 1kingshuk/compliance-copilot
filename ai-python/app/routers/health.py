from fastapi import APIRouter

from app.dependencies import CoreJavaClientDependency

router = APIRouter()


@router.get("/health")
async def get_health(core_java: CoreJavaClientDependency) -> dict[str, str]:
    upstream = await core_java.check_health()
    return {
        "status": "ok", 
        "core_java": upstream.get("status", "UNKNOWN")
    }
