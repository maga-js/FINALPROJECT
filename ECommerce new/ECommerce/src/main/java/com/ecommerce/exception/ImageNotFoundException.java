package com.ecommerce.exception;

public class ImageNotFoundException extends ResourceNotFoundException {

    public ImageNotFoundException(String message) {
        super(message);
    }
}
