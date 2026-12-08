package com.multimedia.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.multimedia.entity.Tipo;
import com.multimedia.entity.Video;

@SpringBootTest
@Transactional
public class VideoServiceTest {

	
	@Autowired
	VideoService videoService;
	

	@BeforeEach
	void setUp() {
	}
	
	/**
	 * Buscar todos los videos
	 */
	@Test
	void buscarTodosVideos() {
		List <Video> resultado = videoService.mostrarTodos();
		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		}
	
	/**
	 * Buscar por tipo
	 */
	@Test
	void mostrarTipo() {
		List <Video> resultado = videoService.mostrarPorTipo(Tipo.MUSICA);
		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		assertEquals(Tipo.MUSICA, resultado.get(0).getTipo());	
	}

	/**
	 * Buscar por tipo null
	 */
	@Test
	void mostrarTipoNull() {
		List <Video> resultado = videoService.mostrarPorTipo(null);
		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		assertEquals(Tipo.OTROS, resultado.get(0).getTipo());
		}

	/**
	 * Buscar por tipo otros
	 */
	@Test
	void mostrarTipoOtros() {
		List <Video> resultado = videoService.mostrarPorTipo(Tipo.OTROS);
		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		assertEquals(Tipo.OTROS, resultado.get(0).getTipo());	
	}
	
	/**
	 * Buscar por titulo
	 */
	@Test
	void mostrarPorTitulo() {
		List <Video> resultado = videoService.mostrarPorTitulo("Hollow Knight: Silksong - Bilewater || 1 Hour Version");
		assertEquals("Hollow Knight: Silksong - Bilewater || 1 Hour Version", resultado.get(0).getTitulo());			
		assertFalse(resultado.isEmpty());
	}
	
	/**
	 * Buscar por titulo vacio
	 */
	@Test
	void mostrarPorTituloNoEncuentra() {
		List <Video> resultado = videoService.mostrarPorTitulo("");
		assertTrue(resultado.isEmpty());
	}
	
	/**
	 * Buscar por titulo nulo
	 */
	@Test
	void mostrarPorTituloNulo() {
		List <Video> resultado = videoService.mostrarPorTitulo(null);
		assertTrue(resultado.isEmpty());
		assertNotNull (resultado);
	}
	
	/**
	 * Buscar por duracion
	 */
	@Test
	void mostrarPorDuracionSinresultados() {
		List <Video> resultado = videoService.mostrarPorDuracion(123);
		assertTrue(resultado.isEmpty());
		assertNotNull (resultado);
	}

	/**
	 * Buscar por duracion con resultado
	 */
	@Test
	void mostrarPorDuracion() {
		List <Video> resultado = videoService.mostrarPorDuracion(3726);
		assertEquals(3726, resultado.get(0).getDuracion());
		assertNotNull (resultado);
	}
	
	@Test
	void mostrarPorDuracionConVariosResultados() {
		List <Video> resultado = videoService.mostrarPorDuracion(3726);
		assertEquals(3726, resultado.get(0).getDuracion());
		assertNotNull (resultado);
		assertFalse(resultado.isEmpty());
	}
	
	@Test
	void buscarPorUrlExistente() {
		Optional<Video> resultado = videoService.buscarPorUrl(
				"https://www.youtube.com/watch?v=XaWjY0pGhFs&list=RDXaWjY0pGhFs&start_radio=1");

		assertTrue(resultado.isPresent());
		assertEquals("Hollow Knight Silkso\tng - Calm Study Background Music",
				resultado.get().getTitulo());
	}

	@Test
	void buscarPorUrlNoExistente() {
		Optional<Video> resultado = videoService.buscarPorUrl("https://example.com/no-existe");

		assertTrue(resultado.isEmpty());
	}

	@Test
	void buscarPorUrlNula() {
		Optional<Video> resultado = videoService.buscarPorUrl(null);

		assertTrue(resultado.isEmpty());
	}

	@Test
	void guardarVideo() {
		Video video = new Video();
		video.setTitulo("Vídeo guardado en prueba");
		video.setDescripcion("Descripción de prueba");
		video.setTipo(Tipo.MUSICA);
		video.setUrl("https://example.com/video-test-" + System.nanoTime());
		video.setDuracion(300);
		video.setCanal("Canal de prueba");
		video.setUrlMiniatura("https://example.com/miniatura-test.jpg");

		Video resultado = videoService.guardar(video);

		assertNotNull(resultado.getId());
		assertEquals("Vídeo guardado en prueba", resultado.getTitulo());
		assertEquals(Tipo.MUSICA, resultado.getTipo());
		assertEquals(300, resultado.getDuracion());
	}

	@Test
	void eliminarVideoExistente() {
		Optional<Video> antes = videoService.buscarPorUrl(
				"https://www.youtube.com/watch?v=5QxyMKeY7ro&list=RD5QxyMKeY7ro&start_radio=1&rv=XaWjY0pGhFs");
		assertTrue(antes.isPresent());

		videoService.eliminar(antes.get().getId());

		Optional<Video> despues = videoService.buscarPorUrl(
				"https://www.youtube.com/watch?v=5QxyMKeY7ro&list=RD5QxyMKeY7ro&start_radio=1&rv=XaWjY0pGhFs");
		assertTrue(despues.isEmpty());
	}

	@Test
	void eliminarVideoInexistenteNoDebeLanzarExcepcion() {
		assertDoesNotThrow(() -> videoService.eliminar(-1L));
	}
}