# Problem 10: Unbounded Knapsack (Knapsack with Duplicate Items)

* **Platform / Reference:** GeeksforGeeks / Coding Ninjas (Classical DP-23)
* **Difficulty:** Medium
* **Pattern:** Knapsack / Subsets (Unbounded Knapsack Variant - Maximum Value)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given `n` items, each item having a weight `wt[i]` and a value `val[i]`, and a knapsack with weight capacity `W`.

Find the **maximum total value** that can be put into the knapsack.

**Key Rule:** Unlike 0/1 Knapsack, you are allowed to take **unlimited instances** of any item (each item has infinite supply).

### Example 1:
```text
Input: W = 10, val = [5, 10, 4, 3], wt = [1, 2, 4, 3]
Output: 50
Explanation:
Item 0 has wt = 1, val = 5.
We can pick 10 instances of Item 0: total weight = 10 * 1 = 10, total value = 10 * 5 = 50.
This is the optimal value achievable.
```

### Example 2:
```text
Input: W = 8, val = [10, 40, 50, 70], wt = [1, 3, 4, 5]
Output: 110
Explanation:
Pick Item 1 (wt = 3, val = 40) and Item 3 (wt = 5, val = 70).
Total weight = 3 + 5 = 8. Total value = 40 + 70 = 110.
(Or pick two of Item 1: wt = 6, val = 80; plus two of Item 0: wt = 2, val = 20 -> 100 < 110).
```

### Example 3:
```text
Input: W = 3, val = [1, 1], wt = [2, 1]
Output: 3
Explanation:
Pick 3 instances of Item 1 (wt = 1, val = 1) -> Total weight = 3, total value = 3.
```

### Constraints:
* `1 <= n <= 1000`
* `1 <= W <= 1000`
* `1 <= wt[i] <= 1000`
* `1 <= val[i] <= 1000`

---

## 2. Core Mental Model: 0/1 Knapsack vs. Unbounded Knapsack

The fundamental difference lies in the choice made when an item is **picked**:

```text
+-----------------------+---------------------------------------+---------------------------------------+
| Feature               | 0/1 Knapsack (DP-19)                  | Unbounded Knapsack (DP-23)            |
+-----------------------+---------------------------------------+---------------------------------------+
| Item Supply           | Exactly 1 copy of each item           | Infinite copies of each item          |
| On NOT PICK           | Move to index - 1: f(ind - 1, W)      | Move to index - 1: f(ind - 1, W)      |
| On PICK               | Move to index - 1:                    | STAY on same index:                   |
|                       | val[ind] + f(ind - 1, W - wt[ind])    | val[ind] + f(ind, W - wt[ind])        |
| 1D Loop Direction     | RIGHT to LEFT (W down to wt[i])       | LEFT to RIGHT (wt[i] up to W)         |
+-----------------------+---------------------------------------+---------------------------------------+
```

### The State Transition:
```text
notPick = dp[i - 1][w]
pick    = (wt[i] <= w) ? val[i] + dp[i][w - wt[i]] : 0   // Notice: stays on row i!

dp[i][w] = max(notPick, pick)
```

---

## 3. Deep Walkthrough of User's Solution & Analysis

The user submitted the following recursive formulation:
```java
public int maxHelper(int index, int target, int[] wt, int[] val) {
    if (target == 0) return 0;
    if (index == 0) {
        if (target <= wt[0]) return val[0];  // Bug 1 & Bug 2 here!
        else return 0;
    }

    int notPick = maxHelper(index - 1, target, wt, val);
    int pick = 0;
    if (wt[index] <= target) {
        pick = val[index] + maxHelper(index, target - wt[index], wt, val); // Correct: stays on index!
    }

    return Math.max(notPick, pick);
}
```

### What Went Right:
* **Unbounded Choice:** `pick = val[index] + maxHelper(index, target - wt[index], wt, val)` correctly stays at `index` to allow repeated picks of the current item.
* **Optimal Substructure:** `Math.max(notPick, pick)` correctly combines the binary choice.

### The Two Critical Base Case Flaws:

