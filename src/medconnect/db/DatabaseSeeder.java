package medconnect.db;

import medconnect.manager.DoctorManager;
import medconnect.manager.PatientManager;
import medconnect.model.Appointment;
import medconnect.model.Doctor;
import medconnect.model.Patient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Standalone entry point to populate the MySQL medconnect database
 * with sample patients, doctors, and appointments without duplicating
 * existing records.
 */
public class DatabaseSeeder {

    public static void main(String[] args) {
        DatabaseManager db = new DatabaseManager();
        if (!db.connect()) {
            System.err.println("Database seeding aborted: connection failed.");
            System.exit(1);
        }

        try {
            PatientManager patientManager = new PatientManager();
            DoctorManager doctorManager = new DoctorManager();

            List<Patient> existingPatients = db.getPatientsFromDatabase();
            patientManager.loadFromDatabase(existingPatients);

            Set<String> existingPhones = new HashSet<>();
            for (Patient p : existingPatients) {
                existingPhones.add(p.getPhone());
            }

            List<Doctor> existingDoctors = db.getDoctorsFromDatabase();
            doctorManager.loadFromDatabase(existingDoctors);

            List<Appointment> existingAppointments =
                    db.getAppointmentsFromDatabase(patientManager, doctorManager);
            Set<Integer> existingAppointmentIds = new HashSet<>();
            for (Appointment a : existingAppointments) {
                existingAppointmentIds.add(a.getAppointmentId());
            }

            Patient[] seedPatients = {
                new Patient(101, "Ujjwal", 19, "Male", "9354551403", "No disease"),
                new Patient(102, "Aarav Sharma", 28, "Male", "9876543210", "Hypertension"),
                new Patient(103, "Priya Verma", 34, "Female", "9811223344", "Migraine"),
                new Patient(104, "Rohan Patel", 45, "Male", "9822334455", "Type 2 Diabetes"),
                new Patient(105, "Sneha Iyer", 23, "Female", "9833445566", "Seasonal Allergy"),
                new Patient(106, "Kabir Nair", 52, "Male", "9844556677", "Asthma")
            };

            Doctor[] seedDoctors = {
                new Doctor(201, "Dr. Rahul Sharma", "Cardiologist", 800),
                new Doctor(202, "Dr. Priya Mehta", "Dermatologist", 600),
                new Doctor(203, "Dr. Mohit Verma", "Neurologist", 1000),
                new Doctor(204, "Dr. Simran Kaur", "Dentist", 500),
                new Doctor(205, "Dr. Ananya Gupta", "Pediatrician", 700),
                new Doctor(206, "Dr. Arjun Kapoor", "Orthopedic", 900),
                new Doctor(207, "Dr. Neha Sharma", "Gynecologist", 850),
                new Doctor(208, "Dr. Vikram Saini", "General Physician", 400)
            };

            int patientsInserted = 0;
            for (Patient p : seedPatients) {
                if (patientManager.getPatientById(p.getPatientId()) != null
                        || existingPhones.contains(p.getPhone())) {
                    continue;
                }
                if (db.savePatient(p)) {
                    patientManager.addPatient(p);
                    existingPhones.add(p.getPhone());
                    patientsInserted++;
                }
            }

            int doctorsInserted = 0;
            for (Doctor d : seedDoctors) {
                if (doctorManager.getDoctorById(d.getDoctorId()) != null) {
                    continue;
                }
                if (db.saveDoctor(d)) {
                    doctorManager.addDoctor(d);
                    doctorsInserted++;
                }
            }

            int appointmentsInserted = 0;
            appointmentsInserted += seedAppointment(
                db, existingAppointmentIds, 301,
                patientManager.getPatientById(102),
                doctorManager.getDoctorById(201),
                LocalDate.now().plusDays(1),
                LocalTime.of(10, 30)
            );
            appointmentsInserted += seedAppointment(
                db, existingAppointmentIds, 302,
                patientManager.getPatientById(103),
                doctorManager.getDoctorById(203),
                LocalDate.now().plusDays(2),
                LocalTime.of(14, 0)
            );

            System.out.println("\n===== SEED SUMMARY =====");
            System.out.println("Patients inserted     : " + patientsInserted);
            System.out.println("Doctors inserted      : " + doctorsInserted);
            System.out.println("Appointments inserted : " + appointmentsInserted);
            System.out.println("========================");
        } finally {
            db.closeConnection();
        }
    }

    private static int seedAppointment(DatabaseManager db,
                                       Set<Integer> existingIds,
                                       int appointmentId,
                                       Patient patient,
                                       Doctor doctor,
                                       LocalDate date,
                                       LocalTime time) {
        if (existingIds.contains(appointmentId) || patient == null || doctor == null) {
            return 0;
        }
        Appointment appointment = new Appointment(
            appointmentId, patient, doctor, date, time
        );
        if (db.saveAppointment(appointment)) {
            existingIds.add(appointmentId);
            return 1;
        }
        return 0;
    }
}
