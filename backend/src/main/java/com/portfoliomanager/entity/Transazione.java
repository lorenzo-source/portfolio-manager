package com.portfoliomanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transazioni")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transazione {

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

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_operazione", nullable = false)
    private TipoOperazione tipoOperazione;

    @Column(nullable = false, precision = 15, scale = 4)
    @Positive
    private BigDecimal quantita;

    @Column(name = "prezzo_unitario", nullable = false, precision = 15, scale = 4)
    @Positive
    private BigDecimal prezzoUnitario;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal commissioni = BigDecimal.ZERO;

    @Column(name = "data_operazione")
    @Builder.Default
    private LocalDateTime dataOperazione = LocalDateTime.now();

    private String note;

    public BigDecimal getControvalore() {
        return quantita.multiply(prezzoUnitario).add(commissioni);
    }

    public enum TipoOperazione {
        ACQUISTO, VENDITA, DIVIDENDO, CEDOLA
    }
}
