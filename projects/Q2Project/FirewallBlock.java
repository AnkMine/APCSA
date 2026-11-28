import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

// this class is a destructible firewall barrier the player hides behind
public class FirewallBlock {

    private int x, y, health;
    private BufferedImage healthyImage, damagedImage;

    public FirewallBlock(int startX, int startY) {
        x = startX;
        y = startY;
        health = 3;
       
        try {
            healthyImage = ImageIO.read(new File("objects/firewall_healthy.png")); // insert file name
            damagedImage = ImageIO.read(new File("objects/firewall_damaged.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void takeDamage() {
        health--;
    }

	public void paintComponent(Graphics g) {
        if (health > 1) {
            g.drawImage(healthyImage, x, y, null);
        } else if (health == 1) {
            g.drawImage(damagedImage, x, y, null);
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
        return healthyImage.getWidth();
    }

    public int getHeight () {
        return healthyImage.getHeight();
    }
}
