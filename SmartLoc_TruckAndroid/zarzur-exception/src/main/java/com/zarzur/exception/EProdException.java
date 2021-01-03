package com.zarzur.exception;


public enum EProdException implements IException {


    NOT_IMPLEMENTED_METHOD("Method not implemented yet");


    public final String message;

    EProdException(String exceptionType) {
        message = exceptionType;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
