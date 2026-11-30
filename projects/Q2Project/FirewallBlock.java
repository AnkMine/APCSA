import java.awt.Graphics;
import java.awt.Color;



// this class is a destructible firewall barrier the player hides behind
public class FirewallBlock {

    private int x, y, health;
    private final int WIDTH = 70;
    private final int HEIGHT = 40;

    public FirewallBlock(int startX, int startY) {
        x = startX;
        y = startY;
        health = 3;
    }

    public void takeDamage() {
        health--;
    }

	public void draw(Graphics g) {
        if (health > 1) {
            g.setColor(new Color(0, 150, 255));
            g.fillRect(x, y, WIDTH, HEIGHT);
            g.setColor(Color.WHITE);
            g.drawRect(x + 4, y + 4, WIDTH - 8, HEIGHT - 8);
        } else if (health == 1) {

            g.setColor(new Color(200, 100, 20));
            g.fillRect(x, y, WIDTH, HEIGHT);
            g.setColor(Color.BLACK);

            // Draw visual cracks
            g.drawLine(x + 10, y + 5, x + 40, y + 35);
            g.drawLine(x + 50, y + 10, x + 20, y + 30);
        }
        // if health <= 0, nothing is drawn
    }

    public int getHealth() {
        return health;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight () {
        return HEIGHT;
    }
}
