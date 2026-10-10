package DynamicProgramming.Pattern04_DP_on_Strings.Problem03_LongestCommonSubstring;

import java.util.Arrays;

/**
 * Problem 03: Longest Common Substring (LCSubstring)
 * Difficulty: Medium
 * Pattern: DP on Strings (Contiguous Streak Matching & Reset Invariant)
 *
 * Given two strings str1 and str2, find the length of the longest contiguous
 * common substring. Also supports extracting the actual substring string.
 */
public class LongestCommonSubstring {

    // =========================================================================
    // Implementation 1: User's 2-Row Space-Optimized DP (O(m * n) Time, O(n) Space)
    // =========================================================================
    /**
     * Maintains two 1D arrays: prev (row i-1) and curr (row i).
     * On match: curr[j] = 1 + prev[j-1].
     * On mismatch: curr[j] = 0 (default in freshly allocated array).
     */
    public static int longestCommonSubstrTwoRows(String str1, String str2) {
        if (str1 == null || str2 == null || str1.isEmpty() || str2.isEmpty()) {
            return 0;
        }

        int m = str1.length();
        int n = str2.length();
        int[] prev = new int[n + 1];
        int max = 0;

        for (int i = 1; i <= m; i++) {
            int[] curr = new int[n + 1];
            for (int j = 1; j <= n; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    curr[j] = 1 + prev[j - 1];
                    max = Math.max(max, curr[j]);
                }
            }
            prev = curr;
        }

