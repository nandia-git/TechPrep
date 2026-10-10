import java.util.Arrays;

/**
 * ============================================================================
 * Problem 07: Decode Ways (LeetCode 91 - Medium)
 * Pattern 01: 1D Dynamic Programming / Linear Recurrence
 * ============================================================================
 *
 * Problem Statement:
 * A message containing letters from A-Z can be encoded into numbers using the mapping:
 * 'A' -> "1", 'B' -> "2", ..., 'Z' -> "26".
 *
 * To decode an encoded message, all the digits must be grouped then mapped back
 * into letters using the reverse of the mapping above (there may be multiple ways).
 * For example, "11106" can be mapped into:
 * - "AAJF" with the grouping (1 1 10 6)
 * - "KJF" with the grouping (11 10 6)
 * Note that "06" is invalid because '6' != "06" (no leading zeros).
 *
 * Given a string s containing only digits, return the number of ways to decode it.
 *
 * Constraints:
 * - 1 <= s.length() <= 100
 * - s contains only digits ('0' - '9').
 *
 * Implementations included:
 * 1. numDecodingsSpaceOptimized: User's Canonical O(n) Time, O(1) Space
 * 2. numDecodingsTabulation: Bottom-Up 1D DP (O(n) Time, O(n) Space)
 * 3. numDecodingsMemoizationPrefix: User's Top-Down Prefix Memoization (O(n) Time, O(n) Space)
 * 4. numDecodingsMemoizationSuffix: Top-Down Suffix Memoization (O(n) Time, O(n) Space)
 * 5. numDecodingsRecursion: Pure Recursion (O(2^n) Time, O(n) Stack)
 * 6. numDecodingsCharMath: Zero-Allocation Micro-Optimized O(1) Space
 * 7. numDecodingsWithTrace: Step-by-step visual trace for interview walkthroughs
 * ============================================================================
 */
public class DecodeWays {

