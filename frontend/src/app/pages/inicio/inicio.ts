import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { VideoService } from '../../services/video.service';


@Component({
  selector: 'app-inicio',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './inicio.html',
  styleUrl: './inicio.css'
})
export class InicioComponent {

   url ="";

  constructor(
    private videoService: VideoService
    ){}

    incluirVideo(url : string, categoria : string) : void {
    this.videoService.incluirVideo(url, categoria).subscribe({
    next:()=> {
        alert("El video ha sido incluido en la biblioteca");
    },
    error: (error) => {
          console.error('Error al incluir el vídeo:', error);
          alert ("El video no ha podido ser incluido")
    }


    });

    }

}
