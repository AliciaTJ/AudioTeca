import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Video } from '../models/video';
import { VideoDTO } from '../models/video-dto';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class VideoService {

private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  obtenerTodos(): Observable<VideoDTO[]> {
    return this.http.get<VideoDTO[]>(this.apiUrl);
  }

  obtenerPorTipo(tipo: string): Observable<VideoDTO[]> {
    return this.http.get<VideoDTO[]>(
      `${this.apiUrl}/buscar/tipo`,
      {
        params: { tipo: tipo }
      }
    );
  }


eliminarVideo(id: number): Observable<void> {
  return this.http.delete<void>(
    `${this.apiUrl}/eliminar`,
    {
      params: {
        id: id
      }
    }
  );
}

  incluirVideo(url: string, categoria: string): Observable<void> {
    return this.http.get<void>(
      `${this.apiUrl}/guardarYoutube`,
      {
        params: { url: url , categoria: categoria}
      }
    );
  }


incluirFavorito(idVideo: number): Observable<boolean> {
  return this.http.post<boolean>(
    `${this.apiUrl}/favorito/incluir`,
    null,
    {
      params: {
        idVideo: idVideo
      }
    }
  );
}

eliminarFavorito(idVideo: number): Observable<boolean> {
  return this.http.delete<boolean>(
    `${this.apiUrl}/favorito/eliminar`,

    {
      params: {
        idVideo: idVideo
      }
    }
  );
}

  obtenerFavoritos(): Observable<VideoDTO[]> {
    return this.http.get<VideoDTO[]>(
      `${this.apiUrl}/favoritos`,
      {
        params: {  }
      }
    );
  }

  obtenerSeguirViendo(): Observable<VideoDTO[]> {
    return this.http.get<VideoDTO[]>(
      `${this.apiUrl}/seguirviendo`,
      {
        params: {  }
      }
    );
  }


guardarProgreso(
  idVideo: number,
  posicion: number,
  duracion: number
): Observable<any> {

  return this.http.post(
    `${this.apiUrl}/progreso`,
    null,
    {
      params: {
        idVideo: idVideo.toString(),
        posicion: posicion.toString(),
        duracion: duracion.toString()
      }
    }
  );
}
}
