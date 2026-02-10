import java.util.Random;

/**
 * Deck ADT representing a standard 52-card deck.
 * Supports shuffling and drawing from the top.
 */
public class Deck {

    private final Card[] cards = new Card[52];
    private int top = 52;           // index of next card to draw
    private final Random rand = new Random();

    public Deck() {
        int index = 0;
        // 4 suits × 13 ranks
        for (int s = 0; s < 4; s++) {
            for (int r = 1; r <= 13; r++) {
                cards[index++] = new Card(r, s);
            }
        }
    }

    /**
     * Resets the deck and applies Fisher–Yates shuffle.
     */
    public void shuffle() {
        top = 52;
        for (int i = 51; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    /**
     * Draws the next card from the top of the deck.
     * Returns null if the deck is empty.
     */
    public Card draw() {
        return (top > 0) ? cards[--top] : null;
    }
}
