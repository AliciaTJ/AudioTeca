package com.multimedia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.multimedia.entity.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository <Usuario,Long > {

	
}
