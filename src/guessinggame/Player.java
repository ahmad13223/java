package guessinggame;

// Player class to store user data
class Player implements Comparable<Player> {
    private String username;
    private String password;
    private int score;

    public Player(String username, String password) {
        this.username = username;
        this.password = password;
        this.score = 0;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int points) {
        this.score += points;
    }

    // For sorting players by score (highest first)
    @Override
    public int compareTo(Player other) {
        return Integer.compare(other.score, this.score);
    }

    @Override
    public String toString() {
        return username + " - " + score + " points";
    }
}
