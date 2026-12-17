package com.rentavehiculos.repositorios;

import com.rentavehiculos.entidades.Vehiculo;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepositorioVehiculo extends JpaRepository<Vehiculo, Long> {

    List<Vehiculo> findByActivoTrue();

    List<Vehiculo> findByEstadoAndActivoTrue(String estado);

    Optional<Vehiculo> findByPlaca(String placa);

    boolean existsByPlaca(String placa);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehiculo v WHERE v.id = :idVehiculo")
    Optional<Vehiculo> buscarPorIdConBloqueo(
            @Param("idVehiculo") Long idVehiculo
    );
}