package sorting;

import java.util.HashMap;

/**
 * WorldCupLeaderboard is a live, updatable ranking of football teams
 * implemented with an INDEXED MAX-HEAP (also called an "indexed priority queue").
 *
 * A standard max-heap supports insert in O(log n) and lets you peek at
 * the maximum in O(1), but it has no efficient way to UPDATE a specific
 * entry that is already inside the heap.  To change a team's score you
 * would first have to find it. But scanning the entire array takes O(n),
 * far too slow when n is large.
 *
 * To reach O(log n) to update the score, we provide the `pos` map which
 * keeps track of each team's current index in the heap array in O(1).
 * It is kept consistent automatically by the provided `exch` helper
 * whenever two entries are swapped during a sink/swim.
 *
 * After changing a team's score, the heap invariant may be violated
 * either upward (score went up) or downward (score went down).
 * You must figure out how to restore the heap invariant efficiently.
 *
 * YOUR TASKS, implement:
 *
 *   removeLeader()             – O(log n)
 *   updateScore(team, newScore)– O(log n)
 *   sink(k)                  – private helper
 *
 * Debug your code on the small examples in the test suite.
 */
public class WorldCupLeaderboard {

    private int n;                                     // number of teams in the heap
    private final int[]                 heap;          // 1-indexed; heap[i] = score of team at teams[i]
    private final String[]              teams;         // 1-indexed; teams[i] = name of team at heap[i]
    private final HashMap<String, Integer> pos;        // pos[team] = index of team in heap[]

    /** 
     * Creates an empty leaderboard that can hold up to maxTeams teams.
     *
     * @param maxTeams maximum number of teams that will ever be inserted
     */
    public WorldCupLeaderboard(int maxTeams) {
        this.n      = 0;
        this.heap   = new int[maxTeams + 1];
        this.teams  = new String[maxTeams + 1];
        this.pos    = new HashMap<>();
    }

    /**
     * Adds a new team to the leaderboard with the given initial score,
     * then restores the heap invariant.
     * Expected time complexity: O(log n).
     *
     * @param team  the team name (unique)
     * @param score the team's initial score
     * @throws IllegalArgumentException if the team is already in the leaderboard
     */
    public void insert(String team, int score) {
        if (pos.containsKey(team)) {
            throw new IllegalArgumentException("Team already exists: " + team);
        }
        n++;
        teams[n] = team;
        heap[n] = score;
        pos.put(team, n);
        swim(n);
    }

    /**
     * Returns the name of the team with the highest score.
     * Returns null if the leaderboard is empty.
     * Expected time complexity: O(1).
     */
    public String leader() {
        return n == 0 ? null : teams[1];
    }

    /**
     * Returns the score of the current leader.
     * Returns 0 if the leaderboard is empty.
     * Expected time complexity: O(1).
     */
    public int leaderScore() {
        return n == 0 ? 0 : heap[1];
    }

    /**
     * Removes and returns the team with the highest score from the leaderboard.
     * Returns null if the leaderboard is empty.
     * Expected time complexity: O(log n).
     */
    public String removeLeader() {
        // TODO
        // STUDENT return null;
        // BEGIN STRIP
        if (n == 0) return null;
        String maxTeam = teams[1];
        exch(1, n);
        n--;
        pos.remove(maxTeam);
        teams[n + 1] = null;
        if (n > 0) {
            sink(1);
        }
        return maxTeam;
        // END STRIP
    }

    /**
     * Updates the score of {@code team} to {@code newScore} and restores
     * the heap invariant.
     * You can assume that the team is already present in the heap.
     * Expected time complexity: O(log n).
     *
     * @param team  the team whose score changes
     * @param newScore the new score of the team
     */
    public void updateScore(String team, int newScore) {
        // TODO
        // BEGIN STRIP
        int k = pos.get(team);
        heap[k] = newScore;
        swim(k);
        sink(k);
        // END STRIP
    }

    /** Returns the number of teams currently in the leaderboard. */
    public int size() {
        return n;
    }

    // ── private helpers (also part of your implementation) ───────────

    /** Returns true iff heap[i] has a strictly lower score than heap[j]. */
    private boolean less(int i, int j) {
        return heap[i] < heap[j];
    }

    /**
     * Swaps heap[i] and heap[j].
     * Any auxiliary structure used to locate teams in O(1) must be
     * kept consistent for BOTH swapped entries.
     */
    private void exch(int i, int j) {
        pos.put(teams[i], j);
        pos.put(teams[j], i);
        String tmp = teams[i];
        teams[i] = teams[j];
        teams[j] = tmp;
        int tmpScore = heap[i];
        heap[i] = heap[j];
        heap[j] = tmpScore;
    }

    /** Bubbles heap[k] up until the heap invariant holds. */
    private void swim(int k) {
        while (k > 1 && less(k / 2, k)) {
            exch(k / 2, k);
            k = k / 2;
        }
    }

    /**
     * Bubbles heap[k] down until the heap invariant holds,
     * always swapping with the larger of the two children.
     */
    private void sink(int k) {
        // TODO
        // BEGIN STRIP
        while (2 * k <= n) {
            int j = 2 * k;
            if (j < n && less(j, j + 1)) j++;
            if (!less(k, j)) break;
            exch(k, j);
            k = j;
        }
        // END STRIP
    }
}
