package com.portfoliomanager.config;

import com.portfoliomanager.entity.*;
import com.portfoliomanager.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.annotation.Profile;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner  {

    private final ClienteRepository clienteRepo;
    private final PortafoglioRepository portafoglioRepo;
    private final TitoloRepository titoloRepo;
    private final PosizioneRepository posizioneRepo;
    private final TransazioneRepository transazioneRepo;

    @Override
    public void run(String... args) {
        log.info("Caricamento dati di esempio...");

        if (titoloRepo.count() > 0) {
            log.info("Dati già presenti, skip del caricamento.");
            return;
        }

        // ── Titoli ───────────────────────────────────────────────────────────
        var eni = titoloRepo.save(Titolo.builder().ticker("ENI").nome("ENI S.p.A.")
                .tipoTitolo(Titolo.TipoTitolo.AZIONE).mercato("MIL").valuta("EUR")
                .settore("Energia").prezzoCorrente(new BigDecimal("14.52"))
                .variazioneGiornaliera(new BigDecimal("1.23")).build());

        var intesa = titoloRepo.save(Titolo.builder().ticker("ISP").nome("Intesa Sanpaolo")
                .tipoTitolo(Titolo.TipoTitolo.AZIONE).mercato("MIL").valuta("EUR")
                .settore("Bancario").prezzoCorrente(new BigDecimal("3.18"))
                .variazioneGiornaliera(new BigDecimal("0.63")).build());

        var ferrari = titoloRepo.save(Titolo.builder().ticker("RACE").nome("Ferrari N.V.")
                .tipoTitolo(Titolo.TipoTitolo.AZIONE).mercato("MIL").valuta("EUR")
                .settore("Automotive").prezzoCorrente(new BigDecimal("382.50"))
                .variazioneGiornaliera(new BigDecimal("2.14")).build());

        var apple = titoloRepo.save(Titolo.builder().ticker("AAPL").nome("Apple Inc.")
                .tipoTitolo(Titolo.TipoTitolo.AZIONE).mercato("NASDAQ").valuta("USD")
                .settore("Tecnologia").prezzoCorrente(new BigDecimal("189.30"))
                .variazioneGiornaliera(new BigDecimal("-0.45")).build());

        var msci = titoloRepo.save(Titolo.builder().ticker("IWDA").nome("iShares Core MSCI World ETF")
                .tipoTitolo(Titolo.TipoTitolo.ETF).mercato("LSE").valuta("USD")
                .settore("Globale").prezzoCorrente(new BigDecimal("97.88"))
                .variazioneGiornaliera(new BigDecimal("0.31")).build());

        var btp = titoloRepo.save(Titolo.builder().ticker("BTP2028").nome("BTP Italia 2028")
                .tipoTitolo(Titolo.TipoTitolo.OBBLIGAZIONE).mercato("MOT").valuta("EUR")
                .settore("Governativo").prezzoCorrente(new BigDecimal("98.25"))
                .variazioneGiornaliera(new BigDecimal("-0.12")).build());

        // ── Clienti ──────────────────────────────────────────────────────────
        var mario = clienteRepo.save(Cliente.builder()
                .nome("Mario").cognome("Rossi").email("mario.rossi@email.it")
                .codiceFiscale("RSSMRA80A01H501Z").telefono("+39 02 1234567")
                .dataNascita(LocalDate.of(1980, 1, 1))
                .profiloRischio(Cliente.ProfiloRischio.MODERATO).build());

        var giulia = clienteRepo.save(Cliente.builder()
                .nome("Giulia").cognome("Bianchi").email("giulia.bianchi@email.it")
                .codiceFiscale("BNCGLI85B41F205X").telefono("+39 06 9876543")
                .dataNascita(LocalDate.of(1985, 2, 1))
                .profiloRischio(Cliente.ProfiloRischio.AGGRESSIVO).build());

        var luca = clienteRepo.save(Cliente.builder()
                .nome("Luca").cognome("Verdi").email("luca.verdi@email.it")
                .codiceFiscale("VRDLCU70C15L219P").telefono("+39 011 5556677")
                .dataNascita(LocalDate.of(1970, 3, 15))
                .profiloRischio(Cliente.ProfiloRischio.CONSERVATIVO).build());

        // ── Portafogli Mario ─────────────────────────────────────────────────
        var porMario1 = portafoglioRepo.save(Portafoglio.builder()
                .nome("Portafoglio Principale").descrizione("Investimenti a lungo termine")
                .cliente(mario).valoreIniziale(new BigDecimal("50000")).build());

        var porMario2 = portafoglioRepo.save(Portafoglio.builder()
                .nome("Pensione Integrativa").descrizione("Piano previdenziale")
                .cliente(mario).valoreIniziale(new BigDecimal("20000")).build());

        // ── Portafogli Giulia ─────────────────────────────────────────────────
        var porGiulia = portafoglioRepo.save(Portafoglio.builder()
                .nome("Growth Portfolio").descrizione("Alto rischio, alta crescita")
                .cliente(giulia).valoreIniziale(new BigDecimal("80000")).build());

        // ── Portafogli Luca ───────────────────────────────────────────────────
        var porLuca = portafoglioRepo.save(Portafoglio.builder()
                .nome("Portafoglio Sicuro").descrizione("Investimenti conservativi")
                .cliente(luca).valoreIniziale(new BigDecimal("100000")).build());

        // ── Posizioni ─────────────────────────────────────────────────────────
        posizioneRepo.saveAll(List.of(
            Posizione.builder().portafoglio(porMario1).titolo(eni)
                .quantita(new BigDecimal("1000")).prezzoMedioCarico(new BigDecimal("12.30")).build(),
            Posizione.builder().portafoglio(porMario1).titolo(apple)
                .quantita(new BigDecimal("50")).prezzoMedioCarico(new BigDecimal("155.00")).build(),
            Posizione.builder().portafoglio(porMario1).titolo(msci)
                .quantita(new BigDecimal("200")).prezzoMedioCarico(new BigDecimal("88.50")).build(),
            Posizione.builder().portafoglio(porMario2).titolo(btp)
                .quantita(new BigDecimal("10000")).prezzoMedioCarico(new BigDecimal("99.50")).build(),
            Posizione.builder().portafoglio(porGiulia).titolo(ferrari)
                .quantita(new BigDecimal("100")).prezzoMedioCarico(new BigDecimal("310.00")).build(),
            Posizione.builder().portafoglio(porGiulia).titolo(apple)
                .quantita(new BigDecimal("200")).prezzoMedioCarico(new BigDecimal("140.00")).build(),
            Posizione.builder().portafoglio(porGiulia).titolo(intesa)
                .quantita(new BigDecimal("5000")).prezzoMedioCarico(new BigDecimal("2.75")).build(),
            Posizione.builder().portafoglio(porLuca).titolo(btp)
                .quantita(new BigDecimal("50000")).prezzoMedioCarico(new BigDecimal("100.00")).build(),
            Posizione.builder().portafoglio(porLuca).titolo(msci)
                .quantita(new BigDecimal("300")).prezzoMedioCarico(new BigDecimal("80.00")).build()
        ));

        // ── Transazioni di esempio ────────────────────────────────────────────
        transazioneRepo.saveAll(List.of(
            Transazione.builder().portafoglio(porMario1).titolo(eni)
                .tipoOperazione(Transazione.TipoOperazione.ACQUISTO)
                .quantita(new BigDecimal("1000")).prezzoUnitario(new BigDecimal("12.30"))
                .commissioni(new BigDecimal("10.50")).dataOperazione(LocalDateTime.now().minusDays(30)).build(),
            Transazione.builder().portafoglio(porMario1).titolo(apple)
                .tipoOperazione(Transazione.TipoOperazione.ACQUISTO)
                .quantita(new BigDecimal("50")).prezzoUnitario(new BigDecimal("155.00"))
                .commissioni(new BigDecimal("12.00")).dataOperazione(LocalDateTime.now().minusDays(15)).build(),
            Transazione.builder().portafoglio(porGiulia).titolo(ferrari)
                .tipoOperazione(Transazione.TipoOperazione.ACQUISTO)
                .quantita(new BigDecimal("100")).prezzoUnitario(new BigDecimal("310.00"))
                .commissioni(new BigDecimal("25.00")).dataOperazione(LocalDateTime.now().minusDays(60)).build()
        ));

        log.info("Dati di esempio caricati con successo!");
    }
}
