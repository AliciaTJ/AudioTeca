package com.multimedia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.test.util.ReflectionTestUtils;

import com.multimedia.dto.VideoMetadataDTO;

class YoutubeServiceTest {

	private YouTubeService youtubeService;
	private HttpClient httpClient;

	@BeforeEach
	void setUp() {
		youtubeService = new YouTubeService();
		httpClient = mock(HttpClient.class);
		ReflectionTestUtils.setField(youtubeService, "apiKey", "test-api-key");
		ReflectionTestUtils.setField(youtubeService, "httpClient", httpClient);
	}

	@Test
	void obtenerMetadatosDebeFallarCuandoLaUrlEsNula() {
		assertThrows(IllegalArgumentException.class,
				() -> youtubeService.obtenerMetadatos(null));
	}

	@Test
	void obtenerMetadatosDebeFallarCuandoLaUrlEstaVacia() {
		assertThrows(IllegalArgumentException.class,
				() -> youtubeService.obtenerMetadatos("   "));
	}

	@Test
	void obtenerMetadatosDebeFallarCuandoLaUrlNoEsValida() {
		assertThrows(IllegalArgumentException.class,
				() -> youtubeService.obtenerMetadatos("https://example.com/video"));
	}

	@Test
	void obtenerMetadatosDebeDevolverLosDatosDelVideo() throws Exception {
		String json = """
				{
				  "items": [{
				    "id": "abcdefghijk",
				    "snippet": {
				      "title": "Vídeo de prueba",
				      "description": "Descripción",
				      "channelTitle": "Canal de prueba",
				      "thumbnails": {
				        "high": { "url": "https://example.com/miniatura.jpg" }
				      }
				    },
				    "contentDetails": { "duration": "PT1H2M3S" }
				  }]
				}
				""";

		prepararRespuesta(200, json);

		VideoMetadataDTO resultado = youtubeService.obtenerMetadatos(
				"https://www.youtube.com/watch?v=abcdefghijk");

		assertEquals("abcdefghijk", resultado.getUrl());
		assertEquals("Vídeo de prueba", resultado.getTitulo());
		assertEquals("Descripción", resultado.getDescripcion());
		assertEquals("Canal de prueba", resultado.getCanal());
		assertEquals("https://example.com/miniatura.jpg", resultado.getUrlMiniatura());
		assertEquals(3723, resultado.getDuracionSegundos());
	}

	@Test
	void obtenerMetadatosDebeFallarConRespuestaHttpIncorrecta() throws Exception {
		prepararRespuesta(500, "{}");

		IllegalStateException excepcion = assertThrows(IllegalStateException.class,
				() -> youtubeService.obtenerMetadatos(
						"https://www.youtube.com/watch?v=abcdefghijk"));

		assertEquals("Error al consultar YouTube. Código HTTP: 500", excepcion.getMessage());
	}

	@Test
	void obtenerMetadatosDebeFallarCuandoNoHayItems() throws Exception {
		prepararRespuesta(200, "{\"items\":[]}");

		assertThrows(IllegalArgumentException.class,
				() -> youtubeService.obtenerMetadatos(
						"https://youtu.be/abcdefghijk"));
	}

	@Test
	void obtenerMetadatosDebeAceptarUrlShort() throws Exception {
		String json = """
				{
				  "items": [{
				    "id": "abcdefghijk",
				    "snippet": {
				      "title": "Título",
				      "description": "Descripción",
				      "channelTitle": "Canal",
				      "thumbnails": {}
				    },
				    "contentDetails": { "duration": "PT5M" }
				  }]
				}
				""";
		prepararRespuesta(200, json);

		VideoMetadataDTO resultado = youtubeService.obtenerMetadatos(
				"https://youtu.be/abcdefghijk");

		assertEquals("Título", resultado.getTitulo());
		assertEquals(300, resultado.getDuracionSegundos());
	}

	@Test
	void extraerVideoIdDebeAceptarUrlWatch() throws Exception {
		String resultado = invocarMetodoPrivado("extraerVideoId", String.class,
				"https://www.youtube.com/watch?v=abcdefghijk");

		assertEquals("abcdefghijk", resultado);
	}

	@Test
	void extraerVideoIdDebeAceptarUrlMobileWatch() throws Exception {
		String resultado = invocarMetodoPrivado("extraerVideoId", String.class,
				"https://m.youtube.com/watch?v=abcdefghijk&list=123");

		assertEquals("abcdefghijk", resultado);
	}

	@Test
	void extraerVideoIdDebeAceptarUrlShort() throws Exception {
		String resultado = invocarMetodoPrivado("extraerVideoId", String.class,
				"youtu.be/abcdefghijk?t=10");

		assertEquals("abcdefghijk", resultado);
	}

	@Test
	void extraerVideoIdDebeFallarCuandoElFormatoEsIncorrecto() {
		assertThrows(Exception.class, () -> invocarMetodoPrivado(
				"extraerVideoId", String.class, "https://vimeo.com/abcdefghijk"));
	}

	@Test
	void convertirDuracionDebeConvertirHorasMinutosYSegundos() throws Exception {
		Integer resultado = invocarMetodoPrivado("convertirDuracion", String.class,
				"PT1H2M3S");

		assertEquals(3723, resultado);
	}

	@Test
	void convertirDuracionDebeConvertirSoloMinutos() throws Exception {
		Integer resultado = invocarMetodoPrivado("convertirDuracion", String.class,
				"PT10M");

		assertEquals(600, resultado);
	}

	@Test
	void convertirDuracionDebeConvertirSoloSegundos() throws Exception {
		Integer resultado = invocarMetodoPrivado("convertirDuracion", String.class,
				"PT45S");

		assertEquals(45, resultado);
	}

	@Test
	void convertirDuracionDebeFallarConFormatoIncorrecto() {
		assertThrows(Exception.class, () -> invocarMetodoPrivado(
				"convertirDuracion", String.class, "1H2M3S"));
	}

	@SuppressWarnings("unchecked")
	private void prepararRespuesta(int statusCode, String body) throws Exception {
		HttpResponse<String> response = mock(HttpResponse.class);
		when(response.statusCode()).thenReturn(statusCode);
		when(response.body()).thenReturn(body);

		when(httpClient.send(any(HttpRequest.class),
				ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
				.thenReturn(response);
	}

	@SuppressWarnings("unchecked")
	private <T> T invocarMetodoPrivado(String nombreMetodo,
			Class<?> tipoParametro, String argumento) throws Exception {
		Method metodo = YouTubeService.class.getDeclaredMethod(nombreMetodo, tipoParametro);
		metodo.setAccessible(true);
		return (T) metodo.invoke(youtubeService, argumento);
	}
}