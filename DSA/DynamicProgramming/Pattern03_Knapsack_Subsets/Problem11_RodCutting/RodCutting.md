# Problem 11: Rod Cutting Problem

* **Platform / Reference:** GeeksforGeeks / Coding Ninjas (Classical DP-24)
* **Difficulty:** Medium
* **Pattern:** Knapsack / Subsets (Unbounded Knapsack Variant - Maximum Value)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given a rod of length `n` inches and an array of prices, `price[]`, where `price[i]` represents the price of a piece of rod of length `i + 1`.

Determine the **maximum value** obtainable by cutting up the rod and selling the pieces. You can cut the rod into any number of pieces of integer lengths from `1` to `n`. You can also sell pieces of the same length multiple times (unlimited supply of each cut length).

### Example 1:
```text
Input: price = [1, 5, 8, 9, 10, 17, 17, 20], n = 8
Output: 22
Explanation:
Cut the rod into two pieces of length 2 and 6:
price[1] (length 2) = 5
price[5] (length 6) = 17
Total Value = 5 + 17 = 22.
(Alternative cuts: 3 + 3 + 2 gives 8 + 8 + 5 = 21 < 22).
```

### Example 2:
```text
Input: price = [3, 5, 8, 9, 10, 17, 17, 20], n = 8
Output: 24
Explanation:
Cut the rod into 8 pieces of length 1:
8 * price[0] = 8 * 3 = 24.
```

### Example 3:
```text
Input: price = [2, 5, 7, 8], n = 4
Output: 10
Explanation:
Two pieces of length 2: price[1] + price[1] = 5 + 5 = 10.
```

### Constraints:
* `1 <= n <= 1000`
* `price.length == n`
* `1 <= price[i] <= 10^5`

---

## 2. Core Mental Model: Mapping Rod Cutting to Unbounded Knapsack

The Rod Cutting problem is mathematically **isomorphic** (identical) to the Unbounded Knapsack problem:

```text
+---------------------------------------+---------------------------------------+
| Unbounded Knapsack (DP-23)            | Rod Cutting (DP-24)                   |
+---------------------------------------+---------------------------------------+
| Total Capacity W                      | Total Rod Length n                    |
| Item Weight wt[i]                     | Piece Cut Length (i + 1)              |
| Item Value val[i]                     | Piece Price price[i]                  |
| Infinite supply of each item          | Can make unlimited cuts of length i+1 |
+---------------------------------------+---------------------------------------+
```

### The Recurrence Relation:
At index `i` (representing cut length `len = i + 1`):
1. **Not Cut at this length:** Move to smaller lengths:
   ```text
   notPick = f(i - 1, target)
   ```
2. **Cut at this length (if len <= target):** Deduct `len` from remaining rod, gain `price[i]`, and **stay at index `i`** to allow further cuts of the same length:
   ```text
   pick = price[i] + f(i, target - len)
   ```

```text
dp[i][target] = max(notPick, pick)
```

---

## 3. Deep Walkthrough of User's Solution & Analysis

The user submitted three complete tiers:
1. Pure Recursion
2. Top-Down 2D Memoization
3. 2D Bottom-Up Tabulation

### Key Strengths:
1. **Flawless Base Case:**
   ```java
   if (index == 0) {
       return (target / (index + 1)) * price[index];
   }
   ```
   At `index = 0` (cut length = `0 + 1 = 1`), the remaining rod of length `target` can be sliced into `target / 1 = target` pieces of length 1, yielding `target * price[0]`.
2. **Unbounded Reuse Invariant:**
   `pick = price[i] + dp[i][j - i - 1];` correctly stays on row `i` rather than moving to `i - 1`.
3. **Tabulation Row Initialization:**
   `dp[0][i] = (i / 1) * price[0];` accurately seeds the base row.

---

## 4. The 1D Space Optimization (Staff Choice)

Just like in Unbounded Knapsack, because the `pick` transition depends on `dp[i][j - len]` (the **current** row), we can compress the 2D matrix into a **single 1D array `dp[n + 1]`** by iterating **left-to-right (forwards)**:

```java
public int rodCutting1D(int[] price, int n) {
    int[] dp = new int[n + 1];

    for (int i = 0; i < price.length; i++) {
        int rodLen = i + 1;
        for (int j = rodLen; j <= n; j++) {
            dp[j] = Math.max(dp[j], price[i] + dp[j - rodLen]);
        }
    }

    return dp[n];
}
```

### Why No Explicit Base Row Setup is Needed:
When `i = 0` (`rodLen = 1`), the inner loop runs:
`dp[j] = Math.max(dp[j], price[0] + dp[j - 1])`
Starting from `dp[0] = 0`, this naturally computes:
* `dp[1] = price[0]`
* `dp[2] = price[0] + dp[1] = 2 * price[0]`
* `dp[j] = j * price[0]`
This completely eliminates the need for separate base row initialization loops!

---

## 5. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (User's Approach)
* **Time Complexity:** `O(2^n)` (Exponential)
* **Space Complexity:** `O(n)` call stack

