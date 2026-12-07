package graphs;

import org.javagrader.Grade;
import org.javagrader.GradeFeedback;
import org.javagrader.TestResultStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for WorldCupShooting.
 *
 * Reference scenario (n=4):
 *
 *        Lloris(0) Tchou(1) Grizm(2) Mbappe(3)
 *  W = [[ 0.01,    0.90,    0.01,    0.01 ],
 *       [ 0.01,    0.01,    0.80,    0.50 ],
 *       [ 0.01,    0.01,    0.40,    0.85 ],
 *       [ 0.01,    0.01,    0.01,    0.80 ]]
 *
 *  Mbappe  (3): shoot              P = 0.80
 *  Griezm. (2): pass to Mbappe     P = 0.85 × 0.80 = 0.68
 *  Tchou.  (1): pass to Griezmann  P = 0.80 × 0.68 = 0.544
 *  Lloris  (0): pass to Tchou.     P = 0.90 × 0.544 = 0.4896
 */
@Grade
public class WorldCupShootingTest {

    private static final double EPS = 1e-9;

    // ── helper ────────────────────────────────────────────────────────────────

    private WorldCupShooting buildFrance() {
        double[][] W = {
            {0.01, 0.90, 0.01, 0.01},
            {0.01, 0.01, 0.80, 0.50},
            {0.01, 0.01, 0.40, 0.85},
            {0.01, 0.01, 0.01, 0.80}
        };
        return new WorldCupShooting(W);
    }

