package DynamicProgramming.Pattern04_DP_on_Strings.Problem08_DistinctSubsequences;

import java.util.*;

/**
 * ============================================================================
 * Problem: Distinct Subsequences
 * LeetCode: 115 (Hard)
 * URL: https://leetcode.com/problems/distinct-subsequences/
 * ============================================================================
 *
 * Description:
 * Given two strings s and t, return the number of distinct subsequences of s
 * which equals t.
 *
 * The test cases are generated so that the answer fits on a 32-bit signed integer.
 *
 * Complexity:
 * - Sol 1 (Recursion):           Time: O(2^m)                | Space: O(m)
 * - Sol 2 (Memoization):         Time: O(m * n)              | Space: O(m * n) + O(m)
 * - Sol 3 (2D Tabulation):       Time: O(m * n)              | Space: O(m * n)
 * - Sol 4 (2-Row Rolling DP):    Time: O(m * n)              | Space: O(n)
 * - Sol 5 (1D Single Array DP):  Time: O(m * n)              | Space: O(n) [Globally Optimal]
 * - Sol 6 (Sparse Occurrence):   Time: O(m * |indices|)      | Space: O(n + |sigma|)
 *
 * where m = s.length(), n = t.length().
 * ============================================================================
 */
public class DistinctSubsequences {

