package com.multimedia.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.multimedia.entity.ProgresoVideo;

public interface ProgresoVideoRepository extends JpaRepository<ProgresoVideo, Long> {

	Optional<ProgresoVideo> findByUsuarioIdAndVideoId(Long idUsuario, Long idVideo);

	List<ProgresoVideo> findByUsuarioIdOrderByActualizadoEnDesc(Long idUsuario);
}
