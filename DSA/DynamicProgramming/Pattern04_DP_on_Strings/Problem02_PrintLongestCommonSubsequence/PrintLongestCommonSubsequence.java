package DynamicProgramming.Pattern04_DP_on_Strings.Problem02_PrintLongestCommonSubsequence;

import java.util.*;

/**
 * ============================================================================
 * Problem: Print Longest Common Subsequence (Print LCS)
 * Category: Dynamic Programming - DP on Strings (Table Backtracking)
 * Difficulty: Medium
 * ============================================================================
 *
 * Core Mental Model:
 *
 * 1. Build the 2D Tabulation Table:
 *    - dp[m + 1][n + 1] computed via standard LCS transitions in O(m * n) time.
 *
 * 2. Backtrack from (m, n) to (0, 0):
 *    - If text1[i - 1] == text2[j - 1]:
 *        Match! Append character, move diagonally to (i - 1, j - 1).
 *    - If text1[i - 1] != text2[j - 1]:
 *        Mismatch! Move in direction of larger neighbor:
 *        dp[i - 1][j] > dp[i][j - 1] ? (i - 1, j) : (i, j - 1).
 *
 * 3. Handling Multiple Valid LCS Strings:
 *    - When dp[i - 1][j] == dp[i][j - 1], multiple paths exist.
 *    - Exploring both branches via DFS generates ALL distinct LCS strings!
 * ============================================================================
 */
public class PrintLongestCommonSubsequence {

    // ========================================================================
    // Implementation 1: User's Backtracking with StringBuilder
    // Time: O(m * n) build + O(m + n) walk, Space: O(m * n) table
    // ========================================================================
    public String printLCS(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) return "";
        int m = text1.length();
        int n = text2.length();
        int[][] dp = new int[m + 1][n + 1];

        // Phase 1: Build the DP table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        // Phase 2: Backtrack path from (m, n) to (0, 0)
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
    // Implementation 2: Direct char[] Array (Zero Reverse Overhead)
    // Time: O(m * n), Space: O(m * n) table
    // ========================================================================
    public String printLCSDirectArray(String text1, String text2) {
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

        int len = dp[m][n];
        if (len == 0) return "";

        char[] lcs = new char[len];
        int index = len - 1;

        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                lcs[index--] = text1.charAt(i - 1);
                i--;
                j--;
            } else if (dp[i - 1][j] > dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }

        return new String(lcs);
    }

    // ========================================================================
    // Implementation 3: Generate ALL Distinct Longest Common Subsequences
    // Demonstrates full branching when dp[i - 1][j] == dp[i][j - 1]
    // ========================================================================
    public List<String> printAllLCS(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) {
            return Collections.singletonList("");
        }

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

        if (dp[m][n] == 0) return Collections.singletonList("");

        Map<String, Set<String>> memo = new HashMap<>();
        Set<String> allLCS = dfsAllLCS(m, n, text1, text2, dp, memo);
        List<String> result = new ArrayList<>(allLCS);
        Collections.sort(result);
        return result;
    }

    private Set<String> dfsAllLCS(int i, int j, String s1, String s2, int[][] dp, Map<String, Set<String>> memo) {
        if (i == 0 || j == 0) {
            Set<String> base = new HashSet<>();
            base.add("");
            return base;
        }

        String key = i + "," + j;
        if (memo.containsKey(key)) return memo.get(key);

        Set<String> result = new HashSet<>();
        if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
            char c = s1.charAt(i - 1);
            Set<String> sub = dfsAllLCS(i - 1, j - 1, s1, s2, dp, memo);
            for (String str : sub) {
                result.add(str + c);
            }
        } else {
            if (dp[i - 1][j] >= dp[i][j - 1]) {
                result.addAll(dfsAllLCS(i - 1, j, s1, s2, dp, memo));
            }
            if (dp[i][j - 1] >= dp[i - 1][j]) {
                result.addAll(dfsAllLCS(i, j - 1, s1, s2, dp, memo));
            }
        }

        memo.put(key, result);
        return result;
    }

    // ========================================================================
    // Validation Helper: Checks if sub is a valid subsequence of s of length expectedLen
    // ========================================================================
    public static boolean isValidCommonSubsequence(String sub, String s1, String s2, int expectedLen) {
        if (sub.length() != expectedLen) return false;
        return isSubsequence(sub, s1) && isSubsequence(sub, s2);
    }

    private static boolean isSubsequence(String sub, String full) {
        int i = 0, j = 0;
        while (i < sub.length() && j < full.length()) {
            if (sub.charAt(i) == full.charAt(j)) {
                i++;
            }
            j++;
        }
        return i == sub.length();
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public void printLCSWithTrace(String text1, String text2) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.printf("  text1 = \"%s\", text2 = \"%s\"\n", text1, text2);

        String lcs = printLCS(text1, text2);
        List<String> all = printAllLCS(text1, text2);

        System.out.println("  Reconstructed LCS: \"" + lcs + "\" (length = " + lcs.length() + ")");
        System.out.println("  All Valid LCS Strings: " + all);
        System.out.println("  ================================================");
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        PrintLongestCommonSubsequence solver = new PrintLongestCommonSubsequence();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: Print Longest Common Subsequence (Pattern 04 - DP on Strings)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic multiple-LCS example
        solver.printLCSWithTrace("abac", "cab");
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: \"abcde\" and \"ace\" -> \"ace\" (len 3)",
                "abcde", "ace", 3),
            new TestCase("Example 2: Multiple valid LCS \"abac\" and \"cab\" (len 2: \"ab\" or \"ac\")",
                "abac", "cab", 2),
            new TestCase("Example 3: Disjoint characters \"abc\" and \"def\" (empty \"\")",
                "abc", "def", 0),
            new TestCase("Identical strings \"programming\" and \"programming\"",
                "programming", "programming", 11),
            new TestCase("Empty string first: \"\" and \"abc\"",
                "", "abc", 0),
            new TestCase("Empty string second: \"abc\" and \"\"",
                "abc", "", 0),
            new TestCase("Single matching character: \"a\" and \"a\"",
                "a", "a", 1),
            new TestCase("Single mismatch: \"x\" and \"y\"",
                "x", "y", 0),
            new TestCase("Interleaved DNA sequence: \"AGGTAB\" and \"GXTXAYB\" (len 4)",
                "AGGTAB", "GXTXAYB", 4),
            new TestCase("Repeated characters: \"aaaa\" and \"aa\" -> \"aa\"",
                "aaaa", "aa", 2),
            new TestCase("Subsequence with noise: \"abcde\" and \"bd\" -> \"bd\"",
                "abcde", "bd", 2),
            new TestCase("Longer spread: \"dynamic\" and \"programming\" (len 3: \"rmi\" or \"ami\")",
                "dynamic", "programming", 3)
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            String resSB = solver.printLCS(tc.text1, tc.text2);
            String resArray = solver.printLCSDirectArray(tc.text1, tc.text2);
            List<String> allLCS = solver.printAllLCS(tc.text1, tc.text2);

            boolean validSB = isValidCommonSubsequence(resSB, tc.text1, tc.text2, tc.expectedLength);
            boolean validArray = isValidCommonSubsequence(resArray, tc.text1, tc.text2, tc.expectedLength);
            boolean validAll = true;
            for (String s : allLCS) {
                if (!isValidCommonSubsequence(s, tc.text1, tc.text2, tc.expectedLength)) {
                    validAll = false;
                    break;
                }
            }

            boolean allPass = validSB && validArray && validAll;

            System.out.printf("Test %02d: %-58s | Output: %-12s | %s\n",
                (i + 1),
                tc.description,
                "\"" + resSB + "\"",
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    resSB:    \"" + resSB + "\" (valid = " + validSB + ")");
                System.out.println("    resArray: \"" + resArray + "\" (valid = " + validArray + ")");
                System.out.println("    allLCS:   " + allLCS + " (valid = " + validAll + ")");
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL TEST CASES PASSED ACROSS ALL IMPLEMENTATIONS (100% PASS)!\n");
        } else {
            System.err.println(">> SOME TEST CASES FAILED!");
            System.exit(1);
        }
    }

    private static class TestCase {
        String description;
        String text1;
        String text2;
        int expectedLength;

        TestCase(String description, String text1, String text2, int expectedLength) {
            this.description = description;
            this.text1 = text1;
            this.text2 = text2;
            this.expectedLength = expectedLength;
        }
    }
}
