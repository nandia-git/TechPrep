package DynamicProgramming.Pattern04_DP_on_Strings.Problem06_DeleteOperationForTwoStrings;

import java.util.Arrays;

/**
 * Problem 06: Delete Operation for Two Strings (LeetCode 583)
 * Difficulty: Medium
 * Pattern: DP on Strings (LCS Complement & Direct Deletion Edit Distance)
 *
 * Given two strings word1 and word2, return the minimum number of steps
 * required to make word1 and word2 the same. In one step, you can delete
 * exactly one character in either string.
 */
public class DeleteOperationForTwoStrings {

    // =========================================================================
    // Solution 1: Pure Recursion via LCS Reduction
    // Formula: l1 + l2 - 2 * LCS(word1, word2)
    // Time: O(2^(m+n)), Space: O(m+n) call stack
    // =========================================================================
    public static int minDistanceRecursion(String word1, String word2) {
        if (word1 == null || word2 == null) return 0;
        int l1 = word1.length();
        int l2 = word2.length();
        int common = lcsRec(l1 - 1, l2 - 1, word1, word2);
        return l1 + l2 - 2 * common;
    }

    private static int lcsRec(int index1, int index2, String s1, String s2) {
        if (index1 < 0 || index2 < 0) return 0;

        if (s1.charAt(index1) == s2.charAt(index2)) {
            return 1 + lcsRec(index1 - 1, index2 - 1, s1, s2);
        } else {
            return Math.max(lcsRec(index1 - 1, index2, s1, s2),
                            lcsRec(index1, index2 - 1, s1, s2));
        }
    }

    // =========================================================================
    // Solution 2: Top-Down Memoization via LCS Reduction
    // Time: O(m * n), Space: O(m * n) table + O(m+n) call stack
    // =========================================================================
    public static int minDistanceMemoization(String word1, String word2) {
        if (word1 == null || word2 == null) return 0;
        int l1 = word1.length();
        int l2 = word2.length();
        int[][] dp = new int[l1][l2];
        for (int[] arr : dp) Arrays.fill(arr, -1);

        int common = lcsMemo(l1 - 1, l2 - 1, word1, word2, dp);
        return l1 + l2 - 2 * common;
    }

    private static int lcsMemo(int index1, int index2, String s1, String s2, int[][] dp) {
        if (index1 < 0 || index2 < 0) return 0;
        if (dp[index1][index2] != -1) return dp[index1][index2];

        if (s1.charAt(index1) == s2.charAt(index2)) {
            return dp[index1][index2] = 1 + lcsMemo(index1 - 1, index2 - 1, s1, s2, dp);
        } else {
            return dp[index1][index2] = Math.max(lcsMemo(index1 - 1, index2, s1, s2, dp),
                                                 lcsMemo(index1, index2 - 1, s1, s2, dp));
        }
    }

