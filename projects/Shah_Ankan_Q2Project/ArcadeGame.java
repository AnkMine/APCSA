// the following imports allow you to draw on a JPanel
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;

// import File class to load the sound files from disk
import java.io.File;

// imports the sound classes to load and play wav files
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;


// this class holds all the logic for the cyber defender arcade game
public class ArcadeGame {

    // panel dimensions
    private final int SCREEN_WIDTH = 1512;
    private final int SCREEN_HEIGHT = 982;

    // tracks which screen the game is on, 0 start, 1 level 1, 2 level 2, 3 end
    private int state;
    private boolean inOptions;

    // the player and the arrays of game objects
    private PlayerNode player;
    private Virus[] virusArray;
    private FirewallBlock[] firewallArray;
    private DataPacket[] packetArray;
    private GlitchBomb[] bombArray;

    // game stats tracked across the whole game
    private int score;
    private int lives;
    private int malwareDestroyed;
    private int totalShotsFired;
    private boolean victory;
    private boolean lifeLost;
    private boolean betweenLevels;
    

    // audio settings and the clips that hold the loaded sounds
    private boolean musicEnabled;
    private boolean sfxEnabled;
    private Clip bgMusic;

    // all sfx loaded once at startup so playSoundEffect(); doesn't freeze the game
    private Clip[] sfxClips;
    private String[] sfxNames;

    // held-key flags so movement is smooth instead of only on key clicks
    private boolean leftHeld;
    private boolean rightHeld;

    // last time a packet was fired, used for the fire-rate cooldown
    private long lastFireTime;
    private final int FIRE_COOLDOWN = 250;

    // ----------------------------------------------
    // GAME LIFECYCLE, CONSTRUCTORS AND LEVEL SETUP
    // ----------------------------------------------


    public ArcadeGame() {
        this.state = 0;
        this.musicEnabled = true;
        this.sfxEnabled = true;
        initAudio();
        resetGameStats();
        setupLevel(1);
    }


