package medconnect.manager;

import medconnect.model.Appointment;
import medconnect.model.Doctor;
import medconnect.model.Patient;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Collectors;

public class AppointmentManager {

    private ArrayList<Appointment> appointments = new ArrayList<>();

    private int nextId = 301;

    private PatientManager patientManager;
    private DoctorManager doctorManager;

    private ExecutorService executor =
            Executors.newFixedThreadPool(2);

    public AppointmentManager(PatientManager pm, DoctorManager dm) {
        patientManager = pm;
        doctorManager = dm;
    }

    public synchronized void loadFromDatabase(List<Appointment> dbAppointments) {
        appointments.clear();
        nextId = 301;

        if (dbAppointments == null) {
            return;
        }

        for (Appointment appointment : dbAppointments) {
            if (appointment == null) {
                continue;
            }
            appointments.add(appointment);
            if (appointment.getAppointmentId() >= nextId) {
                nextId = appointment.getAppointmentId() + 1;
            }
        }
    }

    private boolean isSlotBooked(int doctorId,
                                 LocalDate date,
                                 LocalTime time,
                                 int excludedId) {

        for (Appointment a : appointments) {

            if (a.getAppointmentId() != excludedId
                    && a.getDoctor().getDoctorId() == doctorId
                    && a.getAppointmentDate().equals(date)
                    && a.getAppointmentTime().equals(time)
                    && !a.getStatus().equals("CANCELLED")) {

                return true;
            }
        }

        return false;
    }

    // Book Appointment
    public synchronized Appointment bookAppointment(
            int patientId, int doctorId,
            LocalDate date, LocalTime time) {

        try {

            Patient patient = patientManager.searchPatient(patientId);
            Doctor doctor = doctorManager.searchDoctor(doctorId);

            if (patient == null || doctor == null) {
                System.out.println("Invalid Patient or Doctor ID!");
                return null;
            }

            if (!doctor.isAvailable()) {
                System.out.println("Doctor is currently unavailable!");
                return null;
            }

            if (date == null || date.isBefore(LocalDate.now())) {
                System.out.println("Invalid appointment date!");
                return null;
            }

            if (time == null) {
                System.out.println("Invalid appointment time!");
                return null;
            }

            if (isSlotBooked(doctorId, date, time, -1)) {
                System.out.println("This time slot is already booked!");
                return null;
            }

            Future<Appointment> future = executor.submit(() -> {

                Appointment appointment = new Appointment(
                    nextId++, patient, doctor, date, time
                );

                appointments.add(appointment);

                return appointment;
            });

            Appointment appointment = future.get();

            System.out.println("Appointment booked successfully!");
            System.out.println("Appointment ID: "
                    + appointment.getAppointmentId());

            return appointment;

        } catch (Exception e) {

            System.out.println("Booking failed: " + e.getMessage());
            return null;
        }
    }

    public synchronized void displayAppointments() {

        if (appointments.isEmpty()) {
            System.out.println("No appointments available!");
            return;
        }

        for (Appointment a : appointments) {
            a.displayAppointment();
        }
    }

    public synchronized Appointment searchAppointment(int id) {

        for (Appointment a : appointments) {

            if (a.getAppointmentId() == id) {
                return a;
            }
        }

        System.out.println("Appointment not found!");
        return null;
    }

    public synchronized boolean cancelAppointment(int id) {

        Appointment appointment = searchAppointment(id);

        if (appointment == null) {
            return false;
        }

        try {

            appointment.cancelAppointment();

            System.out.println("Appointment cancelled successfully!");
            return true;

        } catch (IllegalStateException e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public synchronized boolean rescheduleAppointment(
            int id, LocalDate newDate, LocalTime newTime) {

        Appointment appointment = searchAppointment(id);

        if (appointment == null) {
            return false;
        }

        if (newDate == null || newDate.isBefore(LocalDate.now())
                || newTime == null) {

            System.out.println("Invalid new date or time!");
            return false;
        }

        if (isSlotBooked(
                appointment.getDoctor().getDoctorId(),
                newDate, newTime, id)) {

            System.out.println("New time slot is already booked!");
            return false;
        }

        try {

            appointment.reschedule(newDate, newTime);

            System.out.println("Appointment rescheduled successfully!");
            return true;

        } catch (IllegalStateException | IllegalArgumentException e) {

            System.out.println("Rescheduling failed: " + e.getMessage());
            return false;
        }
    }

    public synchronized void showPatientAppointments(int patientId) {

        ArrayList<Appointment> result = appointments.stream()
            .filter(a -> a.getPatient().getPatientId() == patientId)
            .collect(Collectors.toCollection(ArrayList::new));

        if (result.isEmpty()) {
            System.out.println("No appointments found for this patient!");
            return;
        }

        result.forEach(Appointment::displayAppointment);
    }

    public synchronized void generateReport() {

        long total = appointments.size();

        long booked = appointments.stream()
            .filter(a -> a.getStatus().equals("BOOKED")
                      || a.getStatus().equals("RESCHEDULED"))
            .count();

        long cancelled = appointments.stream()
            .filter(a -> a.getStatus().equals("CANCELLED"))
            .count();

        System.out.println("\n===== APPOINTMENT REPORT =====");
        System.out.println("Total Appointments: " + total);
        System.out.println("Active Appointments: " + booked);
        System.out.println("Cancelled Appointments: " + cancelled);
        System.out.println("==============================");
    }

    public synchronized int getTotalAppointments() {
        return appointments.size();
    }

    public void shutdown() {
        executor.shutdown();
        System.out.println("Appointment service stopped.");
    }
}
