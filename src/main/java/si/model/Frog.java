// d:\workspace\SpaceInvadersExampleFX\src\main\java\si\model\Frog.java
package si.model;

import javafx.geometry.Rectangle2D;

public class Frog {
    //Step, width and height
    public static final int STEP = 50;
    public static final int WIDTH = 30;
    public static final int HEIGHT = 30;

    private double x;
    private double y;
    private Rectangle2D hitBox;
    private boolean alive = true;
    private int furthestLaneIndex = -1;

    //constructor
    public Frog(int startX, int startY) {
        x = startX;
        y = startY;
        hitBox = new Rectangle2D(x, y, WIDTH, HEIGHT);
    }

    //Moving
    public void moveUp() { y -= STEP; refresh(); }
    public void moveDown() { y += STEP; refresh(); }
    public void moveLeft() { x -= STEP; refresh(); }
    public void moveRight() { x += STEP; refresh(); }

    public void carry(double dx) {
        x += dx; refresh(); }

    //Reset the frog
    public void reset(int startX, int startY) {
        alive = true;

        x = startX;
        y = startY;
        furthestLaneIndex = -1;
        hitBox = new Rectangle2D(x, y, WIDTH, HEIGHT);
    }

    public boolean isAlive() { return alive; }
    public void kill() { alive = false; }

    //Hitbox of the frog
    public Rectangle2D getHitBox() { return hitBox; }
    public double getX() { return x; }
    public double getY() { return y; }

    public int getFurthestLaneIndex() { return furthestLaneIndex; }
    public void updateFurthestLane(int laneIndex) {
        if (laneIndex > furthestLaneIndex) furthestLaneIndex = laneIndex;
    }

    private void refresh() { hitBox = new Rectangle2D(x, y, WIDTH, HEIGHT); }
}