
package com.multimedia.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String nombre;

    @Column
    private String email;

    @ManyToMany
    private List<Video> favoritos = new ArrayList<>();

    @OneToMany
	private List <ProgresoVideo> progreso;
	
	public List <ProgresoVideo> getProgreso() {
		return progreso;
	}
	
	
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Video> getFavoritos() {
        return favoritos;
    }

    public void setFavoritos(List<Video> favoritos) {
        this.favoritos = favoritos;
    }

    public void anadirFavorito(Video video) {
        if (!favoritos.contains(video)) {
            favoritos.add(video);
        }
    }

    public void eliminarFavorito(Video video) {
        favoritos.remove(video);
    }
}
