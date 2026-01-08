import javax.swing.*;
import java.awt.CardLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class MainInterface extends JFrame {

    private final String[] LEVELS = {
            "./levels/level1.txt",
            "./levels/level2.txt"
    };
    private int currentLevelIndex = 0;

    private int checkpointX = 50;
    private int checkpointY = 50;
    private boolean checkpointSet = false;

    private Dungeon dungeon;
    private Hero hero;
    private GameRender gameRender;
    private TileManager tileManager;

    private GameState state = GameState.TITLE;
    private CardLayout cardLayout;
    private JPanel root;

    // --- anti-loop trap ---
    private int lastTrapRow = -1;
    private int lastTrapCol = -1;

    // --- timers ---
    private Timer repaintTimer;
    private Timer gameClockTimer;
    private int elapsedSeconds = 0;

    // --- constants ---
    private final int SPAWN_X = 50;
    private final int SPAWN_Y = 50;

    private boolean keyListenerAdded = false;

    public MainInterface() {
        super("Mon interface graphique");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        root = new JPanel(cardLayout);
        setContentPane(root);

        TitleScreen title = new TitleScreen(this::startGame);
        GameOverScreen gameOver = new GameOverScreen(this::restartFromCheckpoint, this::backToTitle);
        WinScreen win = new WinScreen(this::nextLevelOrWin, this::backToTitle);

        root.add(title, "TITLE");
        root.add(gameOver, "GAMEOVER");
        root.add(win, "WIN");

        setSize(700, 450);
        setLocationRelativeTo(null);
        setVisible(true);

        cardLayout.show(root, "TITLE");
    }

    private void startGame() {
        state = GameState.RUNNING;

        tileManager = new TileManager(32, 32);

        currentLevelIndex = 0;
        loadLevel(currentLevelIndex, true);

        startClock();

        startRepaint();

        if (!keyListenerAdded) {
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (state != GameState.RUNNING) return;

                    int step = e.isShiftDown() ? 8 : 4;

                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_LEFT  -> hero.moveIfPossible(-step, 0, dungeon);
                        case KeyEvent.VK_RIGHT -> hero.moveIfPossible(step, 0, dungeon);
                        case KeyEvent.VK_UP    -> hero.moveIfPossible(0, -step, dungeon);
                        case KeyEvent.VK_DOWN  -> hero.moveIfPossible(0, step, dungeon);
                        default -> { return; }
                    }

                    HitBox hb = hero.getHitBox();

                    int left   = (int)(hb.getX() / tileManager.getWidth());
                    int right  = (int)((hb.getX() + hb.getWidth() - 1) / tileManager.getWidth());
                    int top    = (int)(hb.getY() / tileManager.getHeight());
                    int bottom = (int)((hb.getY() + hb.getHeight() - 1) / tileManager.getHeight());

                    boolean onExit =
                            dungeon.isExitAt(top, left) ||
                                    dungeon.isExitAt(top, right) ||
                                    dungeon.isExitAt(bottom, left) ||
                                    dungeon.isExitAt(bottom, right);

                    if (onExit) {
                        state = GameState.WIN;
                        stopClock();
                        cardLayout.show(root, "WIN");
                        return;
                    }

                    boolean onTrap =
                            dungeon.isTrapAt(top, left) ||
                                    dungeon.isTrapAt(top, right) ||
                                    dungeon.isTrapAt(bottom, left) ||
                                    dungeon.isTrapAt(bottom, right);

                    if (onTrap) {
                        if (top != lastTrapRow || left != lastTrapCol) {
                            hero.loseHp();
                            lastTrapRow = top;
                            lastTrapCol = left;
                        }
                    } else {
                        lastTrapRow = -1;
                        lastTrapCol = -1;
                    }

                    boolean onTorch =
                            dungeon.isTorchAt(top, left) ||
                                    dungeon.isTorchAt(top, right) ||
                                    dungeon.isTorchAt(bottom, left) ||
                                    dungeon.isTorchAt(bottom, right);

                    if (onTorch) {
                        int tileX = (int)((hb.getX() + hb.getWidth()/2) / tileManager.getWidth());
                        int tileY = (int)((hb.getY() + hb.getHeight()/2) / tileManager.getHeight());

                        checkpointX = tileX * (int) tileManager.getWidth();
                        checkpointY = tileY * (int) tileManager.getHeight();
                        checkpointSet = true;
                    }

                    if (hero.isDead()) {
                        state = GameState.GAME_OVER;
                        stopClock();
                        cardLayout.show(root, "GAMEOVER");
                        return;
                    }

                    gameRender.repaint();
                }
            });
            keyListenerAdded = true;
        }

        requestFocusInWindow();
    }

    private void loadLevel(int levelIndex, boolean fullReset) {
        dungeon = new Dungeon(LEVELS[levelIndex], tileManager);

        hero = Hero.getInstance(SPAWN_X, SPAWN_Y, 29, 29);

        if (fullReset) {
            hero.resetHp();
            elapsedSeconds = 0;
        }

        hero.respawn(SPAWN_X, SPAWN_Y);

        checkpointX = SPAWN_X;
        checkpointY = SPAWN_Y;
        checkpointSet = true;

        lastTrapRow = -1;
        lastTrapCol = -1;

        gameRender = new GameRender(dungeon, hero, this);
        root.add(gameRender, "GAME");
        cardLayout.show(root, "GAME");

        int w = (int) (dungeon.getWidth() * tileManager.getWidth());
        int h = (int) (dungeon.getHeight() * tileManager.getHeight());
        setSize(w + 16, h + 39);

        requestFocusInWindow();
        state = GameState.RUNNING;
    }

    private void nextLevelOrWin() {

        currentLevelIndex++;
        if (currentLevelIndex >= LEVELS.length) {
            backToTitle();
            return;
        }

        loadLevel(currentLevelIndex, false);
        startClock();
    }

    private void restartFromCheckpoint() {

        hero.resetHp();
        elapsedSeconds = 0;

        if (checkpointSet) hero.respawn(checkpointX, checkpointY);
        else hero.respawn(SPAWN_X, SPAWN_Y);

        lastTrapRow = -1;
        lastTrapCol = -1;

        state = GameState.RUNNING;
        cardLayout.show(root, "GAME");

        startClock();
        requestFocusInWindow();
    }

    private void backToTitle() {
        state = GameState.TITLE;
        stopClock();
        cardLayout.show(root, "TITLE");
        requestFocusInWindow();
    }

    private void startRepaint() {
        if (repaintTimer != null) repaintTimer.stop();
        repaintTimer = new Timer(60, e -> {
            if (gameRender != null) gameRender.repaint();
        });
        repaintTimer.start();
    }

    private void startClock() {
        if (gameClockTimer != null) gameClockTimer.stop();
        gameClockTimer = new Timer(1000, e -> {
            if (state == GameState.RUNNING) elapsedSeconds++;
        });
        gameClockTimer.start();
    }

    private void stopClock() {
        if (gameClockTimer != null) gameClockTimer.stop();
    }


    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public int getCurrentLevelNumber() {
        return currentLevelIndex + 1;
    }

    public static void main(String[] args) {
        new MainInterface();
    }
}
