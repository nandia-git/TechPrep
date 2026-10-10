import java.util.*;

/**
 * Problem 19: Find Target Indices After Sorting Array (LeetCode 2089)
 * Pattern: Binary Search for First Occurrence / Dual Binary Search / Single-Pass Counting (Without Sorting)
 *
 * Approaches Implemented:
 * 1. targetIndicesUserBS       : Lower Bound Binary Search + Linear Scan (User's Solution) - O(n log n)
 * 2. targetIndicesDualBS       : Lower Bound + Upper Bound Binary Search - O(n log n)
 * 3. targetIndicesCounting     : Single-Pass Counting Without Sorting (Globally Optimal 0ms) - O(n) time, O(1) space
 * 4. targetIndicesSortAndScan  : Sort + Full Linear Scan - O(n log n)
 */
public class FindTargetIndicesAfterSortingArray {

    // =========================================================================
    // Approach 1: Lower Bound Binary Search + Linear Scan (User's Solution)
    // Time: O(n log n), Space: O(1) auxiliary
    // =========================================================================
    public static List<Integer> targetIndicesUserBS(int[] nums, int target) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        int low = 0;
        int high = sorted.length - 1;

        // Lower Bound: find first index where sorted[mid] >= target
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        List<Integer> list = new ArrayList<>();

        for (int i = low; i < sorted.length; i++) {
            if (sorted[i] == target) {
                list.add(i);
            } else {
                break;
            }
        }

