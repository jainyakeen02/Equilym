import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { OpdApiService } from '../../services/opd-api.service';
import { Patient } from '../../models/opd.models';

@Component({
  selector: 'app-patient-registration',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './patient-registration.component.html',
  styleUrl: './patient-registration.component.css',
})
export class PatientRegistrationComponent implements OnInit {
  private readonly api = inject(OpdApiService);

  patients = signal<Patient[]>([]);
  loading = signal(false);
  submitting = signal(false);
  successMessage = signal('');
  errorMessage = signal('');

  searchQuery = '';

  newPatient: Patient = {
    name: '',
    gender: 'Male',
    age: null,
    phone: '',
  };

  ngOnInit(): void {
    this.loadPatients();
  }

  loadPatients(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.api.getPatients(this.searchQuery).subscribe({
      next: (data) => {
        this.patients.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Unable to load patients. Check if backend is running.');
        this.loading.set(false);
      },
    });
  }

  onSearch(): void {
    this.loadPatients();
  }

  clearSearch(): void {
    this.searchQuery = '';
    this.loadPatients();
  }

  registerPatient(form: NgForm): void {
    this.successMessage.set('');
    this.errorMessage.set('');

    if (form.invalid) {
      form.control.markAllAsTouched();
      this.errorMessage.set('Please fill in all required patient details correctly.');
      return;
    }

    this.submitting.set(true);
    this.api.registerPatient(this.newPatient).subscribe({
      next: (saved) => {
        this.successMessage.set(`Patient "${saved.name}" (ID #${saved.id}) registered successfully.`);
        this.submitting.set(false);
        this.searchQuery = '';
        form.resetForm({
          name: '',
          gender: 'Male',
          age: null,
          phone: '',
        });
        this.loadPatients();
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || 'Failed to register patient.');
        this.submitting.set(false);
      },
    });
  }
}
