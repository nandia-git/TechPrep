# Problem 06: Minimum Falling Path Sum (LeetCode 931 - Medium)

---

## 1. Problem Statement & Rules

Given an `n x n` array of integers `matrix`, return the **minimum sum of any falling path** through `matrix`.

A **falling path** starts at **any element in the first row** and chooses the element in the next row that is either:
* Directly below: `(row + 1, col)`
* Diagonally left: `(row + 1, col - 1)`
* Diagonally right: `(row + 1, col + 1)`

```text
       col 0   col 1   col 2
row 0 [  2       1       3  ]   <-- Can start at ANY cell in row 0
         │     ↙   ↘
row 1 [  6       5       4  ]
                 │     ↙
row 2 [  7       8       9  ]   <-- Can end at ANY cell in row n - 1

Falling Path Choices from (row, col):
               (row, col)
              /    |     \
 (row+1, col-1) (row+1, col) (row+1, col+1)

Optimal Path for above: 1 -> 5 -> 7 = 13 (or 1 -> 4 -> 8 = 13)
```

### Constraints:
* `n == matrix.length == matrix[i].length`
* `1 <= n <= 100`
* `-100 <= matrix[i][j] <= 100` (Negative numbers are possible!)

---

## 2. Core Mental Model: Variable-Start, Variable-End 2D DP

### Subproblem Classification
Unlike problems with fixed start and fixed end (like Unique Paths or Minimum Path Sum from `(0, 0)` to `(m-1, n-1)`), this problem features:
* **Variable Start:** Any cell `(0, j)` in row 0.
* **Variable End:** Any cell `(n - 1, j)` in row `n - 1`.

### The Incoming Choices
To reach cell `(i, j)`, the path must have arrived from row `i - 1` via one of three possible columns:
1. Diagonally Left from: `(i - 1, j - 1)` (if `j > 0`)
2. Directly from Above: `(i - 1, j)`
3. Diagonally Right from: `(i - 1, j + 1)` (if `j + 1 < n`)

```text
(i - 1, j - 1)   (i - 1, j)   (i - 1, j + 1)
         \           |           /
          \          |          /
           ▼         ▼         ▼
                  (i, j)
```

### Recurrence Relation:
Let `dp[i][j]` represent the **minimum path sum to reach cell `(i, j)`**:
```text
dp[i][j] = matrix[i][j] + min(
    j > 0       ? dp[i - 1][j - 1] : infinity,
                  dp[i - 1][j],
    j + 1 < n   ? dp[i - 1][j + 1] : infinity
)
```

### Global Answer:
The path can terminate at **any column** in the final row:
```text
minSum = min_{0 <= j < n} ( dp[n - 1][j] )
```

---

## 3. The 1D Space-Optimization In-Place Overwrite Trap

In standard 2D grid DP (e.g. Unique Paths), cell `(i, j)` only depends on `top` (`dp[j]`) and `left` (`dp[j - 1]`). We could simply write:
```java
dp[j] = matrix[i][j] + Math.min(dp[j], dp[j - 1]);
```
**Why does that FAIL here?**
Because cell `(i, j)` depends on **three** cells: `dp[j - 1]`, `dp[j]`, and `dp[j + 1]`!
* If you overwrite `dp[j]` with row `i`'s result, then when you move to column `j + 1`:
  - `j + 1` needs its left diagonal from row `i - 1` (which was the old `dp[j]`).
  - But `dp[j]` has **already been overwritten** by row `i`'s value! The original value is destroyed!

### How to Overcome This:
1. **Solution A (Two Arrays):** Use `int[] prev` and `int[] curr`, then swap pointers (`prev = curr`).
2. **Solution B (Single Array with `prevVal` Register — Staff Gold):**  
   Save the old `dp[j]` in a scalar variable `prevVal` before overwriting it. That scalar variable becomes the `left` diagonal for the next column `j + 1`! Exactly 1 array allocated, 0 garbage collection overhead.

---

## 4. Comprehensive Walkthrough of All Approaches

---

### Approach 1: Top-Down Recursion (Brute Force)
From row 0, launch recursive explorations across all `n` possible starting columns:

```java
public int minFallingPathSum(int[][] matrix) {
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

    return matrix[i][j] + Math.min(left, Math.min(down, right));
}
```
* **Time Complexity:** `O(3^n)` (3 branching paths per row, height `n`). TLE on LeetCode.
* **Space Complexity:** `O(n)` (recursion stack).

---

### Approach 2: Top-Down Memoization (Cached Multi-Start)
Cache state tuples `(i, j)` to avoid re-evaluating overlapping subproblems:

```java
private static final int UNCOMPUTED = 1_000_000_007;

public int minFallingPathSum(int[][] matrix) {
    int n = matrix.length;
    int[][] memo = new int[n][n];
    for (int[] row : memo) Arrays.fill(row, UNCOMPUTED);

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

    return memo[i][j] = matrix[i][j] + Math.min(left, Math.min(down, right));
}
```
* **Critical Bug to Avoid:** Because elements can be negative (`-100 <= matrix[i][j] <= 100`), a valid path sum can equal `-1`. Filling `memo` with `-1` causes infinite recomputation! Use an impossible sentinel like `1_000_000_007`.
* **Time Complexity:** `O(n^2)`.
* **Space Complexity:** `O(n^2)` + `O(n)` call stack.

---

### Approach 3: Bottom-Up Tabulation (2D Array)
Iterate row-by-row from row 1 down to `n - 1`:

