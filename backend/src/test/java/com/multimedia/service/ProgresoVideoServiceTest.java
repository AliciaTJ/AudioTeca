package com.multimedia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.multimedia.entity.ProgresoVideo;
import com.multimedia.entity.Tipo;
import com.multimedia.entity.Video;
import com.multimedia.repository.VideoRepository;

@SpringBootTest
@Transactional
public class ProgresoVideoServiceTest {

	@Autowired
	private ProgresoVideoService progresoVideoService;

	@Autowired
	private VideoRepository videoRepository;

	@Test
	void guardarProgresoDebeCrearUnProgresoNuevo() {
		Video video = new Video();
		video.setTitulo("Vídeo nuevo");
		video.setDescripcion("Descripción de prueba");
		video.setTipo(Tipo.MUSICA);
		video.setUrl("https://example.com/video-nuevo");
		video.setDuracion(600);
		video.setCanal("Pruebas");
		video.setUrlMiniatura("https://example.com/miniatura.jpg");
		video = videoRepository.save(video);

		ProgresoVideo resultado = progresoVideoService.guardarProgreso(
				1L, video.getId(), 120L, 600L);

		assertNotNull(resultado.getId());
		assertEquals(1L, resultado.getUsuario().getId());
		assertEquals(video.getId(), resultado.getVideo().getId());
		assertEquals(120L, resultado.getPosicionSegundos());
		assertEquals(600L, resultado.getDuracionSegundos());
		assertNotNull(resultado.getActualizadoEn());
	}

	@Test
	void guardarProgresoDebeActualizarUnProgresoExistente() {
		ProgresoVideo resultado = progresoVideoService.guardarProgreso(
				1L, 1L, 250L, 7745L);

		assertNotNull(resultado);
		assertEquals(250L, resultado.getPosicionSegundos());
		assertEquals(7745L, resultado.getDuracionSegundos());
		assertEquals(1L, resultado.getUsuario().getId());
		assertEquals(1L, resultado.getVideo().getId());
	}

	@Test
	void guardarProgresoDebeFallarConUsuarioInexistente() {
		assertThrows(RuntimeException.class,
				() -> progresoVideoService.guardarProgreso(-1L, 1L, 100L, 7745L));
	}

	@Test
	void guardarProgresoDebeFallarConVideoInexistente() {
		assertThrows(RuntimeException.class,
				() -> progresoVideoService.guardarProgreso(1L, -1L, 100L, 7745L));
	}

	@Test
	void obtenerProgresosDebeDevolverLosProgresosDelUsuario() {
		List<ProgresoVideo> resultado = progresoVideoService.obtenerProgresos(1L);

		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		assertEquals(3, resultado.size());

		assertTrue(resultado.stream()
				.allMatch(progreso -> progreso.getUsuario().getId().equals(1L)));
	}

	@Test
	void obtenerProgresosDebeDevolverListaVaciaParaUsuarioSinDatos() {
		List<ProgresoVideo> resultado = progresoVideoService.obtenerProgresos(-1L);

		assertNotNull(resultado);
		assertTrue(resultado.isEmpty());
	}

	@Test
	void obtenerProgresosUsuarioVideoDebeDevolverElProgresoExistente() {
		Optional<ProgresoVideo> resultado =
				progresoVideoService.obtenerProgresosUsuarioVideo(1L, 1L);

		assertTrue(resultado.isPresent());
		assertEquals(154L, resultado.get().getPosicionSegundos());
		assertEquals(7745L, resultado.get().getDuracionSegundos());
	}

	@Test
	void obtenerProgresosUsuarioVideoDebeDevolverVacíoSiNoExiste() {
		Optional<ProgresoVideo> resultado =
				progresoVideoService.obtenerProgresosUsuarioVideo(1L, -1L);

		assertTrue(resultado.isEmpty());
	}

	@Test
	void eliminarProgresoDebeEliminarElProgresoExistente() {
		progresoVideoService.eliminarProgreso(1L, 1L);

		Optional<ProgresoVideo> resultado =
				progresoVideoService.obtenerProgresosUsuarioVideo(1L, 1L);
		assertTrue(resultado.isEmpty());
	}

	@Test
	void eliminarProgresoInexistenteNoDebeLanzarExcepcion() {
		progresoVideoService.eliminarProgreso(1L, -1L);

		assertTrue(progresoVideoService
				.obtenerProgresosUsuarioVideo(1L, -1L)
				.isEmpty());
	}
}