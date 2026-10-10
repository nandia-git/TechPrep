# Problem 04: Minimum Path Sum (LeetCode 64 - Medium)

---

## 1. Problem Statement & Rules

Given an `m x n` grid filled with non-negative numbers, find a path from the top-left corner `(0, 0)` to the bottom-right corner `(m - 1, n - 1)` which **minimizes the sum of all numbers along its path**.

**Movement Rule:** You can **only move either Down or Right** at any point in time.

```text
  (0, 0) Start
    ┌─────┬─────┬─────┐
    │  1  │  3  │  1  │
    ├─────┼─────┼─────┤
    │  1  │  5  │  1  │   Optimal Path: 1 -> 3 -> 1 -> 1 -> 1 = 7
    ├─────┼─────┼─────┤   (Avoids the heavy center '5' and bottom-left '4')
    │  4  │  2  │  1  │
    └─────┴─────┴─────┘
                    (m-1, n-1) Destination
```

### Constraints:
* `m == grid.length`
* `n == grid[i].length`
* `1 <= m, n <= 200`
* `0 <= grid[i][j] <= 200`

---

## 2. Core Mental Model

### The Subproblem DAG (Directed Acyclic Graph)
Because the robot can only move **Right** and **Down**, to arrive at cell `(i, j)`, the robot must have arrived from one of two immediate predecessors:
1. **The Top Cell:** `(i - 1, j)` (by moving Down)
2. **The Left Cell:** `(i, j - 1)` (by moving Right)

```text
            (i - 1, j) [Top Neighbor]
                 │
                 ▼ (Down)
(i, j - 1) ───► (i, j)  cost = grid[i][j] + min(Top, Left)
 [Left Neighbor]
```

### Recurrence Relation:
Let `dp[i][j]` represent the **minimum path sum from `(0, 0)` to `(i, j)`**.
```text
dp[i][j] = grid[i][j] + min(dp[i - 1][j], dp[i][j - 1])
```

### Base Cases:
* **Starting Cell:** `dp[0][0] = grid[0][0]`.
* **First Row (`i = 0`):** Can only be reached from the Left:
  ```text
  dp[0][j] = dp[0][j - 1] + grid[0][j]
  ```
* **First Column (`j = 0`):** Can only be reached from the Top:
  ```text
  dp[i][0] = dp[i - 1][0] + grid[i][0]
  ```

---

## 3. Deep Walkthrough of User's Solutions

The user structured their implementation into 4 progressive tiers:

### Stage 1: Recursion (Top-Down Brute Force)
```java
public int minPathSum(int[][] grid) {
    int m = grid.length;
    int n = grid[0].length;
    return minPath(m - 1, n - 1, grid);
}

public int minPath(int m, int n, int[][] grid) {
    if (m == 0 && n == 0) return grid[0][0];
    int top = m > 0 ? minPath(m - 1, n, grid) : Integer.MAX_VALUE;
    int left = n > 0 ? minPath(m, n - 1, grid) : Integer.MAX_VALUE;
    return grid[m][n] + Math.min(top, left);
}
```
* **Complexity:** Time `O(2^(m + n))` (exponential branching), Space `O(m + n)` (recursion call stack).
* **Strengths:** Excellent sentinel handling: using `Integer.MAX_VALUE` for out-of-bounds cells ensures `Math.min` ignores invalid directions.

---

### Stage 2: Memoization (Top-Down with Cache)
```java
public int minPathSum(int[][] grid) {
    int m = grid.length;
    int n = grid[0].length;
    int[][] dp = new int[m][n];
    for (int[] arr : dp) Arrays.fill(arr, -1);
    return minPath(m - 1, n - 1, grid, dp);
}

public int minPath(int m, int n, int[][] grid, int[][] dp) {
    if (m == 0 && n == 0) return grid[0][0];
    if (dp[m][n] != -1) return dp[m][n];
    int top = m > 0 ? minPath(m - 1, n, grid, dp) : Integer.MAX_VALUE;
    int left = n > 0 ? minPath(m, n - 1, grid, dp) : Integer.MAX_VALUE;
    dp[m][n] = grid[m][n] + Math.min(top, left);
    return dp[m][n];
}
```
* **Complexity:** Time `O(m * n)` (every subproblem solved once), Space `O(m * n)` (table) + `O(m + n)` (call stack).
* **Correctness with Zero Values:** Since `grid[i][j] >= 0`, path sums are always `>= 0`. Thus `-1` is an unambiguous sentinel for uncomputed states.

---