    // ── debug test ────────────────────────────────────────────────────────────

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "Wrong probabilities on the reference scenario – trace reverse Dijkstra step by step", on = TestResultStatus.FAIL)
    public void testDebugProbabilities() {
        WorldCupShooting g = buildFrance();

        assertEquals(0.80,    g.maxScoringProbability(3), EPS);
        assertEquals(0.68,    g.maxScoringProbability(2), EPS);
        assertEquals(0.544,   g.maxScoringProbability(1), EPS);
        assertEquals(0.4896,  g.maxScoringProbability(0), EPS);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "Wrong optimal actions on the reference scenario", on = TestResultStatus.FAIL)
    public void testDebugPolicy() {
        WorldCupShooting g = buildFrance();

        assertEquals(WorldCupShooting.SHOOT, g.optimalAction(3)); // Mbappe shoots
        assertEquals(3, g.optimalAction(2));                       // Griezmann passes to Mbappe
        assertEquals(2, g.optimalAction(1));                       // Tchouameni passes to Griezmann
        assertEquals(1, g.optimalAction(0));                       // Lloris passes to Tchouameni
    }

    // ── edge cases ────────────────────────────────────────────────────────────

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "A player with very poor options should just take the best among bad options", on = TestResultStatus.FAIL)
    public void testLowProbabilityPlayer() {
        // Player 0 can only shoot (0.02) or pass to player 1 (0.02)
        // Player 1 can shoot (0.85)
        double[][] W = {
            {0.02, 0.02},
            {0.02, 0.85}
        };
        WorldCupShooting g = new WorldCupShooting(W);

        // Player 1 shoots: max = 0.85
        // Player 0 passes to player 1: 0.02 * 0.85 = 0.017. 
        // Or player 0 shoots: 0.02. (0.02 > 0.017, so SHOOT)
        assertEquals(0.02, g.maxScoringProbability(0), EPS);  // shoots
        assertEquals(0.85, g.maxScoringProbability(1), EPS);  // shoots
        assertEquals(WorldCupShooting.SHOOT, g.optimalAction(0));
        assertEquals(WorldCupShooting.SHOOT, g.optimalAction(1));
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "Shooting must be chosen when it beats all passing options", on = TestResultStatus.FAIL)
    public void testShootingBeatsPassing() {
        // Player 0 can shoot (92%) or pass to player 1 (80%),
        // but player 1 only has a 60% shot → passing yields 0.80 × 0.60 = 0.48 < 0.92
        double[][] W = {
            {0.92, 0.80},
            {0.01, 0.60}
        };
        WorldCupShooting g = new WorldCupShooting(W);

        assertEquals(WorldCupShooting.SHOOT, g.optimalAction(0));
        assertEquals(0.92, g.maxScoringProbability(0), EPS);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "Passing must be chosen when the chain beats a direct shot", on = TestResultStatus.FAIL)
    public void testPassingBeatsDirectShot() {
        // Player 0: shoot 30%, pass to 1 with 95%
        // Player 1: shoot 85%
        // Passing: 0.95 × 0.85 = 0.8075 > 0.30
        double[][] W = {
            {0.30, 0.95},
            {0.01, 0.85}
        };
        WorldCupShooting g = new WorldCupShooting(W);

        assertEquals(1, g.optimalAction(0));
        assertEquals(0.8075, g.maxScoringProbability(0), EPS);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "Consistency check: probability of player i must equal W[i][action] × probability of action target", on = TestResultStatus.FAIL)
    public void testConsistency() {
        WorldCupShooting g = buildFrance();
        double[][] W = {
            {0.01, 0.90, 0.01, 0.01},
            {0.01, 0.01, 0.80, 0.50},
            {0.01, 0.01, 0.40, 0.85},
            {0.01, 0.01, 0.01, 0.80}
        };
        for (int i = 0; i < 4; i++) {
            int action = g.optimalAction(i);
            double expected;
            if (action == WorldCupShooting.SHOOT) {
                expected = W[i][i]; // shoot probability
            } else {
                expected = W[i][action] * g.maxScoringProbability(action);
            }
            assertEquals(expected, g.maxScoringProbability(i), EPS,
                    "Probability mismatch for player " + i);
        }
    }

    // ── hidden tests ──────────────────────────────────────────────────────────

    // BEGIN STRIP

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "Algorithm must choose the globally optimal chain, not a greedy local maximum", on = TestResultStatus.FAIL)
    public void testGlobalOptimumNotGreedy() {
        // Greedy would pass from 0 to 1 (highest W[0][j]=0.85),
        // but the globally optimal path is 0 → 2 → 3:
        //   0→1→shoot:  0.85 × 0.40 = 0.34
        //   0→2→3:       0.60 × 0.85 × 0.95 = 0.4845  ← optimal
        double[][] W = {
            {0.01, 0.85, 0.60, 0.01},
            {0.01, 0.40, 0.01, 0.01},
            {0.01, 0.01, 0.01, 0.85},
            {0.01, 0.01, 0.01, 0.95}
        };
        WorldCupShooting g = new WorldCupShooting(W);

        assertEquals(2, g.optimalAction(0), "Should pass to player 2, not greedy player 1");
        assertEquals(0.4845, g.maxScoringProbability(0), EPS);
    }

    @Test
    @Grade(value = 2, cpuTimeout = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "Algorithm is too slow or does not return the globally optimal probabilities on large inputs", on = TestResultStatus.FAIL)
    public void testLargeRandom() {
        // n=300: dense random matrix, verify consistency of results
        int n = 300;
        double[][] W = new double[n][n];
        java.util.Random rng = new java.util.Random(20260709L);

        // Each player has a small shot probability and random pass probabilities
        for (int i = 0; i < n; i++) {
            W[i][i] = Math.max(0.01, rng.nextDouble() * 0.3); // shoot: 1..30%
            for (int j = 0; j < n; j++) {
                if (j != i) {
                    if (rng.nextDouble() < 0.4) { // 40% chance an edge exists
                        W[i][j] = rng.nextDouble() * 0.9 + 0.05; // pass: 5..95%
                    } else {
                        W[i][j] = 0.01;
                    }
                }
            }
        }

        WorldCupShooting g = new WorldCupShooting(W);

        // Verify global optimality using Bellman equations.
        // If P[i] satisfies all relaxation inequalities (P[i] >= W[i][j]*P[j] and P[i] >= W[i][i])
        // and achieves equality for its chosen action, it is guaranteed to be the globally optimal probability.
        for (int i = 0; i < n; i++) {
            double p = g.maxScoringProbability(i);
            assertTrue(p >= 0.0 && p <= 1.0 + 1e-9, "Probability out of range for player " + i);
            
            // Check direct shot inequality
            assertTrue(p >= W[i][i] - 1e-9, "Probability for player " + i + " is less than their direct shot probability");
            
            // Check passing inequalities
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    double passProb = W[i][j] * g.maxScoringProbability(j);
                    assertTrue(p >= passProb - 1e-9, "Probability for player " + i + " is less than passing to player " + j);
                }
            }
            
            // Check equality for the chosen action
            int action = g.optimalAction(i);
            double actualActionProb = (action == WorldCupShooting.SHOOT)
                    ? W[i][i]
                    : W[i][action] * g.maxScoringProbability(action);
            
            assertEquals(actualActionProb, p, 1e-9, "The chosen action does not yield the reported probability for player " + i);
        }
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "1×1 matrix (single player) should just shoot", on = TestResultStatus.FAIL)
    public void testSinglePlayer() {
        double[][] W = {{0.87}};
        WorldCupShooting g = new WorldCupShooting(W);
        assertEquals(WorldCupShooting.SHOOT, g.optimalAction(0));
        assertEquals(0.87, g.maxScoringProbability(0), EPS);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "The returned probability must be the MAXIMUM over all actions, not just shooting", on = TestResultStatus.FAIL)
    public void testMaximality() {
        // Build a scenario where the correct action must be non-trivially chosen
        // Player 0 can shoot (15%) or pass to 1 (85%), 2 (75%), 3 (65%)
        // Player 1 shoots 25%, player 2 shoots 35%, player 3 shoots 85%
        // Optimal from 0: pass to 3  → 0.65 × 0.85 = 0.5525
        double[][] W = {
            {0.15, 0.85, 0.75, 0.65},
            {0.01, 0.25, 0.01, 0.01},
            {0.01, 0.01, 0.35, 0.01},
            {0.01, 0.01, 0.01, 0.85}
        };
        WorldCupShooting g = new WorldCupShooting(W);

        assertEquals(3, g.optimalAction(0));
        assertEquals(0.5525, g.maxScoringProbability(0), EPS);

        // Every reported probability must be at least as good as shooting directly
        for (int i = 0; i < 4; i++) {
            assertTrue(g.maxScoringProbability(i) >= W[i][i] - EPS,
                    "Player " + i + " probability is below their direct shot probability");
        }
    }

    // END STRIP
}

