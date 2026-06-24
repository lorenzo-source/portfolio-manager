package com.portfoliomanager.controller;

import com.portfoliomanager.dto.Dto.*;
import com.portfoliomanager.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ─── CLIENTE CONTROLLER ──────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/clienti")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    public List<ClienteResponse> findAll() { return clienteService.findAll(); }

    @GetMapping("/{id}")
    public ClienteResponse findById(@PathVariable Long id) { return clienteService.findById(id); }

    @GetMapping("/search")
    public List<ClienteResponse> search(@RequestParam String q) { return clienteService.search(q); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse create(@Valid @RequestBody ClienteRequest req) { return clienteService.create(req); }

    @PutMapping("/{id}")
    public ClienteResponse update(@PathVariable Long id, @Valid @RequestBody ClienteRequest req) {
        return clienteService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { clienteService.delete(id); }
}

// ─── PORTAFOGLIO CONTROLLER ──────────────────────────────────────────────────

@RestController
@RequestMapping("/api/portafogli")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
class PortafoglioController {

    private final PortafoglioService portafoglioService;

    @GetMapping
    public List<PortafoglioResponse> findAll() { return portafoglioService.findAll(); }

    @GetMapping("/{id}")
    public PortafoglioResponse findById(@PathVariable Long id) { return portafoglioService.findById(id); }

    @GetMapping("/cliente/{clienteId}")
    public List<PortafoglioResponse> findByCliente(@PathVariable Long clienteId) {
        return portafoglioService.findByCliente(clienteId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PortafoglioResponse create(@Valid @RequestBody PortafoglioRequest req) {
        return portafoglioService.create(req);
    }

    @PutMapping("/{id}")
    public PortafoglioResponse update(@PathVariable Long id, @Valid @RequestBody PortafoglioRequest req) {
        return portafoglioService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { portafoglioService.delete(id); }
}

// ─── TITOLO CONTROLLER ───────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/titoli")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
class TitoloController {

    private final TitoloService titoloService;

    @GetMapping
    public List<TitoloResponse> findAll() { return titoloService.findAll(); }

    @GetMapping("/{id}")
    public TitoloResponse findById(@PathVariable Long id) { return titoloService.findById(id); }

    @GetMapping("/search")
    public List<TitoloResponse> search(@RequestParam String q) { return titoloService.search(q); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TitoloResponse create(@Valid @RequestBody TitoloRequest req) { return titoloService.create(req); }

    @PutMapping("/{id}")
    public TitoloResponse update(@PathVariable Long id, @Valid @RequestBody TitoloRequest req) {
        return titoloService.update(id, req);
    }
}

// ─── TRANSAZIONE CONTROLLER ──────────────────────────────────────────────────

@RestController
@RequestMapping("/api/transazioni")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
class TransazioneController {

    private final TransazioneService transazioneService;

    @GetMapping("/portafoglio/{portafoglioId}")
    public List<TransazioneResponse> findByPortafoglio(@PathVariable Long portafoglioId) {
        return transazioneService.findByPortafoglio(portafoglioId);
    }

    @GetMapping("/cliente/{clienteId}")
    public List<TransazioneResponse> findByCliente(@PathVariable Long clienteId) {
        return transazioneService.findByCliente(clienteId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransazioneResponse execute(@Valid @RequestBody TransazioneRequest req) {
        return transazioneService.execute(req);
    }
}

// ─── DASHBOARD CONTROLLER ────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public DashboardStats getStats() { return dashboardService.getStats(); }
}
