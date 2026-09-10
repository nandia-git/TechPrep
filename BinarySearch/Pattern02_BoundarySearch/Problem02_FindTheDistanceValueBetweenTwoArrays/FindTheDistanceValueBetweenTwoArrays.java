import java.util.Arrays;

/**
 * Problem 16: Find the Distance Value Between Two Arrays (LeetCode 1385)
 * Pattern: Interval Forbidden Zone Membership [a - d, a + d] via Binary Search / Two Pointers / Prefix Sums
 *
 * Approaches Implemented:
 * 1. findTheDistanceValueUserBS      : Dual Binary Search (User's Solution) - O(m log m + n log m)
 * 2. findTheDistanceValueSingleBS    : Single Binary Search per Element - O(m log m + n log m)
 * 3. findTheDistanceValueTwoPointers : Sort Both + Two Pointers - O(n log n + m log m)
 * 4. findTheDistanceValuePrefixSum   : Direct Prefix Sum Range Queries - O(m + n + R) (0ms fastest)
 * 5. findTheDistanceValueBruteForce  : Nested Loops - O(n * m)
 */
public class FindTheDistanceValueBetweenTwoArrays {

    // =========================================================================
    // Approach 1: Dual Binary Search (User's Solution)
    // Time: O(m log m + n log m), Space: O(1)
    // =========================================================================
    public static int findTheDistanceValueUserBS(int[] arr1, int[] arr2, int d) {
        int[] sorted2 = arr2.clone();
        Arrays.sort(sorted2);

        int count = 0;

        for (int a : arr1) {
            int lower = findLower(a, sorted2);

            // If there is an element < a within distance d
            if (lower != Integer.MIN_VALUE && a - lower <= d) {
                continue;
            }

            int higher = findHigher(a, sorted2);

            // If there is an element >= a within distance d
            if (higher != Integer.MAX_VALUE && higher - a <= d) {
                continue;
            }

            count++;
        }

        return count;
    }

