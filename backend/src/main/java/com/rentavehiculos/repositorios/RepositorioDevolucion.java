package com.rentavehiculos.repositorios;

import com.rentavehiculos.entidades.Devolucion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepositorioDevolucion extends JpaRepository<Devolucion, Long> {

    Optional<Devolucion> findByRenta_Id(Long idRenta);

    boolean existsByRenta_Id(Long idRenta);
}