```java
public int rodCuttingRec(int[] price, int n) {
    return maxValue(price.length - 1, n, price);
}

private int maxValue(int index, int target, int[] price) {
    if (target == 0) return 0;
    if (index == 0) {
        return (target / (index + 1)) * price[index];
    }

    int notPick = maxValue(index - 1, target, price);
    int pick = 0;
    int rodLen = index + 1;
    if (rodLen <= target) {
        pick = price[index] + maxValue(index, target - rodLen, price);
    }

    return Math.max(notPick, pick);
}
```

---

### Tier 2: Top-Down Memoization (User's Approach)
* **State:** `dp[index][target]`
* **Time Complexity:** `O(n^2)`
* **Space Complexity:** `O(n^2)` matrix + `O(n)` recursion stack

```java
public int rodCuttingMemo(int[] price, int n) {
    int[][] dp = new int[price.length][n + 1];
    for (int[] row : dp) Arrays.fill(row, -1);
    return maxValueMemo(price.length - 1, n, price, dp);
}

private int maxValueMemo(int index, int target, int[] price, int[][] dp) {
    if (target == 0) return 0;
    if (index == 0) {
        return (target / (index + 1)) * price[index];
    }

    if (dp[index][target] != -1) return dp[index][target];

    int notPick = maxValueMemo(index - 1, target, price, dp);
    int pick = 0;
    int rodLen = index + 1;
    if (rodLen <= target) {
        pick = price[index] + maxValueMemo(index, target - rodLen, price, dp);
    }

    return dp[index][target] = Math.max(notPick, pick);
}
```

---

### Tier 3: 2D Bottom-Up Tabulation (User's Approach)
* **State:** `dp[i][j]` = max value cutting rod of length `j` using pieces of lengths up to `i + 1`.
* **Time Complexity:** `O(n^2)`
* **Space Complexity:** `O(n^2)`

```java
public int rodCutting2D(int[] price, int n) {
    int[][] dp = new int[price.length][n + 1];

    for (int i = 0; i <= n; i++) {
        dp[0][i] = i * price[0];
    }

    for (int i = 1; i < price.length; i++) {
        int rodLen = i + 1;
        for (int j = 0; j <= n; j++) {
            int notPick = dp[i - 1][j];
            int pick = (rodLen <= j) ? price[i] + dp[i][j - rodLen] : 0;
            dp[i][j] = Math.max(notPick, pick);
        }
    }

    return dp[price.length - 1][n];
}
```

---

### Tier 4: 1D Space-Optimized DP (Globally Optimal)
* **Time Complexity:** `O(n^2)`
* **Space Complexity:** `O(n)`

```java
public int rodCutting1D(int[] price, int n) {
    int[] dp = new int[n + 1];

    for (int i = 0; i < price.length; i++) {
        int rodLen = i + 1;
        for (int j = rodLen; j <= n; j++) {
            dp[j] = Math.max(dp[j], price[i] + dp[j - rodLen]);
        }
    }

    return dp[n];
}
```

---

## 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **1. Pure Recursion** | `O(2^n)` | `O(n)` stack | Natural representation of cut decisions. | Exponential TLE for `n > 30`. | Mental model & baseline only. |
| **2. Memoization** | `O(n^2)` | `O(n^2)` + stack | Simple transition from recursion. | Memory overhead of matrix. | Acceptable. |
| **3. 2D Tabulation** | `O(n^2)` | `O(n^2)` | Explicit dependency tracking. | Extra memory allocations. | Great stepping stone. |
| **4. 1D Space-Optimized** | `O(n^2)` | `O(n)` | 6 lines of code, optimal memory, cache friendly. | Requires understanding forward loop invariant. | **Globally Optimal (Gold Standard)** |

---

## 7. Subtle Pitfalls & Edge Cases

1. **1-Based vs. 0-Based Indexing:**
   * Length `i + 1` maps to `price[i]`. Off-by-one errors here will shift all prices by one inch.
2. **`n = 0` (Rod of Length 0):**
   * Handled gracefully; capacity is 0, maximum profit is 0.
3. **Selling Without Any Cuts:**
   * If `price[n - 1]` is larger than any combination of sub-cuts, taking piece of length `n` once is optimal. Handled automatically when `i = n - 1`.
4. **All Pieces Length 1 is Optimal:**
   * If unit price `price[0]` is extraordinarily high, `n * price[0]` beats any larger pieces.

---

## 8. Interview Follow-Up Questions

### Question 1: What if each cut has a fixed cost `C` (e.g. cutting machine operating cost)?
* **Answer:** Subtract cost `C` on each cut!
  * If cutting piece of length `rodLen` and remaining rod `> 0`, profit is `price[i] - C + dp[j - rodLen]`.
  * If remaining rod is `0` (the last piece), no additional cut was made, so cost `C` is not deducted.

### Question 2: What if we want to reconstruct the exact cut lengths chosen?
* **Answer:** Maintain a `cutChoice[j]` array recording which cut length `rodLen` gave the maximum value for each sub-length `j`:
```java
while (n > 0) {
    int piece = cutChoice[n];
    cuts.add(piece);
    n -= piece;
}
```
