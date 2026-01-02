package guessinggame;

import java.io.*;
import java.util.*;

// Leaderboard class to manage players and rankings with file storage
class Leaderboard {
    private final Map<String, Player> players = new HashMap<>();
    private static final String DATA_FILE = "players.txt";

    public Leaderboard() {
        loadFromFile();
    }

    // Load players from file using BufferedReader
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String username = parts[0];
                    String password = parts[1];
                    int score = Integer.parseInt(parts[2]);
                    Player player = new Player(username, password);
                    player.setScore(score);
                    players.put(username, player);
                }
            }
        } catch (IOException e) {
            System.out.println("Note: Could not load player data.");
        }
    }

    // Save players to file using BufferedWriter
    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Player player : players.values()) {
                writer.write(player.getUsername() + "," + player.getPassword() + "," + player.getScore());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not save player data.");
        }
    }

    // Check if username exists
    public boolean userExists(String username) {
        return players.containsKey(username);
    }

    // Login existing user - returns null if wrong password
    public Player login(String username, String password) {
        if (!players.containsKey(username)) {
            return null;
        }
        Player player = players.get(username);
        if (player.getPassword().equals(password)) {
            return player;
        }
        return null; // Wrong password
    }

    // Register new user - returns null if username taken
    public Player register(String username, String password) {
        if (players.containsKey(username)) {
            return null; // Username already exists
        }
        Player newPlayer = new Player(username, password);
        players.put(username, newPlayer);
        saveToFile();
        return newPlayer;
    }

    // Update player's score if it's higher than before
    public void updateScore(Player player, int newScore) {
        if (newScore > player.getScore()) {
            player.setScore(newScore);
            saveToFile();
        }
    }

    // Get top 3 players sorted by highest score
    public List<Player> getTop3() {
        List<Player> allPlayers = new ArrayList<>(players.values());
        Collections.sort(allPlayers);

        List<Player> top3 = new ArrayList<>();
        for (int i = 0; i < Math.min(3, allPlayers.size()); i++) {
            top3.add(allPlayers.get(i));
        }
        return top3;
    }

    // Display the leaderboard
    public void displayTop3() {
        List<Player> top3 = getTop3();

        System.out.println("\n+====================================+");
        System.out.println("|        TOP 3 LEADERBOARD           |");
        System.out.println("+====================================+");

        if (top3.isEmpty()) {
            System.out.println("|     No players yet!                |");
        } else {
            String[] medals = { "1st", "2nd", "3rd" };
            for (int i = 0; i < top3.size(); i++) {
                Player p = top3.get(i);
                String line = String.format("|  %s: %-20s %5d pts |",
                        medals[i], p.getUsername(), p.getScore());
                System.out.println(line);
            }
        }
        System.out.println("+====================================+");
    }
}
