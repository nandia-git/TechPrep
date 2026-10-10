import java.util.Arrays;

/**
 * ============================================================================
 * Problem 15: Search in Rotated Sorted Array (LeetCode 33)
 * ============================================================================
 *
 * Given an integer array nums sorted in ascending order with distinct values,
 * possibly rotated at an unknown pivot index, return the index of target if it
 * is in nums, or -1 if it is not in nums. Must run in O(log n) time.
 *
 * Implementations included:
 * 1. searchUser: One-Pass Sorted-Half Invariant (O(log n))
 * 2. searchTwoPass: Two-Pass Find-Pivot + Binary Search (O(log n))
 * 3. searchWithTrace: Visual trace displaying sorted half detection and pruning
 * ============================================================================
 */
public class SearchInRotatedSortedArray {

    // -------------------------------------------------------------------------
    // Approach 1: One-Pass Sorted-Half Invariant (User's Solution - O(log n))
    // -------------------------------------------------------------------------
    public static int searchUser(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) return mid;

            // Check if left half [low ... mid] is sorted
            if (nums[low] <= nums[mid]) {
                if (nums[low] <= target && target <= nums[mid]) {
                    high = mid - 1; // Target is within sorted left half
                } else {
                    low = mid + 1;  // Target is within right half
                }
            }
            // Otherwise, right half [mid ... high] must be sorted
            else {
                if (nums[mid] <= target && target <= nums[high]) {
                    low = mid + 1;  // Target is within sorted right half
                } else {
                    high = mid - 1; // Target is within left half
                }
            }
        }

        return -1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Two-Pass Find-Pivot + Binary Search (O(log n))
    // -------------------------------------------------------------------------
    public static int searchTwoPass(int[] nums, int target) {
        int n = nums.length;

        // Step 1: Find index of minimum element (pivot) using binary search
        int low = 0, high = n - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] > nums[high]) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        int pivot = low;

        // Step 2: Determine which sorted segment target belongs to
        if (target >= nums[pivot] && target <= nums[n - 1]) {
            low = pivot;
            high = n - 1;
        } else {
            low = 0;
            high = pivot - 1;
        }

        // Step 3: Standard exact binary search
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) return mid;
            else if (nums[mid] < target) low = mid + 1;
            else high = mid - 1;
        }

        return -1;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void searchWithTrace(int[] nums, int target) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: SEARCH IN ROTATED SORTED ARRAY");
        System.out.printf(" Array: %s, Target: %d%n", Arrays.toString(nums), target);
        System.out.println("=======================================================");

        int low = 0;
        int high = nums.length - 1;
        int step = 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            System.out.printf(" Step %d: [low=%d, high=%d] -> mid=%d (val=%d)%n",
                    step++, low, high, mid, nums[mid]);

            if (nums[mid] == target) {
                System.out.printf("   >>> TARGET FOUND at index %d!%n", mid);
                System.out.println("=======================================================\n");
                return;
            }

            boolean leftSorted = nums[low] <= nums[mid];
            if (leftSorted) {
                System.out.printf("   Left half [%d..%d] is SORTED ([%d..%d])%n",
                        low, mid, nums[low], nums[mid]);
                boolean inLeft = nums[low] <= target && target <= nums[mid];
                System.out.printf("   Target %d in left range [%d..%d]? %b%n",
                        target, nums[low], nums[mid], inLeft);
                if (inLeft) {
                    high = mid - 1;
                    System.out.printf("   -> Search LEFT: high updated to %d%n", high);
                } else {
                    low = mid + 1;
                    System.out.printf("   -> Search RIGHT: low updated to %d%n", low);
                }
            } else {
                System.out.printf("   Right half [%d..%d] is SORTED ([%d..%d])%n",
                        mid, high, nums[mid], nums[high]);
                boolean inRight = nums[mid] <= target && target <= nums[high];
                System.out.printf("   Target %d in right range [%d..%d]? %b%n",
                        target, nums[mid], nums[high], inRight);
                if (inRight) {
                    low = mid + 1;
                    System.out.printf("   -> Search RIGHT: low updated to %d%n", low);
                } else {
                    high = mid - 1;
                    System.out.printf("   -> Search LEFT: high updated to %d%n", high);
                }
            }
        }

        System.out.println("   >>> TARGET NOT FOUND in array (-1)");
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: LC 33 (SEARCH IN ROTATED SORTED ARRAY)");
        System.out.println("========================================================");

        // Visual Trace Demo
        searchWithTrace(new int[]{4, 5, 6, 7, 0, 1, 2}, 0);
        searchWithTrace(new int[]{4, 5, 6, 7, 0, 1, 2}, 3);

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Target in right half",
                    new int[]{4, 5, 6, 7, 0, 1, 2}, 0, 4),
            new TestCase("Example 2: Target not in array",
                    new int[]{4, 5, 6, 7, 0, 1, 2}, 3, -1),
            new TestCase("Example 3: Single element not found",
                    new int[]{1}, 0, -1),
            new TestCase("Single element found",
                    new int[]{1}, 1, 0),
            new TestCase("Two elements target in left",
                    new int[]{3, 1}, 3, 0),
            new TestCase("Two elements target in right",
                    new int[]{3, 1}, 1, 1),
            new TestCase("Two elements target absent",
                    new int[]{3, 1}, 2, -1),
            new TestCase("Unrotated array target found",
                    new int[]{1, 2, 3, 4, 5, 6}, 4, 3),
            new TestCase("Unrotated array target absent",
                    new int[]{1, 2, 3, 4, 5, 6}, 7, -1),
            new TestCase("Pivot near end",
                    new int[]{2, 3, 4, 5, 6, 1}, 1, 5),
            new TestCase("Pivot near start",
                    new int[]{6, 1, 2, 3, 4, 5}, 6, 0),
            new TestCase("Negative numbers rotated, target in right",
                    new int[]{-5, -2, 0, 1, 4, -10, -7}, -10, 5),
            new TestCase("Negative numbers rotated, target in left",
                    new int[]{-5, -2, 0, 1, 4, -10, -7}, -2, 1),
            new TestCase("Large numbers rotated",
                    new int[]{5000, 10000, -10000, -5000, 0}, -10000, 2)
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            int resUser = searchUser(tc.nums.clone(), tc.target);
            int resTwoPass = searchTwoPass(tc.nums.clone(), tc.target);

            boolean passUser = resUser == tc.expected;
            boolean passTwoPass = resTwoPass == tc.expected;
            boolean allPassed = passUser && passTwoPass;

            if (allPassed) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s -> Index %d%n", testIndex, tc.name, resUser);
            } else {
                System.out.printf(" [FAIL] Test %02d: %s%n", testIndex, tc.name);
                System.out.printf("        Expected: %d%n", tc.expected);
                System.out.printf("        User:     %d (pass=%b)%n", resUser, passUser);
                System.out.printf("        TwoPass:  %d (pass=%b)%n", resTwoPass, passTwoPass);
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
        int target;
        int expected;

        TestCase(String name, int[] nums, int target, int expected) {
            this.name = name;
            this.nums = nums;
            this.target = target;
            this.expected = expected;
        }
    }
}
