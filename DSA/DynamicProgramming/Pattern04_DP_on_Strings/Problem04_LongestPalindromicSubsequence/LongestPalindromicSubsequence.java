package DynamicProgramming.Pattern04_DP_on_Strings.Problem04_LongestPalindromicSubsequence;

import java.util.Arrays;

/**
 * Problem 04: Longest Palindromic Subsequence (LeetCode 516)
 * Difficulty: Medium
 * Pattern: DP on Strings (LCS Reduction & Interval DP)
 *
 * Given a string s, find the longest palindromic subsequence's length in s.
 */
public class LongestPalindromicSubsequence {

    // =========================================================================
    // Solution 1: Pure Recursion (via LCS with reverse string)
    // Time: O(2^(2n)), Space: O(n) call stack
    // =========================================================================
    public static int longestPalindromeSubseqRecursion(String s) {
        if (s == null || s.isEmpty()) return 0;
        String rev = new StringBuilder(s).reverse().toString();
        return lcsHelperRec(s.length() - 1, rev.length() - 1, s, rev);
    }

    private static int lcsHelperRec(int index1, int index2, String s1, String s2) {
        if (index1 < 0 || index2 < 0) return 0;

        if (s1.charAt(index1) == s2.charAt(index2)) {
            return 1 + lcsHelperRec(index1 - 1, index2 - 1, s1, s2);
        }

        return Math.max(lcsHelperRec(index1 - 1, index2, s1, s2),
                        lcsHelperRec(index1, index2 - 1, s1, s2));
    }

    // =========================================================================
    // Solution 2: Top-Down Memoization (via LCS with reverse string)
    // Time: O(n^2), Space: O(n^2) table + O(n) call stack
    // =========================================================================
    public static int longestPalindromeSubseqMemoization(String s) {
        if (s == null || s.isEmpty()) return 0;
        String rev = new StringBuilder(s).reverse().toString();
        int n = s.length();
        int[][] dp = new int[n][n];
        for (int[] row : dp) Arrays.fill(row, -1);
        return lcsHelperMemo(n - 1, n - 1, s, rev, dp);
    }

    private static int lcsHelperMemo(int index1, int index2, String s1, String s2, int[][] dp) {
        if (index1 < 0 || index2 < 0) return 0;
        if (dp[index1][index2] != -1) return dp[index1][index2];

        if (s1.charAt(index1) == s2.charAt(index2)) {
            return dp[index1][index2] = 1 + lcsHelperMemo(index1 - 1, index2 - 1, s1, s2, dp);
        }

        return dp[index1][index2] = Math.max(lcsHelperMemo(index1 - 1, index2, s1, s2, dp),
                                             lcsHelperMemo(index1, index2 - 1, s1, s2, dp));
    }

    // =========================================================================
    // Solution 3: Bottom-Up Tabulation (1-based indexing)
    // Time: O(n^2), Space: O(n^2)
    // =========================================================================
    public static int longestPalindromeSubseqTabulation(String s) {
        if (s == null || s.isEmpty()) return 0;
        String rev = new StringBuilder(s).reverse().toString();
        int n = s.length();
        int[][] dp = new int[n + 1][n + 1];

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == rev.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[n][n];
    }

