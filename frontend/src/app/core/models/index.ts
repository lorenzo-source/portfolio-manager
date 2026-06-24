// models/index.ts

export type ProfiloRischio = 'CONSERVATIVO' | 'MODERATO' | 'AGGRESSIVO';
export type StatoPortafoglio = 'ATTIVO' | 'SOSPESO' | 'CHIUSO';
export type TipoTitolo = 'AZIONE' | 'OBBLIGAZIONE' | 'ETF' | 'FONDO' | 'MATERIA_PRIMA' | 'VALUTA';
export type TipoOperazione = 'ACQUISTO' | 'VENDITA' | 'DIVIDENDO' | 'CEDOLA';

export interface Cliente {
  id: number;
  nome: string;
  cognome: string;
  email: string;
  codiceFiscale?: string;
  telefono?: string;
  dataNascita?: string;
  profiloRischio: ProfiloRischio;
  dataRegistrazione: string;
  numeroPortafogli: number;
  valoreTotalePortafogli: number;
}

export interface Portafoglio {
  id: number;
  nome: string;
  descrizione?: string;
  clienteId: number;
  clienteNomeCompleto: string;
  dataCreazione: string;
  valoreIniziale: number;
  valoreAttuale: number;
  plusvalenzaLorda: number;
  plusvalenzaPercentuale: number;
  stato: StatoPortafoglio;
  numeroPosizioni: number;
  posizioni: Posizione[];
}

export interface Titolo {
  id: number;
  ticker: string;
  nome: string;
  tipoTitolo: TipoTitolo;
  mercato?: string;
  valuta?: string;
  settore?: string;
  prezzoCorrente: number;
  variazioneGiornaliera: number;
  ultimoAggiornamento: string;
}

export interface Posizione {
  id: number;
  titolo: Titolo;
  quantita: number;
  prezzoMedioCarico: number;
  valoreAttuale: number;
  costoTotale: number;
  plusvalenzaLordaAssoluta: number;
  plusvalenzaLordaPercentuale: number;
  dataPrimaAcquisizione: string;
}

export interface Transazione {
  id: number;
  portafoglioId: number;
  portafoglioNome: string;
  titolo: Titolo;
  tipoOperazione: TipoOperazione;
  quantita: number;
  prezzoUnitario: number;
  commissioni: number;
  controvalore: number;
  dataOperazione: string;
  note?: string;
}

export interface DashboardStats {
  totaleClienti: number;
  totalePortafogli: number;
  valoreGestito: number;
  plusvalenzaTotale: number;
  plusvalenzaPercentualMedia: number;
  top5Portafogli: Portafoglio[];
  titoliBestPerformance: Titolo[];
}

// Request models
export interface ClienteRequest {
  nome: string;
  cognome: string;
  email: string;
  codiceFiscale?: string;
  telefono?: string;
  dataNascita?: string;
  profiloRischio?: ProfiloRischio;
}

export interface PortafoglioRequest {
  nome: string;
  descrizione?: string;
  clienteId: number;
  valoreIniziale?: number;
  stato?: StatoPortafoglio;
}

export interface TitoloRequest {
  ticker: string;
  nome: string;
  tipoTitolo?: TipoTitolo;
  mercato?: string;
  valuta?: string;
  settore?: string;
  prezzoCorrente?: number;
  variazioneGiornaliera?: number;
}

export interface TransazioneRequest {
  portafoglioId: number;
  titoloId: number;
  tipoOperazione: TipoOperazione;
  quantita: number;
  prezzoUnitario: number;
  commissioni?: number;
  note?: string;
}
