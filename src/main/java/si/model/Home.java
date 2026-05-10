// d:\workspace\SpaceInvadersExampleFX\src\main\java\si\model\Home.java
package si.model;

import javafx.geometry.Rectangle2D;

public class Home {
    private Rectangle2D hitBox;
    private boolean filled;

    private double x;
    private double y;

    public Home(double x, double y, double w, double h) {
        hitBox = new Rectangle2D(x, y, w, h);
    }

    public Rectangle2D getHitBox() { return hitBox; }
    public boolean isFilled() { return filled; }
    public void fill() { filled = true; }
    public void reset() { filled = false; }

    public double getX() { return x; }
    public double getY() { return y; }
}
