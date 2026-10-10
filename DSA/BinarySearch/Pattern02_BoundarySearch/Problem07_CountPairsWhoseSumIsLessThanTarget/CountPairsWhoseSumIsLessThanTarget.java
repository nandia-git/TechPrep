import java.util.*;

/**
 * ============================================================================
 * Problem 23: Count Pairs Whose Sum is Less than Target (LeetCode 2824)
 * ============================================================================
 *
 * Given a 0-indexed integer list nums of length n and an integer target,
 * return the number of pairs (i, j) where 0 <= i < j < n and nums[i] + nums[j] < target.
 *
 * Implementations included:
 * 1. countPairsUserBS: User's Binary Search approach using exists() finding LAST TRUE (< target - val)
 * 2. countPairsTwoPointers: Globally Optimal Two-Pointer approach (O(n log n) sort + O(n) scan)
 * 3. countPairsCleanBS: Clean Binary Search approach (O(n log n) sort + n * O(log n) BS)
 * 4. countPairsBruteForce: O(n^2) Double Loop baseline
 * 5. countPairsPrimitiveTwoPointers: High-performance int[] with zero boxing & cache locality
 * 6. countPairsWithTrace: Step-by-step console visualization of both Two-Pointer and Binary Search
 * ============================================================================
 */
public class CountPairsWhoseSumIsLessThanTarget {

    // -------------------------------------------------------------------------
    // Approach 1: User's Binary Search Solution
    // -------------------------------------------------------------------------
    public static int countPairsUserBS(List<Integer> nums, int target) {
        // Defensive copy so input is not mutated unexpectedly across tests
        List<Integer> copy = new ArrayList<>(nums);
        Collections.sort(copy);

        int count = 0;
        for (int i = 0; i < copy.size() - 1; i++) {
            int val = copy.get(i);
            int val2 = target - val;
            int e = exists(val2, i + 1, copy);
            if (e != -1) {
                count += e - i;
            }
        }
        return count;
    }

