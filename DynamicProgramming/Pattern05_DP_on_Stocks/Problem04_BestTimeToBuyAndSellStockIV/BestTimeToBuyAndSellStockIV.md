# Problem 04: Best Time to Buy and Sell Stock IV (At Most K Transactions)

* **LeetCode Number:** 188
* **LeetCode Link:** [Best Time to Buy and Sell Stock IV - LeetCode](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iv/)
* **Difficulty:** Hard
* **Pattern:** DP on Stocks (Multi-Dimensional State Machine / Generalized Bounded Transactions Cap k)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

You are given an integer array `prices` where `prices[i]` is the price of a given stock on the `i`-th day, and an integer `k`.

Find the **maximum profit** you can achieve. You may complete **at most `k` transactions**.

**Constraint Rule:** You cannot engage in multiple transactions simultaneously (i.e., you must sell the stock before you can buy again).

### Example 1:
```text
Input: k = 2, prices = [2, 4, 1]
Output: 2
Explanation: Buy on day 0 (price = 2) and sell on day 1 (price = 4), profit = 4 - 2 = 2.
```

### Example 2:
```text
Input: k = 2, prices = [3, 2, 6, 5, 0, 3]
Output: 7
Explanation:
Buy on day 1 (price = 2) and sell on day 2 (price = 6), profit = 6 - 2 = 4.
Then buy on day 4 (price = 0) and sell on day 5 (price = 3), profit = 3 - 0 = 3.
Total profit = 4 + 3 = 7.
```

### Constraints:
* `1 <= prices.length <= 1000`
* `0 <= prices[i] <= 1000`
* `0 <= k <= 100`

---

## 2. Core Mental Model: From Stock III to Stock IV

In **Stock III** (LeetCode 123), we solved the specific case of `k = 2` transactions.
In **Stock IV** (LeetCode 188), `k` is now an arbitrary parameter.

Every single principle established in Stock III generalizes directly:
1. **Model 1: 3D State Machine `(index, canBuy, tnxLeft)`**
   * Change transaction dimension size from `3` (`0, 1, 2`) to `k + 1` (`0, 1, ..., k`).
   * Memo table: `dp[n][2][k + 1]`.
   * Space-optimized: `ahead[2][k + 1]` and `curr[2][k + 1]` storing only `2 * (k + 1)` values!
2. **Model 2: Sequential Operations DP `(index, op)`**
   * Since each transaction consists of 1 Buy and 1 Sell, `k` transactions require at most `2 * k` operations.
   * Operations range from `0` to `2 * k - 1`.
   * Memo table: `dp[n][2 * k]`.
   * Tabulation table: `dp[n + 1][2 * k + 1]` (where column `2 * k` is the base case 0).
   * Space-optimized: `ahead[2 * k + 1]` storing only `2 * k + 1` values!

---

# PART 1: The Canonical 3D State Machine `(index, canBuy, tnxLeft)`

---

### Step 1.1: State Representation & Recurrence

We define:
```text
f(index, canBuy, tnxLeft)
```

Where:
* `index`: Current day (`0 <= index < n`).
* `canBuy`:
  * `1`: Cash in hand, free to initiate a buy.
  * `0`: Holding a share, must sell before buying again.
* `tnxLeft`: Number of allowed transactions remaining (`k, k - 1, ..., 0`).

```text
                          f(index, canBuy, tnxLeft)
                                     /     \
                if canBuy == 1      /       \     if canBuy == 0
                                   /         \
             ---------------------             ---------------------
            |                     |           |                     |
      Skip (Do nothing)       Buy Stock   Skip (Do nothing)     Sell Stock
        f(i+1, 1, tnx)     -p[i] + f(i+1, 0, tnx)   f(i+1, 0, tnx)    +p[i] + f(i+1, 1, tnx - 1)
```

#### Recurrence Equations:
1. **When `canBuy == 1`:**
   ```text
   profit = max(
       f(index + 1, 1, tnxLeft),                 // Skip buying today
       -prices[index] + f(index + 1, 0, tnxLeft) // Buy today
   )
   ```
2. **When `canBuy == 0`:**
   ```text
   profit = max(
       f(index + 1, 0, tnxLeft),                     // Skip selling today
       prices[index] + f(index + 1, 1, tnxLeft - 1)  // Sell today (decrements tnxLeft!)
   )
   ```

#### Base Cases:
* If `tnxLeft == 0`: Return `0` (no more transactions permitted).
* If `index == prices.length`: Return `0` (market closed, no days left).

---

### Step 1.2: 3D Pure Recursion

