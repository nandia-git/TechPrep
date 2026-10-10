package DynamicProgramming.Pattern04_DP_on_Strings.Problem10_WildcardMatching;

import java.util.*;

/**
 * ============================================================================
 * Problem: Wildcard Matching
 * LeetCode: 44 (Hard)
 * URL: https://leetcode.com/problems/wildcard-matching/
 * ============================================================================
 *
 * Description:
 * Given an input string (s) and a pattern (p), implement wildcard pattern
 * matching with support for '?' and '*' where:
 * - '?' Matches any single character.
 * - '*' Matches any sequence of characters (including the empty sequence).
 *
 * The matching should cover the entire input string (not partial).
 *
 * Complexity:
 * - Sol 1 (Recursion):                  Time: O(2^(m + n))           | Space: O(m + n)
 * - Sol 2 (Memoization):                Time: O(m * n)               | Space: O(m * n) + O(m + n)
 * - Sol 3 (2D Tabulation):              Time: O(m * n)               | Space: O(m * n)
 * - Sol 4 (2-Row Rolling DP):           Time: O(m * n)               | Space: O(n)
 * - Sol 5 (1D Single Array + prevDiag): Time: O(m * n)               | Space: O(n)
 * - Sol 6 (Greedy Two Pointers):        Time: O(m * n) worst, O(m) avg | Space: O(1) [Globally Optimal]
 *
 * where m = s.length(), n = p.length().
 * ============================================================================
 */
public class WildcardMatching {

    // ========================================================================
    // Solution 1: Pure Recursion (Top-Down, 0-Indexed)
    // ========================================================================
    public boolean isMatchRecursion(String s, String p) {
        if (s == null || p == null) {
            return false;
        }
        return matchRec(s.length() - 1, p.length() - 1, s, p);
    }

    private boolean matchRec(int i, int j, String s, String p) {
        // Base Case 1: Both strings exhausted -> Full match
        if (i < 0 && j < 0) {
            return true;
        }
        // Base Case 2: Pattern exhausted, but source string still has characters -> Cannot match
        if (j < 0) {
            return false;
        }
        // Base Case 3: Source string exhausted, but pattern remains
        // Only matches if all remaining pattern characters are '*' (matches empty string)
        if (i < 0) {
            for (int k = 0; k <= j; k++) {
                if (p.charAt(k) != '*') {
                    return false;
                }
            }
            return true;
        }

        char sc = s.charAt(i);
        char pc = p.charAt(j);

        // Choice 1: Characters match directly OR pattern has '?'
        if (sc == pc || pc == '?') {
            return matchRec(i - 1, j - 1, s, p);
        }

        // Choice 2: Pattern has '*'
        // Sub-choice A: '*' matches 0 characters -> advance pattern pointer j - 1
        // Sub-choice B: '*' matches 1 or more characters -> consume s[i], keep pattern pointer j
        if (pc == '*') {
            return matchRec(i, j - 1, s, p) || matchRec(i - 1, j, s, p);
        }

        // Choice 3: Definite mismatch
        return false;
    }

    // ========================================================================
    // Solution 2: Top-Down DP with Memoization (0-Indexed)
    // ========================================================================
    public boolean isMatchMemo(String s, String p) {
        if (s == null || p == null) {
            return false;
        }
        int m = s.length();
        int n = p.length();

        // 0 = unvisited, 1 = true, 2 = false
        int[][] memo = new int[m + 1][n + 1];
        return matchMemo(m, n, s, p, memo);
    }

    private boolean matchMemo(int i, int j, String s, String p, int[][] memo) {
        if (memo[i][j] != 0) {
            return memo[i][j] == 1;
        }

        boolean result;
        if (i == 0 && j == 0) {
            result = true;
        } else if (j == 0) {
            result = false;
        } else if (i == 0) {
            result = true;
            for (int k = 1; k <= j; k++) {
                if (p.charAt(k - 1) != '*') {
                    result = false;
                    break;
                }
            }
        } else {
            char sc = s.charAt(i - 1);
            char pc = p.charAt(j - 1);

            if (sc == pc || pc == '?') {
                result = matchMemo(i - 1, j - 1, s, p, memo);
            } else if (pc == '*') {
                result = matchMemo(i, j - 1, s, p, memo) || matchMemo(i - 1, j, s, p, memo);
            } else {
                result = false;
            }
        }

        memo[i][j] = result ? 1 : 2;
        return result;
    }

