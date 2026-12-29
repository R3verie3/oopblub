package Pet;

/**
 * Contract between the Pet GUI and the backend/database/shop/workout systems.
 * Teammates implementing DB persistence, Pitty/Admin workout approval, or Shop
 * purchases can provide their own implementation of this interface.
 */
public interface PetService {

    enum PetAction {
        FEED,
        PLAY,
        PET
    }

    /**
     * Navigation callbacks so the Pet Page can trigger other screens
     * (Shop, Workout Submission, Dashboard) once those pages exist.
     */
    interface NavigationListener {
        void onOpenShop();
        void onOpenWorkoutSubmit();
        void onBackToDashboard();
    }

    /** Returns the current pet state (e.g., fetched from DB or memory). */
    PetState getPetState();

    /** Handles a user interaction with the pet and returns the updated state. */
    PetState interact(PetAction action);

    /**
     * Hook for when an Admin approves a workout (directly or via Pitty).
     * Adds XP (advancing growth stage if threshold is reached), coins, and streak.
     */
    PetState applyApprovedWorkout(int xpGained, int coinsGained, int newStreakDays);
}
