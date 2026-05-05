import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpClientModule, HttpHeaders } from '@angular/common/http';

type AnalyzeResponse = {
  contractName: string;
  vulnerabilityCount: number;
  findings: string[];
};

type ScoreResponse = {
  contractName: string;
  score: number;
  level: string;
};

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, HttpClientModule],
  template: `
    <div class="container" [class.auth-only]="!token">
      <header class="hero">
        <div>
          <p class="eyebrow">Plataforma LegalTech</p>
          <h1>LegalTech</h1>
          <p class="subtitle" *ngIf="!token">Ingresa con tu cuenta para acceder al módulo de auditoría.</p>
          <p class="subtitle" *ngIf="token">Auditoría de contratos inteligentes con análisis de vulnerabilidades y puntaje de riesgo.</p>
        </div>
        <button class="danger" *ngIf="token" (click)="logout()">Cerrar sesión</button>
      </header>

      <section class="card auth-card" *ngIf="!token">
        <h2>Acceso</h2>
        <div class="notice" *ngIf="message">{{ message }}</div>
        <input [(ngModel)]="email" placeholder="Correo electrónico" />
        <input [(ngModel)]="password" type="password" placeholder="Contraseña" />
        <div class="actions">
          <button (click)="register()">Registro</button>
          <button (click)="login()">Iniciar sesión</button>
        </div>
      </section>

      <section class="card audit-card" *ngIf="token">
        <h2>Servicios de Auditoría</h2>
        <input [(ngModel)]="contractName" placeholder="Nombre del contrato" />
        <textarea [(ngModel)]="solidityCode" rows="8" placeholder="Código Solidity del contrato"></textarea>
        <div class="actions">
          <button (click)="analyze()">Analizar vulnerabilidades</button>
          <button (click)="score()">Calcular puntaje de riesgo</button>
        </div>
      </section>

      <section class="card results" *ngIf="token">
        <h2>Resultados</h2>
        <div class="empty-state" *ngIf="!analyzeResult && !scoreResult">
          Ejecuta uno de los servicios de auditoría para ver resultados.
        </div>

        <div class="result-box" *ngIf="analyzeResult">
          <h3>Análisis de vulnerabilidades</h3>
          <p><strong>Contrato:</strong> {{ analyzeResult.contractName }}</p>
          <p><strong>Total de hallazgos:</strong> {{ analyzeResult.vulnerabilityCount }}</p>
          <ul *ngIf="analyzeResult.findings.length > 0; else noFindings">
            <li *ngFor="let finding of analyzeResult.findings">{{ finding }}</li>
          </ul>
          <ng-template #noFindings>
            <p>No se detectaron hallazgos críticos en esta revisión.</p>
          </ng-template>
        </div>

        <div class="result-box" *ngIf="scoreResult">
          <h3>Puntaje de riesgo</h3>
          <p><strong>Contrato:</strong> {{ scoreResult.contractName }}</p>
          <p><strong>Puntaje:</strong> {{ scoreResult.score }}/100</p>
          <p><strong>Nivel:</strong> <span class="badge">{{ nivelEnEspanol(scoreResult.level) }}</span></p>
        </div>
      </section>
    </div>
  `
})
export class AppComponent {
  private http = inject(HttpClient);
  private api = 'http://localhost:8080/api';

  email = '';
  password = '';
  token = localStorage.getItem('token') ?? '';
  contractName = '';
  solidityCode = '';
  message = '';
  analyzeResult: AnalyzeResponse | null = null;
  scoreResult: ScoreResponse | null = null;

  register() {
    this.http.post<{ token: string }>(`${this.api}/auth/register`, { email: this.email, password: this.password })
      .subscribe({
        next: (res) => this.saveToken(res.token, 'Registro exitoso'),
        error: (err) => this.message = err?.error?.error ?? 'Error en el registro'
      });
  }

  login() {
    this.http.post<{ token: string }>(`${this.api}/auth/login`, { email: this.email, password: this.password })
      .subscribe({
        next: (res) => this.saveToken(res.token, 'Inicio de sesión exitoso'),
        error: (err) => this.message = err?.error?.error ?? 'Error al iniciar sesión'
      });
  }

  analyze() {
    this.http.post<AnalyzeResponse>(`${this.api}/audits/analyze`, this.auditPayload(), { headers: this.authHeaders() })
      .subscribe({
        next: (res) => {
          this.analyzeResult = res;
          this.message = 'Análisis ejecutado correctamente';
        },
        error: (err) => this.message = err?.error?.error ?? 'No se pudo analizar. Verifica que hayas iniciado sesión.'
      });
  }

  score() {
    this.http.post<ScoreResponse>(`${this.api}/audits/score`, this.auditPayload(), { headers: this.authHeaders() })
      .subscribe({
        next: (res) => {
          this.scoreResult = res;
          this.message = 'Puntaje calculado correctamente';
        },
        error: (err) => this.message = err?.error?.error ?? 'No se pudo calcular el puntaje. Verifica que hayas iniciado sesión.'
      });
  }

  private auditPayload() {
    return { contractName: this.contractName, solidityCode: this.solidityCode };
  }

  private authHeaders() {
    return new HttpHeaders({ Authorization: `Bearer ${this.token}` });
  }

  private saveToken(token: string, message: string) {
    this.token = token;
    localStorage.setItem('token', token);
    this.message = message;
  }

  logout() {
    this.token = '';
    localStorage.removeItem('token');
    this.message = 'Sesión cerrada';
    this.analyzeResult = null;
    this.scoreResult = null;
  }

  nivelEnEspanol(level: string): string {
    if (level === 'HIGH') return 'ALTO';
    if (level === 'MEDIUM') return 'MEDIO';
    if (level === 'LOW') return 'BAJO';
    return level;
  }
}
