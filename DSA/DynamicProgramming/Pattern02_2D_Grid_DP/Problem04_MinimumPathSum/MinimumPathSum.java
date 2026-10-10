import java.util.Arrays;

/**
 * ============================================================================
 * Problem 04: Minimum Path Sum (LeetCode 64 - Medium)
 * ============================================================================
 * Pattern: 2D Grid Dynamic Programming (Path Cost Minimization)
 *
 * Description:
 * Given a m x n grid filled with non-negative numbers, find a path from top
 * left to bottom right, which minimizes the sum of all numbers along its path.
 *
 * Note: You can only move either down or right at any point in time.
 *
 * Constraints:
 * - m == grid.length
 * - n == grid[i].length
 * - 1 <= m, n <= 200
 * - 0 <= grid[i][j] <= 200
 * ============================================================================
 */
public class MinimumPathSum {

    // ========================================================================
    // 1. User's Recursive Approach (Brute Force Top-Down)
    // Time Complexity:  O(2^(m + n)) - Exponential branching
    // Space Complexity: O(m + n)     - Recursion call stack
    // ========================================================================
    public int minPathSumUserRecursion(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        return minPathRec(m - 1, n - 1, grid);
    }

    private int minPathRec(int m, int n, int[][] grid) {
        if (m == 0 && n == 0) return grid[0][0];
        int top = m > 0 ? minPathRec(m - 1, n, grid) : Integer.MAX_VALUE;
        int left = n > 0 ? minPathRec(m, n - 1, grid) : Integer.MAX_VALUE;
        return grid[m][n] + Math.min(top, left);
    }

    // ========================================================================
    // 2. User's Memoized Approach (Top-Down with Cache)
    // Time Complexity:  O(m * n) - Each cell computed once
    // Space Complexity: O(m * n) + O(m + n) - DP table + recursion stack
    // ========================================================================
    public int minPathSumUserMemo(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int[][] dp = new int[m][n];
        for (int[] arr : dp) {
            Arrays.fill(arr, -1);
        }
        return minPathMemo(m - 1, n - 1, grid, dp);
    }

    private int minPathMemo(int m, int n, int[][] grid, int[][] dp) {
        if (m == 0 && n == 0) return grid[0][0];
        if (dp[m][n] != -1) return dp[m][n];
        int top = m > 0 ? minPathMemo(m - 1, n, grid, dp) : Integer.MAX_VALUE;
        int left = n > 0 ? minPathMemo(m, n - 1, grid, dp) : Integer.MAX_VALUE;
        return dp[m][n] = grid[m][n] + Math.min(top, left);
    }