```java
public int minFallingPathSum(int[][] matrix) {
    int n = matrix.length;
    int[][] dp = new int[n][n];

    for (int j = 0; j < n; j++) dp[0][j] = matrix[0][j];

    for (int i = 1; i < n; i++) {
        for (int j = 0; j < n; j++) {
            int left = (j > 0) ? dp[i - 1][j - 1] : Integer.MAX_VALUE;
            int down = dp[i - 1][j];
            int right = (j + 1 < n) ? dp[i - 1][j + 1] : Integer.MAX_VALUE;

            dp[i][j] = matrix[i][j] + Math.min(left, Math.min(down, right));
        }
    }

    int minSum = dp[n - 1][0];
    for (int j = 1; j < n; j++) minSum = Math.min(minSum, dp[n - 1][j]);
    return minSum;
}
```
* **Time Complexity:** `O(n^2)`.
* **Space Complexity:** `O(n^2)`.

---

### Approach 4: Two-Array Space Optimization (`prev` & `curr`)
Keep only the previous row and current row in memory, swapping pointers:

```java
public int minFallingPathSum(int[][] matrix) {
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
        int[] temp = prev;
        prev = curr;
        curr = temp;
    }

    int minSum = prev[0];
    for (int j = 1; j < n; j++) minSum = Math.min(minSum, prev[j]);
    return minSum;
}
```
* **Time Complexity:** `O(n^2)`.
* **Space Complexity:** `O(n)` (2 arrays of size `n`).

---

### Approach 5: Globally Optimal: Single 1D Array with `prevVal` Register (Staff Gold)
Collapse storage into **exactly one 1D array** without corruption using a scalar register `prevVal`:

```java
public int minFallingPathSum(int[][] matrix) {
    int n = matrix.length;
    int[] dp = matrix[0].clone();

    for (int i = 1; i < n; i++) {
        int prevVal = dp[0]; // Holds the old dp[j - 1] value

        for (int j = 0; j < n; j++) {
            int left = (j > 0) ? prevVal : Integer.MAX_VALUE;
            int down = dp[j];
            int right = (j + 1 < n) ? dp[j + 1] : Integer.MAX_VALUE;

            int temp = dp[j]; // Capture current value before overwriting
            dp[j] = matrix[i][j] + Math.min(left, Math.min(down, right));
            prevVal = temp;   // Saved as left diagonal for next column
        }
    }

    int minSum = dp[0];
    for (int j = 1; j < n; j++) minSum = Math.min(minSum, dp[j]);
    return minSum;
}
```
* **Why it works:** `temp` catches the old value before it is overwritten. `prevVal` passes it forward to column `j + 1`.
* **Time Complexity:** `O(n^2)`
* **Space Complexity:** **`O(n)`** (strictly 1 array, 0 allocations in loop).

---

### Approach 6: In-Place Modification (O(1) Auxiliary Space)
If mutating the input matrix is permitted:

```java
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
    for (int j = 1; j < n; j++) minSum = Math.min(minSum, matrix[n - 1][j]);
    return minSum;
}
```
* **Space Complexity:** **`O(1)`** auxiliary space.

---

### Approach 7: Sibling Problem: Maximum Falling Path Sum
If the goal is to **maximize** the falling path sum:
1. Replace `Math.min` with `Math.max`.
2. Replace `Integer.MAX_VALUE` with `Integer.MIN_VALUE` for out-of-bounds sentinels.

```java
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
    for (int j = 1; j < n; j++) maxSum = Math.max(maxSum, dp[j]);
    return maxSum;
}
```

---

## 5. Comparison Table of Approaches

| Approach | Time Complexity | Space Complexity | Extra Arrays | GC Allocations | Interview Recommendation |
|---|---|---|---|---|---|
| **Brute Force Recursion** | O(3^n) | O(n) | 0 | Call stack | ❌ Unacceptable (TLE) |
| **Top-Down Memoization** | O(n^2) | O(n^2) + O(n) | 1 (table) | Heap + stack | 🟡 Good discussion |
| **Bottom-Up Tabulation** | O(n^2) | O(n^2) | 1 (table) | Heap array | 🟢 Standard Gold |
| **Two-Array Rolling DP** | O(n^2) | O(n) | 2 arrays | Minimal | 🟢 Safe Space-Opt |
| **Single 1D Array (`prevVal`)** | O(n^2) | **O(n)** | **1 array** | **0 in loop** | 💎 **Staff Interview Gold** |
| **In-Place Modification** | O(n^2) | **O(1)** aux | **0** | **0** | ⚠️ Mention caveats |

---

## 6. High-Yield Interview Follow-Up Questions

### Follow-Up 1: Non-Zero Shift Variant (LeetCode 1289: Minimum Falling Path Sum II)
* **Question:** What if the next element cannot be in the **same column** as the previous element (i.e. `col_next != col_curr`), but can be in ANY other column?
* **Naive Approach:** For each cell, scanning all `n - 1` columns takes `O(n^3)` time (TLE for `n = 200`).
* **Optimal Optimization in O(n^2):**
  - From the previous row, we only ever need the **minimum** value and the **second minimum** value (with its column index)!
  - If the current column matches the index of the minimum, pick the second minimum! Otherwise, pick the minimum!
  - By tracking `(min1, col1)` and `(min2, col2)` for each row, we transition in `O(1)` per cell -> **`O(n^2)` total time!**

---

### Follow-Up 2: How do we reconstruct and print the optimal falling path?
* **Path Backtracking in O(n):**
  1. Find the column `bestCol` in the last row `n - 1` with the smallest `dp[n - 1][bestCol]`.
  2. For row `i` from `n - 2` down to 0:
     - Compare `dp[i][bestCol - 1]`, `dp[i][bestCol]`, and `dp[i][bestCol + 1]`.
     - Update `bestCol` to the column index with the minimum value.
     - Prepend `matrix[i][bestCol]` to the path list.
* **Complexity:** `O(n)` linear time.
