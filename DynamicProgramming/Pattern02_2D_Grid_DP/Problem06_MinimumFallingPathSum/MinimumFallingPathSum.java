import java.util.Arrays;

/**
 * ============================================================================
 * Problem 06: Minimum Falling Path Sum (LeetCode 931 - Medium)
 * ============================================================================
 * Pattern: 2D Grid Dynamic Programming (Variable-Start, Variable-End)
 *
 * Description:
 * Given an n x n array of integers matrix, return the minimum sum of any
 * falling path through matrix.
 *
 * A falling path starts at any element in the first row and chooses the
 * element in the next row that is either directly below or diagonally left/right.
 * Specifically, the next element from position (row, col) will be:
 *   - (row + 1, col - 1)  [Diagonally Left]
 *   - (row + 1, col)      [Directly Below]
 *   - (row + 1, col + 1)  [Diagonally Right]
 *
 * Constraints:
 * - n == matrix.length == matrix[i].length
 * - 1 <= n <= 100
 * - -100 <= matrix[i][j] <= 100
 * ============================================================================
 */
public class MinimumFallingPathSum {

    // Sentinel for uncomputed states in memoization (safe because -100*100 = -10000)
    private static final int UNCOMPUTED = 1_000_000_007;

    // ========================================================================
    // 1. Top-Down Recursion (Brute Force with Multi-Start Apex)
    // Time Complexity:  O(3^n) - 3 branching choices per row
    // Space Complexity: O(n)   - Recursion call stack
    // ========================================================================
    public int minFallingPathSumRecursion(int[][] matrix) {
        int n = matrix.length;
        int minSum = Integer.MAX_VALUE;
        for (int j = 0; j < n; j++) {
            minSum = Math.min(minSum, rec(0, j, matrix));
        }
        return minSum;
    }

    private int rec(int i, int j, int[][] matrix) {
        int n = matrix.length;
        if (j < 0 || j >= n) return Integer.MAX_VALUE;
        if (i == n - 1) return matrix[i][j];

        int left = rec(i + 1, j - 1, matrix);
        int down = rec(i + 1, j, matrix);
        int right = rec(i + 1, j + 1, matrix);

        int bestChild = Math.min(left, Math.min(down, right));
        return matrix[i][j] + bestChild;
    }

    // ========================================================================
    // 2. Top-Down Memoization (Cached Multi-Start Traversal)
    // Time Complexity:  O(n^2) - n * n unique states
    // Space Complexity: O(n^2) + O(n) call stack
    // ========================================================================
    public int minFallingPathSumMemo(int[][] matrix) {
        int n = matrix.length;
        int[][] memo = new int[n][n];
        for (int[] row : memo) {
            Arrays.fill(row, UNCOMPUTED);
        }

        int minSum = Integer.MAX_VALUE;
        for (int j = 0; j < n; j++) {
            minSum = Math.min(minSum, memoDfs(0, j, matrix, memo));
        }
        return minSum;
    }

    private int memoDfs(int i, int j, int[][] matrix, int[][] memo) {
        int n = matrix.length;
        if (j < 0 || j >= n) return Integer.MAX_VALUE;
        if (i == n - 1) return matrix[i][j];
        if (memo[i][j] != UNCOMPUTED) return memo[i][j];

        int left = memoDfs(i + 1, j - 1, matrix, memo);
        int down = memoDfs(i + 1, j, matrix, memo);
        int right = memoDfs(i + 1, j + 1, matrix, memo);

        int bestChild = Math.min(left, Math.min(down, right));
        return memo[i][j] = matrix[i][j] + bestChild;
    }

