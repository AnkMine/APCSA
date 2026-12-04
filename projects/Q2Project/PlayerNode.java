import java.awt.Graphics;
import java.awt.Color;

// this class is the player ship, a system core node that moves left and right
public class PlayerNode {

    // instance variables for location and speed
    private int x, y, speed;
    private final int WIDTH = 60;
    private final int HEIGHT = 30;

    // initialization constructor, sets starting position and speed
    public PlayerNode(int startX, int startY) {
        x = startX;
        y = startY;
        speed = 10;
    }

    // move the player to the left
    public void moveLeft() {
        // keeps the ship 20px inside the left edge
        if (x > 20) {
            x -= speed;
        }
    }

    // move the player to the right
    public void moveRight(int screenWidth) {
        // keeps the ship 20px inside the right edge using the screen width passed in
        if (x + WIDTH < screenWidth - 20) {
            x += speed;
        }
    }

    // draw the player
    public void draw(Graphics g) {
        // ship body is a triangle made from 3 points
        g.setColor(new Color(0, 255, 220));
        int[] xPoints = {x, x + WIDTH / 2, x + WIDTH};
        int[] yPoints = {y + HEIGHT, y, y, + HEIGHT};
        g.fillPolygon(xPoints, yPoints, 3);

        // cockpit dot in the middle of the ship
        g.setColor(Color.WHITE);
        g.fillOval(x + WIDTH / 2 - 6, y + 10, 12, 12);
    }


    // method that returns this.x
    public int getX() {
        return x;
    }

    // method that returns this.y
    public int getY() {
        return y;
    }

    // method that returns WIDTH
    public int getWidth() {
        return WIDTH;
    }

    // method that returns HEIGHT
    public int getHeight() {
        return HEIGHT;
    }

}
