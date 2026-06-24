package com.portfoliomanager.repository;

import com.portfoliomanager.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByEmail(String email);
    Optional<Cliente> findByCodiceFiscale(String codiceFiscale);
    List<Cliente> findByNomeContainingIgnoreCaseOrCognomeContainingIgnoreCase(String nome, String cognome);

    @Query("SELECT c FROM Cliente c LEFT JOIN FETCH c.portafogli WHERE c.id = :id")
    Optional<Cliente> findByIdWithPortafogli(Long id);
}
