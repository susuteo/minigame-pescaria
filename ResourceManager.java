import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

// visual resources manager
public class ResourceManager {
    private static Map<String, BufferedImage> images = new HashMap<>();
    private static Map<String, Animation> animations = new HashMap<>();
    private static Font titleFont;      
    private static Font defaultFont;  
    
    static {
        loadFonts();
        loadStaticImages();
        loadAnimations();
        loadFishSprites();
    }
    
    
    private static void loadFonts() {
        try {
            File fontFile = new File("fonts/Titulo.ttf");
            if (fontFile.exists()) {
                titleFont = Font.createFont(Font.TRUETYPE_FONT, fontFile);
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                ge.registerFont(titleFont);
            } else {
                System.out.println("Fonte Titulo não encontrada. Usando fonte padrao.");
                titleFont = new Font("Monospaced", Font.BOLD, 12);
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar titulo: " + e.getMessage());
            titleFont = new Font("Monospaced", Font.BOLD, 12);
        }
        
        defaultFont = new Font("Monospaced", Font.PLAIN, 12);
    }
    

    private static void loadStaticImages() {
        // fishing screen
        loadImage("sea", "sprites/sea.png");
        
        // inventory screen
        loadImage("barrel", "sprites/barrel.png");
        
        // menu screen
        loadImage("menu_background", "sprites/menu_background.png");
    }

    private static void loadAnimations() {
        // fisherman animations
        loadAnimation("fisherman_idle", "sprites/fisherman/idle.gif");
        loadAnimation("fisherman_cast", "sprites/fisherman/cast.gif");
        loadAnimation("fisherman_waiting", "sprites/fisherman/waiting.gif");
        loadAnimation("fisherman_pulling", "sprites/fisherman/pulling.gif");
        loadAnimation("fisherman_reel", "sprites/fisherman/reel.gif");
        loadAnimation("fisherman_show", "sprites/fisherman/show.gif");
    }

    private static void loadFishSprites() {
        // bar fish
        loadImage("fish_peixe_dourado", "sprites/fish/peixe_dourado.png");
        loadImage("fish_anchova", "sprites/fish/anchova.png");
        loadImage("fish_peixe_anjo", "sprites/fish/peixe_anjo.png");
        loadImage("fish_nemo", "sprites/fish/nemo.png");
        loadImage("fish_dory", "sprites/fish/dory.png");
        loadImage("fish_peixe_bolha", "sprites/fish/peixe_bolha.png");
        
        // inventory fish
        loadImage("icon_peixe_dourado", "sprites/fish_icons/peixe_dourado_icon.png");
        loadImage("icon_anchova", "sprites/fish_icons/anchova_icon.png");
        loadImage("icon_peixe_anjo", "sprites/fish_icons/peixe_anjo_icon.png");
        loadImage("icon_nemo", "sprites/fish_icons/nemo_icon.png");
        loadImage("icon_dory", "sprites/fish_icons/dory_icon.png");
        loadImage("icon_peixe_bolha", "sprites/fish_icons/peixe_bolha_icon.png");
    }
    
    // load PNG
    private static void loadImage(String name, String filepath) {
        try {
            File imageFile = new File(filepath);
            if (imageFile.exists()) {
                BufferedImage image = ImageIO.read(imageFile);
                images.put(name, image);
            } else {
                System.out.println("Imagem não encontrada: " + filepath);
            }
        } catch (IOException e) {
            System.out.println("Erro ao carregar imagem " + name + ": " + e.getMessage());
        }
    }
    
    // load GIF
    private static void loadAnimation(String name, String filepath) {
        try {
            File gifFile = new File(filepath);
            if (gifFile.exists()) {
                Animation animation = new Animation(filepath);
                animations.put(name, animation);
            } else {
                System.out.println("Animação não encontrada: " + filepath);
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar animação " + name + ": " + e.getMessage());
        }
    }

    public static BufferedImage getImage(String name) {
        return images.get(name);
    }

    public static Animation getAnimation(String name) {
        return animations.get(name);
    }

    public static Font getTitleFont(float size) {
        return titleFont.deriveFont(size);
    }

    public static Font getDefaultFont(float size) {
        return defaultFont.deriveFont(size);
    }

    public static Font getPixelFont(float size) {
        return defaultFont.deriveFont(size);
    }

    public static boolean hasImage(String name) {
        return images.containsKey(name);
    }

    public static boolean hasAnimation(String name) {
        return animations.containsKey(name);
    }
}