```java
public int maxProfit3DRec(int k, int[] prices) {
    if (k == 0 || prices == null || prices.length <= 1) return 0;
    return helper3DRec(0, 1, k, prices);
}

private int helper3DRec(int index, int canBuy, int tnxLeft, int[] prices) {
    if (tnxLeft == 0 || index == prices.length) {
        return 0;
    }

    if (canBuy == 1) {
        int skip = helper3DRec(index + 1, 1, tnxLeft, prices);
        int buy  = -prices[index] + helper3DRec(index + 1, 0, tnxLeft, prices);
        return Math.max(skip, buy);
    } else {
        int skip = helper3DRec(index + 1, 0, tnxLeft, prices);
        int sell = prices[index] + helper3DRec(index + 1, 1, tnxLeft - 1, prices);
        return Math.max(skip, sell);
    }
}
```

* **Time Complexity:** `O(2^n)` exponential due to 2 choices per day.
* **Space Complexity:** `O(n)` call stack.

---

### Step 1.3: 3D Top-Down Memoization (`dp[N][2][K + 1]`)

We cache states in a 3D table of size `n * 2 * (k + 1)`:

```java
public int maxProfit3DMemo(int k, int[] prices) {
    if (k == 0 || prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[][][] dp = new int[n][2][k + 1];
    for (int[][] mat : dp) {
        for (int[] row : mat) {
            Arrays.fill(row, -1);
        }
    }

    return helper3DMemo(0, 1, k, prices, dp);
}

private int helper3DMemo(int index, int canBuy, int tnxLeft, int[] prices, int[][][] dp) {
    if (tnxLeft == 0 || index == prices.length) {
        return 0;
    }

    if (dp[index][canBuy][tnxLeft] != -1) {
        return dp[index][canBuy][tnxLeft];
    }

    int profit;
    if (canBuy == 1) {
        int skip = helper3DMemo(index + 1, 1, tnxLeft, prices, dp);
        int buy  = -prices[index] + helper3DMemo(index + 1, 0, tnxLeft, prices, dp);
        profit = Math.max(skip, buy);
    } else {
        int skip = helper3DMemo(index + 1, 0, tnxLeft, prices, dp);
        int sell = prices[index] + helper3DMemo(index + 1, 1, tnxLeft - 1, prices, dp);
        profit = Math.max(skip, sell);
    }

    return dp[index][canBuy][tnxLeft] = profit;
}
```

* **Time Complexity:** `O(n * 2 * k) = O(n * k)`.
* **Space Complexity:** `O(n * 2 * k) + O(n)` stack = `O(n * k)`.

---

### Step 1.4: 3D Bottom-Up Tabulation (`dp[N + 1][2][K + 1]`)

Convert from top-down to bottom-up:
* Size: `dp[n + 1][2][k + 1]`.
* Loop `i` from `n - 1` down to `0`.
* Loop `canBuy` from `0` to `1`.
* Loop `tnxLeft` from `1` to `k`.

```java
public int maxProfit3DTabulation(int k, int[] prices) {
    if (k == 0 || prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[][][] dp = new int[n + 1][2][k + 1];

    // Base cases are implicitly 0 when index == n or tnxLeft == 0

    for (int i = n - 1; i >= 0; i--) {
        for (int canBuy = 0; canBuy <= 1; canBuy++) {
            for (int tnxLeft = 1; tnxLeft <= k; tnxLeft++) {
                if (canBuy == 1) {
                    dp[i][canBuy][tnxLeft] = Math.max(
                        dp[i + 1][1][tnxLeft],
                        -prices[i] + dp[i + 1][0][tnxLeft]
                    );
                } else {
                    dp[i][canBuy][tnxLeft] = Math.max(
                        dp[i + 1][0][tnxLeft],
                        prices[i] + dp[i + 1][1][tnxLeft - 1]
                    );
                }
            }
        }
    }

    return dp[0][1][k];
}
```

* **Time Complexity:** `O(n * k)`.
* **Space Complexity:** `O(n * k)`.

---

### Step 1.5: 3D True Space Optimization (`ahead[2][K + 1]` & `curr[2][K + 1]`)

Row `i` only depends on row `i + 1`. We only need two rows of size `2 x (k + 1)`:

```java
public int maxProfit3DSpaceOptimized(int k, int[] prices) {
    if (k == 0 || prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[][] ahead = new int[2][k + 1];
    int[][] curr = new int[2][k + 1];

    for (int i = n - 1; i >= 0; i--) {
        for (int canBuy = 0; canBuy <= 1; canBuy++) {
            for (int tnxLeft = 1; tnxLeft <= k; tnxLeft++) {
                if (canBuy == 1) {
                    curr[canBuy][tnxLeft] = Math.max(
                        ahead[1][tnxLeft],
                        -prices[i] + ahead[0][tnxLeft]
                    );
                } else {
                    curr[canBuy][tnxLeft] = Math.max(
                        ahead[0][tnxLeft],
                        prices[i] + ahead[1][tnxLeft - 1]
                    );
                }
            }
        }
        // Roll current row to ahead:
        for (int b = 0; b < 2; b++) {
            System.arraycopy(curr[b], 0, ahead[b], 0, k + 1);
        }
    }

    return ahead[1][k];
}
```

