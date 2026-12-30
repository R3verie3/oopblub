package Models;

import java.util.ArrayList;

// 1 session berisi banyak workout
public abstract class Session implements Approvable {
    public static final String PENDING = "PENDING";     // menunggu persetujuan
    public static final String ACTIVE = "ACTIVE";       // disetujui, target sedang dikerjakan
    public static final String COMPLETED = "COMPLETED"; // target selesai, poin masuk
    public static final String REJECTED = "REJECTED";   // ditolak, bisa diajukan ulang

    private final int id;
    private final Member member;
    private final PersonalTrainer trainer;
    private final String date;
    private final ArrayList<Workout> workouts;
    private String status;
    private String note;
    private int earnedPoints;

    public Session(int id, Member member, String date) {
        this.id = id;
        this.member = member;
        this.trainer = member.getTrainer();
        this.date = date;
        workouts = new ArrayList<>();
        status = PENDING;
        note = "-";
        earnedPoints = 0;
    }

    // Berbeda untuk sesi PT dan sesi mandiri (polymorphism)
    public abstract String getType();

    public abstract int calculatePoints(PointRule rule);

    // Siapa yang berhak mengecek target sudah selesai atau belum
    public abstract boolean canBeCheckedBy(User user);

    @Override
    public void reject(User user, String note) {
        if (needApprovalFrom(user)) {
            status = REJECTED;
            this.note = note;
        }
    }

    // Target tercapai: poin masuk ke member
    public void complete(PointRule rule, String note) {
        if (status.equals(ACTIVE)) {
            status = COMPLETED;
            this.note = note;
            member.addStreak();
            member.getPet().resetPlays();
            earnedPoints = calculatePoints(rule);
            member.addPoints(earnedPoints);
        }
    }

    // Target tidak tercapai: tidak dapat poin
    public void fail(String note) {
        if (status.equals(ACTIVE)) {
            status = REJECTED;
            this.note = note;
            member.resetStreak();
        }
    }

    // Ajukan ulang sesi yang ditolak
    public void resubmit() {
        if (status.equals(REJECTED)) {
            status = PENDING;
        }
    }

    // Sesi yang masih berjalan (belum selesai dan belum ditolak)
    public boolean isOpen() {
        return status.equals(PENDING) || status.equals(ACTIVE);
    }

    // Workout hanya boleh diubah sebelum sesi disetujui
    public boolean isEditable() {
        return status.equals(PENDING) || status.equals(REJECTED);
    }

    public double getTotalWeight() {
        double total = 0;
        for (Workout w : workouts) {
            total += w.getTotalWeight();
        }
        return total;
    }

    public int getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public PersonalTrainer getTrainer() {
        return trainer;
    }

    public String getDate() {
        return date;
    }

    public ArrayList<Workout> getWorkouts() {
        return workouts;
    }

    public String getStatus() {
        return status;
    }

    protected void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public int getEarnedPoints() {
        return earnedPoints;
    }

    @Override
    public String toString() {
        return "Sesi #" + id + " " + getType() + " | " + date + " | Member: " + member.getName()
                + " | PT: " + trainer.getName() + " | " + status;
    }
}
