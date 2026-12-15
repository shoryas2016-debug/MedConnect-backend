package medconnect.model;

public class Patient {

    private final int patientId;
    private String name;
    private int age;
    private String gender;
    private String phone;
    private String disease;

    // Constructor
    public Patient(int patientId, String name, int age,
                   String gender, String phone, String disease) {

        if (patientId <= 0) {
            throw new IllegalArgumentException("Invalid Patient ID!");
        }

        this.patientId = patientId;

        setName(name);
        setAge(age);
        setGender(gender);
        setPhone(phone);
        setDisease(disease);
    }

    // Getters
    public int getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getPhone() {
        return phone;
    }

    public String getDisease() {
        return disease;
    }

    // Setters with validation
    public void setName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty!");
        }

        this.name = name.trim();
    }

    public void setAge(int age) {

        if (age <= 0 || age > 120) {
            throw new IllegalArgumentException("Invalid age!");
        }

        this.age = age;
    }

    public void setGender(String gender) {

        if (gender == null ||
            !(gender.equalsIgnoreCase("Male") ||
              gender.equalsIgnoreCase("Female") ||
              gender.equalsIgnoreCase("Other"))) {

            throw new IllegalArgumentException("Invalid gender!");
        }

        this.gender = gender;
    }

    public void setPhone(String phone) {

        if (phone == null || !phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                "Phone number must contain exactly 10 digits!"
            );
        }

        this.phone = phone;
    }

    public void setDisease(String disease) {

        if (disease == null || disease.trim().isEmpty()) {
            throw new IllegalArgumentException("Disease cannot be empty!");
        }

        this.disease = disease.trim();
    }

    public void updateDetails(String name, int age,
                              String gender, String phone,
                              String disease) {
        setName(name);
        setAge(age);
        setGender(gender);
        setPhone(phone);
        setDisease(disease);
    }

    public void displayPatient() {
        System.out.println("\n------ PATIENT DETAILS ------");

        System.out.println("Patient ID : " + patientId);
        System.out.println("Name       : " + name);
        System.out.println("Age        : " + age);
        System.out.println("Gender     : " + gender);
        System.out.println("Phone      : " + phone);
        System.out.println("Disease    : " + disease);

        System.out.println("-----------------------------");
    }

    @Override
    public String toString() {

        return patientId + "," + name + "," + age + ","
                + gender + "," + phone + "," + disease;
    }
}
