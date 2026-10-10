import java.util.Arrays;

/**
 * ============================================================================
 * Problem 18: Find Minimum in Rotated Sorted Array II (LeetCode 154)
 * ============================================================================
 *
 * Given a sorted rotated array nums that may contain duplicates,
 * return the minimum element. Must decrease operation steps as much as possible.
 *
 * Implementations included:
 * 1. findMinUser: User's Boundary Contraction Solution (O(log n) avg, O(n) worst)
 * 2. findMinCanonical: Canonical 3-Branch Solution with high-- (O(log n) avg, O(n) worst)
 * 3. findMinWithTrace: Step-by-step visual trace helper
 * ============================================================================
 */
public class FindMinimumInRotatedSortedArrayII {

    // -------------------------------------------------------------------------
    // Approach 1: User's Boundary Contraction Solution
    // -------------------------------------------------------------------------
    public static int findMinUser(int[] nums) {
        int n = nums.length;
        int low = 0;
        int high = n - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == nums[low] && nums[mid] == nums[high]) {
                low++;
                high--;
                continue;
            }

            if (nums[mid] == nums[high] && mid != high) {
                high = mid;
            } else if (nums[low] == nums[mid] && low != mid) {
                low = mid;
            } else if (nums[mid] > nums[high]) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return nums[high];
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical 3-Branch Solution with high--
    // -------------------------------------------------------------------------
    public static int findMinCanonical(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] > nums[high]) {
                // Cliff is strictly to the right
                low = mid + 1;
            } else if (nums[mid] < nums[high]) {
                // mid could be the minimum itself
                high = mid;
            } else {
                // nums[mid] == nums[high]: value at high is duplicated at mid.
                // Safely decrement high!
                high--;
            }
        }

        return nums[low];
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void findMinWithTrace(int[] nums) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: FIND MINIMUM IN ROTATED ARRAY II (DUPLICATES)");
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
            } else if (nums[mid] < nums[high]) {
                System.out.printf("   nums[mid] %d < nums[high] %d -> mid could be min: high = mid (%d)%n",
                        nums[mid], nums[high], mid);
                high = mid;
            } else {
                System.out.printf("   nums[mid] %d == nums[high] %d -> Duplicate ambiguity: safe high-- (%d)%n",
                        nums[mid], nums[high], high - 1);
                high--;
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
        System.out.println(" RUNNING TEST SUITE: LC 154 (FIND MIN IN ROTATED ARRAY II)");
        System.out.println("========================================================");

        // Visual Trace Demo
        findMinWithTrace(new int[]{3, 3, 1, 3});
        findMinWithTrace(new int[]{2, 2, 2, 0, 1});

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Ascending array with duplicates",
                    new int[]{1, 3, 5}, 1),
            new TestCase("Example 2: Duplicates at start with 0 in middle",
                    new int[]{2, 2, 2, 0, 1}, 0),
            new TestCase("Example 3: Duplicates at ends, min in right",
                    new int[]{3, 3, 1, 3}, 1),
            new TestCase("Min in left half: [1, 3, 3, 3]",
                    new int[]{1, 3, 3, 3}, 1),
            new TestCase("Min at end: [3, 3, 3, 1]",
                    new int[]{3, 3, 3, 1}, 1),
            new TestCase("Min buried inside duplicates: [2, 2, 2, 2, 0, 2, 2]",
                    new int[]{2, 2, 2, 2, 0, 2, 2}, 0),
            new TestCase("Flat plateau with min at index 1: [10, 1, 10, 10, 10]",
                    new int[]{10, 1, 10, 10, 10}, 1),
            new TestCase("All elements identical",
                    new int[]{2, 2, 2, 2, 2}, 2),
            new TestCase("Negative numbers with duplicates",
                    new int[]{-1, -1, -1, -3, -1}, -3),
            new TestCase("Negative numbers with min in front",
                    new int[]{-5, -1, -1, -1}, -5),
            new TestCase("Single element array",
                    new int[]{1}, 1),
            new TestCase("Two elements identical",
                    new int[]{3, 3}, 3),
            new TestCase("Two elements rotated",
                    new int[]{3, 1}, 1),
            new TestCase("Large values with duplicates",
                    new int[]{10000, 10000, -10000, 10000}, -10000),
            new TestCase("Alternating duplicates: [1, 2, 1]",
                    new int[]{1, 2, 1}, 1)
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
