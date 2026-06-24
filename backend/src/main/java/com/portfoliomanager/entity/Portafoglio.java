package com.portfoliomanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "portafogli")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Portafoglio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Il nome del portafoglio è obbligatorio")
    @Column(nullable = false)
    private String nome;

    private String descrizione;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    @ToString.Exclude
    private Cliente cliente;

    @Column(name = "data_creazione")
    @Builder.Default
    private LocalDateTime dataCreazione = LocalDateTime.now();

    @Column(name = "valore_iniziale", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal valoreIniziale = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatoPortafoglio stato = StatoPortafoglio.ATTIVO;

    @OneToMany(mappedBy = "portafoglio", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Posizione> posizioni = new ArrayList<>();

    @OneToMany(mappedBy = "portafoglio", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Transazione> transazioni = new ArrayList<>();

    public enum StatoPortafoglio {
        ATTIVO, SOSPESO, CHIUSO
    }
}
