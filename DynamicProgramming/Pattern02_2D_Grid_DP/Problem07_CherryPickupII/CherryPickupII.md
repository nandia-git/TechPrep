# Problem 07: Cherry Pickup II (LeetCode 1463 - Hard)
*Also known as: Ninja and his friends (Coding Ninjas / Striver DP Series)*

---

## 1. Problem Statement & Rules

You are given an `n x m` grid representing a field of cherries, where `grid[i][j]` represents the number of cherries you can collect from cell `(i, j)`.

Two robots start harvesting cherries simultaneously:
* **Robot 1 (R1)** starts at the top-left corner: `(0, 0)`.
* **Robot 2 (R2)** starts at the top-right corner: `(0, m - 1)`.

From a cell `(i, j)`, a robot can move to:
* Down-Left: `(i + 1, j - 1)`
* Down: `(i + 1, j)`
* Down-Right: `(i + 1, j + 1)`

```text
Robot 1 (0, 0)                             Robot 2 (0, m - 1)
      \   |   /                                   \   |   /
       v  v  v                                     v  v  v
      Row 1                                       Row 1
        ...                                         ...
   Both Robots advance row-by-row until Row n - 1 (Bottom)
```

### Harvest Rules:
1. Both robots move simultaneously row-by-row down to the last row (`n - 1`).
2. When a robot visits a cell, it picks up all cherries in that cell.
3. **The Collision Rule:** If **both** robots visit the **exact same cell** at the same row (`j1 == j2`), the cherries from that cell are picked **only once**!
4. Both robots must stay inside grid boundaries (`0 <= j1 < m` and `0 <= j2 < m`) at all times.

**Objective:** Return the **maximum number of cherries** collected by both robots together.

### Constraints:
* `n == grid.length`
* `m == grid[i].length`
* `2 <= n, m <= 70`
* `0 <= grid[i][j] <= 100`

---

## 2. Core Mental Model & Paradigm Shifts

### Why Greedy / Two-Pass DP Completely Fails
A common intuition is:
1. Run DP to find the single best path for Robot 1, collect its cherries, and set those cells to `0`.
2. Run DP again for Robot 2 on the modified grid.

**Why this fails:** This greedy strategy exhibits the classic "selfish path" flaw. Robot 1 might greedily grab a path worth `50` cherries, blocking Robot 2 from reaching a cluster worth `100` cherries. A cooperative strategy where Robot 1 takes a path of `40` cherries could enable Robot 2 to take a path of `90` cherries, achieving `130` total cherries (versus `50 + 40 = 90`).

> **Rule:** When two agents interact and share resources, their paths **must be determined simultaneously** in a combined state space!

---

### Collapsing 4D State Space to 3D via Lockstep Traversal
Each robot has a 2D position:
* Robot 1 is at `(r1, c1)`
* Robot 2 is at `(r2, c2)`

At first glance, this suggests a 4D state: `dp[r1][c1][r2][c2]`.
For a `70 x 70` grid, `70^4 = 24,010,000` states (manageable, but excessive).

**Key Insight:** Both robots take **one step down per turn**.
Therefore, after step `i`, **both robots are guaranteed to be on the exact same row:**
```text
r1 == r2 == i
```
We eliminate one dimension entirely!
```text
State: (i, j1, j2)
where:
  i  = current row for both robots (0 <= i < n)
  j1 = column of Robot 1 (0 <= j1 < m)
  j2 = column of Robot 2 (0 <= j2 < m)

Total States: n * m * m = 70 * 70 * 70 = 343,000 states!
```

---

### The 9 Simultaneous Downward Branches
From row `i`, Robot 1 has 3 possible moves (`dj1 in {-1, 0, 1}`) and Robot 2 has 3 possible moves (`dj2 in {-1, 0, 1}`).
Together, there are `3 * 3 = 9` simultaneous transitions:

```text
               Robot 1 Move (dj1)
                 -1    0   +1
               +----+----+----+
           -1  | (-1,-1) | (-1, 0) | (-1,+1) |
Robot 2    ----+----+----+----+
Move (dj2)  0  | ( 0,-1) | ( 0, 0) | ( 0,+1) |
           ----+----+----+----+
           +1  | (+1,-1) | (+1, 0) | (+1,+1) |
               +----+----+----+
```

### The Transition Recurrence:
```text
cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2]

dp[i][j1][j2] = cherries + max_{dj1 in {-1,0,1}, dj2 in {-1,0,1}} (
    dp[i + 1][j1 + dj1][j2 + dj2]
)
```

---

## 3. The Grand Dimensionality Reduction Law in Dynamic Programming

A core architectural pattern in DP is how state spaces contract when advancing across monotonic dimensions:

