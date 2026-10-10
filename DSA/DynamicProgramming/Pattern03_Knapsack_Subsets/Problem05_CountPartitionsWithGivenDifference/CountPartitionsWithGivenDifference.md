# Problem 05: Count Partitions with Given Difference
*Classical DP-18 (GeeksforGeeks / Coding Ninjas / Equivalent to LeetCode 494 Target Sum)*

---

## 1. Problem Statement & Mathematical Foundation

Given an array `arr` of non-negative integers and an integer `d`, count the number of ways to partition `arr` into two subsets `S1` and `S2` such that:
1. `sum(S1) >= sum(S2)`
2. `sum(S1) - sum(S2) = d`

Since the answer may be very large, return the result modulo `1,000,000,007` (`10^9 + 7`).

### Visual Example:
```text
Input: arr = [1, 2, 3, 4], d = 2
Total Sum = 1 + 2 + 3 + 4 = 10

Possible Partitions:
  Partition A: S1 = [1, 2, 3] (sum = 6),  S2 = [4] (sum = 4)
               diff = |6 - 4| = 2  <-- Match!
  Partition B: S1 = [2, 4]    (sum = 6),  S2 = [1, 3] (sum = 4)
               diff = |6 - 4| = 2  <-- Match!

Total Valid Partitions = 2
Output: 2
```

### Constraints:
* `1 <= arr.length <= 1000`
* `0 <= arr[i] <= 1000` (**Notice: elements can be 0!**)
* `0 <= d <= 2000`

---

## 2. Core Mathematical Reduction: Converting DP-18 to DP-17

We are asked to find two subsets `S1` and `S2` such that:
```text
(1) sum(S1) - sum(S2) = d
(2) sum(S1) + sum(S2) = totalSum
```

Adding both equations:
```text
2 * sum(S1) = totalSum + d
===> sum(S1) = (totalSum + d) / 2
```

Alternatively, subtracting equation (1) from (2):
```text
2 * sum(S2) = totalSum - d
===> sum(S2) = (totalSum - d) / 2
```

### Why Target `S2 = (totalSum - d) / 2` is Superior in Code:
Both targets produce the exact same answer because choosing subset `S2` automatically defines `S1 = arr \ S2`.
However, because `sum(S2) <= sum(S1)`, `sum(S2)` is always the **smaller** of the two target sums:
```text
target = (totalSum - d) / 2 <= totalSum / 2
```
Targeting the smaller sum `S2`:
1. Reduces DP table size by up to 50%.
2. Reduces execution time and memory footprint proportionally.

---

## 3. The Two Fatal Feasibility Conditions (When Result is Strictly 0)

Before launching any DP computation, there are two mathematical boundaries that can make partitioning completely impossible:

### Condition 1: `totalSum < d` (Difference Exceeds Total Elements)
* If the total sum of all elements is 10, it is mathematically impossible to have a difference of 15.
* If `totalSum - d < 0`, immediately return `0`.

### Condition 2: `(totalSum - d) % 2 != 0` (Parity Mismatch)
* In the equation `2 * sum(S2) = totalSum - d`, the left side (`2 * sum(S2)`) is an even integer.
* Therefore, the right side (`totalSum - d`) **MUST be even**!
* If `totalSum - d` is odd, `sum(S2)` would have to be a decimal (e.g. `11 / 2 = 5.5`). Because all array elements are integers, a sum of 5.5 is impossible.
* If `(totalSum - d) % 2 != 0`, immediately return `0`.

```java
if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
int target = (totalSum - d) / 2;
```

---

## 4. The Famous Bridge: LeetCode 494 (Target Sum) Identity

In **LeetCode 494 (Target Sum)**, you are given an array of integers and asked to assign a `+` or `-` sign to each number so that their total sum equals `target`:
```text
+a1 - a2 + a3 + a4 - a5 = target
```

Group the numbers with a `+` sign into subset `S1`, and numbers with a `-` sign into subset `S2`:
```text
sum(S1) - sum(S2) = target
```

**LeetCode 494 is mathematically identical to Count Partitions with Given Difference!**
Every solution written for DP-18 solves LeetCode 494 with zero modifications.

---

## 5. The Zero (`0`) Hazard in Partitions

Suppose `arr = [0, 1, 2, 3, 4]` and `d = 2`.
`totalSum = 10`, `target = (10 - 2) / 2 = 4`.
Without the zero, we had 2 partitions:
1. `S1 = [1, 2, 3] (6), S2 = [4] (4)`
2. `S1 = [2, 4] (6),    S2 = [1, 3] (4)`

