import java.util.Arrays;

/**
 * ============================================================================
 * Problem 03: Unique Paths II (LeetCode 63 - Medium)
 * ============================================================================
 * Pattern: 2D Grid Dynamic Programming with Obstacles
 *
 * Description:
 * You are given an m x n integer array obstacleGrid. There is a robot initially
 * located at the top-left corner (i.e., obstacleGrid[0][0]). The robot tries to
 * move to the bottom-right corner (i.e., obstacleGrid[m - 1][n - 1]). The robot
 * can only move either down or right at any point in time.
 *
 * An obstacle and space are marked as 1 or 0 respectively in grid. A path that
 * the robot takes cannot include any square that is an obstacle.
 *
 * Return the number of possible unique paths that the robot can take to reach
 * the bottom-right corner.
 *
 * Key Constraints:
 * - m == obstacleGrid.length
 * - n == obstacleGrid[i].length
 * - 1 <= m, n <= 100
 * - obstacleGrid[i][j] is 0 or 1.
 * ============================================================================
 */
public class UniquePathsII {

    // ========================================================================
    // 1. User's Recursive Approach (Brute Force Top-Down)
    // Time Complexity:  O(2^(m + n)) - Exponential branching
    // Space Complexity: O(m + n)     - Recursion call stack
    // ========================================================================
    public int uniquePathsWithObstaclesUserRecursion(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        return pathFinderRec(m - 1, n - 1, obstacleGrid);
    }

    private int pathFinderRec(int m, int n, int[][] obstacleGrid) {
        if (m < 0 || n < 0) return 0;
        if (obstacleGrid[m][n] == 1) return 0;
        if (m == 0 && n == 0) return 1;

        int top = pathFinderRec(m - 1, n, obstacleGrid);
        int left = pathFinderRec(m, n - 1, obstacleGrid);
        return top + left;
    }

    // ========================================================================
    // 2. User's Memoized Approach (Top-Down with Cache)
    // Time Complexity:  O(m * n) - Each cell computed once
    // Space Complexity: O(m * n) + O(m + n) - DP table + recursion stack
    // ========================================================================
    public int uniquePathsWithObstaclesUserMemo(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        int[][] dp = new int[m][n];
        for (int[] arr : dp) {
            Arrays.fill(arr, -1);
        }
        return pathFinderMemo(m - 1, n - 1, obstacleGrid, dp);
    }

    private int pathFinderMemo(int m, int n, int[][] obstacleGrid, int[][] dp) {
        if (m < 0 || n < 0) return 0;
        if (obstacleGrid[m][n] == 1) return 0;
        if (m == 0 && n == 0) return 1;
        if (dp[m][n] != -1) return dp[m][n];

        int top = pathFinderMemo(m - 1, n, obstacleGrid, dp);
        int left = pathFinderMemo(m, n - 1, obstacleGrid, dp);
        return dp[m][n] = top + left;
    }

