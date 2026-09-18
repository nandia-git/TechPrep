package BinarySearch.Pattern09_HardVariants.Problem01_PartitionArrayIntoTwoArraysToMinimizeSumDifference;

import java.util.*;

/**
 * ============================================================================
 * Problem: Partition Array Into Two Arrays to Minimize Sum Difference
 * LeetCode: 2035 (Hard)
 * Pattern: Meet in the Middle + Binary Search (Advanced Search on Subsets)
 * ============================================================================
 *
 * Problem Statement:
 * You are given an integer array 'nums' of 2 * n integers.
 * You need to partition 'nums' into two arrays of length 'n' each to minimize
 * the absolute difference of their sums: |sum(arr1) - sum(arr2)|.
 * Return the minimum possible absolute difference.
 *
 * Why this is NOT a Dynamic Programming problem:
 * 1. Array length is 2*n, where n <= 15 (2*n <= 30).
 * 2. Numbers can be negative (-10^7 <= nums[i] <= 10^7).
 * 3. Total sum can reach 300,000,000 (300 million).
 *    A DP array of size 300 million causes an immediate Memory Limit Exceeded!
 * 4. Each partition MUST have length EXACTLY n.
 *
 * The Core Insight (Meet in the Middle):
 * - Generating subsets for 2*n = 30 elements is 2^30 ≈ 1,000,000,000 (TLE).
 * - Splitting into two halves of size n = 15 reduces the space to 2^15 = 32,768!
 * - If we pick k elements from the Left half, we MUST pick (n - k) elements
 *   from the Right half so the total elements picked is k + (n - k) = n.
 * - For each left sum, use BINARY SEARCH on the sorted right sums to find
 *   the closest complement to totalSum / 2!
 * ============================================================================
 */
public class PartitionArrayIntoTwoArraysToMinimizeSumDifference {

    // ========================================================================
    // Optimal Solution: Meet in the Middle + Binary Search
    // Time Complexity:  O(n^2 * 2^n)  [Under 50ms for n = 15]
    // Space Complexity: O(2^n)
    // ========================================================================
    public int minimumDifference(int[] nums) {
        int totalLen = nums.length;
        int n = totalLen / 2; // Each partition must contain exactly n elements

        int totalSum = 0;
        for (int x : nums) totalSum += x;

        // 1. Split array into Left and Right halves of size n
        int[] left = Arrays.copyOfRange(nums, 0, n);
        int[] right = Arrays.copyOfRange(nums, n, totalLen);

        // 2. Generate all subset sums grouped by number of elements chosen (k from 0 to n)
        List<Integer>[] leftSums = generateSubsetSums(left, n);
        List<Integer>[] rightSums = generateSubsetSums(right, n);

        // 3. Sort each bucket of rightSums to enable Binary Search
        for (int k = 0; k <= n; k++) {
            Collections.sort(rightSums[k]);
        }

        int minDiff = Integer.MAX_VALUE;

        // 4. Pair k elements from left with (n - k) elements from right
        for (int k = 0; k <= n; k++) {
            List<Integer> leftList = leftSums[k];
            List<Integer> rightList = rightSums[n - k];

            for (int sLeft : leftList) {
                // We want sLeft + sRight ≈ totalSum / 2.0
                // Ideal target for sRight is (totalSum / 2.0) - sLeft
                double idealRight = (totalSum / 2.0) - sLeft;

                // Binary search for the closest element in rightList
                int idx = Collections.binarySearch(rightList, (int) Math.round(idealRight));

                if (idx >= 0) {
                    // Exact match! Difference is as small as mathematically possible
                    int s1 = sLeft + rightList.get(idx);
                    int s2 = totalSum - s1;
                    minDiff = Math.min(minDiff, Math.abs(s1 - s2));
                    if (minDiff == 0) return 0;
                } else {
                    int insertPoint = -(idx + 1);

                    // Candidate 1: Element at insertPoint (first element >= idealRight)
                    if (insertPoint < rightList.size()) {
                        int s1 = sLeft + rightList.get(insertPoint);
                        int s2 = totalSum - s1;
                        minDiff = Math.min(minDiff, Math.abs(s1 - s2));
                    }

                    // Candidate 2: Element at insertPoint - 1 (largest element <= idealRight)
                    if (insertPoint - 1 >= 0) {
                        int s1 = sLeft + rightList.get(insertPoint - 1);
                        int s2 = totalSum - s1;
                        minDiff = Math.min(minDiff, Math.abs(s1 - s2));
                    }
                }
            }
        }

        return minDiff;
    }

    /**
     * Generates all 2^n subset sums grouped into buckets by subset size k (0 <= k <= n)
     */
    @SuppressWarnings("unchecked")
    private List<Integer>[] generateSubsetSums(int[] arr, int n) {
        List<Integer>[] buckets = new ArrayList[n + 1];
        for (int i = 0; i <= n; i++) {
            buckets[i] = new ArrayList<>();
        }

        int totalSubsets = 1 << n; // 2^n
        for (int mask = 0; mask < totalSubsets; mask++) {
            int count = Integer.bitCount(mask);
            int sum = 0;
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {
                    sum += arr[i];
                }
            }
            buckets[count].add(sum);
        }

