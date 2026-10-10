import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * Problem 05: Triangle (LeetCode 120 - Medium)
 * ============================================================================
 * Pattern: 2D Grid DP (Fixed-Start Variable-End vs Unified Bottom-Up Convergence)
 *
 * Description:
 * Given a triangle array, return the minimum path sum from top to bottom.
 * For each step, you may move to an adjacent number of the row below. More
 * formally, if you are on index i on the current row, you may move to either
 * index i or index i + 1 on the next row.
 *
 * Constraints:
 * - 1 <= triangle.length <= 200
 * - triangle[0].length == 1
 * - triangle[i].length == triangle[i - 1].length + 1
 * - -10^4 <= triangle[i][j] <= 10^4
 * ============================================================================
 */
public class Triangle {

    // ========================================================================
    // 1. Top-Down Recursion (Brute Force from Apex to Base)
    // Time Complexity:  O(2^n) - Exponential branching at each step
    // Space Complexity: O(n)   - Recursion call stack
    // ========================================================================
    public int minimumTotalRecursion(List<List<Integer>> triangle) {
        return recTopDown(0, 0, triangle);
    }

    private int recTopDown(int i, int j, List<List<Integer>> triangle) {
        if (i == triangle.size() - 1) {
            return triangle.get(i).get(j);
        }
        int down = recTopDown(i + 1, j, triangle);
        int diag = recTopDown(i + 1, j + 1, triangle);
        return triangle.get(i).get(j) + Math.min(down, diag);
    }

    // ========================================================================
    // 2. Top-Down Memoization (Cached Apex to Base)
    // Time Complexity:  O(n^2) - Each (i, j) solved once
    // Space Complexity: O(n^2) + O(n) stack
    // ========================================================================
    public int minimumTotalMemo(List<List<Integer>> triangle) {
        int n = triangle.size();
        Integer[][] memo = new Integer[n][n];
        return memoTopDown(0, 0, triangle, memo);
    }

    private int memoTopDown(int i, int j, List<List<Integer>> triangle, Integer[][] memo) {
        if (i == triangle.size() - 1) {
            return triangle.get(i).get(j);
        }
        if (memo[i][j] != null) {
            return memo[i][j];
        }
        int down = memoTopDown(i + 1, j, triangle, memo);
        int diag = memoTopDown(i + 1, j + 1, triangle, memo);
        return memo[i][j] = triangle.get(i).get(j) + Math.min(down, diag);
    }

    // ========================================================================
    // 3. Top-Down Tabulation (Apex to Base with Final Row Min Scan)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n^2)
    // ========================================================================
    public int minimumTotalTopDownTab(List<List<Integer>> triangle) {
        int n = triangle.size();
        int[][] dp = new int[n][n];
        dp[0][0] = triangle.get(0).get(0);

        for (int i = 1; i < n; i++) {
            for (int j = 0; j <= i; j++) {
                if (j == 0) {
                    dp[i][j] = dp[i - 1][j] + triangle.get(i).get(j);
                } else if (j == i) {
                    dp[i][j] = dp[i - 1][j - 1] + triangle.get(i).get(j);
                } else {
                    dp[i][j] = Math.min(dp[i - 1][j], dp[i - 1][j - 1]) + triangle.get(i).get(j);
                }
            }
        }

        int minPath = dp[n - 1][0];
        for (int j = 1; j < n; j++) {
            minPath = Math.min(minPath, dp[n - 1][j]);
        }
        return minPath;
    }

    // ========================================================================
    // 4. User's Top-Down Space-Optimized (Rolling Arrays with Sentinel)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n)
    // ========================================================================
    public int minimumTotalUser(List<List<Integer>> triangle) {
        int m = triangle.size();
        int[] prev = new int[m];
        Arrays.fill(prev, Integer.MAX_VALUE);
        prev[0] = triangle.get(0).get(0);

        for (int i = 1; i < m; i++) {
            int[] curr = new int[m];
            Arrays.fill(curr, Integer.MAX_VALUE);
            for (int j = 0; j < triangle.get(i).size(); j++) {
                if (j == 0) {
                    curr[j] = triangle.get(i).get(j) + prev[j];
                } else {
                    curr[j] = triangle.get(i).get(j) + Math.min(prev[j - 1], prev[j]);
                }
            }
            prev = curr;
        }

        int minPathSum = Integer.MAX_VALUE;
        for (int a : prev) {
            minPathSum = Math.min(minPathSum, a);
        }
        return minPathSum;
    }

