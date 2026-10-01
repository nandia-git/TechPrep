package DynamicProgramming.Pattern04_DP_on_Strings.Problem05_MinimumInsertionStepsToMakeAStringPalindrome;

import java.util.Arrays;

/**
 * Problem 05: Minimum Insertion Steps to Make a String Palindrome (LeetCode 1312)
 * Difficulty: Medium
 * Pattern: DP on Strings (LPS Skeleton & Dual Symmetrical Insertion)
 *
 * Given a string s, return the minimum number of steps to make s a palindrome.
 * In one step you can insert any character at any position of the string.
 */
public class MinimumInsertionStepsToMakeAStringPalindrome {

    // =========================================================================
    // Solution 1: Pure Recursion via LCS Reduction
    // Formula: s.length() - LCS(s, reverse(s))
    // Time: O(2^(2n)), Space: O(n) call stack
    // =========================================================================
    public static int minInsertionsRecursion(String s) {
        if (s == null || s.length() <= 1) return 0;
        String rev = new StringBuilder(s).reverse().toString();
        int lcs = lcsHelperRec(s.length() - 1, rev.length() - 1, s, rev);
        return s.length() - lcs;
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
    // Solution 2: Top-Down Memoization via LCS Reduction
    // Time: O(n^2), Space: O(n^2) table + O(n) call stack
    // =========================================================================
    public static int minInsertionsMemoization(String s) {
        if (s == null || s.length() <= 1) return 0;
        String rev = new StringBuilder(s).reverse().toString();
        int n = s.length();
        int[][] dp = new int[n][n];
        for (int[] row : dp) Arrays.fill(row, -1);
        int lcs = lcsHelperMemo(n - 1, n - 1, s, rev, dp);
        return n - lcs;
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
    // Solution 3: Bottom-Up Tabulation (1-based indexing) via LCS Reduction
    // Time: O(n^2), Space: O(n^2)
    // =========================================================================
    public static int minInsertionsTabulation(String s) {
        if (s == null || s.length() <= 1) return 0;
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
        return n - dp[n][n];
    }

    // =========================================================================
    // Solution 4: 2-Row Space-Optimized DP (User's Sol 4)
    // Time: O(n^2), Space: O(n)
    // =========================================================================
    public static int minInsertionsSpaceOpt(String s) {
        if (s == null || s.length() <= 1) return 0;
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
        return n - prev[n];
    }

    // =========================================================================
    // Solution 5: Alternative - Direct Interval DP (No reverse string allocated)
    // dp[i][j] = min insertions to make s[i..j] palindrome
    // Time: O(n^2), Space: O(n^2)
    // =========================================================================
    public static int minInsertionsIntervalDP(String s) {
        if (s == null || s.length() <= 1) return 0;
        int n = s.length();
        int[][] dp = new int[n][n];

        // Bottom-up: i from n-1 down to 0, j from i+1 to n-1
        for (int i = n - 1; i >= 0; i--) {
            for (int j = i + 1; j < n; j++) {
                if (s.charAt(i) == s.charAt(j)) {
                    dp[i][j] = dp[i + 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i + 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[0][n - 1];
    }

    // =========================================================================
    // Solution 6: Reconstruct the Shortest Palindrome String
    // Time: O(n^2), Space: O(n^2)
    // =========================================================================
    public static String generateShortestPalindrome(String s) {
        if (s == null || s.isEmpty()) return "";
        int n = s.length();
        int[][] dp = new int[n][n];

        for (int i = n - 1; i >= 0; i--) {
            for (int j = i + 1; j < n; j++) {
                if (s.charAt(i) == s.charAt(j)) {
                    dp[i][j] = dp[i + 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i + 1][j], dp[i][j - 1]);
                }
            }
        }

        StringBuilder left = new StringBuilder();
        StringBuilder right = new StringBuilder();
        int i = 0, j = n - 1;

        while (i <= j) {
            if (i == j) {
                left.append(s.charAt(i));
                break;
            }
            if (s.charAt(i) == s.charAt(j)) {
                left.append(s.charAt(i));
                right.append(s.charAt(j));
                i++;
                j--;
            } else if (dp[i + 1][j] < dp[i][j - 1]) {
                // Cheaper to insert s[i] at right end
                left.append(s.charAt(i));
                right.append(s.charAt(i));
                i++;
            } else {
                // Cheaper to insert s[j] at left end
                left.append(s.charAt(j));
                right.append(s.charAt(j));
                j--;
            }
        }

        return left.toString() + right.reverse().toString();
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static int minInsertionsWithTrace(String s) {
        System.out.println("\n--- [Visual Interval DP Trace for s = \"" + s + "\"] ---");
        int n = s.length();
        int[][] dp = new int[n][n];

        for (int len = 2; len <= n; len++) {
            System.out.printf("Substrings of length %d:\n", len);
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1;
                if (s.charAt(i) == s.charAt(j)) {
                    dp[i][j] = dp[i + 1][j - 1];
                    System.out.printf("  s[%d..%d] (\"%s\"): MATCH '%c' == '%c' -> dp[%d][%d] = %d\n",
                            i, j, s.substring(i, j + 1), s.charAt(i), s.charAt(j), i + 1, j - 1, dp[i][j]);
                } else {
                    dp[i][j] = 1 + Math.min(dp[i + 1][j], dp[i][j - 1]);
                    System.out.printf("  s[%d..%d] (\"%s\"): MISMATCH '%c' != '%c' -> 1 + min(%d, %d) = %d\n",
                            i, j, s.substring(i, j + 1), s.charAt(i), s.charAt(j), dp[i + 1][j], dp[i][j - 1], dp[i][j]);
                }
            }
        }

        String palindrome = generateShortestPalindrome(s);
        System.out.println("Trace Result: Min Insertions = " + dp[0][n - 1] +
                " (Resulting Palindrome = \"" + palindrome + "\")");
        return dp[0][n - 1];
    }

    // =========================================================================
    // Test Suite Runner
    // =========================================================================
    static class TestCase {
        int id;
        String desc;
        String input;
        int expectedInsertions;

        TestCase(int id, String desc, String input, int expectedInsertions) {
            this.id = id;
            this.desc = desc;
            this.input = input;
            this.expectedInsertions = expectedInsertions;
        }
    }

    public static void main(String[] args) {
        System.out.println("==============================================================================");
        System.out.println("   COMPREHENSIVE TEST SUITE: MIN INSERTIONS TO MAKE PALINDROME (LC 1312)      ");
        System.out.println("==============================================================================\n");

        // Run visual trace on "mbadm"
        minInsertionsWithTrace("mbadm");

        TestCase[] tests = new TestCase[]{
                new TestCase(1, "LeetCode Example 1 (already palindrome)", "zzazz", 0),
                new TestCase(2, "LeetCode Example 2", "mbadm", 2),
                new TestCase(3, "LeetCode Example 3", "leetcode", 5),
                new TestCase(4, "Single character string", "a", 0),
                new TestCase(5, "Two same characters", "aa", 0),
                new TestCase(6, "Two distinct characters", "ab", 1),
                new TestCase(7, "Three distinct characters", "abc", 2),
                new TestCase(8, "Four distinct characters", "abcd", 3),
                new TestCase(9, "Even-length palindrome", "noon", 0),
                new TestCase(10, "Repeated same characters", "aaaaa", 0),
                new TestCase(11, "Palindromic with single middle char", "abacaba", 0),
                new TestCase(12, "Complex mixed characters", "zjveiiwvd", 5)
        };

        int passed = 0;
        int total = tests.length;

        System.out.printf("\n%-4s | %-38s | %-12s | %-8s | %-8s | %-8s | %-16s | %-6s\n",
                "#", "Description", "Input", "Expected", "SpaceOpt", "Interval", "Palindrome Built", "Status");
        System.out.println("------------------------------------------------------------------------------------------------------------------");

        for (TestCase tc : tests) {
            // For smaller strings, verify recursion
            if (tc.input.length() <= 10) {
                int resRec = minInsertionsRecursion(tc.input);
                if (resRec != tc.expectedInsertions) {
                    throw new RuntimeException("Recursion failed on " + tc.input);
                }
            }
            int resMemo = minInsertionsMemoization(tc.input);
            int resTab = minInsertionsTabulation(tc.input);
            int resSpace = minInsertionsSpaceOpt(tc.input);
            int resInterval = minInsertionsIntervalDP(tc.input);
            String builtPalin = generateShortestPalindrome(tc.input);

            boolean matchCount = (resMemo == tc.expectedInsertions) &&
                                 (resTab == tc.expectedInsertions) &&
                                 (resSpace == tc.expectedInsertions) &&
                                 (resInterval == tc.expectedInsertions);

            // Verify built string is palindrome and length matches input + insertions
            boolean isPalin = builtPalin.equals(new StringBuilder(builtPalin).reverse().toString()) &&
                              builtPalin.length() == tc.input.length() + tc.expectedInsertions;

            boolean ok = matchCount && isPalin;
            if (ok) passed++;

            System.out.printf("%-4d | %-38s | %-12s | %-8d | %-8d | %-8d | %-16s | %-6s\n",
                    tc.id,
                    tc.desc.length() > 38 ? tc.desc.substring(0, 35) + "..." : tc.desc,
                    tc.input,
                    tc.expectedInsertions,
                    resSpace,
                    resInterval,
                    builtPalin.length() > 16 ? builtPalin.substring(0, 13) + "..." : builtPalin,
                    ok ? "[PASS]" : "[FAIL]");
        }

        System.out.println("------------------------------------------------------------------------------------------------------------------");
        System.out.printf("Test Results: %d / %d Passed (%s)\n\n",
                passed, total, (passed == total ? "100% PASS - EXCELLENT" : "FAILURES DETECTED"));

        if (passed != total) {
            throw new RuntimeException("Assertion failed: Some tests did not pass.");
        }
    }
}
