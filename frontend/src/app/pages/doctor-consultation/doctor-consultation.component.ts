import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { OpdApiService } from '../../services/opd-api.service';
import { Appointment, Consultation, Patient } from '../../models/opd.models';

@Component({
  selector: 'app-doctor-consultation',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './doctor-consultation.component.html',
  styleUrl: './doctor-consultation.component.css',
})
export class DoctorConsultationComponent implements OnInit {
  private readonly api = inject(OpdApiService);

  bookedAppointments = signal<Appointment[]>([]);
  patients = signal<Patient[]>([]);
  history = signal<Consultation[]>([]);

  selectedAppointmentId: number | null = null;
  selectedHistoryPatientId: number | null = null;

  bloodPressure = '';
  bodyTemperature = '';
  notes = '';

  loading = signal(false);
  historyLoading = signal(false);
  submitting = signal(false);
  successMessage = signal('');
  errorMessage = signal('');

  selectedAppointment = computed(() => {
    const id = this.selectedAppointmentIdSignal();
    return this.bookedAppointments().find((a) => a.id === id) ?? null;
  });

  private selectedAppointmentIdSignal = signal<number | null>(null);

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    forkJoin({
      booked: this.api.getAppointments(undefined, 'Booked'),
      patients: this.api.getPatients(),
    }).subscribe({
      next: (res) => {
        this.bookedAppointments.set(res.booked);
        this.patients.set(res.patients);
        this.loading.set(false);

        if (!this.selectedHistoryPatientId && res.patients.length > 0 && res.patients[0].id) {
          this.selectedHistoryPatientId = res.patients[0].id;
          this.loadConsultationHistory(this.selectedHistoryPatientId);
        }
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Unable to load appointments or patients.');
        this.loading.set(false);
      },
    });
  }

  onAppointmentChange(appointmentId: number | null): void {
    this.selectedAppointmentId = appointmentId;
    this.selectedAppointmentIdSignal.set(appointmentId);
    const appt = this.bookedAppointments().find((a) => a.id === appointmentId);
    if (appt && appt.patient.id) {
      this.selectedHistoryPatientId = appt.patient.id;
      this.loadConsultationHistory(appt.patient.id);
    }
  }

  onHistoryPatientChange(patientId: number | null): void {
    this.selectedHistoryPatientId = patientId;
    if (patientId) {
      this.loadConsultationHistory(patientId);
    } else {
      this.history.set([]);
    }
  }

  loadConsultationHistory(patientId: number): void {
    this.historyLoading.set(true);
    this.api.getConsultationHistory(patientId).subscribe({
      next: (records) => {
        this.history.set(records);
        this.historyLoading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Failed to load consultation history.');
        this.historyLoading.set(false);
      },
    });
  }

  saveConsultation(form: NgForm): void {
    this.successMessage.set('');
    this.errorMessage.set('');

    if (form.invalid || !this.selectedAppointmentId) {
      form.control.markAllAsTouched();
      this.errorMessage.set('Please select an appointment and complete all consultation fields.');
      return;
    }

    const completedAppt = this.selectedAppointment();
    const patientIdForHistory = completedAppt?.patient?.id ?? null;

    this.submitting.set(true);
    this.api
      .saveConsultation({
        appointmentId: Number(this.selectedAppointmentId),
        bloodPressure: this.bloodPressure,
        bodyTemperature: this.bodyTemperature,
        notes: this.notes,
      })
      .subscribe({
        next: (saved) => {
          this.successMessage.set(
            `Consultation saved for ${saved.patient.name}. Appointment #${saved.appointment.id} marked as Completed.`
          );
          this.submitting.set(false);
          form.resetForm({
            appointmentId: null,
            bloodPressure: '',
            bodyTemperature: '',
            notes: '',
          });
          this.selectedAppointmentId = null;
          this.selectedAppointmentIdSignal.set(null);
          this.bloodPressure = '';
          this.bodyTemperature = '';
          this.notes = '';

          this.loadData();
          if (patientIdForHistory) {
            this.selectedHistoryPatientId = patientIdForHistory;
            this.loadConsultationHistory(patientIdForHistory);
          }
        },
        error: (err) => {
          this.errorMessage.set(err?.error?.message || 'Failed to save consultation.');
          this.submitting.set(false);
        },
      });
  }
}
