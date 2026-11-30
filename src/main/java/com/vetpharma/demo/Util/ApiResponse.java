package com.vetpharma.demo.Util;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class ApiResponse<T> {
    private boolean success;
    private Integer code;
    private String messages;
    private T data;
    private LocalDateTime timestamp;

    // Constructor
    public ApiResponse(boolean success, Integer code, String messages, T data){
        this.success = success;
        this.code = code;
        this.messages = messages;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    // Default constructor
    public ApiResponse(){
        this.timestamp = LocalDateTime.now();
    }

    // Create http 201
    public static <T> ApiResponse<T> create(T data){
        return create(data, "create success full");
    }

    public static <T> ApiResponse<T> create(T data, String messages){
        return new ApiResponse<>(true, HttpStatus.CREATED.value(), messages, data);
    }

    // Error
    public static <T> ApiResponse<T> error(T data, String messages, Integer status){
        return new ApiResponse<>(false, status, messages, data);
    }

    public static <T> ApiResponse<T> error(String message, HttpStatus status){
        return new ApiResponse<>(false, status.value(), message, null);
    }

    // Success HTTP 200
    public static <T> ApiResponse<T> success(T data){
        return success(data, "Success");
    }

    public  static <T> ApiResponse<T> success(T data, String messages){
        return new ApiResponse<>(
                true,
                HttpStatus.OK.value(),
                messages,
                data
        );
    }
}
