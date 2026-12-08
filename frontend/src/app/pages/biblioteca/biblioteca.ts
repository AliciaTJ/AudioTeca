
import {
  Component,
  OnInit,
  ChangeDetectorRef,
  OnDestroy
} from '@angular/core';
import { YouTubeService } from '../../services/youtube.service';
import { Observable, Subscription, switchMap, take } from 'rxjs';
import { CommonModule } from '@angular/common';
import { VideoService } from '../../services/video.service';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { VideoDTO } from '../../models/video-dto';
import { Dialogo } from '../../shared/dialogo/dialogo';
declare var YT: any;

@Component({
  selector: 'app-biblioteca',
  standalone: true,
  imports: [CommonModule, RouterLink, Dialogo],
  templateUrl: './biblioteca.html',
  styleUrl: './biblioteca.css',
})
export class Biblioteca implements OnInit, OnDestroy {
  mostrarDialogo: boolean = false;
  videos: VideoDTO[] = [];
  progresos: VideoDTO[] = [];
  mensajeDialogo: string = '';
  cargando = true;
  error = '';
  favoritos: number[] = [];
  player: any = null;
  tipoDialogo: 'aceptar' | 'error' | 'confirmacion' = 'aceptar';
  idVideoActual: number | null = null;
  videoSeleccionado: VideoDTO | null = null;
  seccion: string ='';
  private suscripcionRuta?: Subscription;

  constructor(
    private videoService: VideoService,
    private youtubeService: YouTubeService,
    private route: ActivatedRoute,
    private cdf: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.cargarVideos();
  }

  ngOnDestroy(): void {
    this.suscripcionRuta?.unsubscribe();

    if (this.player) {
      this.player.destroy();
      this.player = null;
    }
  }

  // CARGAR BIBLIOTECA, FAVORITOS, CATEGORÍAS Y PROGRESOS

  cargarVideos(): void {

    this.suscripcionRuta?.unsubscribe();

    this.suscripcionRuta = this.route.queryParams.subscribe(params => {

      const tipo = params['categoria'];
      const favoritos = params['favoritos'] === 'true';
      const seguirviendo = params['seguirviendo'] === 'true';

      this.cargando = true;
      this.error = '';
      this.cargarFavoritos();
      let peticion: Observable<VideoDTO[]>;

      if (favoritos) {
      this.seccion='Favoritos ❤';
        peticion = this.videoService.obtenerFavoritos();
      } else if (tipo) {
        this.seccion = tipo;
        peticion = this.videoService.obtenerPorTipo(tipo);
        } else if (seguirviendo) {
      this.seccion='Continuar viendo ▶';
        peticion = this.videoService.obtenerSeguirViendo();
      } else {
      this.seccion='Biblioteca 🗂️';
        peticion = this.videoService.obtenerTodos();
      }

      peticion.subscribe({

        next: (datos) => {

          this.videos = datos;
          this.cargando = false;

          this.progresos = [];


          this.cdf.detectChanges();

        },

        error: (error) => {
          console.log('prueba');
          console.error('Error al cargar los vídeos:', error);

          this.error = 'No se han podido cargar los vídeos.';
          this.cargando = false;

          this.cdf.detectChanges();

        }

      });

    });

  }


// CARGAR FAVORITOS

cargarFavoritos():void{
this.videoService.obtenerFavoritos().subscribe({
  next: (videos) => {
  console.log("se han cargado los favoritos");
    this.favoritos = videos.map(video => video.id);
  }
});
}
  // ABRIR VÍDEO

  abrirVideo(video: VideoDTO): void {

    if (this.player) {
      this.player.destroy();
      this.player = null;
    }

    this.videoSeleccionado = video;
    this.idVideoActual = video.id;
    this.esFavorito(video.id);

    setTimeout(() => {
      this.inicializarReproductor(video);
    }, 0);

  }

  // CARGAR API Y CREAR REPRODUCTOR

  async inicializarReproductor(video: VideoDTO): Promise<void> {

    const youtubeId = this.youtubeService.extraerYoutubeId(video.video.url);

    if (!youtubeId) {
      this.error = 'No se ha podido identificar el vídeo de YouTube.';
      return;
    }
      // Recuperar la última posición guardada en segundos
      const posicionInicial = Math.max(
        0,
        Math.floor(video.posicionSegundos ?? 0)
      );

      console.log('Reanudando desde el segundo:', posicionInicial);

    try {

      await this.youtubeService.cargarApiYouTube();

      if (!this.videoSeleccionado) {
        return;
      }

  this.player = this.youtubeService.crearReproductor(
    'reproductor-youtube',
    youtubeId,
    posicionInicial,
    () => this.guardarProgresoActual()
  );

    } catch (error) {

      console.error('Error al inicializar YouTube:', error);
      this.error = 'No se ha podido iniciar el reproductor.';

    }

  }
  // GUARDAR PROGRESO DEL VÍDEO

