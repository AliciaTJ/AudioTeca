
import { VideoMetadata } from './video-metadata';

export interface VideoDTO {
id: number;
  video: VideoMetadata;
  posicionSegundos: number;
  actualizadoEn: string | null;
  tipo: string;
}
