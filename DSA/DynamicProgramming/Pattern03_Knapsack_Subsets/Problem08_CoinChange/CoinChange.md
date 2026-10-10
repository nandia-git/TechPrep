# Problem 08: Coin Change (Fewest Coins)
*LeetCode 322 (Medium) - Classical DP-20 (Unbounded Knapsack)*

---

## 1. Problem Statement & Mathematical Foundation

You are given an integer array `coins` representing coins of different denominations and an integer `amount` representing a total amount of money.

Return the **fewest number of coins** that you need to make up that amount. If that amount of money cannot be made up by any combination of the coins, return `-1`.

You may assume that you have an **infinite number** of each kind of coin.

### Visual Example:
```text
Input: coins = [1, 2, 5], amount = 11

Possible Combinations to reach 11:
  11 * 1-cent coins                 --> 11 coins
  5 * 2-cent coins + 1 * 1-cent coin --> 6 coins
  2 * 5-cent coins + 1 * 1-cent coin --> 3 coins  <-- Minimum!

Output: 3 (5 + 5 + 1 = 11)
```

### Constraints:
* `1 <= coins.length <= 12`
* `1 <= coins[i] <= 2^31 - 1`
* `0 <= amount <= 10,000`

---

## 2. Core Mental Model: The Unbounded Knapsack Transition

This is the canonical **Unbounded Knapsack** minimization problem.

### Contrast: 0/1 Knapsack vs Unbounded Knapsack
* In **0/1 Knapsack**, each item can only be taken **at most once**.
  When you pick item `i`, you must advance to `i - 1`:
  ```text
  pick_01 = val[i] + solve(i - 1, w - wt[i])
  ```
* In **Unbounded Knapsack (Coin Change)**, each item can be taken **infinitely many times**.
  When you pick coin `i`, you **stay at index `i`** to allow choosing coin `i` again:
  ```text
  pick_unbounded = 1 + solve(i, amount - coins[i])
  ```

### The State Recurrence:
Let `dp[i][a]` be the minimum coins to make amount `a` using coins from index `0` to `i`:
```text
dp[i][a] = min(
    dp[i - 1][a],                   // notPick: do not use coin i
    coins[i] <= a ? 1 + dp[i][a - coins[i]] : INF  // pick: use coin i and remain at i
)
```
Notice: on `pick`, we read from row `i` (`dp[i]`), NOT row `i - 1`!

---

## 3. The 1D Space Optimization: Why Left-to-Right Loop Direction is Mandatory

In Problem 06 (0/1 Knapsack), we proved that the inner loop **MUST iterate Right-to-Left** (`W` down to `wt[i]`) to prevent an item from being reused.

In **Coin Change**, we want the exact OPPOSITE: we **WANT** coins to be reusable!

```text
Row i - 1:  [ ... dp[i-1][a - coin] ... dp[i-1][a] ... ]
                     \                      |
Row i:      [ ... dp[i][a - coin]   ... dp[i][a]   ... ]
                     \                      ^
                      +---------------------+ (reads from CURRENT row i!)
```

### Why Left-to-Right Iteration (`a = coin` up to `amount`) Works:
1. When computing `dp[a]`, we evaluate `1 + dp[a - coin]`.
2. Because we iterate left-to-right, `dp[a - coin]` has **ALREADY been updated** in the current loop.
3. Therefore, `dp[a - coin]` already includes possible uses of `coin`, allowing the same coin denomination to be picked 1, 2, 3, or more times!

```text
+-------------------------------------------------------------------------------+
| Problem Type          | Reusability | 1D Array Loop Direction                 |
|-----------------------|-------------|-----------------------------------------|
| 0/1 Knapsack          | At most 1   | RIGHT-to-LEFT  (W down to wt[i])       |
| Unbounded Coin Change | Infinite    | LEFT-to-RIGHT  (coin up to amount)      |
+-------------------------------------------------------------------------------+
```

---

## 4. Alternative Interview Paradigm: Graph BFS Shortest Path

