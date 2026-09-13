# Problem 05: Triangle (LeetCode 120 - Medium)

---

## 1. Problem Statement & Rules

Given a `triangle` array, return the **minimum path sum from top to bottom**.

For each step, you may move to an **adjacent number of the row below**.  
More formally, if you are on index `j` on the current row `i`, you may move to either index `j` or index `j + 1` on row `i + 1`:
```text
           (i, j)
          /      \
     (i+1, j)   (i+1, j+1)
```

```text
       [2]                     Row 0
      [3, 4]                   Row 1
     [6, 5, 7]                 Row 2
    [4, 1, 8, 3]               Row 3

    Path: 2 -> 3 -> 5 -> 1 = 11 (Minimum total path sum)
```

### Constraints:
* `1 <= triangle.length <= 200`
* `triangle[0].length == 1`
* `triangle[i].length == triangle[i - 1].length + 1`
* `-10^4 <= triangle[i][j] <= 10^4`

---

## 2. Core Mental Model: Top-Down vs Bottom-Up Convergence

This problem is a classic demonstration of why **direction of traversal** changes the elegance and complexity of a dynamic programming solution.

```text
TOP-DOWN (Apex -> Base)                 BOTTOM-UP (Base -> Apex)
Fixed Start, Divergent Ends             Convergent Ends, Fixed Single Goal

         [ (0,0) ]                                 [ (0,0) ] <--- Global Answer!
          /     \                                    /   \
        [ ]     [ ]                                [ ]   [ ]
       /   \   /   \                              /   \ /   \
     [ ]   [ ] [ ] [ ]                          [ ]   [ ]   [ ]
     / \   / \ / \ / \                          / \   / \   / \
   [?] [?] [?] [?] [?]                        [Base Row Known Costs]
   (Must scan all for min!)                   (Zero boundary conditions!)
```

### Paradigm 1: Top-Down (Apex to Base)
* **Start:** Single cell `(0, 0)`.
* **Destination:** **ANY** cell in the bottom row `n - 1`.
* **The Penalty:**
  1. **Boundary Cases:** Left edge cells `(i, 0)` can only come from `(i - 1, 0)`. Right edge cells `(i, i)` can only come from `(i - 1, i - 1)`. Internal cells come from `min(left, right)`.
  2. **Final Scan:** After finishing all rows, you must execute an extra `O(n)` search loop across the entire bottom row to find `min(dp[n - 1][0...n - 1])`.

### Paradigm 2: Bottom-Up (Base to Apex — The Staff Masterstroke)
* **Start:** The bottom row `n - 1`. Base costs are **already finalized and known** (`dp[n - 1][j] = triangle[n - 1][j]`).
* **Destination:** The single apex `(0, 0)`!
* **The Masterstroke Advantages:**
  1. **Zero Boundary Checks!** From cell `(i, j)`, its two children `(i + 1, j)` and `(i + 1, j + 1)` are **always strictly within bounds** because row `i + 1` is strictly wider than row `i`! No `j == 0` check, no `j == i` check.
  2. **Zero Sentinels / `Integer.MAX_VALUE` Needed!**
  3. **Zero Final Min Scan!** All path choices naturally converge upward into a single number at `dp[0][0]` (or `dp[0]` in 1D array)!

---

## 3. Comprehensive Walkthrough of All Approaches

---

### Approach 1: Top-Down Recursion (Brute Force)
Starting at apex `(0, 0)`, explore both branches down to the base row:

```java
public int minimumTotal(List<List<Integer>> triangle) {
    return rec(0, 0, triangle);
}

private int rec(int i, int j, List<List<Integer>> triangle) {
    if (i == triangle.size() - 1) {
        return triangle.get(i).get(j);
    }
    int down = rec(i + 1, j, triangle);
    int diag = rec(i + 1, j + 1, triangle);
    return triangle.get(i).get(j) + Math.min(down, diag);
}
```
* **Time Complexity:** `O(2^n)` (each step branches into 2 choices, total height `n`). TLE on LeetCode.
* **Space Complexity:** `O(n)` (recursion stack depth).

