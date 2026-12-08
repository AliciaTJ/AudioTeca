package com.multimedia.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.multimedia.dto.VideoDTO;
import com.multimedia.dto.VideoMetadataDTO;
import com.multimedia.entity.Tipo;
import com.multimedia.entity.Video;


@SpringBootTest
@Transactional
public class VideoControllerTest {

	
	@Autowired
	VideoController videoController;
	
	
	@Test
	void mostrarTodos() {
		List <VideoDTO> resultado = videoController.mostrarTodos();
		assertFalse (resultado.isEmpty());
		assertNotNull(resultado);
	}
	
	@Test
	void mostrarPorTituloNulo () {
		List <VideoDTO> resultado = videoController.mostrarPorTitulo(null);
		assertNotNull(resultado);
		assertTrue (resultado.isEmpty());
	}
	@Test
	void mostrarPorTituloVacio () {
		List <VideoDTO> resultado = videoController.mostrarPorTitulo("");
		assertNotNull(resultado);
		assertTrue (resultado.isEmpty());
	}
	@Test
	void mostrarPorTituloOk () {
		List <VideoDTO> resultado = 
				videoController.mostrarPorTitulo("Hollow Knight: Silksong - Bilewater || 1 Hour Version");
		assertNotNull(resultado);
		assertFalse (resultado.isEmpty());
		assertEquals("Hollow Knight: Silksong - Bilewater || 1 Hour Version", resultado.get(0).getVideo().getTitulo()) ;
	}
	
	
	/**
	 * Buscar por duracion
	 */
	@Test
	void mostrarPorDuracionSinresultados() {
		List <VideoDTO> resultado = 
				videoController.mostrarPorDuracion(123);
		assertTrue(resultado.isEmpty());
		assertNotNull (resultado);
	}

	/**
	 * Buscar por duracion con resultado
	 */
	@Test
	void mostrarPorDuracion() {
		List <VideoDTO> resultado = 
				videoController.mostrarPorDuracion(3726);
		assertEquals(3726, resultado.get(0).getVideo().getDuracionSegundos());
		assertNotNull (resultado);
}
	
	
	/**
	 * Buscar por tipo
	 */
	@Test
	void mostrarTipo() {
		List <VideoDTO> resultado = 
				videoController.mostrarPorTipo(Tipo.MUSICA);
		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		assertEquals(Tipo.MUSICA, resultado.get(0).getTipo());	
	}

	/**
	 * Buscar por tipo null
	 */
	@Test
	void mostrarTipoNull() {
		List <VideoDTO> resultado = 
				videoController.mostrarPorTipo(null);
		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		assertEquals(Tipo.OTROS, resultado.get(0).getTipo());
		}

	/**
	 * Buscar por tipo otros
	 */
	@Test
	void mostrarTipoOtros() {
		List <VideoDTO> resultado = 
				videoController.mostrarPorTipo(Tipo.OTROS);
		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		assertEquals(Tipo.OTROS, resultado.get(0).getTipo());	
	}
	
	/**
	 * Importar ok
	 * @throws InterruptedException 
	 * @throws IOException 
	 */
	@Test
	void importarCorrecto() throws IOException, InterruptedException {
		VideoMetadataDTO resultado = videoController.importar("https://www.youtube.com/watch?v=hd0OGRlp5E0&list=RDohotq66c0ec&index=2");
		assertNotNull(resultado);
	}
	
	/**
	 * Importar nulo
	 */
	@Test
	void importarNulo() {
	
		 assertThrows(IllegalArgumentException.class, () -> {
			 videoController.importar(null);
		    });
	}
	
	
	/**
	 * Importar vacio 
	 */
	@Test
	void importarVacio() {
	
		 assertThrows(IllegalArgumentException.class, () -> {
			 videoController.importar("");
		    });
	}
	
