import java.util.Arrays;

/**
 * Problem 21: Maximum Count of Positive Integer and Negative Integer (LeetCode 2529)
 * Pattern: Boundary Search on Sorted Array / Unified Lower Bound / Partition Counting
 *
 * Approaches Implemented:
 * 1. maximumCountUserBS    : Dual Binary Search (User's Solution: lastNeg + firstPos) - O(log n)
 * 2. maximumCountUnifiedBS : Unified Lower Bound Helper for 0 and 1 - O(log n) [Globally Optimal]
 * 3. maximumCountLinear    : Single-Pass Linear Count - O(n)
 */
public class MaximumCountOfPositiveIntegerAndNegativeInteger {

    // =========================================================================
    // Approach 1: User's Dual Binary Search (lastNeg + firstPos)
    // Time: O(log n), Space: O(1)
    // =========================================================================
    public static int maximumCountUserBS(int[] nums) {
        int negIndex = lastNeg(nums);
        int posIndex = firstPos(nums);

        int negCount = negIndex == -1 ? 0 : negIndex + 1;
        int posCount = posIndex == -1 ? 0 : nums.length - posIndex;

        return Math.max(negCount, posCount);
    }

    // LAST TRUE: nums[mid] < 0
    public static int lastNeg(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return high;
    }

    // FIRST TRUE: nums[mid] > 0
    public static int firstPos(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] > 0) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        if (nums[low] <= 0) {
            return -1;
        }
        return low;
    }

    // =========================================================================
    // Approach 2: Unified Lower Bound (Globally Optimal & Cleanest)
    // Concept:
    // - negCount = first index where nums[i] >= 0
    // - posCount = n - first index where nums[i] >= 1
    // Time: O(log n), Space: O(1)
    // =========================================================================
    public static int maximumCountUnifiedBS(int[] nums) {
        int negCount = lowerBound(nums, 0);
        int posIndex = lowerBound(nums, 1);
        int posCount = nums.length - posIndex;

        return Math.max(negCount, posCount);
    }

    // Standard Lower Bound: returns first index where nums[i] >= target (in range [0, n])
    private static int lowerBound(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= target) {
                high = mid - 1; // look left
            } else {
                low = mid + 1;  // look right
            }
        }

        return low;
    }

    // =========================================================================
    // Approach 3: Linear Scan
    // Time: O(n), Space: O(1)
    // =========================================================================
    public static int maximumCountLinear(int[] nums) {
        int neg = 0, pos = 0;
        for (int num : nums) {
            if (num < 0) neg++;
            else if (num > 0) pos++;
        }
        return Math.max(neg, pos);
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void maximumCountWithTrace(int[] nums) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("Input nums: " + Arrays.toString(nums) + ", length = " + nums.length);

        int negCount = lowerBound(nums, 0);
        int posIndex = lowerBound(nums, 1);
        int posCount = nums.length - posIndex;
        int zeroCount = posIndex - negCount;

        System.out.printf("  Negatives Range: [0, %d)         -> Count: %d%n", negCount, negCount);
        System.out.printf("  Zeros Range:     [%d, %d)        -> Count: %d (Ignored)%n", negCount, posIndex, zeroCount);
        System.out.printf("  Positives Range: [%d, %d)        -> Count: %d%n", posIndex, nums.length, posCount);
        System.out.printf("  Final Result: max(%d, %d) = %d%n", negCount, posCount, Math.max(negCount, posCount));
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Maximum Count of Positive Integer and Negative Integer (LeetCode 2529)");
        System.out.println("=========================================================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1",
                new int[]{-2, -1, -1, 1, 2, 3},
                3
            ),

            // Test 2: LeetCode Example 2 (with zeros)
            new TestCase(
                "LeetCode Example 2 [-3, -2, -1, 0, 0, 1, 2]",
                new int[]{-3, -2, -1, 0, 0, 1, 2},
                3
            ),

            // Test 3: LeetCode Example 3 (all positives)
            new TestCase(
                "LeetCode Example 3 [5, 20, 66, 1314]",
                new int[]{5, 20, 66, 1314},
                4
            ),

            // Test 4: All zeros
            new TestCase(
                "All zeros [0, 0, 0, 0]",
                new int[]{0, 0, 0, 0},
                0
            ),

            // Test 5: All negatives
            new TestCase(
                "All negatives [-5, -4, -3, -2, -1]",
                new int[]{-5, -4, -3, -2, -1},
                5
            ),

            // Test 6: Single element zero
            new TestCase(
                "Single element [0]",
                new int[]{0},
                0
            ),

            // Test 7: Single element positive
            new TestCase(
                "Single element [10]",
                new int[]{10},
                1
            ),

            // Test 8: Single element negative
            new TestCase(
                "Single element [-10]",
                new int[]{-10},
                1
            ),

            // Test 9: More negatives than positives
            new TestCase(
                "More negatives [-5, -4, -3, 0, 1]",
                new int[]{-5, -4, -3, 0, 1},
                3
            ),

            // Test 10: More positives than negatives
            new TestCase(
                "More positives [-1, 0, 1, 2, 3]",
                new int[]{-1, 0, 1, 2, 3},
                3
            ),

            // Test 11: Zeros and positives only
            new TestCase(
                "Zeros and positives [0, 0, 1, 2]",
                new int[]{0, 0, 1, 2},
                2
            ),

            // Test 12: Negatives and zeros only
            new TestCase(
                "Negatives and zeros [-2, -1, 0, 0]",
                new int[]{-2, -1, 0, 0},
                2
            ),

            // Test 13: Large boundary values
            new TestCase(
                "Large boundary values [-2000, -1000, 0, 1000, 2000]",
                new int[]{-2000, -1000, 0, 1000, 2000},
                2
            )
        };

        // Run visual trace on Example 2
        maximumCountWithTrace(testCases[1].nums);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resUserBS    = maximumCountUserBS(tc.nums);
            int resUnifiedBS = maximumCountUnifiedBS(tc.nums);
            int resLinear    = maximumCountLinear(tc.nums);

            boolean allMatch = (resUserBS == tc.expected)
                            && (resUnifiedBS == tc.expected)
                            && (resLinear == tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-52s | Expected: %2d | Got: %2d%n",
                        i + 1, tc.name, tc.expected, resUnifiedBS);
            } else {
                System.out.printf("[FAIL] Test %2d: %-52s%n", i + 1, tc.name);
                System.out.println("  Expected:   " + tc.expected);
                System.out.println("  User BS:    " + resUserBS);
                System.out.println("  Unified BS: " + resUnifiedBS);
                System.out.println("  Linear:     " + resLinear);
            }
        }

        System.out.println("=========================================================================================");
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
