import java.util.Arrays;

/**
 * ============================================================================
 * Problem 21: Find Peak Element (LeetCode 162)
 * ============================================================================
 *
 * Given an integer array nums, find a peak element and return its index.
 * nums[-1] = nums[n] = -infinity. If multiple peaks exist, return any peak.
 * Must run in O(log n) time.
 *
 * Implementations included:
 * 1. findPeakElementUser: User's Boundary-Guarded Direct Slope Solution (O(log n))
 * 2. findPeakElementCanonical: Canonical 4-Line Slope-Following Solution (O(log n))
 * 3. findPeakElementWithTrace: Step-by-step visual trace helper
 * ============================================================================
 */
public class FindPeakElement {

    // -------------------------------------------------------------------------
    // Approach 1: User's Boundary-Guarded Direct Slope Solution (O(log n))
    // -------------------------------------------------------------------------
    public static int findPeakElementUser(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Direct Peak Check (greater than left and right neighbors)
            if ((mid == 0 || (mid > 0 && nums[mid] > nums[mid - 1]))
                && (mid == nums.length - 1 || (mid < nums.length - 1 && nums[mid] > nums[mid + 1]))) {
                return mid;
            }
            // Upward Slope Check (increasing from left to right)
            else if ((mid == 0 || (mid > 0 && nums[mid] > nums[mid - 1]))
                && (mid == nums.length - 1 || (mid < nums.length - 1 && nums[mid] < nums[mid + 1]))) {
                low = mid + 1;
            }
            // Downward Slope or Valley
            else {
                high = mid - 1;
            }
        }
        return -1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Slope-Following Solution (O(log n))
    // -------------------------------------------------------------------------
    public static int findPeakElementCanonical(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] < nums[mid + 1]) {
                // Climbing up: a peak is guaranteed to exist to the right
                low = mid + 1;
            } else {
                // Walking down: mid could be a peak, or peak is to the left
                high = mid;
            }
        }

        // Loop terminates when low == high, which is guaranteed to be a peak
        return low;
    }

    // -------------------------------------------------------------------------
    // Validation Helper
    // -------------------------------------------------------------------------
    public static boolean isPeak(int[] nums, int idx) {
        if (idx < 0 || idx >= nums.length) return false;
        boolean leftOk = (idx == 0 || nums[idx] > nums[idx - 1]);
        boolean rightOk = (idx == nums.length - 1 || nums[idx] > nums[idx + 1]);
        return leftOk && rightOk;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void findPeakElementWithTrace(int[] nums) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: FIND PEAK ELEMENT (LOCAL SLOPE FOLLOWING)");
        System.out.printf(" Array: %s%n", Arrays.toString(nums));
        System.out.println("=======================================================");

        int low = 0;
        int high = nums.length - 1;
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            boolean climbingUp = nums[mid] < nums[mid + 1];

            System.out.printf(" Step %d: [low=%d, high=%d] -> mid=%d (val=%d), nums[mid+1]=%d%n",
                    step++, low, high, mid, nums[mid], nums[mid + 1]);

            if (climbingUp) {
                System.out.printf("   Slope is ASCENDING (/) -> Peak guaranteed on RIGHT: low = mid + 1 (%d)%n",
                        mid + 1);
                low = mid + 1;
            } else {
                System.out.printf("   Slope is DESCENDING (\\) -> Peak at mid or LEFT: high = mid (%d)%n",
                        mid);
                high = mid;
            }
        }

        System.out.printf(" Converged at index %d (value = %d) -> Is Peak? %b%n",
                low, nums[low], isPeak(nums, low));
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: LC 162 (FIND PEAK ELEMENT)");
        System.out.println("========================================================");

        // Visual Trace Demo
        findPeakElementWithTrace(new int[]{1, 2, 3, 1});
        findPeakElementWithTrace(new int[]{1, 2, 1, 3, 5, 6, 4});

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Single peak in middle",
                    new int[]{1, 2, 3, 1}),
            new TestCase("Example 2: Multiple peaks (index 1 or 5)",
                    new int[]{1, 2, 1, 3, 5, 6, 4}),
            new TestCase("Single element array",
                    new int[]{1}),
            new TestCase("Two elements strictly ascending",
                    new int[]{1, 2}),
            new TestCase("Two elements strictly descending",
                    new int[]{2, 1}),
            new TestCase("Strictly ascending array",
                    new int[]{1, 2, 3, 4, 5}),
            new TestCase("Strictly descending array",
                    new int[]{5, 4, 3, 2, 1}),
            new TestCase("Valley in middle (index 0 or 2)",
                    new int[]{3, 1, 2}),
            new TestCase("Multiple local peaks",
                    new int[]{1, 5, 2, 6, 3, 7, 4}),
            new TestCase("Negative numbers with peak",
                    new int[]{-10, -5, -2, -8, -20}),
            new TestCase("Min integer boundary",
                    new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE + 1}),
            new TestCase("Mountain peak in center",
                    new int[]{1, 3, 7, 9, 8, 4, 2}),
            new TestCase("Alternating peaks and valleys",
                    new int[]{1, 3, 2, 4, 3, 5, 4, 6, 5}),
            new TestCase("Peak at index 1",
                    new int[]{10, 20, 15, 12, 11})
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            int resUser = findPeakElementUser(tc.nums.clone());
            int resCanonical = findPeakElementCanonical(tc.nums.clone());

            boolean passUser = isPeak(tc.nums, resUser);
            boolean passCanonical = isPeak(tc.nums, resCanonical);
            boolean allPassed = passUser && passCanonical;

            if (allPassed) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s -> Peak at index %d (val %d)%n",
                        testIndex, tc.name, resUser, tc.nums[resUser]);
            } else {
                System.out.printf(" [FAIL] Test %02d: %s%n", testIndex, tc.name);
                System.out.printf("        User:      idx=%d (isPeak=%b)%n", resUser, passUser);
                System.out.printf("        Canonical: idx=%d (isPeak=%b)%n", resCanonical, passCanonical);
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

        TestCase(String name, int[] nums) {
            this.name = name;
            this.nums = nums;
        }
    }
}
