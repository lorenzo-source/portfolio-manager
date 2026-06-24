package com.portfoliomanager.dto;

import com.portfoliomanager.entity.Cliente;
import com.portfoliomanager.entity.Portafoglio;
import com.portfoliomanager.entity.Titolo;
import com.portfoliomanager.entity.Transazione;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ─── CLIENTE ────────────────────────────────────────────────────────────────

public class Dto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ClienteRequest {
        @NotBlank private String nome;
        @NotBlank private String cognome;
        @Email @NotBlank private String email;
        private String codiceFiscale;
        private String telefono;
        private LocalDate dataNascita;
        private Cliente.ProfiloRischio profiloRischio;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ClienteResponse {
        private Long id;
        private String nome;
        private String cognome;
        private String email;
        private String codiceFiscale;
        private String telefono;
        private LocalDate dataNascita;
        private Cliente.ProfiloRischio profiloRischio;
        private LocalDateTime dataRegistrazione;
        private int numeroPortafogli;
        private BigDecimal valoreTotalePortafogli;
    }

    // ─── PORTAFOGLIO ────────────────────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PortafoglioRequest {
        @NotBlank private String nome;
        private String descrizione;
        @NotNull private Long clienteId;
        private BigDecimal valoreIniziale;
        private Portafoglio.StatoPortafoglio stato;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PortafoglioResponse {
        private Long id;
        private String nome;
        private String descrizione;
        private Long clienteId;
        private String clienteNomeCompleto;
        private LocalDateTime dataCreazione;
        private BigDecimal valoreIniziale;
        private BigDecimal valoreAttuale;
        private BigDecimal plusvalenzaLorda;
        private BigDecimal plusvalenzaPercentuale;
        private Portafoglio.StatoPortafoglio stato;
        private int numeroPosizioni;
        private List<PosizioneResponse> posizioni;
    }

    // ─── TITOLO ─────────────────────────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TitoloRequest {
        @NotBlank private String ticker;
        @NotBlank private String nome;
        private Titolo.TipoTitolo tipoTitolo;
        private String mercato;
        private String valuta;
        private String settore;
        private BigDecimal prezzoCorrente;
        private BigDecimal variazioneGiornaliera;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TitoloResponse {
        private Long id;
        private String ticker;
        private String nome;
        private Titolo.TipoTitolo tipoTitolo;
        private String mercato;
        private String valuta;
        private String settore;
        private BigDecimal prezzoCorrente;
        private BigDecimal variazioneGiornaliera;
        private LocalDateTime ultimoAggiornamento;
    }

    // ─── POSIZIONE ──────────────────────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PosizioneResponse {
        private Long id;
        private TitoloResponse titolo;
        private BigDecimal quantita;
        private BigDecimal prezzoMedioCarico;
        private BigDecimal valoreAttuale;
        private BigDecimal costoTotale;
        private BigDecimal plusvalenzaLordaAssoluta;
        private BigDecimal plusvalenzaLordaPercentuale;
        private LocalDateTime dataPrimaAcquisizione;
    }

    // ─── TRANSAZIONE ────────────────────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TransazioneRequest {
        @NotNull private Long portafoglioId;
        @NotNull private Long titoloId;
        @NotNull private Transazione.TipoOperazione tipoOperazione;
        @NotNull @Positive private BigDecimal quantita;
        @NotNull @Positive private BigDecimal prezzoUnitario;
        private BigDecimal commissioni;
        private String note;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TransazioneResponse {
        private Long id;
        private Long portafoglioId;
        private String portafoglioNome;
        private TitoloResponse titolo;
        private Transazione.TipoOperazione tipoOperazione;
        private BigDecimal quantita;
        private BigDecimal prezzoUnitario;
        private BigDecimal commissioni;
        private BigDecimal controvalore;
        private LocalDateTime dataOperazione;
        private String note;
    }

    // ─── DASHBOARD ──────────────────────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DashboardStats {
        private int totaleClienti;
        private int totalePortafogli;
        private BigDecimal valoreGestito;
        private BigDecimal plusvalenzaTotale;
        private BigDecimal plusvalenzaPercentualMedia;
        private List<PortafoglioResponse> top5Portafogli;
        private List<TitoloResponse> titoliBestPerformance;
    }
}
