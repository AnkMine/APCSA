import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import javax.imageio.imageIO;
import java.awt.image.BufferedImage;

// this class is a data packet projectile fired upward by the player
public class DataPacket {

    private int x, y, speed;
    private boolean active;
    private BufferedImage packetImage;

    public DataPacket(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.speed = 8;
        this.active = true;

        try {
            packetImage = ImageIO.read(new File("datapacket.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void move() {
        y -= speed;
        if (y < 0) {
            active = false;
        }
    }

    @Override
	public void paintComponent(Graphics g) {
        if (active) {
            g.drawImage(packetImage, x, y, null);
        }
        
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return packetImage.getWidth() - 10;
    }

    public int getHeight() {
        return packetImage.getHeight() - 10;
    }


}
