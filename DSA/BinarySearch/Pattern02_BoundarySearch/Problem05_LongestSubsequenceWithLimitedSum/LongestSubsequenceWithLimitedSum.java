import java.util.*;

/**
 * Problem 20: Longest Subsequence With Limited Sum (LeetCode 2389)
 * Pattern: Greedy Smallest Elements + Monotonic Prefix Sum + Upper Bound Binary Search
 *
 * Approaches Implemented:
 * 1. answerQueriesUserBS             : Greedy Sort + Prefix Sum Array + Binary Search (User's Solution) - O(n log n + m log n)
 * 2. answerQueriesInPlaceBS          : In-Place Prefix Sum + Direct Upper Bound Return - O(n log n + m log n) [Most Optimal]
 * 3. answerQueriesBuiltInBS          : Using Java's Arrays.binarySearch - O(n log n + m log n)
 * 4. answerQueriesOfflineTwoPointers : Offline Sorted Queries with Two Pointers - O(n log n + m log m)
 * 5. answerQueriesBruteForce         : Linear Search per Query - O(n log n + m * n)
 */
public class LongestSubsequenceWithLimitedSum {

    // =========================================================================
    // Approach 1: Greedy Sort + Prefix Sum + Binary Search (User's Solution)
    // Time: O(n log n + m log n), Space: O(n)
    // =========================================================================
    public static int[] answerQueriesUserBS(int[] nums, int[] queries) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        int[] prefix = new int[sorted.length];
        prefix[0] = sorted[0];

        for (int i = 1; i < sorted.length; i++) {
            prefix[i] = prefix[i - 1] + sorted[i];
        }

