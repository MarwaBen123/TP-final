import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TilePicker extends JPanel {

    private final Image img;
    private final int tileW;
    private final int tileH;

    public TilePicker(Image img, int tileW, int tileH) {
        this.img = img;
        this.tileW = tileW;
        this.tileH = tileH;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = e.getX() / tileW;
                int row = e.getY() / tileH;
                System.out.println("Clique : x=" + e.getX() + " y=" + e.getY()
                        + "  =>  row=" + row + " col=" + col);
            }
        });

        setPreferredSize(new Dimension(img.getWidth(null), img.getHeight(null)));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(img, 0, 0, null);


        g.setColor(new Color(255, 0, 0, 70));
        for (int x = 0; x < img.getWidth(null); x += tileW) g.drawLine(x, 0, x, img.getHeight(null));
        for (int y = 0; y < img.getHeight(null); y += tileH) g.drawLine(0, y, img.getWidth(null), y);
    }

    public static void main(String[] args) {
        TileManager tm = new TileManager(32, 32); // mets 32,32 comme ton tileset
        ImageIcon icon = new ImageIcon("./image/texture.jpg");
        Image img = icon.getImage();

        JFrame f = new JFrame("TilePicker - clique pour avoir (row,col)");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setContentPane(new TilePicker(img, 32, 32));
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}