    // =========================================================================
    // Solution 3: Bottom-Up Tabulation via LCS Reduction (1-Based Indexing)
    // Time: O(m * n), Space: O(m * n)
    // =========================================================================
    public static int minDistanceTabulation(String word1, String word2) {
        if (word1 == null || word2 == null) return 0;
        int l1 = word1.length();
        int l2 = word2.length();
        int[][] dp = new int[l1 + 1][l2 + 1];

        for (int i = 1; i <= l1; i++) {
            for (int j = 1; j <= l2; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        int common = dp[l1][l2];
        return l1 + l2 - 2 * common;
    }

    // =========================================================================
    // Solution 4: 2-Row Space Optimization (User's Sol 4)
    // Time: O(m * n), Space: O(n)
    // =========================================================================
    public static int minDistanceSpaceOpt(String word1, String word2) {
        if (word1 == null || word2 == null) return 0;
        int l1 = word1.length();
        int l2 = word2.length();
        int[] prev = new int[l2 + 1];

        for (int i = 1; i <= l1; i++) {
            int[] curr = new int[l2 + 1];
            for (int j = 1; j <= l2; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    curr[j] = 1 + prev[j - 1];
                } else {
                    curr[j] = Math.max(prev[j], curr[j - 1]);
                }
            }
            prev = curr;
        }

        int common = prev[l2];
        return l1 + l2 - 2 * common;
    }

    // =========================================================================
    // Solution 5: Alternative - Direct Deletion DP (Bridge to Edit Distance)
    // dp[i][j] = min deletions to make word1[0..i-1] and word2[0..j-1] identical
    // Time: O(m * n), Space: O(m * n)
    // =========================================================================
    public static int minDistanceDirectDP(String word1, String word2) {
        if (word1 == null || word2 == null) return 0;
        int m = word1.length();
        int n = word2.length();
        int[][] dp = new int[m + 1][n + 1];

        // Base cases: matching with empty string requires deleting all characters
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1]; // No deletion needed
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j], dp[i][j - 1]); // Delete from word1 OR word2
                }
            }
        }

        return dp[m][n];
    }

    // =========================================================================
    // Solution 6: Direct Deletion DP with 1D Rolling Array Space Optimization
    // Time: O(m * n), Space: O(n)
    // =========================================================================
    public static int minDistanceSingleRow(String word1, String word2) {
        if (word1 == null || word2 == null) return 0;
        int m = word1.length();
        int n = word2.length();
        int[] dp = new int[n + 1];

        for (int j = 0; j <= n; j++) dp[j] = j;

        for (int i = 1; i <= m; i++) {
            int prevDiagonal = dp[0]; // Stores dp[i-1][j-1]
            dp[0] = i; // dp[i][0] = i

            for (int j = 1; j <= n; j++) {
                int temp = dp[j];
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[j] = prevDiagonal;
                } else {
                    dp[j] = 1 + Math.min(dp[j], dp[j - 1]);
                }
                prevDiagonal = temp;
            }
        }

        return dp[n];
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static int minDistanceWithTrace(String word1, String word2) {
        System.out.println("\n--- [Visual Trace: word1 = \"" + word1 + "\", word2 = \"" + word2 + "\"] ---");
        int m = word1.length();
        int n = word2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        int lcsLen = dp[m][n];
        int del1 = m - lcsLen;
        int del2 = n - lcsLen;
        int total = del1 + del2;

        System.out.printf("word1 length: %d, word2 length: %d\n", m, n);
        System.out.printf("LCS length: %d\n", lcsLen);
        System.out.printf("Deletions from word1: %d - %d = %d\n", m, lcsLen, del1);
        System.out.printf("Deletions from word2: %d - %d = %d\n", n, lcsLen, del2);
        System.out.printf("Total Min Deletions: %d + %d = %d\n", del1, del2, total);

        return total;
    }

    // =========================================================================
    // Test Suite Runner
    // =========================================================================
    static class TestCase {
        int id;
        String desc;
        String word1;
        String word2;
        int expected;

        TestCase(int id, String desc, String word1, String word2, int expected) {
            this.id = id;
            this.desc = desc;
            this.word1 = word1;
            this.word2 = word2;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("========================================================================");
        System.out.println("   COMPREHENSIVE TEST SUITE: DELETE OPERATION FOR TWO STRINGS (LC 583)  ");
        System.out.println("========================================================================\n");

        // Run visual trace on "sea", "eat"
        minDistanceWithTrace("sea", "eat");

        TestCase[] tests = new TestCase[]{
                new TestCase(1, "LeetCode Example 1", "sea", "eat", 2),
                new TestCase(2, "LeetCode Example 2", "leetcode", "etco", 4),
                new TestCase(3, "Identical strings", "abc", "abc", 0),
                new TestCase(4, "Completely disjoint strings", "abc", "def", 6),
                new TestCase(5, "One is substring of another", "hello", "ell", 2),
                new TestCase(6, "Single char match", "a", "a", 0),
                new TestCase(7, "Single char mismatch", "a", "b", 2),
                new TestCase(8, "Anagrams with partial subsequence", "listen", "silent", 6),
                new TestCase(9, "Repeated characters", "aaaa", "aa", 2),
                new TestCase(10, "Common prefix match", "prefix_a", "prefix_b", 2),
                new TestCase(11, "Disproportionate length", "a", "abcdef", 5),
                new TestCase(12, "Complex mixed strings", "plasma", "altruism", 8)
        };

        int passed = 0;
        int total = tests.length;

        System.out.printf("\n%-4s | %-32s | %-12s | %-12s | %-8s | %-8s | %-8s | %-8s | %-6s\n",
                "#", "Description", "word1", "word2", "Expected", "LCS-2Row", "Dir-2D", "Dir-1D", "Status");
        System.out.println("----------------------------------------------------------------------------------------------------------------------");

        for (TestCase tc : tests) {
            // For smaller strings, verify recursion
            if (tc.word1.length() <= 8 && tc.word2.length() <= 8) {
                int resRec = minDistanceRecursion(tc.word1, tc.word2);
                if (resRec != tc.expected) {
                    throw new RuntimeException("Recursion failed on (" + tc.word1 + ", " + tc.word2 + ")");
                }
            }
            int resMemo = minDistanceMemoization(tc.word1, tc.word2);
            int resTab = minDistanceTabulation(tc.word1, tc.word2);
            int resSpace = minDistanceSpaceOpt(tc.word1, tc.word2);
            int resDirect = minDistanceDirectDP(tc.word1, tc.word2);
            int resSingle = minDistanceSingleRow(tc.word1, tc.word2);

            boolean match = (resMemo == tc.expected) &&
                            (resTab == tc.expected) &&
                            (resSpace == tc.expected) &&
                            (resDirect == tc.expected) &&
                            (resSingle == tc.expected);

            if (match) passed++;

            System.out.printf("%-4d | %-32s | %-12s | %-12s | %-8d | %-8d | %-8d | %-8d | %-6s\n",
                    tc.id,
                    tc.desc.length() > 32 ? tc.desc.substring(0, 29) + "..." : tc.desc,
                    tc.word1,
                    tc.word2,
                    tc.expected,
                    resSpace,
                    resDirect,
                    resSingle,
                    match ? "[PASS]" : "[FAIL]");
        }

        System.out.println("----------------------------------------------------------------------------------------------------------------------");
        System.out.printf("Test Results: %d / %d Passed (%s)\n\n",
                passed, total, (passed == total ? "100% PASS - EXCELLENT" : "FAILURES DETECTED"));

        if (passed != total) {
            throw new RuntimeException("Assertion failed: Some tests did not pass.");
        }
    }
}
