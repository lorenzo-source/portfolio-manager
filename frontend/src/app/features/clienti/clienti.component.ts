// clienti.component.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ClienteService } from '../../core/services/api.service';
import { Cliente } from '../../core/models';

@Component({
  selector: 'app-clienti',
  templateUrl: './clienti.component.html',
  styleUrls: ['./clienti.component.scss'],
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterModule]
})
export class ClientiComponent implements OnInit {
  clienti: Cliente[] = [];
  filtered: Cliente[] = [];
  searchQuery = '';
  showModal = false;
  editMode = false;
  selectedId?: number;
  loading = false;

  form: FormGroup;

  profiliRischio = ['CONSERVATIVO', 'MODERATO', 'AGGRESSIVO'];

  constructor(private clienteService: ClienteService, private fb: FormBuilder) {
    this.form = this.fb.group({
      nome: ['', Validators.required],
      cognome: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      codiceFiscale: [''],
      telefono: [''],
      dataNascita: [''],
      profiloRischio: ['MODERATO']
    });
  }

  ngOnInit() { this.load(); }

  load() {
    this.loading = true;
    this.clienteService.getAll().subscribe({
      next: c => { this.clienti = c; this.applyFilter(); this.loading = false; },
      error: () => this.loading = false
    });
  }

  applyFilter() {
    const q = this.searchQuery.toLowerCase();
    this.filtered = q
      ? this.clienti.filter(c =>
          c.nome.toLowerCase().includes(q) ||
          c.cognome.toLowerCase().includes(q) ||
          c.email.toLowerCase().includes(q))
      : [...this.clienti];
  }

  openCreate() {
    this.editMode = false;
    this.selectedId = undefined;
    this.form.reset({ profiloRischio: 'MODERATO' });
    this.showModal = true;
  }

  openEdit(c: Cliente) {
    this.editMode = true;
    this.selectedId = c.id;
    this.form.patchValue(c);
    this.showModal = true;
  }

  save() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const val = this.form.value;
    const obs = this.editMode
      ? this.clienteService.update(this.selectedId!, val)
      : this.clienteService.create(val);
    obs.subscribe({ next: () => { this.showModal = false; this.load(); } });
  }

  delete(id: number) {
    if (!confirm('Eliminare questo cliente?')) return;
    this.clienteService.delete(id).subscribe(() => this.load());
  }

  profiloBadge(p: string) {
    return { CONSERVATIVO: 'badge-gold', MODERATO: 'badge-accent', AGGRESSIVO: 'badge-red' }[p] || 'badge-gray';
  }
}
