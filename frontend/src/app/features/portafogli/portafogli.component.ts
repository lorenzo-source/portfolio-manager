// portafogli.component.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { PortafoglioService, ClienteService } from '../../core/services/api.service';
import { Portafoglio, Cliente } from '../../core/models';

@Component({
  selector: 'app-portafogli',
  templateUrl: './portafogli.component.html',
  styleUrls: ['./portafogli.component.scss'],
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule]
})
export class PortafogliComponent implements OnInit {
  portafogli: Portafoglio[] = [];
  clienti: Cliente[] = [];
  showModal = false;
  showDetail = false;
  editMode = false;
  selectedId?: number;
  detailPortafoglio?: Portafoglio;

  form: FormGroup;
  stati = ['ATTIVO', 'SOSPESO', 'CHIUSO'];

  constructor(
    private svc: PortafoglioService,
    private clienteSvc: ClienteService,
    private fb: FormBuilder
  ) {
    this.form = this.fb.group({
      nome: ['', Validators.required],
      descrizione: [''],
      clienteId: [null, Validators.required],
      valoreIniziale: [0],
      stato: ['ATTIVO']
    });
  }

  ngOnInit() {
    this.load();
    this.clienteSvc.getAll().subscribe(c => this.clienti = c);
  }

  load() { this.svc.getAll().subscribe(p => this.portafogli = p); }

  openCreate() {
    this.editMode = false;
    this.selectedId = undefined;
    this.form.reset({ stato: 'ATTIVO', valoreIniziale: 0 });
    this.showModal = true;
  }

  openEdit(p: Portafoglio) {
    this.editMode = true;
    this.selectedId = p.id;
    this.form.patchValue({ ...p });
    this.showModal = true;
  }

  openDetail(p: Portafoglio) {
    this.detailPortafoglio = p;
    this.showDetail = true;
  }

  save() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const obs = this.editMode
      ? this.svc.update(this.selectedId!, this.form.value)
      : this.svc.create(this.form.value);
    obs.subscribe({ next: () => { this.showModal = false; this.load(); } });
  }

  delete(id: number) {
    if (!confirm('Eliminare questo portafoglio?')) return;
    this.svc.delete(id).subscribe(() => this.load());
  }

  statoBadge(s: string) {
    return { ATTIVO: 'badge-green', SOSPESO: 'badge-gold', CHIUSO: 'badge-gray' }[s] || 'badge-gray';
  }
}
