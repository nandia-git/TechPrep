import java.util.Arrays;

/**
 * ============================================================================
 * Problem 13: Two Sum II - Input Array Is Sorted (LeetCode 167)
 * ============================================================================
 *
 * Given a 1-indexed array of integers numbers sorted in non-decreasing order,
 * find two numbers such that they add up to a specific target number.
 * Return the indices of the two numbers, index1 and index2, added by one
 * as an integer array [index1, index2] of length 2.
 *
 * Implementations included:
 * 1. twoSumUser: User's Binary Search for Complement (O(n log n))
 * 2. twoSumOptimal: Classic Two-Pointer Elimination (O(n))
 * 3. twoSumAccelerated: Hybrid Two Pointers with Binary Search Jumps (O(k log n))
 * 4. twoSumWithTrace: Visual trace displaying pointer movements and eliminations
 * ============================================================================
 */
public class TwoSumIIInputArrayIsSorted {

    // -------------------------------------------------------------------------
    // Approach 1: User's Binary Search for Complement (O(n log n))
    // -------------------------------------------------------------------------
    public static int[] twoSumUser(int[] numbers, int target) {
        for (int i = 0; i < numbers.length; i++) {
            int num1 = numbers[i];
            int num2idx = findNum(target - num1, numbers, i + 1);
            if (num2idx != -1) {
                return new int[]{i + 1, num2idx + 1};
            }
        }
        return new int[]{-1, -1};
    }

    private static int findNum(int x, int[] numbers, int start) {
        int low = start;
        int high = numbers.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (numbers[mid] == x) return mid;
            else if (numbers[mid] > x) high = mid - 1;
            else low = mid + 1;
        }
        return -1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Globally Optimal Two Pointers (O(n) time, O(1) space)
    // -------------------------------------------------------------------------
    public static int[] twoSumOptimal(int[] numbers, int target) {
        int left = 0;
        int right = numbers.length - 1;

        while (left < right) {
            int sum = numbers[left] + numbers[right];

            if (sum == target) {
                return new int[]{left + 1, right + 1};
            } else if (sum < target) {
                left++;  // sum too small -> advance left to increase sum
            } else {
                right--; // sum too large -> retreat right to decrease sum
            }
        }

        return new int[]{-1, -1};
    }