```text
========================================================================================
                      THE DIMENSIONALITY REDUCTION LAW
========================================================================================

  1D Linear DP          ====>   2 Scalar Variables          O(n)      -->  O(1)
  (e.g., Climbing Stairs, Frog Jump, House Robber, Fibonacci)
  Recurrence: dp[i] depends only on dp[i-1] and dp[i-2].
  Eliminate the entire 1D array by maintaining two scalar registers: prev1, prev2.

----------------------------------------------------------------------------------------

  2D Grid DP            ====>   1 Single 1D Array           O(m * n)  -->  O(n)
  (e.g., Unique Paths, Minimum Path Sum, Triangle, Minimum Falling Path Sum)
  Recurrence: dp[i][j] depends only on row i-1 (and column j-1).
  Eliminate the 2D matrix by maintaining a 1D row buffer of size n.

----------------------------------------------------------------------------------------

  3D Multi-Agent DP     ====>   1 Single 2D Matrix          O(n * m^2) --> O(m^2)
  (e.g., Cherry Pickup II / Ninja and his friends)
  Recurrence: dp[i][j1][j2] depends strictly on row i+1 across all (j1, j2) pairs.
  Eliminate the 3D cube by rolling two 2D matrices (curr and next) of size m x m.

========================================================================================
  GENERAL PRINCIPLE:
  Whenever a dimension advances strictly monotonically (+1 or -1) and transitions
  look back at most 1 step, that leading dimension CAN ALWAYS BE PROJECTED AWAY!
  k-Dimensional DP State Space ===> (k - 1)-Dimensional Rolling Buffer
========================================================================================
```

---

## 4. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (Brute Force)
* Explores all `9` choices across `n` rows.
* Time: `O(9^n)`. For `n = 70`, `9^70` operations (impossible without memoization).
* Value: Provides the exact recursive contract and base conditions.

```java
public int solveRec(int i, int j1, int j2, int n, int m, int[][] grid) {
    // 1. Boundary check
    if (j1 < 0 || j1 >= m || j2 < 0 || j2 >= m) return -1_000_000_000;

    // Harvest current cell
    int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];

    // 2. Base case: bottom row reached
    if (i == n - 1) return cherries;

    // 3. Try all 9 combinations
    int maxNext = -1_000_000_000;
    for (int dj1 = -1; dj1 <= 1; dj1++) {
        for (int dj2 = -1; dj2 <= 1; dj2++) {
            maxNext = Math.max(maxNext, solveRec(i + 1, j1 + dj1, j2 + dj2, n, m, grid));
        }
    }
    return cherries + maxNext;
}
```

---

### Tier 2: Top-Down Memoization (3D DP Table)
* Table size: `dp[n][m][m]`, initialized with `-1`.
* Time Complexity: `O(n * m^2 * 9) = O(n * m^2)`.
* Space Complexity: `O(n * m^2)` auxiliary heap memory + `O(n)` call stack.

```java
public int solveMemo(int i, int j1, int j2, int n, int m, int[][] grid, int[][][] dp) {
    if (j1 < 0 || j1 >= m || j2 < 0 || j2 >= m) return -1_000_000_000;
    if (dp[i][j1][j2] != -1) return dp[i][j1][j2];

    int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];
    if (i == n - 1) return dp[i][j1][j2] = cherries;

    int maxNext = -1_000_000_000;
    for (int dj1 = -1; dj1 <= 1; dj1++) {
        for (int dj2 = -1; dj2 <= 1; dj2++) {
            maxNext = Math.max(maxNext, solveMemo(i + 1, j1 + dj1, j2 + dj2, n, m, grid, dp));
        }
    }
    return dp[i][j1][j2] = cherries + maxNext;
}
```

---

### Tier 3: Bottom-Up 3D Tabulation
* We fill from the bottom row (`i = n - 1`) backwards to row `0`.
* Eliminates call-stack overhead.

```java
public int cherryPickupTabulation(int[][] grid) {
    int n = grid.length, m = grid[0].length;
    int[][][] dp = new int[n][m][m];

    // Base case: row n - 1
    for (int j1 = 0; j1 < m; j1++) {
        for (int j2 = 0; j2 < m; j2++) {
            dp[n - 1][j1][j2] = (j1 == j2) ? grid[n - 1][j1] : grid[n - 1][j1] + grid[n - 1][j2];
        }
    }

    // Traverse upwards
    for (int i = n - 2; i >= 0; i--) {
        for (int j1 = 0; j1 < m; j1++) {
            for (int j2 = 0; j2 < m; j2++) {
                int cherries = (j1 == j2) ? grid[i][j1] : grid[i][j1] + grid[i][j2];
                int maxNext = -1_000_000_000;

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
    return dp[0][0][m - 1];
}
```

---

### Tier 4: Space-Optimized 2D Rolling Buffer (3D -> 2D)
* Since `dp[i]` depends **only** on `dp[i + 1]`, we do not need to store all `n` layers!
* We only need two `m x m` matrices: `next` (for row `i + 1`) and `curr` (for row `i`).
* Auxiliary space drops from `70 * 70 * 70 = 343,000` ints down to `2 * 70 * 70 = 9,800` ints (**97.1% memory reduction**).

