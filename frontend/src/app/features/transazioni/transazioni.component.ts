// transazioni.component.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { TransazioneService, PortafoglioService, TitoloService } from '../../core/services/api.service';
import { Transazione, Portafoglio, Titolo } from '../../core/models';

@Component({
  selector: 'app-transazioni',
  templateUrl: './transazioni.component.html',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule]
})
export class TransazioniComponent implements OnInit {
  transazioni: Transazione[] = [];
  portafogli: Portafoglio[] = [];
  titoli: Titolo[] = [];
  selectedPortafoglioId?: number;
  showModal = false;
  form: FormGroup;
  tipiOp = ['ACQUISTO', 'VENDITA', 'DIVIDENDO', 'CEDOLA'];

  constructor(
    private svc: TransazioneService,
    private portSvc: PortafoglioService,
    private titSvc: TitoloService,
    private fb: FormBuilder
  ) {
    this.form = this.fb.group({
      portafoglioId: [null, Validators.required],
      titoloId: [null, Validators.required],
      tipoOperazione: ['ACQUISTO', Validators.required],
      quantita: [null, [Validators.required, Validators.min(0.0001)]],
      prezzoUnitario: [null, [Validators.required, Validators.min(0)]],
      commissioni: [0],
      note: ['']
    });
  }

  ngOnInit() {
    this.portSvc.getAll().subscribe(p => { this.portafogli = p; if (p.length) { this.selectedPortafoglioId = p[0].id; this.loadTx(); } });
    this.titSvc.getAll().subscribe(t => this.titoli = t);
  }

  loadTx() {
    if (!this.selectedPortafoglioId) return;
    this.svc.getByPortafoglio(this.selectedPortafoglioId).subscribe(t => this.transazioni = t);
  }

  openCreate() {
    this.form.reset({ tipoOperazione: 'ACQUISTO', commissioni: 0 });
    this.showModal = true;
  }

  save() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.svc.execute(this.form.value).subscribe({ next: () => { this.showModal = false; this.loadTx(); } });
  }

  tipoBadge(t: string) {
    return { ACQUISTO: 'badge-green', VENDITA: 'badge-red', DIVIDENDO: 'badge-gold', CEDOLA: 'badge-gold' }[t] || 'badge-gray';
  }
}
