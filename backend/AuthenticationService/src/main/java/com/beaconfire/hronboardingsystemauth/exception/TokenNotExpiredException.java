package com.beaconfire.hronboardingsystemauth.exception;

public class TokenNotExpiredException extends RuntimeException{
    private final String message;

    public TokenNotExpiredException(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