* **Memory footprint:** Exactly `2 * (k + 1)` integers stored at any time!
* **Time Complexity:** `O(n * k)`.
* **Space Complexity:** `O(k)` auxiliary space.

---

# PART 2: The Sequential Operations State Machine `(index, op)`

---

### Step 2.1: The `2 * K` Operations Intuition

Every single transaction consists of 2 actions: 1 Buy + 1 Sell.
Therefore, `k` transactions correspond to `2 * k` sequential operations:

```text
op = 0       -> Buy 1
op = 1       -> Sell 1
op = 2       -> Buy 2
op = 3       -> Sell 2
...
op = 2*k - 2 -> Buy k
op = 2*k - 1 -> Sell k
op = 2*k     -> All k transactions complete (0 profit)
```

#### The Parity Invariant:
* If `op % 2 == 0` (Even): We are **BUYING** $\rightarrow$ `max(skip, -prices[i] + f(i + 1, op + 1))`
* If `op % 2 == 1` (Odd): We are **SELLING** $\rightarrow$ `max(skip, +prices[i] + f(i + 1, op + 1))`

---

### Step 2.2: Operations Top-Down Memoization (`dp[N][2 * K]`)

Since `op == 2 * k` returns `0` in the base case before accessing `dp`, the memo table only needs size **`n x (2 * k)`**:

```java
public int maxProfit2KOpMemo(int k, int[] prices) {
    if (k == 0 || prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[][] dp = new int[n][2 * k];
    for (int[] row : dp) {
        Arrays.fill(row, -1);
    }

    return helper2KOpMemo(0, 0, k, prices, dp);
}

private int helper2KOpMemo(int index, int op, int k, int[] prices, int[][] dp) {
    if (op == 2 * k || index == prices.length) {
        return 0;
    }

    if (dp[index][op] != -1) {
        return dp[index][op];
    }

    int profit;
    if (op % 2 == 0) {
        // Even: BUY
        int skip = helper2KOpMemo(index + 1, op, k, prices, dp);
        int buy  = -prices[index] + helper2KOpMemo(index + 1, op + 1, k, prices, dp);
        profit = Math.max(skip, buy);
    } else {
        // Odd: SELL
        int skip = helper2KOpMemo(index + 1, op, k, prices, dp);
        int sell = prices[index] + helper2KOpMemo(index + 1, op + 1, k, prices, dp);
        profit = Math.max(skip, sell);
    }

    return dp[index][op] = profit;
}
```

* **Time Complexity:** `O(n * 2 * k) = O(n * k)`.
* **Space Complexity:** `O(n * k) + O(n)` stack.

---

### Step 2.3: Operations Tabulation (`dp[N + 1][2 * K + 1]`)

Just like in Stock III:
* When `op = 2 * k - 1` (the last sell), it accesses `dp[i + 1][op + 1] = dp[i + 1][2 * k]`.
* We allocate `2 * k + 1` columns so column `2 * k` acts as the base case `0`.
* This enables completely branchless transitions in the inner loop!

```java
public int maxProfit2KOpTabulation(int k, int[] prices) {
    if (k == 0 || prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[][] dp = new int[n + 1][2 * k + 1];

    for (int i = n - 1; i >= 0; i--) {
        for (int op = 2 * k - 1; op >= 0; op--) {
            if (op % 2 == 0) {
                // Buy step:
                dp[i][op] = Math.max(dp[i + 1][op], -prices[i] + dp[i + 1][op + 1]);
            } else {
                // Sell step:
                dp[i][op] = Math.max(dp[i + 1][op], prices[i] + dp[i + 1][op + 1]);
            }
        }
    }

    return dp[0][0]; // Start day 0 at operation 0 (Buy 1)
}
```

* **Time Complexity:** `O(n * k)`.
* **Space Complexity:** `O(n * k)`.

---

### Step 2.4: Operations Space Optimization (`ahead[2 * K + 1]`)

