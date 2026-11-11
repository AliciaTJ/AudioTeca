package com.multimedia.dto;

public class VideoMetadataDTO {

	private String url;
	private String titulo;
	private String descripcion;
	private String canal;
	private String urlMiniatura;
	private Integer duracionSegundos;

	public VideoMetadataDTO(String url, String titulo, String descripcion, String canal, String urlMiniatura,
			Integer duracionSegundos) {
		super();
		this.url = url;
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.canal = canal;
		this.urlMiniatura = urlMiniatura;
		this.duracionSegundos = duracionSegundos;
	}

	public VideoMetadataDTO() {
		// TODO Auto-generated constructor stub
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getCanal() {
		return canal;
	}

	public void setCanal(String canal) {
		this.canal = canal;
	}

	public String getUrlMiniatura() {
		return urlMiniatura;
	}

	public void setUrlMiniatura(String urlMiniatura) {
		this.urlMiniatura = urlMiniatura;
	}

	public Integer getDuracionSegundos() {
		return duracionSegundos;
	}

	public void setDuracionSegundos(Integer duracionSegundos) {
		this.duracionSegundos = duracionSegundos;
	}
}