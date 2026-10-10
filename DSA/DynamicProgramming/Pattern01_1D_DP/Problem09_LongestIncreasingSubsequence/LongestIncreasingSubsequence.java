import java.util.*;

/**
 * ============================================================================
 * Problem 09: Longest Increasing Subsequence (LeetCode 300 - Medium)
 * Pattern 01: 1D Dynamic Programming / Linear Recurrence
 * ============================================================================
 *
 * Problem Statement:
 * Given an integer array nums, return the length of the longest strictly
 * increasing subsequence.
 *
 * Constraints:
 * 1 <= nums.length <= 2500
 * -10^4 <= nums[i] <= 10^4
 *
 * Implementations included:
 * 1. lengthOfLISUserTabulation2D: User's Bottom-Up 2D Tabulation (O(n^2) Time, O(n^2) Space)
 * 2. lengthOfLISUserMemoization2D: User's Top-Down 2D Memoization (O(n^2) Time, O(n^2) Space)
 * 3. lengthOfLISUserRecursion: User's Pure Recursion (O(2^n) Time, O(n) Stack Space)
 * 4. lengthOfLISSpaceOptimized2Rows: 2-Row Space Optimization (O(n^2) Time, O(n) Space)
 * 5. lengthOfLISTabulation1D: Canonical 1D DP Tabulation (O(n^2) Time, O(n) Space)
 * 6. printLIS: Reconstructing & Printing the Actual LIS Sequence (O(n^2) Time, O(n) Space)
 * 7. lengthOfLISBinarySearch: Globally Optimal Patience Sorting (O(n log n) Time, O(n) Space)
 * 8. lengthOfLISWithTrace: Interactive Visual Tracer demonstrating tails array updates
 * ============================================================================
 */
public class LongestIncreasingSubsequence {

