package Models;

public class Pet{
    private String name;
    private int level;
    private int xp;

    public Pet(String name) {
        this.name = name;
        this.level = 1;
        this.xp = 0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    

    public int getLevel() {
        return level;
    }

    public int getXp() {
        return xp;
    }

    public int getXpToNextLevel() {
        return level * 100; 
    }

    public String getStage() {
    if (level >= 15) {
        return "Dewasa";
        }
    if (level >= 10) {
        return "Remaja";
        }
    if (level >= 5) {
        return "Anak";
        }
    if (level >= 2) {
        return "Bayi";
        }
    return "Telur";
    }

    public void addXp(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("XP tidak boleh negatif");
        }
        xp = xp + amount;
        while (xp >= getXpToNextLevel()) {
            xp = xp - getXpToNextLevel();
            level++;
        }
    }

    @Override
    public String toString() {
        return "Pet{name='" + name + "', level=" + level + ", xp=" + xp + "}";
    }
}