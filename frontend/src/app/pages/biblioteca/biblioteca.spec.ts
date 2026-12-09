import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { BehaviorSubject, of, throwError } from 'rxjs';
import { ChangeDetectorRef } from '@angular/core';
import { vi } from 'vitest';
import { Biblioteca } from './biblioteca';
import { VideoService } from '../../services/video.service';
import { YouTubeService } from '../../services/youtube.service';
import { VideoDTO } from '../../models/video-dto';

describe('Biblioteca', () => {
  let component: Biblioteca;
  let fixture: ComponentFixture<Biblioteca>;
  let queryParams: BehaviorSubject<Record<string, string>>;
  let videoService: {
    obtenerTodos: ReturnType<typeof vi.fn>;
    obtenerFavoritos: ReturnType<typeof vi.fn>;
    obtenerPorTipo: ReturnType<typeof vi.fn>;
    obtenerSeguirViendo: ReturnType<typeof vi.fn>;
    guardarProgreso: ReturnType<typeof vi.fn>;
    eliminarVideo: ReturnType<typeof vi.fn>;
    incluirFavorito: ReturnType<typeof vi.fn>;
    eliminarFavorito: ReturnType<typeof vi.fn>;
  };
  let youtubeService: {
    cargarApiYouTube: ReturnType<typeof vi.fn>;
    extraerYoutubeId: ReturnType<typeof vi.fn>;
    crearReproductor: ReturnType<typeof vi.fn>;
  };

  const video: VideoDTO = {
    id: 1,
    tipo: 'Música',
    posicionSegundos: 30,
    actualizadoEn: null,
    video: {
      url: 'https://www.youtube.com/watch?v=abc123',
      titulo: 'Vídeo de prueba',
      descripcion: 'Descripción',
      canal: 'Canal',
      urlMiniatura: 'https://example.com/miniatura.jpg',
      duracionSegundos: 180
    }
  };

  const otrosVideos = [video];

  beforeEach(async () => {
    queryParams = new BehaviorSubject<Record<string, string>>({});

    videoService = {
      obtenerTodos: vi.fn(() => of(otrosVideos)),
      obtenerFavoritos: vi.fn(() => of([video])),
      obtenerPorTipo: vi.fn(() => of(otrosVideos)),
      obtenerSeguirViendo: vi.fn(() => of(otrosVideos)),
      guardarProgreso: vi.fn(() => of({})),
      eliminarVideo: vi.fn(() => of(undefined)),
      incluirFavorito: vi.fn(() => of(true)),
      eliminarFavorito: vi.fn(() => of(true))
    };

    youtubeService = {
      cargarApiYouTube: vi.fn(() => Promise.resolve()),
      extraerYoutubeId: vi.fn(() => 'abc123'),
      crearReproductor: vi.fn(() => ({
        destroy: vi.fn(),
        getCurrentTime: vi.fn(() => 45),
        getDuration: vi.fn(() => 180)
      }))
    };

    await TestBed.configureTestingModule({
      imports: [Biblioteca],
      providers: [
        provideRouter([]),
        { provide: VideoService, useValue: videoService },
        { provide: YouTubeService, useValue: youtubeService },
        { provide: ActivatedRoute, useValue: { queryParams } },
        {
          provide: ChangeDetectorRef,
          useValue: { detectChanges: vi.fn(), markForCheck: vi.fn() }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(Biblioteca);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('carga la biblioteca por defecto y establece los favoritos', () => {
    expect(component.seccion).toBe('Biblioteca 🗂️');
    expect(component.videos).toEqual(otrosVideos);
    expect(component.favoritos).toEqual([1]);
    expect(component.cargando).toBe(false);
    expect(videoService.obtenerTodos).toHaveBeenCalled();
  });

  it('carga favoritos cuando la ruta lo solicita', () => {
    queryParams.next({ favoritos: 'true' });

    expect(component.seccion).toBe('Favoritos ❤');
    expect(videoService.obtenerFavoritos).toHaveBeenCalled();
  });

  it('carga una categoría cuando está indicada en la ruta', () => {
    queryParams.next({ categoria: 'Música' });

    expect(component.seccion).toBe('Música');
    expect(videoService.obtenerPorTipo).toHaveBeenCalledWith('Música');
  });

  it('carga continuar viendo cuando está indicado', () => {
    queryParams.next({ seguirviendo: 'true' });

    expect(component.seccion).toBe('Continuar viendo ▶');
    expect(videoService.obtenerSeguirViendo).toHaveBeenCalled();
  });

  it('muestra un error si falla la carga de vídeos', () => {
    videoService.obtenerTodos.mockReturnValueOnce(
      throwError(() => new Error('fallo'))
    );

    queryParams.next({});

    expect(component.cargando).toBe(false);
    expect(component.error).toBe('No se han podido cargar los vídeos.');
  });

  it('detecta si un vídeo está entre favoritos', () => {
    component.favoritos = [1, 2];

    expect(component.esFavorito(1)).toBe(true);
    expect(component.esFavorito(3)).toBe(false);
  });
it('llama a los servicios adecuados al alternar un favorito', () => {
  component.favoritos = [];

  videoService.incluirFavorito.mockReturnValueOnce(of(undefined));
  videoService.eliminarFavorito.mockReturnValueOnce(of(undefined));

  component.alternarFavorito(1);

  expect(videoService.incluirFavorito).toHaveBeenCalledWith(1);
  expect(component.favoritos).toContain(1);

  component.alternarFavorito(1);

  expect(videoService.eliminarFavorito).toHaveBeenCalledWith(1);
  expect(component.favoritos).not.toContain(1);
});

  it('añade y elimina favoritos', () => {
    component.favoritos = []; 

    component.alternarFavorito(1);
    expect(component.favoritos).toEqual([1]);

    component.alternarFavorito(1);
    expect(component.favoritos).toEqual([]);
  });

  it('elimina un vídeo de la lista', () => {
    component.videos = [video];

    component.eliminarVideo(1);

    expect(videoService.eliminarVideo).toHaveBeenCalledWith(1);
    expect(component.videos).toEqual([]);
  });

  it('abre el reproductor y guarda la posición actual', async () => {
    vi.useFakeTimers();
    component.abrirVideo(video);

    expect(component.videoSeleccionado).toBe(video);
    expect(component.idVideoActual).toBe(1);

    await vi.runAllTimersAsync();
    expect(youtubeService.extraerYoutubeId).toHaveBeenCalledWith(video.video.url);
    expect(youtubeService.cargarApiYouTube).toHaveBeenCalled();
    expect(youtubeService.crearReproductor).toHaveBeenCalled();

    component.guardarProgresoActual();
    expect(videoService.guardarProgreso).toHaveBeenCalledWith(1, 45, 180);
    vi.useRealTimers();
  });

  it('informa si no puede identificar el vídeo de YouTube', async () => {
    youtubeService.extraerYoutubeId.mockReturnValueOnce(null);

    await component.inicializarReproductor(video);

    expect(component.error).toBe('No se ha podido identificar el vídeo de YouTube.');
  });

  it('cierra el reproductor y actualiza la biblioteca', () => {
    component.videoSeleccionado = video;
    component.idVideoActual = 1;
    component.player = {
      destroy: vi.fn(),
      getCurrentTime: vi.fn(() => 60),
      getDuration: vi.fn(() => 180)
    };

    component.cerrarReproductor();

    expect(videoService.guardarProgreso).toHaveBeenCalledWith(1, 60, 180);
    expect(component.player).toBeNull();
    expect(component.videoSeleccionado).toBeNull();
  });

  it('gestiona el diálogo y elimina tras confirmación', () => {
    component.videoSeleccionado = video;

    component.mostrarMensaje('¿Eliminar?', 'confirmacion');
    expect(component.mostrarDialogo).toBe(true);
    expect(component.mensajeDialogo).toBe('¿Eliminar?');
    expect(component.tipoDialogo).toBe('confirmacion');

    component.responderDialogo(true);
    expect(component.mostrarDialogo).toBe(false);
    expect(videoService.eliminarVideo).toHaveBeenCalledWith(1);
  });

  it('se destruye limpiando el reproductor', () => {
    component.player = {
      destroy: vi.fn()
    };

    component.ngOnDestroy();

    expect(component.player).toBeNull();
  });
});


