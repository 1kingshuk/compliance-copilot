from functools import lru_cache

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore"
    )

    core_java_base_url: str
    http_timeout_seconds: float


@lru_cache
def get_settings() -> Settings:
    return Settings()