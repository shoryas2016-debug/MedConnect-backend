package medconnect;

import medconnect.db.DatabaseManager;
import medconnect.manager.AppointmentManager;
import medconnect.manager.DoctorManager;
import medconnect.manager.PatientManager;
import medconnect.model.Appointment;
import medconnect.model.Patient;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalTime;

public class Main {

    private static Scanner sc = new Scanner(System.in);

    // Initialize all managers
    private static PatientManager patientManager =
            new PatientManager();

    private static DoctorManager doctorManager =
            new DoctorManager();

    private static AppointmentManager appointmentManager =
            new AppointmentManager(patientManager, doctorManager);

    private static DatabaseManager database =
            new DatabaseManager();

    private static boolean connected = false;

    // Main menu
    public static void main(String[] args) {

        System.out.println("\n================================");
        System.out.println("       WELCOME TO MEDCONNECT");
        System.out.println("    HOSPITAL MANAGEMENT SYSTEM");
        System.out.println("================================");

        connected = database.connect();

        if (!connected) {
            System.out.println(
                "Running in collection mode. Database features disabled."
            );
        } else {
            syncFromDatabase();
            System.out.println("Loaded " + patientManager.getTotalPatients()
                    + " patient(s), " + doctorManager.getTotalDoctors()
                    + " doctor(s), and " + appointmentManager.getTotalAppointments()
                    + " appointment(s) from database.");
            System.out.println("Database is ready!");
        }

        int choice = 0;

        do {

            try {

                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Register Patient");
                System.out.println("2. View All Patients");
                System.out.println("3. Search Patient");
                System.out.println("4. Update Patient");
                System.out.println("5. Delete Patient");
                System.out.println("6. View All Doctors");
                System.out.println("7. Search Doctor by Specialization");
                System.out.println("8. Book Appointment");
                System.out.println("9. View Appointments");
                System.out.println("10. Cancel Appointment");
                System.out.println("11. Reschedule Appointment");
                System.out.println("12. Patient Appointment History");
                System.out.println("13. Appointment Report");
                System.out.println("14. Sort Patients");
                System.out.println("15. Sort Doctors by Fee");
                System.out.println("16. Export Patients to CSV");
                System.out.println("17. Import Patients from CSV");
                System.out.println("18. View Database Patients");
                System.out.println("19. View Database Doctors");
                System.out.println("20. View Database Appointments");
                System.out.println("21. Recommend Doctor for Patient");
                System.out.println("22. Exit");

                System.out.print("\nEnter your choice: ");

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        syncPatientsFromDatabase();
                        registerPatient();
                        break;

                    case 2:
                        syncPatientsFromDatabase();
                        patientManager.displayAllPatients();
                        break;

                    case 3:
                        syncPatientsFromDatabase();
                        searchPatient();
                        break;

                    case 4:
                        syncPatientsFromDatabase();
                        updatePatient();
                        break;

                    case 5:
                        syncPatientsFromDatabase();
                        deletePatient();
                        break;

                    case 6:
                        syncDoctorsFromDatabase();
                        doctorManager.displayAllDoctors();
                        break;

                    case 7:
                        syncDoctorsFromDatabase();
                        searchDoctor();
                        break;

                    case 8:
                        syncFromDatabase();
                        bookAppointment();
                        break;

                    case 9:
                        syncFromDatabase();
                        appointmentManager.displayAppointments();
                        break;

                    case 10:
                        syncFromDatabase();
                        cancelAppointment();
                        break;

                    case 11:
                        syncFromDatabase();
                        rescheduleAppointment();
                        break;

                    case 12:
                        syncFromDatabase();
                        patientAppointmentHistory();
                        break;

                    case 13:
                        syncFromDatabase();
                        appointmentManager.generateReport();
                        break;

                    case 14:
                        syncPatientsFromDatabase();
                        patientManager.sortPatientsByName();
                        break;

                    case 15:
                        syncDoctorsFromDatabase();
                        doctorManager.sortByFee();
                        break;

                    case 16:
                        syncPatientsFromDatabase();
                        patientManager.exportToCSV();
                        break;

                    case 17:
                        syncPatientsFromDatabase();
                        for (Patient imported : patientManager.importFromCSV()) {
                            if (databaseAvailable()) {
                                database.savePatient(imported);
                            }
                        }
                        break;

                    case 18:
                        if (connected) {
                            database.displayPatients();
                        } else {
                            System.out.println("Database unavailable!");
                        }
                        break;

                    case 19:
                        if (connected) {
                            database.displayDoctors();
                        } else {
                            System.out.println("Database unavailable!");
                        }
                        break;

                    case 20:
                        if (connected) {
                            database.displayAppointments();
                        } else {
                            System.out.println("Database unavailable!");
                        }
                        break;

                    case 21:
                        syncPatientsFromDatabase();
                        syncDoctorsFromDatabase();
                        recommendDoctorForPatient();
                        break;

                    case 22:
                        System.out.println("Closing MedConnect...");
                        break;

                    default:
                        System.out.println("Invalid choice! Try again.");
                }

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number!");

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid input: " + e.getMessage());

            } catch (Exception e) {

                System.out.println("Something went wrong: "
                        + e.getMessage());
            }

        } while (choice != 22);

        // Close resources
        appointmentManager.shutdown();

        if (connected) {
            database.closeConnection();
        }

        sc.close();

