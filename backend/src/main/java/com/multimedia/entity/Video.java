package com.multimedia.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
@Entity
public class Video {
	@Id
	@GeneratedValue (strategy = GenerationType.IDENTITY)
	private Long id;
	@Column
	private String titulo;
	@Column
	private String descripcion;
	@Column
	@Enumerated(EnumType.STRING)
	private Tipo tipo;
	@Column(unique = true, nullable = false)
	private String url;
	@Column
	private int duracion;
	@Column
	private String canal;
	@Column
	private String urlMiniatura;
    @OneToOne(mappedBy = "video", fetch = FetchType.LAZY,cascade = CascadeType.REMOVE)
    private ProgresoVideo progresoVideo;
	 

	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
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
	public Tipo getTipo() {
		return tipo;
	}
	public void setTipo(Tipo tipo) {
		this.tipo = tipo;
	}
	public String getUrl() {
		return url;
	} 
	public void setUrl(String url) {
		this.url = url;
	}
	public int getDuracion() {
		return duracion;
	}
	public void setDuracion(int duracion) {
		this.duracion = duracion;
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
	
}
