import java.util.Arrays;

/**
 * ============================================================================
 * Problem 20: Find Rotation Count in Rotated Sorted Array
 * ============================================================================
 *
 * Given an ascending array of distinct integers rotated clockwise k times,
 * return the rotation count k in O(log n) time and O(1) space.
 *
 * Implementations included:
 * 1. findRotationCountUser: Binary search for the minimum element index (O(log n))
 * 2. findRotationCountLinear: Linear scan baseline (O(n))
 * 3. findRotationCountWithTrace: Step-by-step visual trace helper
 * ============================================================================
 */
public class FindRotationCountInRotatedSortedArray {

    // -------------------------------------------------------------------------
    // Approach 1: Binary Search on Minimum Element Index (User's Solution - O(log n))
    // -------------------------------------------------------------------------
    public static int findRotationCountUser(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] > nums[high]) {
                // Inflection point (cliff) is strictly to the right
                low = mid + 1;
            } else {
                // mid could be the minimum index itself
                high = mid;
            }
        }

        // low == high is the index of the minimum element == rotation count k
        return high;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Linear Scan Baseline (O(n))
    // -------------------------------------------------------------------------
    public static int findRotationCountLinear(int[] nums) {
        int minIdx = 0;
        for (int i = 1; i < nums.length; i++) {
            if (nums[i] < nums[minIdx]) {
                minIdx = i;
            }
        }
        return minIdx;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void findRotationCountWithTrace(int[] nums) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: FIND ROTATION COUNT IN ROTATED SORTED ARRAY");
        System.out.printf(" Array: %s%n", Arrays.toString(nums));
        System.out.println("=======================================================");

        int low = 0;
        int high = nums.length - 1;
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            System.out.printf(" Step %d: [low=%d, high=%d] -> mid=%d (val=%d), nums[high]=%d%n",
                    step++, low, high, mid, nums[mid], nums[high]);

            if (nums[mid] > nums[high]) {
                System.out.printf("   nums[mid] %d > nums[high] %d -> Cliff is RIGHT: low = mid + 1 (%d)%n",
                        nums[mid], nums[high], mid + 1);
                low = mid + 1;
            } else {
                System.out.printf("   nums[mid] %d <= nums[high] %d -> mid could be min: high = mid (%d)%n",
                        nums[mid], nums[high], mid);
                high = mid;
            }
        }

        System.out.printf(" Converged at index %d (value = %d) -> Rotation Count k = %d%n",
                low, nums[low], low);
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: FIND ROTATION COUNT IN ROTATED ARRAY");
        System.out.println("========================================================");

        // Visual Trace Demo
        findRotationCountWithTrace(new int[]{15, 18, 2, 3, 6, 12});
        findRotationCountWithTrace(new int[]{1, 2, 3, 4, 5});

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Rotated 2 times",
                    new int[]{15, 18, 2, 3, 6, 12}, 2),
            new TestCase("Example 2: Rotated 4 times (min at index 4)",
                    new int[]{7, 9, 11, 12, 5}, 4),
            new TestCase("Example 3: Unrotated array (k = 0)",
                    new int[]{1, 2, 3, 4, 5}, 0),
            new TestCase("Single element array (k = 0)",
                    new int[]{42}, 0),
            new TestCase("Two elements rotated (k = 1)",
                    new int[]{2, 1}, 1),
            new TestCase("Two elements unrotated (k = 0)",
                    new int[]{1, 2}, 0),
            new TestCase("Rotated by 1 step: min at index 1",
                    new int[]{5, 1, 2, 3, 4}, 1),
            new TestCase("Rotated by n-1 steps: min at last index",
                    new int[]{2, 3, 4, 5, 1}, 4),
            new TestCase("Negative numbers rotated",
                    new int[]{-2, 0, 1, 4, -10, -7, -5}, 4),
            new TestCase("All negative numbers unrotated (k = 0)",
                    new int[]{-10, -7, -5, -2, 0}, 0),
            new TestCase("All negative numbers rotated (k = 3)",
                    new int[]{-5, -2, 0, -10, -7}, 3),
            new TestCase("Large numbers rotated",
                    new int[]{50000, 100000, -100000, -50000, 0}, 2),
            new TestCase("Even length array rotated in middle",
                    new int[]{4, 5, 6, 1, 2, 3}, 3),
            new TestCase("Odd length array rotated near start",
                    new int[]{6, 7, 1, 2, 3, 4, 5}, 2)
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            int resUser = findRotationCountUser(tc.nums.clone());
            int resLinear = findRotationCountLinear(tc.nums.clone());

            boolean passUser = resUser == tc.expected;
            boolean passLinear = resLinear == tc.expected;
            boolean allPassed = passUser && passLinear;

            if (allPassed) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s -> k = %d%n", testIndex, tc.name, resUser);
            } else {
                System.out.printf(" [FAIL] Test %02d: %s%n", testIndex, tc.name);
                System.out.printf("        Expected: k = %d%n", tc.expected);
                System.out.printf("        User:     k = %d (pass=%b)%n", resUser, passUser);
                System.out.printf("        Linear:   k = %d (pass=%b)%n", resLinear, passLinear);
            }
            testIndex++;
        }

        System.out.println("========================================================");
        System.out.printf(" TEST RESULTS: %d / %d PASSED (%.1f%%)%n",
                passed, tests.length, (passed * 100.0) / tests.length);
        System.out.println("========================================================");

        if (passed != tests.length) {
            throw new RuntimeException("Some tests failed!");
        }
    }

    private static class TestCase {
        String name;
        int[] nums;
        int expected;

        TestCase(String name, int[] nums, int expected) {
            this.name = name;
            this.nums = nums;
            this.expected = expected;
        }
    }
}
