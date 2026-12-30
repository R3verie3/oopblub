package Pet;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * 2D canvas that renders the pet's room and animated sprite.
 */
public class GamePanel extends JPanel {

    final int originalTileSize = 16;
    final int scale = 3;
    final int tileSize = originalTileSize * scale; // 48px
    final int maxScreenCol = 10;
    final int maxScreenRow = 6;
    final int screenWidth = tileSize * maxScreenCol;  // 480px
    final int screenHeight = tileSize * maxScreenRow; // 288px

    private static final Font REACTION_FONT = new Font("SansSerif", Font.BOLD, 14);

    private final SpriteLoader spriteLoader = new SpriteLoader();
    private final Timer animTimer;
    private String stage = "Telur";
    private int animFrame = 0;
    private String reactionText = null;
    private int reactionTicks = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(screenWidth, screenHeight));

        animTimer = new Timer(450, e -> {
            animFrame = (animFrame + 1) % 2;
            if (reactionTicks > 0) {
                reactionTicks--;
                if (reactionTicks == 0) {
                    reactionText = null;
                }
            }
            repaint();
        });
        animTimer.start();
    }

    public void stopAnimation() {
        animTimer.stop();
    }

    public void setStage(String stage) {
        this.stage = stage;
        repaint();
    }

    public void triggerReaction(String text) {
        this.reactionText = text;
        this.reactionTicks = 3;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        drawRoom(g2);
        drawPet(g2);
        drawReaction(g2);

        g2.dispose();
    }

    private void drawRoom(Graphics2D g2) {
        int floorY = screenHeight - tileSize * 2;
        g2.setColor(new Color(224, 234, 244));
        g2.fillRect(0, 0, screenWidth, floorY);

        // Simple gym floor & mat
        g2.setColor(new Color(205, 180, 145));
        g2.fillRect(0, floorY, screenWidth, screenHeight - floorY);

        int matW = tileSize * 4;
        int matH = tileSize;
        int matX = (screenWidth - matW) / 2;
        int matY = floorY + (tileSize / 2);
        g2.setColor(new Color(85, 145, 195));
        g2.fillRoundRect(matX, matY, matW, matH, 16, 16);
    }

    private void drawPet(Graphics2D g2) {
        BufferedImage sprite = spriteLoader.getSprite(stage, animFrame);
        int drawSize = tileSize * 2; // 96x96 for clear visibility
        int x = (screenWidth - drawSize) / 2;
        int y = (screenHeight - drawSize) / 2 + 12;
        g2.drawImage(sprite, x, y, drawSize, drawSize, null);
    }

    private void drawReaction(Graphics2D g2) {
        if (reactionText == null) {
            return;
        }
        g2.setFont(REACTION_FONT);
        int textW = g2.getFontMetrics().stringWidth(reactionText);
        int boxW = textW + 20;
        int boxH = 26;
        int boxX = (screenWidth - boxW) / 2;
        int boxY = 24;

        g2.setColor(new Color(255, 255, 255, 230));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 12, 12);
        g2.setColor(new Color(70, 90, 110));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 12, 12);
        g2.drawString(reactionText, boxX + 10, boxY + 18);
    }
}
