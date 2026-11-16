import { Component, ChangeDetectorRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { VideoService } from '../../services/video.service';
import { Dialogo } from '../../shared/dialogo/dialogo';
import { NgIf, NgClass,CommonModule  } from '@angular/common';

@Component({
  selector: 'app-inicio',
  standalone: true,
  imports: [RouterLink, Dialogo,CommonModule],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css'
})
export class InicioComponent {

   url ="";
mensajeDialogo: string = '';
mostrarDialogo: boolean = false;
tipoDialogo: 'aceptar' | 'error' | 'confirmacion' = 'aceptar';
  constructor(
    private videoService: VideoService,
      private cdf: ChangeDetectorRef
    ){}

    incluirVideo(url : string, categoria : string) : void {
    this.videoService.incluirVideo(url, categoria).subscribe({
    next:()=> {
        this.mostrarMensaje('El video se ha incluido en la biblioteca', 'aceptar');

    },
    error: (error) => {
          console.error('Error al incluir el vídeo:', error);
            this.mostrarMensaje('El video no ha podido ser incluido', 'error');

    }


    });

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
}
