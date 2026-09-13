# Problem 03: Unique Paths II (LeetCode 63 - Medium)

---

## 1. Problem Statement & Rules

You are given an `m x n` integer array `obstacleGrid`. There is a robot initially located at the top-left corner `(0, 0)`. The robot tries to move to the bottom-right corner `(m - 1, n - 1)`.

At any point in time, the robot can **only move either Down or Right**.

An obstacle and empty space are marked as `1` and `0` respectively in `obstacleGrid`. A path that the robot takes cannot include any square that is an obstacle.

Return the **number of possible unique paths** that the robot can take to reach the bottom-right corner.

```text
  (0, 0) Start
    ┌─────┬─────┬─────┐
    │  S  │  .  │  .  │
    ├─────┼─────┼─────┤
    │  .  │  X  │  .  │   X = Obstacle (1)
    ├─────┼─────┼─────┤   . = Empty Space (0)
    │  .  │  .  │  E  │
    └─────┴─────┴─────┘
                    (m-1, n-1) Destination
```

### Constraints:
* `m == obstacleGrid.length`
* `n == obstacleGrid[i].length`
* `1 <= m, n <= 100`
* `obstacleGrid[i][j]` is either `0` or `1`.
* The answer is guaranteed to fit in a 32-bit signed integer.

---

## 2. Core Mental Model

### The Subproblem DAG (Directed Acyclic Graph)
Because the robot can only move **Right** and **Down**, reaching cell `(i, j)` can only happen from:
1. **The Top cell:** `(i - 1, j)` (moving Down into `(i, j)`)
2. **The Left cell:** `(i, j - 1)` (moving Right into `(i, j)`)

```text
            (i - 1, j) [Top]
                 │
                 ▼ (Down)
(i, j - 1) ───► (i, j)
 [Left]  (Right)
```

### The Obstacle Invariant
Unlike Unobstructed Unique Paths (LeetCode 62) where every cell is accessible, obstacles disrupt path propagation:
1. If cell `(i, j)` contains an obstacle (`obstacleGrid[i][j] == 1`):
   ```text
   dp[i][j] = 0
   ```
   *No paths can pass through an obstacle.* It acts as a sink/absorber with zero outgoing paths.
2. If cell `(i, j)` is empty (`obstacleGrid[i][j] == 0`):
   ```text
   dp[i][j] = dp[i - 1][j] + dp[i][j - 1]
   ```
   *(with boundary guards for i == 0 or j == 0)*.

### Topological Ordering
Dependencies strictly flow from smaller row/column indices to larger row/column indices:
`(i - 1, j)` and `(i, j - 1)` are always finalized before `(i, j)`.  
Thus, standard **row-major iteration** (`i = 0..m-1`, `j = 0..n-1`) is a valid topological sort.

---

## 3. Deep Walkthrough of User's Solutions

The user submitted a four-stage progression:

### Stage 1: Recursion (Top-Down Brute Force)
```java
public int uniquePathsWithObstacles(int[][] obstacleGrid) {
    int m = obstacleGrid.length;
    int n = obstacleGrid[0].length;
    return pathFinder(m - 1, n - 1, obstacleGrid);
}

public int pathFinder(int m, int n, int[][] obstacleGrid) {
    if (m == 0 && n == 0) return obstacleGrid[0][0] != 1 ? 1 : 0;
    if (m < 0 || n < 0) return 0;
    if (obstacleGrid[m][n] == 1) return 0;
    int top = pathFinder(m - 1, n, obstacleGrid);
    int left = pathFinder(m, n - 1, obstacleGrid);
    return top + left;
}
```
* **Correctness:** Guard order ensures `m < 0 || n < 0` prevents `ArrayIndexOutOfBoundsException` before checking `obstacleGrid[m][n] == 1`.
* **Complexity:** Time `O(2^(m + n))` (exponential branching), Space `O(m + n)` (recursion stack). Gives TLE on larger grids.

---

### Stage 2: Memoization (Top-Down with Cache)
```java
public int uniquePathsWithObstacles(int[][] obstacleGrid) {
    int m = obstacleGrid.length;
    int n = obstacleGrid[0].length;
    int dp[][] = new int[m][n];
    for (int[] arr : dp) Arrays.fill(arr, -1);
    return pathFinder(m - 1, n - 1, obstacleGrid, dp);
}

public int pathFinder(int m, int n, int[][] obstacleGrid, int[][] dp) {
    if (m == 0 && n == 0) return obstacleGrid[0][0] != 1 ? 1 : 0;
    if (m < 0 || n < 0) return 0;
    if (obstacleGrid[m][n] == 1) return 0;
    if (dp[m][n] != -1) return dp[m][n];
    int top = pathFinder(m - 1, n, obstacleGrid, dp);
    int left = pathFinder(m, n - 1, obstacleGrid, dp);
    dp[m][n] = top + left;
    return dp[m][n];
}
```
* **Complexity:** Time `O(m * n)` (each unique subproblem evaluated once), Space `O(m * n)` (table) + `O(m + n)` (call stack).

