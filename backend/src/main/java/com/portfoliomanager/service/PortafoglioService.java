package com.portfoliomanager.service;

import com.portfoliomanager.dto.Dto.*;
import com.portfoliomanager.entity.*;
import com.portfoliomanager.exception.Exceptions.*;
import com.portfoliomanager.repository.ClienteRepository;
import com.portfoliomanager.repository.PortafoglioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortafoglioService {

    private final PortafoglioRepository portafoglioRepository;
    private final ClienteRepository clienteRepository;

    public List<PortafoglioResponse> findAll() {
        return portafoglioRepository.findAll().stream()
                .map(this::toResponse).toList();
    }

    public List<PortafoglioResponse> findByCliente(Long clienteId) {
        return portafoglioRepository.findByClienteId(clienteId).stream()
                .map(this::toResponse).toList();
    }

    public PortafoglioResponse findById(Long id) {
        return portafoglioRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Portafoglio non trovato: " + id));
    }

    @Transactional
    public PortafoglioResponse create(PortafoglioRequest req) {
        Cliente cliente = clienteRepository.findById(req.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente non trovato: " + req.getClienteId()));
        Portafoglio p = Portafoglio.builder()
                .nome(req.getNome())
                .descrizione(req.getDescrizione())
                .cliente(cliente)
                .valoreIniziale(req.getValoreIniziale() != null ? req.getValoreIniziale() : BigDecimal.ZERO)
                .stato(req.getStato() != null ? req.getStato() : Portafoglio.StatoPortafoglio.ATTIVO)
                .build();
        return toResponse(portafoglioRepository.save(p));
    }

    @Transactional
    public PortafoglioResponse update(Long id, PortafoglioRequest req) {
        Portafoglio p = portafoglioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Portafoglio non trovato: " + id));
        p.setNome(req.getNome());
        p.setDescrizione(req.getDescrizione());
        if (req.getStato() != null) p.setStato(req.getStato());
        return toResponse(portafoglioRepository.save(p));
    }

    @Transactional
    public void delete(Long id) {
        if (!portafoglioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Portafoglio non trovato: " + id);
        }
        portafoglioRepository.deleteById(id);
    }

    public PortafoglioResponse toResponse(Portafoglio p) {
        BigDecimal valoreAttuale = p.getPosizioni().stream()
                .map(Posizione::getValoreAttuale)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal costoTotale = p.getPosizioni().stream()
                .map(Posizione::getCostoTotale)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal plusvalenza = valoreAttuale.subtract(costoTotale);
        BigDecimal plusvalenzaPerc = costoTotale.compareTo(BigDecimal.ZERO) != 0
                ? plusvalenza.divide(costoTotale, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        List<PosizioneResponse> posizioni = p.getPosizioni().stream()
                .map(this::toPosizioneResponse).toList();

        return PortafoglioResponse.builder()
                .id(p.getId())
                .nome(p.getNome())
                .descrizione(p.getDescrizione())
                .clienteId(p.getCliente().getId())
                .clienteNomeCompleto(p.getCliente().getNome() + " " + p.getCliente().getCognome())
                .dataCreazione(p.getDataCreazione())
                .valoreIniziale(p.getValoreIniziale())
                .valoreAttuale(valoreAttuale)
                .plusvalenzaLorda(plusvalenza)
                .plusvalenzaPercentuale(plusvalenzaPerc)
                .stato(p.getStato())
                .numeroPosizioni(p.getPosizioni().size())
                .posizioni(posizioni)
                .build();
    }

    private PosizioneResponse toPosizioneResponse(Posizione pos) {
        return PosizioneResponse.builder()
                .id(pos.getId())
                .titolo(toTitoloResponse(pos.getTitolo()))
                .quantita(pos.getQuantita())
                .prezzoMedioCarico(pos.getPrezzoMedioCarico())
                .valoreAttuale(pos.getValoreAttuale())
                .costoTotale(pos.getCostoTotale())
                .plusvalenzaLordaAssoluta(pos.getPlusvalenzaLordaAssoluta())
                .plusvalenzaLordaPercentuale(pos.getPlusvalenzaLordaPercentuale())
                .dataPrimaAcquisizione(pos.getDataPrimaAcquisizione())
                .build();
    }

    private TitoloResponse toTitoloResponse(Titolo t) {
        return TitoloResponse.builder()
                .id(t.getId()).ticker(t.getTicker()).nome(t.getNome())
                .tipoTitolo(t.getTipoTitolo()).mercato(t.getMercato())
                .valuta(t.getValuta()).settore(t.getSettore())
                .prezzoCorrente(t.getPrezzoCorrente())
                .variazioneGiornaliera(t.getVariazioneGiornaliera())
                .ultimoAggiornamento(t.getUltimoAggiornamento())
                .build();
    }
}