	/**
	 * Guardar video youtube
	 * @throws IOException
	 * @throws InterruptedException
	 */
	@Test
	void guardaDatosYoutube () throws IOException, InterruptedException {
		Video resultado = videoController.guardarYoutube("https://www.youtube.com/watch?v=hd0OGRlp5E0&list=RDohotq66c0ec&index=2", Tipo.MUSICA);
	assertEquals(Tipo.MUSICA, resultado.getTipo());
	assertNotNull(resultado);
	
	}
	
	/**
	 * Guardar video youtube nulo
	 * @throws IOException
	 * @throws InterruptedException
	 */
	@Test
	void guardaDatosYoutubeNulo (){
		 assertThrows(IllegalArgumentException.class, () -> {
			 videoController.guardarYoutube(null, Tipo.MUSICA);
		    });
	
	}
	
	
	/**
	 * Guardar video youtube nulo
	 * @throws IOException
	 * @throws InterruptedException
	 */
	@Test
	void guardaDatosYoutubeVacio (){
		 assertThrows(IllegalArgumentException.class, () -> {
			 videoController.guardarYoutube(" ", Tipo.MUSICA);
		    });
	}
	
	/**
	 * Guardar video youtube tipo nulo
	 * @throws IOException
	 * @throws InterruptedException
	 */
	@Test
	void guardaDatosYoutubeTipoNulo () throws IOException, InterruptedException {
		Video resultado = videoController.guardarYoutube("https://www.youtube.com/watch?v=dxdoR67p4BU&list=RDdxdoR67p4BU&start_radio=1&pp=oAcB", null);
		assertNotNull(resultado);
		assertEquals(Tipo.OTROS, resultado.getTipo());
	}
	
	@Test
	void mostrarVideosSeguirViendo() {
		List<VideoDTO> resultado = videoController.mostrarVideosSeguirViendo();
		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
	}

	@Test
	void guardarProgresoOk() {
		com.multimedia.entity.ProgresoVideo resultado =
				videoController.guardarProgreso(4L, 120L, 3601L);

		assertNotNull(resultado);
		assertEquals(1L, resultado.getUsuario().getId());
		assertEquals(4L, resultado.getVideo().getId());
		assertEquals(120L, resultado.getPosicionSegundos());
		assertEquals(3601L, resultado.getDuracionSegundos());
	}

	@Test
	void guardarProgresoVideoInexistente() {
		assertThrows(RuntimeException.class,
				() -> videoController.guardarProgreso(-1L, 120L, 3601L));
	}

	@Test
	void eliminarProgresoOk() {
		assertDoesNotThrow(() -> videoController.eliminarProgreso(1L));
	}

	@Test
	void incluirFavoritoOk() {
		boolean resultado = videoController.incluirFavorito(4L);
		assertTrue(resultado);
		assertTrue(videoController.esFavorito(4L));
	}

	@Test
	void incluirFavoritoDuplicado() {
		assertTrue(videoController.incluirFavorito(4L));
		assertFalse(videoController.incluirFavorito(4L));
	}

	@Test
	void incluirFavoritoVideoInexistente() {
		assertFalse(videoController.incluirFavorito(-1L));
	}

	@Test
	void eliminarFavoritoOk() {
		assertTrue(videoController.incluirFavorito(4L));
		assertTrue(videoController.eliminarFavorito(4L));
		assertFalse(videoController.esFavorito(4L));
	}

	@Test
	void verFavoritos() {
		assertTrue(videoController.incluirFavorito(4L));
		List<VideoDTO> resultado = videoController.verFavoritos();

		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());
		assertEquals(4L, resultado.get(0).getId());
	}

	@Test
	void esFavoritoFalse() {
		assertFalse(videoController.esFavorito(4L));
	}

	@Test
	void eliminarVideo () {
		assertDoesNotThrow(() -> videoController.eliminarVideo(1L));
		assertTrue(videoController.mostrarTodos().stream()
				.noneMatch(video -> video.getId().equals(1L)));
	}
	
}