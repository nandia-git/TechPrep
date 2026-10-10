import java.util.Arrays;

/**
 * Problem 10: Binary Search (LeetCode 704)
 * Pattern: Pure Exact Match Binary Search
 *
 * Approaches Implemented:
 * 1. searchIterative  : Classic 3-branch exact binary search (User's solution, O(log n))
 * 2. searchLowerBound : Lower Bound (First True) formulation (O(log n))
 * 3. searchRecursive  : Recursive binary search (O(log n) time, O(log n) stack space)
 * 4. searchLinear     : Linear scan brute force (O(n) time)
 */
public class BinarySearch {

    /**
     * Approach 1: Classic 3-Branch Iterative Binary Search (User's Solution)
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(1)
     */
    public static int searchIterative(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            // Prevent 32-bit integer overflow when low + high > Integer.MAX_VALUE
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) {
                return mid; // Exact hit!
            } else if (nums[mid] > target) {
                high = mid - 1; // Target is in the left half
            } else {
                low = mid + 1;  // Target is in the right half
            }
        }

        return -1; // Target not found
    }

    /**
     * Approach 2: Lower Bound (First True) Formulation
     *
     * Finds the first index where nums[mid] >= target.
     * Preferred in standard libraries (C++ std::lower_bound, Java binarySearch).
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(1)
     */
    public static int searchLowerBound(int[] nums, int target) {
        int low = 0;
        int high = nums.length;

        // FIRST TRUE: find first index where nums[mid] >= target
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= target) {
                high = mid;      // mid could be the target -> keep mid
            } else {
                low = mid + 1;   // eliminate left
            }
        }

        // Verify if the converged position is an exact match
        if (low < nums.length && nums[low] == target) {
            return low;
        }
        return -1;
    }

    /**
     * Approach 3: Recursive Binary Search
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(log n) call-stack space
     */
    public static int searchRecursive(int[] nums, int target) {
        return helper(nums, target, 0, nums.length - 1);
    }

    private static int helper(int[] nums, int target, int low, int high) {
        if (low > high) return -1;

        int mid = low + (high - low) / 2;
        if (nums[mid] == target) return mid;
        if (nums[mid] > target) return helper(nums, target, low, mid - 1);
        return helper(nums, target, mid + 1, high);
    }

    /**
     * Approach 4: Linear Scan
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(1)
     */
    public static int searchLinear(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == target) return i;
        }
        return -1;
    }

    /**
     * Default method delegating to user's iterative solution.
     */
    public static int search(int[] nums, int target) {
        return searchIterative(nums, target);
    }

    /**
     * Visual execution trace for Binary Search approach.
     */
    public static int searchWithTrace(int[] nums, int target) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for search in nums = " + Arrays.toString(nums) + ", target = " + target);
        System.out.println("Search range: [0, " + (nums.length - 1) + "] [Exact Match Search]");
        System.out.println("--------------------------------------------------");

        int low = 0;
        int high = nums.length - 1;
        int step = 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            System.out.printf("Step %02d: low = %d, high = %d | mid = %d (nums[mid] = %d)%n",
                    step++, low, high, mid, nums[mid]);

            if (nums[mid] == target) {
                System.out.printf("  -> FOUND! nums[%d] == %d. Return index %d%n", mid, target, mid);
                System.out.println("--------------------------------------------------\n");
                return mid;
            } else if (nums[mid] > target) {
                System.out.printf("  -> %d > %d (too large) -> search left -> high = %d%n", nums[mid], target, mid - 1);
                high = mid - 1;
            } else {
                System.out.printf("  -> %d < %d (too small) -> search right -> low = %d%n", nums[mid], target, mid + 1);
                low = mid + 1;
            }
        }

        System.out.printf("Search space exhausted (low = %d > high = %d). Target not found -> Return -1%n", low, high);
        System.out.println("--------------------------------------------------\n");
        return -1;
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
        System.out.println("       PROBLEM 10: BINARY SEARCH (TEST RUN)       ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // LeetCode Classic Examples
            new TestCase("LeetCode Example 1 (target exists)", new int[]{-1, 0, 3, 5, 9, 12}, 9, 4),
            new TestCase("LeetCode Example 2 (target missing)", new int[]{-1, 0, 3, 5, 9, 12}, 2, -1),

            // Single Element Cases
            new TestCase("Single element match", new int[]{5}, 5, 0),
            new TestCase("Single element miss", new int[]{5}, -5, -1),

            // Two Element Cases
            new TestCase("Two elements: first element match", new int[]{2, 5}, 2, 0),
            new TestCase("Two elements: second element match", new int[]{2, 5}, 5, 1),
            new TestCase("Two elements: target missing", new int[]{2, 5}, 3, -1),

            // Boundary Cases
            new TestCase("First element match in array", new int[]{-5, 0, 10, 20}, -5, 0),
            new TestCase("Last element match in array", new int[]{-5, 0, 10, 20}, 20, 3),
            new TestCase("Target smaller than all elements", new int[]{1, 3, 5}, 0, -1),
            new TestCase("Target larger than all elements", new int[]{1, 3, 5}, 10, -1),

            // Negative Numbers
            new TestCase("Array with negative numbers", new int[]{-10, -8, -3, -1, 0, 2, 4}, -8, 1)
        };

        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            int resIterative = searchIterative(t.nums, t.target);
            int resLower     = searchLowerBound(t.nums, t.target);
            int resRecur     = searchRecursive(t.nums, t.target);
            int resLin       = searchLinear(t.nums, t.target);

            boolean allMatch = (resIterative == t.expected) && (resLower == t.expected)
                    && (resRecur == t.expected) && (resLin == t.expected);

            if (allMatch) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  nums    : %s, target: %d%n", Arrays.toString(t.nums), t.target);
            System.out.printf("  Expected: %d | Iterative = %d | LowerBound = %d | Recursive = %d%n",
                    t.expected, resIterative, resLower, resRecur);
            System.out.printf("  Status  : %s%n%n", allMatch ? "[PASS]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed across ALL approaches!%n", passed, tests.length);
        System.out.println("==================================================\n");

        // Visual step-by-step trace
        System.out.println("Visualizing Binary Search trace for target = 9 in [-1, 0, 3, 5, 9, 12]:");
        searchWithTrace(new int[]{-1, 0, 3, 5, 9, 12}, 9);
    }
}
