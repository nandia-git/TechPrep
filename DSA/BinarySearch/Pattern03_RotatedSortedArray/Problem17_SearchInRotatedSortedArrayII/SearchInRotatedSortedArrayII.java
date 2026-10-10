import java.util.Arrays;

/**
 * ============================================================================
 * Problem 17: Search in Rotated Sorted Array II (LeetCode 81)
 * ============================================================================
 *
 * Given an integer array nums sorted in non-decreasing order (may contain duplicates)
 * rotated at an unknown pivot, return true if target is in nums, or false if not.
 *
 * Implementations included:
 * 1. searchUser: Binary Search with 3-Way Deadlock Pruning (O(log n) avg, O(n) worst)
 * 2. searchWithTrace: Visual trace helper displaying deadlock detection & pruning
 * ============================================================================
 */
public class SearchInRotatedSortedArrayII {

    // -------------------------------------------------------------------------
    // Approach 1: Binary Search with 3-Way Deadlock Pruning (User's Solution)
    // -------------------------------------------------------------------------
    public static boolean searchUser(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) return true;

            // Step 1: Detect and resolve 3-way duplicate equality deadlock
            if (nums[low] == nums[high] && nums[low] == nums[mid]) {
                low++;
                high--;
                continue;
            }

            // Step 2: Left half is cleanly sorted
            if (nums[low] <= nums[mid]) {
                if (nums[low] <= target && target <= nums[mid]) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            }
            // Step 3: Right half is cleanly sorted
            else {
                if (nums[mid] <= target && target <= nums[high]) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }

        return false;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void searchWithTrace(int[] nums, int target) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: SEARCH IN ROTATED SORTED ARRAY II (DUPLICATES)");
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

            if (nums[low] == nums[high] && nums[low] == nums[mid]) {
                System.out.printf("   >>> 3-WAY DEADLOCK: nums[%d]=%d == nums[%d]=%d == nums[%d]=%d!%n",
                        low, nums[low], mid, nums[mid], high, nums[high]);
                System.out.println("       Cannot determine sorted half -> Contracting boundaries: low++, high--");
                low++;
                high--;
                continue;
            }

            if (nums[low] <= nums[mid]) {
                System.out.printf("   Left half [%d..%d] is SORTED ([%d..%d])%n",
                        low, mid, nums[low], nums[mid]);
                boolean inLeft = nums[low] <= target && target <= nums[mid];
                System.out.printf("   Target %d in left range? %b -> %s%n",
                        target, inLeft, inLeft ? "Search LEFT (high = mid - 1)" : "Search RIGHT (low = mid + 1)");
                if (inLeft) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            } else {
                System.out.printf("   Right half [%d..%d] is SORTED ([%d..%d])%n",
                        mid, high, nums[mid], nums[high]);
                boolean inRight = nums[mid] <= target && target <= nums[high];
                System.out.printf("   Target %d in right range? %b -> %s%n",
                        target, inRight, inRight ? "Search RIGHT (low = mid + 1)" : "Search LEFT (high = mid - 1)");
                if (inRight) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }

        System.out.println("   >>> TARGET NOT FOUND in array (false)");
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: LC 81 (SEARCH IN ROTATED ARRAY II)");
        System.out.println("========================================================");

        // Visual Trace Demo of Tricky Deadlocks
        searchWithTrace(new int[]{1, 0, 1, 1, 1}, 0);
        searchWithTrace(new int[]{1, 1, 1, 0, 1}, 0);

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Classic duplicate rotated array (Target present)",
                    new int[]{2, 5, 6, 0, 0, 1, 2}, 0, true),
            new TestCase("Example 2: Target absent",
                    new int[]{2, 5, 6, 0, 0, 1, 2}, 3, false),
            new TestCase("Deadlock Case A: Target in left half",
                    new int[]{1, 0, 1, 1, 1}, 0, true),
            new TestCase("Deadlock Case B: Target in right half",
                    new int[]{1, 1, 1, 0, 1}, 0, true),
            new TestCase("Target equals the duplicate boundary value",
                    new int[]{1, 0, 1, 1, 1}, 1, true),
            new TestCase("All elements identical (target present)",
                    new int[]{2, 2, 2, 2, 2}, 2, true),
            new TestCase("All elements identical (target absent - worst case O(n))",
                    new int[]{2, 2, 2, 2, 2}, 3, false),
            new TestCase("Single element array (found)",
                    new int[]{1}, 1, true),
            new TestCase("Single element array (absent)",
                    new int[]{1}, 0, false),
            new TestCase("Two elements duplicates (found)",
                    new int[]{1, 1}, 1, true),
            new TestCase("Two elements duplicates (absent)",
                    new int[]{1, 1}, 2, false),
            new TestCase("Negative numbers with duplicates (found)",
                    new int[]{-1, -1, 2, -1, -1}, 2, true),
            new TestCase("Negative numbers with duplicates (absent)",
                    new int[]{-1, -1, 2, -1, -1}, 0, false),
            new TestCase("Large values with wide duplicates",
                    new int[]{10000, 10000, -10000, 10000}, -10000, true)
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            boolean resUser = searchUser(tc.nums.clone(), tc.target);
            boolean pass = resUser == tc.expected;

            if (pass) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s -> %b%n", testIndex, tc.name, resUser);
            } else {
                System.out.printf(" [FAIL] Test %02d: %s%n", testIndex, tc.name);
                System.out.printf("        Expected: %b%n", tc.expected);
                System.out.printf("        Actual:   %b%n", resUser);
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
        boolean expected;

        TestCase(String name, int[] nums, int target, boolean expected) {
            this.name = name;
            this.nums = nums;
            this.target = target;
            this.expected = expected;
        }
    }
}