```java
public int maxProfit2KOpSpaceOptimized(int k, int[] prices) {
    if (k == 0 || prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[] ahead = new int[2 * k + 1];
    int[] curr = new int[2 * k + 1];

    for (int i = n - 1; i >= 0; i--) {
        for (int op = 2 * k - 1; op >= 0; op--) {
            if (op % 2 == 0) {
                curr[op] = Math.max(ahead[op], -prices[i] + ahead[op + 1]);
            } else {
                curr[op] = Math.max(ahead[op], prices[i] + ahead[op + 1]);
            }
        }
        System.arraycopy(curr, 0, ahead, 0, 2 * k + 1);
    }

    return ahead[0];
}
```

* **Memory footprint:** Storing only `2 * k + 1` integers.
* **Time Complexity:** `O(n * k)`.
* **Space Complexity:** `O(k)` auxiliary space.

---

# PART 3: The Legendary Interview Follow-Up: What If `k >= n / 2`?

In an interview, the senior interviewer will often ask:
> *"What if `k` is very large, for example `k = 1,000,000` and `n = 100`? Will your `O(n * k)` space or time approach work?"*

### The Mathematical Insight:
* Every transaction requires at least 2 distinct days (1 day to buy, at least 1 day later to sell).
* In an array of length `n`, you can complete at most **`n / 2` transactions**.
* If the user gives `k >= n / 2`, the transaction constraint `k` **becomes completely irrelevant**!
* Any transaction you could ever want to make is allowed. The problem immediately reduces to **Stock II (Infinite Transactions)**!

### The Stock II Greedy Shortcut:
```java
if (k >= n / 2) {
    int maxProfit = 0;
    for (int i = 1; i < n; i++) {
        if (prices[i] > prices[i - 1]) {
            maxProfit += prices[i] - prices[i - 1];
        }
    }
    return maxProfit;
}
```

* **Time Complexity for `k >= n / 2`:** `O(n)` linear time instead of `O(n * k)`.
* **Space Complexity for `k >= n / 2`:** `O(1)` memory instead of `O(k)` or `O(n * k)`.
* **Why this matters:** In platforms with large `k` (such as historical LeetCode test cases where `k = 10^9`), without this check you would hit Memory Limit Exceeded (MLE) or Time Limit Exceeded (TLE). Mentioning this in an interview immediately distinguishes a junior candidate from a staff-level problem solver.

---

# PART 4: Comprehensive Comparison Table

| Formulation | Method | State Representation | Table Size | Time Complexity | Space Complexity | Why / When to Use |
|---|---|---|---|---|---|---|
| **1. 3D State Machine** | Pure Recursion | `(index, canBuy, tnxLeft)` | Call Stack | `O(2^n)` | `O(n)` | Conceptual starting mental model. |
| **1. 3D State Machine** | Memoization | `(index, canBuy, tnxLeft)` | `N x 2 x (k + 1)` | `O(n * k)` | `O(n * k)` | 1-to-1 match with recursion. |
| **1. 3D State Machine** | Tabulation | `(index, canBuy, tnxLeft)` | `(N + 1) x 2 x (k + 1)` | `O(n * k)` | `O(n * k)` | Iterative; no recursion overhead. |
| **1. 3D State Machine** | Space-Optimized | `ahead[2][k + 1], curr[2][k + 1]` | Two `2 x (k + 1)` arrays | `O(n * k)` | `O(k)` | ⭐ **User Solution / Primary Interview Choice** (`2*(k+1)` integers). |
| **2. Operations DP** | Memoization | `(index, op)` with `op = 0..2*k-1` | `N x (2 * k)` | `O(n * k)` | `O(n * k)` | Clean `op % 2` parity formulation. |
| **2. Operations DP** | Tabulation | `(index, op)` with `op = 0..2*k-1` | `(N + 1) x (2 * k + 1)` | `O(n * k)` | `O(n * k)` | Branchless table with base case at column `2*k`. |
| **2. Operations DP** | Space-Optimized | `ahead[2 * k + 1]` | Two `(2 * k + 1)` arrays | `O(n * k)` | `O(k)` | ⭐ **Super compact 1D state array** (`2*k+1` integers). |
| **3. Greedy Shortcut** | Peak-Valley | None (`k >= n / 2`) | None | `O(n)` | `O(1)` | ⭐ **Crucial interview optimization for large `k`**. |

---

# PART 5: Key Takeaways & Summary

1. **State Consistency:** Stock I (`k = 1`), Stock II (`k = infinity`), Stock III (`k = 2`), and Stock IV (`k = any`) are all variants of the exact same state machine.
2. **Transaction Counting:** Always decrement `tnxLeft` when a transaction **completes** (on Sell).
3. **Space Invariant:** Row `i` depends only on row `i + 1`. Both `ahead[2][k + 1]` (Model 1) and `ahead[2 * k + 1]` (Model 2) achieve optimal `O(k)` auxiliary space.
