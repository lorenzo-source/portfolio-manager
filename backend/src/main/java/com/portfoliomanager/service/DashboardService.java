package com.portfoliomanager.service;

import com.portfoliomanager.dto.Dto.*;
import com.portfoliomanager.entity.*;
import com.portfoliomanager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final ClienteRepository clienteRepository;
    private final PortafoglioRepository portafoglioRepository;
    private final TitoloRepository titoloRepository;
    private final PortafoglioService portafoglioService;
    private final TitoloService titoloService;

    public DashboardStats getStats() {
        List<Portafoglio> tutti = portafoglioRepository.findAll();

        BigDecimal valoreGestito = tutti.stream()
                .flatMap(p -> p.getPosizioni().stream())
                .map(Posizione::getValoreAttuale)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal plusvalenza = tutti.stream()
                .flatMap(p -> p.getPosizioni().stream())
                .map(Posizione::getPlusvalenzaLordaAssoluta)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<PortafoglioResponse> top5 = tutti.stream()
                .map(portafoglioService::toResponse)
                .sorted(Comparator.comparing(PortafoglioResponse::getValoreAttuale).reversed())
                .limit(5)
                .toList();

        List<TitoloResponse> bestPerf = titoloRepository.findAll().stream()
                .filter(t -> t.getVariazioneGiornaliera() != null)
                .sorted(Comparator.comparing(Titolo::getVariazioneGiornaliera).reversed())
                .limit(5)
                .map(titoloService::toResponse)
                .toList();

        return DashboardStats.builder()
                .totaleClienti((int) clienteRepository.count())
                .totalePortafogli(tutti.size())
                .valoreGestito(valoreGestito)
                .plusvalenzaTotale(plusvalenza)
                .plusvalenzaPercentualMedia(BigDecimal.ZERO)
                .top5Portafogli(top5)
                .titoliBestPerformance(bestPerf)
                .build();
    }
}
