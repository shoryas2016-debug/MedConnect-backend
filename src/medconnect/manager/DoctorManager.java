package medconnect.manager;

import medconnect.model.Doctor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Comparator;
import java.util.stream.Collectors;

public class DoctorManager {

    private static final Map<String, String> CONDITION_TO_SPECIALIZATION =
            buildConditionMap();

    // Store doctor records
    private ArrayList<Doctor> doctors = new ArrayList<>();

    // Search doctors quickly using ID
    private HashMap<Integer, Doctor> doctorMap = new HashMap<>();

    public DoctorManager() {
    }

    private static Map<String, String> buildConditionMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("hypertension", "Cardiologist");
        map.put("blood pressure", "Cardiologist");
        map.put("heart", "Cardiologist");
        map.put("cardiac", "Cardiologist");
        map.put("chest pain", "Cardiologist");
        map.put("migraine", "Neurologist");
        map.put("headache", "Neurologist");
        map.put("seizure", "Neurologist");
        map.put("nerve", "Neurologist");
        map.put("skin", "Dermatologist");
        map.put("rash", "Dermatologist");
        map.put("acne", "Dermatologist");
        map.put("eczema", "Dermatologist");
        map.put("tooth", "Dentist");
        map.put("dental", "Dentist");
        map.put("gum", "Dentist");
        map.put("child", "Pediatrician");
        map.put("pediatric", "Pediatrician");
        map.put("bone", "Orthopedic");
        map.put("fracture", "Orthopedic");
        map.put("joint", "Orthopedic");
        map.put("knee", "Orthopedic");
        map.put("back pain", "Orthopedic");
        map.put("pregnancy", "Gynecologist");
        map.put("gyne", "Gynecologist");
        map.put("ear", "ENT Specialist");
        map.put("nose", "ENT Specialist");
        map.put("throat", "ENT Specialist");
        map.put("sinus", "ENT Specialist");
        map.put("eye", "Ophthalmologist");
        map.put("vision", "Ophthalmologist");
        map.put("diabetes", "General Physician");
        map.put("asthma", "General Physician");
        map.put("allergy", "General Physician");
        map.put("fever", "General Physician");
        map.put("cold", "General Physician");
        map.put("flu", "General Physician");
        return map;
    }

    public void loadFromDatabase(List<Doctor> dbDoctors) {
        doctors.clear();
        doctorMap.clear();

        if (dbDoctors == null) {
            return;
        }

        for (Doctor doctor : dbDoctors) {
            if (doctor == null || doctorMap.containsKey(doctor.getDoctorId())) {
                continue;
            }
            doctors.add(doctor);
            doctorMap.put(doctor.getDoctorId(), doctor);
        }
    }

    public Doctor getDoctorById(int id) {
        return doctorMap.get(id);
    }

    // 1. Add Doctor
    public boolean addDoctor(Doctor doctor) {

        if (doctorMap.containsKey(doctor.getDoctorId())) {
            System.out.println("Doctor ID already exists!");
            return false;
        }

        doctors.add(doctor);
        doctorMap.put(doctor.getDoctorId(), doctor);

        System.out.println("Doctor added successfully!");

        return true;
    }

    // 2. Display All Doctors
    public void displayAllDoctors() {

        if (doctors.isEmpty()) {
            System.out.println("No doctors available!");
            return;
        }

        for (Doctor doctor : doctors) {
            doctor.displayDoctor();
        }
    }

    // 3. Search Doctor by ID
    public Doctor searchDoctor(int id) {

        Doctor doctor = doctorMap.get(id);

        if (doctor == null) {
            System.out.println("Doctor not found!");
        }

        return doctor;
    }

    // 4. Search Doctor by Specialization
    // Lambda Expression and Stream API
    public void searchBySpecialization(String specialization) {

        ArrayList<Doctor> result = doctors.stream()
            .filter(d -> d.getSpecialization()
                    .equalsIgnoreCase(specialization))
            .collect(Collectors.toCollection(ArrayList::new));

        if (result.isEmpty()) {
            System.out.println("No doctor found for this specialization!");
            return;
        }

        System.out.println("\nDoctors with specialization: "
                + specialization);

        result.forEach(Doctor::displayDoctor);
    }

    // 5. Update Doctor Details
    public boolean updateDoctor(int id, String name,
                                String specialization, double fee) {

        Doctor doctor = doctorMap.get(id);

        if (doctor == null) {
            System.out.println("Doctor not found!");
            return false;
        }

        try {
            doctor.setName(name);
            doctor.setSpecialization(specialization);
            doctor.setConsultationFee(fee);

            System.out.println("Doctor updated successfully!");
            return true;

        } catch (IllegalArgumentException e) {

            System.out.println("Update failed: " + e.getMessage());
            return false;
        }
    }

    // 6. Delete Doctor
    public boolean deleteDoctor(int id) {

        Doctor doctor = doctorMap.remove(id);

        if (doctor == null) {
            System.out.println("Doctor not found!");
            return false;
        }

        doctors.remove(doctor);

        System.out.println("Doctor deleted successfully!");

        return true;
    }

    // 7. Sort Doctors by Consultation Fee
    public void sortByFee() {

        ArrayList<Doctor> sortedDoctors =
                new ArrayList<>(doctors);

        Collections.sort(
            sortedDoctors,
            Comparator.comparingDouble(Doctor::getConsultationFee)
        );

        System.out.println("\nDoctors Sorted by Consultation Fee:");

        sortedDoctors.forEach(Doctor::displayDoctor);
    }

    // 8. Display Available Doctors
    public void displayAvailableDoctors() {

        ArrayList<Doctor> availableDoctors = doctors.stream()
            .filter(Doctor::isAvailable)
            .collect(Collectors.toCollection(ArrayList::new));

        if (availableDoctors.isEmpty()) {
            System.out.println("No available doctors found!");
            return;
        }

        availableDoctors.forEach(Doctor::displayDoctor);
    }

    // 9. Recommend available doctors for a given disease/condition
    public List<Doctor> recommendDoctors(String disease) {
        List<Doctor> availableDoctors = doctors.stream()
            .filter(Doctor::isAvailable)
            .sorted(Comparator.comparingDouble(Doctor::getConsultationFee))
            .collect(Collectors.toList());

        if (availableDoctors.isEmpty()) {
            System.out.println("No available doctors found in database!");
            return availableDoctors;
        }

        String normalized = (disease == null) ? "" : disease.trim().toLowerCase();
        String targetSpecialization = resolveSpecialization(normalized);

        List<Doctor> matches = availableDoctors.stream()
            .filter(d -> {
                String spec = d.getSpecialization().toLowerCase();
                if (targetSpecialization != null && spec.equalsIgnoreCase(targetSpecialization)) {
                    return true;
                }
                return !normalized.isEmpty() && spec.contains(normalized);
            })
            .collect(Collectors.toList());

        if (!matches.isEmpty()) {
            System.out.println("\n===== RECOMMENDED DOCTORS FOR: "
                    + disease + " =====");
            if (targetSpecialization != null) {
                System.out.println("Matched Specialization: " + targetSpecialization);
            }
            matches.forEach(Doctor::displayDoctor);
            return matches;
        }

        List<Doctor> fallback = availableDoctors.stream()
            .filter(d -> d.getSpecialization().equalsIgnoreCase("General Physician"))
            .collect(Collectors.toList());

        if (fallback.isEmpty()) {
            fallback = availableDoctors;
        }

        System.out.println("\n===== RECOMMENDED DOCTORS FOR: "
                + disease + " =====");
        System.out.println("No exact specialist available; showing general/lowest-fee available option(s):");
        fallback.forEach(Doctor::displayDoctor);
        return fallback;
    }

    private String resolveSpecialization(String normalizedDisease) {
        if (normalizedDisease.isEmpty()) {
            return null;
        }
        for (Map.Entry<String, String> entry : CONDITION_TO_SPECIALIZATION.entrySet()) {
            if (normalizedDisease.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    // 10. Get Total Doctors
    public int getTotalDoctors() {
        return doctors.size();
    }

    // 11. Change Doctor Availability
    public void changeAvailability(int id, boolean status) {

        Doctor doctor = doctorMap.get(id);

        if (doctor == null) {
            System.out.println("Doctor not found!");
            return;
        }

        doctor.setAvailable(status);

        System.out.println("Doctor availability updated!");
    }
}
