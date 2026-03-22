import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Random;

public class FishingScreen {
    private enum FishingState {
        IDLE,              // fisherman standing
        CASTING,           // cast the fishing rod
        WAITING_BITE,      // wait bite
        BITE_ALERT,        // wait reaction
        CATCHING,          // catching minigame
        REELING,           // reeling back the rod
        SHOWING_FISH,      // show fish
        FAILED             // wait replay
    }
    
    private FishingState currentState;
    private FishingState previousState; // transitions
    
    // medidor config
    private static final int METER_X = 260;
    private static final int METER_Y = 140;
    private static final int METER_WIDTH = 40;
    private static final int METER_HEIGHT = 300;
    
    // bar config
    private double barPosition;
    private double barVelocity;
    private int barHeight;
    private static final double BAR_GRAVITY = 0.3;
    private static final double BAR_BOOST = -5.0;
    private static final double MAX_BAR_VELOCITY = 8.0;
    private boolean keyPressed = false;
    
    // fish config
    private double fishPosition;
    private double fishVelocity;
    private Fish currentFish;
    private Random random;
    private int fishChangeCounter;
    
    // progress
    private double progress;
    private static final double PROGRESS_GAIN = 1.2;
    private static final double PROGRESS_LOSS = 0.8;
    
    // timing
    private int waitingTimer;
    private int biteTimer;
    private static final int MIN_WAIT_TIME = 60;
    private static final int MAX_WAIT_TIME = 180;
    private static final int BITE_WINDOW = 40;
    
    // visual effects
    private int successFlashCounter = 0;
    private int biteFlashCounter = 0;
    private boolean showExclamation = false;
    
    // animations
    private Animation currentAnimation;
    private int feedbackTimer;
    private static final int FEEDBACK_DURATION = 120; // 2 sec
    private boolean wasSuccessful; 
    
    // buttons
    private Rectangle backButton;
    private Rectangle inventoryButton;
    private GamePanel gamePanel;
    
    // game state
    private boolean fishCaught = false;
    
    public FishingScreen(Fish fish, GamePanel gamePanel) {
        this.gamePanel = gamePanel;
        this.random = new Random();
        
        if (fish == null) {
            this.currentFish = Fish.ALL_FISH[random.nextInt(Fish.ALL_FISH.length)];
        } else {
            this.currentFish = fish;
        }
        
        this.barHeight = currentFish.getBarSize();
        
        // idle
        currentState = FishingState.IDLE;
        previousState = FishingState.IDLE;
        startAnimation("fisherman_idle");
        
        // buttons
        backButton = new Rectangle(20, 520, 120, 40);
        inventoryButton = new Rectangle(GamePanel.WIDTH - 150, 520, 130, 40);
        
        progress = 50;
        feedbackTimer = 0;
        wasSuccessful = false;
    }
    
    private void startAnimation(String animationName) {
        Animation newAnimation = ResourceManager.getAnimation(animationName);
        if (newAnimation != null) {
            currentAnimation = newAnimation;
            currentAnimation.reset();
            currentAnimation.play();
        } else {
            System.out.println("Animação não encontrada: " + animationName);
        }
    }
    
    public void update() {
        // Atualizar animação atual
        if (currentAnimation != null) {
            currentAnimation.update();
        }
        
        switch (currentState) {
            case IDLE:
                break;
                
            case CASTING:
                if (currentAnimation != null && currentAnimation.isFinished()) {
                    currentState = FishingState.WAITING_BITE;
                    waitingTimer = MIN_WAIT_TIME + random.nextInt(MAX_WAIT_TIME - MIN_WAIT_TIME);
                    startAnimation("fisherman_waiting");
                }
                break;
                
            case WAITING_BITE:
                waitingTimer--;
                if (waitingTimer <= 0) {
                    currentState = FishingState.BITE_ALERT;
                    biteTimer = BITE_WINDOW;
                    showExclamation = true;
                    SoundManager.playSound("catch"); // Som de alerta
                }
                break;
                
            case BITE_ALERT:
                biteFlashCounter = (biteFlashCounter + 1) % 10;
                biteTimer--;
                
                if (biteTimer <= 0) {
                    currentState = FishingState.REELING;
                    wasSuccessful = false;
                    startAnimation("fisherman_reel");
                    SoundManager.playSound("fail");
                    showExclamation = false;
                }
                break;
                
            case CATCHING:
                updateCatchingMinigame();
                break;
                
            case REELING:
                if (currentAnimation != null && currentAnimation.isFinished()) {
                    if (wasSuccessful) {
                        currentState = FishingState.SHOWING_FISH;
                        feedbackTimer = FEEDBACK_DURATION;
                        startAnimation("fisherman_show");
                        fishCaught = true; 
                    } else {
                        currentState = FishingState.FAILED;
                        feedbackTimer = FEEDBACK_DURATION;
                        startAnimation("fisherman_idle"); 
                    }
                }
                break;
                
            case SHOWING_FISH:
                feedbackTimer--;
                if (feedbackTimer <= 0) {
                    resetForNewFishing();
                }
                break;
                
            case FAILED:
                feedbackTimer--;
                if (feedbackTimer <= 0) {
                    resetForNewFishing();
                }
                break;
        }
        
        // save previous state
        previousState = currentState;
    }
    
