import java.util.*;

/**
 * Problem 17: Kth Missing Positive Number (LeetCode 1539)
 * Pattern: Binary Search on Monotonic Missing Count Array: missing(i) = arr[i] - i - 1
 *
 * Approaches Implemented:
 * 1. findKthPositiveUser           : User's Binary Search (low < high + diff post-processing) - O(log n)
 * 2. findKthPositiveOptimalBS      : Clean Standard Binary Search (returns low + k) - O(log n) [Globally Optimal]
 * 3. findKthPositiveLinear         : Linear Shifting Scan (pushes k++) - O(n)
 * 4. findKthPositiveFrequencyArray : Counting Array Simulation - O(n + M)
 * 5. findKthPositiveHashSet        : HashSet Iteration - O(n + k)
 */
public class KthMissingPositiveNumber {

    // =========================================================================
    // Approach 1: User's Binary Search (low < high + diff handling)
    // Time: O(log n), Space: O(1)
    // =========================================================================
    public static int findKthPositiveUser(int[] arr, int k) {
        int low = 0;
        int high = arr.length - 1;

        // first true F F F T T
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] - mid - 1 >= k) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }

        int numberOfMissingAtHigh = arr[low] - low - 1;
        int diff = numberOfMissingAtHigh - k;
        if (numberOfMissingAtHigh < k) {
            return arr[low] - diff;
        }
        return arr[low] - diff - 1;
    }

    // =========================================================================
    // Approach 2: Clean Standard Binary Search (Globally Optimal Interview Method)
    // Invariant: low + k formula handles all boundary cases without branching
    // Time: O(log n), Space: O(1)
    // =========================================================================
    public static int findKthPositiveOptimalBS(int[] arr, int k) {
        int low = 0;
        int high = arr.length - 1;

        // Find partition: largest index where missing(mid) < k
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int missing = arr[mid] - mid - 1;

            if (missing < k) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        // At termination:
        // ans = arr[high] + (k - missing(high))
        //     = arr[high] + k - (arr[high] - high - 1)
        //     = high + 1 + k = low + k
        return low + k;
    }

    // =========================================================================
    // Approach 3: Linear Shifting Scan (Clever Interview Trick)
    // Every element a <= k pushes the k-th missing number to the right by 1
    // Time: O(n), Space: O(1)
    // =========================================================================
    public static int findKthPositiveLinear(int[] arr, int k) {
        for (int a : arr) {
            if (a <= k) {
                k++;
            } else {
                break;
            }
        }
        return k;
    }

    // =========================================================================
    // Approach 4: Frequency Array (User's Commented Solution)
    // Time: O(n + max(arr) + k), Space: O(max(arr) + k)
    // =========================================================================
    public static int findKthPositiveFrequencyArray(int[] arr, int k) {
        int maxVal = arr[arr.length - 1];
        int size = Math.max(maxVal, 1000) + k + 5;
        boolean[] present = new boolean[size];

        for (int a : arr) {
            if (a < size) {
                present[a] = true;
            }
        }

        int missingCount = 0;
        for (int i = 1; i < size; i++) {
            if (!present[i]) {
                missingCount++;
                if (missingCount == k) {
                    return i;
                }
            }
        }

        return size + (k - missingCount) - 1;
    }

    // =========================================================================
    // Approach 5: Hash Set Iteration
    // Time: O(n + k), Space: O(n)
    // =========================================================================
    public static int findKthPositiveHashSet(int[] arr, int k) {
        Set<Integer> set = new HashSet<>();
        for (int a : arr) {
            set.add(a);
        }

        int curr = 1;
        while (k > 0) {
            if (!set.contains(curr)) {
                k--;
                if (k == 0) return curr;
            }
            curr++;
        }
        return -1;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void findKthPositiveWithTrace(int[] arr, int k) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("Input Array: " + Arrays.toString(arr) + ", k = " + k);

        System.out.println("\n1. Missing Count Array at Each Index [missing(i) = arr[i] - i - 1]:");
        for (int i = 0; i < arr.length; i++) {
            int missing = arr[i] - i - 1;
            System.out.printf("  Index %2d | arr[%2d] = %3d | Expected = %3d | missing = %3d%n",
                    i, i, arr[i], i + 1, missing);
        }

        System.out.println("\n2. Binary Search Execution (low <= high):");
        int low = 0, high = arr.length - 1;
        int step = 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int missing = arr[mid] - mid - 1;
            System.out.printf("  Step %2d: low=%2d, high=%2d, mid=%2d | arr[mid]=%3d, missing=%3d",
                    step++, low, high, mid, arr[mid], missing);
            if (missing < k) {
                System.out.println(" (< k) -> Search RIGHT (low = mid + 1)");
                low = mid + 1;
            } else {
                System.out.println(" (>= k) -> Search LEFT (high = mid - 1)");
                high = mid - 1;
            }
        }

        int ans = low + k;
        System.out.printf("Loop Terminated: low = %d, high = %d%n", low, high);
        System.out.printf("Final Result = low + k = %d + %d = %d%n", low, k, ans);
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Kth Missing Positive Number (LeetCode 1539)");
        System.out.println("==============================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1",
                new int[]{2, 3, 4, 7, 11},
                5,
                9
            ),

            // Test 2: LeetCode Example 2 (k-th missing after array)
            new TestCase(
                "LeetCode Example 2 - Missing after array",
                new int[]{1, 2, 3, 4},
                2,
                6
            ),

            // Test 3: k-th missing before first element
            new TestCase(
                "Missing before arr[0] [5, 6, 7, 8, 9], k = 3",
                new int[]{5, 6, 7, 8, 9},
                3,
                3
            ),

            // Test 4: Single element array with missing before
            new TestCase(
                "Single element [2], k = 1",
                new int[]{2},
                1,
                1
            ),

            // Test 5: Single element array with missing after
            new TestCase(
                "Single element [1], k = 1",
                new int[]{1},
                1,
                2
            ),

            // Test 6: Single element array with larger k
            new TestCase(
                "Single element [10], k = 5",
                new int[]{10},
                5,
                5
            ),

            // Test 7: Large single element with k = 1
            new TestCase(
                "Single element [1], k = 5",
                new int[]{1},
                5,
                6
            ),

            // Test 8: Large gap in array
            new TestCase(
                "Large gap [1, 1000], k = 500",
                new int[]{1, 1000},
                500,
                501
            ),

            // Test 9: k exceeds all elements in array
            new TestCase(
                "k exceeds all elements [1, 3, 5], k = 10",
                new int[]{1, 3, 5},
                10,
                13
            ),

            // Test 10: Missing numbers strictly in middle
            new TestCase(
                "Missing in middle [1, 2, 8, 9], k = 3",
                new int[]{1, 2, 8, 9},
                3,
                5 // missing: 3, 4, 5, 6, 7 -> 3rd is 5
            ),

            // Test 11: Consecutive array with no gaps
            new TestCase(
                "Consecutive array [1, 2, 3, 4, 5], k = 1",
                new int[]{1, 2, 3, 4, 5},
                1,
                6
            ),

            // Test 12: Missing strictly between two numbers
            new TestCase(
                "Strictly between two numbers [1, 5], k = 2",
                new int[]{1, 5},
                2,
                3 // missing: 2, 3, 4 -> 2nd is 3
            ),

            // Test 13: Even numbers array
            new TestCase(
                "Even numbers [2, 4, 6, 8, 10], k = 4",
                new int[]{2, 4, 6, 8, 10},
                4,
                7 // missing: 1, 3, 5, 7 -> 4th is 7
            )
        };

        // Run visual trace on Example 1
        findKthPositiveWithTrace(testCases[0].arr, testCases[0].k);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resUser    = findKthPositiveUser(tc.arr, tc.k);
            int resOptimal = findKthPositiveOptimalBS(tc.arr, tc.k);
            int resLinear  = findKthPositiveLinear(tc.arr, tc.k);
            int resFreq    = findKthPositiveFrequencyArray(tc.arr, tc.k);
            int resHash    = findKthPositiveHashSet(tc.arr, tc.k);

            boolean allMatch = (resUser == tc.expected)
                            && (resOptimal == tc.expected)
                            && (resLinear == tc.expected)
                            && (resFreq == tc.expected)
                            && (resHash == tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-46s | Expected: %2d | Got: %2d%n",
                        i + 1, tc.name, tc.expected, resOptimal);
            } else {
                System.out.printf("[FAIL] Test %2d: %-46s%n", i + 1, tc.name);
                System.out.println("  Expected:   " + tc.expected);
                System.out.println("  User BS:    " + resUser);
                System.out.println("  Optimal BS: " + resOptimal);
                System.out.println("  Linear:     " + resLinear);
                System.out.println("  Frequency:  " + resFreq);
                System.out.println("  HashSet:    " + resHash);
            }
        }

        System.out.println("==============================================================");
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
        int k;
        int expected;

        public TestCase(String name, int[] arr, int k, int expected) {
            this.name = name;
            this.arr = arr;
            this.k = k;
            this.expected = expected;
        }
    }
}
