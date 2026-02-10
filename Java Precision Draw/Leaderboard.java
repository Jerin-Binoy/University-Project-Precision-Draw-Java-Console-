import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Leaderboard {

    private static class PlayerRecord {
        String name;
        int wins;
        int matches;

        PlayerRecord(String n) {
            name = n;
            wins = 0;
            matches = 0;
        }
    }

    private final PlayerRecord[] players = new PlayerRecord[100];
    private int count = 0;
    private static final String FILE_NAME = "leaderboard.txt";

    public void addOrUpdate(String name, boolean won) {
        for (int i = 0; i < count; i++) {
            if (players[i].name.equalsIgnoreCase(name)) {
                players[i].matches++;
                if (won) {
                    players[i].wins++;
                }
                return;
            }
        }

        if (count < players.length) {
            players[count] = new PlayerRecord(name);
            players[count].matches++;
            if (won) {
                players[count].wins++;
            }
            count++;
        }
    }

    public void viewLeaderboard() {
        if (count == 0) {
            System.out.println("\nLeaderboard is empty.");
            return;
        }

        sortByWins();
        System.out.println("\n=== Leaderboard (Wins) ===");
        for (int i = 0; i < count; i++) {
            PlayerRecord p = players[i];
            System.out.println((i + 1) + ". " + p.name + ": " + p.wins
                    + " wins (" + p.matches + " matches)");
        }
    }

    public void comparePlayers(Scanner sc) {
        System.out.print("Player 1 name: ");
        String p1 = sc.nextLine();
        System.out.print("Player 2 name: ");
        String p2 = sc.nextLine();

        PlayerRecord rp1 = findPlayer(p1);
        PlayerRecord rp2 = findPlayer(p2);

        if (rp1 != null && rp2 != null) {
            double pct1 = (rp1.matches > 0)
                    ? (double) rp1.wins / rp1.matches * 100
                    : 0;
            double pct2 = (rp2.matches > 0)
                    ? (double) rp2.wins / rp2.matches * 100
                    : 0;

            System.out.println("\n--- Comparison ---");
            System.out.println(p1 + ": " + rp1.wins + "/" + rp1.matches
                    + " Wins (" + String.format("%.0f", pct1) + "%)");
            System.out.println(p2 + ": " + rp2.wins + "/" + rp2.matches
                    + " Wins (" + String.format("%.0f", pct2) + "%)");
        } else {
            System.out.println("One or both players not found in records.");
        }
    }

    public void searchPlayerHistory(Scanner sc) {
        System.out.print("Player name: ");
        String name = sc.nextLine();

        PlayerRecord p = findPlayer(name);
        if (p != null) {
            System.out.println("\n--- History for " + p.name + " ---");
            System.out.println("Matches Played: " + p.matches);
            System.out.println("Matches Won: " + p.wins);
            int winRate = (p.matches > 0)
                    ? (int) Math.round((double) p.wins / p.matches * 100)
                    : 0;
            System.out.println("Win Rate: " + winRate + "%");
        } else {
            System.out.println("Player not found.");
        }
    }

    public void listPlayersAboveWins(Scanner sc) {
        System.out.print("Wins threshold (> x): ");
        if (sc.hasNextInt()) {
            int threshold = sc.nextInt();
            sc.nextLine(); // consume newline

            sortByWins();
            System.out.println("\nPlayers with > " + threshold + " wins:");
            boolean found = false;
            for (int i = 0; i < count; i++) {
                if (players[i].wins > threshold) {
                    System.out.println("- " + players[i].name + ": "
                            + players[i].wins + " wins");
                    found = true;
                }
            }
            if (!found) {
                System.out.println("(None found)");
            }
        } else {
            System.out.println("Invalid number.");
            sc.next(); // clear invalid token
        }
    }

    public void saveToFile() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < count; i++) {
                out.println(players[i].name + "," + players[i].wins + ","
                        + players[i].matches);
            }
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            System.out.println("Warning: Could not save leaderboard data.");
        }
    }

    public void loadFromFile() {
        File f = new File(FILE_NAME);
        if (!f.exists()) {
            return;
        }

        try (Scanner fileScanner = new Scanner(f)) {
            count = 0;
            while (fileScanner.hasNextLine() && count < players.length) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    PlayerRecord p = new PlayerRecord(parts[0]);
                    p.wins = Integer.parseInt(parts[1]);
                    p.matches = Integer.parseInt(parts[2]);
                    players[count++] = p;
                }
            }
            System.out.println("Leaderboard loaded (" + count + " players).");
        } catch (Exception e) {
            System.out.println("Warning: Could not load leaderboard data.");
        }
    }

    private PlayerRecord findPlayer(String name) {
        for (int i = 0; i < count; i++) {
            if (players[i].name.equalsIgnoreCase(name)) {
                return players[i];
            }
        }
        return null;
    }

    private void sortByWins() {
        // Simple bubble sort by descending wins
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (players[j].wins < players[j + 1].wins) {
                    PlayerRecord temp = players[j];
                    players[j] = players[j + 1];
                    players[j + 1] = temp;
                }
            }
        }
    }
}
