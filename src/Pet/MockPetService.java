package Pet;

/**
 * In-memory mock implementation of PetService for standalone testing
 * before the database, Pitty/Admin approval, and Shop systems are connected.
 */
public class MockPetService implements PetService {

    private final PetState state;

    public MockPetService() {
        this.state = new PetState(
            "Blub",
            PetState.GrowthStage.EGG,
            40,
            3,
            120,
            75,
            "Ready to train!"
        );
    }

    @Override
    public PetState getPetState() {
        return state;
    }

    @Override
    public PetState interact(PetAction action) {
        switch (action) {
            case FEED:
                if (state.getCoins() < 10) {
                    state.setStatusMessage("Not enough coins to buy a treat (10 coins).");
                    return state;
                }
                state.setCoins(state.getCoins() - 10);
                state.setHappiness(state.getHappiness() + 15);
                addXp(15);
                state.setStatusMessage(state.getPetName() + " enjoyed the snack! (+15 XP, -10 coins)");
                break;
            case PLAY:
                state.setHappiness(state.getHappiness() + 10);
                addXp(10);
                state.setStatusMessage(state.getPetName() + " had fun playing! (+10 XP)");
                break;
            case PET:
                state.setHappiness(state.getHappiness() + 5);
                state.setStatusMessage(state.getPetName() + " looks happy! (+5 happiness)");
                break;
        }
        return state;
    }

    @Override
    public PetState applyApprovedWorkout(int xpGained, int coinsGained, int newStreakDays) {
        state.setCoins(state.getCoins() + coinsGained);
        state.setStreakDays(newStreakDays);
        addXp(xpGained);
        state.setStatusMessage("Workout approved! +" + xpGained + " XP, +" + coinsGained + " coins.");
        return state;
    }

    private void addXp(int amount) {
        int totalXp = state.getXp() + amount;
        while (state.getStage() != PetState.GrowthStage.ADULT
                && totalXp >= state.getXpToNextStage()) {
            totalXp -= state.getXpToNextStage();
            state.setStage(state.getStage().next());
        }
        if (state.getStage() == PetState.GrowthStage.ADULT) {
            totalXp = Math.min(totalXp, state.getXpToNextStage());
        }
        state.setXp(totalXp);
    }
}