    // =========================================================================
    // Solution 4: Space-Optimized 2-Row DP (User's Sol 4)
    // Time: O(n^2), Space: O(n)
    // =========================================================================
    public static int longestPalindromeSubseqSpaceOpt(String s) {
        if (s == null || s.isEmpty()) return 0;
        String rev = new StringBuilder(s).reverse().toString();
        int n = s.length();
        int[] prev = new int[n + 1];

        for (int i = 1; i <= n; i++) {
            int[] curr = new int[n + 1];
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == rev.charAt(j - 1)) {
                    curr[j] = 1 + prev[j - 1];
                } else {
                    curr[j] = Math.max(prev[j], curr[j - 1]);
                }
            }
            prev = curr;
        }
        return prev[n];
    }

    // =========================================================================
    // Solution 5: Alternative - Direct Interval DP (No string reversal)
    // dp[i][j] = LPS in substring s[i..j]
    // Time: O(n^2), Space: O(n^2)
    // =========================================================================
    public static int longestPalindromeSubseqIntervalDP(String s) {
        if (s == null || s.isEmpty()) return 0;
        int n = s.length();
        int[][] dp = new int[n][n];

        // Base case: length 1 substrings are palindromes of length 1
        for (int i = 0; i < n; i++) {
            dp[i][i] = 1;
        }

        // Fill table: bottom-to-top, left-to-right
        for (int i = n - 1; i >= 0; i--) {
            for (int j = i + 1; j < n; j++) {
                if (s.charAt(i) == s.charAt(j)) {
                    dp[i][j] = 2 + (i + 1 <= j - 1 ? dp[i + 1][j - 1] : 0);
                } else {
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[0][n - 1];
    }

    // =========================================================================
    // Solution 6: Reconstruct the Actual Longest Palindromic Subsequence String
    // Time: O(n^2), Space: O(n^2)
    // =========================================================================
    public static String printLPS(String s) {
        if (s == null || s.isEmpty()) return "";
        int n = s.length();
        int[][] dp = new int[n][n];

        for (int i = 0; i < n; i++) {
            dp[i][i] = 1;
        }

        for (int i = n - 1; i >= 0; i--) {
            for (int j = i + 1; j < n; j++) {
                if (s.charAt(i) == s.charAt(j)) {
                    dp[i][j] = 2 + (i + 1 <= j - 1 ? dp[i + 1][j - 1] : 0);
                } else {
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j - 1]);
                }
            }
        }

        // Two-pointer reconstruction from dp[0][n-1]
        char[] lps = new char[dp[0][n - 1]];
        int left = 0;
        int right = lps.length - 1;
        int i = 0, j = n - 1;

        while (i <= j) {
            if (i == j) {
                lps[left] = s.charAt(i);
                break;
            }
            if (s.charAt(i) == s.charAt(j)) {
                lps[left++] = s.charAt(i);
                lps[right--] = s.charAt(j);
                i++;
                j--;
            } else if (dp[i + 1][j] > dp[i][j - 1]) {
                i++; // Skip left char
            } else {
                j--; // Skip right char
            }
        }

        return new String(lps);
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static int longestPalindromeSubseqWithTrace(String s) {
        System.out.println("\n--- [Visual Interval DP Trace for s = \"" + s + "\"] ---");
        int n = s.length();
        int[][] dp = new int[n][n];

        for (int i = 0; i < n; i++) dp[i][i] = 1;

        for (int len = 2; len <= n; len++) {
            System.out.printf("Evaluating substrings of length %d:\n", len);
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1;
                if (s.charAt(i) == s.charAt(j)) {
                    int inner = (i + 1 <= j - 1 ? dp[i + 1][j - 1] : 0);
                    dp[i][j] = 2 + inner;
                    System.out.printf("  s[%d..%d] (\"%s\"): MATCH '%c' == '%c' -> 2 + dp[%d][%d](%d) = %d\n",
                            i, j, s.substring(i, j + 1), s.charAt(i), s.charAt(j), i + 1, j - 1, inner, dp[i][j]);
                } else {
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j - 1]);
                    System.out.printf("  s[%d..%d] (\"%s\"): MISMATCH '%c' != '%c' -> max(dp[%d][%d], dp[%d][%d]) = %d\n",
                            i, j, s.substring(i, j + 1), s.charAt(i), s.charAt(j), i + 1, j, i, j - 1, dp[i][j]);
                }
            }
        }

        System.out.println("Trace Result: LPS Length = " + dp[0][n - 1] + " (Actual LPS = \"" + printLPS(s) + "\")");
        return dp[0][n - 1];
    }

    // =========================================================================
    // Test Suite Runner
    // =========================================================================
    static class TestCase {
        int id;
        String desc;
        String input;
        int expectedLen;

        TestCase(int id, String desc, String input, int expectedLen) {
            this.id = id;
            this.desc = desc;
            this.input = input;
            this.expectedLen = expectedLen;
        }
    }

    public static void main(String[] args) {
        System.out.println("========================================================================");
        System.out.println("   COMPREHENSIVE TEST SUITE: LONGEST PALINDROMIC SUBSEQUENCE (LC 516)   ");
        System.out.println("========================================================================\n");

        // Run visual trace on "bbbab"
        longestPalindromeSubseqWithTrace("bbbab");

        TestCase[] tests = new TestCase[]{
                new TestCase(1, "LeetCode Example 1", "bbbab", 4),
                new TestCase(2, "LeetCode Example 2", "cbbd", 2),
                new TestCase(3, "Complex skip middle", "agbcba", 5),
                new TestCase(4, "Single character string", "a", 1),
                new TestCase(5, "Two identical characters", "aa", 2),
                new TestCase(6, "Two distinct characters", "ab", 1),
                new TestCase(7, "Already odd-length palindrome", "racecar", 7),
                new TestCase(8, "Already even-length palindrome", "noon", 4),
                new TestCase(9, "All distinct characters", "abcdef", 1),
                new TestCase(10, "All same characters", "aaaaa", 5),
                new TestCase(11, "Interleaved non-adjacent chars", "character", 5), // "carac"
                new TestCase(12, "Word with repeated vowels", "leetcode", 3)         // "eee"
        };

        int passed = 0;
        int total = tests.length;

        System.out.printf("\n%-4s | %-32s | %-12s | %-8s | %-8s | %-8s | %-12s | %-6s\n",
                "#", "Description", "Input", "Expected", "SpaceOpt", "Interval", "Printed LPS", "Status");
        System.out.println("----------------------------------------------------------------------------------------------------------");

        for (TestCase tc : tests) {
            // For smaller strings, also verify recursion & memoization
            if (tc.input.length() <= 10) {
                int resRec = longestPalindromeSubseqRecursion(tc.input);
                if (resRec != tc.expectedLen) {
                    throw new RuntimeException("Recursion mismatch on " + tc.input);
                }
            }
            int resMemo = longestPalindromeSubseqMemoization(tc.input);
            int resTab = longestPalindromeSubseqTabulation(tc.input);
            int resSpace = longestPalindromeSubseqSpaceOpt(tc.input);
            int resInterval = longestPalindromeSubseqIntervalDP(tc.input);
            String actualLps = printLPS(tc.input);

            boolean matchLen = (resMemo == tc.expectedLen) &&
                               (resTab == tc.expectedLen) &&
                               (resSpace == tc.expectedLen) &&
                               (resInterval == tc.expectedLen);

            // Verify actualLps is indeed a palindrome and has expected length
            boolean isPalin = actualLps.length() == tc.expectedLen &&
                              actualLps.equals(new StringBuilder(actualLps).reverse().toString());

            boolean ok = matchLen && isPalin;
            if (ok) passed++;

            System.out.printf("%-4d | %-32s | %-12s | %-8d | %-8d | %-8d | %-12s | %-6s\n",
                    tc.id,
                    tc.desc.length() > 32 ? tc.desc.substring(0, 29) + "..." : tc.desc,
                    tc.input,
                    tc.expectedLen,
                    resSpace,
                    resInterval,
                    actualLps,
                    ok ? "[PASS]" : "[FAIL]");
        }

        System.out.println("----------------------------------------------------------------------------------------------------------");
        System.out.printf("Test Results: %d / %d Passed (%s)\n\n",
                passed, total, (passed == total ? "100% PASS - EXCELLENT" : "FAILURES DETECTED"));

        if (passed != total) {
            throw new RuntimeException("Assertion failed: Some tests did not pass.");
        }
    }
}