        return max;
    }

    // =========================================================================
    // Implementation 2: Full 2D Tabulation (O(m * n) Time, O(m * n) Space)
    // =========================================================================
    /**
     * Explicit 2D matrix DP.
     * dp[i][j] represents length of longest common substring ending at str1[i-1] and str2[j-1].
     * If str1[i-1] != str2[j-1], dp[i][j] = 0.
     */
    public static int longestCommonSubstrTabulation(String str1, String str2) {
        if (str1 == null || str2 == null || str1.isEmpty() || str2.isEmpty()) {
            return 0;
        }

        int m = str1.length();
        int n = str2.length();
        int[][] dp = new int[m + 1][n + 1];
        int max = 0;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                    max = Math.max(max, dp[i][j]);
                } else {
                    dp[i][j] = 0;
                }
            }
        }

        return max;
    }

    // =========================================================================
    // Implementation 3: Single 1D Array Space Optimization (O(m * n) Time, O(n) Space)
    // =========================================================================
    /**
     * Traverses j backwards from n down to 1.
     * Since dp[j] relies on dp[j-1] from the previous row, iterating backwards
     * ensures dp[j-1] has NOT yet been overwritten by row i.
     * Crucial: On mismatch, dp[j] must be explicitly reset to 0!
     */
    public static int longestCommonSubstrSingleRow(String str1, String str2) {
        if (str1 == null || str2 == null || str1.isEmpty() || str2.isEmpty()) {
            return 0;
        }

        int m = str1.length();
        int n = str2.length();
        int[] dp = new int[n + 1];
        int max = 0;

        for (int i = 1; i <= m; i++) {
            for (int j = n; j >= 1; j--) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[j] = 1 + dp[j - 1];
                    max = Math.max(max, dp[j]);
                } else {
                    dp[j] = 0; // streak broken; must overwrite previous row's value!
                }
            }
        }

        return max;
    }

    // =========================================================================
    // Implementation 4: Substring Extraction (Returns the actual string)
    // =========================================================================
    /**
     * Unlike Subsequence where backwalking the 2D table is required,
     * a substring is contiguous. We only need the ending index in str1 where max occurred!
     * Extraction is O(1) time after DP completes.
     */
    public static String printLongestCommonSubstr(String str1, String str2) {
        if (str1 == null || str2 == null || str1.isEmpty() || str2.isEmpty()) {
            return "";
        }

        int m = str1.length();
        int n = str2.length();
        int[] dp = new int[n + 1];
        int maxLen = 0;
        int endIndexInStr1 = 0; // 1-indexed

        for (int i = 1; i <= m; i++) {
            for (int j = n; j >= 1; j--) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[j] = 1 + dp[j - 1];
                    if (dp[j] > maxLen) {
                        maxLen = dp[j];
                        endIndexInStr1 = i;
                    }
                } else {
                    dp[j] = 0;
                }
            }
        }

        if (maxLen == 0) return "";
        return str1.substring(endIndexInStr1 - maxLen, endIndexInStr1);
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static int longestCommonSubstrWithTrace(String str1, String str2) {
        System.out.println("\n--- [Visual DP Trace for: str1 = \"" + str1 + "\", str2 = \"" + str2 + "\"] ---");
        int m = str1.length();
        int n = str2.length();
        int[][] dp = new int[m + 1][n + 1];
        int max = 0;
        int maxI = 0;

        for (int i = 1; i <= m; i++) {
            char c1 = str1.charAt(i - 1);
            System.out.printf("Row i=%d ('%c'):\n", i, c1);
            for (int j = 1; j <= n; j++) {
                char c2 = str2.charAt(j - 1);
                if (c1 == c2) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                    System.out.printf("  MATCH at str2[%d] ('%c') -> dp[%d][%d] = 1 + dp[%d][%d] = %d",
                            j - 1, c2, i, j, i - 1, j - 1, dp[i][j]);
                    if (dp[i][j] > max) {
                        max = dp[i][j];
                        maxI = i;
                        System.out.printf(" [NEW GLOBAL MAX = %d]", max);
                    }
                    System.out.println();
                } else {
                    dp[i][j] = 0;
                }
            }
        }

        System.out.println("Trace Result: Max Length = " + max +
                (max > 0 ? " (Substring = \"" + str1.substring(maxI - max, maxI) + "\")" : ""));
        return max;
    }

    // =========================================================================
    // Test Suite Runner
    // =========================================================================
    static class TestCase {
        int id;
        String desc;
        String str1;
        String str2;
        int expectedLen;
        String expectedSubstr;

        TestCase(int id, String desc, String str1, String str2, int expectedLen, String expectedSubstr) {
            this.id = id;
            this.desc = desc;
            this.str1 = str1;
            this.str2 = str2;
            this.expectedLen = expectedLen;
            this.expectedSubstr = expectedSubstr;
        }
    }

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("   COMPREHENSIVE TEST SUITE: LONGEST COMMON SUBSTRING (LCSubstring)   ");
        System.out.println("======================================================================\n");

        // Run visual trace on classic example
        longestCommonSubstrWithTrace("ABCDGH", "ACDGHR");

        TestCase[] tests = new TestCase[]{
                new TestCase(1, "Classic standard GFG example", "ABCDGH", "ACDGHR", 4, "CDGH"),
                new TestCase(2, "Subsequence vs Substring contrast (no skipping)", "ABC", "ACB", 1, "A"),
                new TestCase(3, "Completely disjoint strings", "XYZ", "ABC", 0, ""),
                new TestCase(4, "Identical full strings", "abcdef", "abcdef", 6, "abcdef"),
                new TestCase(5, "Substr at end of str1", "hello world", "world", 5, "world"),
                new TestCase(6, "Single char match", "a", "a", 1, "a"),
                new TestCase(7, "Single char mismatch", "a", "b", 0, ""),
                new TestCase(8, "Multiple matches with different lengths", "abcde", "abfde", 2, "de"), // "ab" or "de"
                new TestCase(9, "Repeated character runs", "aaaa", "aaa", 3, "aaa"),
                new TestCase(10, "Common prefix match", "prefix_test", "prefix_sample", 7, "prefix_"),
                new TestCase(11, "Common middle substring", "pre_middle_post", "x_middle_y", 8, "_middle_"),
                new TestCase(12, "Alternating periodic pattern", "ababab", "baba", 4, "baba")
        };

        int passed = 0;
        int total = tests.length;

        System.out.printf("\n%-4s | %-38s | %-16s | %-16s | %-8s | %-8s | %-8s | %-6s\n",
                "#", "Description", "str1", "str2", "Expected", "2-Row", "1D-Rev", "Status");
        System.out.println("----------------------------------------------------------------------------------------------------------------------");

        for (TestCase tc : tests) {
            int resTwoRow = longestCommonSubstrTwoRows(tc.str1, tc.str2);
            int resTab = longestCommonSubstrTabulation(tc.str1, tc.str2);
            int res1D = longestCommonSubstrSingleRow(tc.str1, tc.str2);
            String actualSubstr = printLongestCommonSubstr(tc.str1, tc.str2);

            boolean matchLen = (resTwoRow == tc.expectedLen) && (resTab == tc.expectedLen) && (res1D == tc.expectedLen);
            boolean matchSubstr = actualSubstr.length() == tc.expectedLen && (tc.expectedLen == 0 || tc.str2.contains(actualSubstr));

            boolean ok = matchLen && matchSubstr;
            if (ok) passed++;

            System.out.printf("%-4d | %-38s | %-16s | %-16s | %-8d | %-8d | %-8d | %-6s\n",
                    tc.id,
                    tc.desc.length() > 38 ? tc.desc.substring(0, 35) + "..." : tc.desc,
                    tc.str1.length() > 16 ? tc.str1.substring(0, 13) + "..." : tc.str1,
                    tc.str2.length() > 16 ? tc.str2.substring(0, 13) + "..." : tc.str2,
                    tc.expectedLen,
                    resTwoRow,
                    res1D,
                    ok ? "[PASS]" : "[FAIL]");
        }

        System.out.println("----------------------------------------------------------------------------------------------------------------------");
        System.out.printf("Test Results: %d / %d Passed (%s)\n\n",
                passed, total, (passed == total ? "100% PASS - EXCELLENT" : "FAILURES DETECTED"));

        if (passed != total) {
            throw new RuntimeException("Assertion failed: Some tests did not pass.");
        }
    }
}
