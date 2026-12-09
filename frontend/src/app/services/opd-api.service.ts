import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Appointment,
  AppointmentRequest,
  Consultation,
  ConsultationRequest,
  Doctor,
  Patient,
} from '../models/opd.models';

@Injectable({
  providedIn: 'root',
})
export class OpdApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api';

  // Patients
  getPatients(search = ''): Observable<Patient[]> {
    let params = new HttpParams();
    if (search.trim()) {
      params = params.set('search', search.trim());
    }
    return this.http.get<Patient[]>(`${this.baseUrl}/patients`, { params });
  }

  registerPatient(patient: Patient): Observable<Patient> {
    return this.http.post<Patient>(`${this.baseUrl}/patients`, patient);
  }

  // Doctors
  getDoctors(): Observable<Doctor[]> {
    return this.http.get<Doctor[]>(`${this.baseUrl}/doctors`);
  }

  // Appointments
  getAppointments(date?: string, status?: string): Observable<Appointment[]> {
    let params = new HttpParams();
    if (date) {
      params = params.set('date', date);
    }
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments`, { params });
  }

  bookAppointment(request: AppointmentRequest): Observable<Appointment> {
    return this.http.post<Appointment>(`${this.baseUrl}/appointments`, request);
  }

  // Consultations
  saveConsultation(request: ConsultationRequest): Observable<Consultation> {
    return this.http.post<Consultation>(`${this.baseUrl}/consultations`, request);
  }

  getConsultationHistory(patientId: number): Observable<Consultation[]> {
    const params = new HttpParams().set('patientId', patientId);
    return this.http.get<Consultation[]>(`${this.baseUrl}/consultations`, { params });
  }
}
