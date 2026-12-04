package com.vetpharma.demo.Exceptions;

// ប្រើសម្រាប់ rule អាជីវកម្ម
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
