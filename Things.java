import java.awt.*;

public class Things {
    int x;
    int y;
    int height;
    int width;
    Image image;

    public Things(int x, int y, int height, int width) {
        this.x = x;
        this.y = y;
        this.height = height;
        this.width = width;
    }

    public Things(int x, int y, Image image) {
        this.x = x;
        this.y = y;
        this.image = image;
        this.height = image.getHeight(null);
        this.width = image.getWidth(null);
    }

    public void draw(Graphics g) {
        if (image != null) g.drawImage(image, x, y, null);
        else g.fillRect(x, y, width, height);
    }
}

