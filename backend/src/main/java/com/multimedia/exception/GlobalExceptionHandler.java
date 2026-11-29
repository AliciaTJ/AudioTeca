package com.multimedia.exception;

import java.sql.SQLException;
import java.time.LocalDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.multimedia.dto.ErrorDTO;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorDTO> manejarIntegridad(
	        DataIntegrityViolationException ex) {

	    String mensaje = "No se ha podido completar la operación.";

	    Throwable causa = ex.getMostSpecificCause();
	    ErrorDTO  error = new ErrorDTO(
	            409,
	            "INTEGRITY_ERROR",
	            mensaje,
	            LocalDateTime.now());
	    
	    if (causa instanceof SQLException sql) {

	        switch (sql.getSQLState()) {

	            case "23505":

	    	        error = new ErrorDTO(
	    	            409,
	    	            "INTEGRITY_ERROR",
	    	            "Este vídeo ya está registrado en AudioTeca.",
	    	            LocalDateTime.now());
	                break;

	            case "23503":

	    	        error = new ErrorDTO(
	    	            409,
	    	            "INTEGRITY_ERROR",
	    	            "No se puede eliminar este vídeo porque tiene registros asociados.",
	    	            LocalDateTime.now());
	                break;
	        }
	    }
	    
	      

	    return ResponseEntity.status(HttpStatus.CONFLICT)
	        .body(error);
	}
	    
	    

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorDTO> manejarErrorGeneral(Exception ex) {

		ex.printStackTrace();

		ErrorDTO error = new ErrorDTO(500, "INTERNAL_SERVER_ERROR", "Se ha producido un error interno en el servidor.",
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
	}
}
