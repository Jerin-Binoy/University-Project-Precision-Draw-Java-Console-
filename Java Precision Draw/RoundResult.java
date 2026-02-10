public class RoundResult {

    private final Card[] hand;
    private final int optimizedTotal;

    public RoundResult(Card[] hand, int optTotal) {
        this.hand = hand;
        this.optimizedTotal = optTotal;
    }

    public Card[] getHand() {
        return hand;
    }

    public int getOptimizedTotal() {
        return optimizedTotal;
    }

    public String display() {
        StringBuilder sb = new StringBuilder();
        sb.append("Cards: ");
        for (Card c : hand) {
            if (c != null) {
                sb.append(c).append(" ");
            }
        }
        sb.append("(").append(optimizedTotal).append(")");
        return sb.toString();
    }
}
