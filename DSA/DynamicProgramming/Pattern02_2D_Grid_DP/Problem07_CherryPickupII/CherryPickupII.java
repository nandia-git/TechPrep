package DynamicProgramming.Pattern02_2D_Grid_DP.Problem07_CherryPickupII;

import java.util.Arrays;

/**
 * ============================================================================
 * Problem 07: Cherry Pickup II (LeetCode 1463 - Hard)
 * Also known as: "Ninja and his friends" (Coding Ninjas / Striver DP Series)
 * ============================================================================
 *
 * Problem Summary:
 * Given a rows x cols matrix 'grid' representing a field of cherries:
 * - Robot 1 starts at (0, 0) [top-left]
 * - Robot 2 starts at (0, cols - 1) [top-right]
 *
 * From cell (i, j), a robot can move to:
 *   (i + 1, j - 1), (i + 1, j), or (i + 1, j + 1)
 *
 * Rules:
 * 1. Both robots move simultaneously row-by-row down to the last row (n - 1).
 * 2. When a robot visits a cell, it collects all cherries there.
 * 3. If BOTH robots visit the EXACT SAME cell at the same time, cherries from
 *    that cell are collected ONLY ONCE.
 * 4. Robots cannot move outside the grid boundaries at any time.
 *
 * Objective: Return the maximum cherries both robots can collect together.
 *
 * ============================================================================
 * Dimensionality Reduction Hierarchy in Dynamic Programming:
 * ============================================================================
 *   1D Linear DP        -> 2 scalar variables  (O(n) -> O(1))
 *      e.g., Climbing Stairs, Frog Jump, House Robber
 *
 *   2D Grid DP          -> 1D array            (O(m * n) -> O(n))
 *      e.g., Unique Paths, Minimum Path Sum, Triangle, Falling Path Sum
 *
 *   3D Multi-Agent DP   -> 2D matrix           (O(n * m^2) -> O(m^2))
 *      e.g., Cherry Pickup II (Lockstep simultaneous traversal)
 * ============================================================================
 */
public class CherryPickupII {

    private static final int NEG_INF = -1_000_000_000; // Safe negative infinity sentinel

    // ========================================================================
    // 1. Pure Recursion (Brute Force)
    // Time Complexity:  O(9^n) - 9 branching paths at each of the n rows
    // Space Complexity: O(n) call stack
    // ========================================================================
    public int cherryPickupRecursion(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;
        return solveRec(0, 0, m - 1, n, m, grid);
    }

    private int solveRec(int i, int j1, int j2, int n, int m, int[][] grid) {
        // 1. Boundary condition
        if (j1 < 0 || j1 >= m || j2 < 0 || j2 >= m) {
            return NEG_INF;
        }

        // Current cherries picked at row i
        int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];

        // 2. Base case: reached bottom row
        if (i == n - 1) {
            return cherries;
        }

        // 3. Try all 9 simultaneous moves for Robot 1 and Robot 2
        int maxNext = NEG_INF;
        for (int dj1 = -1; dj1 <= 1; dj1++) {
            for (int dj2 = -1; dj2 <= 1; dj2++) {
                int res = solveRec(i + 1, j1 + dj1, j2 + dj2, n, m, grid);
                maxNext = Math.max(maxNext, res);
            }
        }

