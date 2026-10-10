import java.util.Arrays;

/**
 * Problem 18: Special Array With X Elements Greater Than or Equal X (LeetCode 1608)
 * Pattern: Binary Search on Partition Index / BS on Value Space [1, n] / Suffix Counting Sort
 *
 * Approaches Implemented:
 * 1. specialArrayUserBS       : Binary Search on Partition Index (User's Solution) - O(n log n)
 * 2. specialArrayCountingSort : Suffix Sum Counting Sort (Globally Optimal 0ms) - O(n) time, O(n) space
 * 3. specialArrayBSOnAnswer   : Binary Search on Answer Space x in [1, n] - O(n log n)
 * 4. specialArrayBruteForce   : Linear Verification for every x in [1, n] - O(n^2)
 */
public class SpecialArrayWithXElementsGreaterThanOrEqualX {

    // =========================================================================
    // Approach 1: Binary Search on Partition Indices (User's Solution)
    // Time: O(n log n), Space: O(1)
    // =========================================================================
    public static int specialArrayUserBS(int[] nums) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        int low = 0;
        int high = sorted.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int x = sorted.length - mid;

            // Check if exactly x elements are >= x:
            // 1. sorted[mid] must be >= x (meaning all elements from mid to n-1 are >= x)
            // 2. sorted[mid - 1] must be < x (meaning no element before mid is >= x)
            if (sorted[mid] >= x && (mid == 0 || sorted[mid - 1] < x)) {
                return x;
            } else if (sorted[mid] >= x) {
                // Too many elements are >= x (since sorted[mid - 1] >= x as well)
                // We need a larger x (which means smaller mid)
                high = mid - 1;
            } else {
                // Not enough elements are >= x
                // We need a smaller x (which means larger mid)
                low = mid + 1;
            }
        }

        return -1;
    }

    // =========================================================================
    // Approach 2: Suffix Sum Counting Sort (Globally Optimal 0ms)
    // Time: O(n), Space: O(n)
    // =========================================================================
    public static int specialArrayCountingSort(int[] nums) {
        int n = nums.length;
        int[] count = new int[n + 1];

        // Cap all values > n at n, since x can never exceed n
        for (int num : nums) {
            count[Math.min(num, n)]++;
        }

        int suffixSum = 0;
        // Count downwards from n to 1
        for (int i = n; i >= 1; i--) {
            suffixSum += count[i];
            if (suffixSum == i) {
                return i;
            }
        }

        return -1;
    }

    // =========================================================================
    // Approach 3: Binary Search on Answer Space x in [1, n]
    // Time: O(n log n), Space: O(1)
    // =========================================================================
    public static int specialArrayBSOnAnswer(int[] nums) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        int low = 1;
        int high = sorted.length;

        while (low <= high) {
            int mid = low + (high - low) / 2; // candidate x
            int count = countGreaterOrEqual(sorted, mid);

            if (count == mid) {
                return mid;
            } else if (count > mid) {
                low = mid + 1; // mid is too small, need a larger x
            } else {
                high = mid - 1; // mid is too large, need a smaller x
            }
        }

        return -1;
    }

    // Binary search for first index with value >= target
    private static int countGreaterOrEqual(int[] sorted, int target) {
        int low = 0;
        int high = sorted.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sorted[mid] >= target) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return sorted.length - low;
    }

    // =========================================================================
    // Approach 4: Brute Force Linear Scan
    // Time: O(n^2), Space: O(1)
    // =========================================================================
    public static int specialArrayBruteForce(int[] nums) {
        int n = nums.length;
        for (int x = 1; x <= n; x++) {
            int count = 0;
            for (int num : nums) {
                if (num >= x) count++;
            }
            if (count == x) return x;
        }
        return -1;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void specialArrayWithTrace(int[] nums) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("Original Input: " + Arrays.toString(nums));

        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        System.out.println("Sorted Array:   " + Arrays.toString(sorted) + ", n = " + sorted.length);

        System.out.println("\n1. Testing Every Partition Index:");
        for (int i = 0; i < sorted.length; i++) {
            int x = sorted.length - i;
            boolean cond1 = sorted[i] >= x;
            boolean cond2 = (i == 0 || sorted[i - 1] < x);
            System.out.printf("  Index %2d: val=%3d | candidate x=%2d | sorted[i]>=x: %-5s | sorted[i-1]<x: %-5s | Match: %s%n",
                    i, sorted[i], x, cond1, cond2, (cond1 && cond2 ? "YES! (Found x = " + x + ")" : "NO"));
        }

        System.out.println("\n2. Suffix Counting Sort Bucket Array:");
        int n = sorted.length;
        int[] count = new int[n + 1];
        for (int num : sorted) count[Math.min(num, n)]++;
        System.out.println("  Bucket Counts: " + Arrays.toString(count));

        int suffix = 0;
        for (int i = n; i >= 1; i--) {
            suffix += count[i];
            System.out.printf("  Candidate x = %2d -> Total elements >= x: %2d %s%n",
                    i, suffix, (suffix == i ? "<-- MATCH!" : ""));
        }
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Special Array With X Elements Greater Than or Equal X (LeetCode 1608)");
        System.out.println("========================================================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1 [3, 5]",
                new int[]{3, 5},
                2
            ),

            // Test 2: LeetCode Example 2 [0, 0]
            new TestCase(
                "LeetCode Example 2 [0, 0]",
                new int[]{0, 0},
                -1
            ),

            // Test 3: LeetCode Example 3 [0, 4, 3, 0, 4]
            new TestCase(
                "LeetCode Example 3 [0, 4, 3, 0, 4]",
                new int[]{0, 4, 3, 0, 4},
                3
            ),

            // Test 4: LeetCode Example 4 [3, 6, 7, 7, 0]
            new TestCase(
                "LeetCode Example 4 [3, 6, 7, 7, 0]",
                new int[]{3, 6, 7, 7, 0},
                -1
            ),

            // Test 5: Single element zero
            new TestCase(
                "Single element [0]",
                new int[]{0},
                -1
            ),

            // Test 6: Single element non-zero
            new TestCase(
                "Single element [5]",
                new int[]{5},
                1
            ),

            // Test 7: All elements equal and smaller than count
            new TestCase(
                "All elements equal [2, 2, 2]",
                new int[]{2, 2, 2},
                -1
            ),

            // Test 8: All elements equal to length
            new TestCase(
                "All elements equal to length [3, 3, 3]",
                new int[]{3, 3, 3},
                3
            ),

            // Test 9: All elements large (x = n)
            new TestCase(
                "All elements large [10, 20, 30, 40]",
                new int[]{10, 20, 30, 40},
                4
            ),

            // Test 10: Zeros with large numbers (x = 2)
            new TestCase(
                "Zeros and large numbers [0, 0, 0, 4, 5]",
                new int[]{0, 0, 0, 4, 5},
                2
            ),

            // Test 11: Array where no x matches
            new TestCase(
                "No matching x [1, 1, 1]",
                new int[]{1, 1, 1},
                -1
            ),

            // Test 12: Two elements no match
            new TestCase(
                "Two elements [1, 2]",
                new int[]{1, 2},
                -1
            ),

            // Test 13: Array with duplicates matching
            new TestCase(
                "Duplicates [0, 5, 5, 5, 5]",
                new int[]{0, 5, 5, 5, 5},
                4
            )
        };

        // Run visual trace on Example 3
        specialArrayWithTrace(testCases[2].nums);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resUserBS       = specialArrayUserBS(tc.nums);
            int resCountingSort = specialArrayCountingSort(tc.nums);
            int resBSOnAnswer   = specialArrayBSOnAnswer(tc.nums);
            int resBruteForce   = specialArrayBruteForce(tc.nums);

            boolean allMatch = (resUserBS == tc.expected)
                            && (resCountingSort == tc.expected)
                            && (resBSOnAnswer == tc.expected)
                            && (resBruteForce == tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-42s | Expected: %2d | Got: %2d%n",
                        i + 1, tc.name, tc.expected, resUserBS);
            } else {
                System.out.printf("[FAIL] Test %2d: %-42s%n", i + 1, tc.name);
                System.out.println("  Expected:      " + tc.expected);
                System.out.println("  User BS:       " + resUserBS);
                System.out.println("  Counting Sort: " + resCountingSort);
                System.out.println("  BS on Answer:  " + resBSOnAnswer);
                System.out.println("  Brute Force:   " + resBruteForce);
            }
        }

        System.out.println("========================================================================================");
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
        int expected;

        public TestCase(String name, int[] nums, int expected) {
            this.name = name;
            this.nums = nums;
            this.expected = expected;
        }
    }
}
