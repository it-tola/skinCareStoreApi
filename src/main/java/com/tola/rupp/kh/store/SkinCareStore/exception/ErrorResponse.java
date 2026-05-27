package com.tola.rupp.kh.store.SkinCareStore.exception;

import java.time.LocalDateTime;

public record ErrorResponse(Integer status, String message, LocalDateTime timestamp) {
}