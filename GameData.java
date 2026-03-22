import java.io.*;
import java.util.*;

// manages save/load and inventory
public class GameData {
    private Map<Fish, Integer> inventory; 
    private static final String SAVE_FILE = "fishing_game_save.dat";
    
    public GameData() {
        inventory = new HashMap<>();
        
        // loanding game saved
        File saveFile = new File(SAVE_FILE);
        if (saveFile.exists()) {
            loadGame();
        }
    }
    
    // add fish to inventory
    public void addFish(Fish fish) {
        inventory.put(fish, inventory.getOrDefault(fish, 0) + 1);
    }
    
    // retuns inventory
    public Map<Fish, Integer> getInventory() {
        return new HashMap<>(inventory);
    }
    
    public int getCaughtFishCount() {
        int count = 0;
        for (Fish fish : Fish.ALL_FISH) {
            if (inventory.containsKey(fish) && inventory.get(fish) > 0) {
                count++;
            }
        }
        return count;
    }

    public boolean hasAllFish() {
        return getCaughtFishCount() == Fish.ALL_FISH.length;
    }

    public void saveGame() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(SAVE_FILE))) {
            
            // converting to serializeble
            Map<String, Integer> saveData = new HashMap<>();
            for (Map.Entry<Fish, Integer> entry : inventory.entrySet()) {
                saveData.put(entry.getKey().getName(), entry.getValue());
            }
            
            oos.writeObject(saveData);
            System.out.println("Jogo salvo com sucesso!");
            
        } catch (IOException e) {
            System.err.println("Erro ao salvar o jogo: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void loadGame() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(SAVE_FILE))) {
            
            // load data
            Map<String, Integer> saveData = (Map<String, Integer>) ois.readObject();
            
            // builds inventory
            inventory.clear();
            for (Fish fish : Fish.ALL_FISH) {
                if (saveData.containsKey(fish.getName())) {
                    inventory.put(fish, saveData.get(fish.getName()));
                }
            }
            
            System.out.println("Jogo carregado com sucesso!");
            System.out.println("Peixes capturados: " + getCaughtFishCount() + "/" + Fish.ALL_FISH.length);
            
        } catch (FileNotFoundException e) {
            System.out.println("Nenhum jogo salvo encontrado.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar o jogo: " + e.getMessage());
        }
    }

    public void resetProgress() {
        inventory.clear();
        File saveFile = new File(SAVE_FILE);
        if (saveFile.exists()) {
            saveFile.delete();
        }
        System.out.println("Progresso resetado!");
    }
}