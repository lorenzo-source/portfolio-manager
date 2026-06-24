import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Cliente, ClienteRequest, Portafoglio, PortafoglioRequest,
  Titolo, TitoloRequest, Transazione, TransazioneRequest, DashboardStats
} from '../models';

const API = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  constructor(private http: HttpClient) {}
  getAll(): Observable<Cliente[]> { return this.http.get<Cliente[]>(`${API}/clienti`); }
  getById(id: number): Observable<Cliente> { return this.http.get<Cliente>(`${API}/clienti/${id}`); }
  search(q: string): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(`${API}/clienti/search`, { params: new HttpParams().set('q', q) });
  }
  create(req: ClienteRequest): Observable<Cliente> { return this.http.post<Cliente>(`${API}/clienti`, req); }
  update(id: number, req: ClienteRequest): Observable<Cliente> { return this.http.put<Cliente>(`${API}/clienti/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${API}/clienti/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class PortafoglioService {
  constructor(private http: HttpClient) {}
  getAll(): Observable<Portafoglio[]> { return this.http.get<Portafoglio[]>(`${API}/portafogli`); }
  getById(id: number): Observable<Portafoglio> { return this.http.get<Portafoglio>(`${API}/portafogli/${id}`); }
  getByCliente(clienteId: number): Observable<Portafoglio[]> {
    return this.http.get<Portafoglio[]>(`${API}/portafogli/cliente/${clienteId}`);
  }
  create(req: PortafoglioRequest): Observable<Portafoglio> { return this.http.post<Portafoglio>(`${API}/portafogli`, req); }
  update(id: number, req: PortafoglioRequest): Observable<Portafoglio> { return this.http.put<Portafoglio>(`${API}/portafogli/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${API}/portafogli/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class TitoloService {
  constructor(private http: HttpClient) {}
  getAll(): Observable<Titolo[]> { return this.http.get<Titolo[]>(`${API}/titoli`); }
  getById(id: number): Observable<Titolo> { return this.http.get<Titolo>(`${API}/titoli/${id}`); }
  search(q: string): Observable<Titolo[]> {
    return this.http.get<Titolo[]>(`${API}/titoli/search`, { params: new HttpParams().set('q', q) });
  }
  create(req: TitoloRequest): Observable<Titolo> { return this.http.post<Titolo>(`${API}/titoli`, req); }
  update(id: number, req: TitoloRequest): Observable<Titolo> { return this.http.put<Titolo>(`${API}/titoli/${id}`, req); }
}

@Injectable({ providedIn: 'root' })
export class TransazioneService {
  constructor(private http: HttpClient) {}
  getByPortafoglio(portafoglioId: number): Observable<Transazione[]> {
    return this.http.get<Transazione[]>(`${API}/transazioni/portafoglio/${portafoglioId}`);
  }
  getByCliente(clienteId: number): Observable<Transazione[]> {
    return this.http.get<Transazione[]>(`${API}/transazioni/cliente/${clienteId}`);
  }
  execute(req: TransazioneRequest): Observable<Transazione> {
    return this.http.post<Transazione>(`${API}/transazioni`, req);
  }
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  constructor(private http: HttpClient) {}
  getStats(): Observable<DashboardStats> { return this.http.get<DashboardStats>(`${API}/dashboard`); }
}
