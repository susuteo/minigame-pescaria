import java.awt.Color;

// fish attributes (difficulty, bahavior)
public class Fish {
    private String name;
    private Difficulty difficulty;
    private double speed; 
    private double agility; 
    private int barSize; // fisherman bar

    public enum Difficulty {
        EASY("Facil", new Color(144, 238, 144)),
        MEDIUM("Medio", new Color(255, 215, 0)),
        HARD("Dificil", new Color(255, 99, 71));
        
        private String label;
        private Color color;
        
        Difficulty(String label, Color color) {
            this.label = label;
            this.color = color;
        }
        
        public String getLabel() { return label; }
        public Color getColor() { return color; }
    }
    
    // pre-set fishes
    public static final Fish PEIXE_DOURADO = new Fish("Peixe Dourado", Difficulty.EASY, 1.5, 0.02, 120);
    public static final Fish ANCHOVA = new Fish("Anchova", Difficulty.EASY, 2.0, 0.03, 110);
    public static final Fish PEIXE_ANJO = new Fish("Peixe Anjo", Difficulty.MEDIUM, 3.0, 0.05, 90);
    public static final Fish NEMO = new Fish("Nemo", Difficulty.MEDIUM, 3.5, 0.06, 85);
    public static final Fish DORY = new Fish("Dory", Difficulty.HARD, 4.5, 0.08, 70);
    public static final Fish PEIXE_BOLHA = new Fish("Peixe Bolha", Difficulty.HARD, 5.5, 0.1, 60);

    public static final Fish[] ALL_FISH = {PEIXE_DOURADO, ANCHOVA, PEIXE_ANJO, NEMO, DORY, PEIXE_BOLHA};

    public Fish(String name, Difficulty difficulty, double speed, double agility, int barSize) {
        this.name = name;
        this.difficulty = difficulty;
        this.speed = speed;
        this.agility = agility;
        this.barSize = barSize;
    }

    public String getName() {
        return name;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public double getSpeed() {
        return speed;
    }

    public double getAgility() {
        return agility;
    }

    public int getBarSize() {
        return barSize;
    }

    public String getImageName() {
        return name.toLowerCase().replace(" ", "_");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Fish fish = (Fish) obj;
        return name.equals(fish.name);
    }
    
    @Override
    public int hashCode() {
        return name.hashCode();
    }
}