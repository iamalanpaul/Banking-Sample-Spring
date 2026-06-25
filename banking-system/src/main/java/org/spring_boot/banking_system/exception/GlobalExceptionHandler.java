package org.spring_boot.banking_system.exception;

import org.spring_boot.banking_system.dto.ResponseStructure;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
	

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleNRFE(NoResourceFoundException nrfe){
		ResponseStructure<String> resp = new ResponseStructure<String>();
		resp.setStatusCode(HttpStatus.NOT_FOUND.value());
		resp.setMessage(nrfe.getMessage());
		resp.setData("Couldn't handle operation");
		return new ResponseEntity<ResponseStructure<String>>(resp, HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ResponseStructure<String>> handleDIVE(DataIntegrityViolationException dive){
		ResponseStructure<String> resp = new ResponseStructure<String>();
		resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
		resp.setMessage(dive.getMessage());
		resp.setData("Couldn't handle request");
		return new ResponseEntity<ResponseStructure<String>>(resp, HttpStatus.BAD_REQUEST);
	}
	
	
	@ExceptionHandler(DeleteException.class)
	public ResponseEntity<ResponseStructure<String>> handleDE(DeleteException de){
		ResponseStructure<String> resp = new ResponseStructure<String>();
		resp.setStatusCode(HttpStatus.BAD_REQUEST.value());
		resp.setMessage(de.getMessage());
		resp.setData("Couldn't handle request");
		return new ResponseEntity<ResponseStructure<String>>(resp, HttpStatus.BAD_REQUEST);
	}
}