#### 1. Inverted Inequality:
The user wrote:
```java
if (target <= wt[0]) return val[0];
```
* If remaining capacity `target = 10` and `wt[0] = 2`, the condition `10 <= 2` is **false**, returning `0`!
* We can only pick an item if its weight fits inside the knapsack: `wt[0] <= target`, NOT `target <= wt[0]`.

#### 2. Capped at a Single Copy:
* Even with `wt[0] <= target`, returning `val[0]` assumes you can only take item 0 **once**.
* In an unbounded knapsack, if `target = 10` and `wt[0] = 2`, you can take `10 / 2 = 5` copies of item 0, yielding `5 * val[0]`.
* **The Correct Base Case Formula:**
```java
if (index == 0) {
    return (target / wt[0]) * val[0];
}
```
*(Notice: If `target < wt[0]`, integer division `target / wt[0]` equals `0`, returning `0 * val[0] = 0` automatically!)*

---

## 4. The 1D Space Optimization & Loop Direction Invariant

In 0/1 Knapsack, compressing from 2D to 1D required traversing `w` **backwards** (`W down to wt[i]`) so that `dp[w - wt[i]]` represented the *previous* row's values.

In Unbounded Knapsack, because `pick` references `dp[i][w - wt[i]]` (the *current* row), we traverse **forwards** (`wt[i] up to W`):

```java
int[] dp = new int[W + 1];

for (int i = 0; i < n; i++) {
    for (int w = wt[i]; w <= W; w++) {
        dp[w] = Math.max(dp[w], val[i] + dp[w - wt[i]]);
    }
}

return dp[W];
```

### Why Forward Traversal Naturally Handles Unlimited Items:
Suppose `wt[i] = 2`, `val[i] = 10`, and `W = 6`:
* At `w = 2`: `dp[2] = max(dp[2], 10 + dp[0]) = 10` (1 item).
* At `w = 4`: `dp[4] = max(dp[4], 10 + dp[2]) = 10 + 10 = 20` (2 items, reusing `dp[2]`!).
* At `w = 6`: `dp[6] = max(dp[6], 10 + dp[4]) = 10 + 20 = 30` (3 items, reusing `dp[4]`!).
Each step naturally cascades forward to accumulate as many copies of item `i` as the capacity permits!

---

## 5. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (User's Logic Corrected)
* **Time Complexity:** `O(2^(W / min(wt)))` (Exponential)
* **Space Complexity:** `O(W / min(wt))` call stack

```java
public int unboundedKnapsackRec(int[] wt, int[] val, int n, int W) {
    return maxHelper(n - 1, W, wt, val);
}

private int maxHelper(int index, int target, int[] wt, int[] val) {
    if (target == 0) return 0;
    if (index == 0) {
        return (target / wt[0]) * val[0];
    }

    int notPick = maxHelper(index - 1, target, wt, val);
    int pick = 0;
    if (wt[index] <= target) {
        pick = val[index] + maxHelper(index, target - wt[index], wt, val);
    }

    return Math.max(notPick, pick);
}
```

---

### Tier 2: Top-Down Memoization
* **State:** `dp[index][target]`
* **Time Complexity:** `O(n * W)`
* **Space Complexity:** `O(n * W)` table + `O(W)` recursion stack

```java
public int unboundedKnapsackMemo(int[] wt, int[] val, int n, int W) {
    int[][] dp = new int[n][W + 1];
    for (int[] row : dp) Arrays.fill(row, -1);
    return memoHelper(n - 1, W, wt, val, dp);
}

private int memoHelper(int index, int target, int[] wt, int[] val, int[][] dp) {
    if (target == 0) return 0;
    if (index == 0) {
        return (target / wt[0]) * val[0];
    }

    if (dp[index][target] != -1) return dp[index][target];

    int notPick = memoHelper(index - 1, target, wt, val, dp);
    int pick = 0;
    if (wt[index] <= target) {
        pick = val[index] + memoHelper(index, target - wt[index], wt, val, dp);
    }

    return dp[index][target] = Math.max(notPick, pick);
}
```

