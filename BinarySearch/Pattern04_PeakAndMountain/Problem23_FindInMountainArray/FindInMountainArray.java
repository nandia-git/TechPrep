import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * ============================================================================
 * Problem 23: Find in Mountain Array (LeetCode 1095 - Hard)
 * ============================================================================
 *
 * Given a mountain array mountainArr, return the minimum index such that
 * mountainArr.get(index) == target. If such an index does not exist, return -1.
 *
 * Constraints & Rules:
 * - 3 <= mountainArr.length() <= 10^4
 * - 0 <= target, mountainArr.get(index) <= 10^9
 * - At most 100 calls to mountainArr.get(index).
 *
 * Implementations included:
 * 1. findInMountainArrayUser: User's HashMap Cached Tri-Phase Binary Search
 * 2. findInMountainArrayCanonical: Canonical Tri-Phase with Memoized Accessor
 * 3. findInMountainArrayWithTrace: Step-by-step visual tracer with call audits
 * ============================================================================
 */
public class FindInMountainArray {

    // -------------------------------------------------------------------------
    // MountainArray Interface & Mock Test Harness
    // -------------------------------------------------------------------------
    public interface MountainArray {
        int get(int index);
        int length();
    }

    public static class MockMountainArray implements MountainArray {
        private final int[] arr;
        private int callCount;

        public MockMountainArray(int[] arr) {
            this.arr = arr.clone();
            this.callCount = 0;
        }

        @Override
        public int get(int index) {
            callCount++;
            if (index < 0 || index >= arr.length) {
                throw new IndexOutOfBoundsException("Index " + index + " out of bounds for length " + arr.length);
            }
            if (callCount > 100) {
                throw new IllegalStateException("Call budget exceeded: " + callCount + " calls (limit is 100)!");
            }
            return arr[index];
        }

        @Override
        public int length() {
            return arr.length;
        }

        public int getCallCount() {
            return callCount;
        }

        public void resetCallCount() {
            callCount = 0;
        }
    }

