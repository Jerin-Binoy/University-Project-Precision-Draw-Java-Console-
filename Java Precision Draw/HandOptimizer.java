/**
 * Utility class to optimise Ace values (1 or 11) to minimise score
 * difference to the target, following the game scoring rules.
 */
public class HandOptimizer {

    public static int optimizeTotal(Card[] hand, int target) {
        int nonAceSum = 0;
        int aceCount = 0;

        // Treat each Ace initially as 1, everything else at base value
        for (Card c : hand) {
            if (c == null) continue; // defensive: ignore empty slots
            if (c.getRank() == 1) {
                aceCount++;
                nonAceSum += 1;      // Ace as 1 by default
            } else {
                nonAceSum += c.getBaseValue();
            }
        }

        int bestTotal = nonAceSum;
        int bestScore = Integer.MAX_VALUE;

        // For i Aces, convert them from 1 to 11 (add 10 each time)
        for (int i = 0; i <= aceCount; i++) {
            int currentTotal = nonAceSum + (i * 10);
            int currentScore = calculateHypotheticalScore(currentTotal, target);
            if (currentScore < bestScore) {
                bestScore = currentScore;
                bestTotal = currentTotal;
            }
        }
        return bestTotal;
    }

    /**
     * Uses the same scoring rules as the main game for comparison.
     */
    private static int calculateHypotheticalScore(int total, int target) {
        if (total <= target) {
            return (total == target) ? -5 : (target - total);
        }
        return 2 * (total - target);
    }
}
