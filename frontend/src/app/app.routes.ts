import { Routes } from '@angular/router';
import { PatientRegistrationComponent } from './pages/patient-registration/patient-registration.component';
import { AppointmentBookingComponent } from './pages/appointment-booking/appointment-booking.component';
import { DoctorConsultationComponent } from './pages/doctor-consultation/doctor-consultation.component';

export const routes: Routes = [
  { path: '', redirectTo: 'patients', pathMatch: 'full' },
  { path: 'patients', component: PatientRegistrationComponent },
  { path: 'appointments', component: AppointmentBookingComponent },
  { path: 'consultations', component: DoctorConsultationComponent },
  { path: '**', redirectTo: 'patients' },
];
