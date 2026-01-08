import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import javax.imageio.ImageIO;
import java.awt.Image;
import java.io.File;
import java.io.IOException;

public class GameRender extends JPanel {

    private Image frog;

    private Dungeon dungeon;
    private Hero hero;
    private MainInterface ui; // pour timer + niveau

    public GameRender(Dungeon dungeon, Hero hero, MainInterface ui) {
        this.dungeon = dungeon;
        this.hero = hero;
        this.ui = ui;

        try {
            frog = ImageIO.read(new File("./image/frog.png"));
        } catch (IOException e) {
            System.out.println("Impossible de charger frog.png : " + e.getMessage());
            frog = null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (Things t : dungeon.getRenderList()) {
            t.draw(g);
        }
        if (hero != null) {
            HitBox hb = hero.getHitBox();
            if (frog != null) {
                g.drawImage(
                        frog,
                        (int) hb.getX(),
                        (int) hb.getY(),
                        (int) hb.getWidth(),
                        (int) hb.getHeight(),
                        null
                );
            } else {
                g.setColor(Color.RED);
                g.fillRect((int) hb.getX(), (int) hb.getY(), (int) hb.getWidth(), (int) hb.getHeight());
            }
        }

        g.setColor(new Color(0, 0, 0, 140));
        g.fillRoundRect(10, 10, 180, 55, 12, 12);

        g.setColor(Color.WHITE);

        String hearts = "";
        for (int i = 0; i < hero.getHp(); i++) hearts += "♥";

        int sec = ui.getElapsedSeconds();
        int min = sec / 60;
        int s = sec % 60;
        String time = String.format("%02d:%02d", min, s);

        g.drawString("HP : " + hearts, 20, 30);
        g.drawString("Time : " + time, 20, 50);
        g.drawString("Level : " + ui.getCurrentLevelNumber(), 110, 50);
    }
}