    // ========================================================================
    // 5. Bottom-Up Tabulation (Base to Apex — Zero Boundary Checks!)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n^2)
    // ========================================================================
    public int minimumTotalBottomUpTab(List<List<Integer>> triangle) {
        int n = triangle.size();
        int[][] dp = new int[n][n];

        // Base case: copy the bottom-most row
        for (int j = 0; j < n; j++) {
            dp[n - 1][j] = triangle.get(n - 1).get(j);
        }

        // Move upward from row n - 2 to 0
        for (int i = n - 2; i >= 0; i--) {
            for (int j = 0; j <= i; j++) {
                dp[i][j] = triangle.get(i).get(j) + Math.min(dp[i + 1][j], dp[i + 1][j + 1]);
            }
        }

        return dp[0][0]; // Apex holds the global minimum directly!
    }

    // ========================================================================
    // 6. Globally Optimal: Bottom-Up 1D Space-Optimized (Single Array)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(n) - Exactly 1 array, zero heap allocations in loop,
    //                   zero boundary checks, zero final min scan!
    // ========================================================================
    public int minimumTotalOptimal(List<List<Integer>> triangle) {
        int n = triangle.size();
        int[] dp = new int[n];

        // Initialize with the base row
        for (int j = 0; j < n; j++) {
            dp[j] = triangle.get(n - 1).get(j);
        }

        // Collapse upwards
        for (int i = n - 2; i >= 0; i--) {
            for (int j = 0; j <= i; j++) {
                dp[j] = triangle.get(i).get(j) + Math.min(dp[j], dp[j + 1]);
            }
        }

        return dp[0];
    }

    // ========================================================================
    // 7. In-Place DP (O(1) Auxiliary Space - Modifying Input List)
    // Time Complexity:  O(n^2)
    // Space Complexity: O(1) Auxiliary
    // ========================================================================
    public int minimumTotalInPlace(List<List<Integer>> triangle) {
        int n = triangle.size();
        for (int i = n - 2; i >= 0; i--) {
            List<Integer> currRow = triangle.get(i);
            List<Integer> nextRow = triangle.get(i + 1);
            for (int j = 0; j <= i; j++) {
                int minChild = Math.min(nextRow.get(j), nextRow.get(j + 1));
                currRow.set(j, currRow.get(j) + minChild);
            }
        }
        return triangle.get(0).get(0);
    }

    // ========================================================================
    // 8. Visual Trace Demonstration Helper
    // ========================================================================
    public static void triangleWithTrace(List<List<Integer>> triangle) {
        int n = triangle.size();
        System.out.println("\n  === TRACE: Bottom-Up Path Compression on Triangle (Size " + n + ") ===");
        System.out.println("  Original Triangle Structure:");
        for (int i = 0; i < n; i++) {
            String indent = " ".repeat((n - 1 - i) * 2);
            System.out.print("    " + indent);
            for (int val : triangle.get(i)) {
                System.out.printf("%4d", val);
            }
            System.out.println();
        }

        int[] dp = new int[n];
        for (int j = 0; j < n; j++) {
            dp[j] = triangle.get(n - 1).get(j);
        }
        System.out.println("\n  Initial Base Row dp buffer: " + Arrays.toString(dp));

        for (int i = n - 2; i >= 0; i--) {
            System.out.println("\n  --- Collapsing Row " + i + " ---");
            for (int j = 0; j <= i; j++) {
                int leftChild = dp[j];
                int rightChild = dp[j + 1];
                int chosen = Math.min(leftChild, rightChild);
                int cost = triangle.get(i).get(j);
                dp[j] = cost + chosen;
                System.out.printf("    Cell (%d, %d) [val=%d]: min(dp[%d]=%d, dp[%d]=%d) => %d + %d = %d%n",
                        i, j, cost, j, leftChild, j + 1, rightChild, chosen, cost, dp[j]);
            }
            System.out.print("    Active buffer state after Row " + i + ": [");
            for (int j = 0; j <= i; j++) {
                System.out.printf("%4d", dp[j]);
            }
            System.out.println(" ]");
        }

        System.out.println("\n  --> Global Minimum Total at Apex: " + dp[0]);
    }

    // Helper to deeply copy a List<List<Integer>>
    private static List<List<Integer>> deepCopy(List<List<Integer>> list) {
        List<List<Integer>> copy = new ArrayList<>();
        for (List<Integer> row : list) {
            copy.add(new ArrayList<>(row));
        }
        return copy;
    }

    // Helper to build a triangle from a 2D array
    public static List<List<Integer>> buildTriangle(int[][] arr) {
        List<List<Integer>> triangle = new ArrayList<>();
        for (int[] row : arr) {
            List<Integer> listRow = new ArrayList<>();
            for (int val : row) {
                listRow.add(val);
            }
            triangle.add(listRow);
        }
        return triangle;
    }

    // ========================================================================
    // Comprehensive Test Runner (12 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        Triangle solver = new Triangle();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 05: Triangle (LeetCode 120 - Medium)");
        System.out.println(" Multi-Implementation Verification & Complexity Audit");
        System.out.println("============================================================================");

