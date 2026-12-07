package sorting;

import org.javagrader.Grade;
import org.javagrader.GradeFeedback;
import org.javagrader.TestResultStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for WorldCupLeaderboard.
 *
 * Grading breakdown (total 10 points):
 *   ── RemoveLeader + Sink Correctness (30%) + Complexity (20%) ─ 5 pts ────────
 *   testRemoveLeaderCorrectness    3 pts
 *   testRemoveLeaderComplexity     2 pts
 *   ── UpdateScore Correctness (30%) + Complexity (20%) ── 5 pts ────────
 *   testUpdateScoreCorrectness    3 pts
 *   testUpdateScoreComplexity     2 pts
 *
 */
@Grade
public class WorldCupLeaderboardTest {

    // ══════════════════════════════════════════════════════════════════
    // RemoveLeader + Sink correctness (3 pts)
    // ══════════════════════════════════════════════════════════════════

    @Test
    @Grade(value = 3, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "removeLeader is incorrect (fails to properly sink elements or update structures)", on = TestResultStatus.FAIL)
    public void testRemoveLeaderCorrectness() {
        WorldCupLeaderboard board = new WorldCupLeaderboard(4);
        board.insert("France",    10);
        board.insert("Spain",      4);
        board.insert("Argentina",  2);
        board.insert("Morocco",    1);
        
        // Verify duplicate insertion throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> board.insert("France", 5), "Should throw IllegalArgumentException when inserting existing team");

        assertEquals("France", board.leader());
        
        // Remove the leader
        assertEquals("France", board.removeLeader()); 
        assertEquals("Spain", board.leader());
        assertEquals(4, board.leaderScore());
        assertEquals(3, board.size());
        
        // Remove the rest
        assertEquals("Spain", board.removeLeader());
        assertEquals("Argentina", board.removeLeader());
        assertEquals("Morocco", board.leader());
        assertEquals(1, board.leaderScore());
        assertEquals("Morocco", board.removeLeader());
        assertNull(board.leader());
        assertEquals(0, board.size());
        
        // Empty board
        assertNull(board.removeLeader());
    }

    // ══════════════════════════════════════════════════════════════════
    // UpdateScore correctness (3 pts)
    // ══════════════════════════════════════════════════════════════════

    @Test
    @Grade(value = 3, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "updateScore is incorrect. Check that it correctly delegates to swim and sink.", on = TestResultStatus.FAIL)
    public void testUpdateScoreCorrectness() {
        WorldCupLeaderboard board = new WorldCupLeaderboard(8);
        board.insert("France",    10);
        board.insert("Argentina", 20);
        board.insert("Morocco",   30);
        board.insert("Spain",     40);

        assertEquals("Spain", board.leader());
        assertEquals(40, board.leaderScore()); 
        
        board.updateScore("France", 45); // France -> 45
        assertEquals("France", board.leader());
        assertEquals(45, board.leaderScore()); 
        
        board.updateScore("Argentina", 46); // Argentina -> 46
        assertEquals("Argentina", board.leader());
        assertEquals(46, board.leaderScore());
        
        board.updateScore("Argentina", 25); // Argentina -> 25 (Leader reverts to France at 45)
        assertEquals("France", board.leader());
        assertEquals(45, board.leaderScore());
        
        board.updateScore("France", 5); // France -> 5 (Leader reverts to Spain at 40)
        assertEquals("Spain", board.leader());
        assertEquals(40, board.leaderScore());
        
        board.updateScore("Morocco", 50); // Morocco -> 50
        assertEquals("Morocco", board.leader());
        assertEquals(50, board.leaderScore());
        
        board.updateScore("Spain", 55); // Spain -> 55
        assertEquals("Spain", board.leader());
        assertEquals(55, board.leaderScore());
    }

    // ══════════════════════════════════════════════════════════════════
    // Hidden tests (Complexity) - 4 pts
    // ══════════════════════════════════════════════════════════════════

    // BEGIN STRIP