    private void resetForNewFishing() {
        // random fish
        currentFish = Fish.ALL_FISH[random.nextInt(Fish.ALL_FISH.length)];
        barHeight = currentFish.getBarSize();
        
        // reset to idle
        currentState = FishingState.IDLE;
        startAnimation("fisherman_idle");
        
        showExclamation = false;
        wasSuccessful = false;
        fishCaught = false;
        progress = 50;
    }
    
    private void updateCatchingMinigame() {
        if (keyPressed) {
            barVelocity = BAR_BOOST;
        } else {
            barVelocity += BAR_GRAVITY;
        }
        
        if (barVelocity > MAX_BAR_VELOCITY) barVelocity = MAX_BAR_VELOCITY;
        if (barVelocity < -MAX_BAR_VELOCITY) barVelocity = -MAX_BAR_VELOCITY;
        
        barPosition += barVelocity;
        
        if (barPosition < 0) {
            barPosition = 0;
            barVelocity = 0;
        }
        if (barPosition + barHeight > METER_HEIGHT) {
            barPosition = METER_HEIGHT - barHeight;
            barVelocity = 0;
        }
        
        fishChangeCounter++;
        if (fishChangeCounter > 30) {
            if (random.nextDouble() < currentFish.getAgility()) {
                fishVelocity = (random.nextBoolean() ? 1 : -1) * 
                               (currentFish.getSpeed() + random.nextDouble() * 1.5);
                fishChangeCounter = 0;
            }
        }
        
        fishPosition += fishVelocity;
        
        if (fishPosition < 0) {
            fishPosition = 0;
            fishVelocity = Math.abs(fishVelocity);
        }
        if (fishPosition > METER_HEIGHT - 20) {
            fishPosition = METER_HEIGHT - 20;
            fishVelocity = -Math.abs(fishVelocity);
        }
        
        boolean fishInBar = fishPosition + 10 >= barPosition && 
                        fishPosition + 10 <= barPosition + barHeight;
        
        if (fishInBar) {
            progress += PROGRESS_GAIN;
            successFlashCounter = 5;
        } else {
            progress -= PROGRESS_LOSS;
            if (successFlashCounter > 0) successFlashCounter--;
        }
        
        if (progress > 100) {
            progress = 100;
            wasSuccessful = true;
            currentState = FishingState.REELING;
            startAnimation("fisherman_reel");
            SoundManager.playSound("catch");
        }
        if (progress < 0) {
            progress = 0;
            wasSuccessful = false;
            currentState = FishingState.REELING;
            startAnimation("fisherman_reel");
            SoundManager.playSound("fail");
        }
    }
    
    public void render(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        // sky
        GradientPaint skyGradient = new GradientPaint(
            0, 0, new Color(135, 206, 250),
            0, 250, new Color(176, 224, 230)
        );
        g.setPaint(skyGradient);
        g.fillRect(0, 0, GamePanel.WIDTH, 250);
        
        // grass
        g.setColor(new Color(34, 139, 34));
        g.fillRect(0, 250, GamePanel.WIDTH, 150);
        
        // sea
        BufferedImage seaImage = ResourceManager.getImage("sea");
        if (seaImage != null) {
            g.drawImage(seaImage, 0, 350, GamePanel.WIDTH, GamePanel.HEIGHT - 350, null);
        } else {
            // fallback: gradiente de água
            GradientPaint waterGradient = new GradientPaint(
                0, 350, new Color(70, 130, 180),
                0, GamePanel.HEIGHT, new Color(25, 25, 112)
            );
            g.setPaint(waterGradient);
            g.fillRect(0, 350, GamePanel.WIDTH, GamePanel.HEIGHT - 350);
        }
        
        drawFisherman(g);
        
        if (currentState == FishingState.CATCHING) {
            drawCatchingMinigame(g);
        }
        
        drawFeedback(g);
        
        drawStateMessages(g);
        
        drawButtons(g);
    }
    
