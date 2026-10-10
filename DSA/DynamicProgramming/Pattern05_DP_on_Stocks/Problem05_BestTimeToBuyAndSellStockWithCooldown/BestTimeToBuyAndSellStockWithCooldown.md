# Problem 05: Best Time to Buy and Sell Stock with Cooldown

* **LeetCode Number:** 309
* **LeetCode Link:** [Best Time to Buy and Sell Stock with Cooldown - LeetCode](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/)
* **Difficulty:** Medium
* **Pattern:** DP on Stocks (Infinite Transactions with 1-Day Cooldown State Machine)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

You are given an array `prices` where `prices[i]` is the price of a given stock on the `i`-th day.

Find the **maximum profit** you can achieve. You may complete as many transactions as you like with the following restrictions:
1. You cannot engage in multiple transactions simultaneously (i.e., you must sell the stock before you can buy again).
2. **Cooldown Rule:** After you sell your stock, you cannot buy stock on the next day (i.e., cooldown period of 1 day).

### Example 1:
```text
Input: prices = [1, 2, 3, 0, 2]
Output: 3
Explanation:
- Day 0 (price = 1): Buy
- Day 1 (price = 2): Sell (profit = 2 - 1 = 1)
- Day 2 (price = 3): Cooldown (mandatory rest day)
- Day 3 (price = 0): Buy
- Day 4 (price = 2): Sell (profit = 2 - 0 = 2)
Total profit = 1 + 2 = 3.
```

### Example 2:
```text
Input: prices = [1]
Output: 0
Explanation: Cannot complete any transaction on a single day.
```

### Constraints:
* `1 <= prices.length <= 5000`
* `0 <= prices[i] <= 1000`

---

## 2. Core Mental Model: The 3-State Finite State Machine (FSM)

The most elegant and intuitive way to model this problem is via a **3-State Finite State Machine**:

```text
       +------------------- (Skip / Stay Idle) -------------------+
       |                                                          |
       v                                                          |
[ State 2: READY_TO_BUY ] ----(Buy: -prices[i])----> [ State 0: HOLDING ]
       ^                                                    |
       |                                                    | (Sell: +prices[i])
       |                                                    v
       +------------(Forced Cooldown: 0)------------ [ State 1: COOLDOWN ]
```

### State Definitions:
* **State 0 (`HOLDING`):**
  * You own a share.
  * *Choices:*
    1. Skip (continue holding): remain in State 0 (`f(index + 1, 0)`).
    2. Sell today: collect `prices[index]` and transition to State 1 (`prices[index] + f(index + 1, 1)`).
* **State 1 (`COOLDOWN`):**
  * You sold yesterday and are legally forbidden from buying today.
  * *Choice:* Only 1 mandatory action: do nothing today, and transition to State 2 tomorrow (`f(index + 1, 2)`).
* **State 2 (`READY_TO_BUY`):**
  * You have cash in hand and are fully eligible to purchase.
  * *Choices:*
    1. Skip (stay cash): remain in State 2 (`f(index + 1, 2)`).
    2. Buy today: pay `-prices[index]` and transition to State 0 (`-prices[index] + f(index + 1, 0)`).

### Why this 3-state model is superior to the `index + 2` skip model:
* Many textbooks teach jumping `index + 2` upon selling (`sell = prices[i] + f(index + 2, 1)`).
* While valid, `index + 2` introduces awkward array boundary guards (`index + 2 >= n`) and breaks uniform day-by-day recurrence.
* The 3-state FSM transitions strictly `index -> index + 1` at every step, making it completely uniform, bug-free, and easy to trace.

---

# PART 1: The 3-State DP Progression

---

### Step 1.1: 3-State Pure Recursion

