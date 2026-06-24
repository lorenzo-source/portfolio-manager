package com.portfoliomanager.repository;
import com.portfoliomanager.entity.Transazione;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransazioneRepository extends JpaRepository<Transazione, Long> {
    List<Transazione> findByPortafoglioIdOrderByDataOperazioneDesc(Long portafoglioId);

    @Query("SELECT t FROM Transazione t WHERE t.portafoglio.cliente.id = :clienteId ORDER BY t.dataOperazione DESC")
    List<Transazione> findByClienteIdOrderByDataDesc(Long clienteId);
}
