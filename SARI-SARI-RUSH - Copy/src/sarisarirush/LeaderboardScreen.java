package sarisarirush;

import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class LeaderboardScreen {

    private GamePanel gamePanel;

    // Colors
    private static final Color ACCENT     = new Color(255, 200, 30);
    private static final Color RED_ACCENT = new Color(220, 60, 60);

    // Buttons
    private Rectangle btnBackMenu;
    private Rectangle btnPlayAgain;
    private Point mousePos = new Point();

    public LeaderboardScreen(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
        initButtons();
        initListeners();
    }

    // ── BUTTON POSITIONS ──────────────────────────────────────────────────────
    private void initButtons() {
        int cx = GamePanel.GAME_WIDTH / 2;
        btnBackMenu  = new Rectangle(cx - 110, 390, 220, 44);
        btnPlayAgain = new Rectangle(cx - 110, 445, 220, 44);
    }

    // ── LISTENERS ─────────────────────────────────────────────────────────────
    private void initListeners() {
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (gamePanel.getState() != GamePanel.State.LEADERBOARD) return;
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
    }

    // ── CLICK HANDLING ────────────────────────────────────────────────────────
    private void handleClick(Point p) {
        if (btnBackMenu.contains(p))  gamePanel.goToMenu();
        if (btnPlayAgain.contains(p)) gamePanel.goToGame();
    }

    // ── DRAW ──────────────────────────────────────────────────────────────────
    public void draw(Graphics2D g2d) {
        drawBackground(g2d);
        drawTitle(g2d);
        drawTable(g2d);
        drawRank(g2d);
        drawButtons(g2d);
    }

    private void drawBackground(Graphics2D g2d) {
        // Dark gradient background
        GradientPaint bg = new GradientPaint(
            0, 0, new Color(15, 25, 45),
            0, GamePanel.GAME_HEIGHT, new Color(30, 70, 40));
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, GamePanel.GAME_WIDTH, GamePanel.GAME_HEIGHT);

        // Dark overlay for readability
        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.fillRect(0, 0, GamePanel.GAME_WIDTH, GamePanel.GAME_HEIGHT);
    }

    private void drawTitle(Graphics2D g2d) {
        int cx = GamePanel.GAME_WIDTH / 2;

        // Trophy
        g2d.setFont(new Font("Dialog", Font.PLAIN, 36));
        g2d.setColor(ACCENT);
        drawCentered(g2d, "🏆", cx, 55);

        // Title
        g2d.setFont(new Font("Impact", Font.PLAIN, 36));
        g2d.setColor(ACCENT);
        drawCentered(g2d, "TOP SUKI", cx, 90);

        // Subtitle
        g2d.setFont(new Font("Courier New", Font.BOLD, 13));
        g2d.setColor(new Color(255, 255, 255, 160));
        drawCentered(g2d, "PINAKAMAHUSAY NA MANLALARO", cx, 112);
    }

    private void drawTable(Graphics2D g2d) {
        int cx      = GamePanel.GAME_WIDTH / 2;
        int panelW  = 420;
        int panelX  = cx - panelW / 2;

        // Header row
        g2d.setColor(new Color(255, 200, 30, 50));
        g2d.fillRoundRect(panelX, 124, panelW, 26, 6, 6);
        g2d.setFont(new Font("Impact", Font.PLAIN, 14));
        g2d.setColor(ACCENT);
        g2d.drawString("RANK",     panelX + 14,          140);
        g2d.drawString("PANGALAN", panelX + 90,          140);
        g2d.drawString("KITA",     panelX + panelW - 70, 140);

        // Entries
        List<Leaderboard.Entry> entries = gamePanel.getLeaderboard().getEntries();

        if (entries.isEmpty()) {
            g2d.setFont(new Font("Courier New", Font.BOLD, 14));
            g2d.setColor(new Color(255, 255, 255, 120));
            drawCentered(g2d, "Walang laro pa. Maglaro na!", cx, 240);
            return;
        }

        for (int i = 0; i < entries.size() && i < 8; i++) {
            Leaderboard.Entry entry = entries.get(i);
            int ey = 158 + i * 34;

            // Highlight current player's entry
            boolean highlight = gamePanel.isNameSaved()
                && entry.getName().equals(gamePanel.getPlayerName())
                && entry.getScore() == gamePanel.getFinalScore();

            // Row background
            g2d.setColor(highlight
                ? new Color(255, 200, 30, 40)
                : (i % 2 == 0
                    ? new Color(255, 255, 255, 8)
                    : new Color(0, 0, 0, 0)));
            g2d.fillRoundRect(panelX, ey, panelW, 30, 6, 6);

            // Rank color — gold, silver, bronze
            Color rankColor = i == 0 ? new Color(255, 215, 0)
                            : i == 1 ? new Color(192, 192, 192)
                            : i == 2 ? new Color(205, 127, 50)
                            : Color.WHITE;

            // Rank number
            g2d.setFont(new Font("Impact", Font.PLAIN, i < 3 ? 18 : 15));
            g2d.setColor(rankColor);
            g2d.drawString((i + 1) + ".", panelX + 14, ey + 22);

            // Player name
            g2d.setColor(highlight ? ACCENT : Color.WHITE);
            g2d.drawString(entry.getName(), panelX + 90, ey + 22);

            // Score — right aligned
            g2d.setColor(highlight ? ACCENT : new Color(180, 255, 180));
            String pts = "P" + entry.getScore();
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString(pts,
                panelX + panelW - 14 - fm.stringWidth(pts),
                ey + 22);
        }
    }

    private void drawRank(Graphics2D g2d) {
        if (gamePanel.getSavedRank() > 0) {
            int cx = GamePanel.GAME_WIDTH / 2;
            g2d.setFont(new Font("Courier New", Font.BOLD, 13));
            g2d.setColor(ACCENT);
            drawCentered(g2d,
                "IYONG RANK: #" + gamePanel.getSavedRank(),
                cx, 375);
        }
    }

    private void drawButtons(Graphics2D g2d) {
        drawButton(g2d, btnBackMenu,  "BACK TO MENU");
        drawButton(g2d, btnPlayAgain, "MAGLARO ULIT");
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