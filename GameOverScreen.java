import javax.swing.*;
import java.awt.*;

public class GameOverScreen extends JPanel {

    public GameOverScreen(Runnable onRestart, Runnable onQuit) {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.gridx = 0;

        JButton restart = new JButton("RETRY");
        restart.setFont(new Font("Monospaced", Font.BOLD, 18));
        restart.setBackground(new Color(40, 40, 40));
        restart.setForeground(Color.WHITE);
        restart.setFocusPainted(false);
        restart.addActionListener(e -> onRestart.run());

        JButton quit = new JButton("RESTART");
        quit.setFont(new Font("Monospaced", Font.BOLD, 18));
        quit.setBackground(new Color(40, 40, 40));
        quit.setForeground(Color.WHITE);
        quit.setFocusPainted(false);
        quit.addActionListener(e -> onQuit.run());

        c.gridy = 0; add(restart, c);
        c.gridy = 1; add(quit, c);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(new Color(10, 10, 10));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.RED);
        g.setFont(new Font("Monospaced", Font.BOLD, 44));
        g.drawString("GAME OVER", 40, 120);
    }
}
