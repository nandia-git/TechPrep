import java.util.*;

/**
 * ============================================================================
 * Problem 12: Find K Closest Elements (LeetCode 658)
 * ============================================================================
 *
 * Given a sorted integer array arr, two integers k and x, return the k
 * closest integers to x in the array. The result must also be sorted in ascending order.
 *
 * An integer a is closer to x than an integer b if:
 * 1. |a - x| < |b - x|, or
 * 2. |a - x| == |b - x| and a < b
 *
 * Implementations included:
 * 1. findClosestElementsUser: User's BS Anchor + Two-Pointer Deque Expansion (O(log n + k))
 * 2. findClosestElementsOptimal: Binary Search on Window Left Index (O(log(n - k) + k))
 * 3. findClosestElementsShrink: Shrink Two Pointers from boundaries (O(n - k))
 * 4. findClosestElementsWithTrace: Visual trace comparing window candidate endpoints
 * ============================================================================
 */
public class FindKClosestElements {

    // -------------------------------------------------------------------------
    // Approach 1: User's BS Anchor + Two-Pointer Deque Expansion (O(log n + k))
    // -------------------------------------------------------------------------
    public static List<Integer> findClosestElementsUser(int[] arr, int k, int x) {
        int n = arr.length;
        Deque<Integer> deque = new ArrayDeque<>();
        int idx = findSpot(x, arr); // First index where arr[idx] >= x
        int pt1 = idx;
        int pt2 = idx;
        int count = 0;

        if (idx != -1 && idx != n && arr[idx] == x) {
            deque.addFirst(arr[idx]);
            count++;
            pt1--;
            pt2++;
        } else {
            pt1--;
        }

        while (count < k) {
            // Out-of-bounds sentinels: array values are in [-10^4, 10^4]
            int left = pt1 < 0 ? -100000 : arr[pt1];
            int right = pt2 >= n ? 100000 : arr[pt2];

            if ((x - left) <= (right - x)) {
                deque.addFirst(left);
                pt1--;
            } else {
                deque.addLast(right);
                pt2++;
            }
            count++;
        }

        return new ArrayList<>(deque);
    }

