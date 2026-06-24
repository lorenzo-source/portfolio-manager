package com.portfoliomanager.repository;

import com.portfoliomanager.entity.Portafoglio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PortafoglioRepository extends JpaRepository<Portafoglio, Long> {
    List<Portafoglio> findByClienteId(Long clienteId);
    List<Portafoglio> findByClienteIdAndStato(Long clienteId, Portafoglio.StatoPortafoglio stato);
}