    // Largest element < a (LAST TRUE)
    public static int findLower(int a, int[] arr) {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] < a) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        if (high < 0) {
            return Integer.MIN_VALUE;
        }

        return arr[high];
    }

    // Smallest element >= a (FIRST TRUE)
    public static int findHigher(int a, int[] arr) {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] >= a) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        if (low == arr.length) {
            return Integer.MAX_VALUE;
        }

        return arr[low];
    }

    // =========================================================================
    // Approach 2: Single Binary Search per Element (Cleanest Interview BS)
    // Time: O(m log m + n log m), Space: O(1)
    // =========================================================================
    public static int findTheDistanceValueSingleBS(int[] arr1, int[] arr2, int d) {
        int[] sorted2 = arr2.clone();
        Arrays.sort(sorted2);

        int count = 0;

        for (int a : arr1) {
            if (!hasElementInRange(sorted2, a - d, a + d)) {
                count++;
            }
        }

        return count;
    }

    // Binary search for any element in [from, to]
    private static boolean hasElementInRange(int[] arr, int from, int to) {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] >= from && arr[mid] <= to) {
                return true; // Found an element in the forbidden interval
            } else if (arr[mid] < from) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return false;
    }

    // =========================================================================
    // Approach 3: Two Pointers with Both Arrays Sorted
    // Time: O(n log n + m log m), Space: O(1)
    // =========================================================================
    public static int findTheDistanceValueTwoPointers(int[] arr1, int[] arr2, int d) {
        int[] s1 = arr1.clone();
        int[] s2 = arr2.clone();
        Arrays.sort(s1);
        Arrays.sort(s2);

        int count = 0;
        int j = 0;

        for (int a : s1) {
            // Advance pointer j until s2[j] >= a - d
            while (j < s2.length && s2[j] < a - d) {
                j++;
            }

            // Check if s2[j] falls in [a - d, a + d]
            if (j == s2.length || s2[j] > a + d) {
                count++;
            }
        }

        return count;
    }

    // =========================================================================
    // Approach 4: Prefix Sum Array (0ms Fastest Runtime)
    // Constraints: -1000 <= arr[i] <= 1000 -> Offset +1000 maps to [0, 2000]
    // Time: O(m + n + R), Space: O(R)
    // =========================================================================
    public static int findTheDistanceValuePrefixSum(int[] arr1, int[] arr2, int d) {
        final int OFFSET = 1000;
        final int MAX = 2001;
        int[] count = new int[MAX];

        for (int num : arr2) {
            count[num + OFFSET]++;
        }

        // Prefix sum array: prefix[i] = total elements with val < (i - OFFSET)
        int[] prefix = new int[MAX + 1];
        for (int i = 0; i < MAX; i++) {
            prefix[i + 1] = prefix[i] + count[i];
        }

        int validCount = 0;
        for (int a : arr1) {
            int left = Math.max(0, a - d + OFFSET);
            int right = Math.min(MAX - 1, a + d + OFFSET);

            // Number of elements in [left, right]
            int inRange = prefix[right + 1] - prefix[left];
            if (inRange == 0) {
                validCount++;
            }
        }

        return validCount;
    }

    // =========================================================================
    // Approach 5: Brute Force Full Scan
    // Time: O(n * m), Space: O(1)
    // =========================================================================
    public static int findTheDistanceValueBruteForce(int[] arr1, int[] arr2, int d) {
        int count = 0;
        for (int a : arr1) {
            boolean valid = true;
            for (int b : arr2) {
                if (Math.abs(a - b) <= d) {
                    valid = false;
                    break;
                }
            }
            if (valid) {
                count++;
            }
        }
        return count;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void findTheDistanceValueWithTrace(int[] arr1, int[] arr2, int d) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("arr1: " + Arrays.toString(arr1));
        System.out.println("arr2: " + Arrays.toString(arr2) + ", d = " + d);

        int[] s2 = arr2.clone();
        Arrays.sort(s2);
        System.out.println("arr2 (sorted): " + Arrays.toString(s2));

        int validCount = 0;
        for (int i = 0; i < arr1.length; i++) {
            int a = arr1[i];
            int lower = findLower(a, s2);
            int higher = findHigher(a, s2);

            int lowRange = a - d;
            int highRange = a + d;

            boolean invalidByLower = (lower != Integer.MIN_VALUE && a - lower <= d);
            boolean invalidByHigher = (higher != Integer.MAX_VALUE && higher - a <= d);
            boolean isValid = !invalidByLower && !invalidByHigher;

            if (isValid) validCount++;

            System.out.printf("arr1[%d] = %3d | Forbidden Zone: [%3d, %3d] | Lower: %11s | Higher: %11s | Valid: %s%n",
                    i, a, lowRange, highRange,
                    (lower == Integer.MIN_VALUE ? "NONE" : String.valueOf(lower)),
                    (higher == Integer.MAX_VALUE ? "NONE" : String.valueOf(higher)),
                    (isValid ? "YES (+1)" : "NO (Disqualified)"));
        }

        System.out.println("Total Distance Value: " + validCount);
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Find the Distance Value Between Two Arrays (LeetCode 1385)");
        System.out.println("=============================================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1",
                new int[]{4, 5, 8},
                new int[]{10, 9, 1, 8},
                2,
                2
            ),

            // Test 2: LeetCode Example 2
            new TestCase(
                "LeetCode Example 2",
                new int[]{1, 4, 2, 3},
                new int[]{-4, -3, 6, 10, 20, 30},
                3,
                2
            ),

            // Test 3: LeetCode Example 3
            new TestCase(
                "LeetCode Example 3",
                new int[]{2, 1, 100, 3},
                new int[]{-5, -2, 10, -3, 7},
                6,
                1
            ),

            // Test 4: d = 0 (Only exact matches disqualify)
            new TestCase(
                "d = 0 (Only exact matches disqualify)",
                new int[]{1, 2, 3},
                new int[]{2, 4},
                0,
                2 // 1 and 3 are valid
            ),

            // Test 5: All elements valid
            new TestCase(
                "All elements valid (large gap)",
                new int[]{10, 20, 30},
                new int[]{100, 200},
                5,
                3
            ),

            // Test 6: All elements invalid
            new TestCase(
                "All elements invalid (overlapping ranges)",
                new int[]{1, 2, 3},
                new int[]{1, 2, 3},
                1,
                0
            ),

            // Test 7: Negative numbers
            new TestCase(
                "Negative numbers with close matches",
                new int[]{-5, -10},
                new int[]{-4, -9},
                1,
                0
            ),

            // Test 8: Single element arrays valid
            new TestCase(
                "Single element arrays valid",
                new int[]{5},
                new int[]{10},
                4,
                1
            ),

            // Test 9: Single element arrays invalid (exact distance boundary)
            new TestCase(
                "Single element arrays at boundary d = 5",
                new int[]{5},
                new int[]{10},
                5,
                0
            ),

            // Test 10: Array with duplicates all invalid
            new TestCase(
                "Array with duplicates all invalid",
                new int[]{4, 4, 4},
                new int[]{5},
                1,
                0
            ),

            // Test 11: Array with duplicates all valid
            new TestCase(
                "Array with duplicates all valid",
                new int[]{4, 4, 4},
                new int[]{6},
                1,
                3
            ),

            // Test 12: Extreme values bounds (-1000 and 1000)
            new TestCase(
                "Extreme boundary values: -1000, 1000 vs 0",
                new int[]{-1000, 1000},
                new int[]{0},
                100,
                2
            ),

            // Test 13: Large distance d = 100
            new TestCase(
                "Large distance d = 100 (exact boundary)",
                new int[]{50},
                new int[]{150},
                100,
                0
            )
        };

        // Run visual trace on Example 1
        findTheDistanceValueWithTrace(testCases[0].arr1, testCases[0].arr2, testCases[0].d);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resUserBS  = findTheDistanceValueUserBS(tc.arr1, tc.arr2, tc.d);
            int resSingle  = findTheDistanceValueSingleBS(tc.arr1, tc.arr2, tc.d);
            int resTwoP    = findTheDistanceValueTwoPointers(tc.arr1, tc.arr2, tc.d);
            int resPrefix  = findTheDistanceValuePrefixSum(tc.arr1, tc.arr2, tc.d);
            int resBF      = findTheDistanceValueBruteForce(tc.arr1, tc.arr2, tc.d);

            boolean allMatch = (resUserBS == tc.expected)
                            && (resSingle == tc.expected)
                            && (resTwoP == tc.expected)
                            && (resPrefix == tc.expected)
                            && (resBF == tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-46s | Expected: %2d | Got: %2d%n",
                        i + 1, tc.name, tc.expected, resUserBS);
            } else {
                System.out.printf("[FAIL] Test %2d: %-46s%n", i + 1, tc.name);
                System.out.println("  Expected:      " + tc.expected);
                System.out.println("  User Dual BS:  " + resUserBS);
                System.out.println("  Single BS:     " + resSingle);
                System.out.println("  Two Pointers:  " + resTwoP);
                System.out.println("  Prefix Sum:    " + resPrefix);
                System.out.println("  Brute Force:   " + resBF);
            }
        }

        System.out.println("=============================================================================");
        System.out.printf("Test Results: %d / %d Passed.%n", passedTests, totalTests);

        if (passedTests == totalTests) {
            System.out.println("ALL APPROACHES PASSED SUCCESSFULLY! ✓");
        } else {
            System.out.println("SOME TESTS FAILED! ✗");
        }
    }

    static class TestCase {
        String name;
        int[] arr1;
        int[] arr2;
        int d;
        int expected;

        public TestCase(String name, int[] arr1, int[] arr2, int d, int expected) {
            this.name = name;
            this.arr1 = arr1;
            this.arr2 = arr2;
            this.d = d;
            this.expected = expected;
        }
    }
}
