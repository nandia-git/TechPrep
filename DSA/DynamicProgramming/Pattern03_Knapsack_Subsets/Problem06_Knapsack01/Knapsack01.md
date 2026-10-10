# Problem 06: 0/1 Knapsack Problem
*Classical DP-19 (GeeksforGeeks / Coding Ninjas / Fundamental Knapsack)*

---

## 1. Problem Statement & Mathematical Foundation

You are given weights and values of `n` items, and a knapsack with maximum weight capacity `W`.
Select a subset of items to put into the knapsack such that:
1. The total weight of chosen items does not exceed `W`:
   ```text
   sum(wt[i] * x[i]) <= W,  where x[i] in {0, 1}
   ```
2. The total value of chosen items is maximized:
   ```text
   maximize sum(val[i] * x[i])
   ```
3. Each item can either be chosen **ONCE (1)** or **NOT chosen (0)**.

Return the maximum possible value achievable.

### Visual Example:
```text
Input: W = 5, wt = [2, 3, 5], val = [30, 40, 60]

Possible Subsets:
  Pick [wt=2] (val 30)                 --> weight = 2 <= 5, value = 30
  Pick [wt=3] (val 40)                 --> weight = 3 <= 5, value = 40
  Pick [wt=5] (val 60)                 --> weight = 5 <= 5, value = 60
  Pick [wt=2, wt=3] (val 30 + 40 = 70) --> weight = 2 + 3 = 5 <= 5, value = 70 (Optimal!)

Output: 70
```

### Constraints:
* `1 <= n <= 1000`
* `1 <= W <= 1000`
* `1 <= wt[i] <= 1000`
* `1 <= val[i] <= 1000`

---

## 2. Core Mental Model & State Space DAG

### State Definition:
Let `dp[i][w]` represent the **maximum value obtainable** using a subset of items from index `0` to `i` with a knapsack capacity of **AT MOST `w`**.

### The Two Fundamental Choices at Item `i`:
For every item `i`, we have two independent decisions:

1. **Choice 1: Exclude item `i` (Do not pick):**
   * The capacity remains `w`.
   * The value is whatever optimal value was achieved with the previous `i - 1` items:
     ```text
     notPick = dp[i - 1][w]
     ```

2. **Choice 2: Include item `i` (Pick):**
   * Can only be done if the item fits in the current capacity (`wt[i] <= w`).
   * We gain value `val[i]`.
   * The remaining capacity becomes `w - wt[i]`, which must be filled optimally using items from `0` to `i - 1`:
     ```text
     pick = val[i] + dp[i - 1][w - wt[i]]
     ```

### Universal 0/1 Knapsack Recurrence:
```text
dp[i][w] = max(
    dp[i - 1][w],                         // notPick
    wt[i] <= w ? val[i] + dp[i - 1][w - wt[i]] : 0  // pick
)
```

---

## 3. The #1 Classical Knapsack Bug: "Capacity At Most" vs "Exact Weight"

In initial submissions, candidates often write the base row for item 0 like this:
```java
if (wt[0] <= W) dp[0][wt[0]] = val[0]; // BUG!
```

### Why this is a critical invariant error:
`dp[i][w]` means capacity **AT MOST `w`**, NOT **EXACT weight `w`**.
* If an item weighs `2` and the knapsack capacity is `5`, can you put the item in the knapsack? **YES!**
* Having capacity 3, 4, or 5 is strictly *better* than having capacity 2.
* Therefore, for item 0, for **EVERY capacity `w >= wt[0]`**, you CAN pick item 0:
```java
for (int w = wt[0]; w <= W; w++) {
    dp[0][w] = val[0];
}
```

### The Symptom: Scanning for Max at the End
Because only index `wt[0]` was set, subsequent capacities had `0`, causing the final cell `dp[n - 1][W]` to miss the optimal answer. Candidates then add:
```java
int max = 0;
for (int a : dp) max = Math.max(max, a); // Symptom patch
```
With the correct invariant (`dp[0][w] = val[0]` for all `w >= wt[0]`), the value array is **monotonically non-decreasing**:
```text
dp[0] <= dp[1] <= dp[2] <= ... <= dp[W]
```
The optimal answer is **always directly at `dp[W]`**! No linear scan needed.

