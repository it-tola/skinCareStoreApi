package com.tola.rupp.kh.store.SkinCareStore.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse<T> {
    private Boolean success;
    private int status;
    private String message;
    private T error;
    private LocalDate timestamp;

    public static <T> ErrorResponse<T> error(HttpStatus status, String message , T error){
        return ErrorResponse
                .<T>builder()
                .success(false)
                .status(status.value())
                .message(message)
                .error(error)
                .timestamp(LocalDate.now())
                .build();

    }

    public static <T> ErrorResponse<T> error(HttpStatus status , String message){
        return ErrorResponse
                .<T>builder()
                .success(false)
                .status(status.value())
                .message(message)
                .error(null)
                .timestamp(LocalDate.now())
                .build();
    }

    public static <T> ErrorResponse<T> error(String message){
        return ErrorResponse
                .<T>builder()
                .success(false)
                .status(HttpStatus.BAD_REQUEST.value())
                .message(message)
                .error(null)
                .timestamp(LocalDate.now())
                .build();
    }
}
