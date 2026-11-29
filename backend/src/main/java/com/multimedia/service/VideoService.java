package com.multimedia.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.multimedia.entity.Tipo;
import com.multimedia.entity.Video;
import com.multimedia.exception.VideoExisteException;
import com.multimedia.repository.VideoRepository;

@Service
public class VideoService {

	@Autowired
	private VideoRepository videoRepository;

	public List<Video> mostrarTodos() {
		return videoRepository.findAll();
	}

	/**
	 * Busca videos por categoria
	 * 
	 * @param tipo
	 * @return
	 */
	public List<Video> mostrarPorTipo(Tipo tipo) {
		if (tipo == Tipo.OTROS || tipo==null) {
			return videoRepository.buscarOtrosOSinCategoria();
		} else {
			return videoRepository.findByTipo(tipo);
		}
	}

	/**
	 * Busca video por titulo
	 * 
	 * @param titulo
	 * @return
	 */
	public List<Video> mostrarPorTitulo(String titulo) {
		return videoRepository.findByTitulo(titulo);
	}

	/**
	 * Busca video por duracion
	 * 
	 * @param duracion
	 * @return
	 */
	public List<Video> mostrarPorDuracion(int duracion) {
		return videoRepository.findByDuracion(duracion);

	}

	/**
	 * Busca video por url
	 * 
	 * @param url
	 * @return
	 */
	public Optional<Video> buscarPorUrl(String url) {
		return videoRepository.findByUrl(url);
	}

	/**
	 * Guarda video
	 * 
	 * @param video
	 * @return
	 */
	public Video guardar(Video video) {
		
		return videoRepository.save(video);
	}

	/**
	 * Elimina video
	 * 
	 * @param video
	 */
	public void eliminar(long id) {
		videoRepository.deleteById(id);
	}

}
