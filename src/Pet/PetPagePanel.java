package Pet;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

/**
 * Main Pet Page UI combining:
 * - Top HUD (name, stage, XP progress bar, consistency streak, coins, happiness)
 * - Center 2D GamePanel (animated pet sprite)
 * - Bottom controls (pet interactions + navigation hooks for Shop/Workout/Dashboard)
 */
public class PetPagePanel extends JPanel {

    private final PetService petService;
    private PetService.NavigationListener navigationListener;

    private final GamePanel gamePanel = new GamePanel();
    private final JLabel nameStageLabel = new JLabel("", SwingConstants.LEFT);
    private final JLabel streakLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel coinsLabel = new JLabel("", SwingConstants.RIGHT);
    private final JProgressBar xpBar = new JProgressBar();
    private final JProgressBar happinessBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);

    public PetPagePanel(PetService petService) {
        this.petService = petService;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(245, 247, 250));

        add(buildHudPanel(), BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        refresh();
    }

    public void setNavigationListener(PetService.NavigationListener listener) {
        this.navigationListener = listener;
    }

    /** Refreshes all HUD labels, bars, and pet sprite from PetService. */
    public void refresh() {
        updateView(petService.getPetState());
    }

    private void updateView(PetState state) {
        nameStageLabel.setText(state.getPetName() + "  [" + state.getStage().getDisplayName() + "]");
        streakLabel.setText("Streak: " + state.getStreakDays() + " days");
        coinsLabel.setText("Coins: " + state.getCoins());

        xpBar.setMaximum(state.getXpToNextStage());
        xpBar.setValue(state.getXp());
        xpBar.setString("Growth XP: " + state.getXp() + " / " + state.getXpToNextStage());

        happinessBar.setValue(state.getHappiness());
        happinessBar.setString("Happiness: " + state.getHappiness() + "%");

        statusLabel.setText(state.getStatusMessage());
        gamePanel.setStage(state.getStage());
    }

    private JPanel buildHudPanel() {
        JPanel hud = new JPanel(new BorderLayout(6, 6));
        hud.setOpaque(false);

        JPanel topRow = new JPanel(new GridLayout(1, 3, 8, 0));
        topRow.setOpaque(false);
        Font headerFont = new Font("SansSerif", Font.BOLD, 14);
        nameStageLabel.setFont(headerFont);
        streakLabel.setFont(headerFont);
        coinsLabel.setFont(headerFont);
        coinsLabel.setForeground(new Color(180, 125, 10));
        topRow.add(nameStageLabel);
        topRow.add(streakLabel);
        topRow.add(coinsLabel);

        JPanel barsRow = new JPanel(new GridLayout(1, 2, 10, 0));
        barsRow.setOpaque(false);
        xpBar.setStringPainted(true);
        happinessBar.setStringPainted(true);
        barsRow.add(xpBar);
        barsRow.add(happinessBar);

        hud.add(topRow, BorderLayout.NORTH);
        hud.add(barsRow, BorderLayout.SOUTH);
        return hud;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.setOpaque(false);

        statusLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(70, 80, 95));

        JPanel interactRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        interactRow.setOpaque(false);
        interactRow.add(createActionButton("Feed (-10c)", PetService.PetAction.FEED, "+Yum!"));
        interactRow.add(createActionButton("Play", PetService.PetAction.PLAY, "Fun!"));
        interactRow.add(createActionButton("Pet", PetService.PetAction.PET, "<3"));

        JPanel navRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        navRow.setOpaque(false);
        navRow.add(createNavButton("Shop", "Shop page not connected yet.",
            PetService.NavigationListener::onOpenShop));
        navRow.add(createNavButton("Log Workout", "Workout submission page not connected yet.",
            PetService.NavigationListener::onOpenWorkoutSubmit));
        navRow.add(createNavButton("Dashboard", "Dashboard page not connected yet.",
            PetService.NavigationListener::onBackToDashboard));

        bottom.add(statusLabel, BorderLayout.NORTH);
        bottom.add(interactRow, BorderLayout.CENTER);
        bottom.add(navRow, BorderLayout.SOUTH);
        return bottom;
    }

    private JButton createActionButton(String label, PetService.PetAction action, String reaction) {
        JButton btn = new JButton(label);
        btn.addActionListener(e -> {
            PetState updated = petService.interact(action);
            gamePanel.triggerReaction(reaction);
            updateView(updated);
        });
        return btn;
    }

    private JButton createNavButton(String label, String missingPageMessage,
            Consumer<PetService.NavigationListener> action) {
        JButton btn = new JButton(label);
        btn.addActionListener(e -> {
            if (navigationListener != null) {
                action.accept(navigationListener);
            } else {
                statusLabel.setText(missingPageMessage);
            }
        });
        return btn;
    }
}
