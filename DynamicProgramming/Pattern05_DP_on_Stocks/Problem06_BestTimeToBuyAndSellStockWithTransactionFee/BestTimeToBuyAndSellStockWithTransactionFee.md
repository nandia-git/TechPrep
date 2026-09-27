# Problem 06: Best Time to Buy and Sell Stock with Transaction Fee

* **LeetCode Number:** 714
* **LeetCode Link:** [Best Time to Buy and Sell Stock with Transaction Fee - LeetCode](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/)
* **Difficulty:** Medium
* **Pattern:** DP on Stocks (Infinite Transactions with Flat Friction Cost)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

You are given an array `prices` where `prices[i]` is the price of a given stock on the `i`-th day, and an integer `fee` representing a transaction fee.

Find the **maximum profit** you can achieve. You may complete **as many transactions as you like**, but you must pay the transaction fee for each transaction.

**Constraint Rules:**
1. You cannot engage in multiple transactions simultaneously (i.e., you must sell the stock before you can buy again).
2. You only pay the fee once per complete transaction (Buy + Sell pair).

### Example 1:
```text
Input: prices = [1, 3, 2, 8, 4, 9], fee = 2
Output: 8
Explanation:
- Buy on day 0 (price = 1) and sell on day 3 (price = 8): profit = (8 - 1) - 2 = 5
- Buy on day 4 (price = 4) and sell on day 5 (price = 9): profit = (9 - 4) - 2 = 3
Total Profit = 5 + 3 = 8.
```

### Example 2:
```text
Input: prices = [1, 3, 7, 5, 10, 3], fee = 3
Output: 6
Explanation:
- Buy on day 0 (price = 1) and sell on day 4 (price = 10): profit = (10 - 1) - 3 = 6
```

### Constraints:
* `1 <= prices.length <= 5 * 10^4`
* `1 <= prices[i] < 5 * 10^4`
* `0 <= fee < 5 * 10^4`

---

## 2. Core Mental Model: Stock II with Transaction Friction

In **Stock II** (LeetCode 122), we had infinite transactions with zero fee. We could capture every tiny upward slope `prices[i] - prices[i - 1] > 0`.

In **Stock with Transaction Fee** (LeetCode 714):
* Every completed transaction incurs a penalty of `fee`.
* Small price ripples where `profit <= fee` should be ignored because trading them results in a net loss.
* We still have infinite transactions, which means our state does **not** need a transaction counter `tnxLeft`.
* The state is simply:
  ```text
  f(index, canBuy)
  ```

---

### Crucial Subtlety: Should `fee` be deducted on Buy or on Sell?

A transaction fee is paid **once per transaction** (Buy + Sell pair). Mathematically:
```text
Net Profit = (Sell Price - Buy Price) - fee
           = (-Buy Price - fee) + Sell Price     [Deduct on Buy]
           = -Buy Price + (Sell Price - fee)     [Deduct on Sell]
```

Both choices yield the **exact same final profit**!

1. **Deducting on Buy:**
   ```text
   buy = -prices[index] - fee + f(index + 1, 0)
   sell = prices[index] + f(index + 1, 1)
   ```
   *Question:* What if we buy on the last day and never sell? Does subtracting the fee on Buy prematurely lose money?
   *Answer:* No! Because buying on the last day gives `-prices[index] - fee < 0`. The recurrence takes `max(skip, buy) = max(0, -prices[index] - fee) = 0`. The algorithm will simply choose to skip and never execute a useless buy.

2. **Deducting on Sell:**
   ```text
   buy = -prices[index] + f(index + 1, 0)
   sell = prices[index] - fee + f(index + 1, 1)
   ```
   Both approaches pass 100% of test cases. In this guide, we show both, featuring the user's choice (deduct on Buy) as our primary model.

---

# PART 1: The Canonical DP Progression

---

### Step 1.1: Pure Recursion

