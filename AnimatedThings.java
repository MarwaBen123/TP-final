import java.awt.*;

public class AnimatedThings extends SolidThings {

    protected Image[] frames;
    protected int frameIndex = 0;
    protected int counter = 0;

    public AnimatedThings(int x, int y, int height, int width) {
        super(x, y, height, width);
    }

    public AnimatedThings(int x, int y, Image[] frames) {
        super(x, y, frames[0]);
        this.frames = frames;
    }

    @Override
    public void draw(Graphics g) {
        if (frames != null && frames.length > 0) {
            counter++;
            if (counter >= 10) {
                counter = 0;
                frameIndex = (frameIndex + 1) % frames.length;
                this.image = frames[frameIndex];
            }
        }
        super.draw(g);
    }
}
