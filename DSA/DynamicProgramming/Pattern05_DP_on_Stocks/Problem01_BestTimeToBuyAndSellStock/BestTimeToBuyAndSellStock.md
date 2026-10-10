# Problem 01: Best Time to Buy and Sell Stock (Single Transaction)

* **LeetCode Number:** 121
* **LeetCode Link:** [Best Time to Buy and Sell Stock - LeetCode](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/)
* **Difficulty:** Easy
* **Pattern:** DP on Stocks / Prefix Extremum (State Machine Foundation)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

You are given an array `prices` where `prices[i]` is the price of a given stock on the `i`-th day.

You want to maximize your profit by choosing a **single day** to buy one stock and choosing a **different day in the future** to sell that stock.

Return the **maximum profit** you can achieve from this transaction. If you cannot achieve any profit, return `0`.

### Example 1:
```text
Input: prices = [7, 1, 5, 3, 6, 4]
Output: 5
Explanation: Buy on day 1 (price = 1) and sell on day 4 (price = 6), profit = 6 - 1 = 5.
Note that buying on day 1 and selling on day 0 is not allowed because you must buy before you sell.
```

### Example 2:
```text
Input: prices = [7, 6, 4, 3, 1]
Output: 0
Explanation: In this case, no transactions are done and the max profit = 0.
```

### Constraints:
* `1 <= prices.length <= 10^5`
* `0 <= prices[i] <= 10^4`

---

## 2. Core Mental Model: The Prefix Minimum Invariant

At any given day `i`:
* If you decide to **sell** on day `i`, your profit is:
  ```text
  profit(i) = prices[i] - buyPrice
  ```
* To maximize `profit(i)`, you must minimize `buyPrice`.
* Since you can only buy on a day *before* day `i` (day `0 <= j < i`), the optimal buy price is simply:
  ```text
  minPriceBefore(i) = min(prices[0], prices[1], ..., prices[i - 1])
  ```

Therefore:
```text
maxProfit = max_(1 <= i < n) (prices[i] - minPriceBefore(i), 0)
```

---

## 3. Deep Walkthrough of User's Solution

The user submitted an explicit two-pass prefix minimum approach:

```java
public int maxProfit(int[] prices) {
    int[] prefix = new int[prices.length];
    int min = prices[0];

    for (int i = 1; i < prefix.length; i++) {
        min = Math.min(min, prices[i - 1]);
        prefix[i] = min;
    }

    int maxProfit = 0;

    for (int i = 1; i < prefix.length; i++) {
        maxProfit = Math.max(maxProfit, prices[i] - prefix[i]);
    }

    return maxProfit;
}
```

### Strengths:
1. **Flawless Precondition Alignment:**
   `prefix[i]` strictly records `min(prices[0 ... i - 1])`, preventing the fatal bug of buying and selling on the exact same day.
2. **Handling Descending Trends:**
   If prices only decrease (e.g. `[7, 6, 4, 3, 1]`), `prices[i] - prefix[i]` is negative; `maxProfit` starts at `0` and safely returns `0`.
3. **Linear Time:** Runs in `O(n)` time, completely avoiding naive `O(n^2)` pairwise comparisons.

### Optimization Opportunity: Rolling State Space Reduction
Notice that in the user's second loop, `prefix[i]` is read exactly once in order from left to right.
We do **not** need to materialize the entire array of size `n`. Maintaining a single rolling variable `minPrice` collapses auxiliary space from `O(n)` to **`O(1)`** and merges both passes into **one single pass**!

---

## 4. Multi-Tier Solution Architectures

### Tier 1: Brute Force (All Buy-Sell Pairs)
* **Concept:** Check every pair `(buyDay, sellDay)` with `buyDay < sellDay`.
* **Time Complexity:** `O(n^2)` (TLE for `n = 10^5`)
* **Space Complexity:** `O(1)`

