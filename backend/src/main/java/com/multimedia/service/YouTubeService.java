package com.multimedia.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import com.multimedia.dto.VideoMetadataDTO;

@Service
public class YouTubeService {

    @Value("${youtube.api.key}")
    private String apiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Obtiene metadatos de video de youtube
     * @param url
     * @return
     * @throws IOException
     * @throws InterruptedException
     */
    public VideoMetadataDTO obtenerMetadatos(String url)
            throws IOException, InterruptedException {
    	 if (url == null ||  url.isBlank() ) {
    		 throw new IllegalArgumentException(
    		            "La URL no puede ser nula ni estar vacía");
    	 }
        String videoId = extraerVideoId(url);

        String urlApi = "https://www.googleapis.com/youtube/v3/videos"
                + "?part=snippet,contentDetails"
                + "&id=" + videoId
                + "&key=" + UriUtils.encodeQueryParam(
                        apiKey, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlApi))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Error al consultar YouTube. Código HTTP: "
                            + response.statusCode());
        }

        JsonNode raiz = objectMapper.readTree(response.body());
        JsonNode items = raiz.path("items");

        if (!items.isArray() || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "No se ha encontrado el vídeo en YouTube");
        }

        JsonNode video = items.get(0);
        JsonNode snippet = video.path("snippet");
        JsonNode contentDetails = video.path("contentDetails");

        VideoMetadataDTO dto = new VideoMetadataDTO();

        dto.setUrl(video.path("id").asString());
        dto.setTitulo(snippet.path("title").asString());
        dto.setDescripcion(snippet.path("description").asString());
        dto.setCanal(snippet.path("channelTitle").asString());

        String miniatura = snippet.path("thumbnails")
                .path("high")
                .path("url")
                .asString("");

        dto.setUrlMiniatura(miniatura);

        String duracion = contentDetails.path("duration").asString();
        dto.setDuracionSegundos(convertirDuracion(duracion));

        return dto;
    }

    /**
     * Extrae el id de la url de youtube
     * @param url
     * @return String
     */
    private String extraerVideoId(String url) {

        Pattern patron = Pattern.compile(
                "^(?:https?://)?(?:www\\.)?"
                + "(?:youtube\\.com/watch\\?v=|youtu\\.be/)"
                + "([a-zA-Z0-9_-]{11})(?:[&?].*)?$");

        url = url.trim().replaceFirst("(?i)^(https?://)?m\\.", "$1");
        Matcher matcher = patron.matcher(url.trim());

        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "La URL de YouTube no tiene un formato válido");
        }

        return matcher.group(1);
    }

    /**
     * Convierte duracion de youtube en intger
     * @param duracion
     * @return
     */
    private Integer convertirDuracion(String duracion) {

        Pattern patron = Pattern.compile(
                "PT(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?");

        Matcher matcher = patron.matcher(duracion);

        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Formato de duración no válido: " + duracion);
        }

        int horas = matcher.group(1) == null
                ? 0 : Integer.parseInt(matcher.group(1));

        int minutos = matcher.group(2) == null
                ? 0 : Integer.parseInt(matcher.group(2));

        int segundos = matcher.group(3) == null
                ? 0 : Integer.parseInt(matcher.group(3));
 
        return horas * 3600 + minutos * 60 + segundos;
    }
}