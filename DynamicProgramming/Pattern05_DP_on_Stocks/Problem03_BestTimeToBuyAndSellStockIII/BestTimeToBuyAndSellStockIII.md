# Problem 03: Best Time to Buy and Sell Stock III (At Most 2 Transactions)

* **LeetCode Number:** 123
* **LeetCode Link:** [Best Time to Buy and Sell Stock III - LeetCode](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iii/)
* **Difficulty:** Hard
* **Pattern:** DP on Stocks (Multi-Dimensional State Machine / Bounded Transactions Cap k = 2)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

You are given an array `prices` where `prices[i]` is the price of a given stock on the `i`-th day.

Find the **maximum profit** you can achieve. You may complete **at most two transactions**.

**Constraint Rule:** You cannot engage in multiple transactions simultaneously (i.e., you must sell the stock before you can buy again).

### Example 1:
```text
Input: prices = [3, 3, 5, 0, 0, 3, 1, 4]
Output: 6
Explanation:
Buy on day 3 (price = 0) and sell on day 5 (price = 3), profit = 3 - 0 = 3.
Then buy on day 6 (price = 1) and sell on day 7 (price = 4), profit = 4 - 1 = 3.
Total profit = 3 + 3 = 6.
```

### Example 2:
```text
Input: prices = [1, 2, 3, 4, 5]
Output: 4
Explanation:
Buy on day 0 (price = 1) and sell on day 4 (price = 5), profit = 5 - 1 = 4.
Note that holding across days is counted as 1 transaction.
```

### Example 3:
```text
Input: prices = [7, 6, 4, 3, 1]
Output: 0
Explanation: Prices continuously decrease. No profit can be made.
```

### Constraints:
* `1 <= prices.length <= 10^5`
* `0 <= prices[i] <= 10^5`

---

## 2. Why Tracking Transactions Matters

In **Stock II** (LeetCode 122), we had infinite transactions, so our state was simply `(index, canBuy)`.
In **Stock III** (LeetCode 123), we are strictly capped at **at most 2 transactions**.

A transaction consists of a paired **Buy + Sell**.
To prevent over-trading, our state machine must remember how many transactions remain:
* We start with `tnxLeft = 2`.
* When we **buy**, we have entered a position, but the transaction is not yet complete.
* When we **sell**, the transaction is finalized, so `tnxLeft` decrements to `tnxLeft - 1`.
* If `tnxLeft == 0`, we cannot make any further trades.

We explore this problem across two major formulations:
1. **The 3D State Machine:** `(index, canBuy, tnxLeft)`
2. **The Sequential Operations State Machine:** `(index, op)` where `op in {0, 1, 2, 3}`

---

# PART 1: The Canonical 3D State Machine `(index, canBuy, tnxLeft)`

---

### Step 1.1: State Definition & Recurrence

We define the function:
```text
f(index, canBuy, tnxLeft)
```

Where:
* `index`: Current day (`0 <= index < n`).
* `canBuy`:
  * `1`: Cash in hand, free to buy.
  * `0`: Currently holding a share, must sell before buying again.
* `tnxLeft`: Number of allowed transactions remaining (`2, 1, 0`).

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

#### Transitions:
1. **When `canBuy == 1`:**
   * Choice A (Skip): `f(index + 1, 1, tnxLeft)`
   * Choice B (Buy): `-prices[index] + f(index + 1, 0, tnxLeft)`
   * Result: `max(Choice A, Choice B)`

2. **When `canBuy == 0`:**
   * Choice A (Skip): `f(index + 1, 0, tnxLeft)`
   * Choice B (Sell): `prices[index] + f(index + 1, 1, tnxLeft - 1)` *(Transaction completes!)*
   * Result: `max(Choice A, Choice B)`

#### Base Cases:
* If `tnxLeft == 0`: Return `0` (no transactions remaining).
* If `index == prices.length`: Return `0` (no days remaining).

---

### Step 1.2: 3D Pure Recursion

```java
public int maxProfit3DRec(int[] prices) {
    return helper3DRec(0, 1, 2, prices);
}

private int helper3DRec(int index, int canBuy, int tnxLeft, int[] prices) {
    // Base Cases:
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

* **Time Complexity:** `O(2^n)` because at each step we make 2 choices.
* **Space Complexity:** `O(n)` call stack depth.
* **Verdict:** TLE on LeetCode for large inputs due to overlapping subproblems.

---

### Step 1.3: 3D Top-Down Memoization (`dp[N][2][3]`)

Notice that `(index, canBuy, tnxLeft)` has overlapping subproblems:
* `index` ranges from `0` to `n - 1` (`n` states)
* `canBuy` ranges from `0` to `1` (`2` states)
* `tnxLeft` ranges from `0` to `2` (`3` states)

We cache results in a 3D array `dp[n][2][3]`:

```java
public int maxProfit3DMemo(int[] prices) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[][][] dp = new int[n][2][3];
    for (int[][] mat : dp) {
        for (int[] row : mat) {
            Arrays.fill(row, -1);
        }
    }

    return helper3DMemo(0, 1, 2, prices, dp);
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

