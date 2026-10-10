import java.util.Arrays;

/**
 * ============================================================================
 * Problem 19: Single Element in a Sorted Array (LeetCode 540)
 * ============================================================================
 *
 * Given a sorted array consisting of integers where every element appears
 * twice except for one element which appears once, find the single element in O(log n).
 *
 * Implementations included:
 * 1. singleNonDuplicateUser: User's Pair-Head Normalization (O(log n))
 * 2. singleNonDuplicateCanonical: Canonical Bitwise XOR Parity Mapping (O(log n))
 * 3. singleNonDuplicateXorGlobal: Baseline Global XOR Scan (O(n))
 * 4. singleNonDuplicateWithTrace: Step-by-step visual trace helper
 * ============================================================================
 */
public class SingleElementInASortedArray {

    // -------------------------------------------------------------------------
    // Approach 1: User's Pair-Head Normalization (O(log n))
    // -------------------------------------------------------------------------
    public static int singleNonDuplicateUser(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            // Normalize mid to the first element of the pair
            if (mid != 0 && nums[mid - 1] == nums[mid]) {
                mid--;
            }

            // If mid is not paired with mid + 1, it's the single element!
            if (mid == nums.length - 1 || nums[mid] != nums[mid + 1]) {
                return nums[mid];
            } else if (mid % 2 == 0) {
                // Pair starts at even index -> left side is intact, search right
                low = mid + 2;
            } else {
                // Pair starts at odd index -> anomaly is to the left, search left
                high = mid - 1;
            }
        }

        return -1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Bitwise XOR Parity Mapping (O(log n))
    // -------------------------------------------------------------------------
    public static int singleNonDuplicateCanonical(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            // mid ^ 1 gives:
            // - mid + 1 if mid is even
            // - mid - 1 if mid is odd
            if (nums[mid] == nums[mid ^ 1]) {
                // Pair is intact; single element must be strictly to the right
                low = mid + 1;
            } else {
                // Pair is broken; mid could be the single element itself
                high = mid;
            }
        }

        return nums[low];
    }

    // -------------------------------------------------------------------------
    // Approach 3: Global XOR Baseline (O(n) time, O(1) space)
    // -------------------------------------------------------------------------
    public static int singleNonDuplicateXorGlobal(int[] nums) {
        int xor = 0;
        for (int x : nums) {
            xor ^= x;
        }
        return xor;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void singleNonDuplicateWithTrace(int[] nums) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: SINGLE ELEMENT IN SORTED ARRAY (XOR PARITY)");
        System.out.printf(" Array: %s%n", Arrays.toString(nums));
        System.out.println("=======================================================");

        int low = 0;
        int high = nums.length - 1;
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            int partner = mid ^ 1;
            boolean intact = nums[mid] == nums[partner];

            System.out.printf(" Step %d: [low=%d, high=%d] -> mid=%d (val=%d, %s), partner=%d (val=%d)%n",
                    step++, low, high, mid, nums[mid], mid % 2 == 0 ? "EVEN" : "ODD", partner, nums[partner]);
            System.out.printf("   nums[mid] == nums[mid ^ 1] ? %b -> ", intact);

            if (intact) {
                low = mid + 1;
                System.out.printf("Pair intact: search RIGHT (low = %d)%n", low);
            } else {
                high = mid;
                System.out.printf("Pair broken: search LEFT/HOLD (high = %d)%n", high);
            }
        }

        System.out.printf(" Converged at index %d -> Single element = %d%n", low, nums[low]);
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: LC 540 (SINGLE ELEMENT SORTED ARRAY)");
        System.out.println("========================================================");

        // Visual Trace Demo
        singleNonDuplicateWithTrace(new int[]{1, 1, 2, 3, 3, 4, 4, 8, 8});
        singleNonDuplicateWithTrace(new int[]{3, 3, 7, 7, 10, 11, 11});

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Single element 2 in middle",
                    new int[]{1, 1, 2, 3, 3, 4, 4, 8, 8}, 2),
            new TestCase("Example 2: Single element 10 near end",
                    new int[]{3, 3, 7, 7, 10, 11, 11}, 10),
            new TestCase("Single element array",
                    new int[]{1}, 1),
            new TestCase("Single element at very start: [1, 2, 2]",
                    new int[]{1, 2, 2}, 1),
            new TestCase("Single element at very end: [1, 1, 2]",
                    new int[]{1, 1, 2}, 2),
            new TestCase("Single element 0 at start of longer array",
                    new int[]{0, 1, 1, 2, 2, 3, 3}, 0),
            new TestCase("Single element 4 at end of longer array",
                    new int[]{1, 1, 2, 2, 3, 3, 4}, 4),
            new TestCase("Large values with single at end",
                    new int[]{100000, 100000, 100001}, 100001),
            new TestCase("Three elements: [2, 3, 3]",
                    new int[]{2, 3, 3}, 2),
            new TestCase("Three elements: [3, 3, 4]",
                    new int[]{3, 3, 4}, 4),
            new TestCase("Longer array with single element 4",
                    new int[]{1, 1, 2, 2, 3, 3, 4, 5, 5, 6, 6}, 4),
            new TestCase("Pairs with single 9 in middle",
                    new int[]{7, 7, 8, 8, 9, 10, 10}, 9),
            new TestCase("Five elements with single 5 at index 2",
                    new int[]{1, 1, 5, 6, 6}, 5),
            new TestCase("Alternating gap values with single 999",
                    new int[]{2, 2, 50, 50, 999, 1000, 1000}, 999)
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            int resUser = singleNonDuplicateUser(tc.nums.clone());
            int resCanonical = singleNonDuplicateCanonical(tc.nums.clone());
            int resGlobal = singleNonDuplicateXorGlobal(tc.nums.clone());

            boolean passUser = resUser == tc.expected;
            boolean passCanonical = resCanonical == tc.expected;
            boolean passGlobal = resGlobal == tc.expected;
            boolean allPassed = passUser && passCanonical && passGlobal;

            if (allPassed) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s -> %d%n", testIndex, tc.name, resUser);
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
