import java.util.*;

/**
 * Problem 22: Minimum Common Value (LeetCode 2540)
 * Pattern: Two Pointers on Sorted Arrays / Binary Search / Adaptive Asymmetric Search
 *
 * Approaches Implemented:
 * 1. getCommonUserBS     : Binary Search in nums2 for each element in nums1 (User's Solution) - O(n log m)
 * 2. getCommonTwoPointers: Two Pointers Parallel Scan (Optimal for n ~ m) - O(n + m)
 * 3. getCommonAdaptiveBS : Adaptive Binary Search (Always iterate smaller array) - O(min(n, m) log(max(n, m)))
 * 4. getCommonHashSet    : HashSet Lookup - O(n + m)
 */
public class MinimumCommonValue {

    // =========================================================================
    // Approach 1: User's Binary Search (Iterate nums1, search in nums2)
    // Time: O(n log m), Space: O(1)
    // =========================================================================
    public static int getCommonUserBS(int[] nums1, int[] nums2) {
        for (int num : nums1) {
            if (inArray(num, nums2)) {
                return num;
            }
        }
        return -1;
    }

    public static boolean inArray(int x, int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == x) {
                return true;
            } else if (nums[mid] > x) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return false;
    }

    // =========================================================================
    // Approach 2: Two Pointers (Globally Optimal for Similar Lengths n ~ m)
    // Time: O(n + m), Space: O(1)
    // =========================================================================
    public static int getCommonTwoPointers(int[] nums1, int[] nums2) {
        int i = 0;
        int j = 0;
        int n = nums1.length;
        int m = nums2.length;

        while (i < n && j < m) {
            if (nums1[i] == nums2[j]) {
                return nums1[i]; // Smallest common match
            } else if (nums1[i] < nums2[j]) {
                i++;
            } else {
                j++;
            }
        }

        return -1;
    }

    // =========================================================================
    // Approach 3: Adaptive Binary Search (Optimal for Asymmetric Sizes n << m or m << n)
    // Time: O(min(n, m) log(max(n, m))), Space: O(1)
    // =========================================================================
    public static int getCommonAdaptiveBS(int[] nums1, int[] nums2) {
        // Always iterate over the smaller array
        if (nums1.length > nums2.length) {
            return getCommonAdaptiveBS(nums2, nums1);
        }

        for (int num : nums1) {
            if (inArray(num, nums2)) {
                return num;
            }
        }

        return -1;
    }

    // =========================================================================
    // Approach 4: Hash Set
    // Time: O(n + m), Space: O(n)
    // =========================================================================
    public static int getCommonHashSet(int[] nums1, int[] nums2) {
        Set<Integer> set = new HashSet<>();
        for (int num : nums1) {
            set.add(num);
        }

        for (int num : nums2) {
            if (set.contains(num)) {
                return num;
            }
        }

        return -1;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void getCommonWithTrace(int[] nums1, int[] nums2) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("nums1: " + Arrays.toString(nums1));
        System.out.println("nums2: " + Arrays.toString(nums2));

        System.out.println("\nTracing Two-Pointer Steps:");
        int i = 0, j = 0;
        int step = 1;
        int result = -1;

        while (i < nums1.length && j < nums2.length) {
            int v1 = nums1[i];
            int v2 = nums2[j];
            System.out.printf("  Step %2d: nums1[%d]=%d, nums2[%d]=%d", step++, i, v1, j, v2);

            if (v1 == v2) {
                System.out.println(" -> EQUAL! Found minimum common: " + v1);
                result = v1;
                break;
            } else if (v1 < v2) {
                System.out.println(" (nums1 < nums2) -> Advance pointer i++");
                i++;
            } else {
                System.out.println(" (nums1 > nums2) -> Advance pointer j++");
                j++;
            }
        }

        if (result == -1) {
            System.out.println("No common elements found -> Result: -1");
        }
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Minimum Common Value (LeetCode 2540)");
        System.out.println("======================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1",
                new int[]{1, 2, 3},
                new int[]{2, 4},
                2
            ),

            // Test 2: LeetCode Example 2
            new TestCase(
                "LeetCode Example 2",
                new int[]{1, 2, 3, 6},
                new int[]{2, 3, 4, 5},
                2
            ),

            // Test 3: LeetCode Example 3 (No common element)
            new TestCase(
                "LeetCode Example 3 (No common element)",
                new int[]{1, 3, 5},
                new int[]{2, 4, 6},
                -1
            ),

            // Test 4: Common at index 0
            new TestCase(
                "Common element at index 0",
                new int[]{2, 4, 6},
                new int[]{2, 5, 7},
                2
            ),

            // Test 5: Common at last index
            new TestCase(
                "Common element at last index",
                new int[]{1, 2, 9},
                new int[]{3, 4, 9},
                9
            ),

            // Test 6: Single element arrays match
            new TestCase(
                "Single element arrays match",
                new int[]{7},
                new int[]{7},
                7
            ),

            // Test 7: Single element arrays mismatch
            new TestCase(
                "Single element arrays mismatch",
                new int[]{7},
                new int[]{8},
                -1
            ),

            // Test 8: Heavily duplicated arrays
            new TestCase(
                "Heavily duplicated arrays",
                new int[]{2, 2, 2, 2},
                new int[]{2, 2},
                2
            ),

            // Test 9: Disjoint ranges
            new TestCase(
                "Disjoint ranges",
                new int[]{1, 2, 3},
                new int[]{10, 20, 30},
                -1
            ),

            // Test 10: Heavily asymmetric n << m
            new TestCase(
                "Asymmetric n << m",
                new int[]{5},
                new int[]{1, 2, 3, 4, 5, 6, 7},
                5
            ),

            // Test 11: Heavily asymmetric m << n
            new TestCase(
                "Asymmetric m << n",
                new int[]{1, 2, 3, 4, 5, 6, 7},
                new int[]{5},
                5
            ),

            // Test 12: Multiple common elements
            new TestCase(
                "Multiple common elements",
                new int[]{2, 4, 6, 8},
                new int[]{4, 6, 8, 10},
                4
            ),

            // Test 13: Large value up to 10^9
            new TestCase(
                "Large values (10^9)",
                new int[]{1000000000},
                new int[]{1000000000},
                1000000000
            )
        };

        // Run visual trace on Example 2
        getCommonWithTrace(testCases[1].nums1, testCases[1].nums2);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resUserBS    = getCommonUserBS(tc.nums1, tc.nums2);
            int resTwoP      = getCommonTwoPointers(tc.nums1, tc.nums2);
            int resAdaptBS   = getCommonAdaptiveBS(tc.nums1, tc.nums2);
            int resHash      = getCommonHashSet(tc.nums1, tc.nums2);

            boolean allMatch = (resUserBS == tc.expected)
                            && (resTwoP == tc.expected)
                            && (resAdaptBS == tc.expected)
                            && (resHash == tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-38s | Expected: %-10d | Got: %-10d%n",
                        i + 1, tc.name, tc.expected, resTwoP);
            } else {
                System.out.printf("[FAIL] Test %2d: %-38s%n", i + 1, tc.name);
                System.out.println("  Expected:    " + tc.expected);
                System.out.println("  User BS:     " + resUserBS);
                System.out.println("  Two Pointers:" + resTwoP);
                System.out.println("  Adaptive BS: " + resAdaptBS);
                System.out.println("  HashSet:     " + resHash);
            }
        }

        System.out.println("======================================================");
        System.out.printf("Test Results: %d / %d Passed.%n", passedTests, totalTests);

        if (passedTests == totalTests) {
            System.out.println("ALL APPROACHES PASSED SUCCESSFULLY! ✓");
        } else {
            System.out.println("SOME TESTS FAILED! ✗");
        }
    }

    static class TestCase {
        String name;
        int[] nums1;
        int[] nums2;
        int expected;

        public TestCase(String name, int[] nums1, int[] nums2, int expected) {
            this.name = name;
            this.nums1 = nums1;
            this.nums2 = nums2;
            this.expected = expected;
        }
    }
}
