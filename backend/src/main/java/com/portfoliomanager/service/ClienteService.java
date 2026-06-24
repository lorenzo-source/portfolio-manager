package com.portfoliomanager.service;

import com.portfoliomanager.dto.Dto.*;
import com.portfoliomanager.entity.Cliente;
import com.portfoliomanager.entity.Portafoglio;
import com.portfoliomanager.entity.Posizione;
import com.portfoliomanager.exception.Exceptions.*;
import com.portfoliomanager.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<ClienteResponse> findAll() {
        return clienteRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ClienteResponse findById(Long id) {
        return clienteRepository.findByIdWithPortafogli(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente non trovato con id: " + id));
    }

    public List<ClienteResponse> search(String query) {
        return clienteRepository.findByNomeContainingIgnoreCaseOrCognomeContainingIgnoreCase(query, query)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ClienteResponse create(ClienteRequest request) {
        if (clienteRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Email già registrata: " + request.getEmail());
        }
        Cliente cliente = Cliente.builder()
                .nome(request.getNome())
                .cognome(request.getCognome())
                .email(request.getEmail())
                .codiceFiscale(request.getCodiceFiscale())
                .telefono(request.getTelefono())
                .dataNascita(request.getDataNascita())
                .profiloRischio(request.getProfiloRischio() != null
                        ? request.getProfiloRischio() : Cliente.ProfiloRischio.MODERATO)
                .build();
        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse update(Long id, ClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente non trovato con id: " + id));
        cliente.setNome(request.getNome());
        cliente.setCognome(request.getCognome());
        cliente.setEmail(request.getEmail());
        cliente.setCodiceFiscale(request.getCodiceFiscale());
        cliente.setTelefono(request.getTelefono());
        cliente.setDataNascita(request.getDataNascita());
        if (request.getProfiloRischio() != null) cliente.setProfiloRischio(request.getProfiloRischio());
        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void delete(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cliente non trovato con id: " + id);
        }
        clienteRepository.deleteById(id);
    }

    private ClienteResponse toResponse(Cliente c) {
        BigDecimal valoreTotale = c.getPortafogli().stream()
                .flatMap(p -> p.getPosizioni().stream())
                .map(Posizione::getValoreAttuale)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ClienteResponse.builder()
                .id(c.getId())
                .nome(c.getNome())
                .cognome(c.getCognome())
                .email(c.getEmail())
                .codiceFiscale(c.getCodiceFiscale())
                .telefono(c.getTelefono())
                .dataNascita(c.getDataNascita())
                .profiloRischio(c.getProfiloRischio())
                .dataRegistrazione(c.getDataRegistrazione())
                .numeroPortafogli(c.getPortafogli().size())
                .valoreTotalePortafogli(valoreTotale)
                .build();
    }
}
