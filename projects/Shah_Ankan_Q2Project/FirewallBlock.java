import java.awt.Graphics;
import java.awt.Color;



// this class is a destructible firewall barrier the player hides behind
public class FirewallBlock {

    // instance variables for location and health
    private int x, y, health;
    private final int WIDTH = 70;
    private final int HEIGHT = 40;

    // initialization constructor, barrier starts with 4 health
    public FirewallBlock(int startX, int startY) {
        x = startX;
        y = startY;
        health = 4;
    }

    // takes away 1 health when the barrier gets hit
    public void takeDamage() {
        // floor at 0 so health can never go negative
        if (health > 0) {
            health--;
        }
    }

    // draw the barrier, color changes as health drops so the player can see the damage
    public void draw(Graphics g) {
        // healthy barrier is blue with a white inner frame
        if (health > 1) {
            g.setColor(new Color(0, 150, 255));
            g.fillRect(x, y, WIDTH, HEIGHT);
            g.setColor(Color.WHITE);
            g.drawRect(x + 4, y + 4, WIDTH - 8, HEIGHT - 8);
        } else if (health == 1) {
            // last health turns the barrier orange with cracks
            g.setColor(new Color(200, 100, 20));
            g.fillRect(x, y, WIDTH, HEIGHT);
            g.setColor(Color.BLACK);

            // Draw visual cracks
            g.drawLine(x + 10, y + 5, x + 40, y + 35);
            g.drawLine(x + 50, y + 10, x + 20, y + 30);
        }
        // if health <= 0, nothing is drawn
    }

    // method that returns this.health
    public int getHealth() {
        return health;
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
    public int getHeight () {
        return HEIGHT;
    }
}
