package sarisarirush;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.io.InputStream;

public class MenuScreen {

    private GamePanel gamePanel;

    // Images
    private Image bgImage;
    private Image headerImage;
    private Image btnPlayImg;
    private Image btnLeaderImg;
    private Image btnExitImg;

    // Button positions
    private Rectangle btnPlay;
    private Rectangle btnLeaderboard;
    private Rectangle btnExit;

    // Track mouse position for hover effect
    private Point mousePos = new Point();

    public MenuScreen(GamePanel gamePanel) {
        this.gamePanel = gamePanel;

        loadImages();
        initButtons();
        initMouseListener();
    }

    // ── LOAD IMAGES ───────────────────────────────────────────────────────────
    private Image loadImage(String filename) {
        try {
            InputStream is = getClass().getResourceAsStream("/assets/" + filename);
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

    private void loadImages() {
        bgImage      = loadImage("main_menu.png");
        headerImage  = loadImage("header.png");
        btnPlayImg   = loadImage("button_open-store.png");
        btnLeaderImg = loadImage("button_top-customers.png");
        btnExitImg   = loadImage("button_close-shop.png");
    }

    // ── BUTTON POSITIONS ──────────────────────────────────────────────────────
    private void initButtons() {
        int cx = GamePanel.GAME_WIDTH / 2;

        btnPlay        = new Rectangle(cx - 110, 280, 220, 55);
        btnLeaderboard = new Rectangle(cx - 110, 348, 220, 55);
        btnExit        = new Rectangle(cx - 110, 416, 220, 55);
    }

    // ── MOUSE LISTENER ────────────────────────────────────────────────────────
    private void initMouseListener() {
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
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
        if (btnPlay.contains(p))        gamePanel.goToGame();
        if (btnLeaderboard.contains(p)) gamePanel.goToLeaderboard();
        if (btnExit.contains(p))        gamePanel.exitGame();
    }

    // ── DRAW ──────────────────────────────────────────────────────────────────
    public void draw(Graphics2D g2d) {
        drawBackground(g2d);
        drawHeader(g2d);
        drawButtons(g2d);
    }

    private void drawBackground(Graphics2D g2d) {
        if (bgImage != null) {
            g2d.drawImage(bgImage, 0, 0,
                GamePanel.GAME_WIDTH, GamePanel.GAME_HEIGHT, null);
        } else {
            // Fallback gradient if PNG missing
            GradientPaint bg = new GradientPaint(
                0, 0, new Color(15, 25, 45),
                0, GamePanel.GAME_HEIGHT, new Color(30, 70, 40));
            g2d.setPaint(bg);
            g2d.fillRect(0, 0, GamePanel.GAME_WIDTH, GamePanel.GAME_HEIGHT);
        }
    }

    private void drawHeader(Graphics2D g2d) {
        if (headerImage != null) {
            int headerW = 400;
            int headerH = 180;
            int headerX = GamePanel.GAME_WIDTH / 2 - headerW / 2;
            int headerY = 30;
            g2d.drawImage(headerImage, headerX, headerY, headerW, headerH, null);
        }
    }

    private void drawButtons(Graphics2D g2d) {
        drawOneButton(g2d, btnPlay,        btnPlayImg,   "OPEN STORE");
        drawOneButton(g2d, btnLeaderboard, btnLeaderImg, "TOP CUSTOMERS");
        drawOneButton(g2d, btnExit,        btnExitImg,   "CLOSE SHOP");
    }

    private void drawOneButton(Graphics2D g2d, Rectangle r, Image img, String fallback) {
        boolean hover = r.contains(mousePos);

        if (img != null) {
            if (hover) {
                // Slightly bigger on hover
                int pad = 4;
                g2d.drawImage(img,
                    r.x - pad, r.y - pad,
                    r.width + pad * 2, r.height + pad * 2, null);
            } else {
                g2d.drawImage(img, r.x, r.y, r.width, r.height, null);
            }
        } else {
            // Fallback plain button if PNG missing
            g2d.setColor(hover
                ? new Color(60, 60, 90, 230)
                : new Color(40, 40, 60, 220));
            g2d.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
            g2d.setColor(hover
                ? new Color(255, 200, 30)
                : Color.WHITE);
            g2d.setStroke(new BasicStroke(hover ? 2f : 1f));
            g2d.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
            g2d.setStroke(new BasicStroke(1f));
            g2d.setFont(new Font("Impact", Font.PLAIN, 18));
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString(fallback,
                r.x + (r.width - fm.stringWidth(fallback)) / 2,
                r.y + r.height / 2 + 6);
        }
    }
}