package com.nordtafl.shared.exception

class TooManyRequestsException(
    message: String,
    code: String = "TOO_MANY_REQUESTS"
) : DomainException(code, message)