    // ========================================================================
    // Solution 1: Pure Recursion (Top-Down, 0-Indexed)
    // ========================================================================
    public int numDistinctRecursion(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) {
            return 0;
        }
        return countRecursive(s.length() - 1, t.length() - 1, s, t);
    }

    private int countRecursive(int i, int j, String s, String t) {
        // Base Case 1: Target string t is completely matched
        if (j < 0) {
            return 1;
        }
        // Base Case 2: Source string s is exhausted but target t still has unmatched characters
        if (i < 0) {
            return 0;
        }

        // Choice 1: Characters match -> We can either USE s[i] to match t[j] OR SKIP s[i]
        if (s.charAt(i) == t.charAt(j)) {
            return countRecursive(i - 1, j - 1, s, t) + countRecursive(i - 1, j, s, t);
        } else {
            // Choice 2: Characters do not match -> Must SKIP s[i]
            return countRecursive(i - 1, j, s, t);
        }
    }

    // ========================================================================
    // Solution 2: Top-Down DP with Memoization (0-Indexed)
    // ========================================================================
    public int numDistinctMemo(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) {
            return 0;
        }
        int m = s.length();
        int n = t.length();
        int[][] memo = new int[m][n];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }
        return countMemo(m - 1, n - 1, s, t, memo);
    }

    private int countMemo(int i, int j, String s, String t, int[][] memo) {
        if (j < 0) {
            return 1;
        }
        if (i < 0) {
            return 0;
        }
        if (memo[i][j] != -1) {
            return memo[i][j];
        }

        if (s.charAt(i) == t.charAt(j)) {
            memo[i][j] = countMemo(i - 1, j - 1, s, t, memo) + countMemo(i - 1, j, s, t, memo);
        } else {
            memo[i][j] = countMemo(i - 1, j, s, t, memo);
        }

        return memo[i][j];
    }

    // ========================================================================
    // Solution 3: Bottom-Up 2D Tabulation (1-Indexed Coordinate Shift)
    // ========================================================================
    public int numDistinctTabulation(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) {
            return 0;
        }
        int m = s.length();
        int n = t.length();

        // dp[i][j] stores the number of distinct subsequences of s[0...i-1] matching t[0...j-1]
        int[][] dp = new int[m + 1][n + 1];

        // Base Case 1: When target t is empty (j = 0), exactly 1 subsequence matches (empty string)
        for (int i = 0; i <= m; i++) {
            dp[i][0] = 1;
        }
        // Base Case 2: When source s is empty (i = 0) and target t is non-empty (j > 0), 0 matches
        for (int j = 1; j <= n; j++) {
            dp[0][j] = 0;
        }

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    // Match: pick current character + skip current character
                    dp[i][j] = dp[i - 1][j - 1] + dp[i - 1][j];
                } else {
                    // Mismatch: skip current character
                    dp[i][j] = dp[i - 1][j];
                }
            }
        }

        return dp[m][n];
    }

    // ========================================================================
    // Solution 4: Space-Optimized DP (2-Row Rolling Arrays)
    // ========================================================================
    public int numDistinctSpaceOptimized2Rows(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) {
            return 0;
        }
        int m = s.length();
        int n = t.length();

        int[] prev = new int[n + 1];
        prev[0] = 1; // Empty target matches any source prefix

        for (int i = 1; i <= m; i++) {
            int[] curr = new int[n + 1];
            curr[0] = 1; // Empty target matches any source prefix

            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    curr[j] = prev[j - 1] + prev[j];
                } else {
                    curr[j] = prev[j];
                }
            }
            prev = curr;
        }

        return prev[n];
    }

    // ========================================================================
    // Solution 5: Globally Optimal 1D Single Array DP (Reverse Traversal)
    // ========================================================================
    public int numDistinctOptimal1D(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) {
            return 0;
        }
        int m = s.length();
        int n = t.length();

        // 1D DP array of size n + 1
        int[] dp = new int[n + 1];
        dp[0] = 1; // Base case: empty target string

        for (int i = 1; i <= m; i++) {
            char sc = s.charAt(i - 1);
            // CRITICAL INVARIANT: Traverse j backwards from n down to 1!
            // When calculating dp[j], dp[j - 1] still holds the value from row i - 1.
            // If sc != t[j - 1], dp[j] remains dp[j] (unchanged), so no work is needed!
            for (int j = n; j >= 1; j--) {
                if (sc == t.charAt(j - 1)) {
                    dp[j] = dp[j] + dp[j - 1];
                }
            }
        }

        return dp[n];
    }

    // ========================================================================
    // Solution 6: Sparse Occurrence-Map Optimization
    // Precomputes positions of characters in target t. For characters not in t,
    // this avoids scanning useless j iterations entirely!
    // ========================================================================
    public int numDistinctSparse(String s, String t) {
        if (s == null || t == null || s.length() < t.length()) {
            return 0;
        }
        int m = s.length();
        int n = t.length();

        // Map each character in t to a list of 1-based indices (in descending order)
        @SuppressWarnings("unchecked")
        List<Integer>[] pos = new ArrayList[256];
        for (int j = n; j >= 1; j--) {
            char tc = t.charAt(j - 1);
            if (pos[tc] == null) {
                pos[tc] = new ArrayList<>();
            }
            pos[tc].add(j); // Natural descending order because j decreases from n to 1
        }

        int[] dp = new int[n + 1];
        dp[0] = 1;

        for (int i = 0; i < m; i++) {
            char sc = s.charAt(i);
            if (sc < 256 && pos[sc] != null) {
                for (int j : pos[sc]) {
                    dp[j] = dp[j] + dp[j - 1];
                }
            }
        }

        return dp[n];
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public int numDistinctWithTrace(String s, String t) {
        System.out.println("======================================================================");
        System.out.println("Visual Trace: numDistinct(\"" + s + "\", \"" + t + "\")");
        System.out.println("======================================================================");

        if (s == null || t == null || s.length() < t.length()) {
            System.out.println("Early exit: s.length() < t.length() -> return 0\n");
            return 0;
        }

        int m = s.length();
        int n = t.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            dp[i][0] = 1;
        }

        System.out.println("Step-by-step DP Table Construction:");
        System.out.print("       eps ");
        for (int j = 0; j < n; j++) {
            System.out.printf("%3c", t.charAt(j));
        }
        System.out.println();

        System.out.print(" eps: ");
        for (int j = 0; j <= n; j++) {
            System.out.printf("%3d", dp[0][j]);
        }
        System.out.println();

        for (int i = 1; i <= m; i++) {
            char sc = s.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                char tc = t.charAt(j - 1);
                if (sc == tc) {
                    dp[i][j] = dp[i - 1][j - 1] + dp[i - 1][j];
                } else {
                    dp[i][j] = dp[i - 1][j];
                }
            }

            System.out.printf("%3c: ", sc);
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
        DistinctSubsequences solver = new DistinctSubsequences();

        // 1. Run visual trace for standard interview example
        solver.numDistinctWithTrace("rabbbit", "rabbit");
        solver.numDistinctWithTrace("babgbag", "bag");

        // 2. Comprehensive Test Suite
        TestCase[] testCases = new TestCase[] {
            new TestCase("LeetCode Example 1: rabbbit -> rabbit", "rabbbit", "rabbit", 3),
            new TestCase("LeetCode Example 2: babgbag -> bag", "babgbag", "bag", 5),
            new TestCase("Single Character Match: a -> a", "a", "a", 1),
            new TestCase("Single Character Mismatch: a -> b", "a", "b", 0),
            new TestCase("Target Longer than Source: cat -> caterpillar", "cat", "caterpillar", 0),
            new TestCase("Identical Strings: leetcode -> leetcode", "leetcode", "leetcode", 1),
            new TestCase("All Same Chars (5 choose 2 = 10): aaaaa -> aa", "aaaaa", "aa", 10),
            new TestCase("All Same Chars (4 choose 3 = 4): aaaa -> aaa", "aaaa", "aaa", 4),
            new TestCase("Disjoint Character Sets: abcdef -> xyz", "abcdef", "xyz", 0),
            new TestCase("Repeated Pattern: ananas -> ana", "ananas", "ana", 4),
            new TestCase("Empty Target: abc -> \"\"", "abc", "", 1),
            new TestCase("Both Strings Empty: \"\" -> \"\"", "", "", 1),
            new TestCase("Source Empty, Non-empty Target: \"\" -> a", "", "a", 0),
            new TestCase("Repeated Source Single Target: ccc -> c", "ccc", "c", 3),
            new TestCase("Double Letter Overlap: ddd -> dd", "ddd", "dd", 3)
        };

        System.out.println("------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-4s | %-45s | %-12s | %-12s | %-8s | %-8s | %-6s%n",
                "#", "Test Description", "Source (s)", "Target (t)", "Expected", "Actual", "Status");
        System.out.println("------------------------------------------------------------------------------------------------------------------");

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : testCases) {
            int rMemo = solver.numDistinctMemo(tc.s, tc.t);
            int rTab = solver.numDistinctTabulation(tc.s, tc.t);
            int rOpt2 = solver.numDistinctSpaceOptimized2Rows(tc.s, tc.t);
            int rOpt1 = solver.numDistinctOptimal1D(tc.s, tc.t);
            int rSparse = solver.numDistinctSparse(tc.s, tc.t);

            boolean match = (rMemo == tc.expected)
                    && (rTab == tc.expected)
                    && (rOpt2 == tc.expected)
                    && (rOpt1 == tc.expected)
                    && (rSparse == tc.expected);

            if (match) {
                passed++;
            }

            String status = match ? "[PASS]" : "[FAIL]";
            String sDisplay = tc.s.isEmpty() ? "\"\"" : tc.s;
            String tDisplay = tc.t.isEmpty() ? "\"\"" : tc.t;

            System.out.printf("%-4d | %-45s | %-12s | %-12s | %-8d | %-8d | %-6s%n",
                    testIndex++, tc.description, sDisplay, tDisplay, tc.expected, rOpt1, status);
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
        String s;
        String t;
        int expected;

        TestCase(String description, String s, String t, int expected) {
            this.description = description;
            this.s = s;
            this.t = t;
            this.expected = expected;
        }
    }
}
