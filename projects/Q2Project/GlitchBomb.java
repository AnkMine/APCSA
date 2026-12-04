import java.awt.Graphics;
import java.awt.Color;


// this class is a glitch bomb dropped by viruses that falls toward the player
public class GlitchBomb {

    // instance variables for location, speed, and whether the bomb is alive
    private int x, y, speed;
    private boolean active;
    private final int SIZE = 22;

    // initialization constructor, bomb starts active at the virus position
    public GlitchBomb(int startX, int startY) {
        x = startX;
        y = startY;
        speed = 4;
        active = true;
    }

    // moves the bomb down and deactivates it once it passes the bottom of the screen
    public void move(int screenHeight) {
        y += speed;
        // deactivate once fully past the bottom, not after overshooting
        if (y > screenHeight) { 
            active = false;
        }
    }


    // draw the bomb as a pink circle with a black core
    public void draw(Graphics g) {
        if (active) {
            g.setColor(new Color(255, 30, 104));
            g.fillOval(x, y, SIZE, SIZE);
            g.setColor(Color.BLACK);
            g.drawRect(x + 5, y + 5, 12, 12);
        }
    }


    // method that returns this.active
    public boolean isActive() {
        return active;
    }

    // sets active to the value passed in, used when a bomb hits something or leaves the screen
    public void setActive(boolean active) {
        this.active = active;
    }

    // sets this.x to the value passed in
    public void setX(int newX) {
        x = newX;
    }

    // sets this.y to the value passed in
    public void setY(int newY) {
        y = newY;
    }

    // method that returns this.x
    public int getX() {
        return x;
    }

    // method that returns this.y
    public int getY() {
        return y;
    }

    // method that returns SIZE as the width
    public int getWidth() {
        return SIZE;
    }

    // method that returns SIZE as the height
    public int getHeight() {
        return SIZE;
    }
}