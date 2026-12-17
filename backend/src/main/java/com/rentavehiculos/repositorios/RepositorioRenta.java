package com.rentavehiculos.repositorios;

import com.rentavehiculos.entidades.Renta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RepositorioRenta extends JpaRepository<Renta, Long> {

    List<Renta> findByEstado(String estado);

    List<Renta> findByCliente_Id(Long idCliente);

    List<Renta> findByVehiculo_Id(Long idVehiculo);

    Optional<Renta> findByVehiculo_IdAndEstado(
            Long idVehiculo,
            String estado
    );

    boolean existsByVehiculo_IdAndEstado(
            Long idVehiculo,
            String estado
    );

    long countByEstado(String estado);
}