* **Time Complexity:** `O(n * 2 * 3) = O(n)` since each unique state is solved exactly once.
* **Space Complexity:** `O(n * 2 * 3) + O(n)` = `O(n)` auxiliary table + recursion stack.

---

### Step 1.4: 3D Bottom-Up Tabulation (`dp[N + 1][2][3]`)

To convert from top-down to bottom-up:
1. Sizing: `dp[n + 1][2][3]` (extra row for `index == n` base case).
2. Base cases: When `index == n` or `tnxLeft == 0`, profit is `0` (already 0 by default in Java).
3. Loops:
   * `index`: `n - 1` down to `0`
   * `canBuy`: `0` to `1`
   * `tnxLeft`: `1` to `2` (since `tnxLeft == 0` is base case 0)

```java
public int maxProfit3DTabulation(int[] prices) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[][][] dp = new int[n + 1][2][3];

    // Base cases are implicitly 0 when index == n or tnxLeft == 0

    for (int i = n - 1; i >= 0; i--) {
        for (int canBuy = 0; canBuy <= 1; canBuy++) {
            for (int tnxLeft = 1; tnxLeft <= 2; tnxLeft++) {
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

    // Start at day 0, ready to buy, with 2 transactions available:
    return dp[0][1][2];
}
```

* **Time Complexity:** `O(n * 2 * 3) = O(n)`.
* **Space Complexity:** `O(n * 6) = O(n)` (no recursion stack).

---

### Step 1.5: 3D Space Optimization (`ahead[2][3]` & `curr[2][3]`)

Observe the row dependencies:
* `dp[i][canBuy][tnxLeft]` depends **only** on row `dp[i + 1]`.
* It never accesses `dp[i + 2]` or earlier rows.

Therefore, we do not need `n + 1` rows! We only need two 2D tables of size `2 x 3`:
* `ahead[2][3]`: represents row `i + 1`
* `curr[2][3]`: represents row `i`

```java
public int maxProfit3DSpaceOptimized(int[] prices) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[][] ahead = new int[2][3];
    int[][] curr = new int[2][3];

    for (int i = n - 1; i >= 0; i--) {
        for (int canBuy = 0; canBuy <= 1; canBuy++) {
            for (int tnxLeft = 1; tnxLeft <= 2; tnxLeft++) {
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
            System.arraycopy(curr[b], 0, ahead[b], 0, 3);
        }
    }

    return ahead[1][2];
}
```

* **Memory footprint:** Storing only `2 * 3 = 6` integers at any time.
* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(1)` auxiliary space.

---

# PART 2: The Sequential Operations State Machine `(index, op)`

---

### Step 2.1: The 4-Operation Intuition

Instead of managing two separate variables `(canBuy, tnxLeft)`, we can view the 2 transactions as **4 sequential operations**:

```text
Operation 0 -> Buy 1  (First Buy)
Operation 1 -> Sell 1 (First Sell)
Operation 2 -> Buy 2  (Second Buy)
Operation 3 -> Sell 2 (Second Sell)
Operation 4 -> Done   (All 2 transactions completed; 0 profit can be added)
```

#### The Parity Invariant:
* If `op % 2 == 0` (Even operation: 0 or 2):
  * We are **BUYING**.
  * Skip: `f(i + 1, op)`
  * Buy: `-prices[i] + f(i + 1, op + 1)`
* If `op % 2 == 1` (Odd operation: 1 or 3):
  * We are **SELLING**.
  * Skip: `f(i + 1, op)`
  * Sell: `+prices[i] + f(i + 1, op + 1)`

Every time we execute a trade, we simply transition to `op + 1`.

---

### Step 2.2: 4-Op Pure Recursion

```java
public int maxProfit4OpRec(int[] prices) {
    return helper4OpRec(0, 0, prices);
}

