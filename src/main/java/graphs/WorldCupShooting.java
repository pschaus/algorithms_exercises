package graphs;

// BEGIN STRIP
import java.util.PriorityQueue;
// END STRIP

/**
 * WorldCupShooting computes, for every player on a football team, the optimal
 * strategy (pass the ball to another player or shoot) that
 * maximizes the overall probability of scoring a goal.
 *
 * The team is modeled as a directed weighted graph with n players
 * (indexed 0 … n-1) and an n×n probability matrix W:
 *
 *   W[i][j]  (i ≠ j)  probability that player i successfully passes to j
 *   W[i][i]           probability that player i scores if they shoot now
 *
 * Each action is independent.  When a sequence of k actions occurs, the
 * probability of all of them succeeding is the PRODUCT of the individual
 * probabilities:
 *
 *   P(goal via i → j1 → j2 → … → jk → shoot)
 *       = W[i][j1] × W[j1][j2] × … × W[jk][jk]
 *
 * The OBJECTIVE for each player i is to find the action (shoot, or pass to
 * some teammate j) that maximizes this overall probability.
 *
 * Notice that you can apply a log-transform to turn products into sums.
 * By define cost[i][j] = -log(W[i][j])  (cost is +∞ when W[i][j] = 0),
 * then a high probability becomes a small cost; an impossible pass is ∞.
 * It means that maximizing the product W[i][j1]×… is now equivalent to minimizing
 * the sum cost[i][j1]+…
 * This should make you think about a well known algorithm for finding the best sequence.
 *
 * Why n can be much larger than 11 ?
 *  A traditional football team fields exactly 11 players — but this class is
 *  developed for the 2094 FIFA Nano-Swarm World Cup, in which each
 *  nation deploys a swarm of n autonomous micro-robots roughly the size of a
 *  tennis ball. Consequently n may be far larger than 11, and a naive exhaustive
 *  search over all possible passing chains is no longer acceptable.
 *
 * ═══════════════════════════════════════════════════════════════════
 * YOUR TASKS
 * ═══════════════════════════════════════════════════════════════════
 *
 * 1. Implement the constructor.
 *    Expected time complexity of the constructor: O(n² log n).
 *
 * 2. Implement maxScoringProbability(int player)  – O(1) lookup.
 *
 * 3. Implement optimalAction(int player)           – O(1) lookup.
 */
public class WorldCupShooting {

    /**
     * Return value for {@link #optimalAction} when the player should shoot.
     */
    public static final int SHOOT = -1;

    // BEGIN STRIP
    private double[] costs;
    private int[] optimalAction;

    class Record implements Comparable<Record> {
        int node;
        double cost;

        public Record(int node, double cost) {
            this.node = node;
            this.cost = cost;
        }

        @Override
        public int compareTo(Record o) {
            return Double.compare(this.cost, o.cost);
        }
    }
    // END STRIP

    /**
     * Expected time complexity: O(n² log n).
     *
     * Java hints:
     *   - Natural logarithm : Math.log(x)   returns ln(x)  (cost = -Math.log(p))
     *   - Exponential       : Math.exp(x)   returns e^x    (prob =  Math.exp(-cost))
     *   - Infinite cost     : Double.POSITIVE_INFINITY     (for impossible passes, W[i][j] == 0)
     *   - Infinity check    : Double.isInfinite(x)
     *
     * @param W n×n matrix; W[i][j] ∈ [0,1] is the probability of i passing to j
     *          (i ≠ j) or of i scoring if they shoot (i == j).
     */
    public WorldCupShooting(double[][] W) {
        // TODO
        // BEGIN STRIP
        int n = W.length;
        int[] from = new int[n];
        costs = new double[n + 1];
        boolean[] visited = new boolean[n + 1];

        for (int i = 0; i < n; i++) {
            costs[i] = Double.POSITIVE_INFINITY;
            from[i] = i; // default action is shoot
        }
        costs[n] = 0.0;
        
        PriorityQueue<Record> open = new PriorityQueue<>();
        open.add(new Record(n, 0.0));

        while (!open.isEmpty()) {
            Record r = open.poll();
            int node = r.node;
            double c = r.cost;
            if (!visited[node]) {
                visited[node] = true;
                for (int i = 0; i < n; i++) {
                    int dest = (node == n) ? i : node; // if node is GOAL, the edge is i -> i (shoot)
                    if (W[i][dest] > 0.0) {
                        double newCost = c - Math.log(W[i][dest]);
                        if (costs[i] > newCost) {
                            open.add(new Record(i, newCost));
                            costs[i] = newCost;
                            from[i] = dest;
                        }
                    }
                }
            }
        }

        optimalAction = new int[n];
        for (int i = 0; i < n; i++) {
            optimalAction[i] = (from[i] == i) ? SHOOT : from[i];
        }
        // END STRIP
    }

    /**
     * Returns the maximum probability with which player {@code player} can
     * contribute to scoring a goal, assuming every player in the chain
     * follows their own optimal strategy.
     *
     * This is a precomputed value; expected time complexity: O(1).
     *
     * @param player index in [0, n)
     * @return probability in [0, 1]; 0 if the player cannot reach GOAL
     */
    public double maxScoringProbability(int player) {
        // TODO
        // STUDENT return 0.0;
        // BEGIN STRIP
        return Double.isInfinite(costs[player]) ? 0.0 : Math.exp(-costs[player]);
        // END STRIP
    }

    /**
     * Returns the optimal immediate action for player {@code player}:
     * <ul>
     *   <li>{@link #SHOOT} (-1) – the player should shoot directly.</li>
     *   <li>any index j ≥ 0   – the player should pass to teammate j.</li>
     * </ul>
     *
     * This is a precomputed value; expected time complexity: O(1).
     *
     * @param player index in [0, n)
     * @return {@code SHOOT} or a teammate index
     */
    public int optimalAction(int player) {
        // TODO
        // STUDENT return SHOOT;
        // BEGIN STRIP
        return optimalAction[player];
        // END STRIP
    }
}