    // ========================================================================
    // 3. Bottom-Up Tabulation (2D Array)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n^2)
    // ========================================================================
    public int minFallingPathSumTabulation(int[][] matrix) {
        int n = matrix.length;
        int[][] dp = new int[n][n];

        // Base case: copy first row
        for (int j = 0; j < n; j++) {
            dp[0][j] = matrix[0][j];
        }

        // Fill row-by-row
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int left = (j > 0) ? dp[i - 1][j - 1] : Integer.MAX_VALUE;
                int down = dp[i - 1][j];
                int right = (j + 1 < n) ? dp[i - 1][j + 1] : Integer.MAX_VALUE;

                dp[i][j] = matrix[i][j] + Math.min(left, Math.min(down, right));
            }
        }

        // Global minimum is the minimum value in the last row
        int minSum = dp[n - 1][0];
        for (int j = 1; j < n; j++) {
            minSum = Math.min(minSum, dp[n - 1][j]);
        }
        return minSum;
    }

    // ========================================================================
    // 4. Two-Array Space Optimization (prev and curr buffers)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n) - 2 arrays of size n
    // ========================================================================
    public int minFallingPathSumTwoArrays(int[][] matrix) {
        int n = matrix.length;
        int[] prev = matrix[0].clone();
        int[] curr = new int[n];

        for (int i = 1; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int left = (j > 0) ? prev[j - 1] : Integer.MAX_VALUE;
                int down = prev[j];
                int right = (j + 1 < n) ? prev[j + 1] : Integer.MAX_VALUE;

                curr[j] = matrix[i][j] + Math.min(left, Math.min(down, right));
            }
            // Pointer swap avoids reallocations
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        int minSum = prev[0];
        for (int j = 1; j < n; j++) {
            minSum = Math.min(minSum, prev[j]);
        }
        return minSum;
    }

    // ========================================================================
    // 5. Globally Optimal: Single 1D Array with prevVal Register (Staff Gold)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n) - Exactly 1 array allocated, 0 allocations in loop!
    // ========================================================================
    public int minFallingPathSumOptimal1D(int[][] matrix) {
        int n = matrix.length;
        int[] dp = matrix[0].clone();

        for (int i = 1; i < n; i++) {
            int prevVal = dp[0]; // Stores the old dp[j - 1] before overwrite

            for (int j = 0; j < n; j++) {
                int left = (j > 0) ? prevVal : Integer.MAX_VALUE;
                int down = dp[j];
                int right = (j + 1 < n) ? dp[j + 1] : Integer.MAX_VALUE;

                int temp = dp[j]; // Capture current value before overwriting
                dp[j] = matrix[i][j] + Math.min(left, Math.min(down, right));
                prevVal = temp; // Save for the next column's left diagonal
            }
        }

        int minSum = dp[0];
        for (int j = 1; j < n; j++) {
            minSum = Math.min(minSum, dp[j]);
        }
        return minSum;
    }

    // ========================================================================
    // 6. In-Place DP (O(1) Auxiliary Space - Mutating Input Matrix)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(1) Auxiliary
    // ========================================================================
    public int minFallingPathSumInPlace(int[][] matrix) {
        int n = matrix.length;
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int left = (j > 0) ? matrix[i - 1][j - 1] : Integer.MAX_VALUE;
                int down = matrix[i - 1][j];
                int right = (j + 1 < n) ? matrix[i - 1][j + 1] : Integer.MAX_VALUE;

                matrix[i][j] += Math.min(left, Math.min(down, right));
            }
        }

        int minSum = matrix[n - 1][0];
        for (int j = 1; j < n; j++) {
            minSum = Math.min(minSum, matrix[n - 1][j]);
        }
        return minSum;
    }

    // ========================================================================
    // 7. Sibling Variant: Maximum Falling Path Sum
    // ========================================================================
    public int maxFallingPathSum(int[][] matrix) {
        int n = matrix.length;
        int[] dp = matrix[0].clone();

        for (int i = 1; i < n; i++) {
            int prevVal = dp[0];
            for (int j = 0; j < n; j++) {
                int left = (j > 0) ? prevVal : Integer.MIN_VALUE;
                int down = dp[j];
                int right = (j + 1 < n) ? dp[j + 1] : Integer.MIN_VALUE;

                int temp = dp[j];
                dp[j] = matrix[i][j] + Math.max(left, Math.max(down, right));
                prevVal = temp;
            }
        }

        int maxSum = dp[0];
        for (int j = 1; j < n; j++) {
            maxSum = Math.max(maxSum, dp[j]);
        }
        return maxSum;
    }

    // ========================================================================
    // 8. Visual Trace Demonstration Helper
    // ========================================================================
    public static void minFallingPathSumWithTrace(int[][] matrix) {
        int n = matrix.length;
        System.out.println("\n  === TRACE: Minimum Falling Path Sum on " + n + "x" + n + " Grid ===");
        System.out.println("  Original Matrix:");
        for (int i = 0; i < n; i++) {
            System.out.print("    Row " + i + ": [");
            for (int j = 0; j < n; j++) {
                System.out.printf("%4d", matrix[i][j]);
            }
            System.out.println(" ]");
        }

        int[][] dp = new int[n][n];
        for (int j = 0; j < n; j++) dp[0][j] = matrix[0][j];

        System.out.println("\n  Step-by-step DP Layer Accumulation:");
        for (int i = 1; i < n; i++) {
            System.out.println("  --- Processing Row " + i + " ---");
            for (int j = 0; j < n; j++) {
                int left = (j > 0) ? dp[i - 1][j - 1] : Integer.MAX_VALUE;
                int down = dp[i - 1][j];
                int right = (j + 1 < n) ? dp[i - 1][j + 1] : Integer.MAX_VALUE;
                int chosen = Math.min(left, Math.min(down, right));
                dp[i][j] = matrix[i][j] + chosen;

                String lStr = (left == Integer.MAX_VALUE) ? "X" : String.valueOf(left);
                String rStr = (right == Integer.MAX_VALUE) ? "X" : String.valueOf(right);
                System.out.printf("    Cell (%d, %d) [val=%d]: min(left=%s, down=%d, right=%s) => %d + %d = %d%n",
                        i, j, matrix[i][j], lStr, down, rStr, matrix[i][j], chosen, dp[i][j]);
            }
        }

        System.out.println("\n  Final DP Table (Row " + (n - 1) + " contains candidate answers):");
        for (int i = 0; i < n; i++) {
            System.out.print("    Row " + i + ": [");
            for (int j = 0; j < n; j++) {
                System.out.printf("%4d", dp[i][j]);
            }
            System.out.println(" ]");
        }

        int minSum = dp[n - 1][0];
        for (int j = 1; j < n; j++) minSum = Math.min(minSum, dp[n - 1][j]);
        System.out.println("  --> Minimum Total Falling Path Sum: " + minSum);
    }

    // Helper to deeply copy a 2D matrix
    private static int[][] cloneMatrix(int[][] matrix) {
        int[][] copy = new int[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            copy[i] = matrix[i].clone();
        }
        return copy;
    }

    // ========================================================================
    // Comprehensive Test Runner (12 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        MinimumFallingPathSum solver = new MinimumFallingPathSum();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 06: Minimum Falling Path Sum (LeetCode 931 - Medium)");
        System.out.println(" Multi-Implementation Verification & Complexity Audit");
        System.out.println("============================================================================");

        int[][][] testMatrices = {
            // 1. LeetCode Example 1: 3x3 standard
            {{2, 1, 3}, {6, 5, 4}, {7, 8, 9}},
            // 2. LeetCode Example 2: 2x2 with negative values
            {{-19, 57}, {-40, -5}},
            // 3. Single cell negative
            {{-48}},
            // 4. Single cell positive
            {{10}},
            // 5. Single cell zero
            {{0}},
            // 6. 3x3 with deep negative valley
            {{10, -20, 30}, {-5, 40, -15}, {50, -30, 20}},
            // 7. 3x3 all negative numbers
            {{-1, -2, -3}, {-4, -5, -6}, {-7, -8, -9}},
            // 8. 4x4 uniform values
            {{2, 2, 2, 2}, {2, 2, 2, 2}, {2, 2, 2, 2}, {2, 2, 2, 2}},
            // 9. Left-side optimal falling path
            {{1, 10, 10}, {2, 20, 20}, {3, 30, 30}},
            // 10. Right-side optimal falling path
            {{10, 10, 1}, {20, 20, 2}, {30, 30, 3}},
            // 11. Zigzag optimal path
            {{10, 1, 10}, {2, 20, 20}, {20, 20, 3}},
            // 12. 4x4 matrix with saddle points
            {{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}, {13, 14, 15, 16}}
        };

        int[] expectedMin = {
            13,   // 1: 1 -> 5 -> 7 = 13 (or 1 -> 4 -> 8 = 13)
            -59,  // 2: -19 -> -40 = -59
            -48,  // 3: -48
            10,   // 4: 10
            0,    // 5: 0
            -65,  // 6: -20 -> -15 -> -30 = -65
            -18,  // 7: -3 -> -6 -> -9 = -18
            8,    // 8: 2 * 4 = 8
            6,    // 9: 1 -> 2 -> 3 = 6
            6,    // 10: 1 -> 2 -> 3 = 6
            23,   // 11: 1 -> 2 -> 20 = 23
            28    // 12: 1 -> 5 -> 9 -> 13 = 28
        };

        int[] expectedMax = {
            17,   // 1: 3 -> 5 -> 9 = 17 (3 and 6 are not adjacent)
            52,   // 2: 57 -> -5 = 52
            -48,  // 3: -48
            10,   // 4: 10
            0,    // 5: 0
            120,  // 6: 30 -> 40 -> 50 = 120
            -12,  // 7: -1 -> -4 -> -7 = -12
            8,    // 8: 8
            60,   // 9: 10 -> 20 -> 30 = 60
            60,   // 10: 10 -> 20 -> 30 = 60
            50,   // 11: 10 -> 20 -> 20 = 50
            40    // 12: 4 -> 8 -> 12 -> 16 = 40
        };

        String[] descriptions = {
            "LeetCode Ex 1: 3x3 standard grid",
            "LeetCode Ex 2: 2x2 negative numbers",
            "Single cell negative [-48]",
            "Single cell positive [10]",
            "Single cell zero [0]",
            "3x3 with deep negative valley",
            "3x3 all negative numbers",
            "4x4 uniform values (all 2)",
            "Left-side optimal falling path",
            "Right-side optimal falling path",
            "Zigzag optimal falling path",
            "4x4 sequential matrix"
        };

        for (int t = 0; t < testMatrices.length; t++) {
            total++;
            int[][] grid = testMatrices[t];
            int expMin = expectedMin[t];
            int expMax = expectedMax[t];

            int resRec = solver.minFallingPathSumRecursion(grid);
            int resMemo = solver.minFallingPathSumMemo(grid);
            int resTab = solver.minFallingPathSumTabulation(grid);
            int resTwoArr = solver.minFallingPathSumTwoArrays(grid);
            int resOpt = solver.minFallingPathSumOptimal1D(grid);
            int resInPlace = solver.minFallingPathSumInPlace(cloneMatrix(grid));
            int resMax = solver.maxFallingPathSum(grid);

            boolean passMin = (resRec == expMin) && (resMemo == expMin) && (resTab == expMin)
                    && (resTwoArr == expMin) && (resOpt == expMin) && (resInPlace == expMin);
            boolean passMax = (resMax == expMax);

            if (passMin && passMax) passed++;

            System.out.printf("Test %2d: %-42s | Expected Min: %4d | Max: %4d%n",
                    (t + 1), descriptions[t], expMin, expMax);
            System.out.printf("         Rec:    %4d -> [%s] | Memo:   %4d -> [%s]%n",
                    resRec, (resRec == expMin ? "PASS" : "FAIL"),
                    resMemo, (resMemo == expMin ? "PASS" : "FAIL"));
            System.out.printf("         Tab:    %4d -> [%s] | TwoArr: %4d -> [%s]%n",
                    resTab, (resTab == expMin ? "PASS" : "FAIL"),
                    resTwoArr, (resTwoArr == expMin ? "PASS" : "FAIL"));
            System.out.printf("         Opt1D:  %4d -> [%s] | InPlace:%4d -> [%s] | MaxVal: %4d -> [%s]%n",
                    resOpt, (resOpt == expMin ? "PASS" : "FAIL"),
                    resInPlace, (resInPlace == expMin ? "PASS" : "FAIL"),
                    resMax, (resMax == expMax ? "PASS" : "FAIL"));
            System.out.println();
        }

        // Visual Trace demonstration
        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (LeetCode Example 1)");
        System.out.println("============================================================================");
        minFallingPathSumWithTrace(new int[][]{{2, 1, 3}, {6, 5, 4}, {7, 8, 9}});

        // Summary
        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