    // builds a fresh level, placing the player, firewalls, and the virus grid
    public void setupLevel(int level) {
        player = new PlayerNode(SCREEN_WIDTH / 2 - 35, SCREEN_HEIGHT - 100);

        // clear held keys so the ship doesn't auto-slide when a level starts
        leftHeld = false;
        rightHeld = false;

        packetArray = new DataPacket[30];
        bombArray = new GlitchBomb[40];

        firewallArray = new FirewallBlock[5];
        // 5 blocks spread across the width so the center home column has cover
        int spacing = SCREEN_WIDTH / 6;

        // for loop places each firewall evenly using the spacing var
        for (int i = 0; i < firewallArray.length; i++) {
            firewallArray[i] = new FirewallBlock(spacing * (i + 1) - 70, SCREEN_HEIGHT - 230);
        }

        // rows and cols of the virus grid, set by the level below
        int rows;
        int cols;

        // checks the level and assigns the grid size, level 2 is the bigger grid
        if (level == 1) {
            rows = 3;
            cols = 7;
        } else {
            rows = 4;
            cols = 9;
        }

        virusArray = new Virus[rows * cols];

        // grid placement vars, tested hardcoded positions to find the spacing between viruses
        int index = 0;
        int startX = 220;
        int startY = 90;
        int xGap = 110;
        int yGap = 80;

        // outer loop makes each row, inner loop makes each column of the virus grid
           for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                virusArray[index] = new Virus(startX + (c * xGap), startY + (r * yGap));
                // level 2 grid moves faster than level 1
                if (level == 2) {
                    // speed 2 keeps the descent fair, the extra difficulty is the bigger grid
                    virusArray[index].setSpeed(2);
                }
                index++;
               }
        }
    }

    // resets all the game stats and gives the player 3 lives
    public void resetGameStats() {
        this.score = 0;
        this.lives = 3;
        this.malwareDestroyed = 0;
        this.totalShotsFired = 0;
        this.victory = false;
    }

    // starts a fresh game from the start screen or the end screen
    public void startGame() {
        if (state == 0 || state == 3) {
            resetGameStats();
            lifeLost = false;
            inOptions = false;
            state = 1;
            setupLevel(1);
            startMusic();
        }
    }

    // ---------------------------------
    // GAME LOOP, UPDATE AND COLLISIONS
    // ---------------------------------

    // main game loop called every animation frame
    public void update() {
        // no updates outside of gameplay
        if ((state == 1 || state == 2) && (!lifeLost && !betweenLevels)) {
                
            // move player while a direction key is held down for smooth motion
            if (leftHeld) {
                movePlayerLeft();
            }
            if (rightHeld) {
                movePlayerRight();
            }
    

            // update virus grid movement and wall bouncing
            boolean hitWall = false;
            int activeViruses = 0;
            
            // for loop scrolls through each alive virus, moves it, and checks bounds
            for(int i = 0; i < virusArray.length; i++) {
                Virus v = virusArray[i];
                if (v != null && v.isAlive()) {
                    activeViruses++;

                    // checks if the virus touched a side wall
                    if (v.getX() <= 30 || v.getX() + v.getWidth() >= SCREEN_WIDTH - 30) {
                        hitWall = true;
                    }

                    // level 2 viruses move faster, done via speed not a second move call
                    v.move();

                    // checks if the virus reached the bottom, that is a system breach loss
                    if (v.getY() + v.getHeight() >= SCREEN_HEIGHT - 130) {
                        // system breach loss, mirror the bomb-death bookkeeping
                        lives = 0;
                        victory = false;
                        state = 3;
                        stopMusic();
                        return;
                    }
                }
            }
            
            // reverse the whole formation once per wall hit, then drop a row
            if (hitWall) {
                for (int i = 0; i < virusArray.length; i++) {
                    if(virusArray[i] != null && virusArray[i].isAlive()) {
                        virusArray[i].reverseDirection();
                        // clamp x back inside the bound so it doesn't glitch
                        if (virusArray[i].getX() <= 30) {
                            virusArray[i].setX(31);
                        } else if (virusArray[i].getX() + virusArray[i].getWidth() >= SCREEN_WIDTH - 30) {
                            virusArray[i].setX(SCREEN_WIDTH - 31 - virusArray[i].getWidth());
                        }
                    }
                }
            }

            // only one virus drops a bomb per frame so the screen isn't flooded
            boolean bombDroppedThisFrame = false;
            // for loop asks each alive virus for a bomb until one drops this frame
            for(int i = 0; i < virusArray.length; i++) {
                Virus v = virusArray[i];
                if (v != null && v.isAlive() && !bombDroppedThisFrame) {
                    GlitchBomb newBomb = v.dropBomb();
                    if (newBomb != null) {
                        // finds an empty or dead bomb slot and puts the new bomb there
                        for (int bIdx = 0; bIdx < bombArray.length; bIdx++) {
                            if (bombArray[bIdx] == null || !bombArray[bIdx].isActive()) {
                                bombArray[bIdx] = newBomb;
                                bombDroppedThisFrame = true;
                                break;
                            }
                        }
                    }
                }
            }
    

            // checks if the grid is cleared, level 1 goes to intermission, level 2 is the win
            if (activeViruses == 0) {
                if (state == 1) {
                    betweenLevels = true;
                } else if (state == 2) {
                    victory = true;
                    state = 3;
                    stopMusic();
                }
                return;
            }

            // update player dataPacket projectiles
            for (int i = 0; i < packetArray.length; i++) {
                if (packetArray[i] != null && packetArray[i].isActive()) {
                    packetArray[i].move();
                }
            }

            // update enemy glitch bomb projectiles
            for (int i = 0; i < bombArray.length; i++) {
                if (bombArray[i] != null && bombArray[i].isActive()) {
                    bombArray[i].move(SCREEN_HEIGHT);
                }
            }
        }

       

    }


    // checks every collision between packets, viruses, firewalls, bombs, and the player
    public void checkCollisions() {
        // no collisions outside of gameplay
        if ((state == 1 || state == 2) && (!lifeLost && !betweenLevels)) { // world is frozen during the life-lost or intermission overlay, no double hits

            // player dataPackets vs virus and firewall barriers
            for (int i = 0; i < packetArray.length; i++) {
                DataPacket p = packetArray[i];
                if (p == null || !p.isActive()) {
                    continue;
                }

                // check collision with viruses
                for (int j = 0; j < virusArray.length; j++) {
                    Virus v = virusArray[j];
                    if (v != null && v.isAlive()) {
                        if (isOverlapping(p.getX(), p.getY(), p.getWidth(), p.getHeight(),
                                          v.getX(), v.getY(), v.getWidth(), v.getHeight())) {
                            
                            // packet and virus are both consumed, score depends on the level
                            p.setActive(false);
                            v.setAlive(false);
                            if (state == 1) {
                                score += 100;
                            } else {
                                score += 200;
                            }
                            malwareDestroyed++;
                            playSoundEffect("hit.wav");
                            break;
                        }
                    }
                }

                // check if player shot hits their own firewall cover
                if (p.isActive()) {
                    for (int k = 0; k < firewallArray.length; k++) {
                        FirewallBlock fb = firewallArray[k];
                        if (fb != null && fb.getHealth() > 0) {
                            if (isOverlapping(p.getX(), p.getY(), p.getWidth(), p.getHeight(),
                                              fb.getX(), fb.getY(), fb.getWidth(), fb.getHeight())) {

                                // friendly fire is absorbed by the cover, no damage and no score
                                p.setActive(false);
                                break;   
                            }           
                        }
                    }
                }
            }

            // enemy glitchBombs vs firewall barriers and playerNode
            for (int i = 0; i < bombArray.length; i++) {
                GlitchBomb b = bombArray[i];
                if (b == null || !b.isActive()) {
                    continue;
                }

                // check collision with firewall barriers
                for (int k = 0; k < firewallArray.length; k++) {
                    FirewallBlock fb = firewallArray[k];
                    if (fb != null && fb.getHealth() > 0) {
                        if (isOverlapping(b.getX(), b.getY(), b.getWidth(), b.getHeight(),
                                        fb.getX(), fb.getY(), fb.getWidth(), fb.getHeight())) {

                            // bomb is consumed and the barrier takes 1 damage
                            b.setActive(false);
                            fb.takeDamage();
                            playSoundEffect("hit.wav");
                            break;   
                        }    
                    }
                }


                // check collision with playerNode
                if (b.isActive() && isOverlapping(b.getX(), b.getY(), b.getWidth(), b.getHeight(),
                                                player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
                    
                    // bomb hits the ship, lose a life and show the warning unless it was the last life
                    b.setActive(false);
                    lives--;
                    if (lives > 0) {
                        lifeLost = true;
                    }
                    playSoundEffect("damage.wav");

                    // checks if lives ran out, that is the game over path
                    if(lives <= 0) {
                        victory = false;
                        state = 3;
                        stopMusic();
                    }

                }
            }
            
        }

        


    }

    // helper method that takes in two boxes as x, y, width, height and returns true if they overlap
    private boolean isOverlapping(int x1, int y1 , int w1, int h1, int x2, int y2, int w2, int h2) {
           return x1 < x2 + w2 &&
                  x1 + w1 > x2 &&
                  y1 < y2 + h2 &&
                  y1 + h1 > y2;
    }

    // ---------------------------------------------
    // PLAYER INPUT, HELD KEYS, MOVEMENT AND FIRING
    // ---------------------------------------------

    // called from Screen.keyPressed when a movement key goes down
    public void setLeftHeld(boolean held) {
        leftHeld = held;
    }
   

    // called from Screen.keyReleased when a movement key comes up
    public void setRightHeld(boolean held) {
        rightHeld = held;
    }

    // player movement methods, one step per call, held keys handled in update();
    public void movePlayerLeft() {
        if ((state == 1 || state == 2) && player != null) {
            player.moveLeft();
        }
    }

    public void movePlayerRight() {
        if ((state == 1 || state == 2) && player != null) {
            player.moveRight(SCREEN_WIDTH);
        }
    }

    // spawns an upward dataPacket from the player's position
    public void firePacket() {

        // cant shoot while an overlay screen is up and cooldown so holding spacebar cant flood the packet array
        if ((!lifeLost && !betweenLevels) && (!(System.currentTimeMillis() - lastFireTime < FIRE_COOLDOWN))) {
            // finds an empty packet slot and spawns a new packet there
            for (int i = 0; i < packetArray.length; i++) {
                if (packetArray[i] == null || !packetArray[i].isActive()) {
                    // spawn centered on the player using the packet's own width
                    int spawnX = player.getX() + (player.getWidth() / 2) - 4;
                    int spawnY = player.getY() - 15;
                    packetArray[i] = new DataPacket(spawnX, spawnY);
                    lastFireTime = System.currentTimeMillis();
                    totalShotsFired++;
                    playSoundEffect("laser.wav");
                    break;
                }
            }
        }
    }

    // B key handler, clears the life-lost warning, deploys level 2, or returns to menu
    public void pressB() {
        if (lifeLost) {
            lifeLost = false;
        } else if (betweenLevels) {
            // checked before any state==1 test since state stays 1 during the intermission
            betweenLevels = false;
            state = 2;
            setupLevel(2);
        } else if (state == 3) {
            // back to menu, wipe stats so nothing stale leaks into the next game
            resetGameStats();
            state = 0;
        }
    }

    

    // testing key logic '9', start to level 1 to intermission to level 2 to end to start
    public void triggerTestKey() {
        // skip always clears the life-lost warning so it can't cover the next level
        lifeLost = false;

           // below if, else if statements walk the game forward one screen per press
        if (state == 0) {
            resetGameStats();
            state = 1;
            setupLevel(1);
            startMusic();
        } else if (betweenLevels) {
            // must be checked BEFORE state == 1, during the intermission state is
            // still 1, so the state==1 branch would swallow this and '9' would do nothing
            betweenLevels = false;
            state = 2;
               setupLevel(2);
        } else if (state == 1) {
            // level 1 to intermission, same stop the real game makes
            betweenLevels = true;
        } else if (state == 2) {
            victory = true;
            state = 3;
            stopMusic();
        } else if (state == 3) {
            // back to menu, wipe stats and stop music so nothing stale leaks
               resetGameStats();
            stopMusic();
            state = 0;
        }
    }

    // -------------------------------------
    // AUDIO, LOADING, PLAYBACK AND TOGGLES
    // -------------------------------------


    // loads the bg music and all sfx once at startup
    private void initAudio() {
        try {
            // bg music lives in the sounds folder next to the java files
            File musicFile = new File("sounds/bgMusic.wav");
            if (musicFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(musicFile);
                bgMusic = AudioSystem.getClip();
                bgMusic.open(audioStream);
            }
        } catch (Exception e) {
            // audio file is extra feature, if error let it be
        }

        // load every sfx once at startup
        // so it must happen here, never during the game loop
        sfxNames = new String[3];
        sfxNames[0] = "laser.wav";
        sfxNames[1] = "hit.wav";
        sfxNames[2] = "damage.wav";
        sfxClips = new Clip[3];

        // for loop opens each sfx file into its clip, index matches sfxNames
        for (int i = 0; i < sfxNames.length; i++) {
            try {
                File sfxFile = new File("sounds/" + sfxNames[i]);
                if (sfxFile.exists()) {
                    AudioInputStream audioStream = AudioSystem.getAudioInputStream(sfxFile);
                    sfxClips[i] = AudioSystem.getClip();
                    sfxClips[i].open(audioStream);
                }
            } catch (Exception e) {
                // audio file is extra feature, if error let it be
            }
        }
    }

    // this method takes in a filename and plays the matching pre-loaded sfx clip
    private void playSoundEffect(String filename) {
        if (sfxEnabled) {
            // finds the clip whose name matches and rewinds and starts it, no disk access
            // so several sounds can play at the same time without freezing the game
            for (int i = 0; i < sfxNames.length; i++) {
                if (sfxNames[i].equals(filename) && sfxClips[i] != null) {
                    sfxClips[i].setFramePosition(0);
                    sfxClips[i].start();
                    break;
                }
            }
        }
   

        
    }

    // starts looping the bg music if the player wants music on
    private void startMusic() {
        if (musicEnabled && bgMusic != null) {
            bgMusic.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    // stops bg music, called on every path into the end screen
    private void stopMusic() {
        if (bgMusic != null) {
            bgMusic.stop();
        }
    }

    // toggles music on and off, resumes looping only during gameplay
    public void toggleMusic() {
        musicEnabled = !musicEnabled;
        if (bgMusic != null) {
            // state 1 and state 2 are both gameplay, resume music in either
            if (musicEnabled && (state == 1 || state == 2)) {
                bgMusic.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                bgMusic.stop();
            }
        }
    }

    // toggles sfx on and off
    public void toggleSfx() {
        sfxEnabled = !sfxEnabled;

        // when turning sfx off, stop any effect still playing
        if (!sfxEnabled && sfxClips != null) {
               for (int i = 0; i < sfxClips.length; i++) {
                if (sfxClips[i] != null) {
                    sfxClips[i].stop();
                }
            }
        }
    }

    // ---------------------------
    // OPTIONS PANEL STATE
    // ---------------------------

    // opens the audio options panel, only reachable from the start screen
    public void openOptions() {
        if (state == 0) {
            inOptions = true;
        }
    }

    // closes the audio options panel
    public void closeOptions() {
        inOptions = false;
    }

    // ---------------------------
    // ACCESSOR METHODS
    // ---------------------------

    // method that returns this.state
    public int getState() {
        return state;
    }

    // method that returns this.musicEnabled
    public boolean isMusicEnabled() {
        return musicEnabled;
       }

    // method that returns this.sfxEnabled
    public boolean isSfxEnabled() {
        return sfxEnabled;
    }
    

    // method that returns this.inOptions
    public boolean isInOptions() {
        return inOptions;
    }
    
   

    


    // GRAPHICS RENDERING METHODS

    // calls the right draw methods for the current screen
    public void draw(Graphics g) {
        
        if (state == 0) { 
            drawStartScreen(g, inOptions);
        } else if (state == 1) {
            drawLevel1Background(g);
            drawGameplayEntities(g);
            drawHUD(g, "LEVEL 1: CLEAN SYSTEM CIRCUIT");
            // overlays drawn last so they sit on top of the HUD
            if (lifeLost) {
                drawLifeLost(g, lives);
            }
            if (betweenLevels) {
                drawLevelIntermission(g);
            }
        } else if (state == 2) {
            drawLevel2Background(g);
            drawGameplayEntities(g);
            drawHUD(g, "LEVEL 2: CORRUPTED NEON CORE");
            if (lifeLost) {
                drawLifeLost(g, lives);
            }
        } else if (state == 3) {
            drawEndScreen(g);
        }

        
    }

    // draws all the game objects, firewalls first then viruses, ship, and projectiles
    private void drawGameplayEntities(Graphics g) {
        for (int i = 0; i < firewallArray.length; i++) {
            if (firewallArray[i] != null && firewallArray[i].getHealth() > 0) {
                firewallArray[i].draw(g);
            }
        }

        for (int i = 0; i < virusArray.length; i++) {
            if (virusArray[i] != null && virusArray[i].isAlive()) {
                virusArray[i].draw(g);
            }
        }

        // player drawn after viruses so an overlapping bomb or virus cant hide the ship
        if (player != null) {
            player.draw(g);
        }

        for (int i = 0; i < packetArray.length; i++) {
            if (packetArray[i] != null && packetArray[i].isActive()) {
                packetArray[i].draw(g);
            }
        }

        for (int i = 0; i < bombArray.length; i++) {
            if (bombArray[i] != null && bombArray[i].isActive()) {
                bombArray[i].draw(g);
            }
        }
    }

    // draw the HUD bar with score, level title, and lives
    private void drawHUD(Graphics g, String levelTitle) {
        g.setColor(new Color(10, 15, 25, 200));
        g.fillRect(0, 0, SCREEN_WIDTH, 50);
        g.setColor(new Color(0, 255, 220));
        g.drawLine(0, 50, SCREEN_WIDTH, 50);

        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(Color.WHITE);
        g.drawString("SCORE: " + score, 40, 33);

        g.setColor(new Color(0, 255, 220));
        g.drawString(levelTitle, 580, 33);

        // lives turn red when down to the last one
        if (lives > 1) {
            g.setColor(new Color(50, 255, 100)); // Green
        } else {
            g.setColor(new Color(255, 70, 70));  // Red
        }
   

        g.drawString("SYSTEM INTEGRITY (LIVES): " + lives, 1120, 33);

    }

    // draw the start screen with the mission briefing and the command list
    private void drawStartScreen(Graphics g, boolean inOptions) {
        drawLevel1Background(g);

        // outer frame
        g.setColor(new Color(0, 180, 160));
        g.drawRect(196, 110, 1120, 740);
        g.setColor(new Color(2, 6, 14, 250));
        g.fillRect(197, 111, 1118, 738);

        // corner brackets
        g.setColor(new Color(0, 255, 200));
        int bLen = 24;
        // Top-Left
        g.drawLine(190, 110, 190 + bLen, 110);
        g.drawLine(196, 104, 196, 104 + bLen);
        // Top-Right
        g.drawLine(1322, 110, 1322 - bLen, 110);
        g.drawLine(1316, 104, 1316, 104 + bLen);
        // Bottom-Left
        g.drawLine(190, 850, 190 + bLen, 850);
        g.drawLine(196, 856, 196, 856 - bLen);
        // Bottom-Right
        g.drawLine(1322, 850, 1322 - bLen, 850);
        g.drawLine(1316, 856, 1316, 856 - bLen);

        // title
        g.setFont(new Font("Monospaced", Font.BOLD, 46));
        g.setColor(new Color(0, 255, 200));
        g.drawString("CYBER FIREWALL DEFENDER", 400, 180);

        // short briefing
        g.setColor(new Color(0, 90, 100));
        g.drawRect(240, 220, 1032, 120);
        g.setFont(new Font("Monospaced", Font.PLAIN, 20));
        g.setColor(Color.WHITE);
        g.drawString("> SYSTEM MISSION: Eliminate descending malware grid formations.", 275, 270);
        g.drawString("> TACTICS: Utilize destructible firewall cover and intercept glitch-bombs.", 275, 310);

        // commands box
        g.setColor(new Color(0, 130, 120));
        g.drawRect(240, 365, 1032, 270);
        
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(new Color(255, 220, 50));
        g.drawString("COMMANDS:", 275, 410);

        g.setFont(new Font("Monospaced", Font.PLAIN, 19));
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("[ A / D ] or [ LEFT / RIGHT ]  ->  Move Player (System Core)", 275, 465);
        g.drawString("[ SPACEBAR ]                   ->  Fire Data-Packet", 275, 495);
        g.drawString("[ B ]                          ->  Start / Continue", 275, 525);
        g.drawString("[ O ]                          ->  Configure Audio Systems", 275, 555);


        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        g.setColor(new Color(50, 255, 120));
        g.drawString("PRESS [B] TO BEGIN", 615, 685);


        // audio options panel, drawn over the start screen when open
        if (inOptions) {
            g.setColor(new Color(10, 15, 30, 240));
            g.fillRoundRect(420, 200, 600, 440, 30, 30);
            g.setColor(new Color(0, 255, 220));
            g.drawRoundRect(420, 200, 600, 440, 30, 30);

            g.setFont(new Font("Monospaced", Font.BOLD, 32));
            g.setColor(new Color(0, 255, 220));
            g.drawString("AUDIO PREFERENCES", 545, 260);

            g.setFont(new Font("Monospaced", Font.BOLD, 22));
            g.setColor(Color.WHITE);
            String musicMsg = "PRESS [1] MUSIC: " + (musicEnabled ? "ON" : "OFF");
            g.drawString(musicMsg, 520, 380);
            String sfxMsg = "PRESS [2] SOUND EFFECTS: " + (sfxEnabled ? "ON" : "OFF");
            g.drawString(sfxMsg, 520, 450);

            g.setColor(new Color(255, 220, 50));
            g.drawString("PRESS [ESC] BACK TO MAIN MENU", 570, 540);
        }


    }

    // drawing level 1 background
    private void drawLevel1Background(Graphics g) {
        g.setColor(new Color(4, 10, 18));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        g.setColor(new Color(12, 35, 55));
           
        // vertical grid lines every 126px
        for (int x = 0; x < SCREEN_WIDTH; x += 126) {
            g.drawLine(x, 0, x, SCREEN_HEIGHT);
        }
        
        // horizontal grid lines every 122px
        for (int y = 0; y < SCREEN_HEIGHT; y += 122) {
            g.drawLine(0, y, SCREEN_WIDTH, y);
        }

        g.setColor(new Color(0, 160, 180, 110));
        // circuit node accents drawn every 3 cells across and down
        for (int x = 126; x < SCREEN_WIDTH; x += 378) {
            for (int y = 122; y < SCREEN_HEIGHT; y += 366) {
                // Outer node housing
                g.drawRect(x - 14, y - 14, 28, 28);
                // Central processor core
                g.fillRect(x - 5, y - 5, 10, 10);
                // Orthogonal data-bus lines
                g.drawLine(x + 14, y, x + 110, y);
                g.drawLine(x, y + 14, x, y + 90);
                // Diagonal trace accents
                   g.drawLine(x + 14, y + 14, x + 50, y + 50);
            }
        }
    }

    // drawing level 2 background
    private void drawLevel2Background(Graphics g) {
        g.setColor(new Color(22, 8, 28));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

           g.setColor(new Color(90, 20, 75));
        // vertical grid lines every 90px
        for (int x = 0; x < SCREEN_WIDTH; x += 90) {
            g.drawLine(x, 0, x, SCREEN_HEIGHT);
        }

        // horizontal grid lines every 90px
        for (int y = 0; y < SCREEN_HEIGHT; y += 90) {
            g.drawLine(0, y, SCREEN_WIDTH, y);
        }

        g.setColor(new Color(220, 30, 100, 85));
           // neon node accents drawn every 3 cells across and down
        for (int x = 90; x < SCREEN_WIDTH; x += 270) {
            for (int y = 90; y < SCREEN_HEIGHT; y += 270) {
                g.drawOval(x - 25, y - 25, 50, 50);
                g.drawLine(x - 35, y, x + 35, y);
                g.drawLine(x, y - 35, x, y + 35);
            }
        }
    }

    // draw the life-lost warning, a red layer over the screen with a message box
    private void drawLifeLost(Graphics g, int livesLeft) {
        g.setColor(new Color(255, 0, 0, 90));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        g.setColor(new Color(255, 60, 60));
        g.drawRect(456, 380, 600, 220);

        // centered with FontMetrics so the text sits in the box at any font size
        g.setFont(new Font("Monospaced", Font.BOLD, 34));
        g.setColor(new Color(255, 80, 80));
        String hitMsg = "!! SYSTEM CORE HIT !!";
        g.drawString(hitMsg, 456 + (600 - g.getFontMetrics().stringWidth(hitMsg)) / 2, 440);

        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(Color.WHITE);
        String lostMsg = "1 LIFE LOST - " + livesLeft + " REMAINING";
        g.drawString(lostMsg, 456 + (600 - g.getFontMetrics().stringWidth(lostMsg)) / 2, 490);

        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        g.setColor(new Color(255, 220, 50));
        String contMsg = "PRESS [B] TO CONTINUE";
        g.drawString(contMsg, 456 + (600 - g.getFontMetrics().stringWidth(contMsg)) / 2, 555);
    }

    // draw the intermission panel shown between levels until B is pressed
    private void drawLevelIntermission(Graphics g) {
        g.setColor(new Color(2, 6, 14, 235));
        g.fillRect(456, 330, 600, 260);
        g.setColor(new Color(0, 255, 200));
        g.drawRect(456, 330, 600, 260);

        g.setFont(new Font("Monospaced", Font.BOLD, 34));
        g.setColor(new Color(50, 255, 120));
        String clearMsg = "LEVEL 1 CLEARED";
        g.drawString(clearMsg, 456 + (600 - g.getFontMetrics().stringWidth(clearMsg)) / 2, 390);

        g.setFont(new Font("Monospaced", Font.PLAIN, 20));
        g.setColor(Color.LIGHT_GRAY);
        String warnMsg = "WARNING: next sector is more corrupted";
        g.drawString(warnMsg, 456 + (600 - g.getFontMetrics().stringWidth(warnMsg)) / 2, 435);

        // show the running score so the pause reads like a scoreboard
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(Color.WHITE);
        String scoreMsg = "SCORE: " + score;
        g.drawString(scoreMsg, 456 + (600 - g.getFontMetrics().stringWidth(scoreMsg)) / 2, 480);

        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        g.setColor(new Color(255, 220, 50));
        String deployMsg = "PRESS [B] TO DEPLOY";
        g.drawString(deployMsg, 456 + (600 - g.getFontMetrics().stringWidth(deployMsg)) / 2, 545);
    }
   

    // draw the end screen with the win or lose header and the final stats
    private void drawEndScreen(Graphics g) {
        drawLevel2Background(g);


        // header box color depends on win or lose
        if (victory) {
            g.setColor(new Color(0, 220, 100));
        } else {
            g.setColor(new Color(220, 50, 50));
        }

        g.drawRect(256, 180, 1000, 620);
        g.setColor(new Color(15, 5, 12, 245));
        g.fillRect(257, 181, 998, 618);
        
        // Game end status header
            g.setFont(new Font("Monospaced", Font.BOLD, 44));
        if (victory) {
            g.setColor(new Color(0, 255, 120));
            g.drawString("SYSTEM DEFENSE SUCCESSFUL", 400, 260);
        } else {
            g.setColor(new Color(255, 60, 60));
            g.drawString("SYSTEM BREACH AND LOSS", 430, 260);
        }

        // Stats divider line
        g.drawLine(330, 290, 1180, 290);

        // Accuracy calculation
        double accuracy = (totalShotsFired > 0) ? ((double) malwareDestroyed / totalShotsFired) * 100.0 : 0.0;
        String formattedAccuracy = (Math.round(accuracy * 10.0) / 10.0) + "%";

        // Statistics readouts, label padded to a fixed column so values line up
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(Color.WHITE);
        g.drawString("FINAL SCORE:              " + score, 400, 370);
        g.drawString("MALWARE DESTROYED:        " + malwareDestroyed, 400, 430);
        g.drawString("DATA-PACKETS FIRED:       " + totalShotsFired, 400, 490);
        g.drawString("FIRING ACCURACY:          " + formattedAccuracy, 400, 550);

        // Action Prompt
        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        g.setColor(new Color(0, 255, 200));
        g.drawString("PRESS [B] TO CONTINUE", 615, 670);
    }

   }
