package guessinggame;

import java.io.*;

// Controller class to handle game flow - OOP separation
class GameController {
    private final BufferedReader reader;
    private final Leaderboard leaderboard;
    private final GuessEngine engine;

    public GameController() {
        this.reader = new BufferedReader(new InputStreamReader(System.in));
        this.leaderboard = new Leaderboard();
        this.engine = new GuessEngine();
        engine.seedDefaultObjects();
        engine.setLeaderboard(leaderboard);
    }

    public void run() {
        printWelcome();

        try {
            boolean running = true;
            while (running) {
                running = handleMenu();
            }
        } catch (IOException e) {
            System.out.println("Error reading input: " + e.getMessage());
        }
    }

    private void printWelcome() {
        System.out.println("+====================================+");
        System.out.println("|    KEYWORD GUESSING GAME           |");
        System.out.println("+====================================+");
    }

    private boolean handleMenu() throws IOException {
        System.out.println("\n=== WELCOME ===");
        System.out.println("1. Login (I have an account)");
        System.out.println("2. Register (Create new account)");
        System.out.println("3. Quit");
        System.out.print("Choose option (1/2/3): ");

        String choice = reader.readLine();
        if (choice == null)
            return false;
        choice = choice.trim();

        switch (choice) {
            case "3":
                exitGame();
                return false;
            case "1":
                return handleLogin();
            case "2":
                return handleRegister();
            default:
                System.out.println("Invalid option. Please enter 1, 2, or 3.");
                return true;
        }
    }

    private boolean handleLogin() throws IOException {
        Player player = getCredentials(true);
        if (player == null)
            return true;

        System.out.println("Logged in successfully! Your best score: " + player.getScore());
        return playGame(player);
    }

    private boolean handleRegister() throws IOException {
        Player player = getCredentials(false);
        if (player == null)
            return true;

        System.out.println("Account created successfully!");
        return playGame(player);
    }

    private Player getCredentials(boolean isLogin) throws IOException {
        System.out.print("Username: ");
        String username = reader.readLine();
        if (username == null)
            return null;
        username = username.trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return null;
        }

        System.out.print("Password: ");
        String password = reader.readLine();
        if (password == null)
            return null;
        password = password.trim();

        if (password.isEmpty()) {
            System.out.println("Password cannot be empty.");
            return null;
        }

        if (isLogin) {
            Player player = leaderboard.login(username, password);
            if (player == null) {
                if (leaderboard.userExists(username)) {
                    System.out.println("Wrong password!");
                } else {
                    System.out.println("User not found! Please register first.");
                }
            }
            return player;
        } else {
            Player player = leaderboard.register(username, password);
            if (player == null) {
                System.out.println("Username already exists! Please login instead.");
            }
            return player;
        }
    }

    private boolean playGame(Player player) throws IOException {
        engine.setPlayer(player);
        engine.setReader(reader);
        engine.start();

        System.out.print("\nPlay again? (yes/no): ");
        String again = reader.readLine();
        if (again == null)
            return false;

        if (!again.trim().equalsIgnoreCase("yes")) {
            exitGame();
            return false;
        }
        return true;
    }

    private void exitGame() {
        System.out.println("\nGoodbye!");
        leaderboard.displayTop3();
    }
}