    // ========================================================================
    // Solution 3: Bottom-Up 2D Tabulation (1-Indexed Coordinate Shift)
    // ========================================================================
    public boolean isMatchTabulation(String s, String p) {
        if (s == null || p == null) {
            return false;
        }
        int m = s.length();
        int n = p.length();

        // dp[i][j] = true if s[0...i-1] matches p[0...j-1]
        boolean[][] dp = new boolean[m + 1][n + 1];

        // Base Case 1: Empty s matches empty p
        dp[0][0] = true;

        // Base Case 2: Empty s matches p prefix only if all characters are '*'
        for (int j = 1; j <= n; j++) {
            if (p.charAt(j - 1) == '*') {
                dp[0][j] = dp[0][j - 1];
            } else {
                break; // Once a non-'*' is encountered, subsequent prefixes cannot match empty s
            }
        }

        // Fill table row by row
        for (int i = 1; i <= m; i++) {
            char sc = s.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                char pc = p.charAt(j - 1);

                if (sc == pc || pc == '?') {
                    dp[i][j] = dp[i - 1][j - 1];
                } else if (pc == '*') {
                    // Match 0 characters (dp[i][j-1]) OR match 1+ characters (dp[i-1][j])
                    dp[i][j] = dp[i][j - 1] || dp[i - 1][j];
                } else {
                    dp[i][j] = false;
                }
            }
        }