private int helper4OpRec(int index, int op, int[] prices) {
    // If all 4 operations are completed, or we run out of days:
    if (op == 4 || index == prices.length) {
        return 0;
    }

    if (op % 2 == 0) {
        // Even: BUY step
        int skip = helper4OpRec(index + 1, op, prices);
        int buy  = -prices[index] + helper4OpRec(index + 1, op + 1, prices);
        return Math.max(skip, buy);
    } else {
        // Odd: SELL step
        int skip = helper4OpRec(index + 1, op, prices);
        int sell = prices[index] + helper4OpRec(index + 1, op + 1, prices);
        return Math.max(skip, sell);
    }
}
```

* **Time Complexity:** `O(2^n)`.
* **Space Complexity:** `O(n)`.

---

### Step 2.3: 4-Op Top-Down Memoization (`dp[N][4]`)

In recursion, `op` takes values `0, 1, 2, 3`.
When `op == 4`, the base case `if (op == 4) return 0;` triggers **immediately** before indexing into `dp`.
Therefore, the memoization table only needs size **`n x 4`**:

```java
public int maxProfit4OpMemo(int[] prices) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[][] dp = new int[n][4];
    for (int[] row : dp) {
        Arrays.fill(row, -1);
    }

    return helper4OpMemo(0, 0, prices, dp);
}

private int helper4OpMemo(int index, int op, int[] prices, int[][] dp) {
    // Base Case: op == 4 returns 0 immediately, never accesses dp[index][4]
    if (op == 4 || index == prices.length) {
        return 0;
    }

    if (dp[index][op] != -1) {
        return dp[index][op];
    }

    int profit;
    if (op % 2 == 0) {
        // BUY
        int skip = helper4OpMemo(index + 1, op, prices, dp);
        int buy  = -prices[index] + helper4OpMemo(index + 1, op + 1, prices, dp);
        profit = Math.max(skip, buy);
    } else {
        // SELL
        int skip = helper4OpMemo(index + 1, op, prices, dp);
        int sell = prices[index] + helper4OpMemo(index + 1, op + 1, prices, dp);
        profit = Math.max(skip, sell);
    }

    return dp[index][op] = profit;
}
```

* **Table Size:** Exactly `n x 4`.
* **Time Complexity:** `O(n * 4) = O(n)`.
* **Space Complexity:** `O(n * 4) + O(n)` stack.

---

### Step 2.4: Deep Dive - Why `int[n + 1][5]` vs `int[n + 1][4]` in Tabulation?

This is a key question in DP on stocks:

> **Why did we use `int[n + 1][5]` for tabulation, but `int[n][4]` for memoization?**

Look closely at the transition for `op = 3` (Sell 2):
```text
When op = 3 (Sell):
sell = prices[i] + dp[i + 1][op + 1]
     = prices[i] + dp[i + 1][4]