```java
public int maxProfitRec(int[] prices, int fee) {
    return helperRec(0, 1, fee, prices);
}

private int helperRec(int index, int canBuy, int fee, int[] prices) {
    if (index == prices.length) {
        return 0;
    }

    if (canBuy == 1) {
        int skip = helperRec(index + 1, 1, fee, prices);
        int buy  = -prices[index] - fee + helperRec(index + 1, 0, fee, prices);
        return Math.max(skip, buy);
    } else {
        int skip = helperRec(index + 1, 0, fee, prices);
        int sell = prices[index] + helperRec(index + 1, 1, fee, prices);
        return Math.max(skip, sell);
    }
}
```

* **Time Complexity:** `O(2^n)` exponential due to 2 choices per day.
* **Space Complexity:** `O(n)` recursion stack.

---

### Step 1.2: Top-Down Memoization (`dp[N][2]`)

Notice that `index` ranges `0 <= index < n` and `canBuy` is `0` or `1`. There are only `2 * n` unique subproblems:

```java
public int maxProfitMemo(int[] prices, int fee) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[][] dp = new int[n][2];
    for (int[] row : dp) {
        Arrays.fill(row, -1);
    }

    return helperMemo(0, 1, fee, prices, dp);
}

private int helperMemo(int index, int canBuy, int fee, int[] prices, int[][] dp) {
    if (index == prices.length) {
        return 0;
    }

    if (dp[index][canBuy] != -1) {
        return dp[index][canBuy];
    }

    int profit;
    if (canBuy == 1) {
        int skip = helperMemo(index + 1, 1, fee, prices, dp);
        int buy  = -prices[index] - fee + helperMemo(index + 1, 0, fee, prices, dp);
        profit = Math.max(skip, buy);
    } else {
        int skip = helperMemo(index + 1, 0, fee, prices, dp);
        int sell = prices[index] + helperMemo(index + 1, 1, fee, prices, dp);
        profit = Math.max(skip, sell);
    }

    return dp[index][canBuy] = profit;
}
```

* **Time Complexity:** `O(n * 2) = O(n)` linear time.
* **Space Complexity:** `O(n * 2) + O(n)` stack = `O(n)`.

---

### Step 1.3: Bottom-Up Tabulation (`dp[N + 1][2]`)

Converting memoization to an iterative bottom-up table:
* Dimensions: `dp[n + 1][2]`
* Base cases: `dp[n][0] = dp[n][1] = 0` (implicitly 0 in Java).
* Loop: `i` runs from `n - 1` down to `0`.

```java
public int maxProfitTabulation(int[] prices, int fee) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[][] dp = new int[n + 1][2];

    for (int i = n - 1; i >= 0; i--) {
        // canBuy == 1: free to buy
        dp[i][1] = Math.max(dp[i + 1][1], -prices[i] - fee + dp[i + 1][0]);

        // canBuy == 0: holding stock, free to sell
        dp[i][0] = Math.max(dp[i + 1][0], prices[i] + dp[i + 1][1]);
    }

    return dp[0][1]; // Start at day 0, cash in hand
}
```

* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(n * 2) = O(n)` auxiliary table.

---

### Step 1.4: Space Optimization with 1D Arrays (`ahead[2]` & `curr[2]`)

Row `i` strictly depends on row `i + 1`. We only need two rows of size 2:

```java
public int maxProfitSpaceOptimized(int[] prices, int fee) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[] ahead = new int[2];
    int[] curr = new int[2];

    for (int i = n - 1; i >= 0; i--) {
        curr[1] = Math.max(ahead[1], -prices[i] - fee + ahead[0]);
        curr[0] = Math.max(ahead[0], prices[i] + ahead[1]);

        ahead[0] = curr[0];
        ahead[1] = curr[1];
    }

    return ahead[1];
}
```

* **Memory footprint:** Storing only `2 + 2 = 4` integers!
* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(1)` auxiliary space.

---

### Step 1.5: Optimal 2-Variable Forward State Machine (`cash` & `hold`)

Instead of working backward with `ahead[2]`, we can run forward in chronological order `i = 0` to `n - 1`:

Define:
* `hold`: Maximum balance when holding a stock at the end of day `i`.
* `cash`: Maximum balance with cash in hand (no stock) at the end of day `i`.

