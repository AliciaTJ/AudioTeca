package com.multimedia.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.multimedia.dto.VideoDTO;
import com.multimedia.dto.VideoMetadataDTO;
import com.multimedia.entity.ProgresoVideo;
import com.multimedia.entity.Tipo;
import com.multimedia.entity.Usuario;
import com.multimedia.entity.Video;
import com.multimedia.service.ProgresoVideoService;
import com.multimedia.service.UsuarioService;
import com.multimedia.service.VideoService;
import com.multimedia.service.YouTubeService;

import java.io.IOException;
import java.util.List;


@RestController
@RequestMapping("/api/audioteca")
public class VideoController {

	private final VideoService videoService;
	private final YouTubeService youtubeService;
	private final UsuarioService usuarioService;
	private final ProgresoVideoService progresoVideoService;
	
	public VideoController(VideoService videoService, YouTubeService youtubeService, UsuarioService usuarioService,
			ProgresoVideoService progresoVideoService) {
		this.videoService = videoService;
		this.youtubeService = youtubeService;
		this.usuarioService = usuarioService;
		this.progresoVideoService=progresoVideoService;

	}

	@GetMapping({ "", "/" })
	public List<VideoDTO> mostrarTodos() {
		return convertirADTO(videoService.mostrarTodos(), obtenerUsuarioAutenticado());

	}

	@GetMapping("/buscar/titulo")
	public List<VideoDTO> mostrarPorTitulo(@RequestParam String titulo) {
		return convertirADTO(videoService.mostrarPorTitulo(titulo), obtenerUsuarioAutenticado());
	}

	@GetMapping("/buscar/tipo")
	public List<VideoDTO> mostrarPorTipo(@RequestParam Tipo tipo) {
		return convertirADTO(videoService.mostrarPorTipo(tipo), obtenerUsuarioAutenticado());
	}

	@GetMapping("/buscar/duracion")
	public List<VideoDTO> mostrarPorDuracion(@RequestParam int duracion) {
		return convertirADTO(videoService.mostrarPorDuracion(duracion), obtenerUsuarioAutenticado());
	}

	@GetMapping("/importar")
	public VideoMetadataDTO importar(@RequestParam String url) throws IOException, InterruptedException {
		return youtubeService.obtenerMetadatos(url);
	}

	@GetMapping("/guardarYoutube")
	public Video guardarYoutube(@RequestParam String url, Tipo categoria) throws IOException, InterruptedException {
		VideoMetadataDTO ytVideo = youtubeService.obtenerMetadatos(url);
		Video guardado = preparaDatosYoutube(url, ytVideo);
		if (categoria != null) {
			guardado.setTipo(categoria);
		} else {
			guardado.setTipo(Tipo.OTROS);
		}
		return videoService.guardar(guardado);

	}
	
	/**
	 * 
	 * SEGUIR VIENDO
	 * 
	 */
	@GetMapping("/seguirviendo")
	public List<VideoDTO> mostrarVideosSeguirViendo() {

	    Long id = obtenerUsuarioAutenticado();

	    return progresoVideoService.obtenerProgresos(id)
	            .stream()
	            .map(progreso -> new VideoDTO(progreso.getVideo().getId(),
	                    new VideoMetadataDTO(
	                            progreso.getVideo().getUrl(),
	                            progreso.getVideo().getTitulo(),
	                            progreso.getVideo().getDescripcion(),
	                            progreso.getVideo().getCanal(),
	                            progreso.getVideo().getUrlMiniatura(),
	                            progreso.getVideo().getDuracion()
	                    ),
	                    progreso.getPosicionSegundos(),
	                    progreso.getActualizadoEn(), progreso.getVideo().getTipo()
	            ))
	            .toList();
	}
	
	
    @PostMapping("/progreso")
    public ProgresoVideo guardarProgreso(
            @RequestParam Long idVideo,
            @RequestParam Long posicion,
            @RequestParam Long duracion) {

        Long idUsuario = obtenerUsuarioAutenticado();

        return progresoVideoService.guardarProgreso(
                idUsuario, idVideo, posicion, duracion);
    }
    

