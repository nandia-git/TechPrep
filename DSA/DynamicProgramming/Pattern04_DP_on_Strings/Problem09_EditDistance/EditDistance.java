package DynamicProgramming.Pattern04_DP_on_Strings.Problem09_EditDistance;

import java.util.*;

/**
 * ============================================================================
 * Problem: Edit Distance (Levenshtein Distance)
 * LeetCode: 72 (Hard)
 * URL: https://leetcode.com/problems/edit-distance/
 * ============================================================================
 *
 * Description:
 * Given two strings word1 and word2, return the minimum number of operations
 * required to convert word1 to word2.
 *
 * You have the following three operations permitted on a word:
 * 1. Insert a character
 * 2. Delete a character
 * 3. Replace a character
 *
 * Complexity:
 * - Sol 1 (Recursion):                  Time: O(3^(m + n))           | Space: O(m + n)
 * - Sol 2 (Memoization):                Time: O(m * n)               | Space: O(m * n) + O(m + n)
 * - Sol 3 (2D Tabulation):              Time: O(m * n)               | Space: O(m * n)
 * - Sol 4 (2-Row Rolling DP):           Time: O(m * n)               | Space: O(min(m, n))
 * - Sol 5 (1D Single Array + prevDiag): Time: O(m * n)               | Space: O(min(m, n)) [Globally Optimal]
 *
 * where m = word1.length(), n = word2.length().
 * ============================================================================
 */
public class EditDistance {

    // ========================================================================
    // Solution 1: Pure Recursion (Top-Down, 0-Indexed)
    // ========================================================================
    public int minDistanceRecursion(String word1, String word2) {
        if (word1 == null || word2 == null) {
            return 0;
        }
        return editDistRec(word1.length() - 1, word2.length() - 1, word1, word2);
    }

    private int editDistRec(int i, int j, String s1, String s2) {
        // Base Case 1: s1 exhausted (i < 0) -> Must insert all remaining (j + 1) characters of s2 into s1
        if (i < 0) {
            return j + 1;
        }
        // Base Case 2: s2 exhausted (j < 0) -> Must delete all remaining (i + 1) characters of s1
        if (j < 0) {
            return i + 1;
        }

        // Choice 0: Characters match -> 0 cost, advance both pointers
        if (s1.charAt(i) == s2.charAt(j)) {
            return editDistRec(i - 1, j - 1, s1, s2);
        }

        // Characters do not match: Try all 3 operations and take minimum cost + 1
        // 1. Insert s2[j] into s1: s2[j] is matched, s1 pointer i stays at current position
        int insertCost = editDistRec(i, j - 1, s1, s2);

        // 2. Delete s1[i]: s1[i] removed, s1 pointer moves to i - 1, s2 pointer j stays
        int deleteCost = editDistRec(i - 1, j, s1, s2);

        // 3. Replace s1[i] with s2[j]: both characters matched, both pointers move to i - 1, j - 1
        int replaceCost = editDistRec(i - 1, j - 1, s1, s2);

        return 1 + Math.min(insertCost, Math.min(deleteCost, replaceCost));
    }

    // ========================================================================
    // Solution 2: Top-Down DP with Memoization (0-Indexed)
    // ========================================================================
    public int minDistanceMemo(String word1, String word2) {
        if (word1 == null || word2 == null) {
            return 0;
        }
        int m = word1.length();
        int n = word2.length();
        if (m == 0) return n;
        if (n == 0) return m;

        int[][] dp = new int[m][n];
        for (int[] row : dp) {
            Arrays.fill(row, -1);
        }
        return editDistMemo(m - 1, n - 1, word1, word2, dp);
    }

