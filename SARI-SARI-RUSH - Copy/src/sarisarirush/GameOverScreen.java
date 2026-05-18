package sarisarirush;

import java.awt.*;
import java.awt.event.*;

public class GameOverScreen {

    private GamePanel gamePanel;

    // Typing state
    private String playerName = "";

    // Colors
    private static final Color ACCENT     = new Color(255, 200, 30);
    private static final Color RED_ACCENT = new Color(220, 60, 60);

    // Button
    private Rectangle btnSave;
    private Point mousePos = new Point();

    public GameOverScreen(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
        initButton();
        initListeners();
    }

    // ── BUTTON POSITION ───────────────────────────────────────────────────────
    private void initButton() {
        int cx = GamePanel.GAME_WIDTH / 2;
        btnSave = new Rectangle(cx - 110, 355, 220, 44);
    }

    // ── LISTENERS ─────────────────────────────────────────────────────────────
    private void initListeners() {
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (gamePanel.getState() != GamePanel.State.GAME_OVER) return;
                handleClick(e.getPoint());
            }
        });

        gamePanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mousePos = e.getPoint();
                gamePanel.repaint();
            }
        });

        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gamePanel.getState() != GamePanel.State.GAME_OVER) return;
                handleKeyPress(e);
            }

            @Override
            public void keyTyped(KeyEvent e) {
                if (gamePanel.getState() != GamePanel.State.GAME_OVER) return;
                handleKeyTyped(e);
            }
        });
    }

    // ── CLICK HANDLING ────────────────────────────────────────────────────────
    private void handleClick(Point p) {
        if (btnSave.contains(p) && !playerName.isBlank()) {
            saveScore();
        }
    }

    private void saveScore() {
        if (playerName.isBlank()) return;

        // Save name to GamePanel first
        gamePanel.setPlayerName(playerName);

        // Add to leaderboard
        gamePanel.getLeaderboard().addEntry(
            playerName,
            gamePanel.getFinalScore()
        );

        // Get rank
        int rank = gamePanel.getLeaderboard().getRank(
            playerName,
            gamePanel.getFinalScore()
        );

        gamePanel.setSavedRank(rank);
        gamePanel.setNameSaved(true);
        gamePanel.goToLeaderboard();
}

    // ── KEY HANDLING ──────────────────────────────────────────────────────────
    private void handleKeyPress(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && !playerName.isEmpty()) {
            playerName = playerName.substring(0, playerName.length() - 1);
        }
        if (e.getKeyCode() == KeyEvent.VK_ENTER && !playerName.isBlank()) {
            saveScore();
        }
    }

    private void handleKeyTyped(KeyEvent e) {
        char c = e.getKeyChar();
        if ((Character.isLetterOrDigit(c) || c == ' ') && playerName.length() < 16) {
            playerName += c;
        }
    }

    // ── RESET ─────────────────────────────────────────────────────────────────
    public void reset() {
        playerName = "";
    }

    // ── DRAW ──────────────────────────────────────────────────────────────────
    public void draw(Graphics2D g2d) {
        drawOverlay(g2d);
        drawPanel(g2d);
    }

    private void drawOverlay(Graphics2D g2d) {
        // Dark overlay over gameplay screen
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, GamePanel.GAME_WIDTH, GamePanel.GAME_HEIGHT);
    }

    private void drawPanel(Graphics2D g2d) {
        int cx = GamePanel.GAME_WIDTH / 2;
        int panelW = 360, panelH = 310;
        int px = cx - panelW / 2;
        int py = GamePanel.GAME_HEIGHT / 2 - panelH / 2 - 10;

        // Panel background
        g2d.setColor(new Color(20, 20, 30, 245));
        g2d.fillRoundRect(px, py, panelW, panelH, 16, 16);

        // Panel border
        g2d.setColor(RED_ACCENT);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(px, py, panelW, panelH, 16, 16);
        g2d.setStroke(new BasicStroke(1f));

        // GAME OVER title
        g2d.setFont(new Font("Impact", Font.PLAIN, 44));
        g2d.setColor(RED_ACCENT);
        drawCentered(g2d, "GAME OVER!", cx, py + 52);

        // Subtitle
        g2d.setFont(new Font("Courier New", Font.BOLD, 13));
        g2d.setColor(new Color(255, 255, 255, 160));
        drawCentered(g2d, "Ubos na ang buhay mo!", cx, py + 74);

        // Score box
        g2d.setColor(new Color(255, 200, 30, 50));
        g2d.fillRoundRect(px + 20, py + 86, panelW - 40, 58, 10, 10);

        g2d.setFont(new Font("Impact", Font.PLAIN, 12));
        g2d.setColor(ACCENT);
        drawCentered(g2d, "IYONG PINAGKAKAKITAAN", cx, py + 106);

        g2d.setFont(new Font("Impact", Font.PLAIN, 34));
        g2d.setColor(Color.WHITE);
        drawCentered(g2d, "P" + gamePanel.getFinalScore(), cx, py + 136);

        // Name label
        g2d.setFont(new Font("Impact", Font.PLAIN, 12));
        g2d.setColor(ACCENT);
        drawCentered(g2d, "ISULAT ANG PANGALAN", cx, py + 166);

        // Text field background
        g2d.setColor(new Color(255, 255, 255, 15));
        g2d.fillRoundRect(px + 20, py + 172, panelW - 40, 36, 6, 6);

        // Text field border
        g2d.setColor(ACCENT);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(px + 20, py + 172, panelW - 40, 36, 6, 6);
        g2d.setStroke(new BasicStroke(1f));

        // Typed name + blinking cursor
        g2d.setFont(new Font("Courier New", Font.BOLD, 15));
        g2d.setColor(Color.WHITE);
        String display = playerName + (System.currentTimeMillis() % 800 < 400 ? "|" : "");
        drawCentered(g2d, display, cx, py + 197);

        // Save button
        drawButton(g2d, btnSave, "SAVE TO LOGBOOK");
    }

    private void drawButton(Graphics2D g2d, Rectangle r, String label) {
        boolean hover = r.contains(mousePos);

        g2d.setColor(hover
            ? new Color(60, 60, 90, 230)
            : new Color(40, 40, 60, 220));
        g2d.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);

        g2d.setColor(hover ? ACCENT : Color.WHITE);
        g2d.setStroke(new BasicStroke(hover ? 2f : 1f));
        g2d.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        g2d.setStroke(new BasicStroke(1f));

        g2d.setFont(new Font("Impact", Font.PLAIN, 18));
        g2d.setColor(hover ? ACCENT : Color.WHITE);
        drawCentered(g2d, label, r.x + r.width / 2, r.y + r.height / 2 + 6);
    }

    private void drawCentered(Graphics2D g2d, String s, int cx, int y) {
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(s, cx - fm.stringWidth(s) / 2, y);
    }
}