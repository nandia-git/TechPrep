import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Problem 12: Fair Candy Swap (LeetCode 888)
 * Pattern: Algebraic Balance Equation + Exact Search (Binary Search / HashSet)
 *
 * Approaches Implemented:
 * 1. fairCandySwapBinarySearch  : User's Binary Search approach (O((n + m) log m))
 * 2. fairCandySwapHashSet       : HashSet lookup (O(n + m) time, O(m) space)
 * 3. fairCandySwapBooleanArray  : Direct address boolean table (O(n + m) time, cache-friendly)
 * 4. fairCandySwapTwoPointers   : Two-pointers after sorting both arrays (O(n log n + m log m))
 */
public class FairCandySwap {

    /**
     * Approach 1: Binary Search (User's Solution)
     *
     * Invariant: y = x + (bSum - aSum) / 2
     *
     * Time Complexity:  O((n + m) log m)
     * Space Complexity: O(1) auxiliary
     */
    public static int[] fairCandySwapBinarySearch(int[] aliceSizes, int[] bobSizes) {
        // Clone bobSizes to avoid mutating input array during sort
        int[] sortedBob = bobSizes.clone();
        Arrays.sort(sortedBob);

        long aSum = 0;
        long bSum = 0;
        for (int a : aliceSizes) aSum += a;
        for (int b : sortedBob)  bSum += b;

        int delta = (int) ((bSum - aSum) / 2);

        for (int aNum : aliceSizes) {
            int toFind = aNum + delta;
            int bNum = binarySearch(sortedBob, toFind);
            if (bNum != -1) {
                return new int[]{aNum, bNum};
            }
        }

        return new int[0];
    }

