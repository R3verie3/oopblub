package Models;

public class Member extends User {
    private PersonalTrainer trainer; // PT pembimbing (aggregation)
    private int points;
    private int streak; // jumlah sesi yang selesai berturut-turut
    private Pet pet; // Pet yang dimiliki member
    public Member(int id, String name, String username, String password, PersonalTrainer trainer) {
        super(id, name, username, password);
        this.trainer = trainer;
        points = 0;
        streak = 0;
        pet = new Pet(name + "'s Pet");
    }

    @Override
    public String getRole() {
        return "Member";
    }

    // Dipanggil saat sesi selesai. Bagian pet bisa menambah XP pet di sini.
    public void addPoints(int amount) {
        points += amount;
        pet.addXp(amount); 
    }

    public boolean spendPoints(int amount) {
        if (amount <= 0 || points < amount) {
            return false;
        }
        points -= amount;
        return true;
    }

    public Pet getPet() {
        return pet;
    }
    
    public void addStreak() {
        streak++;
    }

    public void resetStreak() {
        streak = 0;
    }

    public PersonalTrainer getTrainer() {
        return trainer;
    }

    public void setTrainer(PersonalTrainer trainer) {
        this.trainer = trainer;
    }

    public int getPoints() {
        return points;
    }

    public int getStreak() {
        return streak;
    }

    @Override
    public String toString() {
        return super.toString() + ", PT: " + trainer.getName() + ", poin: " + points + ", streak: " + streak;
    }
}
