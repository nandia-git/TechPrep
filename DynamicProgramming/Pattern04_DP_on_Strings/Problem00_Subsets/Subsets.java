package DynamicProgramming.Pattern04_DP_on_Strings.Problem00_Subsets;

import java.util.*;

/**
 * ============================================================================
 * Problem: Subsets & Subsequence Generation (LeetCode 78)
 * Category: Dynamic Programming - DP on Strings (Prerequisite)
 * Difficulty: Medium
 * ============================================================================
 *
 * Core Mental Model:
 *
 * 1. The Holy Grail Prerequisite for DP on Strings:
 *    - A string of length n has 2^n possible subsequences.
 *    - Generating all subsequences is isomorphic to generating all subsets of an array!
 *    - At each index i, we make a binary choice: PICK vs DON'T PICK.
 *
 * 2. Why String DP exists:
 *    - Generating 2^n subsequences is exponential.
 *    - String DP (like Longest Common Subsequence) optimizes this down to O(m * n)
 *      by evaluating optimal matching without materializing all 2^n strings!
 *
 * Implementations:
 *   1. User's Binary Pick / Don't Pick Backtracking
 *   2. Combinatorial Loop-Based Backtracking (DFS)
 *   3. Iterative Cascading
 *   4. Bitmasking / Bit Manipulation
 *   5. String Subsequence Generator (StringBuilder bridge to String DP)
 * ============================================================================
 */
public class Subsets {

    // ========================================================================
    // Implementation 1: User's Binary Pick / Don't Pick Recursion & Backtracking
    // Time: O(n * 2^n), Space: O(n) call stack
    // ========================================================================
    public List<List<Integer>> subsetsPickDontPick(int[] nums) {
        List<List<Integer>> finalList = new ArrayList<>();
        List<Integer> list = new ArrayList<>();
        subsetHelper(0, list, finalList, nums);
        return finalList;
    }

    private void subsetHelper(int index, List<Integer> list, List<List<Integer>> finalList, int[] nums) {
        if (index == nums.length) {
            finalList.add(new ArrayList<>(list)); // Deep copy to avoid reference sharing
            return;
        }

        // Choice 1: PICK nums[index]
        list.add(nums[index]);
        subsetHelper(index + 1, list, finalList, nums);

        // Backtrack: Undo choice 1
        list.remove(list.size() - 1);

        // Choice 2: DON'T PICK nums[index]
        subsetHelper(index + 1, list, finalList, nums);
    }

    // ========================================================================
    // Implementation 2: Combinatorial Loop-Based Backtracking (DFS)
    // Time: O(n * 2^n), Space: O(n) call stack
    // ========================================================================
    public List<List<Integer>> subsetsLoopBacktrack(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();
        List<Integer> current = new ArrayList<>();
        loopDfs(0, nums, current, result);
        return result;
    }

    private void loopDfs(int start, int[] nums, List<Integer> current, List<List<Integer>> result) {
        result.add(new ArrayList<>(current)); // Every prefix is a valid subset

        for (int i = start; i < nums.length; i++) {
            current.add(nums[i]);
            loopDfs(i + 1, nums, current, result);
            current.remove(current.size() - 1); // Backtrack
        }
    }

    // ========================================================================
    // Implementation 3: Iterative Cascading (Doubling Subsets)
    // Time: O(n * 2^n), Space: O(1) auxiliary (excluding output)
    // ========================================================================
    public List<List<Integer>> subsetsCascading(int[] nums) {
        List<List<Integer>> output = new ArrayList<>();
        output.add(new ArrayList<>()); // Base empty set

        for (int num : nums) {
            int currentSize = output.size();
            for (int i = 0; i < currentSize; i++) {
                List<Integer> newSubset = new ArrayList<>(output.get(i));
                newSubset.add(num);
                output.add(newSubset);
            }
        }
        return output;
    }

