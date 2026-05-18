package sarisarirush;

import java.awt.*;
import javax.imageio.ImageIO;
import java.io.InputStream;

/**
 * INHERITANCE: Player extends GameEntity.
 * ENCAPSULATION: score, health, speed are private with getters/setters.
 */
public class Player extends GameEntity {

    // ENCAPSULATION: private fields
    private int score;
    private int health;
    private int maxHealth = 3;
    private int speed = 20;
    private boolean movingLeft  = false;
    private boolean movingRight = false;

    // Shield power-up
    private boolean shielded    = false;
    private int shieldTimer     = 0;
    private static final int SHIELD_DURATION = 300; // ~5 seconds at 60fps

    // Basket image
    private Image basketImg;

    public Player(int x, int y) {
        super(x, y, 70, 75);
        this.score  = 0;
        this.health = maxHealth;
        loadBasket();
    }

    private void loadBasket() {
        try {
            InputStream is = getClass().getResourceAsStream("/assets/basket_icon.png");
            if (is != null) basketImg = ImageIO.read(is);
        } catch (Exception e) {
            System.err.println("Could not load basket_icon.png");
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    @Override
    public void update() {
        // Move left but don't go past left wall
        if (movingLeft)
            setX(Math.max(0, getX() - speed));

        // Move right but don't go past right wall
        if (movingRight)
            setX(Math.min(GamePanel.GAME_WIDTH - getWidth(), getX() + speed));

        // Count down shield timer
        if (shielded) {
            shieldTimer--;
            if (shieldTimer <= 0) shielded = false;
        }
    }

    // ── DRAW ──────────────────────────────────────────────────────────────────
    @Override
    public void draw(Graphics2D g2d) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        // Draw basket PNG or fallback brown box
        if (basketImg != null) {
            g2d.drawImage(basketImg, x, y, w, h, null);
        } else {
            g2d.setColor(new Color(205, 133, 63));
            g2d.fillRoundRect(x, y, w, h, 12, 12);
            g2d.setColor(new Color(139, 90, 43));
            g2d.setStroke(new BasicStroke(3f));
            g2d.drawRoundRect(x, y, w, h, 12, 12);
            g2d.setStroke(new BasicStroke(1f));
        }

        // Blue glowing ring when shield is active
        if (shielded) {
            float alpha = 0.4f + 0.3f * (float) Math.sin(shieldTimer * 0.2f);
            g2d.setColor(new Color(0, 180, 255, (int)(alpha * 255)));
            g2d.setStroke(new BasicStroke(4f));
            g2d.drawRoundRect(x - 5, y - 5, w + 10, h + 10, 16, 16);
            g2d.setStroke(new BasicStroke(1f));
        }
    }

    // ── ACTIONS ───────────────────────────────────────────────────────────────
    public void activateShield() {
        shielded    = true;
        shieldTimer = SHIELD_DURATION;
    }

    public void moveLeft(boolean b)   { movingLeft  = b; }
    public void moveRight(boolean b)  { movingRight = b; }
    public void addScore(int pts)     { this.score += pts; }

    public void loseHealth() {
        if (shielded) return; // shield blocks damage
        if (health > 0) health--;
    }

    public boolean isAlive() { return health > 0; }

    // ENCAPSULATION: getters and setters
    public int  getScore()      { return score; }
    public int  getHealth()     { return health; }
    public int  getMaxHealth()  { return maxHealth; }
    public boolean isShielded() { return shielded; }
    public void setScore(int s)  { this.score  = s; }
    public void setHealth(int h) { this.health = h; }
}