package Pet;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Loads pet sprites from assets/sprites/<stage>_<frame>.png
 * (telur_0.png, bayi_0.png, anak_0.png, remaja_0.png, dewasa_0.png, ..._1.png).
 * Falls back to built-in 16x16 pixel-art placeholders when sprite files are missing.
 */
public class SpriteLoader {

    private static final String SPRITE_DIR = "assets/sprites/";
    private static final int SPRITE_SIZE = 16;
    private static final int FRAME_COUNT = 2;

    private final Map<String, BufferedImage[]> cache = new HashMap<>();

    public BufferedImage getSprite(String stage, int frame) {
        String key = (stage == null ? "telur" : stage.toLowerCase());
        BufferedImage[] frames = cache.computeIfAbsent(key, this::loadStageFrames);
        return frames[Math.floorMod(frame, frames.length)];
    }

    private BufferedImage[] loadStageFrames(String key) {
        BufferedImage[] frames = new BufferedImage[FRAME_COUNT];
        for (int i = 0; i < FRAME_COUNT; i++) {
            String filename = key + "_" + i + ".png";
            BufferedImage loaded = tryLoadImage(filename);
            frames[i] = (loaded != null) ? loaded : createPlaceholder(key, i);
        }
        return frames;
    }

    private BufferedImage tryLoadImage(String filename) {
        File file = new File(SPRITE_DIR + filename);
        if (file.isFile()) {
            try {
                return ImageIO.read(file);
            } catch (IOException ignored) {
                // Fall back to placeholder if file is unreadable
            }
        }
        try (InputStream stream = SpriteLoader.class.getResourceAsStream("/" + SPRITE_DIR + filename)) {
            if (stream != null) {
                return ImageIO.read(stream);
            }
        } catch (IOException ignored) {
            // Fall back to placeholder
        }
        return null;
    }

    private BufferedImage createPlaceholder(String stageKey, int frame) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        int bob = (frame % 2 == 1) ? -1 : 0;

        switch (stageKey) {
            case "bayi":
                drawSlimePet(g, bob, new Color(110, 215, 255), new Color(65, 165, 220), false, false);
                break;
            case "anak":
                drawSlimePet(g, bob, new Color(95, 210, 195), new Color(55, 160, 150), false, false);
                break;
            case "remaja":
                drawSlimePet(g, bob, new Color(120, 225, 150), new Color(65, 175, 100), true, false);
                break;
            case "dewasa":
                drawSlimePet(g, bob, new Color(255, 195, 95), new Color(220, 140, 45), true, true);
                break;
            default:
                drawEgg(g, bob);
                break;
        }

        g.dispose();
        return img;
    }

    private void drawEgg(Graphics2D g, int bob) {
        g.setColor(new Color(245, 238, 220));
        g.fillOval(4, 3 + bob, 8, 10);
        g.setColor(new Color(185, 170, 145));
        g.drawOval(4, 3 + bob, 8, 10);
        g.setColor(new Color(110, 200, 235));
        g.fillRect(6, 6 + bob, 2, 2);
        g.fillRect(9, 9 + bob, 2, 2);
    }

    private void drawSlimePet(Graphics2D g, int bob, Color body, Color shade, boolean headband, boolean crown) {
        // Shadow
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(3, 13, 10, 2);

        // Body
        g.setColor(body);
        g.fillRoundRect(3, 5 + bob, 10, 8, 4, 4);
        g.setColor(shade);
        g.fillRect(4, 11 + bob, 8, 2);

        // Eyes
        g.setColor(new Color(30, 35, 45));
        g.fillRect(5, 8 + bob, 2, 2);
        g.fillRect(9, 8 + bob, 2, 2);

        // Gym headband for Remaja+
        if (headband) {
            g.setColor(new Color(225, 70, 70));
            g.fillRect(3, 6 + bob, 10, 2);
        }

        // Crown for Dewasa
        if (crown) {
            g.setColor(new Color(255, 220, 60));
            g.fillRect(5, 3 + bob, 1, 2);
            g.fillRect(8, 2 + bob, 1, 3);
            g.fillRect(10, 3 + bob, 1, 2);
            g.fillRect(5, 4 + bob, 6, 1);
        }
    }
}
