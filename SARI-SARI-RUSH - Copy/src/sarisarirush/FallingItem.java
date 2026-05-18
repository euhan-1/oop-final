package sarisarirush;

import java.awt.*;
import javax.imageio.ImageIO;
import java.io.InputStream;
import java.util.Random;

/**
 * INHERITANCE: FallingItem extends GameEntity.
 * POLYMORPHISM: draw() is overridden — each item type renders differently at runtime.
 */
public class FallingItem extends GameEntity {

    public enum ItemType {
        CANDY, SOFTDRINK, CHIPS,  // good items — add score
        SPOILED_FOOD,             // bad item  — lose health when caught
        SHIELD                    // power-up  — temporary invincibility
    }

    // ENCAPSULATION: private fields
    private ItemType type;
    private float speed;
    private boolean caught = false;
    private boolean missed = false;

    // Images loaded once, shared across all FallingItem instances
    private static Image imgCandy;
    private static Image imgSoftdrink;
    private static Image imgChips;
    private static Image imgSpoiled;
    private static Image imgShield;
    private static boolean imagesLoaded = false;

    // Points per item type
    private static final int[] ITEM_SCORES = {
        10,  // CANDY
        15,  // SOFTDRINK
        10,  // CHIPS
        0,   // SPOILED_FOOD
        0    // SHIELD
    };

    public FallingItem(int x, float speed) {
        super(x, -25, 50, 50);
        this.speed = speed;

        // Load images only once
        if (!imagesLoaded) loadImages();

        // Random type — shield and spoiled are rarer
        Random rng = new Random();
        int roll = rng.nextInt(20);
        if      (roll < 5) type = ItemType.CANDY;
        else if (roll < 10) type = ItemType.SOFTDRINK;
        else if (roll < 14) type = ItemType.CHIPS;
        else if (roll < 16) type = ItemType.SPOILED_FOOD;
        else               type = ItemType.SHIELD;
    }

    // ── IMAGE LOADING ─────────────────────────────────────────────────────────
    private static void loadImages() {
        imgCandy     = loadImg("good_item_candy.png");
        imgSoftdrink = loadImg("good_item_softdrink.png");
        imgChips     = loadImg("good_item_chips.png");
        imgSpoiled   = loadImg("bad_item_spoiledFood.png");
        imgShield    = loadImg("power_up_shield.png");
        imagesLoaded = true;
    }

    private static Image loadImg(String filename) {
        try {
            InputStream is = FallingItem.class
                .getResourceAsStream("/assets/" + filename);
            if (is == null) {
                System.err.println("Missing: " + filename);
                return null;
            }
            return ImageIO.read(is);
        } catch (Exception e) {
            System.err.println("Error loading: " + filename);
            return null;
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    @Override
    public void update() {
        setY((int)(getY() + speed));
    }

    // ── DRAW ──────────────────────────────────────────────────────────────────
    /**
     * POLYMORPHISM: draw() is overridden from GameEntity.
     * Each item type draws itself differently at runtime.
     */
    @Override
    public void draw(Graphics2D g2d) {
        if (caught || missed) return;

        int x = getX(), y = getY(), s = getWidth();

        // Drop shadow
        g2d.setColor(new Color(0, 0, 0, 50));
        g2d.fillOval(x + 4, y + s - 4, s - 8, 8);

        // Pick the right PNG per type — this is POLYMORPHISM
        Image img = switch (type) {
            case CANDY        -> imgCandy;
            case SOFTDRINK    -> imgSoftdrink;
            case CHIPS        -> imgChips;
            case SPOILED_FOOD -> imgSpoiled;
            case SHIELD       -> imgShield;
        };

        if (img != null) {
            g2d.drawImage(img, x, y, s, s, null);
        } else {
            // Fallback colored box if PNG missing
            g2d.setColor(getFallbackColor());
            g2d.fillRoundRect(x, y, s, s, 10, 10);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 9));
            g2d.drawString(type.name(), x + 2, y + s / 2);
        }

        // Glowing blue border for shield
        if (type == ItemType.SHIELD) {
            g2d.setColor(new Color(0, 200, 255, 150));
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawRoundRect(x, y, s, s, 10, 10);
            g2d.setStroke(new BasicStroke(1f));
        }

        // Glowing red border for spoiled food warning
        if (type == ItemType.SPOILED_FOOD) {
            g2d.setColor(new Color(220, 50, 50, 180));
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawRoundRect(x, y, s, s, 10, 10);
            g2d.setStroke(new BasicStroke(1f));
        }
    }

    private Color getFallbackColor() {
        return switch (type) {
            case CANDY        -> new Color(255, 100, 180);
            case SOFTDRINK    -> new Color(100, 180, 255);
            case CHIPS        -> new Color(255, 200, 50);
            case SPOILED_FOOD -> new Color(100, 120, 50);
            case SHIELD       -> new Color(0, 200, 255);
        };
    }

    // ── GETTERS ───────────────────────────────────────────────────────────────
    public boolean isGoodItem()  {
        return type == ItemType.CANDY ||
               type == ItemType.SOFTDRINK ||
               type == ItemType.CHIPS;
    }

    public boolean isBadItem()    { return type == ItemType.SPOILED_FOOD; }
    public boolean isShieldItem() { return type == ItemType.SHIELD; }
    public int     getPoints()    { return ITEM_SCORES[type.ordinal()]; }
    public boolean isCaught()     { return caught; }
    public boolean isMissed()     { return missed; }
    public void    setCaught()    { caught = true; }
    public void    setMissed()    { missed = true; }
    public ItemType getType()     { return type; }
}