        return list;
    }

    // =========================================================================
    // Approach 2: Pure Dual Binary Search (First and Last Occurrence)
    // Time: O(n log n) sort + O(log n) search, Space: O(1) auxiliary
    // =========================================================================
    public static List<Integer> targetIndicesDualBS(int[] nums, int target) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        List<Integer> list = new ArrayList<>();

        int first = findFirst(sorted, target);
        if (first == -1) return list; // target not in array

        int last = findLast(sorted, target);

        for (int i = first; i <= last; i++) {
            list.add(i);
        }
        return list;
    }

    // Lower bound: first index where sorted[i] == target
    private static int findFirst(int[] nums, int target) {
        int low = 0, high = nums.length - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                ans = mid;
                high = mid - 1; // look left
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    // Upper bound: last index where sorted[i] == target
    private static int findLast(int[] nums, int target) {
        int low = 0, high = nums.length - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                ans = mid;
                low = mid + 1; // look right
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    // =========================================================================
    // Approach 3: Single-Pass Counting Without Sorting (Globally Optimal 0ms)
    // Time: O(n), Space: O(1) auxiliary
    // =========================================================================
    public static List<Integer> targetIndicesCounting(int[] nums, int target) {
        int lessCount = 0;
        int targetCount = 0;

        // Single pass: count how many numbers are < target, and how many == target
        for (int num : nums) {
            if (num < target) {
                lessCount++;
            } else if (num == target) {
                targetCount++;
            }
        }

        // In the sorted array, target occupies indices: [lessCount, lessCount + targetCount - 1]
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < targetCount; i++) {
            result.add(lessCount + i);
        }

        return result;
    }

    // =========================================================================
    // Approach 4: Sort + Full Linear Scan
    // Time: O(n log n), Space: O(1) auxiliary
    // =========================================================================
    public static List<Integer> targetIndicesSortAndScan(int[] nums, int target) {
        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < sorted.length; i++) {
            if (sorted[i] == target) {
                list.add(i);
            }
        }
        return list;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void targetIndicesWithTrace(int[] nums, int target) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("Original Input: " + Arrays.toString(nums) + ", target = " + target);

        int[] sorted = nums.clone();
        Arrays.sort(sorted);
        System.out.println("Sorted Array:   " + Arrays.toString(sorted));

        System.out.println("\n1. Single-Pass Counting Trace (Without Sorting):");
        int less = 0, equal = 0;
        for (int x : nums) {
            if (x < target) less++;
            else if (x == target) equal++;
        }
        System.out.println("  Count of elements < target (" + target + "):  " + less);
        System.out.println("  Count of elements == target (" + target + "): " + equal);
        System.out.print("  Calculated Target Indices: [");
        for (int i = 0; i < equal; i++) {
            System.out.print((less + i) + (i < equal - 1 ? ", " : ""));
        }
        System.out.println("]");

        System.out.println("\n2. Binary Search Lower Bound Trace on Sorted Array:");
        int low = 0, high = sorted.length - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            System.out.printf("  low=%d, high=%d, mid=%d | sorted[mid]=%d", low, high, mid, sorted[mid]);
            if (sorted[mid] < target) {
                System.out.println(" (< target) -> low = mid + 1 (" + (mid + 1) + ")");
                low = mid + 1;
            } else {
                System.out.println(" (>= target) -> high = mid (" + mid + ")");
                high = mid;
            }
        }
        System.out.println("  Lower Bound index found: " + low + " (sorted[" + low + "] = " + sorted[low] + ")");
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Find Target Indices After Sorting Array (LeetCode 2089)");
        System.out.println("==========================================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1",
                new int[]{1, 2, 5, 2, 3},
                2,
                Arrays.asList(1, 2)
            ),

            // Test 2: LeetCode Example 2
            new TestCase(
                "LeetCode Example 2",
                new int[]{1, 2, 5, 2, 3},
                3,
                Arrays.asList(3)
            ),

            // Test 3: LeetCode Example 3
            new TestCase(
                "LeetCode Example 3",
                new int[]{1, 2, 5, 2, 3},
                5,
                Arrays.asList(4)
            ),

            // Test 4: LeetCode Example 4 (Target not in array)
            new TestCase(
                "Target not in array [1, 2, 5, 2, 3], target = 4",
                new int[]{1, 2, 5, 2, 3},
                4,
                Collections.emptyList()
            ),

            // Test 5: Target smaller than all elements
            new TestCase(
                "Target smaller than all elements",
                new int[]{10, 20, 30},
                5,
                Collections.emptyList()
            ),

            // Test 6: Target larger than all elements
            new TestCase(
                "Target larger than all elements",
                new int[]{10, 20, 30},
                50,
                Collections.emptyList()
            ),

            // Test 7: All elements equal to target
            new TestCase(
                "All elements equal to target",
                new int[]{7, 7, 7, 7},
                7,
                Arrays.asList(0, 1, 2, 3)
            ),

            // Test 8: Single element match
            new TestCase(
                "Single element match",
                new int[]{5},
                5,
                Arrays.asList(0)
            ),

            // Test 9: Single element mismatch
            new TestCase(
                "Single element mismatch",
                new int[]{5},
                2,
                Collections.emptyList()
            ),

            // Test 10: Array with duplicates of multiple values
            new TestCase(
                "Duplicates of multiple values",
                new int[]{4, 1, 2, 2, 3, 1, 4},
                1,
                Arrays.asList(0, 1)
            ),

            // Test 11: Duplicates in middle
            new TestCase(
                "Duplicates in middle",
                new int[]{1, 3, 3, 3, 5},
                3,
                Arrays.asList(1, 2, 3)
            ),

            // Test 12: Reverse sorted array
            new TestCase(
                "Reverse sorted array",
                new int[]{5, 4, 3, 2, 1},
                3,
                Arrays.asList(2)
            ),

            // Test 13: Multiple targets at start
            new TestCase(
                "Multiple targets at start",
                new int[]{2, 2, 2, 5, 6},
                2,
                Arrays.asList(0, 1, 2)
            )
        };

        // Run visual trace on Example 1
        targetIndicesWithTrace(testCases[0].nums, testCases[0].target);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            List<Integer> resUserBS   = targetIndicesUserBS(tc.nums, tc.target);
            List<Integer> resDualBS   = targetIndicesDualBS(tc.nums, tc.target);
            List<Integer> resCounting = targetIndicesCounting(tc.nums, tc.target);
            List<Integer> resScan     = targetIndicesSortAndScan(tc.nums, tc.target);

            boolean allMatch = resUserBS.equals(tc.expected)
                            && resDualBS.equals(tc.expected)
                            && resCounting.equals(tc.expected)
                            && resScan.equals(tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-46s | Expected: %-14s | Got: %-14s%n",
                        i + 1, tc.name, tc.expected, resUserBS);
            } else {
                System.out.printf("[FAIL] Test %2d: %-46s%n", i + 1, tc.name);
                System.out.println("  Expected:   " + tc.expected);
                System.out.println("  User BS:    " + resUserBS);
                System.out.println("  Dual BS:    " + resDualBS);
                System.out.println("  Counting:   " + resCounting);
                System.out.println("  Scan:       " + resScan);
            }
        }

        System.out.println("==========================================================================");
        System.out.printf("Test Results: %d / %d Passed.%n", passedTests, totalTests);

        if (passedTests == totalTests) {
            System.out.println("ALL APPROACHES PASSED SUCCESSFULLY! ✓");
        } else {
            System.out.println("SOME TESTS FAILED! ✗");
        }
    }

    static class TestCase {
        String name;
        int[] nums;
        int target;
        List<Integer> expected;

        public TestCase(String name, int[] nums, int target, List<Integer> expected) {
            this.name = name;
            this.nums = nums;
            this.target = target;
            this.expected = expected;
        }
    }
}