```java
public int cherryPickupSpaceOptimizedSwap(int[][] grid) {
    int n = grid.length, m = grid[0].length;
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
                int maxNext = -1_000_000_000;

                for (int dj1 = -1; dj1 <= 1; dj1++) {
                    for (int dj2 = -1; dj2 <= 1; dj2++) {
                        int nj1 = j1 + dj1, nj2 = j2 + dj2;
                        if (nj1 >= 0 && nj1 < m && nj2 >= 0 && nj2 < m) {
                            maxNext = Math.max(maxNext, next[nj1][nj2]);
                        }
                    }
                }
                curr[j1][j2] = cherries + maxNext;
            }
        }
        // O(1) pointer swap avoids copying m x m elements
        int[][] temp = next;
        next = curr;
        curr = temp;
    }

    return next[0][m - 1];
}
```

---

### Tier 5: Senior / Staff Flex — Symmetry Optimization (`j1 <= j2`)
* **Mathematical Invariant:** Robot 1 at `col A` and Robot 2 at `col B` collects the **exact same cherries** as Robot 1 at `col B` and Robot 2 at `col A`.
* States `(i, j1, j2)` and `(i, j2, j1)` are identical mirror images!
* By enforcing `j1 <= j2`, we evaluate only the upper triangle of the `m x m` table:
  `m * (m + 1) / 2` pairs instead of `m^2`.
* For `m = 70`: `2,485` cell pairs instead of `4,900` pairs (**~50% speedup**).

---

## 5. Subtle Traps & Edge Cases

1. **Integer Underflow Hazard:**
   - If you use `Integer.MIN_VALUE` for invalid paths, adding `cherries` (e.g. `grid[i][j1] >= 0`) causes integer overflow wrap-around:
     `Integer.MIN_VALUE + 5 = -2147483643` (still negative), but if negated or added again it can become positive!
   - Always use a safe sentinel like `-1_000_000_000` (`-1e9`).

2. **Both Robots on Same Cell (`j1 == j2`):**
   - Must only count `grid[i][j1]` once, never twice.

3. **Array Copy vs Pointer Swap:**
   - In user's original code, `next[j1][j2] = curr[j1][j2]` runs in an `O(m^2)` loop every row.
   - Using pointer swap `temp = next; next = curr; curr = temp;` is `O(1)` per row and generates 0 garbage collection.

---

## 6. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Auxiliary Memory | Array Allocations | Practical Interview Verdict |
|---|---|---|---|---|---|
| **1. Pure Recursion** | O(9^n) | O(n) | O(n) stack | 0 | Baseline conceptual formulation |
| **2. 3D Memoization** | O(n * m^2) | O(n * m^2) | ~343 KB + stack | 1 3D array | Easiest top-down to write quickly |
| **3. 3D Tabulation** | O(n * m^2) | O(n * m^2) | ~343 KB | 1 3D array | Standard bottom-up answer |
| **4. Space-Optimized (Copy)** | O(n * m^2) | O(m^2) | ~10 KB | 2 2D arrays | User's solution (Standard interview pass) |
| **5. Space-Optimized (Swap)** | O(n * m^2) | **O(m^2)** | **~10 KB** | **2 2D arrays** | 💎 **Optimal interview answer (O(1) swap)** |
| **6. Symmetry Pruning (`j1 <= j2`)** | **O(n * m^2 / 2)** | **O(m^2)** | **~10 KB** | **2 2D arrays** | 🚀 **Senior / Staff Optimization Flex** |

---

## 7. High-Yield Interview Follow-Ups

### Follow-Up 1: Cherry Pickup I (LeetCode 741 - Hard)
* **Question:** In Cherry Pickup I, a single person walks from `(0, 0)` to `(n-1, n-1)` moving only Right/Down, collects cherries, and walks BACK from `(n-1, n-1)` to `(0, 0)` moving only Left/Up.
* **Paradigm Shift:** Walking back from `(n-1, n-1)` to `(0, 0)` is mathematically equivalent to **two people walking forward simultaneously** from `(0, 0)` to `(n-1, n-1)`!
* **Constraint:** At step `k = r1 + c1 = r2 + c2`, both people have taken the exact same total steps `k`.
* **State Reduction:** A 4D state `(r1, c1, r2, c2)` reduces to 3D `(k, r1, r2)` because `c1 = k - r1` and `c2 = k - r2`!

### Follow-Up 2: How would you reconstruct the exact paths for both robots?
* Maintain a `parent[i][j1][j2]` pointer recording the `(dj1, dj2)` choice that achieved `maxNext`.
* Trace forward from `(0, 0, m - 1)` down to row `n - 1`.
* Time to reconstruct: `O(n)`.