```java
public int maxProfitBrute(int[] prices) {
    int maxProfit = 0;
    int n = prices.length;
    for (int i = 0; i < n; i++) {
        for (int j = i + 1; j < n; j++) {
            maxProfit = Math.max(maxProfit, prices[j] - prices[i]);
        }
    }
    return maxProfit;
}
```

---

### Tier 2: Two-Pass Prefix Array (User's Approach)
* **Concept:** Precompute minimum buy price seen so far in array `prefix[i]`.
* **Time Complexity:** `O(n)`
* **Space Complexity:** `O(n)` auxiliary array

```java
public int maxProfitPrefixArray(int[] prices) {
    int n = prices.length;
    if (n <= 1) return 0;

    int[] prefixMin = new int[n];
    int min = prices[0];

    for (int i = 1; i < n; i++) {
        min = Math.min(min, prices[i - 1]);
        prefixMin[i] = min;
    }

    int maxProfit = 0;
    for (int i = 1; i < n; i++) {
        maxProfit = Math.max(maxProfit, prices[i] - prefixMin[i]);
    }

    return maxProfit;
}
```

---

### Tier 3: One-Pass Greedy / Prefix DP (Globally Optimal)
* **Concept:** Combine prefix min calculation and max profit evaluation in a single pass.
* **Time Complexity:** `O(n)`
* **Space Complexity:** `O(1)`

```java
public int maxProfitOptimal(int[] prices) {
    int minPrice = Integer.MAX_VALUE;
    int maxProfit = 0;

    for (int price : prices) {
        if (price < minPrice) {
            minPrice = price; // Better day to buy found
        } else {
            maxProfit = Math.max(maxProfit, price - minPrice); // Potential sale
        }
    }

    return maxProfit;
}
```

---

### Tier 4: The 2-State Machine DP Foundation (Bridge to Stocks II - IV)
While LC 121 is simple, viewing it through the **Dynamic Programming State Machine** is what unlocks the entire Stock series (LC 122, 123, 188, 309, 714).

On any day `i`, we can be in one of two states:
1. `hold`: We bought a stock and currently hold it.
2. `notHold`: We sold the stock or never bought one.

For a single transaction:
* `hold[i] = max(hold[i - 1], -prices[i])` (Buy today for the first and only time, spending `prices[i]`).
* `notHold[i] = max(notHold[i - 1], hold[i - 1] + prices[i])` (Sell today to close our single transaction).

```java
public int maxProfitStateMachine(int[] prices) {
    int hold = -prices[0]; // Buying on day 0 costs prices[0]
    int notHold = 0;       // Profit having sold / never bought

    for (int i = 1; i < prices.length; i++) {
        notHold = Math.max(notHold, hold + prices[i]);
        hold = Math.max(hold, -prices[i]); // Can only buy once from 0 cash!
    }

    return notHold;
}
```

---

### Tier 5: Kadane's Algorithm Equivalence (Maximum Subarray Sum & Telescoping Proof)

#### The Mathematical Foundation (Telescoping Sum):
Let the stock prices on each day be represented by:
```text
prices = [a1, a2, a3, a4, a5, a6]
```

Define the daily price difference array `diff` (where `b_k` is the price change from day `k - 1` to day `k`):
```text
diff = [b1, b2, b3, b4, b5, b6]

where:
b1 = 0
b2 = a2 - a1
b3 = a3 - a2
b4 = a4 - a3
b5 = a5 - a4
b6 = a6 - a5
```

Now, suppose we buy on day 2 (at price `a2`) and sell on day 5 (at price `a5`).
The profit achieved is:
```text
Profit = a5 - a2
```

Watch what happens when we sum the contiguous differences `b3 + b4 + b5`:
```text
  b3 + b4 + b5 = (a3 - a2) + (a4 - a3) + (a5 - a4)

Regrouping:
               = -a2 + (a3 - a3) + (a4 - a4) + a5
               = -a2 +    0      +    0      + a5
               = a5 - a2
```