    private static int findSpot(int x, int[] arr) {
        int low = 0;
        int high = arr.length;

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] < x) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return high;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Binary Search on Window Left Index (Optimal: O(log(n - k) + k))
    // -------------------------------------------------------------------------
    public static List<Integer> findClosestElementsOptimal(int[] arr, int k, int x) {
        int low = 0;
        int high = arr.length - k; // The window [i, i + k - 1] must start in [0, n - k]

        while (low < high) {
            int mid = low + (high - low) / 2;
            // Compare candidate window start arr[mid] with excluded element arr[mid + k]
            if (x - arr[mid] > arr[mid + k] - x) {
                // arr[mid + k] is strictly closer to x than arr[mid]; window must shift right
                low = mid + 1;
            } else {
                // arr[mid] is closer or tied with arr[mid + k]; mid could still be optimal
                high = mid;
            }
        }

        List<Integer> result = new ArrayList<>(k);
        for (int i = low; i < low + k; i++) {
            result.add(arr[i]);
        }
        return result;
    }

    // -------------------------------------------------------------------------
    // Approach 3: Shrink Two Pointers from array boundaries (O(n - k))
    // -------------------------------------------------------------------------
    public static List<Integer> findClosestElementsShrink(int[] arr, int k, int x) {
        int left = 0;
        int right = arr.length - 1;

        // Shrink the window until its length equals k
        while (right - left + 1 > k) {
            if (Math.abs(arr[left] - x) > Math.abs(arr[right] - x)) {
                left++;
            } else {
                // When distances are equal, tie-breaker favors smaller element arr[left], so drop right
                right--;
            }
        }

        List<Integer> result = new ArrayList<>(k);
        for (int i = left; i <= right; i++) {
            result.add(arr[i]);
        }
        return result;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper: Step-by-Step Visualization of Optimal Binary Search
    // -------------------------------------------------------------------------
    public static void findClosestElementsWithTrace(int[] arr, int k, int x) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: BINARY SEARCH ON WINDOW LEFT INDEX");
        System.out.printf(" Array: %s, k = %d, x = %d%n", Arrays.toString(arr), k, x);
        System.out.println("=======================================================");

        int low = 0;
        int high = arr.length - k;
        System.out.printf(" Search Space for window start: [0, %d]%n", high);
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            int leftElem = arr[mid];
            int rightElem = arr[mid + k];
            int distLeft = x - leftElem;
            int distRight = rightElem - x;
            boolean shiftRight = distLeft > distRight;

            System.out.printf(" Step %d: [low=%d, high=%d] -> mid=%d%n", step++, low, high, mid);
            System.out.printf("   Compare: arr[mid]=%d vs arr[mid+k]=%d%n", leftElem, rightElem);
            System.out.printf("   dist(x - arr[mid]) = %d | dist(arr[mid+k] - x) = %d%n", distLeft, distRight);
            System.out.printf("   Shift Right (distLeft > distRight)? %b -> ", shiftRight);

            if (shiftRight) {
                low = mid + 1;
                System.out.printf("low updated to %d%n", low);
            } else {
                high = mid;
                System.out.printf("high updated to %d%n", high);
            }
        }

        System.out.println("-------------------------------------------------------");
        System.out.printf(" Converged Window Start Index: %d%n", low);
        List<Integer> window = new ArrayList<>();
        for (int i = low; i < low + k; i++) {
            window.add(arr[i]);
        }
        System.out.printf(" Result Subarray: %s%n", window);
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: LC 658 (FIND K CLOSEST ELEMENTS)");
        System.out.println("========================================================");

        // Visual Trace Demo
        findClosestElementsWithTrace(new int[]{1, 2, 3, 4, 5}, 4, 3);
        findClosestElementsWithTrace(new int[]{0, 1, 1, 1, 2, 3, 6, 7, 8, 9}, 9, 4);

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Target in middle with ties",
                    new int[]{1, 2, 3, 4, 5}, 4, 3, Arrays.asList(1, 2, 3, 4)),
            new TestCase("Example 2: Target smaller than all elements",
                    new int[]{1, 1, 2, 3, 4, 5}, 4, -1, Arrays.asList(1, 1, 2, 3)),
            new TestCase("Target larger than all elements",
                    new int[]{1, 2, 3, 4, 5}, 3, 10, Arrays.asList(3, 4, 5)),
            new TestCase("Target strictly smaller negative",
                    new int[]{10, 20, 30, 40}, 2, -5, Arrays.asList(10, 20)),
            new TestCase("k equals array length (entire array)",
                    new int[]{1, 2, 3}, 3, 2, Arrays.asList(1, 2, 3)),
            new TestCase("k = 1 single closest element",
                    new int[]{1, 2, 3, 10, 20}, 1, 9, Arrays.asList(10)),
            new TestCase("Exact tie-breaker favors smaller value",
                    new int[]{1, 3}, 1, 2, Arrays.asList(1)),
            new TestCase("Multiple duplicates with wide window",
                    new int[]{0, 1, 1, 1, 2, 3, 6, 7, 8, 9}, 9, 4, Arrays.asList(0, 1, 1, 1, 2, 3, 6, 7, 8)),
            new TestCase("Negative and positive values",
                    new int[]{-10, -5, 0, 5, 10}, 3, 1, Arrays.asList(-5, 0, 5)),
            new TestCase("All elements identical",
                    new int[]{1, 1, 1, 1, 1}, 3, 1, Arrays.asList(1, 1, 1)),
            new TestCase("Single element array with different target",
                    new int[]{5}, 1, 10, Arrays.asList(5)),
            new TestCase("Single element array with exact target",
                    new int[]{5}, 1, 5, Arrays.asList(5)),
            new TestCase("Large numbers with close distance",
                    new int[]{-10000, -5000, 0, 5000, 10000}, 2, 6000, Arrays.asList(5000, 10000))
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            List<Integer> resUser = findClosestElementsUser(tc.arr.clone(), tc.k, tc.x);
            List<Integer> resOptimal = findClosestElementsOptimal(tc.arr.clone(), tc.k, tc.x);
            List<Integer> resShrink = findClosestElementsShrink(tc.arr.clone(), tc.k, tc.x);

            boolean passUser = resUser.equals(tc.expected);
            boolean passOptimal = resOptimal.equals(tc.expected);
            boolean passShrink = resShrink.equals(tc.expected);
            boolean allPassed = passUser && passOptimal && passShrink;

            if (allPassed) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s%n", testIndex, tc.name);
            } else {
                System.out.printf(" [FAIL] Test %02d: %s%n", testIndex, tc.name);
                System.out.printf("        Expected: %s%n", tc.expected);
                System.out.printf("        User:     %s (pass=%b)%n", resUser, passUser);
                System.out.printf("        Optimal:  %s (pass=%b)%n", resOptimal, passOptimal);
                System.out.printf("        Shrink:   %s (pass=%b)%n", resShrink, passShrink);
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
        int[] arr;
        int k;
        int x;
        List<Integer> expected;

        TestCase(String name, int[] arr, int k, int x, List<Integer> expected) {
            this.name = name;
            this.arr = arr;
            this.k = k;
            this.x = x;
            this.expected = expected;
        }
    }
}
