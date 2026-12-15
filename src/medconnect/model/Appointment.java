package medconnect.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {

    // Appointment details
    private final int appointmentId;
    private final Patient patient;
    private final Doctor doctor;

    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String status;

    // Constructor
    public Appointment(int appointmentId, Patient patient,
                       Doctor doctor, LocalDate appointmentDate,
                       LocalTime appointmentTime) {

        if (appointmentId <= 0) {
            throw new IllegalArgumentException("Invalid Appointment ID!");
        }

        if (patient == null || doctor == null) {
            throw new IllegalArgumentException(
                "Patient and Doctor are required!"
            );
        }

        if (appointmentDate == null ||
            appointmentDate.isBefore(LocalDate.now())) {

            throw new IllegalArgumentException("Invalid appointment date!");
        }

        if (appointmentTime == null) {
            throw new IllegalArgumentException("Invalid appointment time!");
        }

        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;

        this.status = "BOOKED";
    }

    // Constructor for loading existing records from database
    public Appointment(int appointmentId, Patient patient,
                       Doctor doctor, LocalDate appointmentDate,
                       LocalTime appointmentTime, String status) {

        if (appointmentId <= 0) {
            throw new IllegalArgumentException("Invalid Appointment ID!");
        }

        if (patient == null || doctor == null) {
            throw new IllegalArgumentException(
                "Patient and Doctor are required!"
            );
        }

        if (appointmentDate == null) {
            throw new IllegalArgumentException("Invalid appointment date!");
        }

        if (appointmentTime == null) {
            throw new IllegalArgumentException("Invalid appointment time!");
        }

        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = (status == null || status.trim().isEmpty())
                ? "BOOKED"
                : status.trim();
    }

    // Getters
    public int getAppointmentId() {
        return appointmentId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public String getStatus() {
        return status;
    }

    // Cancel appointment
    public void cancelAppointment() {

        if (status.equals("CANCELLED")) {
            throw new IllegalStateException(
                "Appointment is already cancelled!"
            );
        }

        status = "CANCELLED";
    }

    // Reschedule appointment
    public void reschedule(LocalDate newDate, LocalTime newTime) {

        if (status.equals("CANCELLED")) {
            throw new IllegalStateException(
                "Cancelled appointment cannot be rescheduled!"
            );
        }

        if (newDate == null ||
            newDate.isBefore(LocalDate.now())) {

            throw new IllegalArgumentException("Invalid new date!");
        }

        if (newTime == null) {
            throw new IllegalArgumentException("Invalid new time!");
        }

        this.appointmentDate = newDate;
        this.appointmentTime = newTime;

        status = "RESCHEDULED";
    }

    // Display appointment details
    public void displayAppointment() {

        System.out.println("\n------ APPOINTMENT DETAILS ------");

        System.out.println("Appointment ID: " + appointmentId);
        System.out.println("Patient Name: " + patient.getName());
        System.out.println("Doctor Name: " + doctor.getName());
        System.out.println("Specialization: " + doctor.getSpecialization());
        System.out.println("Date: " + appointmentDate);
        System.out.println("Time: " + appointmentTime);
        System.out.println("Consultation Fee: Rs. "
                + doctor.getConsultationFee());
        System.out.println("Status: " + status);

        System.out.println("---------------------------------");
    }

    // Convert appointment object into String
    @Override
    public String toString() {

        return appointmentId + ","
                + patient.getPatientId() + ","
                + doctor.getDoctorId() + ","
                + appointmentDate + ","
                + appointmentTime + ","
                + status;
    }
}
