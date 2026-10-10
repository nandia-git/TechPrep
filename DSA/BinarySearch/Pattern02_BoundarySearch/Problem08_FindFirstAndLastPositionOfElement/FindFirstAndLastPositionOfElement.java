import java.util.Arrays;

/**
 * ============================================================================
 * Problem 08: Find First and Last Position of Element in Sorted Array (LC 34)
 * ============================================================================
 *
 * Given an array of integers nums sorted in non-decreasing order,
 * find the starting and ending position of a given target value.
 * If target is not found in the array, return [-1, -1].
 * Runtime complexity required: O(log n).
 *
 * Implementations included:
 * 1. searchRangeUser: User's Dual Template approach (findFirst with [0, n) and findLast with [0, n - 1])
 * 2. searchRangeUnified: Unified lowerBound(target) and lowerBound(target + 1) - 1
 * 3. searchRangeCandidate: Standard candidate variable retention (ans = mid)
 * 4. searchRangeLinear: O(n) linear scan baseline
 * 5. searchRangeWithTrace: Console step-by-step trace visualization
 * ============================================================================
 */
public class FindFirstAndLastPositionOfElement {

    // -------------------------------------------------------------------------
    // Approach 1: User's Dual Template Solution
    // -------------------------------------------------------------------------
    public static int[] searchRangeUser(int[] nums, int target) {
        int first = findFirst(nums, target);
        // Optimization: If target not found at all, skip findLast
        if (first == -1) return new int[]{-1, -1};
        int last = findLast(nums, target);
        return new int[]{first, last};
    }