### Stage 3: Tabulation (Bottom-Up 2D DP)
```java
public int minPathSum(int[][] grid) {
    int m = grid.length;
    int n = grid[0].length;
    int[][] dp = new int[m][n];

    for (int i = 0; i < m; i++) {
        for (int j = 0; j < n; j++) {
            if (i == 0 && j == 0) dp[0][0] = grid[0][0];
            else {
                int top = i > 0 ? dp[i - 1][j] : Integer.MAX_VALUE;
                int left = j > 0 ? dp[i][j - 1] : Integer.MAX_VALUE;
                dp[i][j] = grid[i][j] + Math.min(top, left);
            }
        }
    }
    return dp[m - 1][n - 1];
}
```
* **Complexity:** Time `O(m * n)`, Space `O(m * n)`.
* **Strengths:** Completely iterative; immune to `StackOverflowError`.

---

### Stage 4: User's Space Optimization (1D Row Buffer)
```java
public int minPathSum(int[][] grid) {
    int m = grid.length;
    int n = grid[0].length;
    int[] dp = new int[n];

    for (int i = 0; i < m; i++) {
        for (int j = 0; j < n; j++) {
            if (i == 0 && j == 0) dp[0] = grid[i][j];
            else if (i == 0) dp[j] = grid[i][j] + dp[j - 1];
            else {
                int top = i > 0 ? dp[j] : Integer.MAX_VALUE;
                int left = j > 0 ? dp[j - 1] : Integer.MAX_VALUE;
                dp[j] = grid[i][j] + Math.min(top, left);
            }
        }
    }
    return dp[n - 1];
}
```
* **Complexity:** Time `O(m * n)`, Space `O(n)`.
* **Insight:** Collapses row storage to a single 1D buffer.

---

## 4. Subtle Pitfalls & Edge Cases

1. **Integer Overflow Hazard with Sentinels (`Integer.MAX_VALUE + val`):**
   - In Java, `Integer.MAX_VALUE + 1 = -2147483648` (32-bit signed overflow).
   - If both `top` and `left` were `Integer.MAX_VALUE`, `grid[m][n] + Math.min(top, left)` would become negative and corrupt the minimum!
   - In the user's code, `if (m == 0 && n == 0)` intercepts the origin, ensuring that for every other cell at least one incoming direction is valid (`m > 0` or `n > 0`). Thus `Math.min(top, left)` never evaluates to `Integer.MAX_VALUE`.
   - **Interview Tip:** Explicitly explain to the interviewer why you don't overflow when using `Integer.MAX_VALUE`.
2. **Single Cell Grid (`1 x 1`):**
   - Input: `[[5]]` => Output: `5`. Both `m=1, n=1`. Returns `grid[0][0]` immediately.
3. **Zero Cost Grid:**
   - Input: `[[0, 0], [0, 0]]` => Output: `0`.
4. **Single Row or Single Column (`1 x N` or `M x 1`):**
   - Only one single linear path exists. The answer is simply the cumulative prefix sum along that row or column.

---

## 5. All Alternative & Optimal Solutions

### Staff Optimal: Streamlined 1D Rolling Array DP
We can eliminate the nested conditional branching inside the inner loop by separating the base row initialization:

```java
public int minPathSum(int[][] grid) {
    int m = grid.length;
    int n = grid[0].length;
    int[] dp = new int[n];

    // Initialize row 0 (cumulative prefix sums)
    dp[0] = grid[0][0];
    for (int j = 1; j < n; j++) {
        dp[j] = dp[j - 1] + grid[0][j];
    }

    // Process remaining rows
    for (int i = 1; i < m; i++) {
        dp[0] += grid[i][0]; // First column can only come from above
        for (int j = 1; j < n; j++) {
            dp[j] = grid[i][j] + Math.min(dp[j], dp[j - 1]); // dp[j] = top, dp[j-1] = left
        }
    }
    return dp[n - 1];
}
```

---

### Senior / Staff Flex: Dimension-Flipping 1D Array — O(min(m, n)) Space

#### The Real-World Engineering Problem:
In standard row-wise DP, the buffer size is permanently fixed to `n` (the number of columns).
* If `m = 100,000` and `n = 3`: Row-wise DP uses `int[3]` (3 integers).
* If `m = 3` and `n = 100,000`: Row-wise DP uses `int[100000]` (100,000 integers = 400 KB).

#### The Dimension-Flipping Solution:
* If `m < n`: Traverse **column-by-column** with a buffer of size `m`!
* If `n <= m`: Traverse **row-by-row** with a buffer of size `n`!
* **Guaranteed Space Complexity:** **`O(min(m, n))`** under all inputs!