Coin Change can also be modeled as finding the **Shortest Path in an Unweighted Directed Graph**:
* **Vertices (States):** Amounts from `0` to `amount`.
* **Edges (Transitions):** From state `u`, add coin `c` to reach state `u + c`.
* **Edge Weight:** Exactly 1 (each edge costs 1 coin).
* **Source:** Amount `0`.
* **Target:** Amount `amount`.

Because all edge weights are uniform (1 coin), **Breadth-First Search (BFS)** guarantees that the first time we visit node `amount`, we have reached it using the **minimum possible number of edges (coins)**!

* **Time Complexity:** `O(amount * coins.length)`
* **Space Complexity:** `O(amount)` for queue and visited array.

---

## 5. Deep Walkthrough of User's Solution

The user submitted all 4 classical DP tiers (Recursion, Memoization, Tabulation, 1D Array).

### Key Strengths:
1. **Unbounded Index Retention:**
   In recursion and memoization:
   ```java
   pick = 1 + minHelper(index, amount - coins[index], coins, dp);
   ```
   Correctly retained `index` (rather than `index - 1`) on the pick choice.
2. **Left-to-Right Inner Loop:**
   In 1D array:
   ```java
   for (int j = 1; j <= amount; j++) { ... }
   ```
   Correctly used forward traversal to enable unbounded coin reuse.
3. **Integer Overflow Prevention:**
   Used `(int) 1e9` instead of `Integer.MAX_VALUE`.
   *(If `Integer.MAX_VALUE` is used, `1 + Integer.MAX_VALUE` overflows to negative values (`Integer.MIN_VALUE`), completely corrupting `Math.min`!)*

### Senior Refinement:
The canonical senior 1D DP simplifies the code down to 10 lines by initializing `dp[0] = 0` and all other cells to `amount + 1`, eliminating the need for a separate base case loop on `coins[0]`.

---

## 6. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion
* Time Complexity: `O(coins.length^amount)`
* Space Complexity: `O(amount)` call stack

```java
public int coinChangeRec(int[] coins, int amount) {
    int ans = minHelper(coins.length - 1, amount, coins);
    return ans != (int) 1e9 ? ans : -1;
}

private int minHelper(int index, int amount, int[] coins) {
    if (amount == 0) return 0;
    if (index == 0) {
        return (coins[0] <= amount && amount % coins[0] == 0) ? amount / coins[0] : (int) 1e9;
    }

    int notPick = minHelper(index - 1, amount, coins);
    int pick = (int) 1e9;
    if (coins[index] <= amount) {
        pick = 1 + minHelper(index, amount - coins[index], coins); // Index stays!
    }

    return Math.min(pick, notPick);
}
```

---

### Tier 2: Top-Down Memoization
* Time Complexity: `O(n * amount)`
* Space Complexity: `O(n * amount)` table + `O(amount)` stack

```java
public int coinChangeMemo(int[] coins, int amount) {
    int n = coins.length;
    int[][] dp = new int[n][amount + 1];
    for (int[] row : dp) Arrays.fill(row, -1);

    int ans = memoHelper(n - 1, amount, coins, dp);
    return ans != (int) 1e9 ? ans : -1;
}

private int memoHelper(int index, int amount, int[] coins, int[][] dp) {
    if (amount == 0) return 0;
    if (index == 0) {
        return (coins[0] <= amount && amount % coins[0] == 0) ? amount / coins[0] : (int) 1e9;
    }

    if (dp[index][amount] != -1) return dp[index][amount];

    int notPick = memoHelper(index - 1, amount, coins, dp);
    int pick = (int) 1e9;
    if (coins[index] <= amount) {
        pick = 1 + memoHelper(index, amount - coins[index], coins, dp);
    }

    return dp[index][amount] = Math.min(pick, notPick);
}
```

---

### Tier 3: Bottom-Up 2D Tabulation
* Time Complexity: `O(n * amount)`
* Space Complexity: `O(n * amount)`

