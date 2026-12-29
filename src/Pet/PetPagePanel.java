package Pet;

import Models.Member;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Pet Page UI backed directly by Models.Member and Models.Pet.
 */
public class PetPagePanel extends JPanel {

    private static final int FEED_COST = 10;

    private final Member member;
    private final GamePanel gamePanel = new GamePanel();
    private final JLabel nameStageLabel = new JLabel("", SwingConstants.LEFT);
    private final JLabel streakLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel pointsLabel = new JLabel("", SwingConstants.RIGHT);
    private final JProgressBar xpBar = new JProgressBar();
    private final JProgressBar happinessBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel("Siap berlatih!", SwingConstants.CENTER);
    private JButton playButton;

    public PetPagePanel(Member member) {
        this.member = member;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(245, 247, 250));

        add(buildHudPanel(), BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        refresh();
    }

    /** Opens the Pet GUI window for the given member without closing the main CLI app. */
    public static void openWindow(Member member) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("GUI pet tidak bisa dibuka di lingkungan tanpa layar.");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame(member.getPet().getName());
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            window.setResizable(false);

            PetPagePanel petPage = new PetPagePanel(member);
            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    petPage.gamePanel.stopAnimation();
                }
            });

            window.add(petPage);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

    public void refresh() {
        Models.Pet pet = member.getPet();

        nameStageLabel.setText(pet.getName() + " Lv." + pet.getLevel() + " [" + pet.getStage() + "]");
        streakLabel.setText("Streak: " + member.getStreak());
        pointsLabel.setText("Poin: " + member.getPoints());

        xpBar.setMaximum(pet.getXpToNextLevel());
        xpBar.setValue(pet.getXp());
        xpBar.setString("XP: " + pet.getXp() + " / " + pet.getXpToNextLevel());

        happinessBar.setValue(pet.getHappiness());
        happinessBar.setString("Happiness: " + pet.getHappiness() + "%");

        playButton.setText("Play (" + pet.getPlaysRemaining() + "/" + Models.Pet.MAX_PLAYS_PER_WORKOUT + ")");
        playButton.setEnabled(pet.getPlaysRemaining() > 0);

        gamePanel.setStage(pet.getStage());
    }

    private JPanel buildHudPanel() {
        JPanel hud = new JPanel(new BorderLayout(6, 6));
        hud.setOpaque(false);

        JPanel topRow = new JPanel(new GridLayout(1, 3, 8, 0));
        topRow.setOpaque(false);
        Font headerFont = new Font("SansSerif", Font.BOLD, 14);
        nameStageLabel.setFont(headerFont);
        streakLabel.setFont(headerFont);
        pointsLabel.setFont(headerFont);
        pointsLabel.setForeground(new Color(180, 125, 10));
        topRow.add(nameStageLabel);
        topRow.add(streakLabel);
        topRow.add(pointsLabel);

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
        interactRow.add(createButton("Feed (-" + FEED_COST + "p)", this::feedPet));
        playButton = createButton("Play", this::playWithPet);
        interactRow.add(playButton);
        interactRow.add(createButton("Pet", this::petCreature));

        bottom.add(statusLabel, BorderLayout.NORTH);
        bottom.add(interactRow, BorderLayout.SOUTH);
        return bottom;
    }

    private JButton createButton(String label, Runnable action) {
        JButton btn = new JButton(label);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private void feedPet() {
        Models.Pet pet = member.getPet();
        if (!member.spendPoints(FEED_COST)) {
            statusLabel.setText("Poin tidak cukup untuk memberi makan (" + FEED_COST + " poin).");
            return;
        }
        pet.addHappiness(15);
        pet.addXp(15);
        statusLabel.setText(pet.getName() + " suka makanannya! (+15 XP, -" + FEED_COST + " poin)");
        gamePanel.triggerReaction("+Yum!");
        refresh();
    }

    private void playWithPet() {
        Models.Pet pet = member.getPet();
        if (!pet.usePlay()) {
            statusLabel.setText("Selesaikan workout dulu untuk bermain lagi! (0/"
                    + Models.Pet.MAX_PLAYS_PER_WORKOUT + ")");
            refresh();
            return;
        }
        pet.addHappiness(10);
        pet.addXp(10);
        statusLabel.setText(pet.getName() + " senang bermain! (+10 XP, sisa "
                + pet.getPlaysRemaining() + "/" + Models.Pet.MAX_PLAYS_PER_WORKOUT + ")");
        gamePanel.triggerReaction("Fun!");
        refresh();
    }

    private void petCreature() {
        Models.Pet pet = member.getPet();
        pet.addHappiness(5);
        statusLabel.setText(pet.getName() + " terlihat bahagia! (+5 happiness)");
        gamePanel.triggerReaction("<3");
        refresh();
    }
}
