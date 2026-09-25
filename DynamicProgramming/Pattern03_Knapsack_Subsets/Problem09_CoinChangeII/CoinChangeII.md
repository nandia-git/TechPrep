# Problem 09: Coin Change II (Total Ways)

* **LeetCode Number:** 518
* **LeetCode Link:** [Coin Change II - LeetCode](https://leetcode.com/problems/coin-change-ii/)
* **Difficulty:** Medium
* **Pattern:** Knapsack / Subsets (Unbounded Knapsack Variant - Count Combinations)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

You are given an integer array `coins` representing coins of different denominations and an integer `amount` representing a total amount of money.

Return the number of combinations that make up that amount. If that amount of money cannot be made up by any combination of the coins, return `0`.

You may assume that you have an **infinite number** of each kind of coin.

The answer is guaranteed to fit into a signed 32-bit integer.

### Example 1:
```text
Input: amount = 5, coins = [1, 2, 5]
Output: 4
Explanation: There are four ways to make up the amount:
5 = 5
5 = 2 + 2 + 1
5 = 2 + 1 + 1 + 1
5 = 1 + 1 + 1 + 1 + 1
```

### Example 2:
```text
Input: amount = 3, coins = [2]
Output: 0
Explanation: The amount of 3 cannot be made up just with coins of 2.
```

### Example 3:
```text
Input: amount = 10, coins = [10]
Output: 1
```

### Constraints:
* `1 <= coins.length <= 300`
* `1 <= coins[i] <= 5000`
* All values of `coins` are unique.
* `0 <= amount <= 5000`

---

## 2. Core Mental Model: Unbounded Knapsack

This problem is the classic **Unbounded Knapsack Counting** problem.

### 0/1 Knapsack vs. Unbounded Knapsack:
1. In **0/1 Knapsack**, once an item is picked, we must move to `index - 1` (each item can be used at most once).
2. In **Unbounded Knapsack**, when a coin is picked, we **stay at the same index** (`index`) because that coin remains available for unlimited subsequent picks!

```text
notPick = f(index - 1, target)
pick    = f(index,     target - coins[index])   // Notice: index stays the same!

totalWays = notPick + pick
```

---

## 3. The Two Universal Loop Direction Rules in 1D Knapsack DP

Understanding **why** the loop goes in a specific direction is the single most important intuition in knapsack dynamic programming.

```text
+-------------------------+-----------------------------------+-----------------------------------+
| Pattern                 | Recurrence                        | 1D Loop Direction                 |
+-------------------------+-----------------------------------+-----------------------------------+
| 0/1 Knapsack (Bounded)  | dp[i][j] = dp[i-1][j] +           | RIGHT to LEFT (Backwards)         |
|                         |            dp[i-1][j - coin]      | for (int j = target; j >= coin; j--)|
|                         | (Depends on PREVIOUS row)         | Prevents using coin > 1 time      |
+-------------------------+-----------------------------------+-----------------------------------+
| Unbounded Knapsack      | dp[i][j] = dp[i-1][j] +           | LEFT to RIGHT (Forwards)          |
| (Infinite Supply)       |            dp[i][j - coin]        | for (int j = coin; j <= target; j++)|
|                         | (Depends on CURRENT row)          | Naturally accumulates multiple    |
|                         |                                   | uses of the same coin!            |
+-------------------------+-----------------------------------+-----------------------------------+
```

### Why Left-to-Right Works for Unbounded Knapsack:
When updating `dp[j] = dp[j] + dp[j - coin]`:
* `dp[j]` before the assignment holds the number of ways using only previous coins (`dp[i - 1][j]`).
* `dp[j - coin]` has **already been updated** in the current loop for `coins[i]`. Thus, it already includes combinations using 1, 2, 3... copies of `coins[i]`!
* Adding `dp[j - coin]` seamlessly folds in all multiple-coin combinations without any extra recursion.

---

## 4. Deep Walkthrough of User's Solution & Analysis

The user submitted two parts:
1. A recursive helper `countHelper(index, target, coins)`.
2. An attempt at 1D bottom-up tabulation in `change(amount, coins)`.

### Part A: The Recursive Helper (Spot On!):
```java
public int countHelper(int index, int target, int[] coins) {
    if (target == 0) return 1;
    if (index == 0) {
        if (target % coins[0] == 0) return 1;
        else return 0;
    }

    int notPick = countHelper(index - 1, target, coins);
    int pick = 0;
    if (coins[index] <= target) {
        pick = countHelper(index, target - coins[index], coins); // Correct: stays on index!
    }

    return notPick + pick;
}
```
* **Correctness:** The recursive formulation correctly captured unbounded choice (`countHelper(index, target - coins[index], ...)`).
* **Base Cases:**
  * `target == 0`: 1 way (empty combination).
  * `index == 0`: If `target` is a multiple of `coins[0]`, exactly 1 way (use `target / coins[0]` copies of `coins[0]`), else 0.

### Part B: The 1D Tabulation Roadblocks:
In the user's iterative attempt:
```java
// User's draft:
int[] dp = new int[amount+1];
dp[0]=1;
for(int i=1;i<=amount;i++) {
    if(amount%coins[i]==0) dp[i]=1;  // Bug 1: ArrayIndexOutOfBoundsException!
}

for(int i=1;i<coins.length;i++) {
    for(int j=amount;j>=1;j--) {     // Bug 2: Backwards loop (0/1 knapsack instead of unbounded)
        int notPick=dp[j];
        int pick=0;
        if(coins[i]<=j) pick=        // Bug 3: Cut off / incomplete
    }
}
```

1. **Index Out of Bounds:** `for (int i = 1; i <= amount; i++) coins[i]` iterates `i` up to `amount`, but `coins` has size `coins.length`. When `amount >= coins.length`, `coins[i]` crashes.
2. **Backward Loop Confusion:** The user defaulted to the 0/1 Knapsack habit of looping `j = amount; j >= 1; j--`. Because Coin Change II allows infinite supply, iterating backwards prevents a coin from being used more than once!
3. **Redundant Base Row Logic:** When `dp[0] = 1` is initialized, we do **not** even need a separate loop for `coins[0]`. Processing all coins in a single unified loop with left-to-right traversal automatically handles everything!

---

## 5. Combinations vs. Permutations (Crucial Interview Distinction!)

A very common interview trap is confusing:
* **LeetCode 518 (Coin Change II):** Count **Combinations** (order does NOT matter: `[1, 2]` is the same as `[2, 1]`).
* **LeetCode 377 (Combination Sum IV):** Count **Permutations** (order DOES matter: `[1, 2]` and `[2, 1]` are different).

### How Loop Nesting Controls Combinations vs. Permutations:

```java
// COMBINATIONS (LC 518 - Coin Change II)
// Outer loop: COINS, Inner loop: AMOUNT
// Ensures coins are considered in a fixed order (no duplicate permutations!)
for (int coin : coins) {
    for (int j = coin; j <= amount; j++) {
        dp[j] += dp[j - coin];
    }
}

// PERMUTATIONS (LC 377 - Combination Sum IV)
// Outer loop: AMOUNT, Inner loop: COINS
// At each amount, any coin can be placed first, second, etc.
for (int j = 1; j <= amount; j++) {
    for (int coin : coins) {
        if (j >= coin) {
            dp[j] += dp[j - coin];
        }
    }
}
```

---

## 6. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (Exponential)
* **Time Complexity:** `O(2^(amount / min(coins)))` (Exponential TLE)
* **Space Complexity:** `O(amount / min(coins))` call stack

```java
public int changeRec(int amount, int[] coins) {
    return recHelper(coins.length - 1, amount, coins);
}

private int recHelper(int index, int target, int[] coins) {
    if (target == 0) return 1;
    if (index == 0) {
        return (target % coins[0] == 0) ? 1 : 0;
    }
    int notPick = recHelper(index - 1, target, coins);
    int pick = 0;
    if (coins[index] <= target) {
        pick = recHelper(index, target - coins[index], coins);
    }
    return notPick + pick;
}
```

---

### Tier 2: Top-Down Memoization (User's Completed Approach)
* **State:** `dp[index][target]`
* **Time Complexity:** `O(n * amount)`
* **Space Complexity:** `O(n * amount)` table + `O(amount)` recursion stack

```java
public int changeMemo(int amount, int[] coins) {
    int n = coins.length;
    int[][] dp = new int[n][amount + 1];
    for (int[] row : dp) Arrays.fill(row, -1);
    return memoHelper(n - 1, amount, coins, dp);
}

private int memoHelper(int index, int target, int[] coins, int[][] dp) {
    if (target == 0) return 1;
    if (index == 0) {
        return (target % coins[0] == 0) ? 1 : 0;
    }
    if (dp[index][target] != -1) return dp[index][target];

    int notPick = memoHelper(index - 1, target, coins, dp);
    int pick = 0;
    if (coins[index] <= target) {
        pick = memoHelper(index, target - coins[index], coins, dp);
    }
    return dp[index][target] = notPick + pick;
}
```

---

### Tier 3: 2D Bottom-Up Tabulation
* **State:** `dp[i][j]` = number of combinations to make amount `j` using coins from index `0` to `i`.
* **Base Case:** For `i = 0`, if `j % coins[0] == 0`, `dp[0][j] = 1`, else `0`. For all `i`, `dp[i][0] = 1`.
* **Time Complexity:** `O(n * amount)`
* **Space Complexity:** `O(n * amount)`

```java
public int change2D(int amount, int[] coins) {
    int n = coins.length;
    int[][] dp = new int[n][amount + 1];

    for (int j = 0; j <= amount; j++) {
        if (j % coins[0] == 0) dp[0][j] = 1;
    }

    for (int i = 1; i < n; i++) {
        for (int j = 0; j <= amount; j++) {
            int notPick = dp[i - 1][j];
            int pick = (coins[i] <= j) ? dp[i][j - coins[i]] : 0; // Same row i!
            dp[i][j] = notPick + pick;
        }
    }

    return dp[n - 1][amount];
}
```

---

### Tier 4: Clean Canonical 1D Space-Optimized DP (Globally Optimal)
* **Concept:** Compress the 2D matrix into a 1D array of size `amount + 1`. Iterating left-to-right (`j = coin; j <= amount; j++`) inherently uses the current row's updated values.
* **Time Complexity:** `O(n * amount)`
* **Space Complexity:** `O(amount)`

```java
public int change1D(int amount, int[] coins) {
    int[] dp = new int[amount + 1];
    dp[0] = 1; // 1 combination to make amount 0 (choose no coins)

    for (int coin : coins) {
        for (int j = coin; j <= amount; j++) {
            dp[j] += dp[j - coin];
        }
    }

    return dp[amount];
}
```

---

## 7. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Verdict |
|---|---|---|---|---|---|
| **1. Pure Recursion** | `O(2^(amount/minCoin))` | `O(amount/minCoin)` | Intuitive branch structure. | Severe TLE. | Baseline conceptual explanation only. |
| **2. Top-Down Memoization** | `O(n * amount)` | `O(n * amount)` + stack | Natural translation from recursion. | Memory overhead, recursion limit. | Acceptable in interviews. |
| **3. 2D Tabulation** | `O(n * amount)` | `O(n * amount)` | Clear grid visualization of state dependencies. | Allocates `n * amount` matrix. | Great stepping stone. |
| **4. 1D Space-Optimized DP** | `O(n * amount)` | `O(amount)` | Minimalist 6 lines of code, optimal space, cache-friendly. | Must remember outer=coin, inner=forward. | **Globally Optimal (Staff Pick)** |

---

## 8. Subtle Pitfalls & Edge Cases

1. **`amount = 0`:**
   * Expected output: `1` (1 way: choose 0 coins).
   * Handled by initializing `dp[0] = 1`.
2. **Impossible Amount (`amount = 3, coins = [2]`):**
   * Expected output: `0`.
   * Array initializes to `0`, `dp[3]` remains `0`.
3. **Empty / No Valid Combinations (`coins = [5], amount = 7`):**
   * `dp[7]` remains `0`.
4. **Order of Loops:**
   * Outer `coin`, inner `amount` -> **Combinations** (Correct).
   * Outer `amount`, inner `coin` -> **Permutations** (Wrong for LC 518).
5. **Inner Loop Direction:**
   * Forwards (`coin -> amount`) -> **Unbounded Knapsack** (Correct).
   * Backwards (`amount -> coin`) -> **0/1 Knapsack** (Wrong for LC 518).

---

## 9. Interview Follow-Up Questions

### Question 1: What if coin denominations can be used at most `K` times (Bounded Knapsack)?

#### The Conceptual Distinction:
When each coin denomination can be picked at most `K` times (or `limits[i]` times for each coin `i`), the problem shifts from **Unbounded Knapsack** to **Bounded Knapsack (Counting Combinations)**.

```text
Transition for each coin:
dp[i][j] = sum_{count = 0}^{min(K, j / coin)} dp[i - 1][j - count * coin]
```

> **WARNING — The Binary Splitting Trap in Combination Counting:**
> In Bounded Knapsack for **optimization** (max/min value, such as 0/1 Knapsack with item counts), decomposing `K` into powers of 2 (`1, 2, 4, ..., remainder`) is standard. 
> However, for **counting combinations**, Binary Splitting produces **duplicate representations** (e.g. if `K = 6`, split into sizes `1, 2, 3`; the value 3 can be formed as `{1, 2}` or `{3}`, causing duplicate overcounting!).
> Therefore, for counting combinations with bounds, we use either:
> 1. **Direct Bounded DP:** `O(n * amount * K)` time, `O(amount)` space.
> 2. **Sliding Window / Prefix Sum modulo `coin`:** `O(n * amount)` time, `O(amount)` space (Optimal & independent of `K`!).

---

#### Approach A: Direct Bounded DP (`O(n * amount * K)`)
Iterate through possible counts `0 <= count <= K` for the current coin, building `next` from `dp`:

```java
public int changeBoundedNaive(int amount, int[] coins, int k) {
    int[] dp = new int[amount + 1];
    dp[0] = 1;

    for (int coin : coins) {
        int[] next = new int[amount + 1];
        for (int j = 0; j <= amount; j++) {
            for (int count = 0; count <= k && count * coin <= j; count++) {
                next[j] += dp[j - count * coin];
            }
        }
        dp = next;
    }

    return dp[amount];
}
```

---

#### Approach B: Optimal Sliding Window Prefix Sum DP (`O(n * amount)`)
Notice that for a fixed remainder `r = j % coin`:
```text
next[r + m * coin] = dp[r + m * coin] + dp[r + (m - 1) * coin] + ... + dp[r + (m - K) * coin]
```
This is a fixed-size **sliding window of length `K + 1`** with step size `coin`!
By maintaining a running window sum and subtracting `dp[j - (K + 1) * coin]` as the window moves right, each state is computed in `O(1)` amortized time:

```java
public int changeBoundedOptimal(int amount, int[] coins, int k) {
    int[] dp = new int[amount + 1];
    dp[0] = 1;

    for (int coin : coins) {
        int[] next = new int[amount + 1];
        
        // Process each residue class modulo 'coin' independently
        for (int r = 0; r < coin; r++) {
            int windowSum = 0;
            for (int j = r; j <= amount; j += coin) {
                windowSum += dp[j];
                
                // Evict elements that exceed the limit of K coins
                int discardIdx = j - (k + 1) * coin;
                if (discardIdx >= 0) {
                    windowSum -= dp[discardIdx];
                }
                next[j] = windowSum;
            }
        }
        dp = next;
    }

    return dp[amount];
}
```

#### Supporting Variable Limits per Coin (`limits[i]`):
If each coin has an individual limit `limits[i]`, replace `k` with `limits[i]` in the inner loop. The sliding window logic remains identical and runs in `O(n * amount)` time.

### Question 2: What if we also want to return the actual combinations of coins, not just the count?
* **Answer:**
  * For counts, DP is optimal in `O(n * amount)`.
  * For enumerating all combinations, use Backtracking with sorted coins:
  ```java
  void backtrack(int start, int remaining, List<Integer> current, List<List<Integer>> result)
  ```
  * Pruning: if `coins[i] > remaining`, break early (since array is sorted).