```

Notice that accessing `dp[i + 1][op + 1]` when `op = 3` asks for column **`4`**:
* **Option A (`int[n + 1][5]`):**
  We allocate **5 columns** (`indices 0, 1, 2, 3, 4`).
  Column `4` represents the base case state `op = 4` (no operations remaining).
  Because Java automatically initializes arrays with `0`, `dp[...][4]` is already `0`!
  This allows us to write the transition **without any `if` statements**:
  ```java
  dp[i][op] = Math.max(dp[i + 1][op], prices[i] + dp[i + 1][op + 1]);
  ```

* **Option B (`int[n + 1][4]`):**
  If we only allocate **4 columns** (`indices 0, 1, 2, 3`), accessing `dp[i + 1][4]` causes `ArrayIndexOutOfBoundsException`!
  To use `dp[n + 1][4]`, you must guard column 4 with a conditional check:
  ```java
  int nextProfit = (op + 1 < 4) ? dp[i + 1][op + 1] : 0;
  dp[i][op] = Math.max(dp[i + 1][op], prices[i] + nextProfit);
  ```

Allocating 5 columns is standard practice because it encodes the base state `op = 4` directly in the matrix boundary, eliminating branch checks in inner loops.

#### Option A Tabulation Code (`dp[n + 1][5]` - Cleanest):
```java
public int maxProfit4OpTabulation(int[] prices) {
    int n = prices.length;
    if (n <= 1) return 0;

    // dp[index][operationId] where op in 0..4 (col 4 is base case = 0)
    int[][] dp = new int[n + 1][5];

    for (int i = n - 1; i >= 0; i--) {
        for (int op = 3; op >= 0; op--) {
            if (op % 2 == 0) {
                // Buy step:
                dp[i][op] = Math.max(dp[i + 1][op], -prices[i] + dp[i + 1][op + 1]);
            } else {
                // Sell step:
                dp[i][op] = Math.max(dp[i + 1][op], prices[i] + dp[i + 1][op + 1]);
            }
        }
    }

    return dp[0][0]; // Start at day 0 with operation 0 (Buy 1)
}
```

* **Time Complexity:** `O(n * 4) = O(n)`.
* **Space Complexity:** `O(n * 5) = O(n)`.

---

### Step 2.5: 4-Op Space Optimization (`ahead[5]` & `curr[5]`)

Row `i` only depends on row `i + 1`. We can compress the 2D table into two 1D arrays of size `5`:

```java
public int maxProfit4OpSpaceOptimized(int[] prices) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[] ahead = new int[5];
    int[] curr = new int[5];

    for (int i = n - 1; i >= 0; i--) {
        for (int op = 3; op >= 0; op--) {
            if (op % 2 == 0) {
                curr[op] = Math.max(ahead[op], -prices[i] + ahead[op + 1]);
            } else {
                curr[op] = Math.max(ahead[op], prices[i] + ahead[op + 1]);
            }
        }
        // Roll current row to ahead:
        System.arraycopy(curr, 0, ahead, 0, 5);
    }

    return ahead[0];
}
```

* **Memory footprint:** Storing only `5` integers (`O(1)` memory).
* **Time Complexity:** `O(n)`.
* **Space Complexity:** `O(1)` auxiliary space.

---

# PART 3: The 4 Forward State Variables (`buy1, sell1, buy2, sell2`)

If asked to condense the 4 operations into scalar variables:
* `buy1`: Maximum balance after buying 1st stock (minimized buy cost).
* `sell1`: Maximum profit after selling 1st stock.
* `buy2`: Maximum balance after buying 2nd stock (reinvesting `sell1` profit).
* `sell2`: Maximum profit after selling 2nd stock (final answer).

```java
public int maxProfitForward4Vars(int[] prices) {
    if (prices.length <= 1) return 0;

    int buy1 = -prices[0];
    int sell1 = 0;
    int buy2 = -prices[0];
    int sell2 = 0;

    for (int i = 1; i < prices.length; i++) {
        buy1  = Math.max(buy1,  -prices[i]);
        sell1 = Math.max(sell1, buy1 + prices[i]);
        buy2  = Math.max(buy2,  sell1 - prices[i]); // Reinvest sell1 profit!
        sell2 = Math.max(sell2, buy2 + prices[i]);
    }

    return sell2;
}
```

### Critical Perspective:
* Both `ahead[2][3]` (6 integers) and `ahead[5]` (5 integers) already achieve `O(1)` space.
* Compressing down to 4 scalars saves 1 integer of memory, but makes the recurrence less obvious.
* In an interview, always begin with the **3D State Machine `dp[N][2][3]`** or the **4-Operation DP `dp[N][4]`** to show systematic derivation.

---

# PART 4: Comprehensive Comparison Table

| Formulation | Method | State Representation | Table Dimensions | Space Complexity | Why Use / Recommendation |
|---|---|---|---|---|---|
| **Model 1: 3D State Machine** | Pure Recursion | `(index, canBuy, tnxLeft)` | None (Call Stack) | `O(N)` | Natural starting mental model. |
| **Model 1: 3D State Machine** | Memoization | `(index, canBuy, tnxLeft)` | `N x 2 x 3` | `O(N)` | 1-to-1 match with recursion; easiest to write bug-free. |
| **Model 1: 3D State Machine** | Tabulation | `(index, canBuy, tnxLeft)` | `(N + 1) x 2 x 3` | `O(N)` | Iterative; avoids stack overflow on deep trees. |
| **Model 1: 3D State Machine** | Space-Optimized | `ahead[2][3], curr[2][3]` | Two `2 x 3` arrays | `O(1)` | ⭐ **Recommended optimal in interviews** (6 integers). |
| **Model 2: Operations DP** | Pure Recursion | `(index, op)` with `op = 0..3` | None (Call Stack) | `O(N)` | Simplifies 2 variables into 1 sequential integer. |
| **Model 2: Operations DP** | Memoization | `(index, op)` with `op = 0..3` | `N x 4` | `O(N)` | Clean `op % 2` parity rule. |
| **Model 2: Operations DP** | Tabulation | `(index, op)` with `op = 0..3` | `(N + 1) x 5` | `O(N)` | Col 4 encodes base case `op = 4` with no conditionals. |
| **Model 2: Operations DP** | Space-Optimized | `ahead[5], curr[5]` | Two `5`-element arrays | `O(1)` | ⭐ **Super compact & clean** (5 integers). |
| **Model 3: Forward 4-Vars** | 4 Variables | `buy1, sell1, buy2, sell2` | None (4 scalars) | `O(1)` | Good to show as the final rolling compression. |

---

# PART 5: Seamless Bridge to Stock IV (LeetCode 188)

When the transaction cap expands from 2 to arbitrary `k`:
1. **Under Model 1 (3D DP):**
   * Change `tnxLeft` limit from `2` to `k`.
   * Matrix size: `dp[N + 1][2][k + 1]`.
   * Space-optimized: `ahead[2][k + 1]`.
2. **Under Model 2 (Operations DP):**
   * Total operations: `2 * k` (each transaction has 1 buy and 1 sell).
   * Matrix size: `dp[N + 1][2 * k + 1]`.
   * Space-optimized: `ahead[2 * k + 1]`.

The recurrence equations and transitions remain identical.
