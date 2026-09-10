import java.util.Arrays;

/**
 * Problem 3: Missing Number (LeetCode 268)
 *
 * Approaches Implemented:
 * 1. missingNumberBinarySearch: Sort + Binary Search (O(n log n) unsorted, O(log n) if sorted, O(1) space)
 * 2. missingNumberXOR         : Bitwise XOR (O(n) time, O(1) space) -> OPTIMAL for unsorted array
 * 3. missingNumberBoolean     : Boolean seen[] array (O(n) time, O(n) space)
 * 4. missingNumberSum         : Gauss sum formula n*(n+1)/2 - sum (O(n) time, O(1) space)
 */
public class MissingNumber {

    /**
     * Approach 1: Binary Search (Pattern: First True / Index-Value Predicate)
     *
     * Time Complexity:  O(n log n) due to sorting (O(log n) if already sorted)
     * Space Complexity: O(1) (or O(n) depending on Arrays.sort implementation)
     */
    public static int missingNumberBinarySearch(int[] nums) {
        int[] sorted = nums.clone(); // clone so we don't mutate input for callers
        Arrays.sort(sorted);

        int low = 0;
        int high = sorted.length; // search space includes n

        // FIRST TRUE: find first index where sorted[mid] != mid
        while (low < high) {
            int mid = low + (high - low) / 2;

            if (isMissingPosition(sorted[mid], mid)) {
                high = mid;      // mid might be the first mismatch -> KEEP mid
            } else {
                low = mid + 1;   // sorted[mid] == mid -> all correct up to mid
            }
        }

        return low; // low == high
    }

    /**
     * Predicate for Binary Search: checks if value mismatches its expected index.
     */
    public static boolean isMissingPosition(int num, int index) {
        return num != index;
    }

    /**
     * Approach 2: Bitwise XOR (OPTIMAL for Unsorted Arrays)
     *
     * Why it works:
     * a ^ a = 0
     * a ^ 0 = a
     *
     * Every number present in nums also appears in [0..n] as an index, so they cancel out.
     * Only the missing number appears once and remains.
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(1) (No overflow risk!)
     */
    public static int missingNumberXOR(int[] nums) {
        int n = nums.length;
        int xor = n; // start with n since loop indices go from 0 to n - 1

        for (int i = 0; i < n; i++) {
            xor ^= i ^ nums[i];
        }

        return xor;
    }

