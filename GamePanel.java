import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// panel cntrl
public class GamePanel extends JPanel implements Runnable, KeyListener, MouseListener {
    // dimentions
    public static final int WIDTH = 400;
    public static final int HEIGHT = 600;
    
    // state
    public enum GameState {
        MENU, FISHING, INVENTORY, GAME_OVER, VICTORY
    }
    
    private GameState currentState;
    private Thread gameThread;
    private boolean running;
    
    // components
    private MenuScreen menuScreen;
    private FishingScreen fishingScreen;
    private InventoryScreen inventoryScreen;
    private GameData gameData;
    
    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(135, 206, 235)); // Cor do céu
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        
        // load data
        gameData = new GameData();
        
        // load screens
        menuScreen = new MenuScreen(this);
        inventoryScreen = new InventoryScreen(this, gameData);
        
        currentState = GameState.MENU;
        
        // load threads
        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }
    
    @Override
    public void run() {
        long lastTime = System.nanoTime();
        double nsPerTick = 1000000000.0 / 60.0; // 60 FPS
        double delta = 0;
        
        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerTick;
            lastTime = now;
            
            while (delta >= 1) {
                update();
                delta--;
            }
            
            repaint();
            
            try {
                Thread.sleep(2);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void update() {
        switch (currentState) {
            case FISHING:
                if (fishingScreen != null) {
                    fishingScreen.update();
                    
                    if (fishingScreen.isGameWon()) {
                        gameData.addFish(fishingScreen.getCurrentFish());
                        
                        if (gameData.hasAllFish()) {
                            currentState = GameState.VICTORY;
                        }
                    }
                }
                break;
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        switch (currentState) {
            case MENU:
                menuScreen.render(g2d);
                break;
            case FISHING:
                if (fishingScreen != null) {
                    fishingScreen.render(g2d);
                }
                break;
            case INVENTORY:
                inventoryScreen.render(g2d);
                break;
            case GAME_OVER:
                renderGameOver(g2d);
                break;
            case VICTORY:
                renderVictory(g2d);
                break;
        }
    }
    
    private void renderGameOver(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        
        g.setColor(Color.RED);
        g.setFont(ResourceManager.getPixelFont(36f));
        String text = "PEIXE ESCAPOU!";
        FontMetrics fm = g.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(text)) / 2;
        g.drawString(text, x, HEIGHT / 2 - 50);
        
        g.setColor(Color.WHITE);
        g.setFont(ResourceManager.getPixelFont(16f));
        text = "Pressione ENTER para voltar";
        fm = g.getFontMetrics();
        x = (WIDTH - fm.stringWidth(text)) / 2;
        g.drawString(text, x, HEIGHT / 2 + 50);
    }
    
    private void renderVictory(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        g.setColor(new Color(255, 215, 0, 200));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        
        g.setColor(new Color(0, 100, 0));
        g.setFont(ResourceManager.getPixelFont(40f));
        String text = "PARABENS!";
        FontMetrics fm = g.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(text)) / 2;
        g.drawString(text, x, HEIGHT / 2 - 80);
        
        g.setFont(ResourceManager.getPixelFont(18f));
        text = "Todos os peixes!";
        fm = g.getFontMetrics();
        x = (WIDTH - fm.stringWidth(text)) / 2;
        g.drawString(text, x, HEIGHT / 2 - 20);
        
        g.setColor(Color.WHITE);
        g.setFont(ResourceManager.getPixelFont(16f));
        text = "Pressione ENTER";
        fm = g.getFontMetrics();
        x = (WIDTH - fm.stringWidth(text)) / 2;
        g.drawString(text, x, HEIGHT / 2 + 50);
    }
    
    public void startFishing(Fish fish) {
        fishingScreen = new FishingScreen(fish, this);
        currentState = GameState.FISHING;
        SoundManager.playSound("cast");
    }
    
    public void showInventory() {
        inventoryScreen.refresh();
        currentState = GameState.INVENTORY;
    }
    
    public void backToMenu() {
        currentState = GameState.MENU;
    }
    
    public GameData getGameData() {
        return gameData;
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        switch (currentState) {
            case MENU:
                menuScreen.keyPressed(e);
                break;
            case FISHING:
                if (fishingScreen != null) {
                    fishingScreen.keyPressed(e);
                }
                break;
            case INVENTORY:
                inventoryScreen.keyPressed(e);
                break;
            case GAME_OVER:
            case VICTORY:
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    currentState = GameState.MENU;
                }
                break;
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        if (currentState == GameState.FISHING && fishingScreen != null) {
            fishingScreen.keyReleased(e);
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void mouseClicked(MouseEvent e) {
        if (currentState == GameState.MENU) {
            menuScreen.mouseClicked(e);
        } else if (currentState == GameState.FISHING && fishingScreen != null) {
            fishingScreen.mouseClicked(e.getX(), e.getY());
        }
    }
    
    @Override
    public void mousePressed(MouseEvent e) {}
    
    @Override
    public void mouseReleased(MouseEvent e) {}
    
    @Override
    public void mouseEntered(MouseEvent e) {}
    
    @Override
    public void mouseExited(MouseEvent e) {}
}