import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;


public class MenuScreen {
    private GamePanel gamePanel;
    private ArrayList<Button> buttons;
    
    // button class
    private class Button {
        Rectangle bounds;
        String text;
        Color color;
        Runnable action;
        
        Button(int x, int y, int width, int height, String text, Color color, Runnable action) {
            this.bounds = new Rectangle(x, y, width, height);
            this.text = text;
            this.color = color;
            this.action = action;
        }
        
        void render(Graphics2D g) {
            // shadow
            g.setColor(new Color(0, 0, 0, 100));
            g.fillRoundRect(bounds.x + 4, bounds.y + 4, bounds.width, bounds.height, 15, 15);
            
            // button
            g.setColor(color);
            g.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 15, 15);
            
            // border
            g.setColor(color.darker());
            g.setStroke(new BasicStroke(3));
            g.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 15, 15);
            
            // text
            g.setColor(Color.WHITE);
            g.setFont(ResourceManager.getDefaultFont(16f));
            FontMetrics fm = g.getFontMetrics();
            int textX = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
            int textY = bounds.y + ((bounds.height - fm.getHeight()) / 2) + fm.getAscent();
            
            // text shadow
            g.setColor(Color.BLACK);
            g.drawString(text, textX + 2, textY + 2);
            g.setColor(Color.WHITE);
            g.drawString(text, textX, textY);
        }
        
        boolean contains(int x, int y) {
            return bounds.contains(x, y);
        }
    }
    
    public MenuScreen(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
        createButtons();
    }
    
    private void createButtons() {
        buttons = new ArrayList<>();
        
        int buttonWidth = 200;
        int buttonHeight = 50;
        int centerX = (GamePanel.WIDTH - buttonWidth) / 2;
        
        // play button
        buttons.add(new Button(
            centerX, 200, buttonWidth, buttonHeight,
            "JOGAR",
            new Color(60, 179, 113),
            () -> gamePanel.startFishing(null)
        ));
        
        // inventory button
        buttons.add(new Button(
            centerX, 270, buttonWidth, buttonHeight,
            "INVENTÁRIO",
            new Color(70, 130, 180),
            () -> gamePanel.showInventory()
        ));
        
        // load button
        buttons.add(new Button(
            centerX, 340, buttonWidth, buttonHeight,
            "CARREGAR",
            new Color(255, 140, 0),
            () -> {
                gamePanel.getGameData().loadGame();
                SoundManager.playSound("save");
            }
        ));
        
        // save button
        buttons.add(new Button(
            centerX, 410, buttonWidth, buttonHeight,
            "SALVAR",
            new Color(153, 50, 204),
            () -> {
                gamePanel.getGameData().saveGame();
                SoundManager.playSound("save");
            }
        ));
    }
    
    public void render(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        BufferedImage menuBackground = ResourceManager.getImage("menu_background");
        if (menuBackground != null) {
            g.drawImage(menuBackground, -45, -40, 495, 660, null);
        } else {
            // fallback
            GradientPaint skyGradient = new GradientPaint(
                0, 0, new Color(135, 206, 235),
                0, GamePanel.HEIGHT, new Color(70, 130, 180)
            );
            g.setPaint(skyGradient);
            g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
        }
        
        // title
        g.setColor(new Color(255, 215, 0));
        g.setFont(ResourceManager.getTitleFont(75f));
        String title = "PESCARIA";
        FontMetrics fm = g.getFontMetrics();
        int titleX = (GamePanel.WIDTH - fm.stringWidth(title)) / 2;
        
        // title shadow
        g.setColor(new Color(0, 0, 0, 150));
        g.drawString(title, titleX + 3, 103);
        
        g.setColor(new Color(255, 215, 0));
        g.drawString(title, titleX, 100);
        
        // subtitle
        g.setFont(ResourceManager.getDefaultFont(12f));
        g.setColor(new Color(255, 255, 255, 200));
        String subtitle = "Capture todos os peixes!";
        fm = g.getFontMetrics();
        int subtitleX = (GamePanel.WIDTH - fm.stringWidth(subtitle)) / 2;
        
        g.setColor(new Color(0, 0, 0, 100));
        g.drawString(subtitle, subtitleX + 1, 131);
        g.setColor(new Color(255, 255, 255, 200));
        g.drawString(subtitle, subtitleX, 130);
        
        // drawing buttons
        for (Button button : buttons) {
            button.render(g);
        }
        
        // progress
        int caughtFish = gamePanel.getGameData().getCaughtFishCount();
        int totalFish = Fish.ALL_FISH.length;
        
        g.setColor(Color.WHITE);
        g.setFont(ResourceManager.getDefaultFont(11f));
        String progressText = String.format("Peixes: %d/%d", caughtFish, totalFish);
        fm = g.getFontMetrics();
        int progressX = (GamePanel.WIDTH - fm.stringWidth(progressText)) / 2;
        
        g.setColor(Color.BLACK);
        g.drawString(progressText, progressX + 1, GamePanel.HEIGHT - 31);
        g.setColor(Color.WHITE);
        g.drawString(progressText, progressX, GamePanel.HEIGHT - 30);
    }
    
    public void mouseClicked(MouseEvent e) {
        int mouseX = e.getX();
        int mouseY = e.getY();
        
        for (Button button : buttons) {
            if (button.contains(mouseX, mouseY)) {
                SoundManager.playSound("click");
                button.action.run();
                break;
            }
        }
    }
    
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_I) {
            gamePanel.showInventory();
        } else if (e.getKeyCode() == KeyEvent.VK_S && e.isControlDown()) {
            gamePanel.getGameData().saveGame();
            SoundManager.playSound("save");
        } else if (e.getKeyCode() == KeyEvent.VK_L && e.isControlDown()) {
            gamePanel.getGameData().loadGame();
            SoundManager.playSound("save");
        }
    }
}