---

### Tier 3: 2D Bottom-Up Tabulation
* **State:** `dp[i][w]` = maximum value using items `0` to `i` with capacity `w`.
* **Time Complexity:** `O(n * W)`
* **Space Complexity:** `O(n * W)`

```java
public int unboundedKnapsack2D(int[] wt, int[] val, int n, int W) {
    int[][] dp = new int[n][W + 1];

    // Base row: using only item 0
    for (int w = 0; w <= W; w++) {
        dp[0][w] = (w / wt[0]) * val[0];
    }

    for (int i = 1; i < n; i++) {
        for (int w = 0; w <= W; w++) {
            int notPick = dp[i - 1][w];
            int pick = (wt[i] <= w) ? val[i] + dp[i][w - wt[i]] : 0; // Same row i!
            dp[i][w] = Math.max(notPick, pick);
        }
    }

    return dp[n - 1][W];
}
```

---

### Tier 4: 1D Space-Optimized DP (Globally Optimal)
* **Concept:** Single 1D array of size `W + 1` with left-to-right (forward) traversal.
* **Time Complexity:** `O(n * W)`
* **Space Complexity:** `O(W)`

```java
public int unboundedKnapsack1D(int[] wt, int[] val, int n, int W) {
    int[] dp = new int[W + 1];

    for (int i = 0; i < n; i++) {
        for (int w = wt[i]; w <= W; w++) {
            dp[w] = Math.max(dp[w], val[i] + dp[w - wt[i]]);
        }
    }

    return dp[W];
}
```

---

## 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **1. Pure Recursion** | `O(2^(W / minWt))` | `O(W / minWt)` | Directly follows recursive definition. | Severe TLE. | Baseline conceptual explanation. |
| **2. Memoization** | `O(n * W)` | `O(n * W)` + stack | Caches overlapping subproblems. | Recursion call stack overhead. | Acceptable. |
| **3. 2D Tabulation** | `O(n * W)` | `O(n * W)` | Visualizes row-by-row dependency on same row. | Matrix memory overhead. | Great stepping stone. |
| **4. 1D Space-Optimized** | `O(n * W)` | `O(W)` | Minimalist 6 lines, optimal memory, cache friendly. | Requires understanding forward iteration. | **Globally Optimal (Gold Standard)** |

---

## 7. Subtle Pitfalls & Edge Cases

1. **`W = 0` (Zero Knapsack Capacity):**
   * Can carry nothing -> returns `0`.
2. **Item Weights Larger than `W` (`wt[i] > W` for all `i`):**
   * Knapsack cannot fit any item -> returns `0`.
3. **Item with Weight `1`:**
   * If an item has `wt[i] = 1`, capacity `W` can take `W` copies.
   * `dp[W] = W * val[i]`.
4. **Multiple Items with Same Weight but Different Values:**
   * Greedy choice doesn't always work, but DP naturally picks the maximum ratio item.
5. **Inner Loop Direction:**
   * Forward (`wt[i] up to W`) -> Unbounded knapsack (infinite supply).
   * Backward (`W down to wt[i]`) -> 0/1 knapsack (single use).

---

## 8. Interview Follow-Up Questions

### Question 1: How does Unbounded Knapsack relate to Rod Cutting (DP-24)?
* **Answer:** Rod Cutting is mathematically **identical** to Unbounded Knapsack!
  * Knapsack Capacity `W` $\leftrightarrow$ Rod Length `N`.
  * Item Weight `wt[i]` $\leftrightarrow$ Piece Cut Length `i + 1`.
  * Item Value `val[i]` $\leftrightarrow$ Price of Cut `price[i]`.
  * Unlimited item usage $\leftrightarrow$ Unlimited cuts of length `i`.

### Question 2: What if we need to reconstruct which items and how many copies were chosen?
* **Answer:** Trace backwards through the 1D or 2D DP array:
  * In 2D: At state `(i, w)`, if `dp[i][w] == dp[i - 1][w]`, item `i` was not taken. Else, item `i` was taken, and we transition to `(i, w - wt[i])`.
