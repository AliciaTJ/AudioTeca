package com.multimedia.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.multimedia.entity.Tipo;
import com.multimedia.entity.Video;

@SpringBootTest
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
	
}
