// d:\workspace\SpaceInvadersExampleFX\src\main\java\si\display\FroggerGameScreen.java
package si.display;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import si.model.*;
import ucd.comp2011j.engine.Screen;

import java.util.List;

public class FroggerGameScreen implements Screen {
    private FroggerGame game;
    private Canvas canvas;

    public Canvas getCanvas() {
        return canvas;
    }

    public FroggerGameScreen(FroggerGame game) {
        this.game = game;
        this.canvas = new Canvas(FroggerGame.SCREEN_WIDTH, FroggerGame.SCREEN_HEIGHT);
    }

    // Main Paint Method: Controls the overall drawing order
    public void paint() {
        GraphicsContext gc = this.canvas.getGraphicsContext2D();
        // Clear canvas before redrawing
        gc.clearRect(0, 0, FroggerGame.SCREEN_WIDTH, FroggerGame.SCREEN_HEIGHT);

        // Drawing order: background → frog homes → platforms/vehicles → UI → frog → pause interface
        paintBackground(gc);          // 1. Background
        paintHomes(gc);               // 2. Original home style + smiling frog in home
        paintVehicles(gc);            // 3. Vehicles
        paintPlatforms(gc);           // 4. Platforms (log  + turtles)
        paintGoldCoin(gc);            // 5. Gold coin
        paintUIText(gc);              // 6. UI text
        paintFrog(gc);                // 7. Player frog
        paintPauseAndGameOver(gc);    // 8. Pause/GameOver interface
    }

    // 1. Draw game background
    private void paintBackground(GraphicsContext gc) {
        // Base black background
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, FroggerGame.SCREEN_WIDTH, FroggerGame.SCREEN_HEIGHT);