    public static int findFirst(int[] nums, int target) {
        int low = 0;
        int high = nums.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < target) low = mid + 1;
            else high = mid;
        }
        return high == nums.length ? -1 : nums[high] != target ? -1 : high;
    }

    public static int findLast(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] <= target) low = mid + 1;
            else high = mid - 1;
        }
        return high == -1 ? -1 : nums[high] != target ? -1 : high;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Unified lowerBound Helper (The C++ STL / Industry Standard)
    // -------------------------------------------------------------------------
    public static int[] searchRangeUnified(int[] nums, int target) {
        int first = lowerBound(nums, target);
        if (first == nums.length || nums[first] != target) {
            return new int[]{-1, -1};
        }
        int last = lowerBound(nums, target + 1) - 1;
        return new int[]{first, last};
    }

    // Finds the first index where nums[i] >= target
    public static int lowerBound(int[] nums, int target) {
        int low = 0, high = nums.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }

    // -------------------------------------------------------------------------
    // Approach 3: Candidate Retention (ans = mid)
    // -------------------------------------------------------------------------
    public static int[] searchRangeCandidate(int[] nums, int target) {
        int first = findBoundCandidate(nums, target, true);
        if (first == -1) return new int[]{-1, -1};
        int last = findBoundCandidate(nums, target, false);
        return new int[]{first, last};
    }

    private static int findBoundCandidate(int[] nums, int target, boolean isFirst) {
        int low = 0, high = nums.length - 1;
        int ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                ans = mid;
                if (isFirst) {
                    high = mid - 1; // Keep searching left for earlier occurrence
                } else {
                    low = mid + 1;  // Keep searching right for later occurrence
                }
            } else if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    // -------------------------------------------------------------------------
    // Approach 4: Linear Scan Baseline (O(n))
    // -------------------------------------------------------------------------
    public static int[] searchRangeLinear(int[] nums, int target) {
        int first = -1, last = -1;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == target) {
                if (first == -1) first = i;
                last = i;
            }
        }
        return new int[]{first, last};
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper: Step-by-Step Visualization
    // -------------------------------------------------------------------------
    public static void searchRangeWithTrace(int[] nums, int target) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE VISUALIZATION FOR LC 34");
        System.out.println(" Array : " + Arrays.toString(nums));
        System.out.println(" Target: " + target);
        System.out.println("=======================================================");

        if (nums == null || nums.length == 0) {
            System.out.println(" Array is empty. Returning [-1, -1] immediately.");
            System.out.println("=======================================================\n");
            return;
        }

        // Trace First Occurrence
        System.out.println("\n--- [1] Trace: Finding First Occurrence (nums[mid] >= target) ---");
        int low = 0, high = nums.length;
        int step = 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            boolean predicate = nums[mid] >= target;
            System.out.printf(" Step %2d: low=%d, high=%d | mid=%d (nums[mid]=%d) -> predicate(nums[mid] >= %d) = %b",
                    step++, low, high, mid, nums[mid], target, predicate);
            if (nums[mid] < target) {
                System.out.println(" -> search right (low = mid + 1 = " + (mid + 1) + ")");
                low = mid + 1;
            } else {
                System.out.println(" -> candidate found, search left (high = mid = " + mid + ")");
                high = mid;
            }
        }
        int first = (high == nums.length || nums[high] != target) ? -1 : high;
        System.out.println(" First Position Converged at index: " + first);

        if (first == -1) {
            System.out.println(" Target not found! Final Result: [-1, -1]");
            System.out.println("=======================================================\n");
            return;
        }

        // Trace Last Occurrence
        System.out.println("\n--- [2] Trace: Finding Last Occurrence (nums[mid] <= target) ---");
        low = first; // Optimization: start from first known occurrence
        high = nums.length - 1;
        step = 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            boolean predicate = nums[mid] <= target;
            System.out.printf(" Step %2d: low=%d, high=%d | mid=%d (nums[mid]=%d) -> predicate(nums[mid] <= %d) = %b",
                    step++, low, high, mid, nums[mid], target, predicate);
            if (nums[mid] <= target) {
                System.out.println(" -> candidate found, search right (low = mid + 1 = " + (mid + 1) + ")");
                low = mid + 1;
            } else {
                System.out.println(" -> too large, search left (high = mid - 1 = " + (mid - 1) + ")");
                high = mid - 1;
            }
        }
        int last = (high == -1 || nums[high] != target) ? -1 : high;
        System.out.println(" Last Position Converged at index: " + last);
        System.out.printf(" Final Result: [%d, %d] (Total Occurrences: %d)%n", first, last, (last - first + 1));
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Test Case Container
    // -------------------------------------------------------------------------
    static class TestCase {
        String description;
        int[] nums;
        int target;
        int[] expected;

        TestCase(String description, int[] nums, int target, int[] expected) {
            this.description = description;
            this.nums = nums;
            this.target = target;
            this.expected = expected;
        }
    }

    // -------------------------------------------------------------------------
    // Main Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        TestCase[] testCases = new TestCase[]{
                new TestCase(
                        "LeetCode Example 1: Multiple occurrences in middle",
                        new int[]{5, 7, 7, 8, 8, 10},
                        8,
                        new int[]{3, 4}
                ),
                new TestCase(
                        "LeetCode Example 2: Target missing inside range",
                        new int[]{5, 7, 7, 8, 8, 10},
                        6,
                        new int[]{-1, -1}
                ),
                new TestCase(
                        "LeetCode Example 3: Empty array",
                        new int[]{},
                        0,
                        new int[]{-1, -1}
                ),
                new TestCase(
                        "Single element: Matches target",
                        new int[]{8},
                        8,
                        new int[]{0, 0}
                ),
                new TestCase(
                        "Single element: Missing target",
                        new int[]{8},
                        6,
                        new int[]{-1, -1}
                ),
                new TestCase(
                        "Two elements: Both match target",
                        new int[]{8, 8},
                        8,
                        new int[]{0, 1}
                ),
                new TestCase(
                        "Two elements: First matches target",
                        new int[]{8, 9},
                        8,
                        new int[]{0, 0}
                ),
                new TestCase(
                        "Two elements: Second matches target",
                        new int[]{7, 8},
                        8,
                        new int[]{1, 1}
                ),
                new TestCase(
                        "All elements identical & match target",
                        new int[]{8, 8, 8, 8, 8},
                        8,
                        new int[]{0, 4}
                ),
                new TestCase(
                        "Target smaller than all elements",
                        new int[]{5, 6, 7},
                        4,
                        new int[]{-1, -1}
                ),
                new TestCase(
                        "Target larger than all elements",
                        new int[]{5, 6, 7},
                        8,
                        new int[]{-1, -1}
                ),
                new TestCase(
                        "Array with negative numbers",
                        new int[]{-10, -5, -5, -5, 0, 3},
                        -5,
                        new int[]{1, 3}
                ),
                new TestCase(
                        "Extreme constraint values (-10^9 and +10^9)",
                        new int[]{-1000000000, 1000000000},
                        1000000000,
                        new int[]{1, 1}
                )
        };

        System.out.println("=========================================================================================================");
        System.out.printf("%-5s | %-44s | %-10s | %-10s | %-10s | %-10s | %-6s%n",
                "Test#", "Description", "Expected", "User", "Unified", "Candidate", "Status");
        System.out.println("=========================================================================================================");

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : testCases) {
            int[] resUser = searchRangeUser(tc.nums, tc.target);
            int[] resUnified = searchRangeUnified(tc.nums, tc.target);
            int[] resCand = searchRangeCandidate(tc.nums, tc.target);
            int[] resLinear = searchRangeLinear(tc.nums, tc.target);

            boolean match = Arrays.equals(resUser, tc.expected)
                    && Arrays.equals(resUnified, tc.expected)
                    && Arrays.equals(resCand, tc.expected)
                    && Arrays.equals(resLinear, tc.expected);

            String status = match ? "[PASS]" : "[FAIL]";
            if (match) passed++;

            System.out.printf("#%-4d | %-44s | %-10s | %-10s | %-10s | %-10s | %s%n",
                    testIndex++,
                    tc.description.length() > 44 ? tc.description.substring(0, 41) + "..." : tc.description,
                    Arrays.toString(tc.expected),
                    Arrays.toString(resUser),
                    Arrays.toString(resUnified),
                    Arrays.toString(resCand),
                    status);

            if (!match) {
                System.err.printf("   MISMATCH in '%s': expected=%s, user=%s, unified=%s, cand=%s, linear=%s%n",
                        tc.description, Arrays.toString(tc.expected), Arrays.toString(resUser),
                        Arrays.toString(resUnified), Arrays.toString(resCand), Arrays.toString(resLinear));
            }
        }

        System.out.println("=========================================================================================================");
        System.out.printf(" SUMMARY: %d / %d Tests Passed%n", passed, testCases.length);
        System.out.println("=========================================================================================================");

        // Run interactive visual trace on Example 1
        searchRangeWithTrace(new int[]{5, 7, 7, 8, 8, 10}, 8);
    }
}
