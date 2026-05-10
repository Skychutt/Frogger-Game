// d:\workspace\SpaceInvadersExampleFX\src\main\java\si\model\MovingObject.java
package si.model;

import javafx.geometry.Rectangle2D;

public class MovingObject implements Movable {
    private double x;
    private double y;
    private double width;
    private double height;
    private double speed;
    private boolean right;
    private boolean carry;
    private final int screenWidth;

    //Constructor
    public MovingObject(
            double x,
            double y,
            double width,
            double height,
            double speed,
            boolean right,
            boolean carry,
            int screenWidth
    ) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.speed = speed;
        this.height = height;
        this.right = right;
        this.carry = carry;
        this.screenWidth = screenWidth;
    }

    //Move
    public void move() {
        x += right ? speed : -speed;
        if (right && x > screenWidth) x = -width;
        if (!right && x + width < 0) x = screenWidth;
    }


    //Hitbox
    public Rectangle2D getHitBox() { return new Rectangle2D(x, y, width, height); }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getSpeed() { return speed; }
    public boolean isRight() { return right; }
    public boolean isCarry() { return carry; }

}