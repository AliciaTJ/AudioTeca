package com.multimedia.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import com.multimedia.entity.Tipo;
import com.multimedia.entity.Video;


@Repository
public interface VideoRepository extends JpaRepository <Video, Long>{
List<Video> findByTitulo (String titulo);
List<Video> findByDuracion (int duracion);
List <Video> findByTipo (Tipo tipo);
Optional<Video> findByUrl(String url);

@Query(
"Select v from Video v where v.tipo ='OTROS' or v.tipo IS NULL")
List<Video> buscarOtrosOSinCategoria();

}
