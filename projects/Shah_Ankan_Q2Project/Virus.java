import java.awt.Graphics;
import java.awt.Color;


// this class is a malware virus in the descending grid formation
public class Virus {

    // instance variables for location, speed, and whether the virus is alive
    private int x, y, speed;
    private boolean alive;
    private final int WIDTH = 44;
    private final int HEIGHT = 32;
    private GlitchBomb bomb;

    // initialization constructor, virus starts alive at the grid slot given
    public Virus(int startX, int startY) {
        x = startX;
        y = startY;
        speed = 2;
        alive = true;
        bomb = new GlitchBomb(x + WIDTH / 2, y + HEIGHT);
    }

    // level 2 viruses get a faster speed set here instead of moving twice
    public void setSpeed(int s) {
        speed = s;
    }

    // move the virus sideways by its speed
    public void move() {
        x += speed;
    }

    // flips the direction and drops the virus down one row when the grid hits a wall
    public void reverseDirection() {
        speed = -speed;
        y += 15;
    }

    // clamp x so the virus is no longer touching the wall bound after a bounce
    public void setX(int newX) {
        x = newX;
    }

    // rolls the dice to drop a bomb, returns the bomb or null if no drop this frame
    public GlitchBomb dropBomb() {
        // 0.0012 keeps the bomb rate fair since update(); now caps 1 bomb per frame
        if (Math.random() < 0.0012) {
            bomb.setX(x + WIDTH / 2);
            bomb.setY(y + HEIGHT);
            bomb.setActive(true);
            return bomb;
        }
        return null;
    }

    // draw the virus as a red body with two yellow eyes
    public void draw(Graphics g) {
        if (alive) {
            g.setColor(new Color(255, 60, 60));
            g.fillRect(x + 6, y + 4, WIDTH - 12, HEIGHT - 8);

            // two yellow eyes
            g.setColor(Color.YELLOW);
            g.fillRect(x + 10, y + 10, 6, 6);
            g.fillRect(x + 28, y + 10, 6, 6);
        }
        
    }

    // method that returns this.alive
    public boolean isAlive() {
        return alive;
    }

    // sets alive to the value passed in, used when a packet hits the virus
    public void setAlive(boolean alive) {
        this.alive = alive;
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