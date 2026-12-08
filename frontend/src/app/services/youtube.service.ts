
import { Injectable } from '@angular/core';

declare var YT: any;

@Injectable({
  providedIn: 'root'
})
export class YouTubeService {

  cargarApiYouTube(): Promise<void> {

    return new Promise((resolve, reject) => {

      if (typeof YT !== 'undefined' && YT.Player) {
        resolve();
        return;
      }

      const ventana = window as any;
      const callbackAnterior = ventana.onYouTubeIframeAPIReady;

      ventana.onYouTubeIframeAPIReady = () => {

        if (typeof callbackAnterior === 'function') {
          callbackAnterior();
        }

        resolve();
      };

      const scriptExistente = document.querySelector(
        'script[src="https://www.youtube.com/iframe_api"]'
      );

      if (!scriptExistente) {

        const script = document.createElement('script');
        script.src = 'https://www.youtube.com/iframe_api';

        script.onerror = () => {
          reject(new Error('No se pudo cargar la API de YouTube'));
        };

        document.body.appendChild(script);
      }
    });
  }

  extraerYoutubeId(url: string): string | null {

    if (!url) {
      return null;
    }

    try {

      const direccion = new URL(url);
      const host = direccion.hostname.replace(/^www\./, '');

      if (host === 'youtu.be') {
        return direccion.pathname.split('/').filter(Boolean)[0] ?? null;
      }

      if (
        host === 'youtube.com' ||
        host === 'm.youtube.com' ||
        host === 'youtube-nocookie.com'
      ) {

        if (direccion.pathname === '/watch') {
          return direccion.searchParams.get('v');
        }

        const coincidencia = direccion.pathname.match(
          /^\/(?:embed|shorts)\/([^/?]+)/
        );

        return coincidencia?.[1] ?? null;
      }

      return null;

    } catch (error) {
      console.error('URL de YouTube inválida:', url, error);
      return null;
    }
  }

  crearReproductor(
    elemento: string,
    videoId: string,
    posicionInicial: number,
    alPausar: () => void
  ): any {

    return new YT.Player(elemento, {

      videoId: videoId,

      playerVars: {
        autoplay: 1,
        controls: 1,
        rel: 0,
        start: posicionInicial
      },

      events: {
        onStateChange: (evento: any) => {

          if (evento.data === YT.PlayerState.PAUSED) {
            alPausar();
          }

        }
      }

    });
  }
}
