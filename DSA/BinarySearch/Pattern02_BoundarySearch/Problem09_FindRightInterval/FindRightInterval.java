import java.util.*;

/**
 * ============================================================================
 * Problem 09: Find Right Interval (LeetCode 436)
 * ============================================================================
 *
 * Given an array of intervals [start_i, end_i] with unique start_i,
 * find the interval j with start_j >= end_i and start_j minimized.
 * Return array of right interval indices (-1 if none exists).
 *
 * Implementations included:
 * 1. findRightIntervalUserBS: User's Binary Search on sorted (start, index) array
 * 2. findRightIntervalTreeMap: Java TreeMap ceilingEntry idiomatic lookup
 * 3. findRightIntervalTwoPointers: Two Pointers scan after dual sorting starts and ends
 * 4. findRightIntervalBruteForce: O(n^2) Double Loop baseline
 * 5. findRightIntervalWithTrace: Step-by-step console visualization
 * ============================================================================
 */
public class FindRightInterval {

    // -------------------------------------------------------------------------
    // Approach 1: User's Binary Search Solution
    // -------------------------------------------------------------------------
    public static int[] findRightIntervalUserBS(int[][] intervals) {
        int n = intervals.length;
        int[] ans = new int[n];
        int[][] index = new int[n][2];

        for (int i = 0; i < n; i++) {
            index[i][0] = intervals[i][0];
            index[i][1] = i;
        }

        Arrays.sort(index, (a, b) -> Integer.compare(a[0], b[0]));

        for (int i = 0; i < n; i++) {
            int target = intervals[i][1];
            int low = 0;
            int high = n;

            // First True: index[mid][0] >= target
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (index[mid][0] < target) low = mid + 1;
                else high = mid;
            }

            ans[i] = (high == n) ? -1 : index[high][1];
        }

        return ans;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Java TreeMap ceilingEntry (Idiomatic Java)
    // -------------------------------------------------------------------------
    public static int[] findRightIntervalTreeMap(int[][] intervals) {
        int n = intervals.length;
        TreeMap<Integer, Integer> map = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            map.put(intervals[i][0], i);
        }

        int[] ans = new int[n];
        for (int i = 0; i < n; i++) {
            Map.Entry<Integer, Integer> entry = map.ceilingEntry(intervals[i][1]);
            ans[i] = (entry == null) ? -1 : entry.getValue();
        }

