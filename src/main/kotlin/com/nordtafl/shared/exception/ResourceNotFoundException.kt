package com.nordtafl.shared.exception

class ResourceNotFoundException(
    code: String = "RESOURCE_NOT_FOUND",
    message: String
) : DomainException(code, message)