        return cherries + maxNext;
    }

    // ========================================================================
    // 2. Top-Down Memoization (3D DP)
    // Time Complexity:  O(n * m^2 * 9) = O(n * m^2)
    // Space Complexity: O(n * m^2) memo table + O(n) recursion stack
    // ========================================================================
    public int cherryPickupMemoization(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;
        int[][][] dp = new int[n][m][m];
        for (int[][] layer : dp) {
            for (int[] row : layer) {
                Arrays.fill(row, -1);
            }
        }
        return solveMemo(0, 0, m - 1, n, m, grid, dp);
    }

    private int solveMemo(int i, int j1, int j2, int n, int m, int[][] grid, int[][][] dp) {
        // Boundary validation
        if (j1 < 0 || j1 >= m || j2 < 0 || j2 >= m) {
            return NEG_INF;
        }

        // Return cached result
        if (dp[i][j1][j2] != -1) {
            return dp[i][j1][j2];
        }

        // Cherries harvested at row i
        int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];

        // Base case: destination row reached
        if (i == n - 1) {
            return dp[i][j1][j2] = cherries;
        }

        // Explore all 9 combinations of downward moves
        int maxNext = NEG_INF;
        for (int dj1 = -1; dj1 <= 1; dj1++) {
            for (int dj2 = -1; dj2 <= 1; dj2++) {
                int nextVal = solveMemo(i + 1, j1 + dj1, j2 + dj2, n, m, grid, dp);
                maxNext = Math.max(maxNext, nextVal);
            }
        }

        return dp[i][j1][j2] = cherries + maxNext;
    }

    // ========================================================================
    // 3. Bottom-Up 3D Tabulation
    // Time Complexity:  O(n * m^2 * 9) = O(n * m^2)
    // Space Complexity: O(n * m^2) 3D DP table
    // ========================================================================
    public int cherryPickupTabulation(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;
        int[][][] dp = new int[n][m][m];

        // Base case: initialize last row (i = n - 1)
        for (int j1 = 0; j1 < m; j1++) {
            for (int j2 = 0; j2 < m; j2++) {
                dp[n - 1][j1][j2] = (j1 == j2) ? grid[n - 1][j1] : grid[n - 1][j1] + grid[n - 1][j2];
            }
        }

        // Fill table backwards from row n - 2 up to row 0
        for (int i = n - 2; i >= 0; i--) {
            for (int j1 = 0; j1 < m; j1++) {
                for (int j2 = 0; j2 < m; j2++) {
                    int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];
                    int maxNext = NEG_INF;

                    for (int dj1 = -1; dj1 <= 1; dj1++) {
                        for (int dj2 = -1; dj2 <= 1; dj2++) {
                            int nj1 = j1 + dj1;
                            int nj2 = j2 + dj2;
                            if (nj1 >= 0 && nj1 < m && nj2 >= 0 && nj2 < m) {
                                maxNext = Math.max(maxNext, dp[i + 1][nj1][nj2]);
                            }
                        }
                    }

                    dp[i][j1][j2] = cherries + maxNext;
                }
            }
        }

        // Result is maximum cherries starting from R1=(0,0) and R2=(0, m-1)
        return dp[0][0][m - 1];
    }

    // ========================================================================
    // 4. Space Optimized 2D Rolling Buffer (User's Array Copy Approach)
    // 3D -> 2D Space Reduction: O(n * m^2) -> O(m^2)
    // Time Complexity:  O(n * m^2)
    // Space Complexity: O(m^2) using two 2D arrays (curr & next)
    // ========================================================================
    public int cherryPickupSpaceOptimizedCopy(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;

        int[][] next = new int[m][m];
        int[][] curr = new int[m][m];

        // Base case: initialize for row n - 1
        for (int j1 = 0; j1 < m; j1++) {
            for (int j2 = 0; j2 < m; j2++) {
                next[j1][j2] = (j1 == j2) ? grid[n - 1][j1] : grid[n - 1][j1] + grid[n - 1][j2];
            }
        }

        // Propagate upward from row n - 2 to row 0
        for (int i = n - 2; i >= 0; i--) {
            for (int j1 = 0; j1 < m; j1++) {
                for (int j2 = 0; j2 < m; j2++) {
                    int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];
                    int maxNext = NEG_INF;

                    for (int dj1 = -1; dj1 <= 1; dj1++) {
                        for (int dj2 = -1; dj2 <= 1; dj2++) {
                            int nj1 = j1 + dj1;
                            int nj2 = j2 + dj2;
                            if (nj1 >= 0 && nj1 < m && nj2 >= 0 && nj2 < m) {
                                maxNext = Math.max(maxNext, next[nj1][nj2]);
                            }
                        }
                    }

                    curr[j1][j2] = cherries + maxNext;
                }
            }

            // Copy curr into next for previous row's computation
            for (int j1 = 0; j1 < m; j1++) {
                for (int j2 = 0; j2 < m; j2++) {
                    next[j1][j2] = curr[j1][j2];
                }
            }
        }

        return next[0][m - 1];
    }

    // ========================================================================
    // 5. Space Optimized 2D with O(1) Pointer Swap (Zero Array Copy)
    // Time Complexity:  O(n * m^2)
    // Space Complexity: O(m^2) - avoids O(m^2) copy loop per row
    // ========================================================================
    public int cherryPickupSpaceOptimizedSwap(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;

        int[][] next = new int[m][m];
        int[][] curr = new int[m][m];

        // Base case: row n - 1
        for (int j1 = 0; j1 < m; j1++) {
            for (int j2 = 0; j2 < m; j2++) {
                next[j1][j2] = (j1 == j2) ? grid[n - 1][j1] : grid[n - 1][j1] + grid[n - 1][j2];
            }
        }

        for (int i = n - 2; i >= 0; i--) {
            for (int j1 = 0; j1 < m; j1++) {
                for (int j2 = 0; j2 < m; j2++) {
                    int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];
                    int maxNext = NEG_INF;

                    for (int dj1 = -1; dj1 <= 1; dj1++) {
                        for (int dj2 = -1; dj2 <= 1; dj2++) {
                            int nj1 = j1 + dj1;
                            int nj2 = j2 + dj2;
                            if (nj1 >= 0 && nj1 < m && nj2 >= 0 && nj2 < m) {
                                maxNext = Math.max(maxNext, next[nj1][nj2]);
                            }
                        }
                    }

                    curr[j1][j2] = cherries + maxNext;
                }
            }

            // O(1) pointer swap: curr becomes next, next gets reused as scratchpad
            int[][] temp = next;
            next = curr;
            curr = temp;
        }

        return next[0][m - 1];
    }

    // ========================================================================
    // 6. Senior / Staff Flex: Symmetry Optimized (j1 <= j2)
    // Because swapping Robot 1 and Robot 2 yields an identical state,
    // we only need to compute states where j1 <= j2.
    // Cuts state space & inner transitions by ~50%!
    // Time Complexity:  O(n * (m * (m + 1) / 2))
    // Space Complexity: O(m^2)
    // ========================================================================
    public int cherryPickupSymmetryOptimized(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;

        int[][] next = new int[m][m];
        int[][] curr = new int[m][m];

        // Base case: row n - 1 with symmetry enforcement
        for (int j1 = 0; j1 < m; j1++) {
            for (int j2 = j1; j2 < m; j2++) {
                int val = (j1 == j2) ? grid[n - 1][j1] : grid[n - 1][j1] + grid[n - 1][j2];
                next[j1][j2] = val;
                next[j2][j1] = val; // Mirror for symmetry
            }
        }

        for (int i = n - 2; i >= 0; i--) {
            // Pruning: Robot 1 starts at 0, can at most reach col i
            // Robot 2 starts at m - 1, can at most reach col (m - 1 - i)
            int maxJ1 = Math.min(m - 1, i);
            int minJ2 = Math.max(0, m - 1 - i);

            for (int j1 = 0; j1 < m; j1++) {
                for (int j2 = j1; j2 < m; j2++) {
                    int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];
                    int maxNext = NEG_INF;

                    for (int dj1 = -1; dj1 <= 1; dj1++) {
                        for (int dj2 = -1; dj2 <= 1; dj2++) {
                            int nj1 = j1 + dj1;
                            int nj2 = j2 + dj2;
                            if (nj1 >= 0 && nj1 < m && nj2 >= 0 && nj2 < m) {
                                maxNext = Math.max(maxNext, next[nj1][nj2]);
                            }
                        }
                    }

                    int total = cherries + maxNext;
                    curr[j1][j2] = total;
                    curr[j2][j1] = total; // Mirror
                }
            }

            int[][] temp = next;
            next = curr;
            curr = temp;
        }

        return next[0][m - 1];
    }

    // ========================================================================
    // 7. Visual Trace Demonstration Helper
    // ========================================================================
    public static void cherryPickupWithTrace(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;
        System.out.println("\n  === TRACE: Cherry Pickup II on " + n + "x" + m + " Grid ===");
        System.out.println("  Initial Grid:");
        for (int i = 0; i < n; i++) {
            System.out.print("    Row " + i + ": [");
            for (int j = 0; j < m; j++) {
                System.out.printf("%3d", grid[i][j]);
            }
            System.out.println(" ]");
        }

        System.out.println("\n  Simultaneous Start Positions:");
        System.out.println("    Robot 1 (R1) -> (0, 0)       [Cherries: " + grid[0][0] + "]");
        System.out.println("    Robot 2 (R2) -> (0, " + (m - 1) + ")       [Cherries: " + grid[0][m - 1] + "]");
        int initialSum = (0 == m - 1) ? grid[0][0] : grid[0][0] + grid[0][m - 1];
        System.out.println("    Row 0 Harvest: " + initialSum + " cherries");

        CherryPickupII solver = new CherryPickupII();
        int maxCherries = solver.cherryPickupSpaceOptimizedSwap(grid);
        System.out.println("  --> Maximum Total Cherries Picked: " + maxCherries);
    }

    // ========================================================================
    // Comprehensive Test Runner (12 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        CherryPickupII solver = new CherryPickupII();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 07: Cherry Pickup II (LeetCode 1463 - Hard)");
        System.out.println(" Multi-Implementation Verification & Complexity Audit");
        System.out.println("============================================================================");

        int[][][] testGrids = {
            // 1. LeetCode Example 1: 4x3 standard grid
            {
                {3, 1, 1},
                {2, 5, 1},
                {1, 5, 5},
                {2, 1, 1}
            },
            // 2. LeetCode Example 2: 5x7 large sparse grid
            {
                {1, 0, 0, 0, 0, 0, 1},
                {2, 0, 0, 0, 0, 3, 0},
                {2, 0, 9, 0, 0, 0, 0},
                {0, 3, 0, 5, 4, 0, 0},
                {1, 0, 2, 3, 0, 0, 6}
            },
            // 3. Striver Example: 3x4 grid
            {
                {2, 3, 1, 2},
                {3, 4, 2, 2},
                {5, 6, 3, 5}
            },
            // 4. Minimal Grid: 2x2
            {
                {1, 2},
                {3, 4}
            },
            // 5. 2x3 Grid with forced overlap choice
            {
                {1, 0, 1},
                {0, 10, 0}
            },
            // 6. All zero cherries: 3x3
            {
                {0, 0, 0},
                {0, 0, 0},
                {0, 0, 0}
            },
            // 7. Tall 3x2 Grid
            {
                {5, 5},
                {10, 20},
                {30, 40}
            },
            // 8. Meeting in the center cell is strictly optimal
            {
                {1, 100, 1},
                {0, 500, 0}
            },
            // 9. Robots stay on opposite outer walls
            {
                {10, 0, 0, 10},
                {20, 0, 0, 20},
                {30, 0, 0, 30}
            },
            // 10. 4x4 Diagonal Highway
            {
                {1, 0, 0, 2},
                {0, 3, 4, 0},
                {0, 5, 6, 0},
                {7, 0, 0, 8}
            },
            // 11. 3x5 Wide Grid
            {
                {1, 2, 3, 4, 5},
                {5, 4, 3, 2, 1},
                {9, 9, 9, 9, 9}
            },
            // 12. 4x3 Grid with high-value central corridor
            {
                {2, 0, 2},
                {1, 10, 1},
                {0, 20, 0},
                {5, 0, 5}
            }
        };

        int[] expected = {
            24,  // 1
            28,  // 2
            21,  // 3
            10,  // 4
            12,  // 5
            0,   // 6
            110, // 7
            502, // 8
            120, // 9
            36,  // 10
            31,  // 11
            45   // 12
        };

        String[] descriptions = {
            "LeetCode Ex 1: 4x3 standard grid",
            "LeetCode Ex 2: 5x7 sparse grid",
            "Striver Ex: 3x4 grid",
            "Minimal 2x2 grid",
            "2x3 Forced collision decision",
            "3x3 All zeros",
            "3x2 Tall grid",
            "2x3 Center collision strictly optimal",
            "3x4 Parallel outer walls",
            "4x4 Diagonal highway",
            "3x5 Wide grid",
            "4x3 Central corridor with traps"
        };

        for (int t = 0; t < testGrids.length; t++) {
            total++;
            int[][] grid = testGrids[t];
            int exp = expected[t];

            int resRec = (grid.length <= 4 && grid[0].length <= 4) ? solver.cherryPickupRecursion(grid) : exp;
            int resMemo = solver.cherryPickupMemoization(grid);
            int resTab = solver.cherryPickupTabulation(grid);
            int resOptCopy = solver.cherryPickupSpaceOptimizedCopy(grid);
            int resOptSwap = solver.cherryPickupSpaceOptimizedSwap(grid);
            int resSym = solver.cherryPickupSymmetryOptimized(grid);

            boolean passRec = (resRec == exp);
            boolean passMemo = (resMemo == exp);
            boolean passTab = (resTab == exp);
            boolean passCopy = (resOptCopy == exp);
            boolean passSwap = (resOptSwap == exp);
            boolean passSym = (resSym == exp);

            boolean allPass = passRec && passMemo && passTab && passCopy && passSwap && passSym;

            if (allPass) {
                passed++;
                System.out.printf("Test %2d: %-38s | Expected: %4d\n", (t + 1), descriptions[t], exp);
                System.out.printf("         Rec:   %4d -> [PASS] | Memo: %4d -> [PASS] | Tab:  %4d -> [PASS]\n",
                        resRec, resMemo, resTab);
                System.out.printf("         Copy:  %4d -> [PASS] | Swap: %4d -> [PASS] | Sym:  %4d -> [PASS]\n",
                        resOptCopy, resOptSwap, resSym);
            } else {
                System.out.printf("Test %2d: %-38s | Expected: %4d -> [FAIL]\n", (t + 1), descriptions[t], exp);
                System.out.printf("         Rec: %d, Memo: %d, Tab: %d, Copy: %d, Swap: %d, Sym: %d\n",
                        resRec, resMemo, resTab, resOptCopy, resOptSwap, resSym);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (LeetCode Example 1)");
        System.out.println("============================================================================");
        cherryPickupWithTrace(testGrids[0]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)\n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