    private void drawFisherman(Graphics2D g) {
        if (currentAnimation != null) {
            BufferedImage frame = currentAnimation.getCurrentFrame();
            if (frame != null) {
                int x = 20;
                int y = 100;
                g.drawImage(frame, x, y, 350, 350, null);
            }
        }
    }
    
    private void drawCatchingMinigame(Graphics2D g) {
        // meter panel
        g.setColor(new Color(139, 69, 19));
        g.fillRoundRect(METER_X - 10, METER_Y - 10, METER_WIDTH + 20, METER_HEIGHT + 20, 10, 10);
        
        // meter bckg
        g.setColor(new Color(30, 60, 114));
        g.fillRect(METER_X, METER_Y, METER_WIDTH, METER_HEIGHT);
        
        // player bar
        if (successFlashCounter > 0) {
            g.setColor(new Color(144, 238, 144));
        } else {
            g.setColor(new Color(34, 139, 34));
        }
        g.fillRect(METER_X, METER_Y + (int)barPosition, METER_WIDTH, barHeight);
        
        // border
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRect(METER_X, METER_Y + (int)barPosition, METER_WIDTH, barHeight);
        
        // fish
        drawFish(g, METER_X + METER_WIDTH/2, METER_Y + (int)fishPosition + 10);
        
        // meter border
        g.setColor(new Color(101, 67, 33));
        g.setStroke(new BasicStroke(3));
        g.drawRect(METER_X, METER_Y, METER_WIDTH, METER_HEIGHT);
        
        
        drawProgressBar(g);
        
        // fish name
        g.setColor(Color.WHITE);
        g.setFont(ResourceManager.getPixelFont(18f));
        String fishName = currentFish.getName();
        FontMetrics fm = g.getFontMetrics();
        g.drawString(fishName, METER_X + (METER_WIDTH - fm.stringWidth(fishName))/2, METER_Y - 20);
    }
    
    private void drawFish(Graphics2D g, int x, int y) {
        String fishImageName = "fish_" + currentFish.getImageName();
        BufferedImage fishImage = ResourceManager.getImage(fishImageName);
        
        if (fishImage != null) {
            g.drawImage(fishImage, x - 16, y - 16, 32, 32, null);
        } else {
            // fallback
            g.setColor(currentFish.getDifficulty().getColor());
            g.fillOval(x - 8, y - 5, 16, 10);
        }
    }
    
