package com.multimedia.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.multimedia.entity.Usuario;
import com.multimedia.entity.Video;
import com.multimedia.repository.UsuarioRepository;
import com.multimedia.repository.VideoRepository;

@Service
public class UsuarioService {

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private VideoRepository videoRepository;

	public Optional<Usuario> buscarUsuarioId(Long id) {
		return usuarioRepository.findById(id);
	}

	/**
	 * Incluye favorito por id
	 * 
	 * @param idVideo
	 * @param idUsuario
	 * @return boolean
	 */
	public boolean incluirFavorito(Long idVideo, Long idUsuario) {
		Optional<Usuario> usuario = usuarioRepository.findById(idUsuario);
		Optional<Video> video = videoRepository.findById(idVideo);
		List<Video> favoritos = usuario.get().getFavoritos();
		if (usuario.isEmpty() || video.isEmpty()) {
			return false;
		} else if (favoritos.contains(video.get())) {
			return false;
		} else {
			usuario.get().anadirFavorito(video.get());
			usuarioRepository.save(usuario.get());
			return true;
		}
	}

	/**
	 * Elimina favorito por id
	 * 
	 * @param idVideo
	 * @param idUsuario
	 * @return boolean
	 */
	public boolean eliminarFavorito(Long idVideo, Long idUsuario) {
		Optional<Usuario> usuario = usuarioRepository.findById(idUsuario);
		Optional<Video> video = videoRepository.findById(idVideo);
		if (usuario.isEmpty() || video.isEmpty()) {
			return false;
		} else {
			usuario.get().eliminarFavorito(video.get());
			usuarioRepository.save(usuario.get());
			return true;
		}
	}

	/**
	 * Obtiene lista de favoritos por usuario
	 * 
	 * @param id
	 * @return Lista favoritos
	 */
	public List<Video> obtenerFavoritos(Long id) {
		Optional<Usuario> usuario = usuarioRepository.findById(id);
		if (usuario.isEmpty()) {
			return List.of();
		} else {
			return usuario.get().getFavoritos();
		}

	}

	/**
	 * Comprueba si un video es favorito
	 * 
	 * @param id
	 * @param idvideo
	 * @return boolean
	 */
	public boolean esFavorito(Long id, Long idvideo) {

		Optional<Usuario> usuario = usuarioRepository.findById(id);
		Optional<Video> video = videoRepository.findById(idvideo);

		if (usuario.isEmpty()) {
			return false;
		} else if (video.isEmpty()) {
			return false;
		} else {
			return usuario.get().getFavoritos().contains(video.get());
		}

	}
}
