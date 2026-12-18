package com.roadresq.servicerequest.exception;

/** The request is valid, but the current state of the data does not allow it (e.g. already taken). */
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}
}