    // ========================================================================
    // Implementation 4: Bit Manipulation / Bitmasking (0 to 2^n - 1)
    // Time: O(n * 2^n), Space: O(1) auxiliary (excluding output)
    // ========================================================================
    public List<List<Integer>> subsetsBitmask(int[] nums) {
        int n = nums.length;
        int totalSubsets = 1 << n; // 2^n
        List<List<Integer>> result = new ArrayList<>();

        for (int mask = 0; mask < totalSubsets; mask++) {
            List<Integer> current = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if ((mask & (1 << j)) != 0) {
                    current.add(nums[j]);
                }
            }
            result.add(current);
        }
        return result;
    }

    // ========================================================================
    // Implementation 5: String Subsequence Generator (Bridge to String DP)
    // Generates all 2^n subsequences of a string
    // ========================================================================
    public List<String> generateStringSubsequences(String s) {
        List<String> result = new ArrayList<>();
        subseqHelper(0, new StringBuilder(), s, result);
        return result;
    }

    private void subseqHelper(int index, StringBuilder sb, String s, List<String> result) {
        if (index == s.length()) {
            result.add(sb.toString());
            return;
        }

        // Choice 1: PICK character
        sb.append(s.charAt(index));
        subseqHelper(index + 1, sb, s, result);

        // Backtrack
        sb.deleteCharAt(sb.length() - 1);

        // Choice 2: DON'T PICK character
        subseqHelper(index + 1, sb, s, result);
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public void subsetsWithTrace(int[] nums) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Generating subsets for nums = " + Arrays.toString(nums));
        List<List<Integer>> result = subsetsPickDontPick(nums);
        System.out.println("  Total Subsets Generated = 2^" + nums.length + " = " + result.size());
        for (int i = 0; i < result.size(); i++) {
            System.out.printf("    Subset %02d: %s\n", (i + 1), result.get(i));
        }
        System.out.println("  ================================================");
    }

    // ========================================================================
    // Helper: Normalize & Sort Subsets for Deterministic Comparison
    // ========================================================================
    private static List<List<Integer>> canonicalize(List<List<Integer>> subsets) {
        List<List<Integer>> copy = new ArrayList<>();
        for (List<Integer> sub : subsets) {
            List<Integer> sortedSub = new ArrayList<>(sub);
            Collections.sort(sortedSub);
            copy.add(sortedSub);
        }

        copy.sort((a, b) -> {
            int len = Math.min(a.size(), b.size());
            for (int i = 0; i < len; i++) {
                int cmp = Integer.compare(a.get(i), b.get(i));
                if (cmp != 0) return cmp;
            }
            return Integer.compare(a.size(), b.size());
        });

        return copy;
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        Subsets solver = new Subsets();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 78 - Subsets & Subsequence Generation");
        System.out.println("  (Prerequisite for Pattern 04: DP on Strings)");
        System.out.println("============================================================================\n");

        // Run visual trace
        solver.subsetsWithTrace(new int[]{1, 2, 3});
        System.out.println();

        // Demonstrate string subsequences bridge
        System.out.println("  [String DP Bridge] Subsequences of \"abc\": "
            + solver.generateStringSubsequences("abc") + "\n");

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: Standard 3-element array [1, 2, 3]",
                new int[]{1, 2, 3}, 8),
            new TestCase("Example 2: Single element [0]",
                new int[]{0}, 2),
            new TestCase("Two elements [1, 2]",
                new int[]{1, 2}, 4),
            new TestCase("Empty array []",
                new int[]{}, 1), // Only empty subset []
            new TestCase("Negative numbers [-1, -2]",
                new int[]{-1, -2}, 4),
            new TestCase("Mixed positive and negative [-1, 0, 1]",
                new int[]{-1, 0, 1}, 8),
            new TestCase("Four elements [1, 2, 3, 4] -> 2^4 = 16 subsets",
                new int[]{1, 2, 3, 4}, 16),
            new TestCase("Single negative element [-5]",
                new int[]{-5}, 2),
            new TestCase("Five elements [1, 2, 3, 4, 5] -> 2^5 = 32 subsets",
                new int[]{1, 2, 3, 4, 5}, 32)
        };

        // Fix prizeArray lambda in testCase 8
        testCases[7].nums = new int[]{-5};

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            List<List<Integer>> resPick = solver.subsetsPickDontPick(tc.nums);
            List<List<Integer>> resLoop = solver.subsetsLoopBacktrack(tc.nums);
            List<List<Integer>> resCasc = solver.subsetsCascading(tc.nums);
            List<List<Integer>> resMask = solver.subsetsBitmask(tc.nums);

            boolean sizeMatch = (resPick.size() == tc.expectedCount)
                && (resLoop.size() == tc.expectedCount)
                && (resCasc.size() == tc.expectedCount)
                && (resMask.size() == tc.expectedCount);

            List<List<Integer>> canonPick = canonicalize(resPick);
            List<List<Integer>> canonLoop = canonicalize(resLoop);
            List<List<Integer>> canonCasc = canonicalize(resCasc);
            List<List<Integer>> canonMask = canonicalize(resMask);

            boolean setsEqual = canonPick.equals(canonLoop)
                && canonPick.equals(canonCasc)
                && canonPick.equals(canonMask);

            boolean allPass = sizeMatch && setsEqual;

            System.out.printf("Test %02d: %-52s | Count: %-3d | %s\n",
                (i + 1),
                tc.description,
                resPick.size(),
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch: Size match = " + sizeMatch + ", Content match = " + setsEqual);
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL TEST CASES PASSED ACROSS ALL 4 IMPLEMENTATIONS (100% PASS)!\n");
        } else {
            System.err.println(">> SOME TEST CASES FAILED!");
            System.exit(1);
        }
    }

    private static class TestCase {
        String description;
        int[] nums;
        int expectedCount;

        TestCase(String description, int[] nums, int expectedCount) {
            this.description = description;
            this.nums = nums;
            this.expectedCount = expectedCount;
        }
    }
}