---

### Stage 3: Tabulation (Bottom-Up 2D DP)
```java
public int uniquePathsWithObstacles(int[][] obstacleGrid) {
    int m = obstacleGrid.length;
    int n = obstacleGrid[0].length;
    int dp[][] = new int[m][n];
    if (obstacleGrid[0][0] == 1) return 0;

    for (int i = 0; i < m; i++) {
        for (int j = 0; j < n; j++) {
            if (i == 0 && j == 0) dp[0][0] = 1;
            else {
                if (obstacleGrid[i][j] == 1) dp[i][j] = 0;
                else {
                    int top = i > 0 ? dp[i - 1][j] : 0;
                    int left = j > 0 ? dp[i][j - 1] : 0;
                    dp[i][j] = top + left;
                }
            }
        }
    }
    return dp[m - 1][n - 1];
}
```
* **Complexity:** Time `O(m * n)`, Space `O(m * n)`.
* **Strengths:** Eliminates recursion stack overhead entirely.

---

### Stage 4: User's Space Optimization (1D Rolling Array)
```java
public int uniquePathsWithObstacles(int[][] obstacleGrid) {
    int m = obstacleGrid.length;
    int n = obstacleGrid[0].length;
    int dp[] = new int[n];

    for (int i = 0; i < n; i++) {
        if (obstacleGrid[0][i] == 1) dp[i] = 0;
        else if (i == 0) dp[i] = 1;
        else dp[i] = dp[i - 1];
    }
    
    if (obstacleGrid[0][0] == 1) return 0;

    for (int i = 1; i < m; i++) {
        for (int j = 0; j < n; j++) {
            if (obstacleGrid[i][j] == 1) dp[j] = 0;
            else {
                int top = dp[j];
                int left = j > 0 ? dp[j - 1] : 0;
                dp[j] = top + left;
            }
        }
    }
    return dp[n - 1];
}
```
* **Insight:** Only the current row and immediately previous row are needed.
* **Complexity:** Time `O(m * n)`, Space `O(n)`.

---

## 4. Subtle Pitfalls & Edge Cases

1. **Obstacle at Start Cell `(0, 0)`:**
   - If `obstacleGrid[0][0] == 1`, the robot cannot even spawn!
   - Result: `0`.
2. **Obstacle at Destination Cell `(m - 1, n - 1)`:**
   - If `obstacleGrid[m - 1][n - 1] == 1`, the destination cannot be stepped on!
   - Result: `0`.
3. **Single Cell Grid (`1 x 1`):**
   - `[[0]]`: Start is destination => `1` unique path (stand still).
   - `[[1]]`: Start is blocked => `0` unique paths.
4. **Obstacle in First Row or First Column:**
   - In a `1 x N` or `M x 1` grid, there is only one linear corridor.
   - Once an obstacle is encountered at index `k`, all subsequent cells `j >= k` in that row (or `i >= k` in that column) become **completely unreachable** (`0` paths).
   - The user's `dp[i] = dp[i - 1]` correctly propagates `0` to the right.
5. **Complete Barrier / Diagonal Wall:**
   - If a diagonal of obstacles cuts off the grid (e.g. `(0, 2)`, `(1, 1)`, `(2, 0)`), no paths can reach the bottom-right. The DP correctly sums `0 + 0 = 0` for all downstream cells.

---

## 5. All Alternative & Optimal Solutions

### Staff Optimal: Unified 1D Rolling Array DP
We can refine the user's space-optimized solution into an ultra-clean **10-line implementation** without needing a separate initialization loop for row 0:

```java
public int uniquePathsWithObstacles(int[][] obstacleGrid) {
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
            // When j == 0 and obstacleGrid[i][0] == 0:
            // dp[0] simply retains its value from the previous row!
        }
    }
    return dp[n - 1];
}
```

