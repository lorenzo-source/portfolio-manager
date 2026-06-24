package com.portfoliomanager.service;

import com.portfoliomanager.dto.Dto.*;
import com.portfoliomanager.entity.*;
import com.portfoliomanager.exception.Exceptions.*;
import com.portfoliomanager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransazioneService {

    private final TransazioneRepository transazioneRepository;
    private final PortafoglioRepository portafoglioRepository;
    private final TitoloRepository titoloRepository;
    private final PosizioneRepository posizioneRepository;

    public List<TransazioneResponse> findByPortafoglio(Long portafoglioId) {
        return transazioneRepository.findByPortafoglioIdOrderByDataOperazioneDesc(portafoglioId)
                .stream().map(this::toResponse).toList();
    }

    public List<TransazioneResponse> findByCliente(Long clienteId) {
        return transazioneRepository.findByClienteIdOrderByDataDesc(clienteId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TransazioneResponse execute(TransazioneRequest req) {
        Portafoglio portafoglio = portafoglioRepository.findById(req.getPortafoglioId())
                .orElseThrow(() -> new ResourceNotFoundException("Portafoglio non trovato"));
        Titolo titolo = titoloRepository.findById(req.getTitoloId())
                .orElseThrow(() -> new ResourceNotFoundException("Titolo non trovato"));

        if (portafoglio.getStato() != Portafoglio.StatoPortafoglio.ATTIVO) {
            throw new BusinessException("Impossibile operare su un portafoglio non attivo");
        }

        Transazione tx = Transazione.builder()
                .portafoglio(portafoglio)
                .titolo(titolo)
                .tipoOperazione(req.getTipoOperazione())
                .quantita(req.getQuantita())
                .prezzoUnitario(req.getPrezzoUnitario())
                .commissioni(req.getCommissioni() != null ? req.getCommissioni() : BigDecimal.ZERO)
                .note(req.getNote())
                .build();

        aggiornaPosizioneDopoTransazione(portafoglio, titolo, req);

        return toResponse(transazioneRepository.save(tx));
    }

    private void aggiornaPosizioneDopoTransazione(Portafoglio portafoglio, Titolo titolo, TransazioneRequest req) {
        var posizioneOpt = posizioneRepository.findByPortafoglioIdAndTitoloId(portafoglio.getId(), titolo.getId());

        if (req.getTipoOperazione() == Transazione.TipoOperazione.ACQUISTO) {
            if (posizioneOpt.isPresent()) {
                Posizione pos = posizioneOpt.get();
                BigDecimal nuovaQuantita = pos.getQuantita().add(req.getQuantita());
                BigDecimal nuovoCosto = pos.getCostoTotale().add(req.getQuantita().multiply(req.getPrezzoUnitario()));
                pos.setPrezzoMedioCarico(nuovoCosto.divide(nuovaQuantita, 4, RoundingMode.HALF_UP));
                pos.setQuantita(nuovaQuantita);
                posizioneRepository.save(pos);
            } else {
                Posizione nuovaPosizione = Posizione.builder()
                        .portafoglio(portafoglio)
                        .titolo(titolo)
                        .quantita(req.getQuantita())
                        .prezzoMedioCarico(req.getPrezzoUnitario())
                        .build();
                posizioneRepository.save(nuovaPosizione);
            }
        } else if (req.getTipoOperazione() == Transazione.TipoOperazione.VENDITA) {
            Posizione pos = posizioneOpt
                    .orElseThrow(() -> new BusinessException("Non hai posizioni su " + titolo.getTicker()));
            if (pos.getQuantita().compareTo(req.getQuantita()) < 0) {
                throw new BusinessException("Quantità disponibile insufficiente: " + pos.getQuantita());
            }
            BigDecimal nuovaQuantita = pos.getQuantita().subtract(req.getQuantita());
            if (nuovaQuantita.compareTo(BigDecimal.ZERO) == 0) {
                posizioneRepository.delete(pos);
            } else {
                pos.setQuantita(nuovaQuantita);
                posizioneRepository.save(pos);
            }
        }
    }

    private TransazioneResponse toResponse(Transazione t) {
        Titolo titolo = t.getTitolo();
        return TransazioneResponse.builder()
                .id(t.getId())
                .portafoglioId(t.getPortafoglio().getId())
                .portafoglioNome(t.getPortafoglio().getNome())
                .titolo(TitoloResponse.builder()
                        .id(titolo.getId()).ticker(titolo.getTicker()).nome(titolo.getNome())
                        .tipoTitolo(titolo.getTipoTitolo()).mercato(titolo.getMercato())
                        .valuta(titolo.getValuta()).prezzoCorrente(titolo.getPrezzoCorrente())
                        .variazioneGiornaliera(titolo.getVariazioneGiornaliera())
                        .build())
                .tipoOperazione(t.getTipoOperazione())
                .quantita(t.getQuantita())
                .prezzoUnitario(t.getPrezzoUnitario())
                .commissioni(t.getCommissioni())
                .controvalore(t.getControvalore())
                .dataOperazione(t.getDataOperazione())
                .note(t.getNote())
                .build();
    }
}
