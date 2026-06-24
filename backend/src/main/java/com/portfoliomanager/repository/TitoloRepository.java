package com.portfoliomanager.repository;
import com.portfoliomanager.entity.Titolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List; import java.util.Optional;

@Repository
public interface TitoloRepository extends JpaRepository<Titolo, Long> {
    Optional<Titolo> findByTicker(String ticker);
    List<Titolo> findByNomeContainingIgnoreCaseOrTickerContainingIgnoreCase(String nome, String ticker);
}
