public final class Hero extends DynamicThings {

    private static volatile Hero instance = null;
    private static final int MAX_HP = 3;
    private int hp = MAX_HP;


    private Hero(int x, int y, int height, int width) {
        super(x, y, height, width);
    }

    public static Hero getInstance(int x, int y, int height, int width) {
        if (Hero.instance == null) {
            synchronized (Hero.class) {
                if (Hero.instance == null) {
                    Hero.instance = new Hero(x, y, height, width);
                }
            }
        }
        return Hero.instance;
    }

    public int getHp() { return hp; }

    public void resetHp() {
        hp = MAX_HP;
    }


    public void loseHp() {
        if (hp > 0) hp--;
    }

    public boolean isDead() { return hp <= 0; }

    public void respawn(int x, int y) {
        double dx = x - this.getHitBox().getX();
        double dy = y - this.getHitBox().getY();
        this.x = x;
        this.y = y;
        this.getHitBox().move(dx, dy);
    }

    @Override
    public String toString() {
        return "Hero[x=" + this.x + ", y=" + this.y + "]";
    }
}
