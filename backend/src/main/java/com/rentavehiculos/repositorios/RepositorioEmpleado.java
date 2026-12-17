package com.rentavehiculos.repositorios;

import com.rentavehiculos.entidades.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RepositorioEmpleado extends JpaRepository<Empleado, Long> {

    Optional<Empleado> findByNumeroEmpleado(String numeroEmpleado);

    Optional<Empleado> findByNumeroEmpleadoAndActivoTrue(
            String numeroEmpleado
    );

    boolean existsByNumeroEmpleado(String numeroEmpleado);
}