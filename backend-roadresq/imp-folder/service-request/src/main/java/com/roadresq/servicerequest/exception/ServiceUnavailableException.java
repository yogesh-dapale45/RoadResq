package com.roadresq.servicerequest.exception;

/** Another service we depend on (e.g. catalogue-service) could not be reached. */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }
}
