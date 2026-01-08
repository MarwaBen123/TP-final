import javax.swing.*;
import java.awt.*;

public class WinScreen extends JPanel {

    public WinScreen(Runnable onNext, Runnable onQuit) {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.gridx = 0;

        JButton next = new JButton("NEXT");
        next.setFont(new Font("Monospaced", Font.BOLD, 18));
        next.setBackground(new Color(40, 80, 40));
        next.setForeground(Color.WHITE);
        next.setFocusPainted(false);
        next.addActionListener(e -> onNext.run());

        JButton quit = new JButton("RESTART");
        quit.setFont(new Font("Monospaced", Font.BOLD, 18));
        quit.setBackground(new Color(40, 40, 40));
        quit.setForeground(Color.WHITE);
        quit.setFocusPainted(false);
        quit.addActionListener(e -> onQuit.run());

        c.gridy = 0; add(next, c);
        c.gridy = 1; add(quit, c);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(new Color(10, 20, 10));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Monospaced", Font.BOLD, 44));
        g.drawString("YOU WIN!", 60, 120);
    }
}