```java
public int maxProfitRec(int[] prices) {
    if (prices == null || prices.length <= 1) return 0;
    // Start at day 0 in State 2 (Ready to buy)
    return helperRec(0, 2, prices);
}

private int helperRec(int index, int state, int[] prices) {
    if (index == prices.length) {
        return 0; // Market closed
    }

    if (state == 0) {
        // State 0: HOLDING -> Can hold or sell
        int skip = helperRec(index + 1, 0, prices);
        int sell = prices[index] + helperRec(index + 1, 1, prices);
        return Math.max(skip, sell);
    } else if (state == 1) {
        // State 1: COOLDOWN -> Mandatory 1-day rest, free to buy tomorrow
        return helperRec(index + 1, 2, prices);
    } else {
        // State 2: READY_TO_BUY -> Can skip or buy
        int skip = helperRec(index + 1, 2, prices);
        int buy  = -prices[index] + helperRec(index + 1, 0, prices);
        return Math.max(skip, buy);
    }
}
```

* **Time Complexity:** `O(2^n)` exponential.
* **Space Complexity:** `O(n)` call stack.

---

### Step 1.2: 3-State Top-Down Memoization (`dp[N][3]`)

Since `index` ranges `0 <= index < n` and `state` is `0, 1, 2`, there are only `3 * n` unique states:

```java
public int maxProfitMemo(int[] prices) {
    if (prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[][] dp = new int[n][3];
    for (int[] row : dp) {
        Arrays.fill(row, -1);
    }

    return helperMemo(0, 2, prices, dp);
}

private int helperMemo(int index, int state, int[] prices, int[][] dp) {
    if (index == prices.length) {
        return 0;
    }

    if (dp[index][state] != -1) {
        return dp[index][state];
    }

    int profit;
    if (state == 0) {
        // HOLDING
        int skip = helperMemo(index + 1, 0, prices, dp);
        int sell = prices[index] + helperMemo(index + 1, 1, prices, dp);
        profit = Math.max(skip, sell);
    } else if (state == 1) {
        // COOLDOWN
        profit = helperMemo(index + 1, 2, prices, dp);
    } else {
        // READY_TO_BUY
        int skip = helperMemo(index + 1, 2, prices, dp);
        int buy  = -prices[index] + helperMemo(index + 1, 0, prices, dp);
        profit = Math.max(skip, buy);
    }

    return dp[index][state] = profit;
}
```

* **Time Complexity:** `O(n * 3) = O(n)`.
* **Space Complexity:** `O(n * 3) + O(n)` stack = `O(n)`.

---

### Step 1.3: 3-State Bottom-Up Tabulation (`dp[N + 1][3]`)

To convert from top-down to bottom-up:
* Sizing: `dp[n + 1][3]`.
* Base cases: Row `n` is `0` by default.
* Direction: `i` runs from `n - 1` down to `0`.

```java
public int maxProfitTabulation(int[] prices) {
    if (prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[][] dp = new int[n + 1][3];

    for (int i = n - 1; i >= 0; i--) {
        // State 0: Holding
        dp[i][0] = Math.max(dp[i + 1][0], prices[i] + dp[i + 1][1]);

        // State 1: Cooldown
        dp[i][1] = dp[i + 1][2];

        // State 2: Ready to Buy
        dp[i][2] = Math.max(dp[i + 1][2], -prices[i] + dp[i + 1][0]);
    }

    return dp[0][2]; // Start at day 0 in State 2 (Ready to Buy)
}
```

* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(n * 3) = O(n)`.

---

### Step 1.4: Space Optimization (`ahead[3]` & `curr[3]`)

Row `i` strictly depends on row `i + 1`. We only need two rows of size 3:

```java
public int maxProfitSpaceOptimized(int[] prices) {
    if (prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[] ahead = new int[3];
    int[] curr = new int[3];

    for (int i = n - 1; i >= 0; i--) {
        curr[0] = Math.max(ahead[0], prices[i] + ahead[1]);
        curr[1] = ahead[2];
        curr[2] = Math.max(ahead[2], -prices[i] + ahead[0]);

        ahead[0] = curr[0];
        ahead[1] = curr[1];
        ahead[2] = curr[2];
    }

    return ahead[2];
}
```

* **Memory footprint:** Storing only `3 + 3 = 6` integers!
* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(1)` auxiliary space.

---

# PART 2: Alternative 2-State Skip Formulation (`index + 2`)

Instead of explicit State 1, we can skip the cooldown day directly on sell:
* `canBuy == 1`: `max(f(i + 1, 1), -prices[i] + f(i + 1, 0))`
* `canBuy == 0`: `max(f(i + 1, 0), prices[i] + f(i + 2, 1))`  *(Jumps straight to day i + 2!)*

### Tabulation with 2 States:
Because `i` looks ahead to `i + 2`, we allocate `n + 2` rows:
```java
public int maxProfit2StateSkip(int[] prices) {
    if (prices == null || prices.length <= 1) return 0;
    int n = prices.length;

    int[][] dp = new int[n + 2][2];

    for (int i = n - 1; i >= 0; i--) {
        dp[i][1] = Math.max(dp[i + 1][1], -prices[i] + dp[i + 1][0]);
        dp[i][0] = Math.max(dp[i + 1][0], prices[i] + dp[i + 2][1]);
    }

    return dp[0][1];
}
```

* **Space Optimization:** Requires 3 rows: `front2[2]`, `front1[2]`, `curr[2]`.

---

# PART 3: Forward 3-Variable State Machine (`hold`, `sold`, `rest`)

In chronological order `0` to `n - 1`:
* `hold`: Max profit when holding stock at end of day `i`.
* `sold`: Max profit when just sold stock on day `i` (entering cooldown).
* `rest`: Max profit when in cooldown or rest on day `i`.

```java
public int maxProfitThreeVars(int[] prices) {
    if (prices == null || prices.length <= 1) return 0;

    int hold = -prices[0];
    int sold = 0;
    int rest = 0;

    for (int i = 1; i < prices.length; i++) {
        int prevHold = hold;
        int prevSold = sold;

        hold = Math.max(prevHold, rest - prices[i]); // Buy from rest
        sold = prevHold + prices[i];                  // Sell today
        rest = Math.max(rest, prevSold);              // Rest from previous rest or previous sold
    }

    return Math.max(sold, rest);
}
```

* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(1)` (3 scalar variables).

---

# PART 4: Comprehensive Comparison Table

| Formulation | Method | State Representation | Table Dimensions | Time Complexity | Space Complexity | Why / When to Use |
|---|---|---|---|---|---|---|
| **1. 3-State FSM** | Pure Recursion | `(index, state)` with `state in 0..2` | Call Stack | `O(2^n)` | `O(n)` | Direct representation of business states. |
| **1. 3-State FSM** | Memoization | `(index, state)` with `state in 0..2` | `N x 3` | `O(n)` | `O(n)` | 1-to-1 match with recursion. |
| **1. 3-State FSM** | Tabulation | `(index, state)` with `state in 0..2` | `(N + 1) x 3` | `O(n)` | `O(n)` | Cleanest iterative transitions. |
| **1. 3-State FSM** | Space-Optimized | `ahead[3], curr[3]` | Two `3`-element arrays | `O(n)` | `O(1)` | ⭐ **User Solution / Recommended in Interviews** (6 integers). |
| **2. 2-State Skip** | Tabulation | `(index, canBuy)` with `i + 2` jump | `(N + 2) x 2` | `O(n)` | `O(n)` | Classical alternative; requires `i + 2` padding. |
| **3. Forward 3-Vars** | 3 Variables | `hold, sold, rest` | None (3 scalars) | `O(n)` | `O(1)` | ⭐ **Minimal 3-variable forward model**. |

---

# PART 5: Phase 5 Mastery Complete!

With LeetCode 309 mastered, you have completed **all 6 problems** in the **DP on Stocks** pattern:
1. **Stock I (LC 121):** Single transaction $\rightarrow$ Minimum prefix tracking / Kadane proof.
2. **Stock II (LC 122):** Infinite transactions $\rightarrow$ 2-state DP / Greedy peak-valley duality.
3. **Stock III (LC 123):** At most 2 transactions $\rightarrow$ 3D state machine / 4-operations DP.
4. **Stock IV (LC 188):** At most $k$ transactions $\rightarrow$ Generalization of Stock III + greedy shortcut when $k \ge n/2$.
5. **Stock with Transaction Fee (LC 714):** Infinite trades with flat friction $\rightarrow$ 2-state DP with fee on buy/sell.
6. **Stock with Cooldown (LC 309):** Infinite trades with mandatory rest $\rightarrow$ 3-state FSM / `i + 2` index jump.
