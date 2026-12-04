import javax.swing.JPanel;
import javax.swing.JButton;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
// import KeyListener classes
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;


// this class controls the graphical side of the game and interprets key presses
public class Screen extends JPanel implements KeyListener, ActionListener {

    // instance variables for the game logic object and the options menu flag
    private ArcadeGame game;
    private boolean inOptions;

    // buttons for the start screen and the audio options menu
    private JButton optionsButton;
    private JButton musicToggleButton;
    private JButton sfxToggleButton;
    private JButton backButton;


    // constructor that sets up the panel and the game object
    public Screen() {
        inOptions = false;
       
        setBackground(Color.BLACK);
        setLayout(null);

        // instantiate the game logic object
        game = new ArcadeGame();

        setFocusable(true);
        addKeyListener(this);

        initMenuButtons();
    }

    // set the size of the JPanel container
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1512, 982);
    }

    // creating the buttons and adding them to the panel
    private void initMenuButtons() {
        // options button
        optionsButton = new JButton("OPTIONS / AUDIO SETTINGS");
        optionsButton.setBounds(606, 725, 300, 45);
        optionsButton.setFocusable(false);
        optionsButton.addActionListener(this);
        add(optionsButton);

        // music toggle button
        musicToggleButton = new JButton("MUSIC: ON");
        musicToggleButton.setBounds(520, 380, 400, 50);
        musicToggleButton.setFocusable(false);
        musicToggleButton.addActionListener(this);
        add(musicToggleButton);

        // sfx toggle button
        sfxToggleButton = new JButton("SOUND EFFECTS: ON");
        sfxToggleButton.setBounds(520, 450, 400, 50);
        sfxToggleButton.setFocusable(false);
        sfxToggleButton.addActionListener(this);
        add(sfxToggleButton);

        // back button
        backButton = new JButton("BACK TO MAIN MENU");
        backButton.setBounds(570, 540, 300, 45);
        backButton.setFocusable(false);
        backButton.addActionListener(this);
        add(backButton);

        updateButtonVisibility();
    }

    // handles all button clicks, checks which button was the source and reacts
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == optionsButton) {
            inOptions = true;
            updateButtonVisibility();
            repaint();
            // give focus back to the panel so keys still reach the KeyListener
            requestFocusInWindow();
        } else if (source == musicToggleButton) {
            game.toggleMusic();
            if (game.isMusicEnabled()) {
                musicToggleButton.setText("MUSIC: ON");
            } else {
                musicToggleButton.setText("MUSIC: OFF");
            }
        } else if (source == sfxToggleButton) {
            game.toggleSfx();
            if (game.isSfxEnabled()) {
                sfxToggleButton.setText("SOUND EFFECTS: ON");
            } else {
                sfxToggleButton.setText("SOUND EFFECTS: OFF");
            }
        } else if (source == backButton) {
            inOptions = false;
            updateButtonVisibility();
            repaint();
            requestFocusInWindow();
        }
    }
    
    // shows and hides the buttons depending on the screen the game is on
    private void updateButtonVisibility() {
        boolean inStartScreen = (game.getState() == 0);

        // leaving the start screen closes the options menu so it can't paint over gameplay
        if (!inStartScreen) {
            inOptions = false;
        }

        if (inStartScreen && !inOptions) {
            optionsButton.setVisible(true);
            musicToggleButton.setVisible(false);
            sfxToggleButton.setVisible(false);
            backButton.setVisible(false);
        } else if (inStartScreen && inOptions) {
            optionsButton.setVisible(false);
            musicToggleButton.setVisible(true);
            sfxToggleButton.setVisible(true);
            backButton.setVisible(true);
        } else {
            optionsButton.setVisible(false);
            musicToggleButton.setVisible(false);
            sfxToggleButton.setVisible(false);
            backButton.setVisible(false);
        }
    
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
            updateButtonVisibility();
            repaint();

        }
        
    }

    // calls the draw methods to paint the current screen, with the options panel on top if open
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (game.getState() == 0) {
            if (!inOptions) {
                game.draw(g);
            } else {
                game.draw(g);
                g.setColor(new Color(10, 15, 30, 240));
                g.fillRoundRect(420, 200, 600, 440, 30, 30);
                g.setColor(new Color(0, 255, 220));
                g.drawRoundRect(420, 200, 600, 440, 30, 30);

                g.setFont(new Font("Monospaced", Font.BOLD, 32));
                g.setColor(new Color(0, 255, 220));
                g.drawString("AUDIO PREFERENCES", 545, 260);
            }
        } else {
            game.draw(g);
        }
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
            } else {
                game.pressB();      // continue / deploy / back to start screen
            }
            updateButtonVisibility();
        }

        // hidden testing key, blocked while any overlay screen is up
        if (key == 57) {
            game.triggerTestKey();
            updateButtonVisibility();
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