---

## 4. Why 1D Space Optimization MUST Iterate Right-to-Left

In the 2D recurrence:
```text
dp[i][w] = max(dp[i - 1][w], val[i] + dp[i - 1][w - wt[i]])
```
To compute `dp[i][w]`, we need two values from row `i - 1`:
1. `dp[i - 1][w]` (directly above).
2. `dp[i - 1][w - wt[i]]` (above and to the **left**).

```text
Row i - 1:  [ ... dp[i-1][w - wt[i]] ... dp[i-1][w] ... ]
                     \                      |
Row i:      [ ...         ?          ... dp[i][w]   ... ]
```

### What happens if we iterate Left-to-Right (`w = wt[i]` up to `W`)?
* To compute `dp[w]`, we look at `dp[w - wt[i]]`.
* But because we iterated left-to-right, `dp[w - wt[i]]` has **ALREADY been overwritten** with item `i`'s new value!
* This means item `i` can be picked **again and again** in the same step!
* *(Left-to-right iteration solves Unbounded Knapsack / DP-23, NOT 0/1 Knapsack!)*

### Why Right-to-Left (`w = W` down to `wt[i]`) strictly enforces 0/1:
* When calculating `dp[w]`, the cell `dp[w - wt[i]]` has **NOT YET been modified** in the current loop.
* It still holds the pristine value from the previous item (`i - 1`).
* Each item can only be picked at most once!

---

## 5. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion
* Time Complexity: `O(2^n)`
* Space Complexity: `O(n)` call stack

```java
public int knapsackRec(int W, int[] val, int[] wt) {
    return recHelper(wt.length - 1, W, val, wt);
}

private int recHelper(int index, int W, int[] val, int[] wt) {
    if (W == 0) return 0;
    if (index == 0) {
        return (wt[0] <= W) ? val[0] : 0;
    }

    int notPick = recHelper(index - 1, W, val, wt);
    int pick = (wt[index] <= W) ? val[index] + recHelper(index - 1, W - wt[index], val, wt) : 0;

    return Math.max(pick, notPick);
}
```

---

### Tier 2: Top-Down Memoization
* Time Complexity: `O(n * W)`
* Space Complexity: `O(n * W)` table + `O(n)` call stack

```java
public int knapsackMemo(int W, int[] val, int[] wt) {
    int n = wt.length;
    int[][] dp = new int[n][W + 1];
    for (int[] row : dp) Arrays.fill(row, -1);
    return memoHelper(n - 1, W, val, wt, dp);
}

private int memoHelper(int index, int W, int[] val, int[] wt, int[][] dp) {
    if (W == 0) return 0;
    if (index == 0) {
        return (wt[0] <= W) ? val[0] : 0;
    }

    if (dp[index][W] != -1) return dp[index][W];

    int notPick = memoHelper(index - 1, W, val, wt, dp);
    int pick = (wt[index] <= W) ? val[index] + memoHelper(index - 1, W - wt[index], val, wt, dp) : 0;

    return dp[index][W] = Math.max(pick, notPick);
}
```

---

### Tier 3: Bottom-Up 2D Tabulation
* Time Complexity: `O(n * W)`
* Space Complexity: `O(n * W)`

```java
public int knapsackTab(int W, int[] val, int[] wt) {
    int n = wt.length;
    int[][] dp = new int[n][W + 1];

    // Base row: any capacity >= wt[0] can fit item 0
    for (int w = wt[0]; w <= W; w++) {
        dp[0][w] = val[0];
    }

    for (int i = 1; i < n; i++) {
        for (int w = 1; w <= W; w++) {
            int notPick = dp[i - 1][w];
            int pick = (wt[i] <= w) ? dp[i - 1][w - wt[i]] + val[i] : 0;
            dp[i][w] = Math.max(pick, notPick);
        }
    }

    return dp[n - 1][W];
}
```

