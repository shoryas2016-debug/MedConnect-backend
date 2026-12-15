package medconnect.manager;

import medconnect.model.Patient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class PatientManager {

    private ArrayList<Patient> patients = new ArrayList<>();

    private HashMap<Integer, Patient> patientMap = new HashMap<>();

    private HashSet<String> phoneNumbers = new HashSet<>();

    private int nextId = 101;

    public void loadFromDatabase(List<Patient> dbPatients) {
        patients.clear();
        patientMap.clear();
        phoneNumbers.clear();
        nextId = 101;

        if (dbPatients == null) {
            return;
        }

        for (Patient patient : dbPatients) {
            if (patient == null || patientMap.containsKey(patient.getPatientId())) {
                continue;
            }
            patients.add(patient);
            patientMap.put(patient.getPatientId(), patient);
            phoneNumbers.add(patient.getPhone());

            if (patient.getPatientId() >= nextId) {
                nextId = patient.getPatientId() + 1;
            }
        }
    }

    public boolean addPatient(Patient patient) {

        if (patientMap.containsKey(patient.getPatientId())) {
            System.out.println("Patient ID already exists!");
            return false;
        }

        if (phoneNumbers.contains(patient.getPhone())) {
            System.out.println("Phone number already registered!");
            return false;
        }

        patients.add(patient);
        patientMap.put(patient.getPatientId(), patient);
        phoneNumbers.add(patient.getPhone());

        if (patient.getPatientId() >= nextId) {
            nextId = patient.getPatientId() + 1;
        }

        System.out.println("Patient registered successfully!");
        System.out.println("Patient ID: " + patient.getPatientId());

        return true;
    }

    public Patient getPatientById(int id) {
        return patientMap.get(id);
    }

    public Patient searchPatient(int id) {

        Patient patient = patientMap.get(id);

        if (patient == null) {
            System.out.println("Patient not found!");
        }

        return patient;
    }

    public boolean updatePatient(int id, String name,
                                 int age, String gender,
                                 String phone, String disease) {

        Patient oldPatient = patientMap.get(id);

        if (oldPatient == null) {
            System.out.println("Patient not found!");
            return false;
        }

        if (!oldPatient.getPhone().equals(phone)
                && phoneNumbers.contains(phone)) {

            System.out.println("Phone number already registered!");
            return false;
        }

        try {

            Patient updatedPatient = new Patient(
                id, name, age, gender, phone, disease
            );

            int index = patients.indexOf(oldPatient);

            patients.set(index, updatedPatient);

            patientMap.put(id, updatedPatient);

            phoneNumbers.remove(oldPatient.getPhone());
            phoneNumbers.add(phone);

            System.out.println("Patient updated successfully!");

            return true;

        } catch (IllegalArgumentException e) {

            System.out.println("Update failed: " + e.getMessage());
            return false;
        }
    }

    public boolean deletePatient(int id) {

        Patient patient = patientMap.get(id);

        if (patient == null) {
            System.out.println("Patient not found!");
            return false;
        }

        patients.remove(patient);
        patientMap.remove(id);
        phoneNumbers.remove(patient.getPhone());

        System.out.println("Patient deleted successfully!");

        return true;
    }

    public void displayAllPatients() {

        if (patients.isEmpty()) {
            System.out.println("No patient records available!");
            return;
        }

        for (Patient patient : patients) {
            patient.displayPatient();
        }
    }

    // 6. Sort Patients by Name
    public void sortPatientsByName() {

        ArrayList<Patient> sortedList =
                new ArrayList<>(patients);

        Collections.sort(
            sortedList,
            Comparator.comparing(
                Patient::getName,
                String.CASE_INSENSITIVE_ORDER
            )
        );

        System.out.println("\nPatients Sorted by Name:");

        for (Patient patient : sortedList) {
            patient.displayPatient();
        }
    }

    public void exportToCSV() {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter("patients.csv"))) {

            writer.write("ID,Name,Age,Gender,Phone,Disease");
            writer.newLine();

            for (Patient patient : patients) {
                writer.write(patient.toString());
                writer.newLine();
            }

            System.out.println("Patient records exported successfully!");

        } catch (IOException e) {

            System.out.println("File export error: " + e.getMessage());
        }
    }

    public ArrayList<Patient> importFromCSV() {

        ArrayList<Patient> importedPatients = new ArrayList<>();
        int imported = 0;

        try (BufferedReader reader =
                new BufferedReader(new FileReader("patients.csv"))) {

            String line;

            reader.readLine();

            while ((line = reader.readLine()) != null) {

                try {

                    String[] data = line.split(",", -1);

                    if (data.length != 6) {
                        throw new IllegalArgumentException(
                            "Invalid CSV record"
                        );
                    }

                    int id = Integer.parseInt(data[0]);
                    String name = data[1];
                    int age = Integer.parseInt(data[2]);
                    String gender = data[3];
                    String phone = data[4];
                    String disease = data[5];

                    Patient patient = new Patient(
                        id, name, age, gender, phone, disease
                    );

                    if (addPatient(patient)) {
                        importedPatients.add(patient);
                        imported++;
                    }

                } catch (IllegalArgumentException e) {

                    System.out.println(
                        "Skipping invalid record: " + e.getMessage()
                    );
                }
            }

            System.out.println(imported + " patients imported successfully!");

        } catch (IOException e) {

            System.out.println("File import error: " + e.getMessage());
        }

        return importedPatients;
    }

    public int getTotalPatients() {
        return patients.size();
    }

    public int generatePatientId() {
        return nextId++;
    }
}
