# Problem 02: Best Time to Buy and Sell Stock II (Infinite Transactions)

* **LeetCode Number:** 122
* **LeetCode Link:** [Best Time to Buy and Sell Stock II - LeetCode](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/)
* **Difficulty:** Medium
* **Pattern:** DP on Stocks (2-State Machine DP / Infinite Transactions)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

You are given an integer array `prices` where `prices[i]` is the price of a given stock on the `i`-th day.

On each day, you may decide to buy and/or sell the stock. You can only hold **at most one** share of the stock at any time. However, you can buy it and then immediately sell it on the same day.

Find and return the **maximum profit** you can achieve.

### Example 1:
```text
Input: prices = [7, 1, 5, 3, 6, 4]
Output: 7
Explanation: 
Buy on day 1 (price = 1) and sell on day 2 (price = 5), profit = 5 - 1 = 4.
Then buy on day 3 (price = 3) and sell on day 4 (price = 6), profit = 6 - 3 = 3.
Total profit is 4 + 3 = 7.
```

### Example 2:
```text
Input: prices = [1, 2, 3, 4, 5]
Output: 4
Explanation: 
Buy on day 0 (price = 1) and sell on day 4 (price = 5), profit = 5 - 1 = 4.
Total profit is 4.
```

### Example 3:
```text
Input: prices = [7, 6, 4, 3, 1]
Output: 0
Explanation: There is no way to make a positive profit, so we never buy the stock to achieve profit 0.
```

### Constraints:
* `1 <= prices.length <= 3 * 10^4`
* `0 <= prices[i] <= 10^4`

---

## 2. Core Mental Model: The 2-State Machine DP

In Stock I (LC 121), you were restricted to **at most 1 transaction**.
In Stock II (LC 122), you can execute **unlimited transactions**, provided you never hold more than 1 stock simultaneously.

### The Decision Tree at Day `i`:
On any given day `i`, your current state depends on whether you already hold a stock (`canBuy == 0`) or are free to buy (`canBuy == 1`).

```text
State 1: canBuy == 1 (Free to Buy / Cash in hand)
Two choices:
  1. DO NOT BUY today: Stay in state 1 tomorrow.
     Profit = f(i + 1, 1)
  2. BUY today: Pay prices[i], move to state 0 tomorrow.
     Profit = -prices[i] + f(i + 1, 0)
Recurrence:
  f(i, 1) = max(f(i + 1, 1), -prices[i] + f(i + 1, 0))

State 0: canBuy == 0 (Holding stock / Must sell to buy again)
Two choices:
  1. DO NOT SELL today: Stay in state 0 tomorrow.
     Profit = f(i + 1, 0)
  2. SELL today: Gain prices[i], return to state 1 tomorrow.
     Profit = +prices[i] + f(i + 1, 1)
Recurrence:
  f(i, 0) = max(f(i + 1, 0), prices[i] + f(i + 1, 1))
```

### Base Case:
When `i == prices.length`:
No more trading days exist, so remaining achievable profit is `0`.

---

## 3. Deep Walkthrough of User's Solution

The user submitted an exceptional end-to-end progression:
1. **Recursion:** State tuple `(index, canBuy)`.
2. **Memoization:** Caching subproblems in `dp[prices.length][2]`.
3. **Tabulation:** Bottom-up table filling from day `n - 1` backwards to day `0`.
4. **Space Optimization:** Collapsing `dp[n][2]` to two scalar rolling variables (`buy` and `notBuy`).

### Deep Dive into the User's Space Optimization:
```java
public int maxProfit(int[] prices) {
    int buy = 0;
    int notBuy = prices[prices.length - 1];

    for (int i = prices.length - 2; i >= 0; i--) {
        notBuy = Math.max(notBuy, prices[i] + buy);
        buy = Math.max(buy, -prices[i] + notBuy);
    }
    return buy;
}
```

#### Why does updating `notBuy` before `buy` remain mathematically sound?
Notice that in the loop:
`notBuy` is updated first using the previous day's `buy`.
Then `buy` is updated using the *new* `notBuy`.
Substitute the new `notBuy` into `buy`:
```text
buy = max(buy, -prices[i] + max(prevNotBuy, prices[i] + buy))
    = max(buy, -prices[i] + prevNotBuy, -prices[i] + prices[i] + buy)
    = max(buy, -prices[i] + prevNotBuy, buy)
    = max(buy, -prices[i] + prevNotBuy)
```
Notice that `-prices[i] + prices[i] + buy = buy`, which represents buying and selling on the exact same day (profit 0). It never surpasses `buy`!
Therefore, sequential in-place updates do not distort the result.

---

## 4. The Greedy Peak-Valley Equivalence (The 4-Line Alternative)

Because there are **no transaction fees** and **no limits** on the number of trades, any multi-day upward price swing can be decomposed into a sum of single-day gains:

```text
If prices = [1, 3, 5]:
Buy at 1 and sell at 5: Profit = 5 - 1 = 4.
Daily steps: (3 - 1) + (5 - 3) = 2 + 2 = 4.
```

Whenever the price increases from day `i - 1` to day `i` (`prices[i] > prices[i - 1]`), we simply capture the gain `prices[i] - prices[i - 1]`. Whenever the price drops, we do nothing.

```java
public int maxProfitGreedy(int[] prices) {
    int profit = 0;
    for (int i = 1; i < prices.length; i++) {
        if (prices[i] > prices[i - 1]) {
            profit += prices[i] - prices[i - 1];
        }
    }
    return profit;
}
```

