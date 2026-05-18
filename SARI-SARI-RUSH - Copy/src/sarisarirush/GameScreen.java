package sarisarirush;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import java.io.InputStream;

public class GameScreen {

    private GamePanel gamePanel;

    // Game objects
    private Player player;
    private List<FallingItem> items = new ArrayList<>();
    private List<ScorePopup> popups = new ArrayList<>();
    private Random rng = new Random();

    // Background
    private Image bgImage;

    // Spawning
    private int spawnTimer    = 0;
    private int spawnInterval = 40;
    private float itemSpeed   = 12.0f;

    // Wave
    private int wave      = 1;
    private int waveTimer = 0;

    // Colors
    private static final Color ACCENT     = new Color(255, 200, 30);
    private static final Color RED_ACCENT = new Color(220, 60, 60);

    public GameScreen(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
        loadBackground();
        initKeyListener();
    }

    // ── IMAGE LOADING ─────────────────────────────────────────────────────────
    private void loadBackground() {
        try {
            InputStream is = getClass()
                .getResourceAsStream("/assets/gameplay_bg.png");
            if (is != null) bgImage = ImageIO.read(is);
        } catch (Exception e) {
            System.err.println("Could not load gameplay_bg.png");
        }
    }

    // ── KEY LISTENER ──────────────────────────────────────────────────────────
    private void initKeyListener() {
        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gamePanel.getState() != GamePanel.State.PLAYING) return;
                if (e.getKeyCode() == KeyEvent.VK_LEFT  ||
                    e.getKeyCode() == KeyEvent.VK_A)
                    player.moveLeft(true);
                if (e.getKeyCode() == KeyEvent.VK_RIGHT ||
                    e.getKeyCode() == KeyEvent.VK_D)
                    player.moveRight(true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (gamePanel.getState() != GamePanel.State.PLAYING) return;
                if (e.getKeyCode() == KeyEvent.VK_LEFT  ||
                    e.getKeyCode() == KeyEvent.VK_A)
                    player.moveLeft(false);
                if (e.getKeyCode() == KeyEvent.VK_RIGHT ||
                    e.getKeyCode() == KeyEvent.VK_D)
                    player.moveRight(false);
            }
        });
    }

    // ── START GAME ────────────────────────────────────────────────────────────
    public void startGame() {
        // Spawn player at bottom center
        player = new Player(
            GamePanel.GAME_WIDTH / 2 - 35,
            GamePanel.GAME_HEIGHT - 85
        );
        items.clear();
        popups.clear();
        spawnTimer    = 0;
        spawnInterval = 40;
        itemSpeed     = 12.0f;
        wave          = 1;
        waveTimer     = 0;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    public void update() {
        player.update();

        // Spawn a new item
        spawnTimer++;
        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0;
            int x = rng.nextInt(GamePanel.GAME_WIDTH - 60);
            items.add(new FallingItem(x, itemSpeed));
        }

        // Increase difficulty every 10 seconds
        waveTimer++;
        if (waveTimer >= 600) {
            waveTimer     = 0;
            wave++;
            itemSpeed     = Math.min(12f, itemSpeed + 4.5f);
            spawnInterval = Math.max(30, spawnInterval - 5);
        }

        // Check collisions
        Iterator<FallingItem> it = items.iterator();
        while (it.hasNext()) {
            FallingItem item = it.next();
            item.update();

            if (!item.isCaught() && !item.isMissed()) {

                // Basket caught the item
                if (item.getBounds().intersects(player.getBounds())) {
                    item.setCaught();

                    if (item.isGoodItem()) {
                        int pts = item.getPoints();
                        player.addScore(pts);
                        popups.add(new ScorePopup(
                            "+" + pts,
                            item.getX(), item.getY(),
                            ACCENT));

                    } else if (item.isBadItem()) {
                        player.loseHealth();
                        popups.add(new ScorePopup(
                            "ARAY!",
                            item.getX(), item.getY(),
                            RED_ACCENT));

                    } else if (item.isShieldItem()) {
                        player.activateShield();
                        popups.add(new ScorePopup(
                            "SHIELD!",
                            item.getX(), item.getY(),
                            new Color(0, 200, 255)));
                    }

                // Item fell past the bottom
                } else if (item.getY() > GamePanel.GAME_HEIGHT + 10) {
                    item.setMissed();
                }
            }

            // Remove item when fully off screen
            if (item.getY() > GamePanel.GAME_HEIGHT + 50) it.remove();
        }

        // Update popups
        popups.removeIf(p -> p.isDone());
        popups.forEach(ScorePopup::update);

        // Check game over
        if (!player.isAlive()) {
            gamePanel.goToGameOver(player.getScore());
        }
    }

    // ── DRAW ──────────────────────────────────────────────────────────────────
    public void draw(Graphics2D g2d) {
        drawBackground(g2d);
        drawHUD(g2d);

        for (FallingItem item : items) item.draw(g2d);
        player.draw(g2d);
        for (ScorePopup p : popups) p.draw(g2d);

        // Wave label at bottom
        g2d.setFont(new Font("Impact", Font.PLAIN, 13));
        g2d.setColor(new Color(255, 255, 255, 100));
        int waveW = g2d.getFontMetrics().stringWidth("WAVE " + wave);
        g2d.drawString("WAVE " + wave,
            GamePanel.GAME_WIDTH / 2 - waveW / 2,
            GamePanel.GAME_HEIGHT - 8);
    }

    private void drawBackground(Graphics2D g2d) {
        if (bgImage != null) {
            g2d.drawImage(bgImage, 0, 0,
                GamePanel.GAME_WIDTH, GamePanel.GAME_HEIGHT, null);
        } else {
            // Fallback gradient
            GradientPaint bg = new GradientPaint(
                0, 0, new Color(15, 25, 45),
                0, GamePanel.GAME_HEIGHT, new Color(30, 70, 40));
            g2d.setPaint(bg);
            g2d.fillRect(0, 0, GamePanel.GAME_WIDTH, GamePanel.GAME_HEIGHT);
        }
    }

    private void drawHUD(Graphics2D g2d) {
        // Score box — top left
        g2d.setColor(new Color(0, 0, 0, 140));
        g2d.fillRoundRect(10, 8, 130, 36, 8, 8);
        g2d.setFont(new Font("Impact", Font.PLAIN, 11));
        g2d.setColor(ACCENT);
        g2d.drawString("PISO", 20, 22);
        g2d.setFont(new Font("Impact", Font.PLAIN, 20));
        g2d.setColor(Color.WHITE);
        g2d.drawString("P" + player.getScore(), 20, 40);

        // Wave box — top center
        g2d.setColor(new Color(0, 0, 0, 140));
        g2d.fillRoundRect(GamePanel.GAME_WIDTH / 2 - 50, 8, 100, 36, 8, 8);
        g2d.setFont(new Font("Impact", Font.PLAIN, 11));
        g2d.setColor(new Color(255, 255, 255, 160));
        int ww = g2d.getFontMetrics().stringWidth("WAVE");
        g2d.drawString("WAVE", GamePanel.GAME_WIDTH / 2 - ww / 2, 22);
        g2d.setFont(new Font("Impact", Font.PLAIN, 20));
        g2d.setColor(Color.WHITE);
        String waveStr = String.valueOf(wave);
        int wsw = g2d.getFontMetrics().stringWidth(waveStr);
        g2d.drawString(waveStr, GamePanel.GAME_WIDTH / 2 - wsw / 2, 40);

        // Hearts — top right
        g2d.setColor(new Color(0, 0, 0, 140));
        g2d.fillRoundRect(GamePanel.GAME_WIDTH - 140, 8, 130, 36, 8, 8);
        g2d.setFont(new Font("Dialog", Font.PLAIN, 20));
        for (int i = 0; i < player.getMaxHealth(); i++) {
            g2d.setColor(i < player.getHealth()
                ? RED_ACCENT
                : new Color(80, 80, 80));
            g2d.drawString("♥", GamePanel.GAME_WIDTH - 125 + i * 38, 36);
        }

        // Shield indicator — below wave box
        if (player.isShielded()) {
            g2d.setFont(new Font("Impact", Font.PLAIN, 13));
            g2d.setColor(new Color(0, 200, 255));
            String shield = "SHIELD ACTIVE";
            int sw = g2d.getFontMetrics().stringWidth(shield);
            g2d.drawString(shield,
                GamePanel.GAME_WIDTH / 2 - sw / 2, 56);
        }
    }

    // ── SCORE POPUP ───────────────────────────────────────────────────────────
    private static class ScorePopup {
        private final String text;
        private float x, y;
        private int life = 50;
        private final Color color;

        ScorePopup(String text, int x, int y, Color color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }

        void update() { y -= 1.5f; life--; }
        boolean isDone() { return life <= 0; }

        void draw(Graphics2D g2d) {
            float alpha = Math.min(1f, life / 20f);
            g2d.setFont(new Font("Impact", Font.PLAIN, 18));
            g2d.setColor(new Color(
                color.getRed(), color.getGreen(), color.getBlue(),
                (int)(alpha * 255)));
            g2d.drawString(text, (int)x, (int)y);
        }
    }

    // ── GETTER ────────────────────────────────────────────────────────────────
    public Player getPlayer() { return player; }
}