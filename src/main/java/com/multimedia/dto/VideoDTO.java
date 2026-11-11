package com.multimedia.dto;


import java.time.LocalDateTime;

import com.multimedia.entity.Tipo;
import com.multimedia.entity.Usuario;

public class VideoDTO {

	private Long id;
    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	private VideoMetadataDTO video;

    private Long posicionSegundos;
    
	private Tipo tipo; 

    public Tipo getTipo() {
		return tipo;
	}

	public void setTipo(Tipo tipo) {
		this.tipo = tipo;
	}

	private LocalDateTime actualizadoEn;

    private Usuario usuario;
    
    
    public VideoDTO() {
    }

    public VideoDTO(Long id,
            VideoMetadataDTO video,
            Long posicionSegundos,
            LocalDateTime actualizadoEn, Tipo tipo) {

    	this.id=id;
        this.video = video;
        this.posicionSegundos = posicionSegundos;
        this.actualizadoEn = actualizadoEn;
        this.tipo=tipo;
    }

    public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public VideoMetadataDTO getVideo() {
        return video;
    }

    public void setVideo(VideoMetadataDTO video) {
        this.video = video;
    }

    public Long getPosicionSegundos() {
        return posicionSegundos;
    }

    public void setPosicionSegundos(Long posicionSegundos) {
        this.posicionSegundos = posicionSegundos;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }
}