        int[][][] testData = {
            // 1. LeetCode Example 1: Standard triangle
            {{2}, {3, 4}, {6, 5, 7}, {4, 1, 8, 3}},
            // 2. LeetCode Example 2: Single negative cell
            {{-10}},
            // 3. Single positive cell
            {{7}},
            // 4. Two rows positive
            {{1}, {2, 3}},
            // 5. Two rows negative
            {{-1}, {-2, -3}},
            // 6. All negative numbers (3 rows)
            {{-1}, {-2, -3}, {-4, -5, -6}},
            // 7. Left-leaning optimal path
            {{1}, {2, 10}, {3, 20, 30}, {4, 40, 50, 60}},
            // 8. Right-leaning optimal path
            {{1}, {10, 2}, {30, 20, 3}, {60, 50, 40, 4}},
            // 9. Alternating zigzag optimal path
            {{1}, {10, 2}, {3, 20, 30}, {40, 4, 50, 60}},
            // 10. Mixed positive, zero, and negative values
            {{2}, {0, -1}, {3, -4, 2}, {-2, 1, 5, -3}},
            // 11. Uniform costs throughout
            {{3}, {3, 3}, {3, 3, 3}, {3, 3, 3, 3}},
            // 12. 5-Row complex triangle
            {{1}, {2, 3}, {4, 5, 6}, {7, 8, 9, 10}, {11, 12, 13, 14, 15}}
        };

        int[] expected = {
            11,   // 1: 2 + 3 + 5 + 1 = 11
            -10,  // 2: -10
            7,    // 3: 7
            3,    // 4: 1 + 2 = 3
            -4,   // 5: -1 + -3 = -4
            -10,  // 6: -1 + -3 + -6 = -10
            10,   // 7: 1 + 2 + 3 + 4 = 10
            10,   // 8: 1 + 2 + 3 + 4 = 10
            18,   // 9: 1 + 10 + 3 + 4 = 18
            -2,   // 10: 2 + -1 + -4 + 1 = -2
            12,   // 11: 3 * 4 = 12
            25    // 12: 1 + 2 + 4 + 7 + 11 = 25
        };

        String[] descriptions = {
            "LeetCode Ex 1: 4-row standard triangle",
            "LeetCode Ex 2: Single negative cell [-10]",
            "Single positive cell [7]",
            "Two rows positive [[1], [2, 3]]",
            "Two rows negative [[-1], [-2, -3]]",
            "All negative elements (3 rows)",
            "Left-leaning optimal path",
            "Right-leaning optimal path",
            "Alternating zigzag optimal path",
            "Mixed positive, zero, and negative elements",
            "Uniform costs (all elements = 3)",
            "5-Row complex triangle"
        };

        for (int t = 0; t < testData.length; t++) {
            total++;
            List<List<Integer>> triangle = buildTriangle(testData[t]);
            int exp = expected[t];

            int resRec = solver.minimumTotalRecursion(triangle);
            int resMemo = solver.minimumTotalMemo(triangle);
            int resTopTab = solver.minimumTotalTopDownTab(triangle);
            int resUser = solver.minimumTotalUser(triangle);
            int resBotTab = solver.minimumTotalBottomUpTab(triangle);
            int resOpt = solver.minimumTotalOptimal(triangle);
            int resInPlace = solver.minimumTotalInPlace(deepCopy(triangle));

            boolean pass = (resRec == exp) && (resMemo == exp) && (resTopTab == exp)
                    && (resUser == exp) && (resBotTab == exp) && (resOpt == exp) && (resInPlace == exp);

            if (pass) passed++;

            System.out.printf("Test %2d: %-45s | Expected: %4d%n", (t + 1), descriptions[t], exp);
            System.out.printf("         Rec:     %4d -> [%s] | Memo:    %4d -> [%s]%n",
                    resRec, (resRec == exp ? "PASS" : "FAIL"),
                    resMemo, (resMemo == exp ? "PASS" : "FAIL"));
            System.out.printf("         TopTab:  %4d -> [%s] | UserOpt: %4d -> [%s]%n",
                    resTopTab, (resTopTab == exp ? "PASS" : "FAIL"),
                    resUser, (resUser == exp ? "PASS" : "FAIL"));
            System.out.printf("         BotTab:  %4d -> [%s] | Optimal: %4d -> [%s] | InPlace: %4d -> [%s]%n",
                    resBotTab, (resBotTab == exp ? "PASS" : "FAIL"),
                    resOpt, (resOpt == exp ? "PASS" : "FAIL"),
                    resInPlace, (resInPlace == exp ? "PASS" : "FAIL"));
            System.out.println();
        }

        // Visual Trace demonstration
        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (LeetCode Example 1)");
        System.out.println("============================================================================");
        triangleWithTrace(buildTriangle(testData[0]));

        // Summary
        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
