import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Map;

public class InventoryScreen {
    private GamePanel gamePanel;
    private GameData gameData;
    
    public InventoryScreen(GamePanel gamePanel, GameData gameData) {
        this.gamePanel = gamePanel;
        this.gameData = gameData;
    }
    
    // oly when necessary
    public void refresh() {
    }

    
    public void render(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        g.setColor(new Color(30, 30, 30, 240));
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
        
        BufferedImage barrelImage = ResourceManager.getImage("barrel");
        if (barrelImage != null) {
            int barrelWidth = GamePanel.WIDTH + 30;
            int barrelHeight = GamePanel.HEIGHT + 30;
            int barrelX = -15;
            int barrelY = -30;
            g.drawImage(barrelImage, barrelX, barrelY, barrelWidth, barrelHeight, null);
        } else {
            // fallback
            g.setColor(new Color(139, 69, 19));
            g.fillRoundRect(30, 60, GamePanel.WIDTH - 60, GamePanel.HEIGHT - 120, 20, 20);
            g.setColor(new Color(101, 67, 33));
            g.setStroke(new BasicStroke(5));
            g.drawRoundRect(30, 60, GamePanel.WIDTH - 60, GamePanel.HEIGHT - 120, 20, 20);
        }
        
        // title
        g.setColor(new Color(255, 215, 0));
        g.setFont(ResourceManager.getPixelFont(24f));
        String title = "INVENTÁRIO";
        FontMetrics fm = g.getFontMetrics();
        int titleX = (GamePanel.WIDTH - fm.stringWidth(title)) / 2;
        
        // shadow
        g.setColor(new Color(0, 0, 0, 150));
        g.drawString(title, titleX + 2, 42);
        g.setColor(new Color(255, 215, 0));
        g.drawString(title, titleX, 40);
        
        // grid
        int gridStartX = 55;
        int gridStartY = 230;
        int slotSize = 80;
        int spacing = 40;
        int columns = 3;
        
        Map<Fish, Integer> inventory = gameData.getInventory();
        
        for (int i = 0; i < Fish.ALL_FISH.length; i++) {
            Fish fish = Fish.ALL_FISH[i];
            int col = i % columns;
            int row = i / columns;
            
            int slotX = gridStartX + col * (slotSize + spacing);
            int slotY = gridStartY + row * (slotSize + spacing);
            
            boolean caught = inventory.containsKey(fish) && inventory.get(fish) > 0;
            
            // Slot
            if (caught) {
                g.setColor(new Color(60, 179, 113, 200));
            } else {
                g.setColor(new Color(50, 50, 50, 200));
            }
            
            g.fillRoundRect(slotX, slotY, slotSize, slotSize, 10, 10);
            
            // Border
            g.setColor(caught ? new Color(144, 238, 144) : new Color(80, 80, 80));
            g.setStroke(new BasicStroke(3));
            g.drawRoundRect(slotX, slotY, slotSize, slotSize, 10, 10);
            
            if (caught) {
                // fish sprite
                String iconName = "icon_" + fish.getImageName();
                BufferedImage fishIcon = ResourceManager.getImage(iconName);
                
                if (fishIcon != null) {
                    g.drawImage(fishIcon, slotX + 8, slotY + 8, 64, 64, null);
                } else {
                    // fallback
                    drawFishIconFallback(g, slotX + slotSize/2, slotY + slotSize/2, fish);
                }
                
                g.setColor(Color.WHITE);
                g.setFont(ResourceManager.getPixelFont(10f));
                String count = "x" + inventory.get(fish);
                fm = g.getFontMetrics();
                g.drawString(count, slotX + slotSize - fm.stringWidth(count) - 5, slotY + slotSize - 5);
                
            } else {
                // blocked fish
                g.setColor(new Color(100, 100, 100));
                g.setFont(ResourceManager.getPixelFont(40f));
                String question = "?";
                fm = g.getFontMetrics();
                int qX = slotX + (slotSize - fm.stringWidth(question)) / 2;
                int qY = slotY + ((slotSize - fm.getHeight()) / 2) + fm.getAscent();
                g.drawString(question, qX, qY);
            }
            
            // fish name
            g.setColor(Color.WHITE);
            g.setFont(ResourceManager.getPixelFont(10f));
            String fishName = caught ? fish.getName() : "???";
            fm = g.getFontMetrics();
            int nameX = slotX + (slotSize - fm.stringWidth(fishName)) / 2;
            
            // shadow
            g.setColor(Color.BLACK);
            g.drawString(fishName, nameX + 1, slotY + slotSize + 16);
            g.setColor(Color.WHITE);
            g.drawString(fishName, nameX, slotY + slotSize + 15);
            
            // difficulty
            if (caught) {
                g.setColor(fish.getDifficulty().getColor());
                g.setFont(ResourceManager.getPixelFont(8f));
                String diff = fish.getDifficulty().getLabel();
                fm = g.getFontMetrics();
                int diffX = slotX + (slotSize - fm.stringWidth(diff)) / 2;
                g.drawString(diff, diffX, slotY + slotSize + 28);
            }
        }
        
        // stats
        int statsY = 480;
        
        g.setColor(Color.WHITE);
        g.setFont(ResourceManager.getPixelFont(12f));
        int caughtCount = gameData.getCaughtFishCount();
        int totalCount = Fish.ALL_FISH.length;
        String stats = String.format("Progresso: %d/%d (%.0f%%)", 
                                    caughtCount, totalCount, (caughtCount * 100.0 / totalCount));
        fm = g.getFontMetrics();
        int statsX = (GamePanel.WIDTH - fm.stringWidth(stats)) / 2;
        
        // shadow
        g.setColor(Color.BLACK);
        g.drawString(stats, statsX + 1, statsY + 1);
        g.setColor(Color.WHITE);
        g.drawString(stats, statsX, statsY);
        
        // instruction text
        g.setFont(ResourceManager.getPixelFont(11f));
        String instructions = "Pressione ESC ou I para voltar";
        fm = g.getFontMetrics();
        int instX = (GamePanel.WIDTH - fm.stringWidth(instructions)) / 2;
        
        g.setColor(Color.BLACK);
        g.drawString(instructions, instX + 1, GamePanel.HEIGHT - 51);
        g.setColor(Color.WHITE);
        g.drawString(instructions, instX, GamePanel.HEIGHT - 50);
    }
    
    private void drawFishIconFallback(Graphics2D g, int centerX, int centerY, Fish fish) {
        int scale = 2;
        g.setColor(fish.getDifficulty().getColor());
        
        // body
        g.fillOval(centerX - 12*scale, centerY - 7*scale, 24*scale, 14*scale);
        
        // tail
        int[] tailX = {centerX - 12*scale, centerX - 18*scale, centerX - 12*scale};
        int[] tailY = {centerY - 4*scale, centerY, centerY + 4*scale};
        g.fillPolygon(tailX, tailY, 3);
        
        // eye
        g.setColor(Color.WHITE);
        g.fillOval(centerX + 4*scale, centerY - 3*scale, 6*scale, 6*scale);
        g.setColor(Color.BLACK);
        g.fillOval(centerX + 5*scale, centerY - 2*scale, 4*scale, 4*scale);
    }
    
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE || e.getKeyCode() == KeyEvent.VK_I) {
            gamePanel.backToMenu();
        }
    }
}