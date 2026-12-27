package Models;

// 1 workout, contoh: Bench Press 2 set x 8 reps x 3 kg
public class Workout {
    private String name;
    private int sets;
    private int reps;
    private double weight;

    public Workout(String name, int sets, int reps, double weight) {
        this.name = name;
        this.sets = sets;
        this.reps = reps;
        this.weight = weight;
    }

    // Total beban yang diangkat, dipakai untuk memantau progres
    public double getTotalWeight() {
        return sets * reps * weight;
    }

    public String getName() {
        return name;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public double getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return name + " - " + sets + " set x " + reps + " reps x " + weight + " kg";
    }
}