#### Why This Works Seamlessly:
* Before row `i = 0`: `dp[0] = 1`, all other `dp[j] = 0`.
* During row `i = 0`:
  * `j = 0`: `obstacleGrid[0][0] == 0`, `j > 0` is false => `dp[0]` stays `1`.
  * `j = 1`: `dp[1] += dp[0]` becomes `0 + 1 = 1`.
  * If `obstacleGrid[0][k] == 1`: `dp[k] = 0`. For all `j > k`, `dp[j] += 0` keeps them at `0`.
* For subsequent rows `i > 0`:
  * At `j = 0`: `dp[0]` already holds `dp[i - 1][0]`. If cell `(i, 0)` is blocked, `dp[0] = 0`. Otherwise, it stays `dp[0]`.
  * For `j > 0`: `dp[j]` (the old value from row `i - 1`) is added to `dp[j - 1]` (the freshly updated value from row `i`, column `j - 1`).

---

### Senior / Staff Flex: Dimension-Flipping 1D Array — O(min(m, n)) Space

#### 1. The Real-World Engineering Motivation (Asymmetric Grids)
In standard row-wise 1D DP, the buffer size is permanently fixed to `n` (the number of columns).
Consider two extreme real-world grid dimensions:
* **Scenario A (Tall & Narrow Grid):** `m = 100,000` rows, `n = 3` columns.
  - Standard row-wise DP uses `int[3]` => **3 integers in memory**. (Excellent!)
* **Scenario B (Short & Wide Strip):** `m = 3` rows, `n = 100,000` columns.
  - Standard row-wise DP uses `int[100000]` => **100,000 integers in memory (400 KB)**.
  - Can we reduce this down to just **3 integers**?

**YES!** By dynamically flipping the traversal orientation:
* When `m < n`, we traverse **column-by-column** and keep a buffer of size `m` (3 integers)!
* When `n <= m`, we traverse **row-by-row** and keep a buffer of size `n`!
* **Guaranteed Space Complexity:** **`O(min(m, n))`** under all inputs!

---

#### 2. The Mathematical Symmetry (Why Column-Wise Traversal Works Identically)

Look at the dependency at any cell `(i, j)`:
```text
            (i - 1, j) [Top Neighbor]
                 │
                 ▼
(i, j - 1) ───► (i, j)
 [Left Neighbor]
```

When rolling **column-by-column** (outer loop `j = 0..n-1`, inner loop `i = 0..m-1`):
* We allocate a buffer of size `m`: `int[] dp = new int[m]`.
* Before evaluating cell `(i, j)`:
  - `dp[i]` has NOT been updated for column `j` yet! Therefore, it holds the value from column `j - 1` at row `i` => **This is the LEFT neighbor `(i, j - 1)`!**
  - `dp[i - 1]` HAS ALREADY been updated for column `j` in the preceding inner iteration => **This is the TOP neighbor `(i - 1, j)`!**
* Therefore, the exact same recurrence holds:
  ```text
  dp[i] = dp[i] (Left) + dp[i - 1] (Top)
  ```
* If `obstacleGrid[i][j] == 1`, simply set `dp[i] = 0`.

---

#### 3. Complete Implementation

```java
public int uniquePathsWithObstaclesMinDimension(int[][] obstacleGrid) {
    int m = obstacleGrid.length;
    int n = obstacleGrid[0].length;
    if (obstacleGrid[0][0] == 1 || obstacleGrid[m - 1][n - 1] == 1) return 0;

    // Case 1: Short & Wide Grid (m < n) -> Roll column-wise with size m
    if (m < n) {
        int[] dp = new int[m];
        dp[0] = 1;

        for (int j = 0; j < n; j++) {
            for (int i = 0; i < m; i++) {
                if (obstacleGrid[i][j] == 1) {
                    dp[i] = 0; // Obstacle blocks path
                } else if (i > 0) {
                    dp[i] += dp[i - 1]; // dp[i] (left) + dp[i - 1] (top)
                }
            }
        }
        return dp[m - 1];
    } 
    // Case 2: Tall & Narrow Grid (n <= m) -> Roll row-wise with size n
    else {
        int[] dp = new int[n];
        dp[0] = 1;

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (obstacleGrid[i][j] == 1) {
                    dp[j] = 0; // Obstacle blocks path
                } else if (j > 0) {
                    dp[j] += dp[j - 1]; // dp[j] (top) + dp[j - 1] (left)
                }
            }
        }
        return dp[n - 1];
    }
}
```

* **Zero Allocations in Loops:** Exactly 1 array is allocated on the heap.
* **L1 Cache Optimization:** The array of size `min(m, n)` effortlessly fits inside the CPU L1 cache line (32-64 KB), virtually eliminating cache misses.

---