Now, where can the element `0` go?
* It can be placed in `S1`: `sum(S1) + 0 = 6, sum(S2) = 4` -> `diff = 2`.
* It can be placed in `S2`: `sum(S1) = 6, sum(S2) + 0 = 4` -> `diff = 2`.

Every zero has **2 independent choices**: go to `S1` OR go to `S2`.
Therefore, for `z` zeros, the number of valid partitions is multiplied by `2^z`:
```text
Total Partitions = (Partitions using positive elements) * 2^z
```

---

## 6. Deep Walkthrough of User's Solution

The user submitted a clean **2-row space-optimized solution** (`dp` and `curr`).

### Key Strengths:
1. **Mathematical Reduction:**
   ```java
   int K = (totalSum + d) / 2;
   ```
   Correctly recognized that the problem reduces to Subset Sum Count.
2. **Feasibility Check:**
   ```java
   if ((totalSum + d) % 2 != 0 || d > totalSum) return 0;
   ```
   Correctly filtered out impossible parity and overflow differences.
3. **Zero Initialization:**
   `dp[arr[0]] += 1` correctly initialized the first element even when `arr[0] == 0`.

### Necessary Production Adjustments:
1. **Modulo Arithmetic:**
   In online judges, counts can easily exceed `Integer.MAX_VALUE`. Applying `% 1_000_000_007` at each addition is required.
2. **Smaller Target Selection:**
   Using `(totalSum - d) / 2` instead of `(totalSum + d) / 2` cuts the DP table size significantly (e.g., if `totalSum = 100`, `d = 80`, `(100-80)/2 = 10` cells vs `(100+80)/2 = 90` cells).

---

## 7. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (`ind < 0` Base Case)
* Time Complexity: `O(2^n)`
* Space Complexity: `O(n)` call stack

```java
public int countPartitionsRec(int[] arr, int d) {
    int totalSum = 0;
    for (int num : arr) totalSum += num;

    if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
    int target = (totalSum - d) / 2;

    return recHelper(arr.length - 1, target, arr);
}

private int recHelper(int ind, int target, int[] arr) {
    if (ind < 0) return (target == 0) ? 1 : 0;

    int notPick = recHelper(ind - 1, target, arr);
    int pick = (arr[ind] <= target) ? recHelper(ind - 1, target - arr[ind], arr) : 0;

    return (notPick + pick) % 1_000_000_007;
}
```

---

### Tier 2: Top-Down Memoization
* Time Complexity: `O(n * target)`
* Space Complexity: `O(n * target)` table + `O(n)` stack

```java
public int countPartitionsMemo(int[] arr, int d) {
    int totalSum = 0;
    for (int num : arr) totalSum += num;

    if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
    int target = (totalSum - d) / 2, n = arr.length;

    int[][] memo = new int[n][target + 1];
    for (int[] row : memo) Arrays.fill(row, -1);

    return memoHelper(n - 1, target, arr, memo);
}

private int memoHelper(int ind, int target, int[] arr, int[][] memo) {
    if (ind == 0) {
        if (target == 0 && arr[0] == 0) return 2;
        if (target == 0 || arr[0] == target) return 1;
        return 0;
    }

    if (memo[ind][target] != -1) return memo[ind][target];

    int notPick = memoHelper(ind - 1, target, arr, memo);
    int pick = (arr[ind] <= target) ? memoHelper(ind - 1, target - arr[ind], arr, memo) : 0;

    return memo[ind][target] = (notPick + pick) % 1_000_000_007;
}
```

---

### Tier 3: Bottom-Up 2D Tabulation
* Time Complexity: `O(n * target)`
* Space Complexity: `O(n * target)`

```java
public int countPartitionsTab(int[] arr, int d) {
    int totalSum = 0;
    for (int num : arr) totalSum += num;

    if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
    int target = (totalSum - d) / 2, n = arr.length, MOD = 1_000_000_007;

    int[][] dp = new int[n][target + 1];

    if (arr[0] == 0) dp[0][0] = 2;
    else {
        dp[0][0] = 1;
        if (arr[0] <= target) dp[0][arr[0]] = 1;
    }

    for (int ind = 1; ind < n; ind++) {
        for (int t = 0; t <= target; t++) {
            int notPick = dp[ind - 1][t];
            int pick = (arr[ind] <= t) ? dp[ind - 1][t - arr[ind]] : 0;
            dp[ind][t] = (notPick + pick) % MOD;
        }
    }

    return dp[n - 1][target];
}
```

---

