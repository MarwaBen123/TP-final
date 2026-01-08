import javax.swing.*;
import java.awt.*;

public class TitleScreen extends JPanel {

    public TitleScreen(Runnable onStart) {
        setLayout(new GridBagLayout());

        JButton start = new JButton("START");
        start.setFont(new Font("Monospaced", Font.BOLD, 22));
        start.setFocusPainted(false);
        start.setBackground(new Color(30, 30, 30));
        start.setForeground(Color.WHITE);
        start.addActionListener(e -> onStart.run());

        add(start);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // fond sombre
        g.setColor(new Color(15, 15, 20));
        g.fillRect(0, 0, getWidth(), getHeight());

        // titre style pixel
        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 40));
        g.drawString("DUNGEON", 40, 90);

        g.setFont(new Font("Monospaced", Font.PLAIN, 16));
        g.drawString("Fleches : bouger", 40, 140);
        g.drawString("SHIFT : courir", 40, 165);
    }
}
