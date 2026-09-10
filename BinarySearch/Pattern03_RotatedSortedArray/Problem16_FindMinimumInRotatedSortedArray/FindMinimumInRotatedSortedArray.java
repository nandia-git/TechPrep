import java.util.Arrays;

/**
 * ============================================================================
 * Problem 16: Find Minimum in Rotated Sorted Array (LeetCode 153)
 * ============================================================================
 *
 * Given a sorted rotated array nums of unique elements, return the minimum element.
 * Must run in O(log n) time.
 *
 * Implementations included:
 * 1. findMinUser: User's First True Template with nums[0] Anchor (O(log n))
 * 2. findMinCanonical: Canonical Template with nums[high] Anchor (O(log n))
 * 3. findMinWithTrace: Visual trace helper displaying comparisons and window updates
 * ============================================================================
 */
public class FindMinimumInRotatedSortedArray {

    // -------------------------------------------------------------------------
    // Approach 1: User's Solution (Anchor at nums[0], Search Space [0, n])
    // -------------------------------------------------------------------------
    public static int findMinUser(int[] nums) {
        int low = 0;
        int high = nums.length;

        // First True of condition: nums[mid] < nums[0]
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= nums[0]) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        // If array was unrotated, high reaches nums.length -> minimum is nums[0]
        return high == nums.length ? nums[0] : nums[high];
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Solution (Anchor at nums[high], Search Space [0, n - 1])
    // -------------------------------------------------------------------------
    public static int findMinCanonical(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] > nums[high]) {
                // mid is on the higher ramp; min is strictly to the right
                low = mid + 1;
            } else {
                // mid is on the lower ramp (or array is unrotated);
                // mid could still be the minimum element!
                high = mid;
            }
        }

        return nums[low];
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void findMinWithTrace(int[] nums) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: FIND MINIMUM IN ROTATED SORTED ARRAY");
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
                System.out.printf("   nums[mid] %d > nums[high] %d -> Cliff is to the RIGHT. low = mid + 1 (%d)%n",
                        nums[mid], nums[high], mid + 1);
                low = mid + 1;
            } else {
                System.out.printf("   nums[mid] %d <= nums[high] %d -> mid could be min. high = mid (%d)%n",
                        nums[mid], nums[high], mid);
                high = mid;
            }
        }

        System.out.printf(" Converged at index %d -> Minimum element = %d%n", low, nums[low]);
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: LC 153 (FIND MINIMUM IN ROTATED ARRAY)");
        System.out.println("========================================================");

        // Visual Trace Demo
        findMinWithTrace(new int[]{4, 5, 6, 7, 0, 1, 2});
        findMinWithTrace(new int[]{11, 13, 15, 17});

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Classic rotated array",
                    new int[]{3, 4, 5, 1, 2}, 1),
            new TestCase("Example 2: Minimum is 0 in middle",
                    new int[]{4, 5, 6, 7, 0, 1, 2}, 0),
            new TestCase("Example 3: Fully unrotated array",
                    new int[]{11, 13, 15, 17}, 11),
            new TestCase("Single element array positive",
                    new int[]{1}, 1),
            new TestCase("Single element array negative",
                    new int[]{-5}, -5),
            new TestCase("Two elements rotated",
                    new int[]{2, 1}, 1),
            new TestCase("Two elements unrotated",
                    new int[]{1, 2}, 1),
            new TestCase("Pivot at index 1 (rotated 1 time)",
                    new int[]{5, 1, 2, 3, 4}, 1),
            new TestCase("Pivot at index n-1 (rotated n-1 times)",
                    new int[]{2, 3, 4, 5, 1}, 1),
            new TestCase("Negative numbers rotated",
                    new int[]{-2, 0, 1, 4, -10, -7, -5}, -10),
            new TestCase("All negative numbers rotated",
                    new int[]{-3, -2, -1, -5, -4}, -5),
            new TestCase("All negative unrotated",
                    new int[]{-5, -4, -3, -2, -1}, -5),
            new TestCase("Large numbers rotated",
                    new int[]{5000, 10000, -10000, -5000, 0}, -10000),
            new TestCase("Long unrotated array",
                    new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 1)
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            int resUser = findMinUser(tc.nums.clone());
            int resCanonical = findMinCanonical(tc.nums.clone());

            boolean passUser = resUser == tc.expected;
            boolean passCanonical = resCanonical == tc.expected;
            boolean allPassed = passUser && passCanonical;

            if (allPassed) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s -> Min %d%n", testIndex, tc.name, resUser);
            } else {
                System.out.printf(" [FAIL] Test %02d: %s%n", testIndex, tc.name);
                System.out.printf("        Expected:  %d%n", tc.expected);
                System.out.printf("        User:      %d (pass=%b)%n", resUser, passUser);
                System.out.printf("        Canonical: %d (pass=%b)%n", resCanonical, passCanonical);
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
