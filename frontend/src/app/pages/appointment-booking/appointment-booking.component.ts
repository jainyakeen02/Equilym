import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { OpdApiService } from '../../services/opd-api.service';
import { Appointment, Doctor, Patient } from '../../models/opd.models';

@Component({
  selector: 'app-appointment-booking',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './appointment-booking.component.html',
  styleUrl: './appointment-booking.component.css',
})
export class AppointmentBookingComponent implements OnInit {
  private readonly api = inject(OpdApiService);

  patients = signal<Patient[]>([]);
  doctors = signal<Doctor[]>([]);
  appointments = signal<Appointment[]>([]);

  loading = signal(false);
  submitting = signal(false);
  successMessage = signal('');
  errorMessage = signal('');
  viewMode = signal<'today' | 'all'>('today');

  selectedPatientId: number | null = null;
  selectedDoctorId: number | null = null;
  appointmentDate = this.getTodayDate();
  appointmentTime = '10:30';

  ngOnInit(): void {
    this.loadInitialData();
  }

  private getTodayDate(): string {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  loadInitialData(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    forkJoin({
      patients: this.api.getPatients(),
      doctors: this.api.getDoctors(),
      appointments: this.api.getAppointments(this.viewMode() === 'today' ? 'today' : undefined),
    }).subscribe({
      next: (res) => {
        this.patients.set(res.patients);
        this.doctors.set(res.doctors);
        this.appointments.set(res.appointments);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Failed to load appointment data.');
        this.loading.set(false);
      },
    });
  }

  switchView(mode: 'today' | 'all'): void {
    this.viewMode.set(mode);
    this.loadAppointments();
  }

  loadAppointments(): void {
    this.loading.set(true);
    const dateParam = this.viewMode() === 'today' ? 'today' : undefined;
    this.api.getAppointments(dateParam).subscribe({
      next: (data) => {
        this.appointments.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Unable to load appointments.');
        this.loading.set(false);
      },
    });
  }

  bookAppointment(form: NgForm): void {
    this.successMessage.set('');
    this.errorMessage.set('');

    if (form.invalid || !this.selectedPatientId || !this.selectedDoctorId) {
      form.control.markAllAsTouched();
      this.errorMessage.set('Please select a patient, doctor, date, and time.');
      return;
    }

    const doctor = this.doctors().find((d) => d.id === Number(this.selectedDoctorId));
    if (!doctor) {
      this.errorMessage.set('Please select a valid doctor.');
      return;
    }

    this.submitting.set(true);
    this.api
      .bookAppointment({
        patientId: Number(this.selectedPatientId),
        doctorName: doctor.name,
        doctorSpecialty: doctor.specialty,
        appointmentDate: this.appointmentDate,
        appointmentTime: this.appointmentTime,
      })
      .subscribe({
        next: (booked) => {
          this.successMessage.set(
            `Appointment #${booked.id} booked for ${booked.patient.name} with ${booked.doctorName} on ${booked.appointmentDate} at ${booked.appointmentTime}.`
          );
          this.submitting.set(false);
          form.resetForm({
            patientId: null,
            doctorId: null,
            appointmentDate: this.getTodayDate(),
            appointmentTime: '10:30',
          });
          this.selectedPatientId = null;
          this.selectedDoctorId = null;
          this.appointmentDate = this.getTodayDate();
          this.appointmentTime = '10:30';
          this.loadAppointments();
        },
        error: (err) => {
          this.errorMessage.set(err?.error?.message || 'Failed to book appointment.');
          this.submitting.set(false);
        },
      });
  }
}
