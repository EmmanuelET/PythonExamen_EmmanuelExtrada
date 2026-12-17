package com.rentavehiculos.repositorios;

import com.rentavehiculos.entidades.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RepositorioCategoria extends JpaRepository<Categoria, Long> {

    List<Categoria> findByActivoTrue();

    Optional<Categoria> findByNombreIgnoreCase(String nombre);
}