    @DeleteMapping("/progreso")
    public void eliminarProgreso(
            @RequestParam Long idVideo) {

        Long idUsuario = obtenerUsuarioAutenticado();

        progresoVideoService.eliminarProgreso(
                idUsuario, idVideo);
    }

/**
 * Prepara ls datos obtenidos de youtube
 * @param url
 * @param ytVideo
 * @return Video
 */
	private Video preparaDatosYoutube(String url, VideoMetadataDTO ytVideo) {
		Video guardado = new Video();
		guardado.setCanal(ytVideo.getCanal());
		guardado.setDescripcion(ytVideo.getDescripcion().substring(0,
				(ytVideo.getDescripcion().length() > 250 ? 250 : ytVideo.getDescripcion().length())));
		guardado.setDuracion(ytVideo.getDuracionSegundos());
		guardado.setTitulo(ytVideo.getTitulo());
		guardado.setUrlMiniatura(ytVideo.getUrlMiniatura());
		guardado.setUrl(url.trim().replaceFirst("(?i)^(https?://)?m\\.", "$1"));
		return guardado;
	}

	/**
	 * Elimina video por id
	 * @param id
	 */
	@DeleteMapping("/eliminar")
	private void eliminarVideo(@RequestParam long id) {
		Long idUsuario = obtenerUsuarioAutenticado();
		
		usuarioService.eliminarFavorito(id, idUsuario);
		videoService.eliminar(id);
	}

	/**
	 * Añade video en favoritos por id
	 * @param idVideo
	 * @return boolean
	 */
	@PostMapping("/favorito/incluir")
	public boolean incluirFavorito(@RequestParam long idVideo) {
		 Long idUsuario = obtenerUsuarioAutenticado();
		return usuarioService.incluirFavorito(idVideo, idUsuario);
	}

	/**
	 * Elimina video de favoritos por id
	 * @param idVideo
	 * @return boolean
	 */
	@DeleteMapping("/favorito/eliminar")
	public boolean eliminarFavorito(@RequestParam long idVideo) {
		 Long idUsuario = obtenerUsuarioAutenticado();
		return usuarioService.eliminarFavorito(idVideo, idUsuario);
	}

	/**
	 * Muestra videos en favoritos
	 * @return Lista de videos dto
	 */
	@GetMapping("/favoritos")
	public List <VideoDTO> verFavoritos() {
		 Long idUsuario = obtenerUsuarioAutenticado();
		return  convertirADTO(usuarioService.obtenerFavoritos(idUsuario),idUsuario) ;
	}
	
	/**
	 * Comprueba si un video está en la lista de favoritos por id
	 * @param idVideo
	 * @return boolean
	 */
	@GetMapping("/favorito")
	public boolean esFavorito(@RequestParam long idVideo) {
		 Long idUsuario = obtenerUsuarioAutenticado();
		return  usuarioService.esFavorito(idUsuario, idVideo);
	}
	
	
	//METODO TEMPORAL PARA OBTENER EL USUARIO
	private Long  obtenerUsuarioAutenticado() {
		return 1L;
	}
	
	/**
	 * Convierte una lista de videos en dto de videos
	 * @param lista
	 * @param usuario
	 * @return Lista de dto de videos
	 */
	private List<VideoDTO> convertirADTO(List<Video> lista, Long usuario) {

	    Usuario usuarioEncontrado = usuarioService.buscarUsuarioId(usuario)
	            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

	    
	    return lista.stream()
	            .map(video -> {

	                ProgresoVideo progreso = progresoVideoService.obtenerProgresosUsuarioVideo(
	                		usuarioEncontrado.getId(), video.getId())
	                        .orElse(null);

	                VideoMetadataDTO metadata = new VideoMetadataDTO(
	                        video.getUrl(),
	                        video.getTitulo(),
	                        video.getDescripcion(),
	                        video.getCanal(),
	                        video.getUrlMiniatura(),
	                        video.getDuracion()
	                );

	                return new VideoDTO(
	                        video.getId(),
	                        metadata,
	                        progreso != null ? progreso.getPosicionSegundos() : 0L,
	                        progreso != null ? progreso.getActualizadoEn() : null,
	                        video.getTipo()
	                );
	            })
	            .toList();
	}
}