    private int editDistMemo(int i, int j, String s1, String s2, int[][] dp) {
        if (i < 0) {
            return j + 1;
        }
        if (j < 0) {
            return i + 1;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        if (s1.charAt(i) == s2.charAt(j)) {
            dp[i][j] = editDistMemo(i - 1, j - 1, s1, s2, dp);
        } else {
            int insertOp = editDistMemo(i, j - 1, s1, s2, dp);
            int deleteOp = editDistMemo(i - 1, j, s1, s2, dp);
            int replaceOp = editDistMemo(i - 1, j - 1, s1, s2, dp);

            dp[i][j] = 1 + Math.min(insertOp, Math.min(deleteOp, replaceOp));
        }

        return dp[i][j];
    }

    // ========================================================================
    // Solution 3: Bottom-Up 2D Tabulation (1-Indexed Coordinate Shift)
    // ========================================================================
    public int minDistanceTabulation(String word1, String word2) {
        if (word1 == null || word2 == null) {
            return 0;
        }
        int m = word1.length();
        int n = word2.length();

        // dp[i][j] = min operations to convert word1[0...i-1] to word2[0...j-1]
        int[][] dp = new int[m + 1][n + 1];

        // Base Case 1: Empty word1 to word2[0...j-1] requires j insertions
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }
        // Base Case 2: word1[0...i-1] to empty word2 requires i deletions
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    int insertOp = dp[i][j - 1];      // Insert from left
                    int deleteOp = dp[i - 1][j];      // Delete from top
                    int replaceOp = dp[i - 1][j - 1]; // Replace from diagonal
                    dp[i][j] = 1 + Math.min(insertOp, Math.min(deleteOp, replaceOp));
                }
            }
        }

        return dp[m][n];
    }

    // ========================================================================
    // Solution 4: Space-Optimized DP (2-Row Rolling Arrays)
    // Space: O(min(m, n))
    // ========================================================================
    public int minDistanceSpaceOptimized2Rows(String word1, String word2) {
        if (word1 == null || word2 == null) {
            return 0;
        }
        // Asymmetry optimization: Ensure inner loop runs on the shorter string
        if (word1.length() < word2.length()) {
            return minDistanceSpaceOptimized2Rows(word2, word1);
        }

        int m = word1.length();
        int n = word2.length();

        int[] prev = new int[n + 1];
        for (int j = 0; j <= n; j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= m; i++) {
            int[] curr = new int[n + 1];
            curr[0] = i; // Base case: converting prefix of length i to empty string takes i deletions

            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    curr[j] = prev[j - 1];
                } else {
                    int insertOp = curr[j - 1];
                    int deleteOp = prev[j];
                    int replaceOp = prev[j - 1];
                    curr[j] = 1 + Math.min(insertOp, Math.min(deleteOp, replaceOp));
                }
            }
            prev = curr;
        }

        return prev[n];
    }

    // ========================================================================
    // Solution 5: Globally Optimal 1D Single Array DP with prevDiag
    // Space: O(min(m, n)) using a single 1D array of size min(m, n) + 1
    // ========================================================================
    public int minDistanceOptimal1D(String word1, String word2) {
        if (word1 == null || word2 == null) {
            return 0;
        }
        // Always optimize space by keeping the shorter string on columns
        if (word1.length() < word2.length()) {
            return minDistanceOptimal1D(word2, word1);
        }

        int m = word1.length();
        int n = word2.length();

        int[] dp = new int[n + 1];
        for (int j = 0; j <= n; j++) {
            dp[j] = j;
        }

        for (int i = 1; i <= m; i++) {
            // prevDiag preserves dp[i-1][j-1] before dp[j-1] gets overwritten in this row
            int prevDiag = dp[0];
            dp[0] = i; // Base case for row i (i deletions)

            for (int j = 1; j <= n; j++) {
                int temp = dp[j]; // Save dp[i-1][j] for next column's prevDiag
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[j] = prevDiag;
                } else {
                    int insertOp = dp[j - 1];  // dp[j-1] is already updated for row i
                    int deleteOp = dp[j];      // dp[j] still holds value from row i-1
                    int replaceOp = prevDiag;  // held from previous iteration
                    dp[j] = 1 + Math.min(insertOp, Math.min(deleteOp, replaceOp));
                }
                prevDiag = temp;
            }
        }

        return dp[n];
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public int minDistanceWithTrace(String word1, String word2) {
        System.out.println("======================================================================");
        System.out.println("Visual Trace: minDistance(\"" + word1 + "\", \"" + word2 + "\")");
        System.out.println("======================================================================");

        int m = word1 == null ? 0 : word1.length();
        int n = word2 == null ? 0 : word2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }

        System.out.println("Step-by-step DP Table Construction (Levenshtein Distance Grid):");
        System.out.print("       eps ");
        for (int j = 0; j < n; j++) {
            System.out.printf("%3c", word2.charAt(j));
        }
        System.out.println();

        System.out.print(" eps: ");
        for (int j = 0; j <= n; j++) {
            System.out.printf("%3d", dp[0][j]);
        }
        System.out.println();

        for (int i = 1; i <= m; i++) {
            char c1 = word1.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                char c2 = word2.charAt(j - 1);
                if (c1 == c2) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    int insertOp = dp[i][j - 1];
                    int deleteOp = dp[i - 1][j];
                    int replaceOp = dp[i - 1][j - 1];
                    dp[i][j] = 1 + Math.min(insertOp, Math.min(deleteOp, replaceOp));
                }
            }

            System.out.printf("%3c: ", c1);
            for (int j = 0; j <= n; j++) {
                System.out.printf("%3d", dp[i][j]);
            }
            System.out.println();
        }

        System.out.println("\nFinal Result = dp[" + m + "][" + n + "] = " + dp[m][n]);
        System.out.println("======================================================================\n");
        return dp[m][n];
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        EditDistance solver = new EditDistance();

        // 1. Run visual trace for standard interview examples
        solver.minDistanceWithTrace("horse", "ros");
        solver.minDistanceWithTrace("intention", "execution");

        // 2. Comprehensive Test Suite
        TestCase[] testCases = new TestCase[] {
            new TestCase("LeetCode Example 1: horse -> ros", "horse", "ros", 3),
            new TestCase("LeetCode Example 2: intention -> execution", "intention", "execution", 5),
            new TestCase("Both Empty Strings: \"\" -> \"\"", "", "", 0),
            new TestCase("Source Empty (Insert all): \"\" -> \"abc\"", "", "abc", 3),
            new TestCase("Target Empty (Delete all): \"abc\" -> \"\"", "abc", "", 3),
            new TestCase("Identical Strings: leetcode -> leetcode", "leetcode", "leetcode", 0),
            new TestCase("Single Character Match: a -> a", "a", "a", 0),
            new TestCase("Single Character Substitution: a -> b", "a", "b", 1),
            new TestCase("Single Character Insertion: a -> ab", "a", "ab", 1),
            new TestCase("Single Character Deletion: ab -> a", "ab", "a", 1),
            new TestCase("Completely Disjoint: abc -> def", "abc", "def", 3),
            new TestCase("Completely Reversed: abc -> cba", "abc", "cba", 2),
            new TestCase("Transposition adjacent: ab -> ba", "ab", "ba", 2),
            new TestCase("Classic NLP: kitten -> sitting", "kitten", "sitting", 3),
            new TestCase("Asymmetric Lengths: a -> abcdef", "a", "abcdef", 5)
        };

        System.out.println("------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-4s | %-45s | %-12s | %-12s | %-8s | %-8s | %-6s%n",
                "#", "Test Description", "word1", "word2", "Expected", "Actual", "Status");
        System.out.println("------------------------------------------------------------------------------------------------------------------");

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : testCases) {
            int rMemo = solver.minDistanceMemo(tc.word1, tc.word2);
            int rTab = solver.minDistanceTabulation(tc.word1, tc.word2);
            int rOpt2 = solver.minDistanceSpaceOptimized2Rows(tc.word1, tc.word2);
            int rOpt1 = solver.minDistanceOptimal1D(tc.word1, tc.word2);

            boolean match = (rMemo == tc.expected)
                    && (rTab == tc.expected)
                    && (rOpt2 == tc.expected)
                    && (rOpt1 == tc.expected);

            if (match) {
                passed++;
            }

            String status = match ? "[PASS]" : "[FAIL]";
            String s1Display = tc.word1.isEmpty() ? "\"\"" : tc.word1;
            String s2Display = tc.word2.isEmpty() ? "\"\"" : tc.word2;

            System.out.printf("%-4d | %-45s | %-12s | %-12s | %-8d | %-8d | %-6s%n",
                    testIndex++, tc.description, s1Display, s2Display, tc.expected, rOpt1, status);
        }

        System.out.println("------------------------------------------------------------------------------------------------------------------");
        System.out.printf("Test Results: %d / %d Passed (%.1f%%)%n",
                passed, testCases.length, (100.0 * passed / testCases.length));
        System.out.println("------------------------------------------------------------------------------------------------------------------");

        if (passed == testCases.length) {
            System.out.println("ALL TESTS PASSED! SDE-3 Bar Raiser Verification Complete.");
        } else {
            System.err.println("SOME TESTS FAILED! Review implementation.");
        }
    }

    private static class TestCase {
        String description;
        String word1;
        String word2;
        int expected;

        TestCase(String description, String word1, String word2, int expected) {
            this.description = description;
            this.word1 = word1;
            this.word2 = word2;
            this.expected = expected;
        }
    }
}