> **Why learn DP if Greedy works?**
> Greedy only works because transactions are **unlimited** and **cost-free**.
> As soon as interviewers add:
> * Transaction limit `k = 2` (LC 123)
> * Transaction limit `k` (LC 188)
> * Cooldown period of 1 day (LC 309)
> * Transaction fee (LC 714)
> 
> **Greedy completely fails**, and only the **State Machine DP** you wrote can solve them!

---

## 5. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (User's Approach)
* **Time Complexity:** `O(2^n)`
* **Space Complexity:** `O(n)` call stack

```java
public int maxProfitRec(int[] prices) {
    return helper(0, 1, prices);
}

private int helper(int index, int canBuy, int[] prices) {
    if (index == prices.length) return 0;

    if (canBuy == 1) {
        int idle = helper(index + 1, 1, prices);
        int buy = -prices[index] + helper(index + 1, 0, prices);
        return Math.max(idle, buy);
    } else {
        int idle = helper(index + 1, 0, prices);
        int sell = prices[index] + helper(index + 1, 1, prices);
        return Math.max(idle, sell);
    }
}
```

---

### Tier 2: Top-Down Memoization (User's Approach)
* **State:** `dp[index][canBuy]`
* **Time Complexity:** `O(n * 2) = O(n)`
* **Space Complexity:** `O(n * 2)` table + `O(n)` recursion stack

```java
public int maxProfitMemo(int[] prices) {
    int n = prices.length;
    int[][] dp = new int[n][2];
    for (int[] row : dp) Arrays.fill(row, -1);
    return memoHelper(0, 1, prices, dp);
}

private int memoHelper(int index, int canBuy, int[] prices, int[][] dp) {
    if (index == prices.length) return 0;
    if (dp[index][canBuy] != -1) return dp[index][canBuy];

    if (canBuy == 1) {
        int idle = memoHelper(index + 1, 1, prices, dp);
        int buy = -prices[index] + memoHelper(index + 1, 0, prices, dp);
        return dp[index][canBuy] = Math.max(idle, buy);
    } else {
        int idle = memoHelper(index + 1, 0, prices, dp);
        int sell = prices[index] + memoHelper(index + 1, 1, prices, dp);
        return dp[index][canBuy] = Math.max(idle, sell);
    }
}
```

---

### Tier 3: 2D Bottom-Up Tabulation (User's Approach)
* **Time Complexity:** `O(n)`
* **Space Complexity:** `O(n)`

```java
public int maxProfitTabulation(int[] prices) {
    int n = prices.length;
    int[][] dp = new int[n + 1][2];

    // Base case: day n has 0 profit for both states
    dp[n][0] = 0;
    dp[n][1] = 0;

    for (int i = n - 1; i >= 0; i--) {
        // Can buy: choose idle or buy
        dp[i][1] = Math.max(dp[i + 1][1], -prices[i] + dp[i + 1][0]);
        // Cannot buy (hold): choose idle or sell
        dp[i][0] = Math.max(dp[i + 1][0], prices[i] + dp[i + 1][1]);
    }

    return dp[0][1];
}
```

---

### Tier 4: Space-Optimized State Machine (User's Approach / Globally Optimal)
* **Time Complexity:** `O(n)`
* **Space Complexity:** `O(1)`

```java
public int maxProfitOptimal(int[] prices) {
    int aheadBuy = 0;
    int aheadNotBuy = 0;

    for (int i = prices.length - 1; i >= 0; i--) {
        int currBuy = Math.max(aheadBuy, -prices[i] + aheadNotBuy);
        int currNotBuy = Math.max(aheadNotBuy, prices[i] + aheadBuy);

        aheadBuy = currBuy;
        aheadNotBuy = currNotBuy;
    }

    return aheadBuy;
}
```

---

### Tier 5: Peak-Valley Greedy Scan
* **Time Complexity:** `O(n)`
* **Space Complexity:** `O(1)`

```java
public int maxProfitGreedy(int[] prices) {
    int maxProfit = 0;
    for (int i = 1; i < prices.length; i++) {
        if (prices[i] > prices[i - 1]) {
            maxProfit += prices[i] - prices[i - 1];
        }
    }
    return maxProfit;
}
```

---

## 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **1. Pure Recursion** | `O(2^n)` | `O(n)` stack | Natural binary decision tree. | Severe TLE. | Baseline conceptual formulation. |
| **2. Memoization** | `O(n)` | `O(n)` | Caches `2n` states. | Recursion call stack overhead. | Acceptable. |
| **3. 2D Tabulation** | `O(n)` | `O(n)` | Explicit bottom-up iteration. | Matrix allocation. | Great stepping stone. |
| **4. 2-State Rolling DP** | `O(n)` | `O(1)` | **Direct template** for Stocks III, IV, Cooldown & Fee. | Slightly longer than greedy. | **Globally Optimal (Staff Choice)** |
| **5. Peak-Valley Greedy** | `O(n)` | `O(1)` | Minimal 4 lines. | Does not generalize to fees, limits, or cooldowns. | Great for quick solve. |

---

## 7. Subtle Pitfalls & Edge Cases

1. **Strictly Decreasing Prices (`prices = [5, 4, 3, 2, 1]`):**
   * Never buy -> returns `0`.
2. **Strictly Increasing Prices (`prices = [1, 2, 3, 4, 5]`):**
   * Can be viewed as buying on day 0 and selling on day 4, or trading every day. Both yield `4`.
3. **Array with 1 Element (`prices = [5]`):**
   * Cannot sell -> returns `0`.
4. **Repeated Prices (`prices = [2, 2, 2, 2]`):**
   * No profit possible -> returns `0`.
