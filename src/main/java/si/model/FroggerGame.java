package si.model;

import ucd.comp2011j.engine.Game;
import javafx.geometry.Rectangle2D;
import si.display.PlayerListener;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FroggerGame implements Game {
    // Fixed screen size
    public static final int SCREEN_WIDTH = 1050;
    public static final int SCREEN_HEIGHT = 850;

    // Core state of the game
    private PlayerListener listener;
    private Frog frog;
    private Random random = new Random();
    private GoldCoin goldCoin;
    private double goldX;
    private double goldY;
    private int playerLives;
    private int playerScore;
    private boolean pause = true;
    private boolean isInvincible = false; // Frog's invincible function
    private boolean debugMode = false;
    private int levelCompletionTicks = 0;
    private PauseTransition nextLevelDelay;

    // Levels and Timing
    private int level = 1;
    private int frogsHomeCount = 0;
    private int ticksRemaining;
    private static final int TICKS_PER_SECOND = 60;
    private static final int START_SECONDS = 30;

    // Input control
    private int inputCooldown = 0;
    private static final int INPUT_COOLDOWN_TICKS = 8;
    private static final double VEHICLE_SPEED_FACTOR = 0.8;

    // Collection of game objects
    private List<MovingObject> vehicles = new ArrayList<>();
    private List<MovingObject> platforms = new ArrayList<>();
    private List<Home> homes = new ArrayList<>();

    // Initial position and configuration (fixed 1 gold coin each level)
    private int startX = SCREEN_WIDTH / 2 - 25;
    private int startY = SCREEN_HEIGHT - 45;
    private int coinNumber = 1;

    // Layout coordinates
    private int[] roadLaneY;
    private int safeY;
    private int[] riverLaneY;
    private int homeY;

    // Constructor
    public FroggerGame(PlayerListener listener) {
        this.listener = listener;
        setupLayout();
        startNewGame();
    }

    @Override
    public int getPlayerScore() {
        return playerScore;
    }

    @Override
    public void updateGame() {
        checkForPause();
        if (pause) {
            if (levelCompletionTicks > 0) {
                levelCompletionTicks--;
                if (levelCompletionTicks == 0) {
                    moveToNextLevel();
                }
            }
            return;
        }
        //Handling shortcut keys (C invincible, Q next level, E previous level)
        handleShortcuts();
        // Input cooling
        if (inputCooldown > 0) inputCooldown--;
        // Core logic
        handleInput();
        moveObjects();
        applyRiverCarryOrDrown();
        eatGoldCoin(); // After eating coins, the coins in this level disappear and no new ones are generated
        checkRoadCollision();
        checkHomeReached();
        checkOutOfBounds();
        checkFrogCrashBank();
        // Level completion judgment
        if (isLevelFinished() && levelCompletionTicks == 0) {
            levelCompletionTicks = 2 * TICKS_PER_SECOND;
            pause = true;
        }

        // Time Logic (Time does not deduct during invincibility state)
        if (!isInvincible) {
            ticksRemaining--;
            if (ticksRemaining <= 0) killFrog();
        }
    }

    // Shortcut key processing
    private void handleShortcuts() {
        if (listener.hasPressedInvincibleToggle() && !debugMode) {
            isInvincible = !isInvincible;
            listener.resetTriggerKeys();
        }

        //press Q goes to next level
        if (listener.hasPressedNextLevel()) {
            level++;
            resetLevelState();
            listener.resetTriggerKeys();
        }

        //press E goes to previous level
        if (listener.hasPressedPrevLevel() && level > 1) {
            level--;
            resetLevelState();
            listener.resetTriggerKeys();
        }

        listener.setInvincible(isInvincible);
    }

    // reset each level
    private void resetLevelState() {
        frogsHomeCount = 0;
        coinNumber = 1; // Force reset to 1 gold coin
        playerLives = 5; // Switching levels resets the health to 5
        ticksRemaining = START_SECONDS * TICKS_PER_SECOND;
        levelCompletionTicks = 0;
        if (nextLevelDelay != null) {
            nextLevelDelay.stop();
            nextLevelDelay = null;
        }

        // Regenerate game objects (including 1 new coin)
        setupObjects();

        // Reset Frog Position
        if (frog != null) {
            frog.reset(startX, startY);
        } else {
            frog = new Frog(startX, startY);
        }

        pause = true;
    }

    // eat coin
    private void eatGoldCoin() {
        if (frog == null || !frog.isAlive() || goldCoin == null || goldCoin.isDisappeared()) {
            return;
        }

        Rectangle2D frogBox = frog.getHitBox();
        Rectangle2D goldBox = goldCoin.getHitBox();

        if (frogBox.intersects(goldBox)) {
            coinNumber = 0;
            playerScore += 1000; // eat coin get 1000 score
            playerLives += 1;    // eat a coin add 1 live
            goldCoin.disappear();  // coin disappear
        }
    }

    //process player input
    private void handleInput() {
        if (inputCooldown != 0) return;

        boolean hasInput = false;
        if (listener.isPressingUp()) {
            frog.moveUp();
            awardLaneProgress();
            hasInput = true;
        } else if (listener.isPressingDown()) {
            frog.moveDown();
            hasInput = true;
        } else if (listener.isPressingLeft()) {
            frog.moveLeft();
            hasInput = true;
        } else if (listener.isPressingRight()) {
            frog.moveRight();
            hasInput = true;
        }

        if (hasInput) inputCooldown = INPUT_COOLDOWN_TICKS;
    }

    // Mobile game object
    private void moveObjects() {
        for (MovingObject vehicle : vehicles) {
            vehicle.move();
        }
        for (MovingObject platform : platforms) {
            platform.move();
        }
    }

    // River Logic (Invincible State Shielding)
    private void applyRiverCarryOrDrown() {
        if (isInvincible || frog == null || !frog.isAlive()) return;

        double y = frog.getY();
        if (isInRiver(y)) {
            MovingObject carryObj = null;
            for (MovingObject p : platforms) {
                if (p.getHitBox().intersects(frog.getHitBox())) {
                    carryObj = p;
                    break;
                }
            }

            if (carryObj != null) {
                frog.carry(carryObj.isRight() ? carryObj.getSpeed() : -carryObj.getSpeed());
            } else {
                killFrog();
            }
        }
    }

    // Road collision detection (invincible state shielding)
    private void checkRoadCollision() {
        if (isInvincible || frog == null || !frog.isAlive()) return;

        double y = frog.getY();
        if (isInRoad(y)) {
            Rectangle2D frogBox = frog.getHitBox();
            for (MovingObject v : vehicles) {
                Rectangle2D vb = v.getHitBox();
                Rectangle2D collisionBox = new Rectangle2D(
                        vb.getMinX() + 2,
                        vb.getMinY() + 4,
                        Math.max(0, vb.getWidth() - 4),
                        Math.max(0, vb.getHeight() - 8)
                );

                if (frogBox.intersects(collisionBox)) {
                    killFrog();
                    break;
                }
            }
        }
    }

    // Arrival home detection
    private void checkHomeReached() {
        if (frog == null || !frog.isAlive()) return;

        Rectangle2D frogBox = frog.getHitBox();
        if (frogBox.getMinY() <= homeY + 30) {
            for (Home h : homes) {
                if (!h.isFilled() && h.getHitBox().intersects(frogBox)) {
                h.fill();
                frogsHomeCount++;
                playerScore += 500;
                ticksRemaining += 30 * TICKS_PER_SECOND;
                frog.reset(startX, startY);
                pause = true;
                if (frogsHomeCount >= 5) {
                    levelCompletionTicks = 2 * TICKS_PER_SECOND;
                    if (nextLevelDelay == null) {
                        nextLevelDelay = new PauseTransition(Duration.seconds(2));
                        nextLevelDelay.setOnFinished(e -> {
                            moveToNextLevel();
                            nextLevelDelay = null;
                        });
                        nextLevelDelay.playFromStart();
                    }
                }
                break;
            }
        }
    }
    }

    // Collision detection (invincible state shielding)
    private void checkFrogCrashBank() {
        if (isInvincible || frog == null || !frog.isAlive()) return;

        Rectangle2D frogBox = frog.getHitBox();
        if (frogBox.getMinY() <= 90) {
            frog.kill();
            pause = true;
            playerLives--;
        }
    }

    // Boundary detection (invincible state shielding)
    private void checkOutOfBounds() {
        if (isInvincible || frog == null || !frog.isAlive()) return;

        Rectangle2D frogBox = frog.getHitBox();
        if (frogBox.getMinX() < 0 || frogBox.getMaxX() > SCREEN_WIDTH ||
                frogBox.getMinY() < 0 || frogBox.getMaxY() > SCREEN_HEIGHT) {
            killFrog();
        }
    }

    // Kill Frog (Invincible state blocked)
    private void killFrog() {
        if (isInvincible || frog == null || !frog.isAlive()) return;

        frog.kill();
        playerLives = Math.max(0, playerLives - 1);
        ticksRemaining += 30 * TICKS_PER_SECOND;
        pause = true;
    }

    //the lane progress reward
    private void awardLaneProgress() {
        int laneIndex = laneIndexForY(frog.getY());
        if (laneIndex > frog.getFurthestLaneIndex()) {
            frog.updateFurthestLane(laneIndex);
            playerScore += 150;
        }
    }

    //check if in the road
    private boolean isInRoad(double y) {
        for (int ry : roadLaneY) {
            if (Math.abs(y - ry) <= Frog.STEP / 2) return true;
        }
        return false;
    }

    //check if in the river
    private boolean isInRiver(double y) {
        for (int rvy : riverLaneY) {
            if (Math.abs(y - rvy) <= Frog.STEP / 2) return true;
        }
        return false;
    }

    //car line index
    private int laneIndexForY(double y) {
        int idx = 0;
        for (int ry : roadLaneY) if (y <= ry) idx++;
        if (y <= safeY) idx++;
        for (int rvy : riverLaneY) if (y <= rvy) idx++;
        if (y <= homeY) idx++;
        return idx;
    }

    //initialize the layout
    private void setupLayout() {
        roadLaneY = new int[]{
                SCREEN_HEIGHT - 100, SCREEN_HEIGHT - 150,
                SCREEN_HEIGHT - 200, SCREEN_HEIGHT - 250,
                SCREEN_HEIGHT - 300, SCREEN_HEIGHT - 350
        };
        safeY = SCREEN_HEIGHT - 400;
        riverLaneY = new int[]{
                SCREEN_HEIGHT - 450, SCREEN_HEIGHT - 500,
                SCREEN_HEIGHT - 550, SCREEN_HEIGHT - 600,
                SCREEN_HEIGHT - 650, SCREEN_HEIGHT - 700,
                SCREEN_HEIGHT - 750
        };
        homeY = SCREEN_HEIGHT - 800;
    }

    //initialize the objects
    private void setupObjects() {
        vehicles.clear();
        platforms.clear();
        homes.clear();
        //initialize the car
        double vw = 40, vh = 40;
        double baseSpeed = 2 + (level - 1) * 0.5;
        for (int i = 0; i < roadLaneY.length; i++) {
            boolean right = i % 2 == 0;
            if (i == 0 || i == 5) {
                for (int j = 0; j < 5; j++) {
                    double x = j * 160;
                    vehicles.add(new MovingObject(x, roadLaneY[i] + 5, vw, vh,
                            (baseSpeed + i * 0.7) * VEHICLE_SPEED_FACTOR, right, false, SCREEN_WIDTH));
                }
            } else if (i == 1 || i == 4) {
                for (int j = 0; j < 5; j++) {
                    double x = j * 180;
                    vehicles.add(new MovingObject(x, roadLaneY[i] + 5, vw + 40, vh,
                            (baseSpeed + i * 0.5) * VEHICLE_SPEED_FACTOR, right, false, SCREEN_WIDTH));
                }
            } else if (i == 2 || i == 3) {
                for (int j = 0; j < 5; j++) {
                    double x = j * 170;
                    vehicles.add(new MovingObject(x, roadLaneY[i] + 5, vw + 20, vh,
                            (baseSpeed + i * 0.6) * VEHICLE_SPEED_FACTOR, right, false, SCREEN_WIDTH));}}}
        //initialize the platform
        double lw = 150, lh = 40;
        double tw = 210, th = 40;
        for (int i = 0; i < riverLaneY.length; i++) {
            if (i % 2 == 0) {
                for (int j = 0; j < 3; j++) {
                    double x = j * 300;
                    platforms.add(new MovingObject(x, riverLaneY[i] + 5, lw, lh,
                            baseSpeed + i * 0.4, true, true, SCREEN_WIDTH));
                }
            } else {
                for (int j = 0; j < 2; j++) {
                    double x = j * 300 + 120;
                    platforms.add(new MovingObject(x, riverLaneY[i] + 5, tw, th,
                            baseSpeed + i * 0.3, false, true, SCREEN_WIDTH));}}}
        //initialize home
        int slots = 5;
        double slotW = 70, slotH = 50;
        for (int q = 0; q < slots; q++) {
            double x = (q + 0.5) * (SCREEN_WIDTH / (double) slots) - slotW / 2;
            homes.add(new Home(x, homeY, slotW, slotH));
        }
        //generate a gold coin randomly.
        goldX = 150 + random.nextDouble(SCREEN_HEIGHT - 150 * 2);
        goldY = 210 + 50 * random.nextInt(11);
        goldCoin = new GoldCoin(goldX, goldY); //each level has only one gold coin.
    }

    //check if pause
    public void checkForPause() {
        if (listener.hasPressedPause()) {
            pause = !pause;
            listener.resetPause();
            listener.resetTriggerKeys();
        }}

    @Override
    public boolean isPaused() {
        return pause;
    }

    @Override
    public void startNewGame() {
        playerLives = 5; //A new game or a new level, the frog has 5 lives
        playerScore = 0; //Score begin with 0
        frogsHomeCount = 0;
        level = 1;
        coinNumber = 1; //A new game got one gold coin
        ticksRemaining = START_SECONDS * TICKS_PER_SECOND; //frame
        isInvincible = debugMode;
        levelCompletionTicks = 0;
        if (nextLevelDelay != null) {
            nextLevelDelay.stop();
            nextLevelDelay = null;
        }
        setupObjects(); //generate a coin
        frog = new Frog(startX, startY);
        inputCooldown = 0;

        if (listener != null) listener.resetAll();

        pause = true;
    }

    @Override
    public boolean isLevelFinished() {
        return frogsHomeCount >= 5 && levelCompletionTicks == 0;
    }

    @Override
    public boolean isPlayerAlive() {
        return frog != null && frog.isAlive();
    }

    @Override
    public void resetDestroyedPlayer() {
        if (frog != null) frog.reset(startX, startY);
    }

    @Override
    public void moveToNextLevel() {
        int seconds = ticksRemaining / TICKS_PER_SECOND;
        playerScore += 10000 + seconds * 250;
        for (Home h : homes) {
            h.reset();
        }
        level++;
        resetLevelState();
    }

    @Override
    public boolean isGameOver() {
        return playerLives <= 0;
    }

    public int getLives() {
        return playerLives;
    }

    public int getTimeSeconds() {
        return Math.max(0, ticksRemaining / TICKS_PER_SECOND);
    }

    public GoldCoin getGoldCoin() {
        return goldCoin;
    }

    public int getLevel() {
        return level;
    }

    public Frog getFrog() {
        return frog;
    }

    public List<MovingObject> getVehicles() {
        return new ArrayList<>(vehicles);
    }

    public List<MovingObject> getPlatforms() {
        return new ArrayList<>(platforms);
    }

    public List<Home> getHomes() {
        return new ArrayList<>(homes);
    }

    public void setDebugMode(boolean debug) {
        this.debugMode = debug;
        this.isInvincible = debug;
        if (listener != null) listener.setInvincible(isInvincible);
    }

    public boolean isLevelCompletionShowing() {
        return levelCompletionTicks > 0;
    }
}