        // Far shore
        gc.setFill(Color.DARKGREEN);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 810, FroggerGame.SCREEN_WIDTH, 60);

        // Road lanes
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 100, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.GRAY);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 150, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.DIMGRAY);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 200, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 250, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.GRAY);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 300, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.DIMGRAY);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 350, FroggerGame.SCREEN_WIDTH, 50);

        // Road lane markings
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        int[] roadYPositions = {
                FroggerGame.SCREEN_HEIGHT - 75,
                FroggerGame.SCREEN_HEIGHT - 125,
                FroggerGame.SCREEN_HEIGHT - 175,
                FroggerGame.SCREEN_HEIGHT - 225,
                FroggerGame.SCREEN_HEIGHT - 275,
                FroggerGame.SCREEN_HEIGHT - 325,
        };
        for (int y : roadYPositions) {
            for (int x = 0; x < FroggerGame.SCREEN_WIDTH; x += 80) {
                gc.strokeLine(x, y, x + 40, y);
            }
        }

        // Safe zone
        gc.setFill(Color.DARKGREEN);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 400, FroggerGame.SCREEN_WIDTH, 50);

        // River area
        gc.setFill(Color.DARKBLUE);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 450, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.BLUE);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 500, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.DARKBLUE);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 550, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.BLUE);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 600, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.DARKBLUE);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 650, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.BLUE);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 700, FroggerGame.SCREEN_WIDTH, 50);
        gc.setFill(Color.DARKBLUE);
        gc.fillRect(0, FroggerGame.SCREEN_HEIGHT - 750, FroggerGame.SCREEN_WIDTH, 50);

        // River wave texture
        gc.setStroke(Color.rgb(100, 149, 237));
        gc.setLineWidth(1);
        int[] riverYPositions = {
                FroggerGame.SCREEN_HEIGHT - 425,
                FroggerGame.SCREEN_HEIGHT - 475,
                FroggerGame.SCREEN_HEIGHT - 525,
                FroggerGame.SCREEN_HEIGHT - 575,
                FroggerGame.SCREEN_HEIGHT - 625,
                FroggerGame.SCREEN_HEIGHT - 675,
                FroggerGame.SCREEN_HEIGHT - 725,
        };
        for (int y : riverYPositions) {
            for (int x = 0; x < FroggerGame.SCREEN_WIDTH; x += 30) {
                gc.strokeArc(x, y - 5, 25, 10, 0, 180, javafx.scene.shape.ArcType.OPEN);
            }
        }
    }

    // 2. Draw UI text elements
    private void paintUIText(GraphicsContext gc) {
        gc.setFill(Color.RED);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.TOP);
        gc.setFont(new Font("Arial", 20));
        gc.fillText("Lives: " + game.getLives(), 8, 8);
        gc.fillText("Score: " + game.getPlayerScore(), 8, 32);

        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText("Time: " + game.getTimeSeconds() + "s", 1020, 8);
        gc.fillText("Level:" + game.getLevel(), 1020, 32);
    }

    // 3. Draw vehicles
    private void paintVehicles(GraphicsContext gc) {
        for (MovingObject v : game.getVehicles()) {
            double vx = v.getX();
            double vy = v.getY();

            // Lane 1 (505) - Car
            if (vy == 505) {
                gc.setFill(Color.rgb(255, 0, 50));
                gc.fillRoundRect(vx, vy + 5, 40, 30, 5, 5);
                gc.fillPolygon(new double[]{vx + 10, vx + 15, vx + 25, vx + 30},
                        new double[]{vy + 5, vy, vy, vy + 5}, 4);
                gc.setFill(Color.rgb(100, 149, 237, 0.8));
                gc.fillPolygon(new double[]{vx + 12, vx + 17, vx + 23, vx + 28},
                        new double[]{vy + 7, vy + 2, vy + 2, vy + 7}, 4);
                gc.setFill(Color.BLACK);
                gc.fillOval(vx + 5, vy + 32, 8, 8);
                gc.fillOval(vx + 27, vy + 32, 8, 8);
                gc.setFill(Color.GRAY);
                gc.fillOval(vx + 7, vy + 34, 4, 4);
                gc.fillOval(vx + 29, vy + 34, 4, 4);
                gc.setFill(Color.YELLOW);
                gc.fillOval(vx + 35, vy + 15, 4, 4);
                gc.fillOval(vx + 5, vy + 15, 4, 4);
            }

            // Lane 2 (555) - Bus
            if (vy == 555) {
                gc.setFill(Color.rgb(0, 100, 200));
                gc.fillRect(vx, vy + 5, 80, 30);
                gc.fillRect(vx, vy + 2, 80, 8);
                gc.setFill(Color.rgb(100, 149, 237, 0.8));
                for (int i = 0; i < 4; i++) {
                    gc.fillRect(vx + 10 + i * 15, vy + 7, 10, 15);
                }
                gc.setFill(Color.BLACK);
                gc.fillOval(vx + 8, vy + 32, 10, 10);
                gc.fillOval(vx + 62, vy + 32, 10, 10);
                gc.setFill(Color.GRAY);
                gc.fillOval(vx + 11, vy + 35, 4, 4);
                gc.fillOval(vx + 65, vy + 35, 4, 4);
            }

            // Lane 3 (605) - Pickup Truck
            if (vy == 605) {
                gc.setFill(Color.rgb(139, 69, 19));
                gc.fillRect(vx, vy + 5, 30, 30);
                gc.setFill(Color.rgb(160, 82, 45));
                gc.fillRect(vx + 30, vy + 10, 30, 25);
                gc.setFill(Color.rgb(100, 149, 237, 0.8));
                gc.fillRect(vx + 5, vy + 8, 20, 15);
                gc.setFill(Color.BLACK);
                gc.fillOval(vx + 5, vy + 32, 9, 9);
                gc.fillOval(vx + 25, vy + 32, 9, 9);
                gc.fillOval(vx + 40, vy + 32, 9, 9);
                gc.setFill(Color.GRAY);
                gc.fillOval(vx + 8, vy + 35, 3, 3);
                gc.fillOval(vx + 28, vy + 35, 3, 3);
                gc.fillOval(vx + 43, vy + 35, 3, 3);
                gc.setFill(Color.DARKGRAY);
                gc.fillRect(vx, vy + 35, 10, 3);
            }

            // Lane 4 (655) - Ambulance
            if (vy == 655) {
                gc.setFill(Color.WHITE);
                gc.fillRect(vx, vy + 5, 60, 30);
                gc.setFill(Color.RED);
                gc.fillRoundRect(vx + 15, vy, 30, 5, 2, 2);
                gc.setFill(Color.rgb(100, 149, 237, 0.8));
                gc.fillRect(vx + 35, vy + 8, 20, 15);
                gc.setFill(Color.BLACK);
                gc.fillOval(vx + 5, vy + 32, 8, 8);
                gc.fillOval(vx + 47, vy + 32, 8, 8);
                gc.setFill(Color.GRAY);
                gc.fillOval(vx + 7, vy + 34, 4, 4);
                gc.fillOval(vx + 49, vy + 34, 4, 4);
            }

            // Lane 5 (705) - Police Car
            if (vy == 705) {
                gc.setFill(Color.BLUE);
                gc.fillRect(vx, vy + 5, 80, 30);
                gc.setFill(Color.RED);
                gc.fillRoundRect(vx + 20, vy, 40, 5, 2, 2);
                gc.setFill(Color.BLUE);
                gc.fillRect(vx + 35, vy - 2, 10, 4);
                gc.setFill(Color.rgb(100, 149, 237, 0.8));
                gc.fillRect(vx + 10, vy + 8, 20, 15);
                gc.fillRect(vx + 50, vy + 8, 20, 15);
                gc.setFill(Color.BLACK);
                gc.fillOval(vx + 8, vy + 32, 9, 9);
                gc.fillOval(vx + 63, vy + 32, 9, 9);
                gc.setFill(Color.GRAY);
                gc.fillOval(vx + 11, vy + 35, 3, 3);
                gc.fillOval(vx + 66, vy + 35, 3, 3);
            }

            // Lane 6 (755) - Taxi
            if (vy == 755) {
                gc.setFill(Color.YELLOW);
                gc.fillRoundRect(vx, vy + 5, 40, 30, 5, 5);
                gc.setFill(Color.BLACK);
                gc.fillRect(vx + 10, vy, 20, 5);
                gc.setFill(Color.rgb(100, 149, 237, 0.8));
                gc.fillRect(vx + 5, vy + 8, 30, 15);
                gc.setFill(Color.BLACK);
                gc.fillOval(vx + 5, vy + 32, 8, 8);
                gc.fillOval(vx + 27, vy + 32, 8, 8);
                gc.setFill(Color.GRAY);
                gc.fillOval(vx + 7, vy + 34, 4, 4);
                gc.fillOval(vx + 29, vy + 34, 4, 4);
            }
        }
    }

    // 4. Draw platforms
    private void paintPlatforms(GraphicsContext gc) {
        for (MovingObject p : game.getPlatforms()) {
            double x = p.getX();
            double y = p.getY();

            // Log (original style with basic texture)
            if (p.isRight() == true) {
                gc.setFill(Color.rgb(139, 90, 43));
                gc.fillRect(x, y, 150, 40);

                // Draw log texture (basic rings)
                gc.setStroke(Color.rgb(101, 67, 33));
                gc.setLineWidth(2);
                int ringSpacing = 30;
                int firstRingX = 10;
                int lastRingX = 140;

                for (int i = firstRingX; i <= lastRingX; i += ringSpacing) {
                    gc.strokeOval(x + i - 5, y + 2, 10, 40 - 4);
                }
                // Log highlight (basic top edge)
                gc.setFill(Color.rgb(160, 110, 60));
                gc.fillRect(x, y, 150, 4);
            }

            // Turtles
            if (p.isRight() == false) {
                for (int i = 0; i < 6; i++) {
                    double turtleX = x + i * 35;

                    gc.setFill(Color.rgb(90, 42, 42));
                    gc.fillRect(turtleX + 6, y + 25, 6, 8);
                    gc.fillRect(turtleX + 20, y + 25, 6, 8);
                    gc.fillRect(turtleX + 6, y, 6, 8);
                    gc.fillRect(turtleX + 20, y, 6, 8);

                    gc.setFill(Color.rgb(34, 139, 34));
                    gc.fillOval(turtleX, y + 4, 32, 24);

                    gc.setStroke(Color.rgb(20, 100, 20));
                    gc.setLineWidth(2);
                    gc.strokeOval(turtleX + 4, y + 8, 24, 16);
                    gc.strokeLine(turtleX + 16, y + 8, turtleX + 16, y + 24);
                    gc.strokeLine(turtleX + 8, y + 16, turtleX + 24, y + 16);

                    gc.setFill(Color.rgb(50, 150, 50));
                    gc.fillOval(turtleX - 4.5, y + 9, 8, 8);
                }
            }
        }
    }

    // 5. Draw gold coin
    private void paintGoldCoin(GraphicsContext gc) {
        GoldCoin goldCoin = game.getGoldCoin();
        int goldX = (int) goldCoin.getX();
        int goldY = (int) goldCoin.getY();
        int goldSize = 30;

        gc.setFill(Color.rgb(180, 140, 0, 0.4));
        gc.fillOval(goldX + 2, goldY + 2, goldSize, goldSize);

        Stop[] stops = new Stop[]{
                new Stop(0, Color.rgb(255, 235, 59)),
                new Stop(0.7, Color.rgb(255, 193, 7)),
                new Stop(1, Color.rgb(218, 165, 32))
        };
        RadialGradient gradient = new RadialGradient(
                0, 0,
                goldX + goldSize / 2 - 3, goldY + goldSize / 2 - 3,
                goldSize / 2,
                false,
                CycleMethod.NO_CYCLE,
                stops
        );
        gc.setFill(gradient);
        gc.fillOval(goldX, goldY, goldSize, goldSize);

        gc.setStroke(Color.rgb(184, 134, 11));
        gc.setLineWidth(1.5);
        gc.strokeOval(goldX, goldY, goldSize, goldSize);

        gc.setFill(Color.rgb(255, 255, 255, 0.8));
        gc.fillOval(goldX + goldSize / 4, goldY + goldSize / 4, goldSize / 5, goldSize / 5);
    }

    // 6. Draw home slots
    private void paintHomes(GraphicsContext gc) {
        Frog f = game.getFrog();
        double size = f.getHitBox().getWidth();

        for (Home h : game.getHomes()) {
            double homeX = h.getHitBox().getMinX();
            double homeY = h.getHitBox().getMinY();
            double homeWidth = h.getHitBox().getWidth();
            double homeHeight = h.getHitBox().getHeight();

            // Home
            gc.setFill(Color.BLACK);
            gc.fillRect(homeX, homeY, homeWidth, homeHeight);

            // Smiling frog in home
            if (h.isFilled()) {
                // Calculate center coordinates
                double centerX = homeX + homeWidth/2 - size/2;
                double centerY = homeY + homeHeight/2 - size/2 - 5;
                // Draw smiling frog
                paintSmilingFrogInHome(gc, centerX, centerY, size);
            }
        }
    }

    // 6.1 Draw smiling frog in home
    private void paintSmilingFrogInHome(GraphicsContext gc, double x, double y, double size) {
        // Frog body (same as player frog)
        gc.setFill(Color.rgb(50, 205, 50));
        gc.fillOval(x + 4, y + 8, size - 8, size - 4);
        gc.fillOval(x + 8, y + 4, size - 16, size / 2);

        // Frog eyes
        gc.setFill(Color.WHITE);
        gc.fillOval(x + 10, y + 8, 6, 6);
        gc.fillOval(x + size - 16, y + 8, 6, 6);
        gc.setFill(Color.BLACK);
        gc.fillOval(x + 12, y + 10, 3, 3);
        gc.fillOval(x + size - 14, y + 10, 3, 3);
        gc.setFill(Color.WHITE);
        gc.fillOval(x + 13, y + 9, 1, 1);
        gc.fillOval(x + size - 13, y + 9, 1, 1);

        // RETAINED: Frog smile
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.5);
        gc.strokeArc(x + size/2 - 6, y + 18, 12, 8, 0, -180, javafx.scene.shape.ArcType.OPEN);

        // Frog legs
        gc.setFill(Color.rgb(50, 205, 50));
        gc.fillRoundRect(x - 4, y + 15, 10, 6, 3, 3);
        gc.fillRoundRect(x - 4, y + 8, 6, 12, 3, 3);
        gc.fillRoundRect(x + size - 6, y + 15, 10, 6, 3, 3);
        gc.fillRoundRect(x + size - 1.5, y + 7, 6, 12, 3, 3);

        gc.fillRoundRect(x - 4, y + 25, 12, 6, 3, 3);
        gc.fillRoundRect(x - 4, y + 25, 6, 12, 3, 3);
        gc.fillRoundRect(x + size - 7.5, y + 25, 12, 6, 3, 3);
        gc.fillRoundRect(x + size - 0.5, y + 25, 6, 12, 3, 3);

        // Frog cheek blushes
        gc.setFill(Color.rgb(255, 105, 180, 0.7));
        gc.fillOval(x + 5, y + 15, 4, 4);
        gc.fillOval(x + size - 9, y + 15, 4, 4);
    }

    // 7. Draw player-controlled frog
    private void paintFrog(GraphicsContext gc) {
        Frog f = game.getFrog();
        double x = f.getX();
        double y = f.getY();
        double size = f.getHitBox().getWidth();

        gc.setFill(Color.rgb(50, 205, 50));
        gc.fillOval(x + 4, y + 8, size - 8, size - 4);
        gc.fillOval(x + 8, y + 4, size - 16, size / 2);

        gc.setFill(Color.WHITE);
        gc.fillOval(x + 10, y + 8, 6, 6);
        gc.fillOval(x + size - 16, y + 8, 6, 6);
        gc.setFill(Color.BLACK);
        gc.fillOval(x + 12, y + 10, 3, 3);
        gc.fillOval(x + size - 14, y + 10, 3, 3);
        gc.setFill(Color.WHITE);
        gc.fillOval(x + 13, y + 9, 1, 1);
        gc.fillOval(x + size - 13, y + 9, 1, 1);

        gc.setFill(Color.rgb(50, 205, 50));
        gc.fillRoundRect(x - 4, y + 15, 10, 6, 3, 3);
        gc.fillRoundRect(x - 4, y + 8, 6, 12, 3, 3);
        gc.fillRoundRect(x + size - 6, y + 15, 10, 6, 3, 3);
        gc.fillRoundRect(x + size - 1.5, y + 7, 6, 12, 3, 3);

        gc.fillRoundRect(x - 4, y + 25, 12, 6, 3, 3);
        gc.fillRoundRect(x - 4, y + 25, 6, 12, 3, 3);
        gc.fillRoundRect(x + size - 7.5, y + 25, 12, 6, 3, 3);
        gc.fillRoundRect(x + size - 0.5, y + 25, 6, 12, 3, 3);

        gc.setFill(Color.rgb(255, 105, 180, 0.7));
        gc.fillOval(x + 5, y + 15, 4, 4);
        gc.fillOval(x + size - 9, y + 15, 4, 4);
    }

    // 8. Draw pause/game over text prompts
    private void paintPauseAndGameOver(GraphicsContext gc) {
        if (game.isPaused()&&!game.isLevelCompletionShowing()) {
            gc.setFill(Color.rgb(0, 0, 0, 0.7));
            gc.fillRoundRect(FroggerGame.SCREEN_WIDTH/2 - 300, FroggerGame.SCREEN_HEIGHT/2 - 100,
                    600, 200, 20, 20);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);
            gc.setFont(new Font("Arial", 50));

            if (game.isGameOver()) {
                gc.setFill(Color.RED);
                gc.fillText("Game is over", FroggerGame.SCREEN_WIDTH / 2, FroggerGame.SCREEN_HEIGHT / 2 - 50);
                gc.setFont(new Font("Arial", 30));
                gc.fillText("Final Score: " + game.getPlayerScore(), FroggerGame.SCREEN_WIDTH / 2, FroggerGame.SCREEN_HEIGHT / 2 + 10);
            }

            if (!game.isLevelCompletionShowing()) {
                gc.setFill(Color.RED);
                gc.fillText("Press 'p' to continue", FroggerGame.SCREEN_WIDTH / 2,
                        game.isGameOver() ? FroggerGame.SCREEN_HEIGHT / 2 + 50 : FroggerGame.SCREEN_HEIGHT / 2);
            }
        }
    }
}
