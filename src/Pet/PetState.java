package Pet;

public class PetState {

    public enum GrowthStage {
        EGG("Egg", 100),
        BABY("Baby", 250),
        TEEN("Teen", 500),
        ADULT("Adult", 500);

        private final String displayName;
        private final int xpThreshold;

        GrowthStage(String displayName, int xpThreshold) {
            this.displayName = displayName;
            this.xpThreshold = xpThreshold;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getXpThreshold() {
            return xpThreshold;
        }

        public GrowthStage next() {
            GrowthStage[] stages = values();
            int nextIndex = ordinal() + 1;
            return nextIndex < stages.length ? stages[nextIndex] : this;
        }
    }

    private String petName;
    private GrowthStage stage;
    private int xp;
    private int streakDays;
    private int coins;
    private int happiness;
    private String statusMessage;

    public PetState(String petName, GrowthStage stage, int xp, int streakDays, int coins, int happiness, String statusMessage) {
        this.petName = petName;
        this.stage = stage;
        this.xp = xp;
        this.streakDays = streakDays;
        this.coins = coins;
        this.happiness = Math.max(0, Math.min(100, happiness));
        this.statusMessage = statusMessage;
    }

    public String getPetName() { return petName; }

    public GrowthStage getStage() { return stage; }
    public void setStage(GrowthStage stage) { this.stage = stage; }

    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = Math.max(0, xp); }

    public int getXpToNextStage() { return stage.getXpThreshold(); }

    public int getStreakDays() { return streakDays; }
    public void setStreakDays(int streakDays) { this.streakDays = Math.max(0, streakDays); }

    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = Math.max(0, coins); }

    public int getHappiness() { return happiness; }
    public void setHappiness(int happiness) { this.happiness = Math.max(0, Math.min(100, happiness)); }

    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
}