        System.out.println("Thank you for using MedConnect!");
    }

    // 1. Register Patient
    private static void registerPatient() {

        System.out.println("\n--- PATIENT REGISTRATION ---");

        int id = patientManager.generatePatientId();

        System.out.println("Generated Patient ID: " + id);

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Gender: ");
        String gender = sc.nextLine();

        System.out.print("Enter Phone: ");
        String phone = sc.nextLine();

        System.out.print("Enter Disease: ");
        String disease = sc.nextLine();

        Patient patient = new Patient(
            id, name, age, gender, phone, disease
        );

        if (patientManager.addPatient(patient)) {

            if (databaseAvailable()) {
                database.savePatient(patient);
            }
        }
    }

    // 2. Search Patient
    private static void searchPatient() {

        System.out.print("Enter Patient ID: ");

        int id = Integer.parseInt(sc.nextLine());

        Patient patient = patientManager.searchPatient(id);

        if (patient != null) {
            patient.displayPatient();
        }
    }

    // 3. Update Patient
    private static void updatePatient() {

        System.out.print("Enter Patient ID: ");

        int id = Integer.parseInt(sc.nextLine());

        Patient patient = patientManager.searchPatient(id);

        if (patient == null) {
            return;
        }

        System.out.print("Enter New Name: ");
        String name = sc.nextLine();

        System.out.print("Enter New Age: ");
        int age = Integer.parseInt(sc.nextLine());

        System.out.print("Enter New Gender: ");
        String gender = sc.nextLine();

        System.out.print("Enter New Phone: ");
        String phone = sc.nextLine();

        System.out.print("Enter New Disease: ");
        String disease = sc.nextLine();

        if (patientManager.updatePatient(
                id, name, age, gender, phone, disease)) {

            if (databaseAvailable()) {
                Patient updated = patientManager.searchPatient(id);
                database.updatePatient(updated);
            }
        }
    }

    // 4. Delete Patient
    private static void deletePatient() {

        System.out.print("Enter Patient ID: ");

        int id = Integer.parseInt(sc.nextLine());

        if (patientManager.deletePatient(id)) {

            if (databaseAvailable()) {
                database.deletePatient(id);
            }
        }
    }

    // 5. Search Doctor
    private static void searchDoctor() {

        System.out.print("Enter Specialization: ");

        String specialization = sc.nextLine();

        doctorManager.searchBySpecialization(specialization);
    }

    // 6. Book Appointment
    private static void bookAppointment() {

        System.out.println("\n--- BOOK APPOINTMENT ---");

        patientManager.displayAllPatients();

        System.out.print("Enter Patient ID: ");
        int patientId = Integer.parseInt(sc.nextLine());

        doctorManager.displayAvailableDoctors();

        System.out.print("Enter Doctor ID: ");
        int doctorId = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(sc.nextLine());

        System.out.print("Enter Time (HH:MM): ");
        LocalTime time = LocalTime.parse(sc.nextLine());

        Appointment appointment = appointmentManager.bookAppointment(
            patientId, doctorId, date, time
        );

        if (appointment != null && databaseAvailable()) {
            database.saveAppointment(appointment);
        }
    }

    // 7. Cancel Appointment
    private static void cancelAppointment() {

        System.out.print("Enter Appointment ID: ");

        int id = Integer.parseInt(sc.nextLine());

        if (appointmentManager.cancelAppointment(id) && databaseAvailable()) {
            database.updateAppointmentStatus(id, "CANCELLED");
        }
    }

    // 8. Reschedule Appointment
    private static void rescheduleAppointment() {

        System.out.print("Enter Appointment ID: ");

        int id = Integer.parseInt(sc.nextLine());

        System.out.print("Enter New Date (YYYY-MM-DD): ");

        LocalDate date = LocalDate.parse(sc.nextLine());

        System.out.print("Enter New Time (HH:MM): ");

        LocalTime time = LocalTime.parse(sc.nextLine());

        if (appointmentManager.rescheduleAppointment(id, date, time)
                && databaseAvailable()) {
            database.rescheduleAppointment(id, date, time);
        }
    }

    // 9. Patient Appointment History
    private static void patientAppointmentHistory() {

        System.out.print("Enter Patient ID: ");

        int id = Integer.parseInt(sc.nextLine());

        appointmentManager.showPatientAppointments(id);
    }

    // 10. Recommend Doctor for Patient
    private static void recommendDoctorForPatient() {

        System.out.print("Enter Patient ID: ");

        int id = Integer.parseInt(sc.nextLine());

        Patient patient = patientManager.searchPatient(id);

        if (patient == null) {
            return;
        }

        System.out.println("Patient: " + patient.getName()
                + " | Condition: " + patient.getDisease());

        doctorManager.recommendDoctors(patient.getDisease());
    }

    // 11. Check Database Availability
    private static boolean databaseAvailable() {

        // Database operations are attempted only after
        // a successful connection.
        return connected;
    }

    private static void syncPatientsFromDatabase() {
        if (databaseAvailable()) {
            patientManager.loadFromDatabase(database.getPatientsFromDatabase());
        }
    }

    private static void syncDoctorsFromDatabase() {
        if (databaseAvailable()) {
            doctorManager.loadFromDatabase(database.getDoctorsFromDatabase());
        }
    }

    private static void syncFromDatabase() {
        if (!databaseAvailable()) {
            return;
        }
        syncPatientsFromDatabase();
        syncDoctorsFromDatabase();
        appointmentManager.loadFromDatabase(
            database.getAppointmentsFromDatabase(patientManager, doctorManager)
        );
    }
}