        int[] ans = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int x = getLastLessEqual(queries[i], prefix);
            if (x == -1) {
                ans[i] = 0;
            } else {
                ans[i] = x + 1;
            }
        }
        return ans;
    }

    // User's binary search: LAST TRUE (prefix[mid] <= target)
    public static int getLastLessEqual(int target, int[] prefix) {
        int low = 0;
        int high = prefix.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (prefix[mid] <= target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return high;
    }

    // =========================================================================
    // Approach 2: In-Place Prefix Sum + Direct Upper Bound Return (Most Optimal)
    // Invariant: low == high + 1, so returning 'low' gives exact size directly!
    // Time: O(n log n + m log n), Space: O(1) auxiliary
    // =========================================================================
    public static int[] answerQueriesInPlaceBS(int[] nums, int[] queries) {
        int[] prefix = nums.clone();
        Arrays.sort(prefix);

        for (int i = 1; i < prefix.length; i++) {
            prefix[i] += prefix[i - 1]; // in-place prefix sum
        }

        int[] ans = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            ans[i] = upperBound(prefix, queries[i]);
        }
        return ans;
    }

    // Directly returns the count of elements <= target
    private static int upperBound(int[] arr, int target) {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] <= target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return low; // low is identically equal to high + 1 (the count!)
    }

    // =========================================================================
    // Approach 3: Using Java Built-in Arrays.binarySearch
    // Time: O(n log n + m log n), Space: O(1) auxiliary
    // =========================================================================
    public static int[] answerQueriesBuiltInBS(int[] nums, int[] queries) {
        int[] prefix = nums.clone();
        Arrays.sort(prefix);

        for (int i = 1; i < prefix.length; i++) {
            prefix[i] += prefix[i - 1];
        }

        int[] ans = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int idx = Arrays.binarySearch(prefix, queries[i]);
            // If found (idx >= 0): size is idx + 1
            // If not found (idx < 0): returns -(insertion_point) - 1, so insertion_point is -idx - 1
            ans[i] = idx >= 0 ? idx + 1 : -idx - 1;
        }
        return ans;
    }

    // =========================================================================
    // Approach 4: Offline Two-Pointer Scan with Sorted Queries
    // Time: O(n log n + m log m), Space: O(m)
    // =========================================================================
    public static int[] answerQueriesOfflineTwoPointers(int[] nums, int[] queries) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        int m = queries.length;
        Integer[] queryIndices = new Integer[m];
        for (int i = 0; i < m; i++) queryIndices[i] = i;

        // Sort query indices based on query values
        Arrays.sort(queryIndices, (a, b) -> Integer.compare(queries[a], queries[b]));

        int[] ans = new int[m];
        int sum = 0;
        int count = 0;

        for (int qIdx : queryIndices) {
            int q = queries[qIdx];
            // Greedily consume smallest numbers while budget permits
            while (count < sorted.length && sum + sorted[count] <= q) {
                sum += sorted[count];
                count++;
            }
            ans[qIdx] = count;
        }

        return ans;
    }

    // =========================================================================
    // Approach 5: Brute Force Greedy (Linear Search per Query)
    // Time: O(n log n + m * n), Space: O(1) auxiliary
    // =========================================================================
    public static int[] answerQueriesBruteForce(int[] nums, int[] queries) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        int[] ans = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int sum = 0;
            int count = 0;
            for (int val : sorted) {
                if (sum + val <= queries[i]) {
                    sum += val;
                    count++;
                } else {
                    break;
                }
            }
            ans[i] = count;
        }
        return ans;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void answerQueriesWithTrace(int[] nums, int[] queries) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("Original Input nums:    " + Arrays.toString(nums));
        System.out.println("Queries:                " + Arrays.toString(queries));

        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        System.out.println("Sorted (Greedy Order):  " + Arrays.toString(sorted));

        int[] prefix = new int[sorted.length];
        prefix[0] = sorted[0];
        for (int i = 1; i < sorted.length; i++) prefix[i] = prefix[i - 1] + sorted[i];
        System.out.println("Prefix Sums:            " + Arrays.toString(prefix));

        System.out.println("\nResolving Each Query via Binary Search (LAST TRUE: prefix[mid] <= Q):");
        for (int i = 0; i < queries.length; i++) {
            int q = queries[i];
            int low = 0, high = prefix.length - 1;

            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (prefix[mid] <= q) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }

            int size = high + 1; // == low
            System.out.printf("  Query %2d (Budget = %4d) -> Last Valid Prefix Index: %2d (Sum: %s) -> Max Size: %d%n",
                    i, q, high, (high >= 0 ? String.valueOf(prefix[high]) : "NONE"), size);
        }
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Longest Subsequence With Limited Sum (LeetCode 2389)");
        System.out.println("======================================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1",
                new int[]{4, 5, 2, 1},
                new int[]{3, 10, 21},
                new int[]{2, 3, 4}
            ),

            // Test 2: LeetCode Example 2 (Budget too small)
            new TestCase(
                "LeetCode Example 2 (Budget smaller than min)",
                new int[]{2, 3, 4, 5},
                new int[]{1},
                new int[]{0}
            ),

            // Test 3: Budget equals exact smallest element
            new TestCase(
                "Budget equals exact smallest element",
                new int[]{2, 3, 4, 5},
                new int[]{2},
                new int[]{1}
            ),

            // Test 4: Budget equals exact total sum
            new TestCase(
                "Budget equals exact total sum (2+3+4+5=14)",
                new int[]{2, 3, 4, 5},
                new int[]{14},
                new int[]{4}
            ),

            // Test 5: Budget much larger than total sum
            new TestCase(
                "Budget much larger than total sum",
                new int[]{2, 3, 4, 5},
                new int[]{1000},
                new int[]{4}
            ),

            // Test 6: Single element array matching
            new TestCase(
                "Single element array matching budget",
                new int[]{5},
                new int[]{5, 6},
                new int[]{1, 1}
            ),

            // Test 7: Single element array failing budget
            new TestCase(
                "Single element array failing budget",
                new int[]{5},
                new int[]{1, 2, 4},
                new int[]{0, 0, 0}
            ),

            // Test 8: All elements equal in nums
            new TestCase(
                "All elements equal [3, 3, 3, 3]",
                new int[]{3, 3, 3, 3},
                new int[]{2, 3, 5, 6, 8, 9, 12, 15},
                new int[]{0, 1, 1, 2, 2, 3, 4, 4}
            ),

            // Test 9: Multiple queries identical
            new TestCase(
                "Multiple queries identical",
                new int[]{1, 2, 3},
                new int[]{3, 3, 3},
                new int[]{2, 2, 2}
            ),

            // Test 10: Array already sorted
            new TestCase(
                "Array already sorted",
                new int[]{1, 2, 3, 4},
                new int[]{1, 3, 6, 10},
                new int[]{1, 2, 3, 4}
            ),

            // Test 11: Reverse sorted array
            new TestCase(
                "Reverse sorted array",
                new int[]{10, 9, 8, 7},
                new int[]{6, 7, 15, 24, 34, 40},
                new int[]{0, 1, 2, 3, 4, 4}
            ),

            // Test 12: Large values in nums and queries
            new TestCase(
                "Large values within constraints (10^6 and 10^9)",
                new int[]{1000000, 500000, 250000},
                new int[]{200000, 250000, 750000, 1750000, 2000000},
                new int[]{0, 1, 2, 3, 3}
            )
        };

        // Run visual trace on Example 1
        answerQueriesWithTrace(testCases[0].nums, testCases[0].queries);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int[] resUserBS    = answerQueriesUserBS(tc.nums, tc.queries);
            int[] resInPlace   = answerQueriesInPlaceBS(tc.nums, tc.queries);
            int[] resBuiltIn   = answerQueriesBuiltInBS(tc.nums, tc.queries);
            int[] resOffline   = answerQueriesOfflineTwoPointers(tc.nums, tc.queries);
            int[] resBF        = answerQueriesBruteForce(tc.nums, tc.queries);

            boolean allMatch = Arrays.equals(resUserBS, tc.expected)
                            && Arrays.equals(resInPlace, tc.expected)
                            && Arrays.equals(resBuiltIn, tc.expected)
                            && Arrays.equals(resOffline, tc.expected)
                            && Arrays.equals(resBF, tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-46s | Expected: %-15s | Got: %-15s%n",
                        i + 1, tc.name, Arrays.toString(tc.expected), Arrays.toString(resUserBS));
            } else {
                System.out.printf("[FAIL] Test %2d: %-46s%n", i + 1, tc.name);
                System.out.println("  Expected:   " + Arrays.toString(tc.expected));
                System.out.println("  User BS:    " + Arrays.toString(resUserBS));
                System.out.println("  In-Place BS:" + Arrays.toString(resInPlace));
                System.out.println("  BuiltIn BS: " + Arrays.toString(resBuiltIn));
                System.out.println("  Offline 2P: " + Arrays.toString(resOffline));
                System.out.println("  BruteForce: " + Arrays.toString(resBF));
            }
        }

        System.out.println("======================================================================");
        System.out.printf("Test Results: %d / %d Passed.%n", passedTests, totalTests);

        if (passedTests == totalTests) {
            System.out.println("ALL APPROACHES PASSED SUCCESSFULLY! ✓");
        } else {
            System.out.println("SOME TESTS FAILED! ✗");
        }
    }

    static class TestCase {
        String name;
        int[] nums;
        int[] queries;
        int[] expected;

        public TestCase(String name, int[] nums, int[] queries, int[] expected) {
            this.name = name;
            this.nums = nums;
            this.queries = queries;
            this.expected = expected;
        }
    }
}
