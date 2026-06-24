package com.portfoliomanager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "posizioni")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Posizione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portafoglio_id", nullable = false)
    @ToString.Exclude
    private Portafoglio portafoglio;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "titolo_id", nullable = false)
    private Titolo titolo;

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal quantita;

    @Column(name = "prezzo_medio_carico", precision = 15, scale = 4)
    private BigDecimal prezzoMedioCarico;

    @Column(name = "data_prima_acquisizione")
    @Builder.Default
    private LocalDateTime dataPrimaAcquisizione = LocalDateTime.now();

    @Column(name = "data_ultimo_aggiornamento")
    @Builder.Default
    private LocalDateTime dataUltimoAggiornamento = LocalDateTime.now();

    // Calcoli derivati
    public BigDecimal getValoreAttuale() {
        if (titolo.getPrezzoCorrente() == null) return BigDecimal.ZERO;
        return quantita.multiply(titolo.getPrezzoCorrente());
    }

    public BigDecimal getCostoTotale() {
        if (prezzoMedioCarico == null) return BigDecimal.ZERO;
        return quantita.multiply(prezzoMedioCarico);
    }

    public BigDecimal getPlusvalenzaLordaAssoluta() {
        return getValoreAttuale().subtract(getCostoTotale());
    }

    public BigDecimal getPlusvalenzaLordaPercentuale() {
        BigDecimal costo = getCostoTotale();
        if (costo.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return getPlusvalenzaLordaAssoluta()
                .divide(costo, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
}
