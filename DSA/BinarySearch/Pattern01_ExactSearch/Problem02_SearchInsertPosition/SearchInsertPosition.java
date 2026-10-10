import java.util.Arrays;

/**
 * Problem 1: Search Insert Position (LeetCode 35)
 * Pattern: Lower Bound / First True Binary Search
 *
 * Core Concept:
 * Find the first index i where nums[i] >= target.
 * Possible insertion positions range from 0 to nums.length.
 */
public class SearchInsertPosition {

    /**
     * Canonical Lower-Bound Binary Search
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(1)
     *
     * @param nums   Sorted array of integers
     * @param target Value to search or insert
     * @return First index where nums[i] >= target, or nums.length if none exists
     */
    public static int searchInsert(int[] nums, int target) {
        int low = 0;
        int high = nums.length; // high is a boundary position, not an array index

        while (low < high) {
            int mid = low + (high - low) / 2; // Prevents potential 32-bit integer overflow

            if (nums[mid] < target) {
                // mid is definitely invalid (cannot be the answer)
                // eliminate mid and everything to its left
                low = mid + 1;
            } else {
                // nums[mid] >= target: mid is valid and MIGHT be the first valid element
                // keep mid in the search space and search to its left
                high = mid;
            }
        }

        // Loop terminates when low == high (converged to the single remaining candidate)
        return low;
    }

    /**
     * Helper version with step-by-step execution trace for learning/visualization.
     */
    public static int searchInsertWithTrace(int[] nums, int target) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for nums = " + Arrays.toString(nums) + ", target = " + target);
        System.out.println("Search space range: [low, high]");
        System.out.println("--------------------------------------------------");

        int low = 0;
        int high = nums.length;
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            System.out.printf("Step %d: low = %d, high = %d | mid = %d (nums[mid] = %d)%n",
                    step++, low, high, mid, nums[mid]);

            if (nums[mid] < target) {
                System.out.printf("        nums[%d] = %d < %d (INVALID) -> eliminate [0..%d] -> low = %d%n",
                        mid, nums[mid], target, mid, mid + 1);
                low = mid + 1;
            } else {
                System.out.printf("        nums[%d] = %d >= %d (VALID, might be answer) -> keep mid -> high = %d%n",
                        mid, nums[mid], target, mid);
                high = mid;
            }
        }

        System.out.printf("Converged at low == high == %d (Result = %d)%n", low, low);
        System.out.println("--------------------------------------------------\n");
        return low;
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        int[] nums;
        int target;
        int expected;

        TestCase(String description, int[] nums, int target, int expected) {
            this.description = description;
            this.nums = nums;
            this.target = target;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   PROBLEM 1: SEARCH INSERT POSITION (TEST RUN)   ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // Standard Cases
            new TestCase("Target exists in middle", new int[]{1, 3, 5, 6}, 5, 2),
            new TestCase("Target missing, belongs between elements (1 < 2 < 3)", new int[]{1, 3, 5, 6}, 2, 1),
            new TestCase("Target missing, belongs between elements (3 < 4 < 5)", new int[]{1, 3, 5, 6}, 4, 2),

            // Boundary Cases
            new TestCase("Target smaller than all elements (insert at index 0)", new int[]{1, 3, 5, 6}, 0, 0),
            new TestCase("Target greater than all elements (insert at nums.length)", new int[]{1, 3, 5, 6}, 7, 4),
            new TestCase("Target exists at first element (index 0)", new int[]{1, 3, 5, 6}, 1, 0),
            new TestCase("Target exists at last element (index n - 1)", new int[]{1, 3, 5, 6}, 6, 3),

            // Single Element Cases
            new TestCase("Single element array - target matches", new int[]{5}, 5, 0),
            new TestCase("Single element array - target smaller", new int[]{5}, 2, 0),
            new TestCase("Single element array - target greater", new int[]{5}, 8, 1),

            // Duplicate Elements (Lower Bound demonstration)
            new TestCase("Duplicates - finds first index >= target", new int[]{1, 2, 2, 2, 4}, 2, 1),
            new TestCase("Duplicates - insert between duplicates and next value", new int[]{1, 2, 2, 2, 4}, 3, 4),

            // Negative Numbers
            new TestCase("Array with negative numbers", new int[]{-10, -5, 0, 3, 7}, -2, 2),
            new TestCase("Target smaller than all negative numbers", new int[]{-10, -5, 0, 3, 7}, -20, 0),

            // Empty Array
            new TestCase("Empty array", new int[]{}, 10, 0)
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];
            int actual = searchInsert(t.nums, t.target);
            boolean isPass = (actual == t.expected);

            if (isPass) {
                passed++;
            } else {
                failed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  Input   : nums = %s, target = %d%n", Arrays.toString(t.nums), t.target);
            System.out.printf("  Expected: %d | Actual: %d | Status: %s%n%n",
                    t.expected, actual, isPass ? "[PASS]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d Passed, %d Failed (Total: %d)%n", passed, failed, tests.length);
        System.out.println("==================================================\n");

        // Optional step-by-step visual trace on a representative example
        System.out.println("Visualizing binary search steps for a classic example:");
        searchInsertWithTrace(new int[]{1, 3, 5, 6, 8, 10}, 7);
    }
}
