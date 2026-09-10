/**
 * Problem 8: Guess Number Higher or Lower (LeetCode 374)
 * Pattern: 3-Way Exact Match Binary Search
 *
 * Approaches Implemented:
 * 1. guessNumber (Binary Search) : O(log2 n) API calls -> OPTIMAL
 * 2. guessNumberTernary          : O(log3 n) iterations, but ~1.26 * log2(n) API calls
 */

/**
 * Mock base class provided by LeetCode.
 * Tracks the picked number and the total API calls made.
 */
class GuessGame {
    protected int pick;
    protected int apiCalls;

    public void setPick(int pick) {
        this.pick = pick;
        this.apiCalls = 0;
    }

    public int getApiCalls() {
        return apiCalls;
    }

    /**
     * Pre-defined LeetCode API.
     *
     * @param num your guess
     * @return -1 if num > pick (your guess is higher than picked)
     *          1 if num < pick (your guess is lower than picked)
     *          0 if num == pick (correct guess)
     */
    public int guess(int num) {
        apiCalls++;
        if (num > pick) return -1;
        if (num < pick) return 1;
        return 0;
    }
}

public class GuessNumberHigherOrLower extends GuessGame {

    /**
     * Approach 1: 3-Way Binary Search (User's Solution with API Call Caching)
     *
     * Time Complexity:  O(log2 n) API calls (at most 31 calls for n = 2^31 - 1)
     * Space Complexity: O(1)
     */
    public int guessNumber(int n) {
        int low = 1;
        int high = n;

        while (low <= high) {
            // Prevent 32-bit integer overflow when high + low > Integer.MAX_VALUE
            int mid = low + (high - low) / 2;

            // Cache the result to call guess() only once per iteration
            int res = guess(mid);

            if (res == 0) {
                return mid;
            } else if (res == -1) {
                // mid is higher than pick -> search left
                high = mid - 1;
            } else {
                // mid is lower than pick -> search right
                low = mid + 1;
            }
        }

        return -1;
    }

    /**
     * Approach 2: Ternary Search (Divides range into 3 equal sections)
     *
     * Takes 2 API calls per iteration -> Total calls ≈ 1.26 * log2(n)
     *
     * Time Complexity:  O(log3 n) iterations, but ~26% more total API calls than Binary Search
     * Space Complexity: O(1)
     */
    public int guessNumberTernary(int n) {
        int low = 1;
        int high = n;

        while (low <= high) {
            int m1 = low + (high - low) / 3;
            int m2 = high - (high - low) / 3;

            int res1 = guess(m1);
            int res2 = guess(m2);

            if (res1 == 0) return m1;
            if (res2 == 0) return m2;

            if (res1 == -1) {
                // pick is smaller than m1 -> search in [low, m1 - 1]
                high = m1 - 1;
            } else if (res2 == 1) {
                // pick is larger than m2 -> search in [m2 + 1, high]
                low = m2 + 1;
            } else {
                // pick is between m1 and m2 -> search in [m1 + 1, m2 - 1]
                low = m1 + 1;
                high = m2 - 1;
            }
        }

        return -1;
    }

    /**
     * Visual execution trace for Binary Search approach.
     */
    public int guessNumberWithTrace(int n) {
        System.out.println("--------------------------------------------------");
        System.out.printf("Trace for n = %d, target pick = %d%n", n, this.pick);
        System.out.println("Search range: [1, " + n + "] [3-Way Exact Match]");
        System.out.println("--------------------------------------------------");

        int low = 1;
        int high = n;
        int step = 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int res = guess(mid);

            System.out.printf("Step %02d: low = %d, high = %d | mid = %d | guess(%d) = %d%n",
                    step++, low, high, mid, mid, res);

            if (res == 0) {
                System.out.printf("  -> FOUND MATCH! The picked number is %d.%n", mid);
                System.out.printf("  Total API calls used: %d%n", getApiCalls());
                System.out.println("--------------------------------------------------\n");
                return mid;
            } else if (res == -1) {
                System.out.printf("  -> %d is HIGHER than pick -> search left -> high = %d%n", mid, mid - 1);
                high = mid - 1;
            } else {
                System.out.printf("  -> %d is LOWER than pick -> search right -> low = %d%n", mid, mid + 1);
                low = mid + 1;
            }
        }

        return -1;
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        int n;
        int pick;

        TestCase(String description, int n, int pick) {
            this.description = description;
            this.n = n;
            this.pick = pick;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" PROBLEM 8: GUESS NUMBER HIGHER OR LOWER (TEST)   ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // LeetCode Classic Examples
            new TestCase("LeetCode Example 1: n = 10, pick = 6", 10, 6),
            new TestCase("LeetCode Example 2: n = 1, pick = 1", 1, 1),
            new TestCase("LeetCode Example 3: n = 2, pick = 1", 2, 1),
            new TestCase("Two elements: n = 2, pick = 2", 2, 2),

            // Boundary Tests
            new TestCase("First element boundary: n = 100, pick = 1", 100, 1),
            new TestCase("Last element boundary: n = 100, pick = 100", 100, 100),

            // Middle elements
            new TestCase("Middle odd: n = 101, pick = 51", 101, 51),
            new TestCase("Large range: n = 1,000,000, pick = 765432", 1000000, 765432),

            // Integer Overflow Tests (n = 2^31 - 1)
            new TestCase("Integer.MAX_VALUE with pick in upper range", Integer.MAX_VALUE, 1700000000),
            new TestCase("Integer.MAX_VALUE with pick = Integer.MAX_VALUE", Integer.MAX_VALUE, Integer.MAX_VALUE)
        };

        GuessNumberHigherOrLower solver = new GuessNumberHigherOrLower();
        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            // Test Binary Search
            solver.setPick(t.pick);
            int resBS = solver.guessNumber(t.n);
            int callsBS = solver.getApiCalls();

            // Test Ternary Search
            solver.setPick(t.pick);
            int resTernary = solver.guessNumberTernary(t.n);
            int callsTernary = solver.getApiCalls();

            boolean isPass = (resBS == t.pick) && (resTernary == t.pick);
            if (isPass) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  Range   : [1, %d], Pick: %d%n", t.n, t.pick);
            System.out.printf("  Results : BS = %d (calls: %d) | Ternary = %d (calls: %d)%n",
                    resBS, callsBS, resTernary, callsTernary);
            System.out.printf("  Status  : %s%n%n", isPass ? "[PASS]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed across all approaches!%n", passed, tests.length);
        System.out.println("==================================================\n");

        // Visual step-by-step trace
        System.out.println("Visualizing Binary Search trace for n = 10, pick = 6:");
        solver.setPick(6);
        solver.guessNumberWithTrace(10);
    }
}
