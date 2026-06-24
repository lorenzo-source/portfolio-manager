package com.portfoliomanager.service;

import com.portfoliomanager.dto.Dto.*;
import com.portfoliomanager.entity.Titolo;
import com.portfoliomanager.exception.Exceptions.*;
import com.portfoliomanager.repository.TitoloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TitoloService {

    private final TitoloRepository titoloRepository;

    public List<TitoloResponse> findAll() {
        return titoloRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TitoloResponse findById(Long id) {
        return titoloRepository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Titolo non trovato: " + id));
    }

    public List<TitoloResponse> search(String q) {
        return titoloRepository.findByNomeContainingIgnoreCaseOrTickerContainingIgnoreCase(q, q)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TitoloResponse create(TitoloRequest req) {
        if (titoloRepository.findByTicker(req.getTicker()).isPresent()) {
            throw new DuplicateResourceException("Ticker già esistente: " + req.getTicker());
        }
        Titolo t = Titolo.builder()
                .ticker(req.getTicker().toUpperCase())
                .nome(req.getNome())
                .tipoTitolo(req.getTipoTitolo())
                .mercato(req.getMercato())
                .valuta(req.getValuta())
                .settore(req.getSettore())
                .prezzoCorrente(req.getPrezzoCorrente())
                .variazioneGiornaliera(req.getVariazioneGiornaliera())
                .build();
        return toResponse(titoloRepository.save(t));
    }

    @Transactional
    public TitoloResponse update(Long id, TitoloRequest req) {
        Titolo t = titoloRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Titolo non trovato: " + id));
        t.setNome(req.getNome());
        t.setTipoTitolo(req.getTipoTitolo());
        t.setMercato(req.getMercato());
        t.setValuta(req.getValuta());
        t.setSettore(req.getSettore());
        t.setPrezzoCorrente(req.getPrezzoCorrente());
        t.setVariazioneGiornaliera(req.getVariazioneGiornaliera());
        t.setUltimoAggiornamento(java.time.LocalDateTime.now());
        return toResponse(titoloRepository.save(t));
    }

    public TitoloResponse toResponse(Titolo t) {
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
