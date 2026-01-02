package guessinggame;

import java.io.*;
import java.util.*;

// engine 
class GuessEngine {
    private BufferedReader reader;

    // Polymorphism
    private final List<GameObject> database = new ArrayList<>();

    // Game settings
    private static final int THINGS_TO_GUESS = 5;
    private static final int TOTAL_WORD_BUDGET = 20;
    private static final int POINTS_PER_CORRECT = 5;
    private static final int BONUS_PER_WORD_LEFT = 3;

    private Player currentPlayer;
    private Leaderboard leaderboard;
    private int wordsUsed = 0;
    private int correctGuesses = 0;
    private Set<String> guessedItems = new HashSet<>();

    public void setReader(BufferedReader reader) {
        this.reader = reader;
    }

    public void setPlayer(Player player) {
        this.currentPlayer = player;
    }

    public void setLeaderboard(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
    }

    public void start() {
        wordsUsed = 0;
        correctGuesses = 0;
        guessedItems.clear();

        System.out.println("\n=== Keyword Guessing Game ===");
        System.out.println("Welcome, " + currentPlayer.getUsername() + "!");
        System.out.println("\nRULES:");
        System.out.println("- Make the AI guess " + THINGS_TO_GUESS + " different things");
        System.out.println("- You have " + TOTAL_WORD_BUDGET + " words TOTAL to use");
        System.out.println("- +5 points for each correct AI guess");
        System.out.println("- +3 bonus points for each word you save");
        System.out.println("- Type 'exit' to quit anytime\n");

        try {
            while (correctGuesses < THINGS_TO_GUESS) {
                int wordsLeft = TOTAL_WORD_BUDGET - wordsUsed;

                if (wordsLeft <= 0) {
                    System.out.println("\nYou've run out of words!");
                    break;
                }

                System.out.println("-----------------------------------");
                System.out.println(
                        "Progress: " + correctGuesses + "/" + THINGS_TO_GUESS + " guessed | Words left: " + wordsLeft);
                System.out.print("Your definition: ");

                String line = reader.readLine();
                if (line == null)
                    break;
                line = line.trim();

                if (line.equalsIgnoreCase("exit"))
                    break;

                if (line.isEmpty()) {
                    System.out.println("Please type a definition.\n");
                    continue;
                }

                // Count words used
                Set<String> inputWords = tokenizeKeywords(line);
                int wordCount = inputWords.size();

                if (wordCount > wordsLeft) {
                    System.out.println("You used " + wordCount + " words but only have " + wordsLeft + " left!");
                    System.out.println("Try a shorter definition.\n");
                    continue;
                }

                wordsUsed += wordCount;

                GuessResult result = guessFromDefinition(line);

                if (result.best == null) {
                    System.out.println("I couldn't find any match.\n");
                    continue;
                }

                GameObject guess = result.best;

                // Check if already guessed
                if (guessedItems.contains(guess.getName().toLowerCase())) {
                    System.out.println("\nMy guess: " + guess.getName() + " (but you already got this one!)");
                    System.out.println("Try describing something different.\n");
                    continue;
                }

                System.out.println("\nMy guess: " + guess.getName() + " (" + guess.getCategory() + ")");
                System.out.print("Am I correct? (yes/no): ");

                String ans = reader.readLine();
                if (ans == null)
                    break;
                ans = ans.trim().toLowerCase(Locale.ROOT);

                if (ans.equals("yes")) {
                    correctGuesses++;
                    guessedItems.add(guess.getName().toLowerCase());
                    System.out.println("Correct! (" + correctGuesses + "/" + THINGS_TO_GUESS + ")\n");
                } else {
                    System.out.println("Wrong guess.\n");
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading input: " + e.getMessage());
        }

        // Calculate final score
        int wordsLeft = TOTAL_WORD_BUDGET - wordsUsed;
        int pointsFromGuesses = correctGuesses * POINTS_PER_CORRECT;
        int bonusPoints = wordsLeft * BONUS_PER_WORD_LEFT;
        int totalScore = pointsFromGuesses + bonusPoints;

        System.out.println("\n+====================================+");
        System.out.println("|           GAME OVER                |");
        System.out.println("+====================================+");
        System.out.println("|  Correct guesses: " + correctGuesses + "/" + THINGS_TO_GUESS + "              |");
        System.out.println("|  Points from guesses: " + String.format("%-12d", pointsFromGuesses) + " |");
        System.out.println("|  Words saved: " + String.format("%-19d", wordsLeft) + " |");
        System.out.println("|  Bonus points: " + String.format("%-18d", bonusPoints) + " |");
        System.out.println("+====================================+");
        System.out.println("|  TOTAL SCORE: " + String.format("%-19d", totalScore) + " |");
        System.out.println("+====================================+");

        // Update leaderboard
        if (leaderboard != null) {
            leaderboard.updateScore(currentPlayer, totalScore);
            leaderboard.displayTop3();
        }

        System.out.println("\nBye, " + currentPlayer.getUsername() + "!");
    }

    // Main logic
    private GuessResult guessFromDefinition(String definition) {
        Set<String> inputKeywords = tokenizeKeywords(definition);

        if (inputKeywords.isEmpty()) {
            return new GuessResult(null, List.of());
        }

        List<ScoredObject> scored = new ArrayList<>();
        for (GameObject obj : database) {
            int score = computeScore(inputKeywords, obj.getKeywords());
            if (score > 0) {
                scored.add(new ScoredObject(obj, score));
            }
        }

        scored.sort((a, b) -> Integer.compare(b.score, a.score)); // highest first

        GameObject best = scored.isEmpty() ? null : scored.get(0).obj;
        return new GuessResult(best, scored);
    }

    // scoring
    private int computeScore(Set<String> input, Set<String> objKeywords) {
        int score = 0;

        for (String in : input) {
            for (String ok : objKeywords) {
                if (in.equals(ok))
                    score += 2;
                else if (in.contains(ok) || ok.contains(in))
                    score += 1;
            }
        }
        return score;
    }

    private Set<String> tokenizeKeywords(String text) {
        String cleaned = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9\\s]", " ");
        String[] parts = cleaned.split("\\s+");

        Set<String> stop = Set.of(
                "a", "an", "the", "is", "are", "was", "were", "to", "of", "and", "or",
                "in", "on", "at", "for", "with", "it", "this", "that", "i", "you",
                "thing", "object", "animal");

        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (String p : parts) {
            if (p.length() < 2)
                continue;
            if (stop.contains(p))
                continue;
            out.add(p);
        }
        return out;
    }

    // dataset
    public void seedDefaultObjects() {
        database.clear();

        database.add(new Animal("Dog", Set.of("bark", "loyal", "pet", "furry", "canine", "tail", "puppy")));
        database.add(new Animal("Cat", Set.of("meow", "pet", "furry", "purr", "kitten", "whiskers", "feline")));
        database.add(new Animal("Bird", Set.of("fly", "wings", "feathers", "chirp", "nest")));
        database.add(new Animal("Fish", Set.of("swim", "water", "gills", "fins", "aquarium")));

        database.add(new Thing("Phone", Set.of("call", "screen", "camera", "battery", "apps", "touch")));
        database.add(new Thing("Car", Set.of("drive", "wheels", "engine", "road", "vehicle", "speed")));
        database.add(new Thing("Chair", Set.of("sit", "legs", "furniture", "wood", "room")));
        database.add(new Thing("Laptop", Set.of("keyboard", "screen", "computer", "battery", "work")));

        // New Animals
        database.add(new Animal("Lion",
                Set.of("roar", "roars", "jungle", "king", "mane", "wild", "africa", "pride", "predator")));
        database.add(new Animal("Elephant",
                Set.of("trunk", "big", "huge", "gray", "tusks", "africa", "asia", "memory", "large ears")));
        database.add(new Animal("Horse",
                Set.of("ride", "gallop", "neigh", "stable", "mane", "fast", "racing", "hooves", "equine")));
        database.add(new Animal("Cow",
                Set.of("moo", "milk", "farm", "grass", "beef", "cattle", "pasture", "dairy", "bovine")));
        database.add(new Animal("Snake",
                Set.of("slither", "scales", "hiss", "reptile", "venom", "no legs", "cold blooded", "serpent")));
        database.add(new Animal("Rabbit",
                Set.of("hop", "bunny", "carrots", "ears", "fluffy", "fast", "burrow", "cute", "Easter")));
        database.add(
                new Animal("Monkey", Set.of("climb", "banana", "tree", "jungle", "swing", "tail", "primate", "smart")));
        database.add(new Animal("Tiger",
                Set.of("stripes", "orange", "hunt", "big cat", "jungle", "roar", "predator", "asia")));
        database.add(
                new Animal("Bear", Set.of("hibernate", "honey", "forest", "large", "claws", "fur", "growl", "cave")));
        database.add(new Animal("Penguin",
                Set.of("waddle", "ice", "cold", "antarctica", "swim", "black white", "flightless", "fish")));
        database.add(
                new Animal("Dolphin", Set.of("smart", "ocean", "jump", "swim", "marine", "friendly", "sonar", "pod")));

        // New Things
        database.add(new Thing("Pen",
                Set.of("write", "writing", "ink", "paper", "notes", "signature", "draw", "ballpoint")));
        database.add(new Thing("Book",
                Set.of("read", "reading", "pages", "story", "words", "library", "knowledge", "learn", "cover")));
        database.add(new Thing("Computer",
                Set.of("type", "internet", "screen", "keyboard", "work", "games", "browse", "laptop", "desktop")));
        database.add(new Thing("Table",
                Set.of("eat", "work", "surface", "flat", "furniture", "legs", "dining", "desk", "place")));
        database.add(new Thing("Lamp",
                Set.of("light", "bright", "dark", "switch", "bulb", "illuminate", "reading", "glow")));
        database.add(
                new Thing("Clock", Set.of("time", "tick", "hours", "minutes", "alarm", "watch", "schedule", "hands")));
        database.add(new Thing("Umbrella",
                Set.of("rain", "wet", "cover", "protection", "weather", "handle", "fold", "dry")));
        database.add(new Thing("Television",
                Set.of("watch", "screen", "channels", "remote", "entertainment", "movies", "shows", "TV")));
        database.add(new Thing("Refrigerator",
                Set.of("cold", "food", "freeze", "kitchen", "store", "ice", "fresh", "fridge")));
        database.add(new Thing("Bed",
                Set.of("sleep", "rest", "pillow", "blanket", "mattress", "bedroom", "comfortable", "dream")));
        database.add(new Thing("Mirror",
                Set.of("reflection", "see", "glass", "bathroom", "look", "face", "image", "shiny")));
        database.add(new Thing("Bicycle",
                Set.of("ride", "pedal", "wheels", "exercise", "chain", "handlebars", "bike", "cycle")));
    }

    private static class ScoredObject {
        GameObject obj;
        int score;

        ScoredObject(GameObject obj, int score) {
            this.obj = obj;
            this.score = score;
        }
    }

    private static class GuessResult {
        GameObject best;
        List<ScoredObject> ranked;

        GuessResult(GameObject best, List<ScoredObject> ranked) {
            this.best = best;
            this.ranked = ranked;
        }
    }
}
