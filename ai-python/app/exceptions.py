class ComplianceCopilotError(Exception):
    """Base domain exception for ai-python."""

    def __init__(self, message: str) -> None:
        super().__init__(message)
        self.message = message


class ResourceNotFoundError(ComplianceCopilotError):
    """Raised when a transaction or account does not exist in core-java (HTTP 404)."""

    def __init__(self, resource: str, resource_id: str) -> None:
        super().__init__(f"{resource} '{resource_id}' not found")
        self.resource = resource
        self.resource_id = resource_id


class UpstreamServiceError(ComplianceCopilotError):
    """Raised when core-java times out, unreachable or returns 5xx (HTTP 503)."""

    def __init__(
        self,
        message: str = "Upstream core-java service is unavailable",
        status_code: int | None = None,
    ) -> None:
        super().__init__(message)
        self.status_code = status_code