    // -------------------------------------------------------------------------
    // Approach 1: User's Space-Optimized Solution (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // State: dp[i] = number of valid decodings for prefix s[0...i-1].
    // Base:  dp[0] = 1 (empty prefix has 1 valid decoding: empty string).
    // Notice dp[i] only depends on dp[i - 1] (prev1) and dp[i - 2] (prev2).
    public static int numDecodingsSpaceOptimized(String s) {
        if (s == null || s.isEmpty()) return 0;
        int n = s.length();
        int prev1 = 1; // Represents dp[i - 1], initially dp[0] = 1
        int prev2 = 0; // Represents dp[i - 2], initially dp[-1] = 0

        for (int i = 1; i <= n; i++) {
            int singlePick = 0;
            int doublePick = 0;

            int currIndexVal = s.charAt(i - 1) - '0';
            if (currIndexVal >= 1 && currIndexVal <= 9) {
                singlePick = prev1;
            }

            if (i - 2 >= 0) {
                int doubleIndexVal = Integer.parseInt(s.substring(i - 2, i));
                if (doubleIndexVal >= 10 && doubleIndexVal <= 26) {
                    doublePick = prev2;
                }
            }

            int curr = singlePick + doublePick;
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Bottom-Up Tabulation (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    // dp[i] represents the number of ways to decode prefix s[0...i-1].
    // Size is n + 1 so dp[n] is our final answer.
    public static int numDecodingsTabulation(String s) {
        if (s == null || s.isEmpty()) return 0;
        int n = s.length();
        int[] dp = new int[n + 1];
        dp[0] = 1; // Empty string prefix base case

        for (int i = 1; i <= n; i++) {
            int singlePick = 0;
            int doublePick = 0;

            int currIndexVal = s.charAt(i - 1) - '0';
            if (currIndexVal >= 1 && currIndexVal <= 9) {
                singlePick = dp[i - 1];
            }

            if (i - 2 >= 0) {
                int doubleIndexVal = Integer.parseInt(s.substring(i - 2, i));
                if (doubleIndexVal >= 10 && doubleIndexVal <= 26) {
                    doublePick = dp[i - 2];
                }
            }

            dp[i] = singlePick + doublePick;
        }

        return dp[n];
    }

    // -------------------------------------------------------------------------
    // Approach 3: User's Top-Down Prefix Memoization (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    // Recursively processes from right (index = n - 1) to left (index = 0).
    public static int numDecodingsMemoizationPrefix(String s) {
        if (s == null || s.isEmpty()) return 0;
        int n = s.length();
        int[] dp = new int[n];
        Arrays.fill(dp, -1);
        return decodeWaysPrefixHelper(n - 1, s, dp);
    }

    private static int decodeWaysPrefixHelper(int index, String s, int[] dp) {
        if (index < 0) return 1; // Successfully partitioned all characters

        if (dp[index] != -1) return dp[index];

        int singlePick = 0;
        int doublePick = 0;

        int currIndexVal = s.charAt(index) - '0';
        if (currIndexVal >= 1 && currIndexVal <= 9) {
            singlePick = decodeWaysPrefixHelper(index - 1, s, dp);
        }

        if (index - 1 >= 0) {
            int doubleIndexVal = Integer.parseInt(s.substring(index - 1, index + 1));
            if (doubleIndexVal >= 10 && doubleIndexVal <= 26) {
                doublePick = decodeWaysPrefixHelper(index - 2, s, dp);
            }
        }

        return dp[index] = singlePick + doublePick;
    }

    // -------------------------------------------------------------------------
    // Approach 4: Top-Down Suffix Memoization (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    // Standard forward perspective: decodes suffix s[index...n-1].
    public static int numDecodingsMemoizationSuffix(String s) {
        if (s == null || s.isEmpty()) return 0;
        int n = s.length();
        int[] dp = new int[n];
        Arrays.fill(dp, -1);
        return decodeWaysSuffixHelper(0, s, dp);
    }

    private static int decodeWaysSuffixHelper(int index, String s, int[] dp) {
        int n = s.length();
        if (index == n) return 1; // Reached end of string successfully
        if (s.charAt(index) == '0') return 0; // Leading zero cannot be decoded

        if (dp[index] != -1) return dp[index];

        // 1-digit choice: s[index]
        int ways = decodeWaysSuffixHelper(index + 1, s, dp);

        // 2-digit choice: s[index...index+1]
        if (index + 1 < n) {
            int twoDigitVal = (s.charAt(index) - '0') * 10 + (s.charAt(index + 1) - '0');
            if (twoDigitVal >= 10 && twoDigitVal <= 26) {
                ways += decodeWaysSuffixHelper(index + 2, s, dp);
            }
        }

        return dp[index] = ways;
    }

    // -------------------------------------------------------------------------
    // Approach 5: Pure Recursion (O(2^n) Time, O(n) Stack Space)
    // -------------------------------------------------------------------------
    public static int numDecodingsRecursion(String s) {
        if (s == null || s.isEmpty()) return 0;
        return decodeWaysPrefixRecursive(s.length() - 1, s);
    }

    private static int decodeWaysPrefixRecursive(int index, String s) {
        if (index < 0) return 1;

        int singlePick = 0;
        int doublePick = 0;

        int currIndexVal = s.charAt(index) - '0';
        if (currIndexVal >= 1 && currIndexVal <= 9) {
            singlePick = decodeWaysPrefixRecursive(index - 1, s);
        }

        if (index - 1 >= 0) {
            int doubleIndexVal = Integer.parseInt(s.substring(index - 1, index + 1));
            if (doubleIndexVal >= 10 && doubleIndexVal <= 26) {
                doublePick = decodeWaysPrefixRecursive(index - 2, s);
            }
        }

        return singlePick + doublePick;
    }

    // -------------------------------------------------------------------------
    // Approach 6: Char-Math Micro-Optimized (O(n) Time, O(1) Space, 0 Allocations)
    // -------------------------------------------------------------------------
    // Avoids substring creation and Integer.parseInt overhead completely.
    public static int numDecodingsCharMath(String s) {
        if (s == null || s.isEmpty() || s.charAt(0) == '0') return 0;
        int n = s.length();
        int prev2 = 1; // dp[0] = 1
        int prev1 = 1; // dp[1] = 1 (since s[0] != '0')

        for (int i = 2; i <= n; i++) {
            char c1 = s.charAt(i - 2);
            char c2 = s.charAt(i - 1);
            int curr = 0;

            // 1-digit check: '1' <= c2 <= '9'
            if (c2 != '0') {
                curr += prev1;
            }

            // 2-digit check: "10" <= c1c2 <= "26"
            if (c1 == '1' || (c1 == '2' && c2 <= '6')) {
                curr += prev2;
            }

            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper (For interview explanations)
    // -------------------------------------------------------------------------
    public static void numDecodingsWithTrace(String s) {
        System.out.println("============================================================================");
        System.out.printf("STEP-BY-STEP TRACE FOR INPUT: \"%s\"%n", s);
        System.out.println("----------------------------------------------------------------------------");

        if (s == null || s.isEmpty()) {
            System.out.println("Empty string => 0 ways.");
            return;
        }

        int n = s.length();
        int[] dp = new int[n + 1];
        dp[0] = 1;

        System.out.printf("Base Case: dp[0] = 1 (empty prefix)%n");

        for (int i = 1; i <= n; i++) {
            char currChar = s.charAt(i - 1);
            int single = 0;
            int pair = 0;

            if (currChar != '0') {
                single = dp[i - 1];
            }

            if (i >= 2) {
                char prevChar = s.charAt(i - 2);
                int val = (prevChar - '0') * 10 + (currChar - '0');
                if (val >= 10 && val <= 26) {
                    pair = dp[i - 2];
                }
            }

            dp[i] = single + pair;
            System.out.printf("i=%2d (char '%c'): 1-digit(%c)=%d, 2-digit(%s)=%d => dp[%d] = %d%n",
                    i, currChar,
                    currChar != '0' ? currChar : 'X', single,
                    i >= 2 ? s.substring(i - 2, i) : "N/A", pair,
                    i, dp[i]);
        }

        System.out.printf("Final Result for \"%s\": %d%n", s, dp[n]);
        System.out.println("============================================================================");
    }

    // -------------------------------------------------------------------------
    // Test Harness with 15 Comprehensive Test Cases
    // -------------------------------------------------------------------------
    private static class TestCase {
        String name;
        String s;
        int expected;
        boolean skipRecursion;

        TestCase(String name, String s, int expected, boolean skipRecursion) {
            this.name = name;
            this.s = s;
            this.expected = expected;
            this.skipRecursion = skipRecursion;
        }
    }

    public static void main(String[] args) {
        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1: "12" -> "AB" (1 2) or "L" (12)
            new TestCase("Example 1: \"12\"", "12", 2, false),

            // 2. LeetCode Example 2: "226" -> "BZ" (2 26), "VF" (22 6), "BBF" (2 2 6)
            new TestCase("Example 2: \"226\"", "226", 3, false),

            // 3. LeetCode Example 3: Leading zero invalid -> "06" -> 0
            new TestCase("Example 3: Leading Zero \"06\"", "06", 0, false),

            // 4. Single zero -> 0
            new TestCase("Single Zero: \"0\"", "0", 0, false),

            // 5. Single valid non-zero digit -> "7" -> 1
            new TestCase("Single Digit: \"7\"", "7", 1, false),

            // 6. Valid zero absorption: "10" -> "J" (10)
            new TestCase("Valid Zero Ending: \"10\"", "10", 1, false),

            // 7. Valid zero absorption: "20" -> "T" (20)
            new TestCase("Valid Zero Ending: \"20\"", "20", 1, false),

            // 8. Invalid zero ending: "30" -> '0' cannot stand alone, '30' > 26
            new TestCase("Invalid Zero Ending: \"30\"", "30", 0, false),

            // 9. Consecutive zeros: "100" -> 0
            new TestCase("Consecutive Zeros: \"100\"", "100", 0, false),

            // 10. Intermediate zero valid: "2101" -> (2, 10, 1) -> 1
            new TestCase("Intermediate Zero: \"2101\"", "2101", 1, false),

            // 11. Boundary upper 26: "26" -> (2,6) or (26) -> 2
            new TestCase("Boundary 26: \"26\"", "26", 2, false),

            // 12. Boundary over 26: "27" -> only (2,7) -> 1
            new TestCase("Boundary 27: \"27\"", "27", 1, false),

            // 13. All ones: "1111" -> Fibonacci sequence: F(5) = 5
            new TestCase("All Ones: \"1111\"", "1111", 5, false),

            // 14. Complex string from problem description: "11106" -> 2
            new TestCase("Mixed with zero: \"11106\"", "11106", 2, false),

            // 15. Alternating 1s and 2s: "12121" -> 8
            new TestCase("Alternating: \"12121\"", "12121", 8, false),

            // 16. Long valid sequence: "1111111111" (10 ones) -> F(11) = 89
            new TestCase("10 Ones: \"1111111111\"", "1111111111", 89, false),

            // 17. Large Stress Test (Length 60) - skips recursion to avoid TLE
            buildLargeStressTest()
        };

        System.out.println("============================================================================");
        System.out.println("TEST SUITE: Problem 07 - Decode Ways (LeetCode 91)");
        System.out.println("============================================================================");

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];

            int spaceRes = numDecodingsSpaceOptimized(tc.s);
            int tabRes = numDecodingsTabulation(tc.s);
            int memoPreRes = numDecodingsMemoizationPrefix(tc.s);
            int memoSufRes = numDecodingsMemoizationSuffix(tc.s);
            int charMathRes = numDecodingsCharMath(tc.s);
            int recRes = tc.skipRecursion ? tc.expected : numDecodingsRecursion(tc.s);

            boolean pass = (spaceRes == tc.expected)
                    && (tabRes == tc.expected)
                    && (memoPreRes == tc.expected)
                    && (memoSufRes == tc.expected)
                    && (charMathRes == tc.expected)
                    && (recRes == tc.expected);

            if (pass) {
                passed++;
                System.out.printf("Test %2d: [PASS] %-38s => Result: %d%n", (i + 1), tc.name, spaceRes);
            } else {
                failed++;
                System.out.printf("Test %2d: [FAIL] %-38s => Expected: %d, Space:%d, Tab:%d, PreMemo:%d, SufMemo:%d, CharMath:%d%n",
                        (i + 1), tc.name, tc.expected, spaceRes, tabRes, memoPreRes, memoSufRes, charMathRes);
            }
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%s)%n", passed, tests.length,
                failed == 0 ? "100% PASS - ALL IMPLEMENTATIONS VERIFIED" : "FAILURES DETECTED");
        System.out.println("============================================================================");

        // Visual traces
        numDecodingsWithTrace("226");
        numDecodingsWithTrace("11106");
    }

    private static TestCase buildLargeStressTest() {
        // String of 30 "10"s: "101010...10"
        // Every "10" has exactly 1 valid decoding ('J').
        // Therefore, (1)^30 = 1 way.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 30; i++) {
            sb.append("10");
        }
        return new TestCase("Large Stress Test: 30 consecutive '10's", sb.toString(), 1, true);
    }
}
