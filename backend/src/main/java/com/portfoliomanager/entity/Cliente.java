package com.portfoliomanager.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clienti")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Il nome è obbligatorio")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "Il cognome è obbligatorio")
    @Column(nullable = false)
    private String cognome;

    @Email(message = "Email non valida")
    @NotBlank(message = "L'email è obbligatoria")
    @Column(nullable = false, unique = true)
    private String email;

    @Pattern(
            regexp = "^[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]$",
            message = "Codice fiscale non valido"
    )
    @Column(name = "codice_fiscale", unique = true)
    private String codiceFiscale;

    private String telefono;

    @Column(name = "data_nascita")
    private LocalDate dataNascita;

    @Enumerated(EnumType.STRING)
    @Column(name = "profilo_rischio")
    @Builder.Default
    private ProfiloRischio profiloRischio = ProfiloRischio.MODERATO;

    @Column(name = "data_registrazione")
    @Builder.Default
    private LocalDateTime dataRegistrazione = LocalDateTime.now();

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Portafoglio> portafogli = new ArrayList<>();

    public enum ProfiloRischio {
        CONSERVATIVO, MODERATO, AGGRESSIVO
    }
}