```java
public int coinChangeTab(int[] coins, int amount) {
    if (amount == 0) return 0;
    int n = coins.length, INF = (int) 1e9;
    int[][] dp = new int[n][amount + 1];

    for (int a = 0; a <= amount; a++) {
        dp[0][a] = (coins[0] <= a && a % coins[0] == 0) ? a / coins[0] : INF;
    }

    for (int i = 1; i < n; i++) {
        for (int a = 1; a <= amount; a++) {
            int notPick = dp[i - 1][a];
            int pick = (coins[i] <= a) ? 1 + dp[i][a - coins[i]] : INF; // Reads from row i!
            dp[i][a] = Math.min(pick, notPick);
        }
    }

    return dp[n - 1][amount] != INF ? dp[n - 1][amount] : -1;
}
```

---

### Tier 4: Canonical 1D Space-Optimized DP (Staff / Senior Choice)
* Time Complexity: `O(n * amount)`
* Space Complexity: `O(amount)` - 1 single array!

```java
public int coinChange1D(int[] coins, int amount) {
    int max = amount + 1;
    int[] dp = new int[amount + 1];
    Arrays.fill(dp, max);
    dp[0] = 0; // 0 coins needed to make amount 0

    for (int coin : coins) {
        for (int a = coin; a <= amount; a++) {
            dp[a] = Math.min(dp[a], 1 + dp[a - coin]);
        }
    }

    return dp[amount] > amount ? -1 : dp[amount];
}
```

---

### Tier 5: Graph BFS Shortest Path (Elite Interview Flex)
* Time Complexity: `O(n * amount)`
* Space Complexity: `O(amount)`

```java
public int coinChangeBFS(int[] coins, int amount) {
    if (amount == 0) return 0;

    Queue<Integer> queue = new LinkedList<>();
    boolean[] visited = new boolean[amount + 1];

    queue.offer(0);
    visited[0] = true;
    int steps = 0;

    while (!queue.isEmpty()) {
        int size = queue.size();
        steps++;

        for (int i = 0; i < size; i++) {
            int current = queue.poll();

            for (int coin : coins) {
                long next = (long) current + coin;
                if (next == amount) return steps;
                if (next < amount && !visited[(int) next]) {
                    visited[(int) next] = true;
                    queue.offer((int) next);
                }
            }
        }
    }

    return -1;
}
```

---

## 7. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Extra Allocations | Practical Interview Verdict |
|---|---|---|---|---|
| **1. Pure Recursion** | O(coins.length^amount) | O(amount) stack | Stack frames | Exponential TLE |
| **2. Top-Down Memoization** | O(n * amount) | O(n * amount) | 1 2D array + stack | Good for sparse amount spaces |
| **3. Bottom-Up 2D Tabulation** | O(n * amount) | O(n * amount) | 1 2D array | Standard academic model |
| **4. User's 1D Solution** | O(n * amount) | O(amount) | 1 array total | Solid pass |
| **5. Canonical 1D DP** | **O(n * amount)** | **O(amount)** | **1 array total** | 💎 **Optimal Senior Answer** |
| **6. Graph BFS Shortest Path** | **O(n * amount)** | **O(amount)** | **Queue + boolean[]** | 🚀 **Interviewer "Wow" Factor** |

---

## 8. Crucial Interview Follow-Ups

### 1. Why does a Greedy Algorithm (taking the largest coin first) fail?
* Example: `coins = [1, 3, 4]`, `amount = 6`.
* **Greedy Choice:**
  Picks largest coin `4`, remaining amount is `2`. Then picks two `1`s.
  Total coins used = `4 + 1 + 1` = **3 coins**.
* **Optimal Choice:**
  Picks two `3`s: `3 + 3` = **2 coins**!
* Greedy only works for "canonical" coin systems (like US coins: 1, 5, 10, 25), but fails for arbitrary coin systems. DP or BFS is strictly required.

### 2. How to Reconstruct the Actual Coins Used?
Maintain a `parent` array:
```java
int[] parent = new int[amount + 1];
Arrays.fill(parent, -1);

for (int coin : coins) {
    for (int a = coin; a <= amount; a++) {
        if (dp[a - coin] + 1 < dp[a]) {
            dp[a] = dp[a - coin] + 1;
            parent[a] = coin; // Track which coin achieved this minimum
        }
    }
}

// Backtrack to print coins:
List<Integer> result = new ArrayList<>();
int curr = amount;
while (curr > 0) {
    result.add(parent[curr]);
    curr -= parent[curr];
}
```