    // -------------------------------------------------------------------------
    // Approach 1: User's HashMap Cached Tri-Phase Binary Search
    // -------------------------------------------------------------------------
    public static int findInMountainArrayUser(int target, MountainArray mountainArr) {
        int n = mountainArr.length();
        Map<Integer, Integer> map = new HashMap<>();

        // Phase 1: Find peak index
        int low = 1;
        int high = n - 2;

        while (low < high) {
            int mid = low + (high - low) / 2;
            int midValue = map.computeIfAbsent(mid, mountainArr::get);
            int midNextValue = map.computeIfAbsent(mid + 1, mountainArr::get);

            if (midValue < midNextValue) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        int peakIndex = high;

        // Phase 2: Check left slope [0, peakIndex] (Strictly Increasing)
        low = 0;
        high = peakIndex;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midValue = map.computeIfAbsent(mid, mountainArr::get);

            if (midValue == target) {
                return mid; // Minimum index guaranteed!
            } else if (midValue < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        // Phase 3: Check right slope [peakIndex + 1, n - 1] (Strictly Decreasing)
        low = peakIndex + 1;
        high = n - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midValue = map.computeIfAbsent(mid, mountainArr::get);

            if (midValue == target) {
                return mid;
            } else if (midValue > target) {
                low = mid + 1; // Downhill: larger value -> go right
            } else {
                high = mid - 1; // Downhill: smaller value -> go left
            }
        }

        return -1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Tri-Phase with Memoized Accessor
    // -------------------------------------------------------------------------
    public static int findInMountainArrayCanonical(int target, MountainArray mountainArr) {
        int n = mountainArr.length();
        Map<Integer, Integer> cache = new HashMap<>();

        // 1. Find Peak Index
        int peak = findPeak(mountainArr, cache, n);

        // 2. Search Ascending Slope [0, peak]
        int ascResult = binarySearchAscending(mountainArr, cache, 0, peak, target);
        if (ascResult != -1) {
            return ascResult; // Minimum index property satisfied
        }

        // 3. Search Descending Slope [peak + 1, n - 1]
        return binarySearchDescending(mountainArr, cache, peak + 1, n - 1, target);
    }

    private static int getVal(MountainArray mountainArr, Map<Integer, Integer> cache, int idx) {
        return cache.computeIfAbsent(idx, mountainArr::get);
    }

    private static int findPeak(MountainArray mountainArr, Map<Integer, Integer> cache, int n) {
        int low = 1;
        int high = n - 2;

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (getVal(mountainArr, cache, mid) < getVal(mountainArr, cache, mid + 1)) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }

    private static int binarySearchAscending(MountainArray mountainArr, Map<Integer, Integer> cache,
                                             int low, int high, int target) {
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int val = getVal(mountainArr, cache, mid);

            if (val == target) {
                return mid;
            } else if (val < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    private static int binarySearchDescending(MountainArray mountainArr, Map<Integer, Integer> cache,
                                              int low, int high, int target) {
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int val = getVal(mountainArr, cache, mid);

            if (val == target) {
                return mid;
            } else if (val > target) {
                low = mid + 1; // Downhill: smaller numbers are to the right
            } else {
                high = mid - 1; // Downhill: larger numbers are to the left
            }
        }
        return -1;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static int findInMountainArrayWithTrace(int target, MountainArray mountainArr) {
        System.out.println("\n  === TRACE: Searching for target " + target + " (Array Length: " + mountainArr.length() + ") ===");
        Map<Integer, Integer> cache = new HashMap<>();

        // Phase 1: Peak
        int low = 1, high = mountainArr.length() - 2;
        System.out.println("  [Phase 1: Finding Peak Index in [" + low + ", " + high + "]]");
        int step = 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            int vMid = cache.computeIfAbsent(mid, mountainArr::get);
            int vNext = cache.computeIfAbsent(mid + 1, mountainArr::get);
            System.out.printf("    Step %d: low=%d, high=%d, mid=%d | arr[%d]=%d, arr[%d]=%d -> %s%n",
                    step++, low, high, mid, mid, vMid, mid + 1, vNext,
                    (vMid < vNext) ? "Uphill -> low=" + (mid + 1) : "Downhill/Peak -> high=" + mid);
            if (vMid < vNext) low = mid + 1;
            else high = mid;
        }
        int peak = low;
        System.out.printf("  --> Peak detected at index %d (value = %d)%n", peak, cache.get(peak));

        // Phase 2: Ascending
        System.out.println("  [Phase 2: Binary Search on Ascending Slope [0, " + peak + "]]");
        low = 0;
        high = peak;
        step = 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int val = cache.computeIfAbsent(mid, mountainArr::get);
            System.out.printf("    Step %d: low=%d, high=%d, mid=%d | arr[%d]=%d vs target %d%n",
                    step++, low, high, mid, mid, val, target);
            if (val == target) {
                System.out.printf("    --> MATCH found on ascending slope at index %d!%n", mid);
                return mid;
            } else if (val < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        System.out.println("    --> Target not present on ascending slope.");

        // Phase 3: Descending
        System.out.println("  [Phase 3: Binary Search on Descending Slope [" + (peak + 1) + ", " + (mountainArr.length() - 1) + "]]");
        low = peak + 1;
        high = mountainArr.length() - 1;
        step = 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int val = cache.computeIfAbsent(mid, mountainArr::get);
            System.out.printf("    Step %d: low=%d, high=%d, mid=%d | arr[%d]=%d vs target %d%n",
                    step++, low, high, mid, mid, val, target);
            if (val == target) {
                System.out.printf("    --> MATCH found on descending slope at index %d!%n", mid);
                return mid;
            } else if (val > target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        System.out.println("    --> Target not found on descending slope. Result: -1");
        return -1;
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 23: Find in Mountain Array (LeetCode 1095)");
        System.out.println(" Verification Test Suite & API Call Budget Audit");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1 (Target appears on both slopes; return minimum index 2)
            new TestCase("LC Example 1: Target on both slopes (earliest returned)",
                new int[]{1, 2, 3, 4, 5, 3, 1}, 3, 2),

            // 2. LeetCode Example 2: Target absent
            new TestCase("LC Example 2: Target absent from mountain",
                new int[]{0, 1, 2, 4, 2, 1}, 3, -1),

            // 3. Peak itself is the target
            new TestCase("Peak is the target element",
                new int[]{1, 5, 2}, 5, 1),

            // 4. Target at index 0 (left boundary)
            new TestCase("Target at index 0 (left boundary)",
                new int[]{10, 20, 30, 25, 5}, 10, 0),

            // 5. Target at last index (right boundary)
            new TestCase("Target at last index (right boundary)",
                new int[]{1, 4, 6, 3, 0}, 0, 4),

            // 6. Target strictly on descending slope
            new TestCase("Target only on descending slope",
                new int[]{1, 5, 4, 3, 2}, 3, 3),

            // 7. Minimum mountain size N = 3
            new TestCase("Minimum mountain size (N = 3)",
                new int[]{1, 3, 2}, 2, 2),

            // 8. Target less than all elements
            new TestCase("Target strictly less than all elements",
                new int[]{5, 10, 8}, 1, -1),

            // 9. Target greater than peak
            new TestCase("Target strictly greater than peak summit",
                new int[]{1, 5, 2}, 99, -1),

            // 10. Steep left slope, long flat descent
            new TestCase("Steep left slope, extended descent",
                new int[]{1, 10, 9, 8, 7, 6, 5, 4, 3, 2}, 7, 4),

            // 11. Long ascent, steep right drop
            new TestCase("Extended ascent, steep right drop",
                new int[]{2, 3, 4, 5, 6, 7, 8, 9, 10, 1}, 8, 6),

            // 12. Large Mountain Array (N = 10,000) checking call budget <= 100
            buildLargeAscendingTest(10000, 5000, 2500, 2499, "Large mountain (N=10000), target on ascending slope"),

            // 13. Large Mountain Array (N = 10,000) target strictly on descending slope
            buildLargeDescendingTest(10000, 2000, 6000, 4500, "Large mountain (N=10000), target strictly on descending slope")
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            MockMountainArray mockUser = new MockMountainArray(tc.arr);
            MockMountainArray mockCanonical = new MockMountainArray(tc.arr);

            int userRes = findInMountainArrayUser(tc.target, mockUser);
            int canonicalRes = findInMountainArrayCanonical(tc.target, mockCanonical);

            boolean passUser = (userRes == tc.expected) && (mockUser.getCallCount() <= 100);
            boolean passCanonical = (canonicalRes == tc.expected) && (mockCanonical.getCallCount() <= 100);
            boolean pass = passUser && passCanonical;

            System.out.printf("Test %2d: %-58s%n", (i + 1), tc.description);
            System.out.printf("         Array Size: %d | Target: %d | Expected: %d%n",
                    tc.arr.length, tc.target, tc.expected);
            System.out.printf("         User:      res=%4d | calls=%2d / 100 -> %s%n",
                    userRes, mockUser.getCallCount(), passUser ? "[PASS]" : "[FAIL]");
            System.out.printf("         Canonical: res=%4d | calls=%2d / 100 -> %s%n",
                    canonicalRes, mockCanonical.getCallCount(), passCanonical ? "[PASS]" : "[FAIL]");

            if (pass) {
                passed++;
            } else {
                failed++;
                System.out.println("  >>> FAILED TEST CASE!");
            }
            System.out.println();
        }

        // Run visual trace on Test Case 1
        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (LC Example 1)");
        System.out.println("============================================================================");
        MockMountainArray traceMock = new MockMountainArray(new int[]{1, 2, 3, 4, 5, 3, 1});
        int traceResult = findInMountainArrayWithTrace(3, traceMock);
        System.out.println("  Final Trace Result: index " + traceResult + " (Total API Calls: " + traceMock.getCallCount() + ")");

        System.out.println("\n============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, failed, tests.length);
        System.out.println("============================================================================");

        if (failed > 0) {
            throw new RuntimeException(failed + " tests failed!");
        }
    }

    private static TestCase buildLargeAscendingTest(int size, int peakIdx, int target, int expectedIdx, String desc) {
        int[] arr = new int[size];
        for (int i = 0; i <= peakIdx; i++) {
            arr[i] = i + 1;
        }
        int val = arr[peakIdx] - 1;
        for (int i = peakIdx + 1; i < size; i++) {
            arr[i] = val--;
        }
        return new TestCase(desc, arr, target, expectedIdx);
    }

    private static TestCase buildLargeDescendingTest(int size, int peakIdx, int target, int expectedIdx, String desc) {
        int[] arr = new int[size];
        // Ascending slope [0, peakIdx]: 6500 .. 8500
        for (int i = 0; i <= peakIdx; i++) {
            arr[i] = 6500 + i;
        }
        // Descending slope [peakIdx + 1, size - 1]: 8499 .. 501
        for (int i = peakIdx + 1; i < size; i++) {
            arr[i] = 8500 - (i - peakIdx);
        }
        return new TestCase(desc, arr, target, expectedIdx);
    }

    private static class TestCase {
        String description;
        int[] arr;
        int target;
        int expected;

        TestCase(String description, int[] arr, int target, int expected) {
            this.description = description;
            this.arr = arr;
            this.target = target;
            this.expected = expected;
        }
    }
}