    // ========================================================================
    // 3. User's Tabulation Approach (Bottom-Up 2D DP)
    // Time Complexity:  O(m * n) - Double nested loop
    // Space Complexity: O(m * n) - Full 2D DP table
    // ========================================================================
    public int uniquePathsWithObstaclesUserTabulation(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        if (obstacleGrid[0][0] == 1) return 0;

        int[][] dp = new int[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
                    dp[0][0] = 1;
                } else {
                    if (obstacleGrid[i][j] == 1) {
                        dp[i][j] = 0;
                    } else {
                        int top = i > 0 ? dp[i - 1][j] : 0;
                        int left = j > 0 ? dp[i][j - 1] : 0;
                        dp[i][j] = top + left;
                    }
                }
            }
        }
        return dp[m - 1][n - 1];
    }

    // ========================================================================
    // 4. User's Space-Optimized Approach (Two-Phase Row Buffer)
    // Time Complexity:  O(m * n)
    // Space Complexity: O(n) - Single row buffer
    // ========================================================================
    public int uniquePathsWithObstaclesUserSpaceOptimized(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        int[] dp = new int[n];

        for (int i = 0; i < n; i++) {
            if (obstacleGrid[0][i] == 1) dp[i] = 0;
            else if (i == 0) dp[i] = 1;
            else dp[i] = dp[i - 1];
        }

        if (obstacleGrid[0][0] == 1) return 0;

        for (int i = 1; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (obstacleGrid[i][j] == 1) {
                    dp[j] = 0;
                } else {
                    int top = dp[j];
                    int left = j > 0 ? dp[j - 1] : 0;
                    dp[j] = top + left;
                }
            }
        }
        return dp[n - 1];
    }

    // ========================================================================
    // 5. Optimal / Staff Implementation (Unified 1D Rolling Array DP)
    // Time Complexity:  O(m * n)
    // Space Complexity: O(n) - Ultra-clean, single loop, zero separate row setup
    // ========================================================================
    public int uniquePathsWithObstaclesOptimal(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        if (obstacleGrid[0][0] == 1 || obstacleGrid[m - 1][n - 1] == 1) return 0;

        int[] dp = new int[n];
        dp[0] = 1;

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (obstacleGrid[i][j] == 1) {
                    dp[j] = 0; // Obstacle blocks all paths through this column
                } else if (j > 0) {
                    dp[j] += dp[j - 1]; // dp[j] (top) + dp[j - 1] (left)
                }
                // When j == 0 and obstacleGrid[i][0] == 0, dp[0] retains its top value!
            }
        }
        return dp[n - 1];
    }

    // ========================================================================
    // 6. Senior / Staff Flex: Dimension-Flipping 1D Array DP
    // Time Complexity:  O(m * n)
    // Space Complexity: O(min(m, n)) - Flips between row-wise and column-wise
    //                   traversal based on which dimension is smaller!
    // ========================================================================
    public int uniquePathsWithObstaclesMinDimension(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        if (obstacleGrid[0][0] == 1 || obstacleGrid[m - 1][n - 1] == 1) return 0;

        // If rows < cols, roll column-wise with buffer of size m: O(m) space
        if (m < n) {
            int[] dp = new int[m];
            dp[0] = 1;

            for (int j = 0; j < n; j++) {
                for (int i = 0; i < m; i++) {
                    if (obstacleGrid[i][j] == 1) {
                        dp[i] = 0; // Obstacle blocks path
                    } else if (i > 0) {
                        dp[i] += dp[i - 1]; // dp[i] (left neighbor) + dp[i - 1] (top neighbor)
                    }
                }
            }
            return dp[m - 1];
        } else {
            // If cols <= rows, roll row-wise with buffer of size n: O(n) space
            int[] dp = new int[n];
            dp[0] = 1;

            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {
                    if (obstacleGrid[i][j] == 1) {
                        dp[j] = 0; // Obstacle blocks path
                    } else if (j > 0) {
                        dp[j] += dp[j - 1]; // dp[j] (top neighbor) + dp[j - 1] (left neighbor)
                    }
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
    public int uniquePathsWithObstaclesInPlace(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;

        // Base case: starting point has an obstacle
        if (obstacleGrid[0][0] == 1) return 0;

        // Number of ways of reaching the starting cell = 1
        obstacleGrid[0][0] = 1;

        // Filling the values for the first row
        for (int j = 1; j < n; j++) {
            obstacleGrid[0][j] = (obstacleGrid[0][j] == 0 && obstacleGrid[0][j - 1] == 1) ? 1 : 0;
        }

        // Filling the values for the first column
        for (int i = 1; i < m; i++) {
            obstacleGrid[i][0] = (obstacleGrid[i][0] == 0 && obstacleGrid[i - 1][0] == 1) ? 1 : 0;
        }

        // Starting from cell(1,1) fill up the values
        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                if (obstacleGrid[i][j] == 0) {
                    obstacleGrid[i][j] = obstacleGrid[i - 1][j] + obstacleGrid[i][j - 1];
                } else {
                    obstacleGrid[i][j] = 0;
                }
            }
        }

        return obstacleGrid[m - 1][n - 1];
    }

    // ========================================================================
    // 7. Visual Trace Demonstration Helper
    // ========================================================================
    public static void uniquePathsWithTrace(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        System.out.println("\n  === TRACE: Unique Paths II on " + m + "x" + n + " Grid ===");

        System.out.println("  Initial Obstacle Map (0 = Empty, 1 = Obstacle):");
        for (int i = 0; i < m; i++) {
            System.out.print("    Row " + i + ": [");
            for (int j = 0; j < n; j++) {
                System.out.print(obstacleGrid[i][j] == 1 ? " X " : " . ");
            }
            System.out.println("]");
        }

        int[][] dp = new int[m][n];
        if (obstacleGrid[0][0] == 1) {
            System.out.println("  -> Start cell (0, 0) is blocked! Total Paths = 0");
            return;
        }

        System.out.println("\n  Step-by-step DP Table Evolution:");
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (obstacleGrid[i][j] == 1) {
                    dp[i][j] = 0;
                    System.out.printf("    Cell (%d, %d): [BLOCKED] => dp = 0%n", i, j);
                } else if (i == 0 && j == 0) {
                    dp[0][0] = 1;
                    System.out.printf("    Cell (0, 0): [START]   => dp = 1%n");
                } else {
                    int top = (i > 0) ? dp[i - 1][j] : 0;
                    int left = (j > 0) ? dp[i][j - 1] : 0;
                    dp[i][j] = top + left;
                    System.out.printf("    Cell (%d, %d): top(%d) + left(%d) = %d%n", i, j, top, left, dp[i][j]);
                }
            }
        }

        System.out.println("\n  Final DP Path Matrix:");
        for (int i = 0; i < m; i++) {
            System.out.print("    Row " + i + ": [");
            for (int j = 0; j < n; j++) {
                System.out.printf("%3d", dp[i][j]);
            }
            System.out.println(" ]");
        }
        System.out.println("  --> Unique Paths to Destination (" + (m - 1) + ", " + (n - 1) + "): " + dp[m - 1][n - 1]);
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
    // Comprehensive Test Runner (13 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        UniquePathsII solver = new UniquePathsII();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 03: Unique Paths II (LeetCode 63 - Medium)");
        System.out.println(" Multi-Implementation Verification & Complexity Audit");
        System.out.println("============================================================================");

        int[][][] testGrids = {
            // 1. LeetCode Example 1 (3x3 with obstacle in center)
            {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}},
            // 2. LeetCode Example 2 (2x2 with obstacle at top right)
            {{0, 1}, {0, 0}},
            // 3. Blocked start cell
            {{1, 0}, {0, 0}},
            // 4. Blocked destination cell
            {{0, 0}, {0, 1}},
            // 5. 1x1 free cell
            {{0}},
            // 6. 1x1 blocked cell
            {{1}},
            // 7. 1x4 row with obstacle in middle
            {{0, 1, 0, 0}},
            // 8. 1x4 row completely free
            {{0, 0, 0, 0}},
            // 9. 4x1 column with obstacle in middle
            {{0}, {1}, {0}, {0}},
            // 10. 4x1 column completely free
            {{0}, {0}, {0}, {0}},
            // 11. Complete diagonal barrier (impassable wall)
            {{0, 0, 1}, {0, 1, 0}, {1, 0, 0}},
            // 12. 3x3 completely open (Pascal triangle: 6 paths)
            {{0, 0, 0}, {0, 0, 0}, {0, 0, 0}},
            // 13. Winding corridor (forced single path using only Right and Down)
            {{0, 0, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}}
        };

        int[] expected = {
            2,  // 1
            1,  // 2
            0,  // 3
            0,  // 4
            1,  // 5
            0,  // 6
            0,  // 7
            1,  // 8
            0,  // 9
            1,  // 10
            0,  // 11
            6,  // 12
            1   // 13
        };

        String[] descriptions = {
            "LeetCode Ex 1: 3x3 with center obstacle",
            "LeetCode Ex 2: 2x2 with top-right obstacle",
            "Corner case: Start cell (0, 0) is blocked",
            "Corner case: Destination cell (m-1, n-1) is blocked",
            "Single cell 1x1: Free space",
            "Single cell 1x1: Blocked space",
            "1x4 Row with obstacle blocking the only corridor",
            "1x4 Row completely free",
            "4x1 Column with obstacle blocking the only corridor",
            "4x1 Column completely free",
            "Complete diagonal barrier (no path exists)",
            "3x3 Unobstructed grid (matches Pascal's 6 paths)",
            "4x3 Winding corridor (only 1 valid path Down/Right)"
        };

        for (int t = 0; t < testGrids.length; t++) {
            total++;
            int[][] grid = testGrids[t];
            int exp = expected[t];

            int resRec = solver.uniquePathsWithObstaclesUserRecursion(grid);
            int resMemo = solver.uniquePathsWithObstaclesUserMemo(grid);
            int resTab = solver.uniquePathsWithObstaclesUserTabulation(grid);
            int resSpace = solver.uniquePathsWithObstaclesUserSpaceOptimized(grid);
            int resOpt = solver.uniquePathsWithObstaclesOptimal(grid);
            int resMinDim = solver.uniquePathsWithObstaclesMinDimension(grid);
            int resInPlace = solver.uniquePathsWithObstaclesInPlace(cloneGrid(grid));

            boolean pass = (resRec == exp) && (resMemo == exp) && (resTab == exp)
                    && (resSpace == exp) && (resOpt == exp) && (resMinDim == exp) && (resInPlace == exp);

            if (pass) passed++;

            System.out.printf("Test %2d: %-52s | Expected: %3d%n", (t + 1), descriptions[t], exp);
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
        uniquePathsWithTrace(new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}});

        // Summary
        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
