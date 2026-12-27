package Models;

// Aturan poin yang bisa diubah Admin
public class PointRule {
    private int ptPoints = 100;
    private int targetBonus = 20;
    private int selfPoints = 50;
    private int streakBonus = 30;
    private int streakTarget = 3;

    public int getPtPoints() {
        return ptPoints;
    }

    public void setPtPoints(int ptPoints) {
        this.ptPoints = ptPoints;
    }

    public int getTargetBonus() {
        return targetBonus;
    }

    public void setTargetBonus(int targetBonus) {
        this.targetBonus = targetBonus;
    }

    public int getSelfPoints() {
        return selfPoints;
    }

    public void setSelfPoints(int selfPoints) {
        this.selfPoints = selfPoints;
    }

    public int getStreakBonus() {
        return streakBonus;
    }

    public void setStreakBonus(int streakBonus) {
        this.streakBonus = streakBonus;
    }

    public int getStreakTarget() {
        return streakTarget;
    }

    public void setStreakTarget(int streakTarget) {
        this.streakTarget = streakTarget;
    }
}