#### Forward Transitions:
On day 0:
* `hold = -prices[0] - fee` (or `-prices[0]` if deducting fee on sell)
* `cash = 0`

For each day `i` from `1` to `n - 1`:
```java
public int maxProfitTwoVariables(int[] prices, int fee) {
    if (prices == null || prices.length <= 1) return 0;

    int hold = -prices[0];
    int cash = 0;

    for (int i = 1; i < prices.length; i++) {
        // Either keep holding, or buy today using existing cash balance:
        hold = Math.max(hold, cash - prices[i]);

        // Either keep cash, or sell today with fee deducted:
        cash = Math.max(cash, hold + prices[i] - fee);
    }

    return cash;
}
```

* **Memory footprint:** Exactly **2 scalar variables** (`hold`, `cash`).
* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(1)`.

---

# PART 2: Alternative Greedy Approach (Effective Buy Price Tracking)

There is also an insightful greedy solution for this problem:
Whenever we buy at price `p`, its **effective cost** is `p + fee`.

1. Track `minPrice = prices[0] + fee` (the minimum effective buy price so far).
2. For each day `i`:
   * If `prices[i] + fee < minPrice`: We found a cheaper day to buy! Update `minPrice = prices[i] + fee`.
   * If `prices[i] > minPrice`: Selling today is profitable!
     * `profit += prices[i] - minPrice`
     * **Crucial Trick:** Update `minPrice = prices[i]` (without adding `fee` again!).
     * *Why?* If the price continues to rise on day `i + 1`, we want to extend this transaction rather than paying another fee.

```java
public int maxProfitGreedy(int[] prices, int fee) {
    if (prices == null || prices.length <= 1) return 0;

    int profit = 0;
    int minPrice = prices[0] + fee;

    for (int i = 1; i < prices.length; i++) {
        if (prices[i] + fee < minPrice) {
            minPrice = prices[i] + fee; // Cheaper day to buy
        } else if (prices[i] > minPrice) {
            profit += prices[i] - minPrice;
            minPrice = prices[i]; // Extended hold (no second fee)
        }
    }

    return profit;
}
```

* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(1)`.

---

# PART 3: Comprehensive Comparison Table

| Formulation | Method | State Representation | Table Dimensions | Time Complexity | Space Complexity | Why / When to Use |
|---|---|---|---|---|---|---|
| **1. 2D DP** | Pure Recursion | `(index, canBuy)` | Call Stack | `O(2^n)` | `O(n)` | Conceptual baseline. |
| **1. 2D DP** | Memoization | `(index, canBuy)` | `N x 2` | `O(n)` | `O(n)` | Direct 1-to-1 caching with recursion. |
| **1. 2D DP** | Tabulation | `(index, canBuy)` | `(N + 1) x 2` | `O(n)` | `O(n)` | Clean iterative table. |
| **1. 2D DP** | Space-Optimized | `ahead[2], curr[2]` | Two `2`-element arrays | `O(n)` | `O(1)` | ⭐ **User Solution** (4 integers). |
| **2. Forward DP** | 2 Variables | `hold, cash` | None (2 scalars) | `O(n)` | `O(1)` | ⭐ **Industry standard interview optimal** (2 integers). |
| **3. Greedy** | Effective Buy Price | `minPrice, profit` | None (2 scalars) | `O(n)` | `O(1)` | Clever alternative; shows deep algorithmic versatility. |

---

# PART 4: Edge Cases & Common Pitfalls

1. **`fee == 0`:** Behaves identically to Stock II (LeetCode 122).
2. **`fee >= max(prices) - min(prices)`:** The fee exceeds any possible price delta in the entire array. The algorithm cleanly returns `0` without making any trades.
3. **Fluctuating Sawtooth Waves:** If prices oscillate like `[1, 3, 1, 3, 1, 3]` with `fee = 3`, the delta is `2 <= 3`. The algorithm correctly bypasses every oscillation and returns `0`.
4. **Where to place `fee`:** Whether `- fee` is placed on Buy or on Sell, both yield identical maximum net profit.
