package sarisarirush;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    public static final int GAME_WIDTH  = 920;
    public static final int GAME_HEIGHT = 500;

    public enum State { MENU, PLAYING, GAME_OVER, LEADERBOARD }
    private State state = State.MENU;

    // Screens
    private GameOverScreen gameOverScreen;
    private MenuScreen menuScreen;
    private GameScreen gameScreen;
    private LeaderboardScreen leaderboardScreen;

    // Shared data
    private Leaderboard leaderboard = new Leaderboard();
    private int finalScore    = 0;
    private String playerName = "";
    private boolean nameSaved = false;
    private int savedRank     = -1;

    private Timer gameTimer;

    public GamePanel() {
        setPreferredSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));
        setFocusable(true);
        addKeyListener(this);

        // Create screens
        menuScreen = new MenuScreen(this);
        gameScreen = new GameScreen(this);
        gameOverScreen = new GameOverScreen(this);
        leaderboardScreen = new LeaderboardScreen(this);
        

        // Start game loop
        gameTimer = new Timer(16, this);
        gameTimer.start();
    }

    // ── GAME LOOP ─────────────────────────────────────────────────────────────
    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == State.PLAYING) gameScreen.update();
        repaint();
    }

    // ── RENDER ────────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        switch (state) {
        case MENU        -> menuScreen.draw(g2d);
        case PLAYING     -> gameScreen.draw(g2d);
        case GAME_OVER   -> { gameScreen.draw(g2d); gameOverScreen.draw(g2d); }
        case LEADERBOARD -> leaderboardScreen.draw(g2d);
        }
    }

    // ── SCREEN SWITCHING ──────────────────────────────────────────────────────
    public void goToMenu() {
        state = State.MENU;
    }

    public void goToGame() {
        gameScreen.startGame();
        state = State.PLAYING;
    }

    public void goToGameOver(int score) {
        this.finalScore = score;
        gameOverScreen.reset();
        state = State.GAME_OVER;
    }

    public void goToLeaderboard() {
        state = State.LEADERBOARD;
    }

    public void exitGame() { System.exit(0); }

    // ── INPUT ─────────────────────────────────────────────────────────────────
    @Override public void keyPressed(KeyEvent e)  {}
    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e)    {}

    // ── GETTERS ───────────────────────────────────────────────────────────────
    public State       getState()        { return state; }
    public Leaderboard getLeaderboard()  { return leaderboard; }
    public int         getFinalScore()   { return finalScore; }
    public String      getPlayerName()   { return playerName; }
    public boolean     isNameSaved()     { return nameSaved; }
    public int         getSavedRank()    { return savedRank; }
    public void        setPlayerName(String name) { this.playerName = name; }
    public void        setNameSaved(boolean b)    { this.nameSaved  = b; }
    public void        setSavedRank(int r)        { this.savedRank  = r; }
}