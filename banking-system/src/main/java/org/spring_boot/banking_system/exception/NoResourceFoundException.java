package org.spring_boot.banking_system.exception;

public class NoResourceFoundException extends RuntimeException{
	
	public NoResourceFoundException(String message) {
		super(message);
	}

}
