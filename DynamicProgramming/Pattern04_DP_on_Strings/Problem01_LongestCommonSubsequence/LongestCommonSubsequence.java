package DynamicProgramming.Pattern04_DP_on_Strings.Problem01_LongestCommonSubsequence;

import java.util.*;

/**
 * ============================================================================
 * Problem: Longest Common Subsequence (LeetCode 1143)
 * Category: Dynamic Programming - DP on Strings (2-Sequence Alignment)
 * Difficulty: Medium
 * ============================================================================
 *
 * Core Mental Model:
 *
 * 1. 2-Pointer Alignment:
 *    - If text1[i] == text2[j]: Match! 1 + f(i-1, j-1)
 *    - If text1[i] != text2[j]: Mismatch! max(f(i-1, j), f(i, j-1))
 *
 * 2. 1-Based Coordinate Shifting:
 *    - Shifting indices by +1 (dp[m+1][n+1]) naturally models empty strings at row 0 and col 0,
 *      eliminating negative index boundary checks.
 *
 * 3. Space Optimizations:
 *    - Row i depends only on row i-1 -> Two 1D arrays of size n+1.
 *    - With 'prevDiagonal' scalar, space compresses to a single 1D array of size min(m, n)+1!
 * ============================================================================
 */
public class LongestCommonSubsequence {