#### The Telescoping Collapse:
Every intermediate price `a3` and `a4` appears exactly twice with opposite signs:
1. `+a_k`: value gained holding into day `k`.
2. `-a_k`: cost basis carried from day `k` into day `k + 1`.

Because all intermediate prices cancel out in pairs, the sum collapses:
```text
sum_(k = buy + 1)^(sell) diff[k] = prices[sell] - prices[buy]
```

#### Why This Reduces to Kadane's Algorithm:
1. Choosing any buy day `i` and sell day `j` (`i < j`) corresponds to selecting the **contiguous subarray** `diff[i + 1 ... j]`.
2. Conversely, every contiguous subarray of `diff` represents a valid buy-sell transaction.
3. Therefore, finding the single transaction that maximizes profit is **strictly equivalent to finding the Maximum Subarray Sum** on array `diff`!
4. Kadane's Algorithm solves Maximum Subarray Sum in `O(n)` time and `O(1)` space without even needing to materialize the `diff` array:

```java
public int maxProfitKadane(int[] prices) {
    int maxCur = 0;
    int maxSoFar = 0;

    for (int i = 1; i < prices.length; i++) {
        // Daily difference on-the-fly (b_i = a_i - a_(i-1))
        int diff = prices[i] - prices[i - 1];

        // Kadane's choice: extend previous subarray or reset if negative
        maxCur = Math.max(0, maxCur + diff);
        maxSoFar = Math.max(maxSoFar, maxCur);
    }

    return maxSoFar;
}
```

---

## 5. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **1. Brute Force** | `O(n^2)` | `O(1)` | Elementary to code. | TLE on `n = 10^5`. | Only as naive baseline. |
| **2. Two-Pass Prefix Array** | `O(n)` | `O(n)` | Clear separation of prefix min and difference. | Allocates unnecessary array. | User's starting solution. |
| **3. One-Pass Prefix DP** | `O(n)` | `O(1)` | Minimalist 6 lines, single pass, optimal memory. | Simple problem-specific logic. | **Globally Optimal for Interviews** |
| **4. State Machine DP** | `O(n)` | `O(1)` | **Directly scales** to Stock II, III, IV, Cooldown, and Fee! | Slightly more abstract for single trade. | **Must know for Staff / L5+** |
| **5. Kadane's Algorithm** | `O(n)` | `O(1)` | Reveals beautiful duality with maximum subarray sum. | Requires transforming into daily differences. | Impressive interview insight. |

---

## 6. Subtle Pitfalls & Edge Cases

1. **Strictly Decreasing Prices (`prices = [7, 6, 5, 4, 3, 1]`):**
   * No profit can ever be made.
   * `maxProfit` must remain `0` (you are never forced to trade).
2. **Single Day Array (`prices = [5]`):**
   * You cannot buy and sell on the same day.
   * Must return `0`.
3. **Flat Prices (`prices = [3, 3, 3, 3]`):**
   * Difference is `0`, returns `0`.
4. **V-Shaped Drop and Rebound (`prices = [2, 4, 1]`):**
   * Buying at 2 and selling at 4 yields profit 2.
   * Day 2 drops to 1, but there are no future days to sell.
   * Max profit remains 2 (must not overwrite with negative/zero).

---

## 7. The Roadmap Ahead: Stock Pattern Roadmap

Mastering this problem unlocks the 6-stage Stock series:

```text
Problem 01: LC 121 - At most 1 transaction                (Single Prefix Min)
Problem 02: LC 122 - Unlimited transactions               (Greedy / 2-State Machine)
Problem 03: LC 123 - At most 2 transactions               (4-State Machine)
Problem 04: LC 188 - At most K transactions               (2K-State Machine or DP table)
Problem 05: LC 309 - Unlimited with 1-day Cooldown        (3-State Machine: Hold, Sold, Cooldown)
Problem 06: LC 714 - Unlimited with Transaction Fee       (2-State Machine with Fee deduction)
```