    private void drawProgressBar(Graphics2D g) {
        int barX = METER_X + METER_WIDTH + 20;
        int barY = METER_Y;
        int barWidth = METER_WIDTH + 10;
        int barHeight = METER_HEIGHT;
        
        g.setColor(new Color(50, 50, 50));
        g.fillRect(barX, barY, barWidth, barHeight);
        
        int progressHeight = (int)((progress / 100.0) * barHeight);
        
        Color progressColor;
        if (progress < 33) {
            progressColor = new Color(220, 20, 60);
        } else if (progress < 66) {
            progressColor = new Color(255, 165, 0);
        } else {
            progressColor = new Color(50, 205, 50);
        }
        
        g.setColor(progressColor);
        g.fillRect(barX, barY + barHeight - progressHeight, barWidth, progressHeight);
        
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3));
        g.drawRect(barX, barY, barWidth, barHeight);
        
        // text
        g.setFont(ResourceManager.getPixelFont(14f));
        String progressText = String.format("%.0f%%", progress);
        FontMetrics fm = g.getFontMetrics();
        
        g.rotate(Math.toRadians(-90), barX + barWidth/2, barY + barHeight/2);
        g.setColor(Color.BLACK);
        g.drawString(progressText, barX + barWidth/2 - fm.stringWidth(progressText)/2 + 1, 
                    barY + barHeight/2 + fm.getHeight()/2 - 2 + 1);
        g.setColor(Color.WHITE);
        g.drawString(progressText, barX + barWidth/2 - fm.stringWidth(progressText)/2, 
                    barY + barHeight/2 + fm.getHeight()/2 - 2);
        g.rotate(Math.toRadians(90), barX + barWidth/2, barY + barHeight/2);
    }
    
    private void drawFeedback(Graphics2D g) {
        if (currentState == FishingState.SHOWING_FISH) {
            g.setFont(ResourceManager.getPixelFont(16f));
            g.setColor(new Color(50, 205, 50));
            String text = "CAPTURADO!";
            g.drawString(text, 155, 125);
            
            String fishImageName = "fish_" + currentFish.getImageName();
            BufferedImage fishImage = ResourceManager.getImage(fishImageName);
            if (fishImage != null) {
                g.drawImage(fishImage, 155, 130, 80, 80, null);
            }
            
        } else if (currentState == FishingState.FAILED) {
            g.setFont(ResourceManager.getPixelFont(16f));
            g.setColor(Color.RED);
            String text = "PERDEU!";
            g.drawString(text, 155, 125);
        }
        
        if (showExclamation && biteFlashCounter < 5 && currentState == FishingState.BITE_ALERT) {
            g.setColor(Color.YELLOW);
            g.setFont(ResourceManager.getPixelFont(40f));
            g.drawString("!", 180, 150);
        }
    }
    
    private void drawStateMessages(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(ResourceManager.getPixelFont(14f));
        FontMetrics fm = g.getFontMetrics();
        String message = "";
        
        switch (currentState) {
            case IDLE:
                message = "Pressione ESPAÇO para lançar!";
                break;
            case CASTING:
                message = "Lançando vara...";
                break;
            case WAITING_BITE:
                message = "Aguardando o peixe...";
                break;
            case BITE_ALERT:
                if (biteFlashCounter < 5) {
                    g.setColor(Color.YELLOW);
                    message = "PRESSIONE ESPAÇO AGORA!";
                }
                break;
            case CATCHING:
                message = "Segure ESPAÇO!";
                break;
            case REELING:
                message = "Puxando vara...";
                break;
        }
        
        if (!message.isEmpty()) {
            int x = (GamePanel.WIDTH - fm.stringWidth(message)) / 2;
            g.setColor(Color.BLACK);
            g.drawString(message, x + 2, 32);
            g.setColor(Color.WHITE);
            if (currentState == FishingState.BITE_ALERT && biteFlashCounter < 5) {
                g.setColor(Color.YELLOW);
            }
            g.drawString(message, x, 30);
        }
    }
    
    private void drawButtons(Graphics2D g) {
        // back button
        g.setColor(new Color(220, 20, 60));
        g.fillRoundRect(backButton.x, backButton.y, backButton.width, backButton.height, 10, 10);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(backButton.x, backButton.y, backButton.width, backButton.height, 10, 10);
        
        g.setFont(ResourceManager.getPixelFont(14f));
        String text = "VOLTAR";
        FontMetrics fm = g.getFontMetrics();
        int textX = backButton.x + (backButton.width - fm.stringWidth(text)) / 2;
        int textY = backButton.y + ((backButton.height - fm.getHeight()) / 2) + fm.getAscent();
        g.drawString(text, textX, textY);
        
        // inventory button
        g.setColor(new Color(70, 130, 180));
        g.fillRoundRect(inventoryButton.x, inventoryButton.y, 
                    inventoryButton.width, inventoryButton.height, 10, 10);
        g.setColor(Color.WHITE);
        g.drawRoundRect(inventoryButton.x, inventoryButton.y, 
                    inventoryButton.width, inventoryButton.height, 10, 10);
        
        text = "INVENTÁRIO";
        fm = g.getFontMetrics();
        textX = inventoryButton.x + (inventoryButton.width - fm.stringWidth(text)) / 2;
        textY = inventoryButton.y + ((inventoryButton.height - fm.getHeight()) / 2) + fm.getAscent();
        g.drawString(text, textX, textY);
    }
    
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            switch (currentState) {
                case IDLE:
                    currentState = FishingState.CASTING;
                    startAnimation("fisherman_cast");
                    SoundManager.playSound("cast");
                    break;
                    
                case BITE_ALERT:
                    currentState = FishingState.CATCHING;
                    showExclamation = false;
                    startAnimation("fisherman_pulling");
                    
                    barPosition = METER_HEIGHT / 2.0;
                    fishPosition = barPosition + barHeight / 2.0 - 10;
                    barVelocity = 0;
                    fishVelocity = (random.nextBoolean() ? 1 : -1) * currentFish.getSpeed();
                    fishChangeCounter = 0;
                    progress = 50;
                    break;
                    
                case CATCHING:
                    keyPressed = true;
                    break;
            }
        }
        
        if (e.getKeyCode() == KeyEvent.VK_I) {
            gamePanel.showInventory();
        }
    }
    
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (currentState == FishingState.CATCHING) {
                keyPressed = false;
            }
        }
    }
    
    public void mouseClicked(int x, int y) {
        if (backButton.contains(x, y)) {
            gamePanel.backToMenu();
        } else if (inventoryButton.contains(x, y)) {
            gamePanel.showInventory();
        }
    }
    
    public boolean isGameWon() {
        return fishCaught && currentState == FishingState.SHOWING_FISH;
    }
    
    public boolean isGameLost() {
        return false; 
    }
    
    public Fish getCurrentFish() {
        return currentFish;
    }
}