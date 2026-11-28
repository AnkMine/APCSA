import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class PlayerNode {

    private int x, y, speed;
    public BufferedImage playerImage;

    public PlayerNode(int startX, int startY) {
        x = startX;
        y = startY;

        try {
            playerImage = ImageIO.read(new File("playernode.png")); // insert file name
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void moveLeft() {
        if (x > 0) {
            x -= speed;
        }
    }

    public void moveRight(int screenWidth) {
        if (x + getWidth() < screenWidth) {
            x += speed;
        }
    }

    @Override
	public void paintComponent(Graphics g) {
        g.drawImage(playerImage, x, y, null); // insert image name
    }


    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return playerImage.getWidth() - 10;
    }

    public int getHeight() {
        return playerImage.getHeight() - 10;
    }

}