        return ans;
    }

    // -------------------------------------------------------------------------
    // Approach 3: Two Pointers with Dual Sorting (Amortized O(n) scan)
    // -------------------------------------------------------------------------
    public static int[] findRightIntervalTwoPointers(int[][] intervals) {
        int n = intervals.length;
        int[][] starts = new int[n][2];
        int[][] ends = new int[n][2];

        for (int i = 0; i < n; i++) {
            starts[i][0] = intervals[i][0];
            starts[i][1] = i;
            ends[i][0] = intervals[i][1];
            ends[i][1] = i;
        }

        Arrays.sort(starts, (a, b) -> Integer.compare(a[0], b[0]));
        Arrays.sort(ends, (a, b) -> Integer.compare(a[0], b[0]));

        int[] ans = new int[n];
        int startIdx = 0;

        for (int i = 0; i < n; i++) {
            int endVal = ends[i][0];
            int originalIdx = ends[i][1];

            // Advance start pointer until starts[startIdx] >= endVal
            while (startIdx < n && starts[startIdx][0] < endVal) {
                startIdx++;
            }

            ans[originalIdx] = (startIdx == n) ? -1 : starts[startIdx][1];
        }

        return ans;
    }

    // -------------------------------------------------------------------------
    // Approach 4: Brute Force Baseline (O(n^2))
    // -------------------------------------------------------------------------
    public static int[] findRightIntervalBruteForce(int[][] intervals) {
        int n = intervals.length;
        int[] ans = new int[n];

        for (int i = 0; i < n; i++) {
            int minStart = Integer.MAX_VALUE;
            int minIdx = -1;

            for (int j = 0; j < n; j++) {
                if (intervals[j][0] >= intervals[i][1] && intervals[j][0] < minStart) {
                    minStart = intervals[j][0];
                    minIdx = j;
                }
            }
            ans[i] = minIdx;
        }

        return ans;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper: Demonstrates Step-by-Step Execution
    // -------------------------------------------------------------------------
    public static void findRightIntervalWithTrace(int[][] intervals) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE VISUALIZATION FOR LC 436 (FIND RIGHT INTERVAL)");
        System.out.println(" Original Intervals: " + Arrays.deepToString(intervals));
        System.out.println("=======================================================");

        int n = intervals.length;
        int[][] sortedStarts = new int[n][2];
        for (int i = 0; i < n; i++) {
            sortedStarts[i][0] = intervals[i][0];
            sortedStarts[i][1] = i;
        }
        Arrays.sort(sortedStarts, (a, b) -> Integer.compare(a[0], b[0]));

        System.out.print(" Sorted Starts with original indices: [");
        for (int i = 0; i < n; i++) {
            System.out.printf("(start=%d, origIdx=%d)%s",
                    sortedStarts[i][0], sortedStarts[i][1], (i < n - 1 ? ", " : ""));
        }
        System.out.println("]\n");

        int[] ans = new int[n];
        for (int i = 0; i < n; i++) {
            int target = intervals[i][1];
            System.out.printf(" Query Interval #%d: [%d, %d] -> Looking for min start >= %d%n",
                    i, intervals[i][0], intervals[i][1], target);

            int low = 0, high = n;
            int step = 1;
            while (low < high) {
                int mid = low + (high - low) / 2;
                int candidateStart = sortedStarts[mid][0];
                boolean condition = candidateStart >= target;
                System.out.printf("   Step %d: low=%d, high=%d | mid=%d (start=%d) -> start >= %d is %b",
                        step++, low, high, mid, candidateStart, target, condition);

                if (candidateStart < target) {
                    System.out.println(" -> search right (low = mid + 1)");
                    low = mid + 1;
                } else {
                    System.out.println(" -> candidate valid, search left (high = mid)");
                    high = mid;
                }
            }

            if (high == n) {
                System.out.printf("   => No start >= %d found. Result: -1%n%n", target);
                ans[i] = -1;
            } else {
                int foundOriginalIdx = sortedStarts[high][1];
                System.out.printf("   => Found right interval: start=%d (original index #%d). Result: %d%n%n",
                        sortedStarts[high][0], foundOriginalIdx, foundOriginalIdx);
                ans[i] = foundOriginalIdx;
            }
        }

        System.out.println(" Final Answer Array: " + Arrays.toString(ans));
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Test Case Container
    // -------------------------------------------------------------------------
    static class TestCase {
        String description;
        int[][] intervals;
        int[] expected;

        TestCase(String description, int[][] intervals, int[] expected) {
            this.description = description;
            this.intervals = intervals;
            this.expected = expected;
        }
    }

    // -------------------------------------------------------------------------
    // Main Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        TestCase[] testCases = new TestCase[]{
                new TestCase(
                        "LeetCode Example 1: Single interval",
                        new int[][]{{1, 2}},
                        new int[]{-1}
                ),
                new TestCase(
                        "LeetCode Example 2: Three unsorted intervals",
                        new int[][]{{3, 4}, {2, 3}, {1, 2}},
                        new int[]{-1, 0, 1}
                ),
                new TestCase(
                        "LeetCode Example 3: Partial right intervals",
                        new int[][]{{1, 4}, {2, 3}, {3, 4}},
                        new int[]{-1, 2, -1}
                ),
                new TestCase(
                        "Point interval: start equals end (self-match)",
                        new int[][]{{1, 1}, {3, 4}},
                        new int[]{0, -1}
                ),
                new TestCase(
                        "Two intervals where interval 0 is right for interval 1",
                        new int[][]{{2, 2}, {1, 2}},
                        new int[]{0, 0}
                ),
                new TestCase(
                        "Strictly non-overlapping chain of intervals",
                        new int[][]{{1, 2}, {3, 4}, {5, 6}},
                        new int[]{1, 2, -1}
                ),
                new TestCase(
                        "Nested intervals: large interval encapsulates smaller ones",
                        new int[][]{{1, 10}, {2, 3}, {4, 5}},
                        new int[]{-1, 2, -1}
                ),
                new TestCase(
                        "All intervals end beyond largest start",
                        new int[][]{{1, 10}, {2, 10}, {3, 10}},
                        new int[]{-1, -1, -1}
                ),
                new TestCase(
                        "Negative coordinate values",
                        new int[][]{{-4, -2}, {-3, -1}, {-1, 2}},
                        new int[]{2, 2, -1}
                ),
                new TestCase(
                        "Large spread coordinates across zero",
                        new int[][]{{-1000000, -500000}, {0, 100000}, {500000, 1000000}},
                        new int[]{1, 2, -1}
                ),
                new TestCase(
                        "Exact touching endpoints at boundaries",
                        new int[][]{{1, 3}, {3, 5}},
                        new int[]{1, -1}
                )
        };

        System.out.println("=========================================================================================================");
        System.out.printf("%-5s | %-42s | %-12s | %-12s | %-12s | %-6s%n",
                "Test#", "Description", "Expected", "UserBS", "TreeMap", "Status");
        System.out.println("=========================================================================================================");

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : testCases) {
            int[] resUser = findRightIntervalUserBS(tc.intervals);
            int[] resMap = findRightIntervalTreeMap(tc.intervals);
            int[] resTP = findRightIntervalTwoPointers(tc.intervals);
            int[] resBF = findRightIntervalBruteForce(tc.intervals);

            boolean match = Arrays.equals(resUser, tc.expected)
                    && Arrays.equals(resMap, tc.expected)
                    && Arrays.equals(resTP, tc.expected)
                    && Arrays.equals(resBF, tc.expected);

            String status = match ? "[PASS]" : "[FAIL]";
            if (match) passed++;

            System.out.printf("#%-4d | %-42s | %-12s | %-12s | %-12s | %s%n",
                    testIndex++,
                    tc.description.length() > 42 ? tc.description.substring(0, 39) + "..." : tc.description,
                    Arrays.toString(tc.expected),
                    Arrays.toString(resUser),
                    Arrays.toString(resMap),
                    status);

            if (!match) {
                System.err.printf("   MISMATCH in '%s': expected=%s, user=%s, treeMap=%s, twoPointers=%s, bruteForce=%s%n",
                        tc.description, Arrays.toString(tc.expected), Arrays.toString(resUser),
                        Arrays.toString(resMap), Arrays.toString(resTP), Arrays.toString(resBF));
            }
        }

        System.out.println("=========================================================================================================");
        System.out.printf(" SUMMARY: %d / %d Tests Passed%n", passed, testCases.length);
        System.out.println("=========================================================================================================");

        // Run interactive visual trace on Example 2
        findRightIntervalWithTrace(new int[][]{{3, 4}, {2, 3}, {1, 2}});
    }
}