```java
public int minPathSumMinDimension(int[][] grid) {
    int m = grid.length;
    int n = grid[0].length;

    // Case 1: Short & Wide Grid (m < n) -> Roll column-wise with size m
    if (m < n) {
        int[] dp = new int[m];
        dp[0] = grid[0][0];
        for (int i = 1; i < m; i++) {
            dp[i] = dp[i - 1] + grid[i][0];
        }

        for (int j = 1; j < n; j++) {
            dp[0] += grid[0][j]; // First row can only come from left
            for (int i = 1; i < m; i++) {
                dp[i] = grid[i][j] + Math.min(dp[i], dp[i - 1]); // dp[i] = left, dp[i-1] = top
            }
        }
        return dp[m - 1];
    }
    // Case 2: Tall & Narrow Grid (n <= m) -> Roll row-wise with size n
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
```

---

### Alternative: In-Place DP (O(1) Auxiliary Space)
If mutating the input matrix is permissible:

```java
public int minPathSumInPlace(int[][] grid) {
    int m = grid.length;
    int n = grid[0].length;

    for (int j = 1; j < n; j++) grid[0][j] += grid[0][j - 1];
    for (int i = 1; i < m; i++) grid[i][0] += grid[i - 1][0];

    for (int i = 1; i < m; i++) {
        for (int j = 1; j < n; j++) {
            grid[i][j] += Math.min(grid[i - 1][j], grid[i][j - 1]);
        }
    }
    return grid[m - 1][n - 1];
}
```
* **Production Caveat:** Mutating input arguments violates purity and causes concurrency race conditions in multi-threaded production applications.

---

### Graph Perspective: Why DP Beats Dijkstra's Algorithm
This problem can be modeled as finding the shortest path on a weighted graph with `V = m * n` vertices and `E = 2 * m * n` edges.
* **Dijkstra's Algorithm:** Operates on general graphs in `O(E * log V) = O((m * n) * log(m * n))`.
* **Dynamic Programming:** Because movement is restricted to Right and Down, the graph is a **Directed Acyclic Graph (DAG)**. On a DAG, shortest path can be found in strict topological order in **`O(V + E) = O(m * n)` linear time**, completely bypassing the priority queue overhead!

---

## 6. Comparison Table of Approaches

| Approach | Time Complexity | Space Complexity | Max Operations (200 x 200) | Memory Footprint | Interview Recommendation |
|---|---|---|---|---|---|
| **Brute Force Recursion** | O(2^(m + n)) | O(m + n) | ~ 2^400 (TLE) | Call stack | ❌ Unacceptable |
| **Top-Down Memoization** | O(m * n) | O(m * n) + O(m + n) | 40,000 | 40,000 ints + stack | 🟡 Good discussion |
| **Bottom-Up Tabulation** | O(m * n) | O(m * n) | 40,000 (~ 1 ms) | 40,000 ints (160 KB) | 🟢 Standard Gold |
| **Streamlined 1D Rolling Array** | O(m * n) | **O(n)** | 40,000 (~ 1 ms) | **200 ints (0.8 KB)** | 🟢 Standard Space-Opt |
| **Dimension-Flipping 1D Array** | O(m * n) | **O(min(m, n))** | 40,000 (~ 1 ms) | **min(m, n) ints** | 💎 **Senior / Staff Flex** |
| **In-Place Modification** | O(m * n) | **O(1)** aux | 40,000 (~ 1 ms) | Zero extra memory | ⚠️ Mention caveats |
| **Dijkstra's Algorithm** | O((m * n) * log(m * n)) | O(m * n) | ~ 600,000 | PriorityQueue heap | ❌ Suboptimal for DAG |

---

## 7. High-Yield Interview Follow-Up Questions

### Follow-Up 1: What if grid weights can be negative?
* **Answer:** DP **still works perfectly** in `O(m * n)` time!
* **Why:** The grid is a DAG. Negative weight edges only break Dijkstra's algorithm (which requires non-negative weights). Negative weights in a DAG never cause negative cycles because you can never cycle backward.

---

### Follow-Up 2: What if we can move in all 4 directions (Up, Down, Left, Right)?
* **Answer:** DP **fails** because cyclic dependencies are introduced (`Top` depends on `Current`, which depends on `Top`).
* **Solution:**
  - If weights are non-negative (`grid[i][j] >= 0`): Use **Dijkstra's Algorithm** with a Priority Queue in `O((m * n) * log(m * n))`.
  - If weights can be negative: Use **Bellman-Ford / SPFA** or detect negative cycles in `O((m * n)^2)`.

---

### Follow-Up 3: How do we reconstruct the exact optimal path taken?
* **Answer:** Once the `dp` table is populated:
  1. Start at destination `(m - 1, n - 1)`.
  2. At any cell `(i, j)`, compare `dp[i - 1][j]` (top) and `dp[i][j - 1]` (left).
  3. Move into the smaller predecessor until reaching `(0, 0)`.
  4. Reverse the collected path.
* **Complexity to reconstruct:** `O(m + n)` linear time.
