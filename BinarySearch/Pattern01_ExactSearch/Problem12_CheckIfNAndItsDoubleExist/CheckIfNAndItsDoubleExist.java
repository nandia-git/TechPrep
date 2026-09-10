import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Problem 14: Check If N and Its Double Exist (LeetCode 1346)
 * Pattern: Search for 2*x (Binary Search / Hash Table / Frequency Array / Two Pointers)
 *
 * Approaches Implemented:
 * 1. checkIfExistBinarySearch   : Sort + Binary Search (User's Solution) - O(n log n)
 * 2. checkIfExistHashSet        : Single-Pass Hash Table (Interview Optimal) - O(n)
 * 3. checkIfExistFrequencyArray : Direct Fixed-Size Array Lookup - O(n) time, O(1) space (0ms fastest)
 * 4. checkIfExistTwoPointers    : Sort + Two Pointers - O(n log n)
 * 5. checkIfExistBruteForce     : Nested Loops - O(n^2) time, O(1) space
 */
public class CheckIfNAndItsDoubleExist {

    // =========================================================================
    // Approach 1: Sort + Binary Search (User's Solution)
    // Time: O(n log n), Space: O(1)
    // =========================================================================
    public static boolean checkIfExistBinarySearch(int[] arr) {
        int[] sorted = arr.clone(); // clone to avoid modifying test case input
        Arrays.sort(sorted);

        for (int i = 0; i < sorted.length; i++) {
            int a = sorted[i];
            int val = doubleExist(2 * a, sorted);
            // Must exist (val != -1) and must not be the same element (val != i)
            if (val != -1 && val != i) {
                return true;
            }
        }
        return false;
    }

    // Binary search for exact match
    private static int doubleExist(int x, int[] arr) {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] == x) {
                return mid;
            } else if (arr[mid] > x) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return -1;
    }

    // =========================================================================
    // Approach 2: Single-Pass Hash Set (Globally Optimal for Interviews)
    // Time: O(n), Space: O(n)
    // =========================================================================
    public static boolean checkIfExistHashSet(int[] arr) {
        Set<Integer> seen = new HashSet<>();

        for (int num : arr) {
            // Check if 2 * num was already seen, or if num is even and num / 2 was already seen
            if (seen.contains(2 * num) || (num % 2 == 0 && seen.contains(num / 2))) {
                return true;
            }
            seen.add(num);
        }

        return false;
    }

    // =========================================================================
    // Approach 3: Direct Frequency Array Lookup (0ms Fastest Runtime)
    // Range: -1000 <= arr[i] <= 1000 -> 2001 possible values, offset +1000
    // Time: O(n), Space: O(1)
    // =========================================================================
    public static boolean checkIfExistFrequencyArray(int[] arr) {
        int[] count = new int[2001]; // maps [-1000, 1000] to [0, 2000]

        for (int x : arr) {
            count[x + 1000]++;
        }

        for (int x : arr) {
            if (x == 0) {
                if (count[1000] >= 2) return true; // at least two zeros required
            } else if (x >= -500 && x <= 500) {
                int target = 2 * x;
                if (count[target + 1000] > 0) return true;
            }
        }

        return false;
    }

    // =========================================================================
    // Approach 4: Sort + Two Pointers
    // Time: O(n log n), Space: O(1)
    // =========================================================================
    public static boolean checkIfExistTwoPointers(int[] arr) {
        int[] sorted = arr.clone();
        Arrays.sort(sorted);

        // Positive numbers: 2*x is to the right
        // Negative numbers: 2*x is to the left (more negative)
        for (int i = 0; i < sorted.length; i++) {
            int target = 2 * sorted[i];
            int low = 0;
            int high = sorted.length - 1;

            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (sorted[mid] == target && mid != i) {
                    return true;
                }
                if (sorted[mid] < target) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }

        return false;
    }

    // =========================================================================
    // Approach 5: Brute Force (Nested Loops)
    // Time: O(n^2), Space: O(1)
    // =========================================================================
    public static boolean checkIfExistBruteForce(int[] arr) {
        for (int i = 0; i < arr.length; i++) {
            for (int j = 0; j < arr.length; j++) {
                if (i != j && arr[i] == 2 * arr[j]) {
                    return true;
                }
            }
        }
        return false;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void checkIfExistWithTrace(int[] arr) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("Original Input: " + Arrays.toString(arr));

        int[] sorted = arr.clone();
        Arrays.sort(sorted);
        System.out.println("Sorted Array:   " + Arrays.toString(sorted));

        for (int i = 0; i < sorted.length; i++) {
            int a = sorted[i];
            int target = 2 * a;
            int val = doubleExist(target, sorted);

            System.out.printf("Checking index %d: value = %4d | target (2*a) = %4d | found index = %2d",
                    i, a, target, val);

            if (val != -1 && val != i) {
                System.out.printf(" -> MATCH FOUND! sorted[%d] (%d) == 2 * sorted[%d] (%d)%n",
                        val, sorted[val], i, sorted[i]);
                System.out.println("Result: true");
                System.out.println("==================================\n");
                return;
            } else if (val == i) {
                System.out.println(" -> Self-match ignored (i == j)");
            } else {
                System.out.println(" -> Not found");
            }
        }

        System.out.println("Result: false (No valid pair found)");
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Check If N and Its Double Exist (LeetCode 1346)");
        System.out.println("==================================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1",
                new int[]{10, 2, 5, 3},
                true
            ),

            // Test 2: LeetCode Example 2
            new TestCase(
                "LeetCode Example 2 - No match",
                new int[]{3, 1, 7, 11},
                false
            ),

            // Test 3: Double Zeros
            new TestCase(
                "LeetCode Example 3 - Double Zeros [0, 0]",
                new int[]{0, 0},
                true
            ),

            // Test 4: LeetCode Example 4 - Negatives and single zero
            new TestCase(
                "LeetCode Example 4 - Negatives and single zero",
                new int[]{-2, 0, 10, -19, 4, 6, -8},
                false
            ),

            // Test 5: Single zero with other numbers
            new TestCase(
                "Single zero (cannot match itself)",
                new int[]{4, -2, 0, 7},
                false
            ),

            // Test 6: Negative number with valid double
            new TestCase(
                "Negative pair: -10 is double of -5",
                new int[]{-10, -5, 3},
                true
            ),

            // Test 7: Zeros separated by other numbers
            new TestCase(
                "Two zeros separated: [-2, 0, 10, 0, 4]",
                new int[]{-2, 0, 10, 0, 4},
                true
            ),

            // Test 8: All odd numbers
            new TestCase(
                "All odd numbers [1, 3, 5, 7, 9]",
                new int[]{1, 3, 5, 7, 9},
                false
            ),

            // Test 9: Minimal size valid pair
            new TestCase(
                "Two elements valid [7, 14]",
                new int[]{7, 14},
                true
            ),

            // Test 10: Minimal size invalid pair
            new TestCase(
                "Two elements invalid [7, 15]",
                new int[]{7, 15},
                false
            ),

            // Test 11: Extreme bounds values (-1000, 500, -500, 1000)
            new TestCase(
                "Extreme boundary values: 1000 and 500",
                new int[]{-1000, 500, -500, 1000},
                true
            ),

            // Test 12: Chain of powers of 2
            new TestCase(
                "Chain of powers of 2 [2, 4, 8, 16]",
                new int[]{2, 4, 8, 16},
                true
            ),

            // Test 13: Three elements with single zero
            new TestCase(
                "Three elements [-1, 0, 1]",
                new int[]{-1, 0, 1},
                false
            )
        };

        // Run visual trace on Example 1
        checkIfExistWithTrace(testCases[0].arr);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            boolean resBS   = checkIfExistBinarySearch(tc.arr);
            boolean resHash = checkIfExistHashSet(tc.arr);
            boolean resFreq = checkIfExistFrequencyArray(tc.arr);
            boolean resTwoP = checkIfExistTwoPointers(tc.arr);
            boolean resBF   = checkIfExistBruteForce(tc.arr);

            boolean allMatch = (resBS == tc.expected)
                            && (resHash == tc.expected)
                            && (resFreq == tc.expected)
                            && (resTwoP == tc.expected)
                            && (resBF == tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-46s | Expected: %-5s | Got: %-5s%n",
                        i + 1, tc.name, tc.expected, resBS);
            } else {
                System.out.printf("[FAIL] Test %2d: %-46s%n", i + 1, tc.name);
                System.out.println("  Expected:        " + tc.expected);
                System.out.println("  Binary Search:   " + resBS);
                System.out.println("  Hash Set:        " + resHash);
                System.out.println("  Frequency Array: " + resFreq);
                System.out.println("  Two Pointers:    " + resTwoP);
                System.out.println("  Brute Force:     " + resBF);
            }
        }

        System.out.println("==================================================================");
        System.out.printf("Test Results: %d / %d Passed.%n", passedTests, totalTests);

        if (passedTests == totalTests) {
            System.out.println("ALL APPROACHES PASSED SUCCESSFULLY! ✓");
        } else {
            System.out.println("SOME TESTS FAILED! ✗");
        }
    }

    static class TestCase {
        String name;
        int[] arr;
        boolean expected;

        public TestCase(String name, int[] arr, boolean expected) {
            this.name = name;
            this.arr = arr;
            this.expected = expected;
        }
    }
}