### Alternative: In-Place DP (O(1) Auxiliary Space)
If mutating the input matrix is permitted by the interviewer:

```java
public int uniquePathsWithObstaclesInPlace(int[][] obstacleGrid) {
    int m = obstacleGrid.length;
    int n = obstacleGrid[0].length;

    if (obstacleGrid[0][0] == 1) return 0;
    obstacleGrid[0][0] = 1;

    // First row
    for (int j = 1; j < n; j++) {
        obstacleGrid[0][j] = (obstacleGrid[0][j] == 0 && obstacleGrid[0][j - 1] == 1) ? 1 : 0;
    }

    // First column
    for (int i = 1; i < m; i++) {
        obstacleGrid[i][0] = (obstacleGrid[i][0] == 0 && obstacleGrid[i - 1][0] == 1) ? 1 : 0;
    }

    // Interior grid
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
```

> **Interview Advisory on In-Place Modification:**  
> In production code or concurrent environments, mutating input matrices is dangerous (violates idempotency and causes race conditions). The **Dimension-Flipping 1D Array (`O(min(m, n))` space)** is universally preferred in real-world software engineering.

---

## 6. Comparison Table of Approaches

| Approach | Time Complexity | Space Complexity | Max Operations (100 x 100) | Memory Footprint | Interview Recommendation |
|---|---|---|---|---|---|
| **Brute Force Recursion** | O(2^(m + n)) | O(m + n) | ~ 2^200 (TLE) | Call stack | ❌ Unacceptable |
| **Top-Down Memoization** | O(m * n) | O(m * n) + O(m + n) | 10,000 | 10,000 ints + stack | 🟡 Good discussion |
| **Bottom-Up Tabulation** | O(m * n) | O(m * n) | 10,000 (~ 1 ms) | 10,000 ints | 🟢 Standard Gold |
| **Unified 1D Rolling Array** | O(m * n) | **O(n)** | 10,000 (~ 1 ms) | **100 ints (0.4 KB)** | 🟢 Standard Space-Opt |
| **Dimension-Flipping 1D Array** | O(m * n) | **O(min(m, n))** | 10,000 (~ 1 ms) | **min(m, n) ints** | 💎 **Senior / Staff Flex** |
| **In-Place Modification** | O(m * n) | **O(1)** aux | 10,000 (~ 1 ms) | Zero extra memory | ⚠️ Mention caveats |

---

## 7. High-Yield Interview Follow-Up Questions

### Follow-Up 1: What if `m, n` are huge (e.g. 10^5 x 10^5) but obstacles are sparse (e.g. K <= 2000)?
* **Problem:** An `O(m * n)` grid DP takes `10^10` operations and exceeds memory/time limits.
* **Combinatorics + Inclusion-Exclusion DP:**
  - Between any two points `(r1, c1)` and `(r2, c2)`, the number of unobstructed paths is:
    ```text
    Ways(A -> B) = C((r2 - r1) + (c2 - c1), (r2 - r1))
    ```
  - Sort all `K` obstacles in topological order (by row, then column), plus the destination `(m - 1, n - 1)` as obstacle `K + 1`.
  - Let `dp[i]` = number of paths from `(0, 0)` to obstacle `i` **without hitting any other obstacle prior to i**.
  - Recurrence:
    ```text
    dp[i] = Ways((0, 0) -> obs[i]) - sum_{j < i, obs[j] can reach obs[i]} (dp[j] * Ways(obs[j] -> obs[i]))
    ```
  - **Complexity:** `O(K^2)` time and `O(K)` space instead of `O(m * n)`. For `K = 2000`, `K^2 = 4 * 10^6` runs in under 30 ms!

---

### Follow-Up 2: What if the robot can eliminate / jump over up to `k` obstacles?
* This is **LeetCode 1293: Shortest Path in a Grid with Obstacles Elimination**.
* The 2D state is no longer sufficient; state must incorporate remaining obstacle elimination capacity:
  ```text
  State: (row, col, k_remaining)
  ```
* Solved via **Breadth-First Search (BFS)** on a 3D state space in `O(m * n * k)` time.

---

### Follow-Up 3: How do we reconstruct and print a valid path from start to destination?
* Once the `dp` table is populated:
  - Start at `(m - 1, n - 1)`.
  - At any cell `(i, j)`, check which predecessor `(i - 1, j)` or `(i, j - 1)` has `dp > 0`.
  - Step backward into that cell until reaching `(0, 0)`.
  - Reverse the collected coordinates.
* **Time Complexity to reconstruct:** `O(m + n)` linear time.