    public static int exists(int val, int idx, List<Integer> nums) {
        int low = idx;
        int high = nums.size() - 1;

        // find last value < val: T T T [T] F F -> Last true
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums.get(mid) >= val) high = mid - 1;
            else low = mid + 1;
        }

        return high;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Globally Optimal Two Pointers (O(n log n) Sort + O(n) Scan)
    // -------------------------------------------------------------------------
    public static int countPairsTwoPointers(List<Integer> nums, int target) {
        List<Integer> copy = new ArrayList<>(nums);
        Collections.sort(copy);

        int count = 0;
        int left = 0;
        int right = copy.size() - 1;

        while (left < right) {
            if (copy.get(left) + copy.get(right) < target) {
                // If sum is < target, every pair (left, left+1)...(left, right) is valid
                count += (right - left);
                left++;
            } else {
                // Sum too large or equal: decrement right to reduce sum
                right--;
            }
        }
        return count;
    }

    // -------------------------------------------------------------------------
    // Approach 3: Clean Binary Search (Upper Bound of Valid Index)
    // -------------------------------------------------------------------------
    public static int countPairsCleanBS(List<Integer> nums, int target) {
        List<Integer> copy = new ArrayList<>(nums);
        Collections.sort(copy);

        int count = 0;
        int n = copy.size();

        for (int i = 0; i < n - 1; i++) {
            int required = target - copy.get(i);
            // Binary search for the last index j in [i + 1, n - 1] where copy.get(j) < required
            int low = i + 1, high = n - 1;
            int lastValid = -1;

            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (copy.get(mid) < required) {
                    lastValid = mid;  // candidate found, try going further right
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }

            if (lastValid != -1) {
                count += (lastValid - i);
            }
        }
        return count;
    }

    // -------------------------------------------------------------------------
    // Approach 4: Brute Force Baseline (O(n^2))
    // -------------------------------------------------------------------------
    public static int countPairsBruteForce(List<Integer> nums, int target) {
        int count = 0;
        int n = nums.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (nums.get(i) + nums.get(j) < target) {
                    count++;
                }
            }
        }
        return count;
    }

    // -------------------------------------------------------------------------
    // Approach 5: Primitive int[] Two Pointers (Zero Boxing & Cache Locality)
    // -------------------------------------------------------------------------
    public static int countPairsPrimitiveTwoPointers(List<Integer> nums, int target) {
        int n = nums.size();
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = nums.get(i); // unbox Integer to primitive int
        }

        // Uses Dual-Pivot Quicksort directly on contiguous primitive array
        Arrays.sort(arr);

        int count = 0;
        int left = 0;
        int right = n - 1;

        while (left < right) {
            if (arr[left] + arr[right] < target) {
                count += (right - left);
                left++;
            } else {
                right--;
            }
        }
        return count;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper: Demonstrates Step-by-Step Execution
    // -------------------------------------------------------------------------
    public static void countPairsWithTrace(List<Integer> nums, int target) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE VISUALIZATION");
        System.out.println(" Input List : " + nums);
        System.out.println(" Target     : " + target);
        System.out.println("=======================================================");

        List<Integer> sorted = new ArrayList<>(nums);
        Collections.sort(sorted);
        System.out.println(" Sorted List: " + sorted);

        System.out.println("\n--- [1] Two-Pointer Execution ---");
        int left = 0;
        int right = sorted.size() - 1;
        int tpCount = 0;
        int step = 1;

        while (left < right) {
            int sum = sorted.get(left) + sorted.get(right);
            System.out.printf(" Step %2d: left=%d (val=%d), right=%d (val=%d) -> sum=%d ",
                    step++, left, sorted.get(left), right, sorted.get(right), sum);

            if (sum < target) {
                int pairsAdded = right - left;
                tpCount += pairsAdded;
                System.out.printf("[< target] Valid! Add (right - left) = %d pairs. New Total: %d. Advance left -> %d%n",
                        pairsAdded, tpCount, left + 1);
                left++;
            } else {
                System.out.printf("[>= target] Too large/equal! Decrement right -> %d%n", right - 1);
                right--;
            }
        }
        System.out.println(" Two Pointers Final Count: " + tpCount);

        System.out.println("\n--- [2] Binary Search Execution per Index i ---");
        int bsCount = 0;
        for (int i = 0; i < sorted.size() - 1; i++) {
            int val = sorted.get(i);
            int needed = target - val;
            int lastIndex = exists(needed, i + 1, sorted);
            int pairsFromI = (lastIndex >= i + 1) ? (lastIndex - i) : 0;
            bsCount += pairsFromI;
            System.out.printf(" Index i=%d (val=%2d): Need val2 < %2d in range [%d..%d]. Last valid index=%2d -> Added %d pairs (Total: %d)%n",
                    i, val, needed, i + 1, sorted.size() - 1, lastIndex, pairsFromI, bsCount);
        }
        System.out.println(" Binary Search Final Count: " + bsCount);
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Test Case Container
    // -------------------------------------------------------------------------
    static class TestCase {
        String description;
        List<Integer> nums;
        int target;
        int expected;

        TestCase(String description, List<Integer> nums, int target, int expected) {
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
        List<TestCase> testCases = Arrays.asList(
                new TestCase(
                        "LeetCode Example 1: Standard mixed array",
                        Arrays.asList(-1, 1, 2, 3, 1),
                        2,
                        3
                ),
                new TestCase(
                        "LeetCode Example 2: Negative and positive mix",
                        Arrays.asList(-6, 2, 5, -2, -7, -1, 3),
                        -2,
                        10
                ),
                new TestCase(
                        "Single element array (n=1): No pair possible",
                        Arrays.asList(5),
                        10,
                        0
                ),
                new TestCase(
                        "Two elements: Valid pair",
                        Arrays.asList(1, 2),
                        5,
                        1
                ),
                new TestCase(
                        "Two elements: Sum equals target (not strictly less)",
                        Arrays.asList(2, 3),
                        5,
                        0
                ),
                new TestCase(
                        "Two elements: Sum strictly greater than target",
                        Arrays.asList(3, 4),
                        5,
                        0
                ),
                new TestCase(
                        "All elements identical & all pairs valid",
                        Arrays.asList(1, 1, 1, 1),
                        10,
                        6 // 4 * 3 / 2 = 6
                ),
                new TestCase(
                        "All elements identical & no pairs valid",
                        Arrays.asList(5, 5, 5),
                        2,
                        0
                ),
                new TestCase(
                        "All negative numbers",
                        Arrays.asList(-10, -5, -3, -1),
                        -7,
                        4 // (-10,-5)=-15, (-10,-3)=-13, (-10,-1)=-11, (-5,-3)=-8
                ),
                new TestCase(
                        "Array containing zeroes",
                        Arrays.asList(-2, 0, 1, 3),
                        2,
                        4 // (-2,0), (-2,1), (-2,3), (0,1)
                ),
                new TestCase(
                        "Heavy duplicates with negative values",
                        Arrays.asList(-2, -2, 2, 2),
                        1,
                        5 // (-2,-2), (-2,2)x4 = 5
                ),
                new TestCase(
                        "Target at boundary of sums",
                        Arrays.asList(1, 2, 3, 4),
                        5,
                        2 // (1,2)=3, (1,3)=4. (1,4)=5 (excluded), (2,3)=5 (excluded)
                ),
                new TestCase(
                        "Min/Max constraints (-50 to +50)",
                        Arrays.asList(-50, -25, 0, 25, 50),
                        0,
                        4 // (-50,-25), (-50,0), (-50,25), (-25,0)
                )
        );

        System.out.println("===================================================================================================");
        System.out.printf("%-5s | %-38s | %-8s | %-8s | %-8s | %-8s | %-8s | %-6s%n",
                "Test#", "Description", "Expected", "UserBS", "TwoPoint", "CleanBS", "PrimTP", "Status");
        System.out.println("===================================================================================================");

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : testCases) {
            int resUser = countPairsUserBS(tc.nums, tc.target);
            int resTP = countPairsTwoPointers(tc.nums, tc.target);
            int resCleanBS = countPairsCleanBS(tc.nums, tc.target);
            int resPrimTP = countPairsPrimitiveTwoPointers(tc.nums, tc.target);
            int resBF = countPairsBruteForce(tc.nums, tc.target);

            boolean matchExpected = (resUser == tc.expected)
                    && (resTP == tc.expected)
                    && (resCleanBS == tc.expected)
                    && (resPrimTP == tc.expected)
                    && (resBF == tc.expected);

            String status = matchExpected ? "[PASS]" : "[FAIL]";
            if (matchExpected) passed++;

            System.out.printf("#%-4d | %-38s | %-8d | %-8d | %-8d | %-8d | %-8d | %s%n",
                    testIndex++,
                    tc.description.length() > 38 ? tc.description.substring(0, 35) + "..." : tc.description,
                    tc.expected,
                    resUser,
                    resTP,
                    resCleanBS,
                    resPrimTP,
                    status);

            if (!matchExpected) {
                System.err.printf("   MISMATCH in test '%s': expected=%d, userBS=%d, twoPointers=%d, cleanBS=%d, primTP=%d, bruteForce=%d%n",
                        tc.description, tc.expected, resUser, resTP, resCleanBS, resPrimTP, resBF);
            }
        }

        System.out.println("===================================================================================================");
        System.out.printf(" SUMMARY: %d / %d Tests Passed%n", passed, testCases.size());
        System.out.println("===================================================================================================");

        // Run interactive visual trace on Example 1 and Example 2
        countPairsWithTrace(Arrays.asList(-1, 1, 2, 3, 1), 2);
    }
}
