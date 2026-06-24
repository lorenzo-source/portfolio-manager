// titoli.component.ts
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { TitoloService } from '../../core/services/api.service';
import { Titolo } from '../../core/models';

@Component({
  selector: 'app-titoli',
  templateUrl: './titoli.component.html',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule]
})
export class TitoliComponent implements OnInit {
  titoli: Titolo[] = [];
  filtered: Titolo[] = [];
  searchQuery = '';
  showModal = false;
  editMode = false;
  selectedId?: number;

  tipi = ['AZIONE', 'OBBLIGAZIONE', 'ETF', 'FONDO', 'MATERIA_PRIMA', 'VALUTA'];
  form: FormGroup;

  constructor(private svc: TitoloService, private fb: FormBuilder) {
    this.form = this.fb.group({
      ticker: ['', Validators.required],
      nome: ['', Validators.required],
      tipoTitolo: ['AZIONE'],
      mercato: [''],
      valuta: ['EUR'],
      settore: [''],
      prezzoCorrente: [null],
      variazioneGiornaliera: [null]
    });
  }

  ngOnInit() { this.load(); }

  load() {
    this.svc.getAll().subscribe(t => { this.titoli = t; this.applyFilter(); });
  }

  applyFilter() {
    const q = this.searchQuery.toLowerCase();
    this.filtered = q
      ? this.titoli.filter(t => t.ticker.toLowerCase().includes(q) || t.nome.toLowerCase().includes(q))
      : [...this.titoli];
  }

  openCreate() {
    this.editMode = false;
    this.selectedId = undefined;
    this.form.reset({ tipoTitolo: 'AZIONE', valuta: 'EUR' });
    this.showModal = true;
  }

  openEdit(t: Titolo) {
    this.editMode = true;
    this.selectedId = t.id;
    this.form.patchValue(t);
    this.showModal = true;
  }

  save() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const obs = this.editMode
      ? this.svc.update(this.selectedId!, this.form.value)
      : this.svc.create(this.form.value);
    obs.subscribe({ next: () => { this.showModal = false; this.load(); } });
  }

  tipoBadge(t: string) {
    const map: Record<string, string> = {
      AZIONE: 'badge-accent', OBBLIGAZIONE: 'badge-gold',
      ETF: 'badge-green', FONDO: 'badge-gray', MATERIA_PRIMA: 'badge-gold', VALUTA: 'badge-gray'
    };
    return map[t] || 'badge-gray';
  }
}
