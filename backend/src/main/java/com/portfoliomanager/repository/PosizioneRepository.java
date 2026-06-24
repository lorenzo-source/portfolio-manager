package com.portfoliomanager.repository;
import com.portfoliomanager.entity.Posizione;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List; import java.util.Optional;

@Repository
public interface PosizioneRepository extends JpaRepository<Posizione, Long> {
    List<Posizione> findByPortafoglioId(Long portafoglioId);
    Optional<Posizione> findByPortafoglioIdAndTitoloId(Long portafoglioId, Long titoloId);
}
