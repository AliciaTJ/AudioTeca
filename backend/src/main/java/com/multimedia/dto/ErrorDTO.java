package com.multimedia.dto;

import java.time.LocalDateTime;

public record ErrorDTO(
	    int status,
	    String error,
	    String mensaje,
	    LocalDateTime fecha
	) {}