    @Test
    @Grade(value = 2, cpuTimeout = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "removeLeader is too slow – it must run in O(log n), or it is completely broken.", on = TestResultStatus.FAIL)
    public void testRemoveLeaderComplexity() {
        // First verify correctness (if broken, fails immediately)
        WorldCupLeaderboard boardCheck = new WorldCupLeaderboard(4);
        boardCheck.insert("A", 10);
        boardCheck.insert("B", 5);
        boardCheck.insert("C", 3);
        assertEquals("A", boardCheck.removeLeader()); // B (5) becomes leader.
        assertEquals("B", boardCheck.leader());
        assertEquals(5, boardCheck.leaderScore());

        // Then verify complexity
        int n = 10_000;
        WorldCupLeaderboard board = new WorldCupLeaderboard(n);
        String[] teams = new String[n];
        for (int i = 0; i < n; i++) {
            teams[i] = "Team_" + i;
            board.insert(teams[i], i); // Increasing initial scores so Team_{n-1} is leader
        }
        for (int op = n - 1; op >= 0; op--) {
            assertEquals("Team_" + op, board.removeLeader());
        }
        assertEquals(0, board.size());
    }

    @Test
    @Grade(value = 2, cpuTimeout = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "updateScore is too slow (must be O(log n)) or incorrect", on = TestResultStatus.FAIL)
    public void testUpdateScoreComplexity() {
        // First verify correctness on small inputs
        int nSmall = 20;
        Random rng = new Random(20260709L);
        String[] teamsSmall = new String[nSmall];
        int[] ref = new int[nSmall];
        WorldCupLeaderboard boardSmall = new WorldCupLeaderboard(nSmall);

        for (int i = 0; i < nSmall; i++) {
            teamsSmall[i] = "Team_" + i;
            ref[i]   = rng.nextInt(10);
            boardSmall.insert(teamsSmall[i], ref[i]);
        }
        for (int round = 0; round < 200; round++) {
            int idx  = rng.nextInt(nSmall);
            // Positive updates
            ref[idx] += rng.nextInt(10); 
            boardSmall.updateScore(teamsSmall[idx], ref[idx]);
            int maxRefScore = ref[0];
            for (int i = 1; i < nSmall; i++) {
                if (ref[i] > maxRefScore) maxRefScore = ref[i];
            }
            assertEquals(maxRefScore, boardSmall.leaderScore(), "leaderScore() wrong after round " + round);
            boolean found = false;
            for (int i = 0; i < nSmall; i++) {
                if (teamsSmall[i].equals(boardSmall.leader()) && ref[i] == maxRefScore) {
                    found = true;
                    break;
                }
            }
            assertTrue(found, "leader() wrong after round " + round);
        }

        // Then verify complexity
        int n = 10_000;
        String[] teams = new String[n];
        int[] largeRef = new int[n];
        WorldCupLeaderboard board = new WorldCupLeaderboard(n);

        int currentMax = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            teams[i] = "Team_" + i;
            largeRef[i] = rng.nextInt(1000);
            board.insert(teams[i], largeRef[i]);
            if (largeRef[i] > currentMax) {
                currentMax = largeRef[i];
            }
        }

        // Wave 1: Positive updates (increases only)
        for (int op = 0; op < 50_000; op++) {
            int idx = rng.nextInt(n);
            largeRef[idx] += rng.nextInt(10);
            board.updateScore(teams[idx], largeRef[idx]);
            if (largeRef[idx] > currentMax) {
                currentMax = largeRef[idx];
            }
            assertEquals(currentMax, board.leaderScore());
        }

        // Wave 2: Negative updates (decreases only)
        for (int op = 0; op < 50_000; op++) {
            int idx = rng.nextInt(n);
            largeRef[idx] -= rng.nextInt(10);
            board.updateScore(teams[idx], largeRef[idx]);
        }
        
        // Final O(n) check for wave 2
        int finalMax = largeRef[0];
        for (int i = 1; i < n; i++) {
            if (largeRef[i] > finalMax) {
                finalMax = largeRef[i];
            }
        }
        assertEquals(finalMax, board.leaderScore());

        assertTrue(board.size() > 0);
        assertNotNull(board.leader());
    }

    // END STRIP
}
