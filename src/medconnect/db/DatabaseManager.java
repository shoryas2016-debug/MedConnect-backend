package medconnect.db;

import medconnect.manager.DoctorManager;
import medconnect.manager.PatientManager;
import medconnect.model.Appointment;
import medconnect.model.Doctor;
import medconnect.model.Patient;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class DatabaseManager {

    // Database connection details
    private static final String URL =
            "jdbc:mysql://localhost:3306/medconnect?createDatabaseIfNotExist=true";

    private static final String USER = "root";

    // Replace with your MySQL password
    private static final String PASSWORD = "dbms";

    private static String getUrl() {
        String envUrl = System.getenv("MEDCONNECT_DB_URL");
        return (envUrl != null && !envUrl.trim().isEmpty()) ? envUrl : URL;
    }

    private static String getUser() {
        String envUser = System.getenv("MEDCONNECT_DB_USER");
        return (envUser != null && !envUser.trim().isEmpty()) ? envUser : USER;
    }

    private static String getPassword() {
        String envPassword = System.getenv("MEDCONNECT_DB_PASSWORD");
        return (envPassword != null) ? envPassword : PASSWORD;
    }

    private Connection connection;

    // 1. Connect to MySQL
    public boolean connect() {

        try {

            connection = DriverManager.getConnection(
                getUrl(), getUser(), getPassword()
            );

            System.out.println("Database connected successfully!");

            createTables();

            return true;

        } catch (SQLException e) {

            System.out.println("Database connection failed: "
                    + e.getMessage());

            return false;
        }
    }

    // 2. Create required tables
    public void createTables() {

        String patientTable =
            "CREATE TABLE IF NOT EXISTS patients (" +
            "patient_id INT PRIMARY KEY, " +
            "name VARCHAR(100) NOT NULL, " +
            "age INT NOT NULL, " +
            "gender VARCHAR(20), " +
            "phone VARCHAR(10) UNIQUE, " +
            "disease VARCHAR(100))";

        String doctorTable =
            "CREATE TABLE IF NOT EXISTS doctors (" +
            "doctor_id INT PRIMARY KEY, " +
            "name VARCHAR(100) NOT NULL, " +
            "specialization VARCHAR(100), " +
            "consultation_fee DOUBLE, " +
            "available BOOLEAN)";

        String appointmentTable =
            "CREATE TABLE IF NOT EXISTS appointments (" +
            "appointment_id INT PRIMARY KEY, " +
            "patient_id INT, " +
            "doctor_id INT, " +
            "appointment_date DATE, " +
            "appointment_time TIME, " +
            "status VARCHAR(20), " +
            "FOREIGN KEY (patient_id) REFERENCES patients(patient_id), " +
            "FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id))";

        try (Statement stmt = connection.createStatement()) {

            stmt.executeUpdate(patientTable);
            stmt.executeUpdate(doctorTable);
            stmt.executeUpdate(appointmentTable);

            System.out.println("Database tables ready!");

        } catch (SQLException e) {

            System.out.println("Table creation error: "
                    + e.getMessage());
        }
    }

    // 3. Insert Patient
    public boolean savePatient(Patient patient) {

        String sql =
            "INSERT INTO patients VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, patient.getPatientId());
            ps.setString(2, patient.getName());
            ps.setInt(3, patient.getAge());
            ps.setString(4, patient.getGender());
            ps.setString(5, patient.getPhone());
            ps.setString(6, patient.getDisease());

            ps.executeUpdate();

            System.out.println("Patient saved in database!");

            return true;

        } catch (SQLException e) {

            System.out.println("Patient save error: "
                    + e.getMessage());

            return false;
        }
    }

    // 4. Display All Patients
    public void displayPatients() {

        String sql = "SELECT * FROM patients";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== DATABASE PATIENTS =====");

            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;

                System.out.println(
                    "ID: " + rs.getInt("patient_id")
                );

                System.out.println(
                    "Name: " + rs.getString("name")
                );

                System.out.println(
                    "Age: " + rs.getInt("age")
                );

                System.out.println(
                    "Gender: " + rs.getString("gender")
                );

                System.out.println(
                    "Phone: " + rs.getString("phone")
                );

                System.out.println(
                    "Disease: " + rs.getString("disease")
                );

                System.out.println("----------------------");
            }

            if (!hasRows) {
                System.out.println("No patients found in database.");
            }

        } catch (SQLException e) {

            System.out.println("Patient display error: "
                    + e.getMessage());
        }
    }

    // 5. Update Patient
    public boolean updatePatient(Patient patient) {

        String sql =
            "UPDATE patients SET name=?, age=?, gender=?, " +
            "phone=?, disease=? WHERE patient_id=?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setString(1, patient.getName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getDisease());
            ps.setInt(6, patient.getPatientId());

            int rows = ps.executeUpdate();

            System.out.println(rows + " patient record updated.");

            return rows > 0;

        } catch (SQLException e) {

            System.out.println("Patient update error: "
                    + e.getMessage());

            return false;
        }
    }

    // 6. Delete Patient
    public boolean deletePatient(int id) {

        String sql =
            "DELETE FROM patients WHERE patient_id=?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            System.out.println(rows + " patient record deleted.");

            return rows > 0;

        } catch (SQLException e) {

            System.out.println("Patient delete error: "
                    + e.getMessage());

            return false;
        }
    }

    // 7. Insert Doctor
    public boolean saveDoctor(Doctor doctor) {

        String sql =
            "INSERT INTO doctors VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, doctor.getDoctorId());
            ps.setString(2, doctor.getName());
            ps.setString(3, doctor.getSpecialization());
            ps.setDouble(4, doctor.getConsultationFee());
            ps.setBoolean(5, doctor.isAvailable());

            ps.executeUpdate();

            System.out.println("Doctor saved in database!");

            return true;

        } catch (SQLException e) {

            System.out.println("Doctor save error: "
                    + e.getMessage());

            return false;
        }
    }

    // 8. Display Doctors
    public void displayDoctors() {

        String sql = "SELECT * FROM doctors";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== DATABASE DOCTORS =====");

            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;

                System.out.println(
                    "ID: " + rs.getInt("doctor_id")
                );

                System.out.println(
                    "Name: " + rs.getString("name")
                );

                System.out.println(
                    "Specialization: "
                    + rs.getString("specialization")
                );

                System.out.println(
                    "Fee: Rs. "
                    + rs.getDouble("consultation_fee")
                );

                System.out.println(
                    "Available: " + rs.getBoolean("available")
                );

                System.out.println("----------------------");
            }

            if (!hasRows) {
                System.out.println("No doctors found in database.");
            }

        } catch (SQLException e) {

            System.out.println("Doctor display error: "
                    + e.getMessage());
        }
    }

    // 9. Insert Appointment
    public boolean saveAppointment(Appointment appointment) {

        String sql =
            "INSERT INTO appointments VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, appointment.getAppointmentId());

            ps.setInt(2,
                appointment.getPatient().getPatientId());

            ps.setInt(3,
                appointment.getDoctor().getDoctorId());

            ps.setDate(4,
                Date.valueOf(appointment.getAppointmentDate()));

            ps.setTime(5,
                Time.valueOf(appointment.getAppointmentTime()));

            ps.setString(6, appointment.getStatus());

            ps.executeUpdate();

            System.out.println("Appointment saved in database!");

            return true;

        } catch (SQLException e) {

            System.out.println("Appointment save error: "
                    + e.getMessage());

            return false;
        }
    }

    // 10. Display Appointments
    public void displayAppointments() {

        String sql =
            "SELECT a.appointment_id, p.name AS patient_name, " +
            "d.name AS doctor_name, a.appointment_date, " +
            "a.appointment_time, a.status " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id = p.patient_id " +
            "JOIN doctors d ON a.doctor_id = d.doctor_id";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== DATABASE APPOINTMENTS =====");

            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;

                System.out.println(
                    "Appointment ID: "
                    + rs.getInt("appointment_id")
                );

                System.out.println(
                    "Patient: " + rs.getString("patient_name")
                );

                System.out.println(
                    "Doctor: " + rs.getString("doctor_name")
                );

                System.out.println(
                    "Date: " + rs.getDate("appointment_date")
                );

                System.out.println(
                    "Time: " + rs.getTime("appointment_time")
                );

                System.out.println(
                    "Status: " + rs.getString("status")
                );

                System.out.println("----------------------");
            }

            if (!hasRows) {
                System.out.println("No appointments found in database.");
            }

        } catch (SQLException e) {

            System.out.println("Appointment display error: "
                    + e.getMessage());
        }
    }

    public boolean updateAppointmentStatus(int appointmentId, String status) {
        String sql = "UPDATE appointments SET status=? WHERE appointment_id=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, appointmentId);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Appointment status update error: "
                    + e.getMessage());
            return false;
        }
    }

    public boolean rescheduleAppointment(int appointmentId,
                                         LocalDate newDate,
                                         LocalTime newTime) {
        String sql = "UPDATE appointments SET appointment_date=?, " +
                "appointment_time=?, status='RESCHEDULED' WHERE appointment_id=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(newDate));
            ps.setTime(2, Time.valueOf(newTime));
            ps.setInt(3, appointmentId);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Appointment reschedule error: "
                    + e.getMessage());
            return false;
        }
    }

    private static ArrayList<Patient> readPatients(Connection con) throws SQLException {
        ArrayList<Patient> list = new ArrayList<>();
        String sql = "SELECT patient_id, name, age, gender, phone, disease FROM patients";

        try (PreparedStatement statement = con.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                try {
                    list.add(new Patient(
                        result.getInt("patient_id"),
                        result.getString("name"),
                        result.getInt("age"),
                        result.getString("gender"),
                        result.getString("phone"),
                        result.getString("disease")
                    ));
                } catch (IllegalArgumentException e) {
                    System.out.println("Skipping invalid patient row from database: "
                            + e.getMessage());
                }
            }
        }
        return list;
    }

    public ArrayList<Patient> getPatientsFromDatabase() {
        if (connection == null) {
            return getPatientFromDatabase();
        }
        try {
            return readPatients(connection);
        } catch (SQLException e) {
            System.out.println("Error in getting patients: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public ArrayList<Doctor> getDoctorsFromDatabase() {
        ArrayList<Doctor> list = new ArrayList<>();
        if (connection == null) {
            return list;
        }
        String sql = "SELECT doctor_id, name, specialization, consultation_fee, available FROM doctors";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                try {
                    Doctor doctor = new Doctor(
                        result.getInt("doctor_id"),
                        result.getString("name"),
                        result.getString("specialization"),
                        result.getDouble("consultation_fee")
                    );
                    doctor.setAvailable(result.getBoolean("available"));
                    list.add(doctor);
                } catch (IllegalArgumentException e) {
                    System.out.println("Skipping invalid doctor row from database: "
                            + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error in getting doctors: " + e.getMessage());
        }
        return list;
    }

    public ArrayList<Appointment> getAppointmentsFromDatabase(
            PatientManager patientManager,
            DoctorManager doctorManager) {
        ArrayList<Appointment> list = new ArrayList<>();
        if (connection == null) {
            return list;
        }
        String sql = "SELECT appointment_id, patient_id, doctor_id, " +
                "appointment_date, appointment_time, status FROM appointments";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                try {
                    int appointmentId = result.getInt("appointment_id");
                    int patientId = result.getInt("patient_id");
                    int doctorId = result.getInt("doctor_id");
                    Date sqlDate = result.getDate("appointment_date");
                    Time sqlTime = result.getTime("appointment_time");
                    String status = result.getString("status");

                    Patient patient = patientManager.getPatientById(patientId);
                    Doctor doctor = doctorManager.getDoctorById(doctorId);

                    if (patient == null || doctor == null || sqlDate == null || sqlTime == null) {
                        System.out.println("Skipping incomplete appointment row ID "
                                + appointmentId + " from database.");
                        continue;
                    }

                    list.add(new Appointment(
                        appointmentId,
                        patient,
                        doctor,
                        sqlDate.toLocalDate(),
                        sqlTime.toLocalTime(),
                        status
                    ));
                } catch (IllegalArgumentException e) {
                    System.out.println("Skipping invalid appointment row from database: "
                            + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error in getting appointments: " + e.getMessage());
        }
        return list;
    }

    // 11. Close Database Connection
    public void closeConnection() {

        try {

            if (connection != null && !connection.isClosed()) {

                connection.close();

                System.out.println("Database connection closed!");
            }

        } catch (SQLException e) {

            System.out.println("Connection closing error: "
                    + e.getMessage());
        }
    }

    public static ArrayList<Patient> getPatientFromDatabase() {
        try (Connection con = DriverManager.getConnection(getUrl(), getUser(), getPassword())) {
            return readPatients(con);
        } catch (SQLException e) {
            System.out.println("Error in getting patients: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
