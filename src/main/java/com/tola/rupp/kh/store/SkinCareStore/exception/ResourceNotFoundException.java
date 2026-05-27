package com.tola.rupp.kh.store.SkinCareStore.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.util.UUID;

@Getter
@Setter
public class ResourceNotFoundException extends RuntimeException {

    private HttpStatus status;

    public ResourceNotFoundException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public ResourceNotFoundException(String message ) {
        super(message);
    }

}