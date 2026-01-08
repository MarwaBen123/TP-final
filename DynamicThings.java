import java.awt.Image;

public class DynamicThings extends AnimatedThings {

    protected int speedX;
    protected int speedY;

    public DynamicThings(int x, int y, int height, int width) {
        super(x, y, height, width);
        this.speedX = 0;
        this.speedY = 0;
    }



    public void moveIfPossible(double x, double y, Dungeon dungeon){
        boolean move = true;
        super.getHitBox().move(x,y);
        for(Things things : dungeon.getThingsList() ){
            if(things instanceof SolidThings){
                if(((SolidThings) things).getHitBox().intersect(this.hitBox)){
                    move = false;
                    break;
                }
            }
        }
        if(move){
            this.x += (int) x;
            this.y += (int) y;
        }
        else{
            this.getHitBox().move(-x,-y);
        }
    }

    public int getX() {
        return this.x;
    }
}