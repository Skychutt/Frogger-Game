package si.model;

import javafx.geometry.Rectangle2D;

public class GoldCoin {
    //the size of coin
    public static final int WIDTH = 30;
    public static final int HEIGHT = 30;

    private double x;          //x-coordinate of the coin
    private double y;          //y-coordinate of the coin
    private Rectangle2D hitBox; // hitbox of the coin

    private boolean exists = true;

    //constructor
    public GoldCoin(double x, double y) {
        this.x = x;
        this.y = y;
        this.hitBox = new Rectangle2D(x, y, WIDTH, HEIGHT);
    }

    //the coin disappear（1500,1500，exceed FroggerGame's 1050x850 screen）
    public void disappear() {
        exists = false;
        this.x = 1500;
        this.y = 1500;
        this.hitBox = new Rectangle2D(x, y, WIDTH, HEIGHT); //update the hitbox
    }

    //check if the coin disappear
    public boolean isDisappeared() {
        return this.x > FroggerGame.SCREEN_WIDTH || this.y > FroggerGame.SCREEN_HEIGHT;
    }

    //getter method
    public Rectangle2D getHitBox() {
        return hitBox;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}