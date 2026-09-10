import java.util.Arrays;

/**
 * ============================================================================
 * Problem 22: Peak Index in a Mountain Array (LeetCode 852)
 * ============================================================================
 *
 * Given a mountain array arr, return the index i such that:
 * arr[0] < arr[1] < ... < arr[i - 1] < arr[i] > arr[i + 1] > ... > arr[n - 1].
 * Must run in O(log n) time and O(1) space.
 *
 * Implementations included:
 * 1. peakIndexInMountainArrayUser: User's Bounded Search Space [1, n - 2] (O(log n))
 * 2. peakIndexInMountainArrayCanonical: Canonical First True [0, n - 1] (O(log n))
 * 3. peakIndexInMountainArrayWithTrace: Step-by-step visual trace helper
 * ============================================================================
 */
public class PeakIndexInAMountainArray {

    // -------------------------------------------------------------------------
    // Approach 1: User's Bounded Search Space [1, n - 2] (O(log n))
    // -------------------------------------------------------------------------
    public static int peakIndexInMountainArrayUser(int[] arr) {
        int low = 1;
        int high = arr.length - 2;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (arr[mid] > arr[mid - 1] && arr[mid] > arr[mid + 1]) {
                return mid; // Peak found
            } else if (arr[mid] < arr[mid + 1]) {
                low = mid + 1; // Climbing uphill
            } else {
                high = mid - 1; // Walking downhill
            }
        }

        return -1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical First True Solution (O(log n))
    // -------------------------------------------------------------------------
    public static int peakIndexInMountainArrayCanonical(int[] arr) {
        int low = 0;
        int high = arr.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (arr[mid] < arr[mid + 1]) {
                // Still climbing: peak is strictly to the right
                low = mid + 1;
            } else {
                // Descending: mid could be the summit itself
                high = mid;
            }
        }

        return low;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void peakIndexInMountainArrayWithTrace(int[] arr) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: PEAK INDEX IN MOUNTAIN ARRAY");
        System.out.printf(" Array: %s%n", Arrays.toString(arr));
        System.out.println("=======================================================");

        int low = 0;
        int high = arr.length - 1;
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            boolean climbing = arr[mid] < arr[mid + 1];

            System.out.printf(" Step %d: [low=%d, high=%d] -> mid=%d (val=%d), arr[mid+1]=%d%n",
                    step++, low, high, mid, arr[mid], arr[mid + 1]);

            if (climbing) {
                System.out.printf("   arr[mid] < arr[mid+1] (CLIMBING /) -> Peak is RIGHT: low = mid + 1 (%d)%n",
                        mid + 1);
                low = mid + 1;
            } else {
                System.out.printf("   arr[mid] > arr[mid+1] (FALLING \\) -> Peak at mid or LEFT: high = mid (%d)%n",
                        mid);
                high = mid;
            }
        }

        System.out.printf(" Converged at Peak Index %d (Summit value = %d)%n", low, arr[low]);
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: LC 852 (PEAK INDEX IN MOUNTAIN)");
        System.out.println("========================================================");

        // Visual Trace Demo
        peakIndexInMountainArrayWithTrace(new int[]{0, 2, 1, 0});
        peakIndexInMountainArrayWithTrace(new int[]{0, 10, 5, 2});

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Minimal mountain of size 3",
                    new int[]{0, 1, 0}, 1),
            new TestCase("Example 2: Peak at index 1 in size 4",
                    new int[]{0, 2, 1, 0}, 1),
            new TestCase("Example 3: Peak at index 1 with large drop",
                    new int[]{0, 10, 5, 2}, 1),
            new TestCase("Peak near the right end",
                    new int[]{0, 1, 2, 3, 4, 10, 0}, 5),
            new TestCase("Peak near the left end",
                    new int[]{0, 10, 9, 8, 7, 6, 5, 4}, 1),
            new TestCase("Symmetric mountain in center",
                    new int[]{1, 3, 5, 7, 9, 7, 5, 3, 1}, 4),
            new TestCase("Steep climb and gradual descent",
                    new int[]{0, 100, 99, 98, 97, 50, 10}, 1),
            new TestCase("Gradual climb and steep descent",
                    new int[]{1, 2, 3, 4, 5, 6, 7, 8, 0}, 7),
            new TestCase("Large numbers mountain",
                    new int[]{100, 200, 500, 100000, 500, 200, 100}, 3),
            new TestCase("Peak at index 2 in size 5",
                    new int[]{3, 4, 5, 1, 0}, 2),
            new TestCase("Even length mountain",
                    new int[]{24, 69, 100, 99, 79, 78, 67, 36, 26, 19}, 2),
            new TestCase("Narrow peak with small differences",
                    new int[]{1, 2, 4, 3, 0}, 2),
            new TestCase("Peak at index 3 in size 6",
                    new int[]{0, 1, 2, 5, 3, 1}, 3),
            new TestCase("Long gradual mountain",
                    new int[]{1, 3, 5, 7, 9, 11, 13, 15, 12, 10, 8, 6, 4, 2}, 7)
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            int resUser = peakIndexInMountainArrayUser(tc.arr.clone());
            int resCanonical = peakIndexInMountainArrayCanonical(tc.arr.clone());

            boolean passUser = resUser == tc.expected;
            boolean passCanonical = resCanonical == tc.expected;
            boolean allPassed = passUser && passCanonical;

            if (allPassed) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s -> Peak Index %d (val %d)%n",
                        testIndex, tc.name, resUser, tc.arr[resUser]);
            } else {
                System.out.printf(" [FAIL] Test %02d: %s%n", testIndex, tc.name);
                System.out.printf("        Expected:  %d%n", tc.expected);
                System.out.printf("        User:      %d (pass=%b)%n", resUser, passUser);
                System.out.printf("        Canonical: %d (pass=%b)%n", resCanonical, passCanonical);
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
        int expected;

        TestCase(String name, int[] arr, int expected) {
            this.name = name;
            this.arr = arr;
            this.expected = expected;
        }
    }
}
