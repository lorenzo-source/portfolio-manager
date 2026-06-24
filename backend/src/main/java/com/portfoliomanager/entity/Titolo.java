package com.portfoliomanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "titoli")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Titolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Il ticker è obbligatorio")
    @Column(nullable = false, unique = true, length = 10)
    private String ticker;

    @NotBlank(message = "Il nome è obbligatorio")
    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_titolo")
    private TipoTitolo tipoTitolo;

    private String mercato;
    private String valuta;
    private String settore;

    @Column(name = "prezzo_corrente", precision = 15, scale = 4)
    private BigDecimal prezzoCorrente;

    @Column(name = "variazione_giornaliera", precision = 8, scale = 4)
    private BigDecimal variazioneGiornaliera;

    @Column(name = "ultimo_aggiornamento")
    @Builder.Default
    private LocalDateTime ultimoAggiornamento = LocalDateTime.now();

    public enum TipoTitolo {
        AZIONE, OBBLIGAZIONE, ETF, FONDO, MATERIA_PRIMA, VALUTA
    }
}
