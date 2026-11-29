
package com.multimedia.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.multimedia.entity.ProgresoVideo;
import com.multimedia.entity.Usuario;
import com.multimedia.entity.Video;
import com.multimedia.repository.ProgresoVideoRepository;
import com.multimedia.repository.UsuarioRepository;
import com.multimedia.repository.VideoRepository;

@Service
public class ProgresoVideoService {

	private final ProgresoVideoRepository progresoRepository;
	private final UsuarioRepository usuarioRepository;
	private final VideoRepository videoRepository;

	
	public ProgresoVideoService(ProgresoVideoRepository progresoRepository, UsuarioRepository usuarioRepository,
			VideoRepository videoRepository) {
		this.progresoRepository = progresoRepository;
		this.usuarioRepository = usuarioRepository;
		this.videoRepository = videoRepository;
	}

	/**
	 * Guarda el progreso del video por usuario, posicion e id de video
	 * @param idUsuario
	 * @param idVideo
	 * @param posicion
	 * @param duracion
	 * @return Progresovideo
	 */
	@Transactional
	public ProgresoVideo guardarProgreso(Long idUsuario, Long idVideo, Long posicion, Long duracion) {

		Usuario usuario = usuarioRepository.findById(idUsuario)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

		Video video = videoRepository.findById(idVideo).orElseThrow(() -> new RuntimeException("Vídeo no encontrado"));

		ProgresoVideo progreso = progresoRepository.findByUsuarioIdAndVideoId(idUsuario, idVideo)
				.orElseGet(ProgresoVideo::new);

		progreso.setUsuario(usuario);
		progreso.setVideo(video);
		progreso.setPosicionSegundos(posicion);
		progreso.setDuracionSegundos(duracion);
		progreso.setActualizadoEn(LocalDateTime.now());

		return progresoRepository.save(progreso);
	}

	/**
	 * Carga los progresos de videos del usuario
	 * @param idUsuario
	 * @return Lista de progresos de video
	 */
	@Transactional(readOnly = true)
	public List<ProgresoVideo> obtenerProgresos(Long idUsuario) {

		return progresoRepository.findByUsuarioIdOrderByActualizadoEnDesc(idUsuario).stream()

				.toList();
	}

	/**
	 * Elimina progreso de video 
	 * @param idUsuario
	 * @param idVideo
	 */
	@Transactional
	public void eliminarProgreso(Long idUsuario, Long idVideo) {

		progresoRepository.findByUsuarioIdAndVideoId(idUsuario, idVideo).ifPresent(progresoRepository::delete);
	}
	
	/**
	 * Obtener progreso de video individual por usuario e id
	 * @param idUsuario
	 * @param idVideo
	 * @return Optional progreso video
	 */
	@Transactional
	public Optional <ProgresoVideo> obtenerProgresosUsuarioVideo(Long idUsuario, Long idVideo){
		return progresoRepository.findByUsuarioIdAndVideoId(idUsuario, idVideo);
	}

}
