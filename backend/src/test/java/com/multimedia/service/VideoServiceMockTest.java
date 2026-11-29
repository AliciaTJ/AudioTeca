package com.multimedia.service;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.multimedia.entity.Video;
import com.multimedia.repository.VideoRepository;

@ExtendWith(MockitoExtension.class)
class VideoServiceMockTest {

    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private VideoService videoService;

    Video video1;
	@BeforeEach
	void setUp() {
		video1 = new Video();
	    video1.setUrl("url");
	   
	}
    
    @Test
    void mostrarTodos_DebeDevolverListaDeVideos() {

        // Arrange
        List<Video> videos = List.of(new Video(), new Video());
        when(videoRepository.findAll()).thenReturn(videos);

        // Act
        List<Video> resultado = videoService.mostrarTodos();

        // Assert
        assertEquals(2, resultado.size());
        verify(videoRepository).findAll();
    }
    
    @Test
    void mostrarPorTipo_Debemostrartipo() {
    	List<Video> videos =List.of(new Video(), new Video());
    	when(videoRepository.buscarOtrosOSinCategoria()).thenReturn(videos);
    	List <Video> resultado= videoService.mostrarPorTipo(null);
    	
    	assertEquals(2, resultado.size());
    	verify(videoRepository).buscarOtrosOSinCategoria();
    }
    
    @Test
    void mostrarPorUrl_DebeDevolverPorurl() {
    	Optional<Video> videos= Optional.of(video1);
    	when(videoRepository.findByUrl("url")).thenReturn(videos);
    	Optional<Video> resultado= videoService.buscarPorUrl("url");
    	
    	assertEquals(videos,resultado);
    	verify(videoRepository).findByUrl("url");
    
    }
    
    
}