        return buckets;
    }

    // ========================================================================
    // Visual Trace Demonstration Helper
    // ========================================================================
    public static void minimumDifferenceWithTrace(int[] nums) {
        int totalLen = nums.length;
        int n = totalLen / 2;
        int totalSum = 0;
        for (int x : nums) totalSum += x;

        System.out.println("\n  === TRACE: LeetCode 2035 (Meet in the Middle + Binary Search) ===");
        System.out.println("  Array: " + Arrays.toString(nums));
        System.out.println("  Array Length: " + totalLen + " -> Each partition must have n = " + n + " elements");
        System.out.println("  Total Sum: " + totalSum + " | Ideal Half-Sum: " + (totalSum / 2.0));

        PartitionArrayIntoTwoArraysToMinimizeSumDifference solver = new PartitionArrayIntoTwoArraysToMinimizeSumDifference();
        int res = solver.minimumDifference(nums);
        System.out.println("  --> Minimum Absolute Sum Difference: " + res);
    }

    // ========================================================================
    // Comprehensive Test Runner (12 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        PartitionArrayIntoTwoArraysToMinimizeSumDifference solver = new PartitionArrayIntoTwoArraysToMinimizeSumDifference();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" LeetCode 2035: Partition Array Into Two Arrays to Minimize Sum Difference");
        System.out.println(" Advanced Binary Search: Meet in the Middle Test Suite");
        System.out.println("============================================================================");

        int[][] testArrays = {
            // 1. LeetCode Example 1: [3, 9, 7, 3] -> 2 ([3, 9] vs [7, 3] => 12 vs 10)
            {3, 9, 7, 3},
            // 2. LeetCode Example 2: [-36, 36] -> 72
            {-36, 36},
            // 3. LeetCode Example 3: [2, -1, 0, 4, -2, -9] -> 0 ([-1, 0, -2] vs [2, 4, -9] => -3 vs -3)
            {2, -1, 0, 4, -2, -9},
            // 4. All zeros: [0, 0] -> 0
            {0, 0},
            // 5. Four zeros: [0, 0, 0, 0] -> 0
            {0, 0, 0, 0},
            // 6. Identical negative numbers: [-5, -5, -5, -5] -> 0
            {-5, -5, -5, -5},
            // 7. Alternating signs: [1, -1, 2, -2] -> 0 ([1, -1] vs [2, -2])
            {1, -1, 2, -2},
            // 8. Odd total sum: [1, 2, 3, 5] -> 1 ([1, 5] vs [2, 3] => 6 vs 5)
            {1, 2, 3, 5},
            // 9. Large values (+/- 10 million): [10000000, -10000000] -> 20000000
            {10000000, -10000000},
            // 10. 6-element mixed: [76, 8, 45, 20, 74, 84] -> 9
            {76, 8, 45, 20, 74, 84},
            // 11. 4-element equal partition: [1, 2, 8, 9] -> 0 ([1, 9]=10 vs [2, 8]=10)
            {1, 2, 8, 9},
            // 12. Negative skew: [-10, -20, 5, 10] -> 5 ([-20, 10]=-10 vs [-10, 5]=-5 => diff=5)
            {-10, -20, 5, 10}
        };

        int[] expected = {
            2,        // 1
            72,       // 2
            0,        // 3
            0,        // 4
            0,        // 5
            0,        // 6
            0,        // 7
            1,        // 8
            20000000, // 9
            9,        // 10
            0,        // 11
            5         // 12
        };

        String[] descriptions = {
            "LeetCode Ex 1: [3, 9, 7, 3]",
            "LeetCode Ex 2: [-36, 36]",
            "LeetCode Ex 3: [2, -1, 0, 4, -2, -9]",
            "All zeros [0, 0]",
            "Four zeros [0, 0, 0, 0]",
            "All negatives [-5, -5, -5, -5]",
            "Alternating signs [1, -1, 2, -2]",
            "Odd total sum [1, 2, 3, 5]",
            "Large numbers (+/- 10M)",
            "6-element mixed numbers",
            "4-element equal partition [1, 2, 8, 9]",
            "Negative skew [-10, -20, 5, 10]"
        };

        for (int t = 0; t < testArrays.length; t++) {
            total++;
            int[] nums = testArrays[t];
            int exp = expected[t];
            int actual = solver.minimumDifference(nums);

            if (actual == exp) {
                passed++;
                System.out.printf("Test %2d: %-38s | Expected: %8d | Actual: %8d -> [PASS]\n",
                        (t + 1), descriptions[t], exp, actual);
            } else {
                System.out.printf("Test %2d: %-38s | Expected: %8d | Actual: %8d -> [FAIL]\n",
                        (t + 1), descriptions[t], exp, actual);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (LeetCode Example 3)");
        System.out.println("============================================================================");
        minimumDifferenceWithTrace(testArrays[2]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)\n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
