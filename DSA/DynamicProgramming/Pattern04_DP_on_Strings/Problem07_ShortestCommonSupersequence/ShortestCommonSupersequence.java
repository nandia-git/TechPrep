package DynamicProgramming.Pattern04_DP_on_Strings.Problem07_ShortestCommonSupersequence;

import java.util.Arrays;

/**
 * Problem 07: Shortest Common Supersequence (LeetCode 1092 - Hard)
 * Difficulty: Hard
 * Pattern: DP on Strings (LCS Dual, Direct SCS DP, Two-Pointer Merge & Hirschberg's Algorithm)
 *
 * This class provides 5 distinct solution strategies + 1 space-optimized length solver:
 *  1. LCS Table + Backwalking (Standard & Optimal)
 *  2. Direct SCS DP Table + Backwalking (Without LCS reduction)
 *  3. Two-Pointer Merge around Precomputed LCS String
 *  4. Top-Down Recursion with String Memoization
 *  5. Hirschberg's Algorithm (Divide-and-Conquer DP in O(min(m, n)) Space)
 *  6. Space-Optimized Length Calculation (O(n) auxiliary space)
 */
public class ShortestCommonSupersequence {

    // =========================================================================
    // Approach 1: 2D LCS Table + Backwalking (User's Solution)
    // Time: O(m * n), Space: O(m * n)
    // =========================================================================
    public static String shortestCommonSupersequence(String str1, String str2) {
        if (str1 == null || str1.isEmpty()) return str2 == null ? "" : str2;
        if (str2 == null || str2.isEmpty()) return str1;

        int m = str1.length();
        int n = str2.length();
        int[][] dp = new int[m + 1][n + 1];

        // Step 1: Compute standard LCS table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        // Step 2: Backwalk table from (m, n) down to (0, 0)
        int i = m;
        int j = n;
        StringBuilder sb = new StringBuilder();

        while (i > 0 && j > 0) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                sb.append(str1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) {
                sb.append(str1.charAt(i - 1));
                i--;
            } else {
                sb.append(str2.charAt(j - 1));
                j--;
            }
        }

        while (i > 0) {
            sb.append(str1.charAt(i - 1));
            i--;
        }
        while (j > 0) {
            sb.append(str2.charAt(j - 1));
            j--;
        }

