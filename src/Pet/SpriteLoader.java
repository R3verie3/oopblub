package Pet;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Loads pet sprites from assets/sprites/<stage>_<frame>.png (e.g. egg_0.png, egg_1.png).
 * Falls back to built-in 16x16 pixel-art placeholders when sprite files are not present,
 * so real PNG assets can be dropped in later with no code changes.
 */
public class SpriteLoader {

    private static final String SPRITE_DIR = "assets/sprites/";
    private static final int SPRITE_SIZE = 16;
    private static final int FRAME_COUNT = 2;

    private final Map<PetState.GrowthStage, BufferedImage[]> cache =
        new EnumMap<>(PetState.GrowthStage.class);

    public BufferedImage getSprite(PetState.GrowthStage stage, int frame) {
        BufferedImage[] frames = cache.computeIfAbsent(stage, this::loadStageFrames);
        return frames[Math.floorMod(frame, frames.length)];
    }

    private BufferedImage[] loadStageFrames(PetState.GrowthStage stage) {
        BufferedImage[] frames = new BufferedImage[FRAME_COUNT];
        String key = stage.name().toLowerCase();
        for (int i = 0; i < FRAME_COUNT; i++) {
            String filename = key + "_" + i + ".png";
            BufferedImage loaded = tryLoadImage(filename);
            frames[i] = (loaded != null) ? loaded : createPlaceholder(stage, i);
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

    private BufferedImage createPlaceholder(PetState.GrowthStage stage, int frame) {
        BufferedImage img = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        int bob = (frame % 2 == 1) ? -1 : 0;

        switch (stage) {
            case EGG:
                drawEgg(g, bob);
                break;
            case BABY:
                drawSlimePet(g, bob, new Color(110, 215, 255), new Color(65, 165, 220), false, false);
                break;
            case TEEN:
                drawSlimePet(g, bob, new Color(120, 225, 150), new Color(65, 175, 100), true, false);
                break;
            case ADULT:
                drawSlimePet(g, bob, new Color(255, 195, 95), new Color(220, 140, 45), true, true);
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

        // Gym headband for Teen+
        if (headband) {
            g.setColor(new Color(225, 70, 70));
            g.fillRect(3, 6 + bob, 10, 2);
        }

        // Crown for Adult
        if (crown) {
            g.setColor(new Color(255, 220, 60));
            g.fillRect(5, 3 + bob, 1, 2);
            g.fillRect(8, 2 + bob, 1, 3);
            g.fillRect(10, 3 + bob, 1, 2);
            g.fillRect(5, 4 + bob, 6, 1);
        }
    }
}