    private static int binarySearch(int[] arr, int target) {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] == target) {
                return arr[mid];
            } else if (arr[mid] > target) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return -1;
    }

    /**
     * Approach 2: HashSet Lookup (Optimal Asymptotic Time)
     *
     * Time Complexity:  O(n + m) average
     * Space Complexity: O(m) auxiliary space
     */
    public static int[] fairCandySwapHashSet(int[] aliceSizes, int[] bobSizes) {
        long aSum = 0;
        long bSum = 0;
        for (int a : aliceSizes) aSum += a;
        for (int b : bobSizes)   bSum += b;

        int delta = (int) ((bSum - aSum) / 2);

        Set<Integer> bobSet = new HashSet<>();
        for (int b : bobSizes) {
            bobSet.add(b);
        }

        for (int a : aliceSizes) {
            int target = a + delta;
            if (bobSet.contains(target)) {
                return new int[]{a, target};
            }
        }

        return new int[0];
    }

    /**
     * Approach 3: Boolean Array / Direct Address Table (Fastest in Practice)
     *
     * Constraint: 1 <= bobSizes[j] <= 100,000
     *
     * Time Complexity:  O(n + m)
     * Space Complexity: O(100,001) bits/bytes (~100 KB)
     */
    public static int[] fairCandySwapBooleanArray(int[] aliceSizes, int[] bobSizes) {
        long aSum = 0;
        long bSum = 0;
        for (int a : aliceSizes) aSum += a;
        for (int b : bobSizes)   bSum += b;

        int delta = (int) ((bSum - aSum) / 2);

        boolean[] presentInBob = new boolean[100001];
        for (int b : bobSizes) {
            if (b <= 100000) {
                presentInBob[b] = true;
            }
        }

        for (int a : aliceSizes) {
            int target = a + delta;
            if (target >= 1 && target <= 100000 && presentInBob[target]) {
                return new int[]{a, target};
            }
        }

        return new int[0];
    }

    /**
     * Approach 4: Two Pointers (After Sorting Both Arrays)
     *
     * Time Complexity:  O(n log n + m log m)
     * Space Complexity: O(1) auxiliary
     */
    public static int[] fairCandySwapTwoPointers(int[] aliceSizes, int[] bobSizes) {
        int[] sortedAlice = aliceSizes.clone();
        int[] sortedBob = bobSizes.clone();

        Arrays.sort(sortedAlice);
        Arrays.sort(sortedBob);

        long aSum = 0;
        long bSum = 0;
        for (int a : sortedAlice) aSum += a;
        for (int b : sortedBob)   bSum += b;

        int delta = (int) ((bSum - aSum) / 2);

        int i = 0;
        int j = 0;

        while (i < sortedAlice.length && j < sortedBob.length) {
            int diff = sortedBob[j] - sortedAlice[i];
            if (diff == delta) {
                return new int[]{sortedAlice[i], sortedBob[j]};
            } else if (diff < delta) {
                j++; // Need a larger value from Bob
            } else {
                i++; // Need a larger value from Alice
            }
        }

        return new int[0];
    }

    /**
     * Default method delegating to user's implementation.
     */
    public static int[] fairCandySwap(int[] aliceSizes, int[] bobSizes) {
        return fairCandySwapBinarySearch(aliceSizes, bobSizes);
    }

    /**
     * Visual execution trace showing algebraic derivation and binary search steps.
     */
    public static int[] fairCandySwapWithTrace(int[] aliceSizes, int[] bobSizes) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for Fair Candy Swap:");
        System.out.println("Alice sizes: " + Arrays.toString(aliceSizes));
        System.out.println("Bob sizes  : " + Arrays.toString(bobSizes));

        long aSum = 0, bSum = 0;
        for (int a : aliceSizes) aSum += a;
        for (int b : bobSizes)   bSum += b;

        int delta = (int) ((bSum - aSum) / 2);
        System.out.printf("Alice Sum = %d, Bob Sum = %d%n", aSum, bSum);
        System.out.printf("Equation  : Bob gives y = x + (S_B - S_A)/2 = x + (%d)%n", delta);
        System.out.println("--------------------------------------------------");

        int[] sortedBob = bobSizes.clone();
        Arrays.sort(sortedBob);
        System.out.println("Sorted Bob sizes for Binary Search: " + Arrays.toString(sortedBob));

        for (int a : aliceSizes) {
            int targetY = a + delta;
            System.out.printf("Alice offers x = %d -> Needs Bob to supply y = %d + (%d) = %d%n", a, a, delta, targetY);

            int low = 0, high = sortedBob.length - 1;
            boolean found = false;

            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (sortedBob[mid] == targetY) {
                    System.out.printf("  -> FOUND! sortedBob[%d] == %d! Valid swap: [%d, %d]%n", mid, targetY, a, targetY);
                    System.out.println("--------------------------------------------------\n");
                    return new int[]{a, targetY};
                } else if (sortedBob[mid] < targetY) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
            System.out.printf("  -> %d not found in Bob's boxes.%n", targetY);
        }

        System.out.println("No valid swap found.\n");
        return new int[0];
    }

    /**
     * Validates that a swap result satisfies the problem constraints.
     */
    public static boolean isValidSwap(int[] aliceSizes, int[] bobSizes, int[] swap) {
        if (swap == null || swap.length != 2) return false;

        long aSum = 0, bSum = 0;
        boolean hasA = false, hasB = false;

        for (int a : aliceSizes) {
            aSum += a;
            if (a == swap[0]) hasA = true;
        }

        for (int b : bobSizes) {
            bSum += b;
            if (b == swap[1]) hasB = true;
        }

        if (!hasA || !hasB) return false;

        long newASum = aSum - swap[0] + swap[1];
        long newBSum = bSum - swap[1] + swap[0];

        return newASum == newBSum;
    }

    static class TestCase {
        String description;
        int[] aliceSizes;
        int[] bobSizes;

        TestCase(String description, int[] aliceSizes, int[] bobSizes) {
            this.description = description;
            this.aliceSizes = aliceSizes;
            this.bobSizes = bobSizes;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("      PROBLEM 12: FAIR CANDY SWAP (TEST SUITE)    ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // LeetCode Classic Examples
            new TestCase("LeetCode Example 1", new int[]{1, 1}, new int[]{2, 2}),
            new TestCase("LeetCode Example 2 (Multiple valid pairs)", new int[]{1, 2}, new int[]{2, 3}),
            new TestCase("LeetCode Example 3", new int[]{2}, new int[]{1, 3}),

            // Negative Delta (Alice has more candy than Bob)
            new TestCase("Alice has more candy (delta < 0)", new int[]{3, 5}, new int[]{2}),
            new TestCase("Alice sum 8, Bob sum 6 (delta = -1)", new int[]{1, 2, 5}, new int[]{2, 4}),

            // Asymmetric lengths (n != m)
            new TestCase("Alice 1 box, Bob 2 boxes", new int[]{1}, new int[]{1, 2}),
            new TestCase("Bob has many boxes (m >> n)", new int[]{3, 4}, new int[]{1, 2, 3, 5}),
            new TestCase("Alice has many boxes (n >> m)", new int[]{1, 1, 1, 2, 4}, new int[]{2, 3}),

            // Heavy Duplicates
            new TestCase("Heavy duplicates in both arrays", new int[]{1, 2, 2, 2}, new int[]{3, 3, 3, 4}),
            new TestCase("Identical elements in Bob", new int[]{1, 3}, new int[]{2, 2, 2}),

            // Large Box Sizes (10^5)
            new TestCase("Large candy counts (10^5 boundary)", new int[]{100000, 100000}, new int[]{99998, 99998}),
            new TestCase("Large distinct candy counts", new int[]{60000, 90000}, new int[]{70000, 100000})
        };

        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            int[] resBS    = fairCandySwapBinarySearch(t.aliceSizes, t.bobSizes);
            int[] resSet   = fairCandySwapHashSet(t.aliceSizes, t.bobSizes);
            int[] resBool  = fairCandySwapBooleanArray(t.aliceSizes, t.bobSizes);
            int[] res2P    = fairCandySwapTwoPointers(t.aliceSizes, t.bobSizes);

            boolean validBS   = isValidSwap(t.aliceSizes, t.bobSizes, resBS);
            boolean validSet  = isValidSwap(t.aliceSizes, t.bobSizes, resSet);
            boolean validBool = isValidSwap(t.aliceSizes, t.bobSizes, resBool);
            boolean valid2P   = isValidSwap(t.aliceSizes, t.bobSizes, res2P);

            boolean allValid = validBS && validSet && validBool && valid2P;
            if (allValid) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  Alice: %s | Bob: %s%n", Arrays.toString(t.aliceSizes), Arrays.toString(t.bobSizes));
            System.out.printf("  BinarySearch = %s | HashSet = %s | BooleanArray = %s | TwoPointers = %s%n",
                    Arrays.toString(resBS), Arrays.toString(resSet), Arrays.toString(resBool), Arrays.toString(res2P));
            System.out.printf("  Status       : %s%n%n", allValid ? "[PASS]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed across ALL 4 approaches!%n", passed, tests.length);
        System.out.println("==================================================\n");

        // Visual step-by-step trace
        fairCandySwapWithTrace(new int[]{1, 2, 5}, new int[]{2, 4});
    }
}
