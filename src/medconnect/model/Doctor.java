package medconnect.model;

public class Doctor {

    // Doctor details (Encapsulation)
    private final int doctorId;
    private String name;
    private String specialization;
    private double consultationFee;
    private boolean available;

    // Constructor
    public Doctor(int doctorId, String name,
                  String specialization, double consultationFee) {

        if (doctorId <= 0) {
            throw new IllegalArgumentException("Invalid Doctor ID!");
        }

        this.doctorId = doctorId;

        setName(name);
        setSpecialization(specialization);
        setConsultationFee(consultationFee);

        this.available = true;
    }

    // Getters
    public int getDoctorId() {
        return doctorId;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public boolean isAvailable() {
        return available;
    }

    // Setters with validation
    public void setName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be empty!");
        }

        this.name = name.trim();
    }

    public void setSpecialization(String specialization) {

        if (specialization == null ||
            specialization.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Specialization cannot be empty!"
            );
        }

        this.specialization = specialization.trim();
    }

    public void setConsultationFee(double consultationFee) {

        if (consultationFee < 0) {
            throw new IllegalArgumentException("Invalid consultation fee!");
        }

        this.consultationFee = consultationFee;
    }

    // Update availability
    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Display doctor details
    public void displayDoctor() {

        System.out.println("\n------ DOCTOR DETAILS ------");

        System.out.println("Doctor ID: " + doctorId);
        System.out.println("Name: " + name);
        System.out.println("Specialization: " + specialization);
        System.out.println("Consultation Fee: Rs. " + consultationFee);

        System.out.println("Availability: "
                + (available ? "Available" : "Unavailable"));

        System.out.println("----------------------------");
    }

    // Convert doctor object into String
    @Override
    public String toString() {

        return doctorId + "," + name + "," + specialization
                + "," + consultationFee + "," + available;
    }
}