    /**
     * Approach 3: Boolean seen[] Array
     *
     * Scans nums and marks observed numbers, then finds the unmarked number.
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(n)
     */
    public static int missingNumberBoolean(int[] nums) {
        int n = nums.length;
        boolean[] seen = new boolean[n + 1];

        // Loop 1: Mark all numbers that appear in nums
        for (int num : nums) {
            seen[num] = true;
        }

        // Loop 2: Find the single index that was never marked
        for (int i = 0; i <= n; i++) {
            if (!seen[i]) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Approach 4: Gauss Arithmetic Sum
     *
     * Expected sum of 0..n is n*(n+1)/2.
     * Missing number = Expected sum - Actual sum.
     *
     * Time Complexity:  O(n)
     * Space Complexity: O(1)
     */
    public static int missingNumberSum(int[] nums) {
        int n = nums.length;
        int expectedSum = n * (n + 1) / 2;
        int actualSum = 0;

        for (int num : nums) {
            actualSum += num;
        }

        return expectedSum - actualSum;
    }

    /**
     * Default method (uses Binary Search as requested for this topic)
     */
    public static int missingNumber(int[] nums) {
        return missingNumberBinarySearch(nums);
    }

    /**
     * Helper version with step-by-step execution trace for Binary Search.
     */
    public static int missingNumberWithTrace(int[] nums) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for input: " + Arrays.toString(nums));
        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        System.out.println("Sorted array   : " + Arrays.toString(sorted));
        System.out.println("Search range   : [0, " + sorted.length + "] (includes n)");
        System.out.println("Predicate      : sorted[mid] != mid [Find FIRST TRUE]");
        System.out.println("--------------------------------------------------");

        int low = 0;
        int high = sorted.length;
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            boolean mismatch = isMissingPosition(sorted[mid], mid);

            System.out.printf("Step %d: low = %d, high = %d | mid = %d (sorted[mid] = %d)%n",
                    step++, low, high, mid, sorted[mid]);

            if (mismatch) {
                System.out.printf("        sorted[%d] = %d != %d (TRUE)  -> keep mid -> high = %d%n",
                        mid, sorted[mid], mid, mid);
                high = mid;
            } else {
                System.out.printf("        sorted[%d] = %d == %d (FALSE) -> eliminate left -> low = %d%n",
                        mid, sorted[mid], mid, mid + 1);
                low = mid + 1;
            }
        }

        System.out.printf("Converged at low == high == %d (Missing Number = %d)%n", low, low);
        System.out.println("--------------------------------------------------\n");
        return low;
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        int[] nums;
        int expected;

        TestCase(String description, int[] nums, int expected) {
            this.description = description;
            this.nums = nums;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("     PROBLEM 3: MISSING NUMBER (ALL APPROACHES)   ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // Missing in middle
            new TestCase("Missing in middle (2 missing from [0..3])", new int[]{3, 0, 1}, 2),
            new TestCase("Missing in middle (4 missing from [0..6])", new int[]{0, 1, 2, 3, 5, 6}, 4),
            new TestCase("LeetCode classic example (8 missing)", new int[]{9, 6, 4, 2, 3, 5, 7, 0, 1}, 8),

            // Missing at boundary 0 (start)
            new TestCase("Missing 0 in single-element array", new int[]{1}, 0),
            new TestCase("Missing 0 in small array", new int[]{1, 2}, 0),
            new TestCase("Missing 0 in larger array", new int[]{3, 2, 1, 4, 5}, 0),

            // Missing at boundary n (end)
            new TestCase("Missing 1 in single-element array (missing n)", new int[]{0}, 1),
            new TestCase("Missing 2 in two-element array (missing n)", new int[]{0, 1}, 2),
            new TestCase("Missing 6 in six-element array (missing n)", new int[]{0, 1, 2, 3, 4, 5}, 6),

            // Two-element combinations
            new TestCase("Two elements: missing 0 from [0..2]", new int[]{2, 1}, 0),
            new TestCase("Two elements: missing 1 from [0..2]", new int[]{0, 2}, 1),
            new TestCase("Two elements: missing 2 from [0..2]", new int[]{1, 0}, 2),

            // Unsorted mixed order
            new TestCase("Unsorted mixed order missing 3", new int[]{5, 0, 1, 4, 2}, 3),
            new TestCase("Already sorted missing 2 (pure O(log n) BS)", new int[]{0, 1, 3, 4}, 2)
        };

        int totalPassed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            int resBS = missingNumberBinarySearch(t.nums);
            int resXOR = missingNumberXOR(t.nums);
            int resBool = missingNumberBoolean(t.nums);
            int resSum = missingNumberSum(t.nums);

            boolean allMatch = (resBS == t.expected) && (resXOR == t.expected)
                    && (resBool == t.expected) && (resSum == t.expected);

            if (allMatch) {
                totalPassed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  Input   : nums = %s%n", Arrays.toString(t.nums));
            System.out.printf("  Expected: %d%n", t.expected);
            System.out.printf("  Results : BS = %d | XOR = %d | Bool = %d | Sum = %d | Status: %s%n%n",
                    resBS, resXOR, resBool, resSum, allMatch ? "[PASS - ALL 4 MATCH]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed across ALL 4 algorithms!%n", totalPassed, tests.length);
        System.out.println("==================================================\n");

        // Step-by-step visual trace of Binary Search
        System.out.println("Binary Search step-by-step trace on nums = [3, 0, 1]:");
        missingNumberWithTrace(new int[]{3, 0, 1});
    }
}
