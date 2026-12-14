import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;
// import KeyListener classes
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;


// this class controls the graphical side of the game and interprets key presses
public class Screen extends JPanel implements KeyListener {

    // the game logic object
    private ArcadeGame game;

    // constructor that sets up the panel and the game object
    public Screen() {

        // instantiate the game logic object
        game = new ArcadeGame();

        setFocusable(true);
        addKeyListener(this);
    }

    // set the size of the JPanel container
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1512, 982);
    }


    // animation loop, runs forever moving the game and refreshing the screen
    public void animate() {
        while(true) {
            try {
                // 10ms tick = 100 frames/sec, the pace from classwork
                Thread.sleep(10);
            } catch(InterruptedException ex) {
                Thread.currentThread().interrupt();
            }

            game.update();
            game.checkCollisions();
            repaint();

        }
        
    }

    // calls the draw methods to paint the current screen, with the options panel on top if open
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        game.draw(g);
    }



    // interprets key clicks for movement, firing, and starting the game
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        // only allow movement keys during gameplay
        if (game.getState() == 1 || game.getState() == 2) {
            if (key == 37 || key == 65) {
                // mark the key held, update(); keeps the player gliding every frame
                game.setLeftHeld(true);
            }
            if (key == 39 || key == 68) {
                game.setRightHeld(true);
            }
        }
        
        // spacebar fires a packet during gameplay
        if (key == 32) {
            if (game.getState() == 1 || game.getState() == 2) {
                game.firePacket();
            }
        }

        // B key starts the game from the start screen, else continues past overlays
        if (key == 66) {
            if (game.getState() == 0) {
                game.startGame();   // start screen -> level 1
                game.closeOptions();
            } else {
                game.pressB();      // continue / deploy / back to start screen
            }
        }

        // O opens the audio options, 1/2 toggle audio, Esc closes it
        if (key == 79) {
            game.openOptions();
        }
        if (game.isInOptions()) {
            if (key == 49) {
                game.toggleMusic();
            }
            if (key == 50) {
                game.toggleSfx();
            }
        }
        if (key == 27) {
            game.closeOptions();
        }

        // hidden testing key, blocked while any overlay screen is up
        if (key == 57) {
            game.triggerTestKey();
        }
    }

    // clears the held-key flags when a movement key comes up
    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        // stop gliding when the movement key comes up
        if (key == 37 || key == 65) {
            game.setLeftHeld(false);
        }
        if (key == 39 || key == 68) {
            game.setRightHeld(false);
        }
    }

    // You must have method signatures for all methods that are part of an interface.
    @Override
    public void keyTyped(KeyEvent e) {}

}