---

### Approach 2: Top-Down Memoization (Cached Recursion)
Avoid recomputing overlapping subproblems by caching states `(i, j)`:

```java
public int minimumTotal(List<List<Integer>> triangle) {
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
```
* **Time Complexity:** `O(n^2)` (total cells in triangle is `n * (n + 1) / 2`).
* **Space Complexity:** `O(n^2)` (memoization table) + `O(n)` (call stack).
* **Important Detail:** Because triangle values can be negative (`-10^4 <= val <= 10^4`), total path sums can be `-1`. Using primitive `int[][]` with `-1` is dangerous! Use `Integer[][]` initialized with `null`.

---

### Approach 3: Top-Down Tabulation (2D Array with Final Min Scan)
Iterate row `1` down to `n - 1`:

```java
public int minimumTotal(List<List<Integer>> triangle) {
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

    // Must scan last row to find global minimum
    int minPath = dp[n - 1][0];
    for (int j = 1; j < n; j++) {
        minPath = Math.min(minPath, dp[n - 1][j]);
    }
    return minPath;
}
```
* **Time Complexity:** `O(n^2)`.
* **Space Complexity:** `O(n^2)`.

---

### Approach 4: User's Top-Down Space-Optimized (Rolling Arrays with Sentinel)
The user's submitted solution compresses row storage down to `O(n)` using `prev` and `curr` arrays filled with `Integer.MAX_VALUE`:

```java
public int minimumTotal(List<List<Integer>> triangle) {
    int m = triangle.size();
    int[] prev = new int[m];
    Arrays.fill(prev, Integer.MAX_VALUE);
    prev[0] = triangle.get(0).get(0);

    for (int i = 1; i < m; i++) {
        int[] curr = new int[m];
        Arrays.fill(curr, Integer.MAX_VALUE);
        for (int j = 0; j < triangle.get(i).size(); j++) {
            if (j == 0) curr[j] = triangle.get(i).get(j) + prev[j];
            else curr[j] = triangle.get(i).get(j) + Math.min(prev[j - 1], prev[j]);
        }
        prev = curr;
    }

    int minPathSum = Integer.MAX_VALUE;
    for (int a : prev) minPathSum = Math.min(minPathSum, a);
    return minPathSum;
}
```
* **Clever Insight:** At `j == i` (right edge), `prev[i]` holds `Integer.MAX_VALUE`. Thus `Math.min(prev[j - 1], prev[j])` correctly ignores the non-existent right parent and selects `prev[j - 1]`.
* **Room for Improvement:** Allocates a new array on every row, relies on `Integer.MAX_VALUE` sentinels, and requires an extra `O(n)` scan at the end.

---

### Approach 5: Bottom-Up Tabulation (Base to Apex — Zero Boundary Checks)
Flip the problem upside-down! Start with the base row and collapse upward to `(0, 0)`:

```java
public int minimumTotal(List<List<Integer>> triangle) {
    int n = triangle.size();
    int[][] dp = new int[n][n];

    // Base case: initialize bottom-most row
    for (int j = 0; j < n; j++) {
        dp[n - 1][j] = triangle.get(n - 1).get(j);
    }

    // Collapse upward from row n - 2 down to 0
    for (int i = n - 2; i >= 0; i--) {
        for (int j = 0; j <= i; j++) {
            dp[i][j] = triangle.get(i).get(j) + Math.min(dp[i + 1][j], dp[i + 1][j + 1]);
        }
    }

    return dp[0][0]; // Global minimum is directly at apex!
}
```
* **Notice:** `dp[i + 1][j]` and `dp[i + 1][j + 1]` are **always valid** without any `if-else` guards!
* **Time Complexity:** `O(n^2)`.
* **Space Complexity:** `O(n^2)`.

---

### Approach 6: Globally Optimal: Bottom-Up 1D Space Optimization (Staff Gold)
Notice that to compute row `i`, we only need the values from row `i + 1`. We can maintain a single 1D array of size `n`:

```java
public int minimumTotal(List<List<Integer>> triangle) {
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
```

