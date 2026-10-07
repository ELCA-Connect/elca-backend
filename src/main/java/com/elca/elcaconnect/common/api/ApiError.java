package com.elca.elcaconnect.common.api;

public record ApiError(
        String field,
        String code,
        String message
) {
}
