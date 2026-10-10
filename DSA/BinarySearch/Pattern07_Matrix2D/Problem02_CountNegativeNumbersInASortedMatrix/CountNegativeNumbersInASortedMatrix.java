import java.util.Arrays;

/**
 * Problem 15: Count Negative Numbers in a Sorted Matrix (LeetCode 1351)
 * Pattern: Binary Search on Monotonic Row / 2D Staircase (Saddleback) Search
 *
 * Approaches Implemented:
 * 1. countNegativesUserBS         : Binary Search per Row (User's Solution) - O(m log n)
 * 2. countNegativesStaircase      : Staircase Search (Interview Optimal Follow-up) - O(m + n)
 * 3. countNegativesFirstNegativeBS: Direct Binary Search for First Negative - O(m log n)
 * 4. countNegativesPrunedBS       : Row Binary Search with Bounds Narrowing - O(m log n)
 * 5. countNegativesBruteForce     : Full Matrix Linear Scan - O(m * n)
 */
public class CountNegativeNumbersInASortedMatrix {

    // =========================================================================
    // Approach 1: Binary Search per Row (User's Solution)
    // Time: O(m log n), Space: O(1)
    // =========================================================================
    public static int countNegativesUserBS(int[][] grid) {
        int ans = 0;
        int n = grid[0].length;
        for (int[] arr : grid) {
            ans += n - positives(arr);
        }
        return ans;
    }