    // -------------------------------------------------------------------------
    // Approach 1: User's Bottom-Up 2D Tabulation
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n^2) where n = nums.length
    // Space Complexity: O(n^2) for the (n + 1) x (n + 1) dp table
    public static int lengthOfLISUserTabulation2D(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        // index -> n down to 0 | prevIndex -> -1 to n-1 (shifted by +1: 0 to n)
        int[][] dp = new int[n + 1][n + 1];

        for (int i = n - 1; i >= 0; i--) {
            for (int j = 0; j <= n; j++) {
                int notTake = dp[i + 1][j];
                int take = 0;
                if (j == 0 || nums[i] > nums[j - 1]) {
                    take = 1 + dp[i + 1][i + 1];
                }
                dp[i][j] = Math.max(notTake, take);
            }
        }
        return dp[0][0];
    }

    // -------------------------------------------------------------------------
    // Approach 2: User's Top-Down 2D Memoization
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n^2) for dp table + O(n) recursion stack
    public static int lengthOfLISUserMemoization2D(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        int[][] dp = new int[n][n + 1];
        for (int[] arr : dp) {
            Arrays.fill(arr, -1);
        }
        return memoHelper(0, -1, nums, dp);
    }

    private static int memoHelper(int index, int prevIndex, int[] nums, int[][] dp) {
        if (index == nums.length) return 0;

        if (dp[index][prevIndex + 1] != -1) {
            return dp[index][prevIndex + 1];
        }

        int notTake = memoHelper(index + 1, prevIndex, nums, dp);
        int take = 0;
        if (prevIndex == -1 || nums[index] > nums[prevIndex]) {
            take = 1 + memoHelper(index + 1, index, nums, dp);
        }

        return dp[index][prevIndex + 1] = Math.max(notTake, take);
    }

    // -------------------------------------------------------------------------
    // Approach 3: User's Pure Recursion
    // -------------------------------------------------------------------------
    // Time Complexity:  O(2^n)
    // Space Complexity: O(n) recursion stack
    public static int lengthOfLISUserRecursion(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        return recursionHelper(0, -1, nums);
    }

    private static int recursionHelper(int index, int prevIndex, int[] nums) {
        if (index == nums.length) return 0;

        int notTake = recursionHelper(index + 1, prevIndex, nums);
        int take = 0;
        if (prevIndex == -1 || nums[index] > nums[prevIndex]) {
            take = 1 + recursionHelper(index + 1, index, nums);
        }

        return Math.max(notTake, take);
    }

    // -------------------------------------------------------------------------
    // Approach 4: 2-Row Space Optimization (O(n) Space)
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n) auxiliary space
    public static int lengthOfLISSpaceOptimized2Rows(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        int[] next = new int[n + 1];
        int[] curr = new int[n + 1];

        for (int i = n - 1; i >= 0; i--) {
            for (int j = 0; j <= n; j++) {
                int notTake = next[j];
                int take = 0;
                if (j == 0 || nums[i] > nums[j - 1]) {
                    take = 1 + next[i + 1];
                }
                curr[j] = Math.max(notTake, take);
            }
            System.arraycopy(curr, 0, next, 0, n + 1);
        }
        return next[0];
    }

    // -------------------------------------------------------------------------
    // Approach 5: Canonical 1D Tabulation (LIS Ending at Index i)
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n)
    public static int lengthOfLISTabulation1D(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        int maxLIS = 1;

        for (int i = 0; i < n; i++) {
            for (int prev = 0; prev < i; prev++) {
                if (nums[prev] < nums[i]) {
                    dp[i] = Math.max(dp[i], 1 + dp[prev]);
                }
            }
            maxLIS = Math.max(maxLIS, dp[i]);
        }
        return maxLIS;
    }

    // -------------------------------------------------------------------------
    // Approach 6: Reconstructing & Printing the Actual LIS Sequence
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n)
    public static List<Integer> printLIS(int[] nums) {
        if (nums == null || nums.length == 0) return Collections.emptyList();
        int n = nums.length;
        int[] dp = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dp, 1);
        for (int i = 0; i < n; i++) parent[i] = i;

        int maxLen = 1;
        int lastIndex = 0;

        for (int i = 0; i < n; i++) {
            for (int prev = 0; prev < i; prev++) {
                if (nums[prev] < nums[i] && 1 + dp[prev] > dp[i]) {
                    dp[i] = 1 + dp[prev];
                    parent[i] = prev;
                }
            }
            if (dp[i] > maxLen) {
                maxLen = dp[i];
                lastIndex = i;
            }
        }

        List<Integer> lis = new ArrayList<>();
        int curr = lastIndex;
        while (parent[curr] != curr) {
            lis.add(nums[curr]);
            curr = parent[curr];
        }
        lis.add(nums[curr]);
        Collections.reverse(lis);
        return lis;
    }

    // -------------------------------------------------------------------------
    // Approach 7: Globally Optimal Patience Sorting (Binary Search)
    // -------------------------------------------------------------------------
    // Time Complexity:  O(n log n)
    // Space Complexity: O(n)
    public static int lengthOfLISBinarySearch(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int[] tails = new int[nums.length];
        int size = 0; // Number of active piles

        for (int x : nums) {
            // Binary search for lower bound: first element in tails >= x
            int low = 0, high = size - 1;
            int insertIdx = size;

            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (tails[mid] >= x) {
                    insertIdx = mid;
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            }

            tails[insertIdx] = x;
            if (insertIdx == size) {
                size++;
            }
        }
        return size;
    }

    // -------------------------------------------------------------------------
    // Approach 8: Step-by-Step Visual Decision Tracer
    // -------------------------------------------------------------------------
    public static int lengthOfLISWithTrace(int[] nums) {
        System.out.println("--- Tracing Patience Sorting (Binary Search) ---");
        System.out.println("Input Array: " + Arrays.toString(nums));
        int[] tails = new int[nums.length];
        int size = 0;

        for (int i = 0; i < nums.length; i++) {
            int x = nums[i];
            int low = 0, high = size - 1;
            int insertIdx = size;

            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (tails[mid] >= x) {
                    insertIdx = mid;
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            }

            tails[insertIdx] = x;
            boolean createdNewPile = (insertIdx == size);
            if (createdNewPile) {
                size++;
            }

            int[] currentTails = Arrays.copyOfRange(tails, 0, size);
            System.out.printf("  Step %2d | Element: %4d | Pile Index: %2d | Action: %-15s | Tails: %s%n",
                    i + 1, x, insertIdx,
                    createdNewPile ? "EXTEND (New)" : "REPLACE (Top)",
                    Arrays.toString(currentTails));
        }
        System.out.println("Final LIS Length: " + size + "\n");
        return size;
    }

    // =========================================================================
    // Test Harness & Comprehensive Test Cases
    // =========================================================================
    static class TestCase {
        String description;
        int[] nums;
        int expected;

        TestCase(String description, int[] nums, int expected) {
            this.description = description;
            this.nums = nums;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println(" Running Comprehensive Verification Suite for Longest Increasing Subsequence   ");
        System.out.println("================================================================================\n");

        List<TestCase> testCases = Arrays.asList(
                new TestCase("LeetCode Example 1 (Standard mixed array)",
                        new int[]{10, 9, 2, 5, 3, 7, 101, 18}, 4),
                new TestCase("LeetCode Example 2 (Repeated elements & oscillations)",
                        new int[]{0, 1, 0, 3, 2, 3}, 4),
                new TestCase("LeetCode Example 3 (All identical elements)",
                        new int[]{7, 7, 7, 7, 7, 7, 7}, 1),
                new TestCase("Strictly Decreasing Array (Every element replaces pile 0)",
                        new int[]{5, 4, 3, 2, 1}, 1),
                new TestCase("Strictly Increasing Array (Every element creates a new pile)",
                        new int[]{1, 2, 3, 4, 5, 6}, 6),
                new TestCase("Single Element Array",
                        new int[]{42}, 1),
                new TestCase("Two Elements Ascending",
                        new int[]{1, 10}, 2),
                new TestCase("Two Elements Descending",
                        new int[]{10, 1}, 1),
                new TestCase("Negative Numbers with Zero",
                        new int[]{-2, -1, -5, 0, 3, -1}, 4),
                new TestCase("Large Jump Gaps in Middle",
                        new int[]{10, 22, 9, 33, 21, 50, 41, 60, 80}, 6),
                new TestCase("Alternating Low-High Pattern",
                        new int[]{1, 100, 2, 99, 3, 98, 4}, 4),
                new TestCase("Duplicate Values Mixed with Ascending",
                        new int[]{1, 3, 6, 7, 9, 4, 10, 5, 6}, 6),
                new TestCase("All Negative Numbers",
                        new int[]{-10, -8, -5, -3, -1}, 5),
                new TestCase("Plateaus and Jumps",
                        new int[]{3, 5, 6, 2, 5, 4, 19, 5, 6, 7, 12}, 6)
        );

        int passed = 0;
        int total = testCases.size();

        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            int[] numsCopy = tc.nums.clone();

            int userTabRes = lengthOfLISUserTabulation2D(numsCopy);
            int userMemoRes = lengthOfLISUserMemoization2D(numsCopy);
            int opt2RowsRes = lengthOfLISSpaceOptimized2Rows(numsCopy);
            int tab1DRes = lengthOfLISTabulation1D(numsCopy);
            int binSearchRes = lengthOfLISBinarySearch(numsCopy);

            // Verify reconstructed sequence validity
            List<Integer> reconstructedLIS = printLIS(numsCopy);
            boolean validReconstructed = (reconstructedLIS.size() == tc.expected);
            for (int k = 1; k < reconstructedLIS.size(); k++) {
                if (reconstructedLIS.get(k) <= reconstructedLIS.get(k - 1)) {
                    validReconstructed = false;
                    break;
                }
            }

            boolean allMatch = (userTabRes == tc.expected)
                    && (userMemoRes == tc.expected)
                    && (opt2RowsRes == tc.expected)
                    && (tab1DRes == tc.expected)
                    && (binSearchRes == tc.expected)
                    && validReconstructed;

            if (numsCopy.length <= 15) {
                int recRes = lengthOfLISUserRecursion(numsCopy);
                if (recRes != tc.expected) allMatch = false;
            }

            System.out.printf("Test %2d: %-52s | Expected: %d | Actual: %d | [Reconstructed: %s]%n",
                    i + 1, tc.description, tc.expected, binSearchRes, reconstructedLIS);

            if (allMatch) {
                System.out.println("         --> Status: [PASS]");
                passed++;
            } else {
                System.out.println("         --> Status: [FAIL] Mismatch detected!");
                System.out.printf("             Details: Tab2D=%d, Memo2D=%d, Opt2Rows=%d, Tab1D=%d, BinSearch=%d%n",
                        userTabRes, userMemoRes, opt2RowsRes, tab1DRes, binSearchRes);
            }
        }

        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.printf(" Summary: %d / %d Tests Passed (%s)%n", passed, total,
                (passed == total ? "100% PASS - EXCELLENT!" : "FAILURES DETECTED"));
        System.out.println("--------------------------------------------------------------------------------\n");

        // Visual Trace Demonstration
        System.out.println("Running Visual Trace Demonstration on LeetCode Example 1:");
        lengthOfLISWithTrace(new int[]{10, 9, 2, 5, 3, 7, 101, 18});
    }
}