#### Why This Works In-Place in a Single 1D Array:
Look at `dp[j] = triangle.get(i).get(j) + Math.min(dp[j], dp[j + 1])`:
* When updating index `j`, `dp[j]` holds the child directly below `(i + 1, j)`, and `dp[j + 1]` holds the child to the right `(i + 1, j + 1)`.
* We overwrite `dp[j]` with the new optimal cost for cell `(i, j)`.
* When moving to `j + 1`, we use `dp[j + 1]` (still holding row `i + 1` data) and `dp[j + 2]`.
* **No data corruption! Exactly 1 array allocated, 0 allocations inside the loop, 0 boundary checks, 0 final scan!**

* **Time Complexity:** `O(n^2)`
* **Space Complexity:** **`O(n)`** auxiliary space.

---

### Approach 7: In-Place Modification (O(1) Auxiliary Space)
If mutating the input `List<List<Integer>>` is allowed:

```java
public int minimumTotal(List<List<Integer>> triangle) {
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
```
* **Space Complexity:** **`O(1)`** auxiliary space.

---

## 4. Subtle Pitfalls & Edge Cases

1. **Negative Numbers & Sentinels:**
   - Elements range from `-10^4` to `10^4`.
   - Never initialize memoization tables with `-1`! A path sum of `-1` is a completely valid answer.
2. **Single-Element Triangle (`1 x 1`):**
   - Input: `[[-10]]` => Output: `-10`.
   - The loop `for (int i = n - 2; i >= 0; i--)` does not execute (since `n = 1`, `i = -1`). Returns `dp[0] = -10` immediately.
3. **Boundary Pitfalls in Top-Down:**
   - In Top-Down, forgetting that `j = 0` only has parent `(i - 1, 0)` and `j = i` only has parent `(i - 1, i - 1)` causes `IndexOutOfBoundsException`.
   - Bottom-Up completely eliminates this entire class of bugs!

---

## 5. Comparison Table of Approaches

| Approach | Traversal Direction | Time Complexity | Space Complexity | Boundary Checks | Final Min Loop? | Interview Recommendation |
|---|---|---|---|---|---|---|
| **Brute Force Recursion** | Top-Down | O(2^n) | O(n) | Yes | No | ❌ Unacceptable |
| **Top-Down Memoization** | Top-Down | O(n^2) | O(n^2) + O(n) | Yes | No | 🟡 Good discussion |
| **Top-Down Tabulation** | Top-Down | O(n^2) | O(n^2) | Yes | Yes (O(n)) | 🟡 Acceptable |
| **User Space-Optimized** | Top-Down | O(n^2) | O(n) | Sentinel | Yes (O(n)) | 🟢 Solid User Sol |
| **Bottom-Up Tabulation** | Bottom-Up | O(n^2) | O(n^2) | **None** | **No** | 🟢 Very Clean |
| **Bottom-Up 1D Array** | Bottom-Up | O(n^2) | **O(n)** | **None** | **No** | 💎 **Staff Interview Gold** |
| **In-Place Modification** | Bottom-Up | O(n^2) | **O(1)** aux | **None** | **No** | ⚠️ Mention caveats |

---

## 6. High-Yield Interview Follow-Up Questions

### Follow-Up 1: How do we reconstruct and print the optimal path?
* **Bottom-Up Path Reconstruction:**
  1. Start at the apex `(0, 0)`.
  2. At row `i` and column `j`, inspect the row below:
     - If `dp[i + 1][j] <= dp[i + 1][j + 1]`, step to `(i + 1, j)`.
     - Else, step to `(i + 1, j + 1)`.
  3. Repeat down to row `n - 1`.
* **Complexity:** `O(n)` linear time to trace the exact sequence of numbers!

---

### Follow-Up 2: What if we want the MAXIMUM path sum?
* Simply change `Math.min` to `Math.max`:
  ```text
  dp[j] = triangle.get(i).get(j) + Math.max(dp[j], dp[j + 1]);
  ```
  The logic and space optimizations remain 100% identical.
