public class Card {

    // Encapsulated fields
    private final int rank; // 1 = Ace, 11 = J, 12 = Q, 13 = K
    private final int suit; // 0..3 for ♠, ♥, ♣, ♦

    public Card(int rank, int suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public int getRank() {
        return rank;
    }

    public int getSuit() {
        return suit;
    }

    /**
     * Base value before ace optimisation.
     * 2–10 = rank, J/Q/K = 10, Ace = 11.
     */
    public int getBaseValue() {
        if (rank > 10) return 10;
        if (rank == 1) return 11;
        return rank;
    }

    @Override
    public String toString() {
        String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8",
                          "9", "10", "J", "Q", "K"};
        String[] suits = {"♠", "♥", "♣", "♦"};
        String r = ranks[rank - 1];
        String s = suits[suit];
        return "[" + r + s + "]";
    }
}
