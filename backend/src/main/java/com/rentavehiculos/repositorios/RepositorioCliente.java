package com.rentavehiculos.repositorios;

import com.rentavehiculos.entidades.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepositorioCliente extends JpaRepository<Cliente, Long> {

    List<Cliente> findByActivoTrue();

    List<Cliente> findByNombreCompletoContainingIgnoreCase(
            String nombreCompleto
    );
}