    // ========================================================================
    // 3. User's Tabulation Approach (Bottom-Up 2D DP)
    // Time Complexity:  O(m * n) - Double nested loop
    // Space Complexity: O(m * n) - Full 2D DP table
    // ========================================================================
    public int minPathSumUserTabulation(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int[][] dp = new int[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
                    dp[0][0] = grid[0][0];
                } else {
                    int top = i > 0 ? dp[i - 1][j] : Integer.MAX_VALUE;
                    int left = j > 0 ? dp[i][j - 1] : Integer.MAX_VALUE;
                    dp[i][j] = grid[i][j] + Math.min(top, left);
                }
            }
        }
        return dp[m - 1][n - 1];
    }

    // ========================================================================
    // 4. User's Space-Optimized Approach (1D Row Buffer)
    // Time Complexity:  O(m * n)
    // Space Complexity: O(n) - Single row buffer
    // ========================================================================
    public int minPathSumUserSpaceOptimized(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int[] dp = new int[n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
                    dp[0] = grid[i][j];
                } else if (i == 0) {
                    dp[j] = grid[i][j] + dp[j - 1];
                } else {
                    int top = i > 0 ? dp[j] : Integer.MAX_VALUE;
                    int left = j > 0 ? dp[j - 1] : Integer.MAX_VALUE;
                    dp[j] = grid[i][j] + Math.min(top, left);
                }
            }
        }
        return dp[n - 1];
    }

    // ========================================================================
    // 5. Staff Optimal: Streamlined 1D Rolling Array DP
    // Time Complexity:  O(m * n)
    // Space Complexity: O(n) - Ultra-clean in-place row progression
    // ========================================================================
    public int minPathSumOptimal(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int[] dp = new int[n];

        // Base initialization for row 0
        dp[0] = grid[0][0];
        for (int j = 1; j < n; j++) {
            dp[j] = dp[j - 1] + grid[0][j];
        }

        // Iterate through remaining rows
        for (int i = 1; i < m; i++) {
            dp[0] += grid[i][0]; // First column can only come from above
            for (int j = 1; j < n; j++) {
                dp[j] = grid[i][j] + Math.min(dp[j], dp[j - 1]); // dp[j] = top, dp[j-1] = left
            }
        }
        return dp[n - 1];
    }

    // ========================================================================
    // 6. Senior / Staff Flex: Dimension-Flipping 1D Array DP
    // Time Complexity:  O(m * n)
    // Space Complexity: O(min(m, n)) - Dynamically chooses row vs column rolling
    //                   guaranteeing absolute minimum memory footprint!
    // ========================================================================
    public int minPathSumMinDimension(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;

        // Case 1: Short & Wide grid (m < n) -> Roll column-wise with size m
        if (m < n) {
            int[] dp = new int[m];
            dp[0] = grid[0][0];
            for (int i = 1; i < m; i++) {
                dp[i] = dp[i - 1] + grid[i][0];
            }

            for (int j = 1; j < n; j++) {
                dp[0] += grid[0][j]; // Top row can only come from left
                for (int i = 1; i < m; i++) {
                    dp[i] = grid[i][j] + Math.min(dp[i], dp[i - 1]); // dp[i] = left, dp[i-1] = top
                }
            }
            return dp[m - 1];
        }
        // Case 2: Tall & Narrow grid (n <= m) -> Roll row-wise with size n
        else {
            int[] dp = new int[n];
            dp[0] = grid[0][0];
            for (int j = 1; j < n; j++) {
                dp[j] = dp[j - 1] + grid[0][j];
            }

            for (int i = 1; i < m; i++) {
                dp[0] += grid[i][0]; // First column can only come from above
                for (int j = 1; j < n; j++) {
                    dp[j] = grid[i][j] + Math.min(dp[j], dp[j - 1]); // dp[j] = top, dp[j-1] = left
                }
            }
            return dp[n - 1];
        }
    }

    // ========================================================================
    // 7. In-Place DP (O(1) Auxiliary Space - Mutating Input Grid)
    // Time Complexity:  O(m * n)
    // Space Complexity: O(1) Auxiliary
    // Note: Never use in multithreaded systems or when caller needs original input!
    // ========================================================================
    public int minPathSumInPlace(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;

        // Fill first row
        for (int j = 1; j < n; j++) {
            grid[0][j] += grid[0][j - 1];
        }

        // Fill first column
        for (int i = 1; i < m; i++) {
            grid[i][0] += grid[i - 1][0];
        }

        // Fill interior cells
        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                grid[i][j] += Math.min(grid[i - 1][j], grid[i][j - 1]);
            }
        }

        return grid[m - 1][n - 1];
    }

    // ========================================================================
    // 8. Visual Trace Demonstration Helper
    // ========================================================================
    public static void minPathSumWithTrace(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        System.out.println("\n  === TRACE: Minimum Path Sum on " + m + "x" + n + " Grid ===");

        System.out.println("  Original Cost Grid:");
        for (int i = 0; i < m; i++) {
            System.out.print("    Row " + i + ": [");
            for (int j = 0; j < n; j++) {
                System.out.printf("%4d", grid[i][j]);
            }
            System.out.println(" ]");
        }

        int[][] dp = new int[m][n];
        System.out.println("\n  Step-by-step Minimum Cost Matrix Evolution:");
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
                    dp[0][0] = grid[0][0];
                    System.out.printf("    Cell (0, 0): [START] cost = %d%n", dp[0][0]);
                } else if (i == 0) {
                    dp[0][j] = dp[0][j - 1] + grid[0][j];
                    System.out.printf("    Cell (0, %d): from left(%d) + grid(%d) = %d%n",
                            j, dp[0][j - 1], grid[0][j], dp[0][j]);
                } else if (j == 0) {
                    dp[i][0] = dp[i - 1][0] + grid[i][0];
                    System.out.printf("    Cell (%d, 0): from top(%d) + grid(%d) = %d%n",
                            i, dp[i - 1][0], grid[i][0], dp[i][0]);
                } else {
                    int top = dp[i - 1][j];
                    int left = dp[i][j - 1];
                    int chosen = Math.min(top, left);
                    dp[i][j] = grid[i][j] + chosen;
                    System.out.printf("    Cell (%d, %d): min(top=%d, left=%d) => %d + grid(%d) = %d%n",
                            i, j, top, left, chosen, grid[i][j], dp[i][j]);
                }
            }
        }

        System.out.println("\n  Final DP Accumulated Cost Table:");
        for (int i = 0; i < m; i++) {
            System.out.print("    Row " + i + ": [");
            for (int j = 0; j < n; j++) {
                System.out.printf("%4d", dp[i][j]);
            }
            System.out.println(" ]");
        }
        System.out.println("  --> Minimum Total Path Sum to (" + (m - 1) + ", " + (n - 1) + "): " + dp[m - 1][n - 1]);
    }

    // ========================================================================
    // Helper to deeply copy a 2D matrix
    // ========================================================================
    private static int[][] cloneGrid(int[][] grid) {
        int[][] copy = new int[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            copy[i] = grid[i].clone();
        }
        return copy;
    }

    // ========================================================================
    // Comprehensive Test Runner (12 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        MinimumPathSum solver = new MinimumPathSum();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 04: Minimum Path Sum (LeetCode 64 - Medium)");
        System.out.println(" Multi-Implementation Verification & Complexity Audit");
        System.out.println("============================================================================");

        int[][][] testGrids = {
            // 1. LeetCode Example 1: 3x3 standard
            {{1, 3, 1}, {1, 5, 1}, {4, 2, 1}},
            // 2. LeetCode Example 2: 3x2 standard
            {{1, 2, 3}, {4, 5, 6}},
            // 3. Single cell 1x1
            {{5}},
            // 4. Single cell with 0
            {{0}},
            // 5. Single row 1x4
            {{1, 2, 3, 4}},
            // 6. Single column 4x1
            {{1}, {2}, {3}, {4}},
            // 7. Grid with all zeros
            {{0, 0, 0}, {0, 0, 0}},
            // 8. Grid with one expensive cell (must detour)
            {{1, 100, 1}, {1, 1, 1}},
            // 9. Asymmetric Wide Grid (2x5): Short & Wide
            {{1, 2, 1, 1, 1}, {3, 1, 4, 1, 1}},
            // 10. Asymmetric Tall Grid (5x2): Tall & Narrow
            {{1, 3}, {1, 1}, {4, 1}, {1, 1}, {2, 1}},
            // 11. 3x3 with alternating heavy costs
            {{5, 1, 9}, {1, 8, 1}, {9, 1, 2}},
            // 12. 4x4 uniform costs
            {{2, 2, 2, 2}, {2, 2, 2, 2}, {2, 2, 2, 2}, {2, 2, 2, 2}}
        };

        int[] expected = {
            7,   // 1: 1 -> 3 -> 1 -> 1 -> 1 = 7
            12,  // 2: 1 -> 2 -> 3 -> 6 = 12
            5,   // 3: 5
            0,   // 4: 0
            10,  // 5: 1 + 2 + 3 + 4 = 10
            10,  // 6: 1 + 2 + 3 + 4 = 10
            0,   // 7: 0
            4,   // 8: 1 -> 1 -> 1 -> 1 = 4 (avoids 100)
            7,   // 9: 1 -> 2 -> 1 -> 1 -> 1 -> 1 = 7
            6,   // 10: 1 -> 1 -> 1 -> 1 -> 1 -> 1 = 6
            17,  // 11: 5 -> 1 -> 8 -> 1 -> 2 = 17
            14   // 12: 7 steps of 2 = 14
        };

        String[] descriptions = {
            "LeetCode Ex 1: 3x3 standard grid",
            "LeetCode Ex 2: 2x3 standard grid",
            "Single cell 1x1: positive value",
            "Single cell 1x1: zero value",
            "Single row 1x4",
            "Single column 4x1",
            "All zeros 2x3 grid",
            "Detour required: avoids 100 trap",
            "Asymmetric Short & Wide grid (2x5)",
            "Asymmetric Tall & Narrow grid (5x2)",
            "3x3 grid with saddle point weights",
            "4x4 uniform cost grid"
        };

        for (int t = 0; t < testGrids.length; t++) {
            total++;
            int[][] grid = testGrids[t];
            int exp = expected[t];

            int resRec = solver.minPathSumUserRecursion(grid);
            int resMemo = solver.minPathSumUserMemo(grid);
            int resTab = solver.minPathSumUserTabulation(grid);
            int resSpace = solver.minPathSumUserSpaceOptimized(grid);
            int resOpt = solver.minPathSumOptimal(grid);
            int resMinDim = solver.minPathSumMinDimension(grid);
            int resInPlace = solver.minPathSumInPlace(cloneGrid(grid));

            boolean pass = (resRec == exp) && (resMemo == exp) && (resTab == exp)
                    && (resSpace == exp) && (resOpt == exp) && (resMinDim == exp) && (resInPlace == exp);

            if (pass) passed++;

            System.out.printf("Test %2d: %-48s | Expected: %3d%n", (t + 1), descriptions[t], exp);
            System.out.printf("         UserRec: %3d -> [%s] | UserMemo: %3d -> [%s]%n",
                    resRec, (resRec == exp ? "PASS" : "FAIL"),
                    resMemo, (resMemo == exp ? "PASS" : "FAIL"));
            System.out.printf("         UserTab: %3d -> [%s] | UserOpt:  %3d -> [%s]%n",
                    resTab, (resTab == exp ? "PASS" : "FAIL"),
                    resSpace, (resSpace == exp ? "PASS" : "FAIL"));
            System.out.printf("         Optimal: %3d -> [%s] | MinDim:   %3d -> [%s] | InPlace: %3d -> [%s]%n",
                    resOpt, (resOpt == exp ? "PASS" : "FAIL"),
                    resMinDim, (resMinDim == exp ? "PASS" : "FAIL"),
                    resInPlace, (resInPlace == exp ? "PASS" : "FAIL"));
            System.out.println();
        }

        // Visual Trace demonstration
        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (LeetCode Example 1)");
        System.out.println("============================================================================");
        minPathSumWithTrace(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}});

        // Summary
        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