        return dp[m][n];
    }

    // ========================================================================
    // Solution 4: Space-Optimized DP (2-Row Rolling Arrays)
    // Space: O(n)
    // ========================================================================
    public boolean isMatchSpaceOptimized2Rows(String s, String p) {
        if (s == null || p == null) {
            return false;
        }
        int m = s.length();
        int n = p.length();

        boolean[] prev = new boolean[n + 1];
        prev[0] = true;

        for (int j = 1; j <= n; j++) {
            if (p.charAt(j - 1) == '*') {
                prev[j] = prev[j - 1];
            } else {
                break;
            }
        }

        for (int i = 1; i <= m; i++) {
            boolean[] curr = new boolean[n + 1];
            curr[0] = false; // Non-empty s never matches empty p

            char sc = s.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                char pc = p.charAt(j - 1);

                if (sc == pc || pc == '?') {
                    curr[j] = prev[j - 1];
                } else if (pc == '*') {
                    curr[j] = curr[j - 1] || prev[j];
                } else {
                    curr[j] = false;
                }
            }
            prev = curr;
        }

        return prev[n];
    }

    // ========================================================================
    // Solution 5: 1D Single Array DP with prevDiag
    // Space: O(n) with single array allocation
    // ========================================================================
    public boolean isMatchOptimal1D(String s, String p) {
        if (s == null || p == null) {
            return false;
        }
        int m = s.length();
        int n = p.length();

        boolean[] dp = new boolean[n + 1];
        dp[0] = true;

        for (int j = 1; j <= n; j++) {
            if (p.charAt(j - 1) == '*') {
                dp[j] = dp[j - 1];
            } else {
                break;
            }
        }

        for (int i = 1; i <= m; i++) {
            boolean prevDiag = dp[0];
            dp[0] = false; // Base case for row i > 0
            char sc = s.charAt(i - 1);

            for (int j = 1; j <= n; j++) {
                boolean temp = dp[j]; // will become prevDiag for column j + 1
                char pc = p.charAt(j - 1);

                if (sc == pc || pc == '?') {
                    dp[j] = prevDiag;
                } else if (pc == '*') {
                    dp[j] = dp[j - 1] || dp[j];
                } else {
                    dp[j] = false;
                }
                prevDiag = temp;
            }
        }

        return dp[n];
    }

    // ========================================================================
    // Solution 6: Greedy Two Pointers with Backtracking (SDE-3 Bar Raiser)
    // Time: O(m * n) worst case, O(m + n) average case | Space: O(1)
    // ========================================================================
    public boolean isMatchGreedyTwoPointers(String s, String p) {
        if (s == null || p == null) {
            return false;
        }
        int sIdx = 0, pIdx = 0;
        int starIdx = -1;
        int sTmpIdx = -1;

        int m = s.length();
        int n = p.length();

        while (sIdx < m) {
            // Case 1: Match directly or '?'
            if (pIdx < n && (p.charAt(pIdx) == '?' || p.charAt(pIdx) == s.charAt(sIdx))) {
                sIdx++;
                pIdx++;
            }
            // Case 2: Pattern has '*' -> Record star location and try matching 0 characters
            else if (pIdx < n && p.charAt(pIdx) == '*') {
                starIdx = pIdx;
                sTmpIdx = sIdx;
                pIdx++; // Advance pattern, assuming '*' matches 0 characters first
            }
            // Case 3: Mismatch, but we previously saw a '*'
            // Backtrack: Let the last '*' match one MORE character from s
            else if (starIdx != -1) {
                pIdx = starIdx + 1;
                sTmpIdx++;
                sIdx = sTmpIdx;
            }
            // Case 4: Mismatch and no '*' to backtrack to -> Definite mismatch
            else {
                return false;
            }
        }

        // Consume any remaining '*' in pattern
        while (pIdx < n && p.charAt(pIdx) == '*') {
            pIdx++;
        }

        return pIdx == n;
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public boolean isMatchWithTrace(String s, String p) {
        System.out.println("======================================================================");
        System.out.println("Visual Trace: isMatch(\"" + s + "\", \"" + p + "\")");
        System.out.println("======================================================================");

        int m = s == null ? 0 : s.length();
        int n = p == null ? 0 : p.length();
        boolean[][] dp = new boolean[m + 1][n + 1];

        dp[0][0] = true;
        for (int j = 1; j <= n; j++) {
            if (p.charAt(j - 1) == '*') {
                dp[0][j] = dp[0][j - 1];
            } else {
                break;
            }
        }

        System.out.println("Step-by-step DP Table Construction:");
        System.out.print("       eps ");
        for (int j = 0; j < n; j++) {
            System.out.printf("%3c", p.charAt(j));
        }
        System.out.println();

        System.out.print(" eps: ");
        for (int j = 0; j <= n; j++) {
            System.out.printf("%3s", dp[0][j] ? " T " : " . ");
        }
        System.out.println();

        for (int i = 1; i <= m; i++) {
            char sc = s.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                char pc = p.charAt(j - 1);
                if (sc == pc || pc == '?') {
                    dp[i][j] = dp[i - 1][j - 1];
                } else if (pc == '*') {
                    dp[i][j] = dp[i][j - 1] || dp[i - 1][j];
                }
            }

            System.out.printf("%3c: ", sc);
            for (int j = 0; j <= n; j++) {
                System.out.printf("%3s", dp[i][j] ? " T " : " . ");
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
        WildcardMatching solver = new WildcardMatching();

        // 1. Run visual trace for standard interview examples
        solver.isMatchWithTrace("adceb", "*a*b");
        solver.isMatchWithTrace("cb", "?a");

        // 2. Comprehensive Test Suite
        TestCase[] testCases = new TestCase[] {
            new TestCase("LeetCode Example 1: aa vs a", "aa", "a", false),
            new TestCase("LeetCode Example 2: aa vs *", "aa", "*", true),
            new TestCase("LeetCode Example 3: cb vs ?a", "cb", "?a", false),
            new TestCase("Both Empty: \"\" vs \"\"", "", "", true),
            new TestCase("Source Empty, Pattern All Stars: \"\" vs \"***\"", "", "***", true),
            new TestCase("Source Empty, Pattern has Non-Star: \"\" vs \"*a*\"", "", "*a*", false),
            new TestCase("Pattern Empty, Source Non-Empty: \"a\" vs \"\"", "a", "", false),
            new TestCase("Consecutive Multiple Stars: \"abc\" vs \"a**b*c\"", "abc", "a**b*c", true),
            new TestCase("Star at Beginning: \"abcde\" vs \"*cde\"", "abcde", "*cde", true),
            new TestCase("Star at End: \"abcde\" vs \"ab*\"", "abcde", "ab*", true),
            new TestCase("Star in Middle: \"adceb\" vs \"*a*b\"", "adceb", "*a*b", true),
            new TestCase("Exact Match with Question Marks: \"abc\" vs \"???\"", "abc", "???", true),
            new TestCase("Question Mark Length Mismatch: \"ab\" vs \"???\"", "ab", "???", false),
            new TestCase("Classic Backtrack Failure: \"acdcb\" vs \"a*c?b\"", "acdcb", "a*c?b", false),
            new TestCase("Tricky Backtrack Success: \"mississippi\" vs \"m*si*p*\"", "mississippi", "m*si*p*", true)
        };

        System.out.println("------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-4s | %-45s | %-12s | %-12s | %-8s | %-8s | %-6s%n",
                "#", "Test Description", "s", "p", "Expected", "Actual", "Status");
        System.out.println("------------------------------------------------------------------------------------------------------------------");

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : testCases) {
            boolean rMemo = solver.isMatchMemo(tc.s, tc.p);
            boolean rTab = solver.isMatchTabulation(tc.s, tc.p);
            boolean rOpt2 = solver.isMatchSpaceOptimized2Rows(tc.s, tc.p);
            boolean rOpt1 = solver.isMatchOptimal1D(tc.s, tc.p);
            boolean rGreedy = solver.isMatchGreedyTwoPointers(tc.s, tc.p);

            boolean match = (rMemo == tc.expected)
                    && (rTab == tc.expected)
                    && (rOpt2 == tc.expected)
                    && (rOpt1 == tc.expected)
                    && (rGreedy == tc.expected);

            if (match) {
                passed++;
            }

            String status = match ? "[PASS]" : "[FAIL]";
            String sDisplay = tc.s.isEmpty() ? "\"\"" : tc.s;
            String pDisplay = tc.p.isEmpty() ? "\"\"" : tc.p;

            System.out.printf("%-4d | %-45s | %-12s | %-12s | %-8b | %-8b | %-6s%n",
                    testIndex++, tc.description, sDisplay, pDisplay, tc.expected, rGreedy, status);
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
        String p;
        boolean expected;

        TestCase(String description, String s, String p, boolean expected) {
            this.description = description;
            this.s = s;
            this.p = p;
            this.expected = expected;
        }
    }
}
