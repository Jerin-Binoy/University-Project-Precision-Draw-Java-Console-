import java.util.Random;
import java.util.Scanner;

public class Main {

    private static final Leaderboard leaderboard = new Leaderboard();
    private static final Scanner scanner = new Scanner(System.in);
    private static final Random random = new Random();

    public static void main(String[] args) {

        leaderboard.loadFromFile();

        while (true) {
            showMenu();
            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1 -> playMatch();
                    case 2 -> leaderboard.viewLeaderboard();
                    case 3 -> runSimulation();
                    case 4 -> leaderboard.comparePlayers(scanner);
                    case 5 -> leaderboard.searchPlayerHistory(scanner);
                    case 6 -> leaderboard.listPlayersAboveWins(scanner);
                    case 7 -> {
                        leaderboard.saveToFile();
                        System.out.println("Exiting Precision Draw. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } else {
                scanner.next(); // clear invalid token
                System.out.println("Please enter a number.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n=== Precision Draw Menu ===");
        System.out.println("1. Play Match");
        System.out.println("2. View Leaderboard");
        System.out.println("3. Run a Simulation");
        System.out.println("4. Compare Two Players");
        System.out.println("5. Search Player History");
        System.out.println("6. List Players with > x Match Wins");
        System.out.println("7. Exit");
        System.out.print("Enter choice: ");
    }

    private static void playMatch() {
        System.out.print("Player 1 name: ");
        String p1 = scanner.nextLine();
        System.out.print("Player 2 name: ");
        String p2 = scanner.nextLine();

        boolean p1First = random.nextBoolean();
        playFullMatch(p1, p2, p1First);
    }

    private static void playFullMatch(String p1Name, String p2Name, boolean p1First) {
        int target = 40;
        int p1Score = 0;
        int p2Score = 0;

        String[] players = {p1Name, p2Name};
        boolean firstPlayerTurn = p1First;

        for (int round = 1; round <= 4; round++) {
            System.out.println("\nROUND " + round + ": target = " + target + ", Deck Reshuffled.");

            String firstPlayer = players[firstPlayerTurn ? 0 : 1];
            String secondPlayer = players[firstPlayerTurn ? 1 : 0];

            System.out.println(firstPlayer + " has 1st guess");

            int firstGuess = getPlayerGuess(firstPlayer, -1);
            RoundResult firstResult = playRound(firstGuess, target);
            System.out.println(firstResult.display());
            int firstOptTotal = firstResult.getOptimizedTotal();
            int firstRoundScore = calculateScore(firstOptTotal, target);

            int secondGuess = getPlayerGuess(secondPlayer, firstGuess);
            RoundResult secondResult = playRound(secondGuess, target);
            System.out.println(secondResult.display());
            int secondOptTotal = secondResult.getOptimizedTotal();
            int secondRoundScore = calculateScore(secondOptTotal, target);

            // Assign scores to p1 and p2 based on who went first this round
            p1Score += (firstPlayerTurn ? firstRoundScore : secondRoundScore);
            p2Score += (firstPlayerTurn ? secondRoundScore : firstRoundScore);

            boolean bothUnder = firstOptTotal < target && secondOptTotal < target;
            boolean bothOver = firstOptTotal > target && secondOptTotal > target;

            if (bothUnder) {
                target += 5;
            } else if (bothOver) {
                target -= 5;
            }

            // Alternate first player next round
            firstPlayerTurn = !firstPlayerTurn;
        }

        System.out.println("\n" + p1Name + "'s Match Total is " + p1Score);
        System.out.println(p2Name + "'s Match Total is " + p2Score);

        boolean p1Won = p1Score < p2Score;
        leaderboard.addOrUpdate(p1Name, p1Won);
        leaderboard.addOrUpdate(p2Name, !p1Won);

        System.out.println((p1Won ? p1Name : p2Name) + " is the Match Winner!");
    }

    private static int getPlayerGuess(String player, int opponentGuess) {
        // Simulated players
        if (player.startsWith("SimPlayer")) {
            if (opponentGuess == -1) {
                // First player: random 3–7 cards
                int guess = 3 + random.nextInt(5); // 3..7
                System.out.println(player + " (CPU) guesses " + guess + " cards.");
                return guess;
            } else {
                // Second player: always 2 more than first
                int guess = opponentGuess + 2;
                System.out.println(player + " (CPU) guesses " + guess + " cards.");
                return guess;
            }
        }

        // Human input
        int guess = 0;
        boolean valid = false;

        while (!valid) {
            System.out.print(player + " guesses ? cards: ");
            if (scanner.hasNextInt()) {
                guess = scanner.nextInt();
                if (guess > 0 && guess <= 52) {
                    valid = true;
                } else {
                    System.out.println("Please enter a realistic number (1-52).");
                }
            } else {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next(); // clear invalid token
            }
        }
        scanner.nextLine(); // consume trailing newline
        return guess;
    }

    private static RoundResult playRound(int numCards, int target) {
        Deck deck = new Deck();
        deck.shuffle();

        Card[] hand = new Card[numCards];
        for (int i = 0; i < numCards; i++) {
            Card drawn = deck.draw();
            if (drawn == null) {
                break;
            }
            hand[i] = drawn;
        }

        int optTotal = HandOptimizer.optimizeTotal(hand, target);
        return new RoundResult(hand, optTotal);
    }

    private static int calculateScore(int total, int target) {
        if (total <= target) {
            // Perfect hit gets -5 reward
            return (total == target) ? -5 : (target - total);
        }
        // Overshoot penalty
        return 2 * (total - target);
    }

    private static void runSimulation() {
        System.out.print("Number of simulations: ");
        if (scanner.hasNextInt()) {
            int numSims = scanner.nextInt();
            scanner.nextLine(); // consume newline

            for (int i = 0; i < numSims; i++) {
                String sim1 = "SimPlayer" + (random.nextInt(10) + 1);
                String sim2 = "SimPlayer" + (random.nextInt(10) + 1);
                boolean first = random.nextBoolean();
                playFullMatch(sim1, sim2, first);
            }
        } else {
            System.out.println("Invalid number.");
            scanner.next(); // clear invalid
        }
    }
}