### Tier 4: Space-Optimized 2 Rows (`prev` & `curr`)
* Time Complexity: `O(n * target)`
* Space Complexity: `O(target)`
* This is the user's approach with modulo added.

```java
public int countPartitionsTwoRows(int[] arr, int d) {
    int totalSum = 0;
    for (int num : arr) totalSum += num;

    if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
    int target = (totalSum - d) / 2, MOD = 1_000_000_007;

    int[] dp = new int[target + 1];
    dp[0] = 1;
    if (arr[0] <= target) dp[arr[0]] = (dp[arr[0]] + 1) % MOD;

    for (int i = 1; i < arr.length; i++) {
        int[] curr = new int[target + 1];
        for (int t = 0; t <= target; t++) {
            int notTake = dp[t];
            int take = (arr[i] <= t) ? dp[t - arr[i]] : 0;
            curr[t] = (take + notTake) % MOD;
        }
        dp = curr;
    }

    return dp[target];
}
```

---

### Tier 5: Single 1D Array Backwards Traversal (Staff / Senior Flex)
* Time Complexity: `O(n * target)`
* Space Complexity: `O(target)` with **only 1 array**!

```java
public int countPartitions1D(int[] arr, int d) {
    int totalSum = 0;
    for (int num : arr) totalSum += num;

    if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
    int target = (totalSum - d) / 2, MOD = 1_000_000_007;

    int[] dp = new int[target + 1];
    dp[0] = 1;

    for (int num : arr) {
        for (int t = target; t >= num; t--) {
            dp[t] = (dp[t] + dp[t - num]) % MOD;
        }
    }

    return dp[target];
}
```

---

### Tier 6: Mathematical Zero-Factoring
* Run DP on positive numbers, multiply result by `2^z % MOD`.

```java
public int countPartitionsZeroFactoring(int[] arr, int d) {
    int totalSum = 0, zeroCount = 0, MOD = 1_000_000_007;
    List<Integer> positives = new ArrayList<>();

    for (int num : arr) {
        totalSum += num;
        if (num == 0) zeroCount++;
        else positives.add(num);
    }

    if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
    int target = (totalSum - d) / 2;

    int[] dp = new int[target + 1];
    dp[0] = 1;

    for (int num : positives) {
        for (int t = target; t >= num; t--) {
            dp[t] = (dp[t] + dp[t - num]) % MOD;
        }
    }

    long ways = dp[target];
    long factor = 1, base = 2;
    int p = zeroCount;
    while (p > 0) {
        if ((p & 1) == 1) factor = (factor * base) % MOD;
        base = (base * base) % MOD;
        p >>= 1;
    }

    return (int) ((ways * factor) % MOD);
}
```

---

## 8. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Extra Allocations | Zero Hazard Handling | Practical Interview Verdict |
|---|---|---|---|---|---|
| **1. Pure Recursion** | O(2^n) | O(n) | Stack frames | Clean with `ind < 0` | Baseline mental model only |
| **2. Top-Down Memoization** | O(n * target) | O(n * target) | 1 2D array + stack | Requires base case checks | Good for sparse target spaces |
| **3. Bottom-Up 2D Tabulation** | O(n * target) | O(n * target) | 1 2D array | Explicit row 0 base cases | Standard textbook answer |
| **4. Space-Optimized (2 Rows)** | O(n * target) | O(target) | 1 array per item | Handled via `t = 0` loop | User's solution (Solid pass) |
| **5. Space-Optimized (1D Backwards)** | **O(n * target)** | **O(target)** | **1 array total** | **Naturally doubles when num=0** | 💎 **Optimal Senior Choice** |
| **6. Zero-Factoring** | **O(n * target + log z)** | **O(target)** | **1 array total** | **Completely decoupled** | 🚀 **Interviewer Favorite** |

---

## 9. Subtle Pitfalls & Edge Cases

1. **Parity Check Missing:**
   If `totalSum - d` is odd, forgetting to return 0 causes integer division truncations (e.g. `7 / 2 = 3`), which searches for a non-existent subset and yields false positive answers!
2. **Difference Greater Than Total Sum:**
   If `d > totalSum`, `(totalSum - d) < 0`. Forgetting this condition will either create a negative array size (`new int[target + 1]`) throwing `NegativeArraySizeException` or produce undefined behavior.
3. **Array with Only Zeros:**
   `arr = [0, 0]`, `d = 0`:
   `totalSum = 0`, `target = 0`.
   Both zeros can independently be placed in either `S1` or `S2`. Total ways = `2^2 = 4` (`{} vs {}`, `{0a} vs {}`, `{} vs {0a}`, `{0a, 0b} vs {}`).