    // -------------------------------------------------------------------------
    // Approach 3: Accelerated Hybrid (Two Pointers + Binary Search Jumps)
    // -------------------------------------------------------------------------
    public static int[] twoSumAccelerated(int[] numbers, int target) {
        int left = 0;
        int right = numbers.length - 1;

        while (left < right) {
            int sum = numbers[left] + numbers[right];

            if (sum == target) {
                return new int[]{left + 1, right + 1};
            } else if (sum < target) {
                // Binary search the first index where numbers[mid] >= target - numbers[right]
                int need = target - numbers[right];
                int low = left + 1, high = right - 1, best = left + 1;
                while (low <= high) {
                    int mid = low + (high - low) / 2;
                    if (numbers[mid] >= need) {
                        best = mid;
                        high = mid - 1;
                    } else {
                        low = mid + 1;
                    }
                }
                left = best;
            } else {
                // Binary search the largest index where numbers[mid] <= target - numbers[left]
                int need = target - numbers[left];
                int low = left + 1, high = right - 1, best = right - 1;
                while (low <= high) {
                    int mid = low + (high - low) / 2;
                    if (numbers[mid] <= need) {
                        best = mid;
                        low = mid + 1;
                    } else {
                        high = mid - 1;
                    }
                }
                right = best;
            }
        }

        return new int[]{-1, -1};
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static void twoSumWithTrace(int[] numbers, int target) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE: TWO POINTERS ELIMINATION ON SORTED ARRAY");
        System.out.printf(" Array: %s, Target: %d%n", Arrays.toString(numbers), target);
        System.out.println("=======================================================");

        int left = 0;
        int right = numbers.length - 1;
        int step = 1;

        while (left < right) {
            int sum = numbers[left] + numbers[right];
            System.out.printf(" Step %d: left=%d (val=%d), right=%d (val=%d) -> sum = %d%n",
                    step++, left, numbers[left], right, numbers[right], sum);

            if (sum == target) {
                System.out.printf("   >>> MATCH FOUND! 1-based indices: [%d, %d]%n", left + 1, right + 1);
                System.out.println("=======================================================\n");
                return;
            } else if (sum < target) {
                System.out.printf("   Sum %d < target %d: numbers[%d]=%d can never reach target with any element <= right. left++%n",
                        sum, target, left, numbers[left]);
                left++;
            } else {
                System.out.printf("   Sum %d > target %d: numbers[%d]=%d can never reach target with any element >= left. right--%n",
                        sum, target, right, numbers[right]);
                right--;
            }
        }
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Comprehensive Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println(" RUNNING TEST SUITE: LC 167 (TWO SUM II - INPUT ARRAY SORTED)");
        System.out.println("========================================================");

        // Visual Trace Demo
        twoSumWithTrace(new int[]{2, 7, 11, 15}, 9);
        twoSumWithTrace(new int[]{2, 3, 4, 7, 11, 15}, 10);

        TestCase[] tests = new TestCase[]{
            new TestCase("Example 1: Classic two sum in middle",
                    new int[]{2, 7, 11, 15}, 9, new int[]{1, 2}),
            new TestCase("Example 2: First and last elements",
                    new int[]{2, 3, 4}, 6, new int[]{1, 3}),
            new TestCase("Example 3: Negative numbers",
                    new int[]{-1, 0}, -1, new int[]{1, 2}),
            new TestCase("Duplicate zero values summing to 0",
                    new int[]{0, 0, 3, 4}, 0, new int[]{1, 2}),
            new TestCase("Adjacent elements in middle",
                    new int[]{1, 2, 4, 5, 9}, 9, new int[]{3, 4}),
            new TestCase("Negative and positive values",
                    new int[]{-10, -8, -2, 1, 4}, -1, new int[]{3, 4}),
            new TestCase("Both negative numbers",
                    new int[]{-5, -3, -2, -1}, -8, new int[]{1, 2}),
            new TestCase("Two elements minimum size",
                    new int[]{5, 25}, 30, new int[]{1, 2}),
            new TestCase("Large array values at endpoints",
                    new int[]{-1000, -200, 100, 300, 900}, -100, new int[]{1, 5}),
            new TestCase("Zero sum with positive and negative",
                    new int[]{-3, 1, 2, 3, 90}, 0, new int[]{1, 4}),
            new TestCase("Wide gap between pair",
                    new int[]{1, 2, 3, 4, 4, 9, 50}, 8, new int[]{4, 5}),
            new TestCase("End elements sum",
                    new int[]{1, 4, 6, 8, 10, 15, 20}, 21, new int[]{1, 7})
        };

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : tests) {
            int[] resUser = twoSumUser(tc.numbers.clone(), tc.target);
            int[] resOptimal = twoSumOptimal(tc.numbers.clone(), tc.target);
            int[] resAccelerated = twoSumAccelerated(tc.numbers.clone(), tc.target);

            boolean passUser = Arrays.equals(resUser, tc.expected);
            boolean passOptimal = Arrays.equals(resOptimal, tc.expected);
            boolean passAccelerated = Arrays.equals(resAccelerated, tc.expected);
            boolean allPassed = passUser && passOptimal && passAccelerated;

            if (allPassed) {
                passed++;
                System.out.printf(" [PASS] Test %02d: %s -> %s%n", testIndex, tc.name, Arrays.toString(resOptimal));
            } else {
                System.out.printf(" [FAIL] Test %02d: %s%n", testIndex, tc.name);
                System.out.printf("        Expected:    %s%n", Arrays.toString(tc.expected));
                System.out.printf("        User:        %s (pass=%b)%n", Arrays.toString(resUser), passUser);
                System.out.printf("        Optimal:     %s (pass=%b)%n", Arrays.toString(resOptimal), passOptimal);
                System.out.printf("        Accelerated: %s (pass=%b)%n", Arrays.toString(resAccelerated), passAccelerated);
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
        int[] numbers;
        int target;
        int[] expected;

        TestCase(String name, int[] numbers, int target, int[] expected) {
            this.name = name;
            this.numbers = numbers;
            this.target = target;
            this.expected = expected;
        }
    }
}