    // ========================================================================
    // Implementation 1: Pure Recursion (0-Based)
    // Time: O(2^(m+n)), Space: O(m + n) call stack
    // ========================================================================
    public int longestCommonSubsequenceRec(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) return 0;
        return helperRec(text1.length() - 1, text2.length() - 1, text1, text2);
    }

    private int helperRec(int i, int j, String s1, String s2) {
        if (i < 0 || j < 0) return 0;

        if (s1.charAt(i) == s2.charAt(j)) {
            return 1 + helperRec(i - 1, j - 1, s1, s2);
        }

        return Math.max(helperRec(i - 1, j, s1, s2), helperRec(i, j - 1, s1, s2));
    }

    // ========================================================================
    // Implementation 2: Top-Down Memoization (dp[m][n])
    // Time: O(m * n), Space: O(m * n) table + O(m + n) recursion stack
    // ========================================================================
    public int longestCommonSubsequenceMemo(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) return 0;
        int m = text1.length();
        int n = text2.length();

        int[][] dp = new int[m][n];
        for (int[] row : dp) Arrays.fill(row, -1);

        return helperMemo(m - 1, n - 1, text1, text2, dp);
    }

    private int helperMemo(int i, int j, String s1, String s2, int[][] dp) {
        if (i < 0 || j < 0) return 0;
        if (dp[i][j] != -1) return dp[i][j];

        if (s1.charAt(i) == s2.charAt(j)) {
            return dp[i][j] = 1 + helperMemo(i - 1, j - 1, s1, s2, dp);
        }

        return dp[i][j] = Math.max(
            helperMemo(i - 1, j, s1, s2, dp),
            helperMemo(i, j - 1, s1, s2, dp)
        );
    }

    // ========================================================================
    // Implementation 3: Bottom-Up Tabulation (dp[m+1][n+1])
    // 1-based coordinate shift: row 0 and col 0 represent empty strings.
    // Time: O(m * n), Space: O(m * n)
    // ========================================================================
    public int longestCommonSubsequenceTabulation(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) return 0;
        int m = text1.length();
        int n = text2.length();

        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        return dp[m][n];
    }

    // ========================================================================
    // Implementation 4: Space Optimization with Two 1D Arrays (prev & curr)
    // User's solution: Storing only 2 * (n + 1) integers!
    // Time: O(m * n), Space: O(n)
    // ========================================================================
    public int longestCommonSubsequenceTwoRows(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) return 0;
        int m = text1.length();
        int n = text2.length();

        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    curr[j] = 1 + prev[j - 1];
                } else {
                    curr[j] = Math.max(prev[j], curr[j - 1]);
                }
            }
            System.arraycopy(curr, 0, prev, 0, n + 1);
        }

        return prev[n];
    }

    // ========================================================================
    // Implementation 5: Ultra Space Optimization: Single 1D Array
    // Guarantees O(min(m, n)) space using a single 1D array + prevDiagonal scalar.
    // Time: O(m * n), Space: O(min(m, n))
    // ========================================================================
    public int longestCommonSubsequenceSingleRow(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) return 0;

        // Ensure text2 is always the shorter string for minimum memory
        if (text1.length() < text2.length()) {
            return longestCommonSubsequenceSingleRow(text2, text1);
        }

        int m = text1.length();
        int n = text2.length();

        int[] dp = new int[n + 1];

        for (int i = 1; i <= m; i++) {
            int prevDiagonal = 0; // Represents dp[i - 1][j - 1]
            for (int j = 1; j <= n; j++) {
                int temp = dp[j]; // Save dp[i - 1][j] before overwriting
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[j] = 1 + prevDiagonal;
                } else {
                    dp[j] = Math.max(dp[j], dp[j - 1]);
                }
                prevDiagonal = temp;
            }
        }

        return dp[n];
    }

    // ========================================================================
    // Implementation 6: Full String Reconstruction Helper (Backtracking Path)
    // Time: O(m * n) table + O(m + n) walk, Space: O(m * n)
    // ========================================================================
    public String reconstructLCS(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) return "";
        int m = text1.length();
        int n = text2.length();

        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                sb.append(text1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] > dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }

        return sb.reverse().toString();
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public int longestCommonSubsequenceWithTrace(String text1, String text2) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.printf("  text1 = \"%s\", text2 = \"%s\"\n", text1, text2);

        int len = longestCommonSubsequenceTabulation(text1, text2);
        String reconstructed = reconstructLCS(text1, text2);

        System.out.println("  Longest Common Subsequence Length = " + len);
        System.out.println("  Reconstructed Common Subsequence  = \"" + reconstructed + "\"");
        System.out.println("  ================================================");
        return len;
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        LongestCommonSubsequence solver = new LongestCommonSubsequence();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 1143 - Longest Common Subsequence (DP-25)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.longestCommonSubsequenceWithTrace("abcde", "ace");
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: \"abcde\" and \"ace\" -> \"ace\" (len 3)",
                "abcde", "ace", 3),
            new TestCase("Example 2: Identical strings \"abc\" and \"abc\" (len 3)",
                "abc", "abc", 3),
            new TestCase("Example 3: Disjoint characters \"abc\" and \"def\" (len 0)",
                "abc", "def", 0),
            new TestCase("Empty first string: \"\" and \"abc\"",
                "", "abc", 0),
            new TestCase("Empty second string: \"abc\" and \"\"",
                "abc", "", 0),
            new TestCase("Single matching character: \"a\" and \"a\"",
                "a", "a", 1),
            new TestCase("Single mismatch character: \"a\" and \"b\"",
                "a", "b", 0),
            new TestCase("Reversed strings: \"ab\" and \"ba\" -> len 1",
                "ab", "ba", 1),
            new TestCase("Interleaved: \"AGGTAB\" and \"GXTXAYB\" -> \"GTAB\" (len 4)",
                "AGGTAB", "GXTXAYB", 4),
            new TestCase("Repeated characters: \"aaaa\" and \"aa\" -> len 2",
                "aaaa", "aa", 2),
            new TestCase("Subsequence scattered throughout: \"oxcp\" and \"ozxcp\"",
                "oxcp", "ozxcp", 4),
            new TestCase("Longer spread: \"bsbininm\" and \"jmjkbkjkv\"",
                "bsbininm", "jmjkbkjkv", 1)
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resRec = solver.longestCommonSubsequenceRec(tc.text1, tc.text2);
            int resMemo = solver.longestCommonSubsequenceMemo(tc.text1, tc.text2);
            int resTab = solver.longestCommonSubsequenceTabulation(tc.text1, tc.text2);
            int resTwoRows = solver.longestCommonSubsequenceTwoRows(tc.text1, tc.text2);
            int resSingle = solver.longestCommonSubsequenceSingleRow(tc.text1, tc.text2);

            boolean matchRec = (resRec == tc.expected);
            boolean matchMemo = (resMemo == tc.expected);
            boolean matchTab = (resTab == tc.expected);
            boolean matchTwo = (resTwoRows == tc.expected);
            boolean matchSingle = (resSingle == tc.expected);

            boolean allPass = matchRec && matchMemo && matchTab && matchTwo && matchSingle;

            System.out.printf("Test %02d: %-55s | Expected: %-2d | Actual: %-2d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                resTab,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    Rec:        " + resRec + " (" + matchRec + ")");
                System.out.println("    Memo:       " + resMemo + " (" + matchMemo + ")");
                System.out.println("    Tabulation: " + resTab + " (" + matchTab + ")");
                System.out.println("    Two Rows:   " + resTwoRows + " (" + matchTwo + ")");
                System.out.println("    Single Row: " + resSingle + " (" + matchSingle + ")");
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL TEST CASES PASSED ACROSS ALL 5 IMPLEMENTATIONS (100% PASS)!\n");
        } else {
            System.err.println(">> SOME TEST CASES FAILED!");
            System.exit(1);
        }
    }

    private static class TestCase {
        String description;
        String text1;
        String text2;
        int expected;

        TestCase(String description, String text1, String text2, int expected) {
            this.description = description;
            this.text1 = text1;
            this.text2 = text2;
            this.expected = expected;
        }
    }
}