        return sb.reverse().toString();
    }

    // =========================================================================
    // Approach 2: Direct SCS Dynamic Programming (Without LCS reduction)
    //
    // Recurrence for SCS length directly:
    //   scs[i][0] = i, scs[0][j] = j
    //   if str1[i-1] == str2[j-1]: scs[i][j] = 1 + scs[i-1][j-1]
    //   else:                      scs[i][j] = 1 + min(scs[i-1][j], scs[i][j-1])
    //
    // Notice: While LCS takes max(up, left), direct SCS takes min(up, left)!
    // Time: O(m * n), Space: O(m * n)
    // =========================================================================
    public static String shortestCommonSupersequenceDirectDP(String str1, String str2) {
        if (str1 == null || str1.isEmpty()) return str2 == null ? "" : str2;
        if (str2 == null || str2.isEmpty()) return str1;

        int m = str1.length();
        int n = str2.length();
        int[][] scs = new int[m + 1][n + 1];

        // Base cases: matching with empty string requires taking all characters
        for (int i = 0; i <= m; i++) scs[i][0] = i;
        for (int j = 0; j <= n; j++) scs[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    scs[i][j] = 1 + scs[i - 1][j - 1]; // Shared character counted once
                } else {
                    scs[i][j] = 1 + Math.min(scs[i - 1][j], scs[i][j - 1]); // Pick shorter path
                }
            }
        }

        // Backwalk following the minimum path
        int i = m;
        int j = n;
        StringBuilder sb = new StringBuilder();

        while (i > 0 && j > 0) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                sb.append(str1.charAt(i - 1));
                i--;
                j--;
            } else if (scs[i - 1][j] <= scs[i][j - 1]) {
                sb.append(str1.charAt(i - 1));
                i--;
            } else {
                sb.append(str2.charAt(j - 1));
                j--;
            }
        }

        while (i > 0) {
            sb.append(str1.charAt(i - 1));
            i--;
        }
        while (j > 0) {
            sb.append(str2.charAt(j - 1));
            j--;
        }

        return sb.reverse().toString();
    }

    // =========================================================================
    // Approach 3: Two Pointers + Precomputed LCS String
    //
    // 1. Extract the actual LCS string using standard LCS print logic.
    // 2. Advance through str1 and str2 simultaneously using two pointers:
    //    - Emit all characters up to the next LCS character.
    //    - Emit the shared LCS character once.
    // 3. Emit remaining tails of both strings.
    // Time: O(m * n), Space: O(m * n)
    // =========================================================================
    public static String shortestCommonSupersequenceTwoPointers(String str1, String str2) {
        if (str1 == null || str1.isEmpty()) return str2 == null ? "" : str2;
        if (str2 == null || str2.isEmpty()) return str1;

        String lcs = getLCSString(str1, str2);
        StringBuilder sb = new StringBuilder();
        int p1 = 0;
        int p2 = 0;

        for (int k = 0; k < lcs.length(); k++) {
            char target = lcs.charAt(k);
            while (p1 < str1.length() && str1.charAt(p1) != target) {
                sb.append(str1.charAt(p1++));
            }
            while (p2 < str2.length() && str2.charAt(p2) != target) {
                sb.append(str2.charAt(p2++));
            }
            sb.append(target);
            p1++;
            p2++;
        }

        while (p1 < str1.length()) sb.append(str1.charAt(p1++));
        while (p2 < str2.length()) sb.append(str2.charAt(p2++));

        return sb.toString();
    }

    private static String getLCSString(String str1, String str2) {
        int m = str1.length();
        int n = str2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                sb.append(str1.charAt(i - 1));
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

    // =========================================================================
    // Approach 4: Top-Down Recursion with String Memoization
    //
    // scs(i, j) returns the shortest common supersequence for prefixes
    // str1[0..i] and str2[0..j].
    // Time: O(m * n * (m + n)), Space: O(m * n * (m + n))
    // =========================================================================
    public static String shortestCommonSupersequenceMemo(String str1, String str2) {
        if (str1 == null || str1.isEmpty()) return str2 == null ? "" : str2;
        if (str2 == null || str2.isEmpty()) return str1;

        int m = str1.length();
        int n = str2.length();
        String[][] memo = new String[m][n];
        return scsMemoHelper(str1, str2, m - 1, n - 1, memo);
    }

    private static String scsMemoHelper(String s1, String s2, int i, int j, String[][] memo) {
        if (i < 0) return s2.substring(0, j + 1);
        if (j < 0) return s1.substring(0, i + 1);
        if (memo[i][j] != null) return memo[i][j];

        if (s1.charAt(i) == s2.charAt(j)) {
            memo[i][j] = scsMemoHelper(s1, s2, i - 1, j - 1, memo) + s1.charAt(i);
        } else {
            String take1 = scsMemoHelper(s1, s2, i - 1, j, memo) + s1.charAt(i);
            String take2 = scsMemoHelper(s1, s2, i, j - 1, memo) + s2.charAt(j);
            memo[i][j] = (take1.length() <= take2.length()) ? take1 : take2;
        }

        return memo[i][j];
    }

    // =========================================================================
    // Approach 5: Hirschberg's Algorithm (Divide & Conquer in O(min(m, n)) Space)
    //
    // Combines dynamic programming with divide and conquer:
    // 1. Splits str1 in half at mid = m / 2.
    // 2. Uses forward space-optimized DP on left half and backward space-optimized
    //    DP on right half to find the optimal split point k in str2.
    // 3. Recurses on (str1_left, str2[0..k]) and (str1_right, str2[k..n]).
    //
    // Time: O(m * n) (geometric series 1 + 1/2 + 1/4... <= 2 * mn)
    // Space: O(min(m, n)) auxiliary memory!
    // =========================================================================
    public static String shortestCommonSupersequenceHirschberg(String str1, String str2) {
        if (str1 == null || str1.isEmpty()) return str2 == null ? "" : str2;
        if (str2 == null || str2.isEmpty()) return str1;

        // Step 1: Reconstruct the LCS string in O(min(m, n)) space via Hirschberg
        String lcs = hirschbergLCS(str1, str2);

        // Step 2: Linear merge around the LCS anchor characters in O(m + n) space
        StringBuilder sb = new StringBuilder();
        int p1 = 0, p2 = 0;

        for (int k = 0; k < lcs.length(); k++) {
            char target = lcs.charAt(k);
            while (p1 < str1.length() && str1.charAt(p1) != target) {
                sb.append(str1.charAt(p1++));
            }
            while (p2 < str2.length() && str2.charAt(p2) != target) {
                sb.append(str2.charAt(p2++));
            }
            sb.append(target);
            p1++;
            p2++;
        }

        while (p1 < str1.length()) sb.append(str1.charAt(p1++));
        while (p2 < str2.length()) sb.append(str2.charAt(p2++));

        return sb.toString();
    }

    /**
     * Hirschberg's divide-and-conquer LCS string generator.
     */
    public static String hirschbergLCS(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();

        if (m == 0 || n == 0) return "";
        if (m == 1) {
            return s2.indexOf(s1.charAt(0)) != -1 ? s1 : "";
        }

        int mid = m / 2;
        String s1Left = s1.substring(0, mid);
        String s1Right = s1.substring(mid);

        // Forward space-optimized DP on left half: L1[j] = LCS(s1Left, s2[0..j])
        int[] L1 = getLcsLengths(s1Left, s2);

        // Backward space-optimized DP on right half: L2[j] = LCS(s1Right, s2[j..n])
        String s1RightRev = new StringBuilder(s1Right).reverse().toString();
        String s2Rev = new StringBuilder(s2).reverse().toString();
        int[] L2Rev = getLcsLengths(s1RightRev, s2Rev);

        // Find optimal split point k in s2 that maximizes L1[k] + L2[k]
        int maxScore = -1;
        int optimalK = 0;

        for (int j = 0; j <= n; j++) {
            int score = L1[j] + L2Rev[n - j];
            if (score > maxScore) {
                maxScore = score;
                optimalK = j;
            }
        }

        // Divide and conquer
        String leftLCS = hirschbergLCS(s1Left, s2.substring(0, optimalK));
        String rightLCS = hirschbergLCS(s1Right, s2.substring(optimalK));

        return leftLCS + rightLCS;
    }

    /**
     * Computes the last row of the LCS table in O(n) space.
     * returns arr[j] = length of LCS of s1 and s2[0..j-1].
     */
    private static int[] getLcsLengths(String s1, String s2) {
        int n = s2.length();
        int[] prev = new int[n + 1];

        for (int i = 1; i <= s1.length(); i++) {
            int[] curr = new int[n + 1];
            char c1 = s1.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                if (c1 == s2.charAt(j - 1)) {
                    curr[j] = 1 + prev[j - 1];
                } else {
                    curr[j] = Math.max(prev[j], curr[j - 1]);
                }
            }
            prev = curr;
        }
        return prev;
    }

    // =========================================================================
    // Approach 6: Space-Optimized Length Calculation (O(n) Space)
    // Computes length of SCS without full table: m + n - LCS(str1, str2)
    // Time: O(m * n), Space: O(n)
    // =========================================================================
    public static int scsLengthSpaceOpt(String str1, String str2) {
        if (str1 == null || str1.isEmpty()) return str2 == null ? 0 : str2.length();
        if (str2 == null || str2.isEmpty()) return str1.length();

        int m = str1.length();
        int n = str2.length();
        int[] prev = new int[n + 1];

        for (int i = 1; i <= m; i++) {
            int[] curr = new int[n + 1];
            for (int j = 1; j <= n; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    curr[j] = 1 + prev[j - 1];
                } else {
                    curr[j] = Math.max(prev[j], curr[j - 1]);
                }
            }
            prev = curr;
        }

        int lcsLen = prev[n];
        return m + n - lcsLen;
    }

    // =========================================================================
    // Validation Helper: Verifies that 'sub' is a valid subsequence of 'full'
    // =========================================================================
    public static boolean isSubsequence(String sub, String full) {
        int i = 0, j = 0;
        while (i < sub.length() && j < full.length()) {
            if (sub.charAt(i) == full.charAt(j)) {
                i++;
            }
            j++;
        }
        return i == sub.length();
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static String shortestCommonSupersequenceWithTrace(String str1, String str2) {
        System.out.println("\n--- [Visual SCS Trace: str1 = \"" + str1 + "\", str2 = \"" + str2 + "\"] ---");
        int m = str1.length();
        int n = str2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        int lcs = dp[m][n];
        int scsLen = m + n - lcs;
        System.out.printf("str1 length: %d, str2 length: %d\n", m, n);
        System.out.printf("LCS length: %d -> Minimum SCS length = %d + %d - %d = %d\n",
                lcs, m, n, lcs, scsLen);

        int i = m, j = n;
        StringBuilder sb = new StringBuilder();
        System.out.println("Backwalking path:");

        while (i > 0 && j > 0) {
            if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                System.out.printf("  (%d, %d): MATCH '%c' -> emit '%c', move diagonal to (%d, %d)\n",
                        i, j, str1.charAt(i - 1), str1.charAt(i - 1), i - 1, j - 1);
                sb.append(str1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) {
                System.out.printf("  (%d, %d): MISMATCH -> dp[%d][%d](%d) >= dp[%d][%d](%d) -> emit '%c' (str1), move UP to (%d, %d)\n",
                        i, j, i - 1, j, dp[i - 1][j], i, j - 1, dp[i][j - 1], str1.charAt(i - 1), i - 1, j);
                sb.append(str1.charAt(i - 1));
                i--;
            } else {
                System.out.printf("  (%d, %d): MISMATCH -> dp[%d][%d](%d) < dp[%d][%d](%d) -> emit '%c' (str2), move LEFT to (%d, %d)\n",
                        i, j, i - 1, j, dp[i - 1][j], i, j - 1, dp[i][j - 1], str2.charAt(j - 1), i, j - 1);
                sb.append(str2.charAt(j - 1));
                j--;
            }
        }

        while (i > 0) {
            System.out.printf("  Drain str1[%d] ('%c')\n", i - 1, str1.charAt(i - 1));
            sb.append(str1.charAt(i - 1));
            i--;
        }
        while (j > 0) {
            System.out.printf("  Drain str2[%d] ('%c')\n", j - 1, str2.charAt(j - 1));
            sb.append(str2.charAt(j - 1));
            j--;
        }

        String result = sb.reverse().toString();
        System.out.printf("Trace Result: SCS = \"%s\" (Length: %d)\n", result, result.length());
        return result;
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

        TestCase(int id, String desc, String str1, String str2, int expectedLen) {
            this.id = id;
            this.desc = desc;
            this.str1 = str1;
            this.str2 = str2;
            this.expectedLen = expectedLen;
        }
    }

    public static void main(String[] args) {
        System.out.println("=============================================================================");
        System.out.println("   COMPREHENSIVE TEST SUITE: SHORTEST COMMON SUPERSEQUENCE (LC 1092 - HARD)  ");
        System.out.println("=============================================================================\n");

        // Run visual trace on classic example
        shortestCommonSupersequenceWithTrace("abac", "cab");

        TestCase[] tests = new TestCase[]{
                new TestCase(1, "LeetCode Example 1", "abac", "cab", 5),
                new TestCase(2, "Identical strings", "aaaaaaaa", "aaaaaaaa", 8),
                new TestCase(3, "Completely disjoint strings", "abc", "def", 6),
                new TestCase(4, "One is subsequence of another", "abc", "ab", 3),
                new TestCase(5, "Single char match", "a", "a", 1),
                new TestCase(6, "Single char mismatch", "a", "b", 2),
                new TestCase(7, "Common prefix match", "apple", "apply", 6),
                new TestCase(8, "Common suffix match", "walking", "talking", 8),
                new TestCase(9, "Interleaved characters", "geek", "eke", 5),
                new TestCase(10, "Alternating periodic pattern", "abab", "baba", 5),
                new TestCase(11, "Repeated character variations", "bbab", "bba", 4),
                new TestCase(12, "Complex mixed vocabulary", "bleed", "blue", 6)
        };

        int passed = 0;
        int total = tests.length;

        System.out.printf("\n%-4s | %-26s | %-8s | %-8s | %-6s | %-8s | %-8s | %-8s | %-8s | %-10s | %-6s\n",
                "#", "Description", "str1", "str2", "ExpLen", "App1-LCS", "App2-Dir", "App3-2Ptr", "App4-Memo", "App5-Hirsch", "Status");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------");

        for (TestCase tc : tests) {
            String resApp1 = shortestCommonSupersequence(tc.str1, tc.str2);
            String resApp2 = shortestCommonSupersequenceDirectDP(tc.str1, tc.str2);
            String resApp3 = shortestCommonSupersequenceTwoPointers(tc.str1, tc.str2);
            String resApp4 = (tc.str1.length() <= 10 && tc.str2.length() <= 10)
                    ? shortestCommonSupersequenceMemo(tc.str1, tc.str2)
                    : resApp1;
            String resApp5 = shortestCommonSupersequenceHirschberg(tc.str1, tc.str2);

            int optLen = scsLengthSpaceOpt(tc.str1, tc.str2);

            boolean matchLen = (resApp1.length() == tc.expectedLen) &&
                               (resApp2.length() == tc.expectedLen) &&
                               (resApp3.length() == tc.expectedLen) &&
                               (resApp4.length() == tc.expectedLen) &&
                               (resApp5.length() == tc.expectedLen) &&
                               (optLen == tc.expectedLen);

            boolean sub1 = isSubsequence(tc.str1, resApp1) &&
                           isSubsequence(tc.str1, resApp2) &&
                           isSubsequence(tc.str1, resApp3) &&
                           isSubsequence(tc.str1, resApp4) &&
                           isSubsequence(tc.str1, resApp5);

            boolean sub2 = isSubsequence(tc.str2, resApp1) &&
                           isSubsequence(tc.str2, resApp2) &&
                           isSubsequence(tc.str2, resApp3) &&
                           isSubsequence(tc.str2, resApp4) &&
                           isSubsequence(tc.str2, resApp5);

            boolean ok = matchLen && sub1 && sub2;
            if (ok) passed++;

            System.out.printf("%-4d | %-26s | %-8s | %-8s | %-6d | %-8s | %-8s | %-8s | %-8s | %-10s | %-6s\n",
                    tc.id,
                    tc.desc.length() > 26 ? tc.desc.substring(0, 23) + "..." : tc.desc,
                    tc.str1,
                    tc.str2,
                    tc.expectedLen,
                    resApp1.length() > 8 ? resApp1.substring(0, 5) + "..." : resApp1,
                    resApp2.length() > 8 ? resApp2.substring(0, 5) + "..." : resApp2,
                    resApp3.length() > 8 ? resApp3.substring(0, 5) + "..." : resApp3,
                    resApp4.length() > 8 ? resApp4.substring(0, 5) + "..." : resApp4,
                    resApp5.length() > 10 ? resApp5.substring(0, 7) + "..." : resApp5,
                    ok ? "[PASS]" : "[FAIL]");
        }

        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("Test Results: %d / %d Passed across ALL 5 Strategies (%s)\n\n",
                passed, total, (passed == total ? "100% PASS - EXCELLENT" : "FAILURES DETECTED"));

        if (passed != total) {
            throw new RuntimeException("Assertion failed: Some tests did not pass.");
        }
    }
}