  guardarProgresoActual(): void {

    if (!this.player || this.idVideoActual === null) {
      return;
    }

    try {

      const posicion = Math.floor(this.player.getCurrentTime());
      const duracion = Math.floor(this.player.getDuration());

      if (duracion <= 0) {
        return;
      }

      this.videoService.guardarProgreso(
        this.idVideoActual,
        posicion,
        duracion
      ).subscribe({

        error: (error) => {
          console.error('Error al guardar el progreso:', error);
        }

      });

    } catch (error) {

      console.error('No se pudo obtener el progreso:', error);

    }

  }


// CERRAR REPRODUCTOR

cerrarReproductor(): void {

  if (!this.player || this.idVideoActual === null) {
    this.videoSeleccionado = null;
    return;
  }

  const id = this.idVideoActual;

  try {

    const posicion = Math.floor(this.player.getCurrentTime());
    const duracion = Math.floor(this.player.getDuration());

    if (duracion > 0) {

      this.videoService.guardarProgreso(
        id,
        posicion,
        duracion
      ).pipe(

        take(1),

        switchMap(() => this.videoService.obtenerTodos())

      ).subscribe({

        next: (datos) => {

          this.videos = datos;

          this.cdf.detectChanges();

          this.finalizarReproductor();

        },

        error: (error) => {

          console.error('Error al guardar o actualizar la biblioteca:', error);

          this.finalizarReproductor();

        }

      });

      return;

    }

  } catch (error) {

    console.error('Error al obtener el progreso:', error);

  }

  this.finalizarReproductor();

}


// FINALIZAR REPRODUCTOR

private finalizarReproductor(): void {

  if (this.player) {
    this.player.destroy();
    this.player = null;
  }

  this.videoSeleccionado = null;
  this.idVideoActual = null;

  this.cdf.detectChanges();

}
  // ELIMINAR VÍDEO

  eliminarVideo(id: number): void {
    this.videoService.eliminarVideo(id).subscribe({

      next: () => {
        this.videos = this.videos.filter(video => video.id !== id);

        if (this.idVideoActual === id) {
          this.finalizarReproductor();
        }

        console.log('Vídeo eliminado correctamente');
      },

      error: (error) => {

        console.error('Error al eliminar el vídeo:', error);
        this.mostrarMensaje('El vídeo no ha podido eliminarse', 'error');

      }

    });

  }


esFavorito(id: number): boolean {
  return this.favoritos.includes(id);
}
  // INCLUIR VÍDEO EN FAVORITOS

alternarFavorito(id: number): void {

if (this.esFavorito(id)){
 this.videoService.eliminarFavorito(id).subscribe({

      next: (resultado) => {

        if (resultado) {
          console.log('Vídeo eliminado de favoritos correctamente');
          this.favoritos = this.favoritos.filter(favorito => favorito !== id);
          this.cdf.markForCheck();

        } else {
        this.mostrarMensaje('El vídeo no ha podido incluirse en favoritos', 'error');
        }

      },

      error: (error) => {

      console.error('Error al incluir el vídeo:', error);
      this.mostrarMensaje('Error de comunicación con el servidor', 'error');

      }

    });

}else{
    this.videoService.incluirFavorito(id).subscribe({

      next: (resultado) => {

        if (resultado) {
          console.log('Vídeo incluido en favoritos correctamente');
          this.favoritos = [...this.favoritos, id];
          this.cdf.markForCheck();

        } else {
        this.mostrarMensaje('El vídeo no ha podido incluirse en favoritos', 'error');
        }

      },

      error: (error) => {

        console.error('Error al incluir el vídeo:', error);
      this.mostrarMensaje('Error de comunicación con el servidor', 'error');

      }

    });
}
  }


/**
Dialogo
**/
mostrarMensaje(
  mensaje: string,
  tipo: 'aceptar' | 'error' | 'confirmacion' = 'aceptar'
): void {
  this.mensajeDialogo = mensaje;
  this.tipoDialogo = tipo;
  this.mostrarDialogo = true;
  this.cdf.detectChanges();
}
responderDialogo(confirmado: boolean): void {
  this.mostrarDialogo = false;

  if (confirmado && this.videoSeleccionado) {
    this.eliminarVideo(this.videoSeleccionado.id);
  }
}
}
