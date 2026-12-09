export interface Patient {
  id?: number;
  name: string;
  gender: string;
  age: number | null;
  phone: string;
  createdAt?: string;
}

export interface Doctor {
  id: number;
  name: string;
  specialty: string;
  room: string;
}

export interface Appointment {
  id: number;
  patient: Patient;
  doctorName: string;
  doctorSpecialty: string;
  appointmentDate: string;
  appointmentTime: string;
  status: 'Booked' | 'Completed';
}

export interface AppointmentRequest {
  patientId: number;
  doctorName: string;
  doctorSpecialty: string;
  appointmentDate: string;
  appointmentTime: string;
}

export interface Consultation {
  id: number;
  appointment: Appointment;
  patient: Patient;
  bloodPressure: string;
  bodyTemperature: string;
  notes: string;
  consultedAt: string;
}

export interface ConsultationRequest {
  appointmentId: number;
  bloodPressure: string;
  bodyTemperature: string;
  notes: string;
}