    // Binary search for the last non-negative element
    public static int positives(int[] arr) {
        int low = 0;
        int high = arr.length - 1;

        // last F (where condition is arr[mid] < 0)
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] < 0) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return high + 1; // count of non-negative elements
    }

    // =========================================================================
    // Approach 2: Staircase Search from Bottom-Left (Globally Optimal)
    // Time: O(m + n), Space: O(1)
    // =========================================================================
    public static int countNegativesStaircase(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int count = 0;

        int r = m - 1; // start at bottom row
        int c = 0;     // start at leftmost column

        while (r >= 0 && c < n) {
            if (grid[r][c] < 0) {
                // If grid[r][c] is negative, all elements to its right in this row are negative
                count += (n - c);
                r--; // move up to check previous row
            } else {
                c++; // non-negative, move right
            }
        }

        return count;
    }

    // =========================================================================
    // Approach 3: Direct Binary Search for First Negative Index
    // Time: O(m log n), Space: O(1)
    // =========================================================================
    public static int countNegativesFirstNegativeBS(int[][] grid) {
        int total = 0;
        int n = grid[0].length;

        for (int[] row : grid) {
            int low = 0;
            int high = n - 1;
            int firstNegIdx = n; // default if no negatives

            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (row[mid] < 0) {
                    firstNegIdx = mid; // candidate negative, look left for earlier
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            }

            total += (n - firstNegIdx);
        }

        return total;
    }

    // =========================================================================
    // Approach 4: Binary Search with Narrowing Bounds
    // Time: O(m log n), Space: O(1)
    // =========================================================================
    public static int countNegativesPrunedBS(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int count = 0;
        int high = n - 1; // upper bound narrows across rows

        for (int[] row : grid) {
            int low = 0;
            int firstNeg = n;
            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (row[mid] < 0) {
                    firstNeg = mid;
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            }
            count += (n - firstNeg);
            high = Math.min(firstNeg, n - 1); // next row's negative must start at or before index firstNeg
        }

        return count;
    }

    // =========================================================================
    // Approach 5: Brute Force Full Scan
    // Time: O(m * n), Space: O(1)
    // =========================================================================
    public static int countNegativesBruteForce(int[][] grid) {
        int count = 0;
        for (int[] row : grid) {
            for (int val : row) {
                if (val < 0) count++;
            }
        }
        return count;
    }

    // =========================================================================
    // Visual Trace Helper
    // =========================================================================
    public static void countNegativesWithTrace(int[][] grid) {
        System.out.println("\n========== VISUAL TRACE ==========");
        System.out.println("Grid Dimensions: " + grid.length + " x " + grid[0].length);

        System.out.println("\n1. Row-by-Row Binary Search Trace:");
        int n = grid[0].length;
        for (int i = 0; i < grid.length; i++) {
            int pos = positives(grid[i]);
            int negs = n - pos;
            System.out.printf("  Row %2d: %-25s -> Non-negatives: %d, Negatives: %d%n",
                    i, Arrays.toString(grid[i]), pos, negs);
        }

        System.out.println("\n2. Staircase Search Trace (Bottom-Left: start at r = "
                + (grid.length - 1) + ", c = 0):");
        int r = grid.length - 1;
        int c = 0;
        int totalStaircase = 0;
        int step = 1;

        while (r >= 0 && c < n) {
            int val = grid[r][c];
            if (val < 0) {
                int added = (n - c);
                totalStaircase += added;
                System.out.printf("  Step %2d: (r=%d, c=%d) val=%3d < 0  -> Count += (n - c) = %d | Total = %2d | Move UP to r=%d%n",
                        step++, r, c, val, added, totalStaircase, r - 1);
                r--;
            } else {
                System.out.printf("  Step %2d: (r=%d, c=%d) val=%3d >= 0 -> Move RIGHT to c=%d%n",
                        step++, r, c, val, c + 1);
                c++;
            }
        }
        System.out.println("Final Negatives Count: " + totalStaircase);
        System.out.println("==================================\n");
    }

    // =========================================================================
    // Test Suite & Console Test Runner
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("Running Tests for: Count Negative Numbers in a Sorted Matrix (LeetCode 1351)");
        System.out.println("============================================================================");

        TestCase[] testCases = new TestCase[]{
            // Test 1: LeetCode Example 1
            new TestCase(
                "LeetCode Example 1 (4x4 mixed)",
                new int[][]{
                    { 4,  3,  2, -1},
                    { 3,  2,  1, -1},
                    { 1,  1, -1, -2},
                    {-1, -1, -2, -3}
                },
                8
            ),

            // Test 2: LeetCode Example 2 (No negatives)
            new TestCase(
                "LeetCode Example 2 (No negatives)",
                new int[][]{
                    {3, 2},
                    {1, 0}
                },
                0
            ),

            // Test 3: LeetCode Example 3 (3 negatives)
            new TestCase(
                "LeetCode Example 3 (3 negatives)",
                new int[][]{
                    { 1, -1},
                    {-1, -1}
                },
                3
            ),

            // Test 4: All negative matrix
            new TestCase(
                "All Negatives (3x3)",
                new int[][]{
                    {-1, -2, -3},
                    {-2, -3, -4},
                    {-3, -4, -5}
                },
                9
            ),

            // Test 5: All positive matrix
            new TestCase(
                "All Positives (3x3)",
                new int[][]{
                    {9, 8, 7},
                    {6, 5, 4},
                    {3, 2, 1}
                },
                0
            ),

            // Test 6: Matrix with only zeros
            new TestCase(
                "All Zeros (Zeros are non-negative)",
                new int[][]{
                    {0, 0},
                    {0, 0}
                },
                0
            ),

            // Test 7: 1x1 Positive
            new TestCase(
                "1x1 Positive [[5]]",
                new int[][]{{5}},
                0
            ),

            // Test 8: 1x1 Negative
            new TestCase(
                "1x1 Negative [[-5]]",
                new int[][]{{-5}},
                1
            ),

            // Test 9: 1x1 Zero
            new TestCase(
                "1x1 Zero [[0]]",
                new int[][]{{0}},
                0
            ),

            // Test 10: Single Row Matrix
            new TestCase(
                "Single Row Matrix [3, 2, -1, -3]",
                new int[][]{
                    {3, 2, -1, -3}
                },
                2
            ),

            // Test 11: Single Column Matrix
            new TestCase(
                "Single Column Matrix [[4], [1], [-1], [-3]]",
                new int[][]{
                    { 4},
                    { 1},
                    {-1},
                    {-3}
                },
                2
            ),

            // Test 12: Tall Matrix (m > n: 5x2)
            new TestCase(
                "Tall Matrix (5x2)",
                new int[][]{
                    { 5,  3},
                    { 2,  1},
                    { 0, -1},
                    {-1, -2},
                    {-3, -4}
                },
                5
            ),

            // Test 13: Wide Matrix (n > m: 2x5)
            new TestCase(
                "Wide Matrix (2x5)",
                new int[][]{
                    {5, 4, 3, -1, -2},
                    {3, 2, 0, -2, -4}
                },
                4
            )
        };

        // Run visual trace on Example 1
        countNegativesWithTrace(testCases[0].grid);

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resUserBS    = countNegativesUserBS(tc.grid);
            int resStaircase = countNegativesStaircase(tc.grid);
            int resFirstNeg  = countNegativesFirstNegativeBS(tc.grid);
            int resPruned    = countNegativesPrunedBS(tc.grid);
            int resBF        = countNegativesBruteForce(tc.grid);

            boolean allMatch = (resUserBS == tc.expected)
                            && (resStaircase == tc.expected)
                            && (resFirstNeg == tc.expected)
                            && (resPruned == tc.expected)
                            && (resBF == tc.expected);

            if (allMatch) {
                passedTests++;
                System.out.printf("[PASS] Test %2d: %-44s | Expected: %2d | Got: %2d%n",
                        i + 1, tc.name, tc.expected, resUserBS);
            } else {
                System.out.printf("[FAIL] Test %2d: %-44s%n", i + 1, tc.name);
                System.out.println("  Expected:   " + tc.expected);
                System.out.println("  User BS:    " + resUserBS);
                System.out.println("  Staircase:  " + resStaircase);
                System.out.println("  FirstNeg BS:" + resFirstNeg);
                System.out.println("  Pruned BS:  " + resPruned);
                System.out.println("  BruteForce: " + resBF);
            }
        }

        System.out.println("============================================================================");
        System.out.printf("Test Results: %d / %d Passed.%n", passedTests, totalTests);

        if (passedTests == totalTests) {
            System.out.println("ALL APPROACHES PASSED SUCCESSFULLY! ✓");
        } else {
            System.out.println("SOME TESTS FAILED! ✗");
        }
    }

    static class TestCase {
        String name;
        int[][] grid;
        int expected;

        public TestCase(String name, int[][] grid, int expected) {
            this.name = name;
            this.grid = grid;
            this.expected = expected;
        }
    }
}
