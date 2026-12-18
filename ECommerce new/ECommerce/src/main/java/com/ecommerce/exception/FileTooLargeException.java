package com.ecommerce.exception;

public class FileTooLargeException extends BadRequestException {

    public FileTooLargeException(String message) {
        super(message);
    }
}