---

### Tier 4: Space-Optimized 2 Rows (`prev` & `curr`)
* Time Complexity: `O(n * W)`
* Space Complexity: `O(W)`

```java
public int knapsackTwoRows(int W, int[] val, int[] wt) {
    int n = wt.length;
    int[] prev = new int[W + 1];

    for (int w = wt[0]; w <= W; w++) {
        prev[w] = val[0];
    }

    for (int i = 1; i < n; i++) {
        int[] curr = new int[W + 1];
        for (int w = 1; w <= W; w++) {
            int notPick = prev[w];
            int pick = (wt[i] <= w) ? prev[w - wt[i]] + val[i] : 0;
            curr[w] = Math.max(pick, notPick);
        }
        prev = curr;
    }

    return prev[W];
}
```

---

### Tier 5: Single 1D Array Backwards Traversal (Staff / Senior Flex)
* Time Complexity: `O(n * W)`
* Space Complexity: `O(W)` with **only 1 array**!
* **Why this is ultra-clean:**
  Starting `dp` as all zeros means item 0 is naturally processed on the very first iteration without any separate base row initialization!

```java
public int knapsack1D(int W, int[] val, int[] wt) {
    int n = wt.length;
    int[] dp = new int[W + 1];

    for (int i = 0; i < n; i++) {
        for (int w = W; w >= wt[i]; w--) {
            dp[w] = Math.max(dp[w], dp[w - wt[i]] + val[i]);
        }
    }

    return dp[W];
}
```

---

## 6. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Extra Allocations | Invariant Safety | Practical Interview Verdict |
|---|---|---|---|---|---|
| **1. Pure Recursion** | O(2^n) | O(n) | Stack frames | High | Baseline mental model only |
| **2. Top-Down Memoization** | O(n * W) | O(n * W) | 1 2D array + stack | High | Good when capacities are sparse |
| **3. Bottom-Up 2D Tabulation** | O(n * W) | O(n * W) | 1 2D array | High (with `w >= wt[0]`) | Standard textbook answer |
| **4. Space-Optimized (2 Rows)** | O(n * W) | O(W) | 1 array per item | High | Solid pass |
| **5. Space-Optimized (1D Backwards)** | **O(n * W)** | **O(W)** | **1 array total** | **Highest (no base row code needed!)** | 💎 **Optimal Senior Choice** |

---

## 7. Crucial Interview Follow-Ups

### 1. Why does Greedy by Value-to-Weight Ratio Fail for 0/1 Knapsack?
In **Fractional Knapsack**, greedy sorting by `val / wt` ratio is optimal because we can take partial fractions of an item.
In **0/1 Knapsack**, greedy fails because taking a high-ratio item might leave an awkward amount of unused capacity that cannot be filled by remaining items:
* Example: `W = 7`, items: `(wt=1, val=1)`, `(wt=3, val=4)`, `(wt=4, val=5)`, `(wt=5, val=7)`.
* Greedy choice takes item `(wt=1, val=1)` or `(wt=5, val=7)` and achieves value 8.
* Optimal combination takes `(wt=3, val=4)` and `(wt=4, val=5)` with total weight 7 and value **9**!

### 2. What if Knapsack Capacity `W` is Huge (e.g. `W = 10^9`), but `n <= 100` and `val[i] <= 1000`?
* Standard DP table of size `W = 10^9` causes immediate **Memory Limit Exceeded (MLE)**.
* **The Inverted DP Trick:**
  Instead of finding max value for capacity `w`, define:
  `dp[i][v] = minimum weight needed to achieve exact value v`.
  Maximum possible value = `n * max(val[i]) = 100 * 1000 = 100,000`.
  Now the DP table is size `100 x 100,000`, which easily runs in `O(n * totalVal)`!
  At the end, scan backwards for the largest value `v` whose `dp[n - 1][v] <= W`.
