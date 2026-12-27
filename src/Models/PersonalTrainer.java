package Models;

public class PersonalTrainer extends User {
    private String specialization;

    public PersonalTrainer(int id, String name, String username, String password, String specialization) {
        super(id, name, username, password);
        this.specialization = specialization;
    }

    @Override
    public String getRole() {
        return "PT";
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public String toString() {
        return super.toString() + ", spesialisasi: " + specialization;
    }
}
