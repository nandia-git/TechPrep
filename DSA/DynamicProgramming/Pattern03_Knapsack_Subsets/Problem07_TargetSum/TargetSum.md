# Problem 07: Target Sum

* **LeetCode Number:** 494
* **LeetCode Link:** [Target Sum - LeetCode](https://leetcode.com/problems/target-sum/)
* **Difficulty:** Medium
* **Pattern:** Knapsack / Subsets (0/1 Knapsack Variant - Count Subsets with Given Difference)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

You are given an integer array `nums` and an integer `target`.

You want to build an expression out of `nums` by adding one of the symbols `'+'` and `'-'` before each integer in `nums` and then concatenating all the integers.

* For example, if `nums = [2, 1]`, you can add a `'+'` before `2` and a `'-'` before `1` and concatenate them to build the expression `"+2-1 = 1"`.

Return the number of different expressions that you can build, which evaluates to `target`.

### Example 1:
```text
Input: nums = [1, 1, 1, 1, 1], target = 3
Output: 5
Explanation: There are 5 ways to assign symbols to make the sum of nums be 3:
-1 + 1 + 1 + 1 + 1 = 3
+1 - 1 + 1 + 1 + 1 = 3
+1 + 1 - 1 + 1 + 1 = 3
+1 + 1 + 1 - 1 + 1 = 3
+1 + 1 + 1 + 1 - 1 = 3
```

### Example 2:
```text
Input: nums = [1], target = 1
Output: 1
Explanation: +1 = 1
```

### Example 3 (Negative Target):
```text
Input: nums = [1], target = -1
Output: 1
Explanation: -1 = -1
```

### Constraints:
* `1 <= nums.length <= 20`
* `0 <= nums[i] <= 1000` (**Notice: elements can be 0!**)
* `0 <= sum(nums[i]) <= 1000`
* `-1000 <= target <= 1000`

---

## 2. Core Mental Model: Mathematical Reduction to 0/1 Subset Sum

At first glance, this problem appears to be a search tree with two choices (`+` or `-`) for every element, suggesting an exponential `O(2^n)` decision space. However, simple algebraic manipulation transforms it directly into the classical **0/1 Knapsack / Subset Sum Count** problem.

### The Algebraic Derivation:
Every element in `nums` is assigned either a positive sign `'+'` or a negative sign `'-'`.

Let:
* `P` be the subset of elements assigned a `'+'` sign.
* `N` be the subset of elements assigned a `'-'` sign.

Then the expression can be written as:
```text
sum(P) - sum(N) = target                   ... (Equation 1)
```

We also know that all elements belong to either `P` or `N`:
```text
sum(P) + sum(N) = totalSum                 ... (Equation 2)
```

Adding Equation 1 and Equation 2:
```text
(sum(P) - sum(N)) + (sum(P) + sum(N)) = target + totalSum
2 * sum(P) = totalSum + target
sum(P) = (totalSum + target) / 2
```

Alternatively, subtracting Equation 1 from Equation 2:
```text
(sum(P) + sum(N)) - (sum(P) - sum(N)) = totalSum - target
2 * sum(N) = totalSum - target
sum(N) = (totalSum - target) / 2
```

### Key Insight:
Finding the number of ways to assign `+` and `-` signs to reach `target` is **strictly equivalent** to finding the number of subsets `P` in `nums` whose sum equals:
```text
requiredSum = (totalSum + target) / 2
```
Every valid subset `P` uniquely determines the negative subset `N = nums \ P`. Therefore, this is the exact same problem as **Count Subsets with Sum K (DP-17 / DP-18)**!

---

## 3. The Two Feasibility Boundary Conditions

Before allocating arrays or starting DP iterations, two strict mathematical checks must be evaluated:

### 1. Range Boundary: `Math.abs(target) > totalSum`
* The maximum possible sum achievable is `+totalSum` (assigning `+` to all elements).
* The minimum possible sum achievable is `-totalSum` (assigning `-` to all elements).
* If `target > totalSum` or `target < -totalSum` (i.e. `Math.abs(target) > totalSum`), it is impossible to reach `target`.
* Immediate return: `0`.

### 2. Parity Invariant: `(totalSum + target) % 2 != 0`
* From `2 * sum(P) = totalSum + target`, the left side is an even integer because `sum(P)` is a sum of integers.
* Therefore, `totalSum + target` **must be an even integer**.
* If `(totalSum + target)` is odd, `sum(P)` would be a fraction (e.g., `5.5`), which is impossible since all `nums[i]` are integers.
* Immediate return: `0`.

### Safety of Parity in Java:
Because we already ensured `Math.abs(target) <= totalSum`, `totalSum + target >= 0` is guaranteed. Thus, `(totalSum + target) % 2` will never yield a negative remainder in Java.

```java
if (Math.abs(target) > totalSum || (totalSum + target) % 2 != 0) {
    return 0;
}
int requiredSum = (totalSum + target) / 2;
```

---

## 4. The Zero (`0`) Hazard in Subsets

A classic trap in subset sum problems is elements with value `0`.

### Why `0` Requires Special Care:
If `nums = [0, 0, 1]` and `requiredSum = 1`:
* Without the zeros, subset `[1]` has sum 1 (1 way).
* With one zero: `[1]` (sum 1) and `[0, 1]` (sum 1) -> 2 ways (`1 * 2^1`).
* With two zeros: `[1]`, `[0a, 1]`, `[0b, 1]`, `[0a, 0b, 1]` -> 4 ways (`1 * 2^2`).

In general, each zero doubles the number of valid subsets because it can either be included (adding 0 to the sum) or excluded (adding 0 to the sum).

### How the User's Solution Elegant Handles Zeros:
The user initialized the DP table with:
```java
dp[0]++;
if (nums[0] <= requiredSum) dp[nums[0]]++;
```

Let us trace this:
* **Case A: `nums[0] == 0`**
  1. `dp[0]++` sets `dp[0] = 1`.
  2. `nums[0] <= requiredSum` (i.e. `0 <= requiredSum`) is true.
  3. `dp[nums[0]]++` (which is `dp[0]++`) increments `dp[0]` again, making `dp[0] = 2`!
  4. Correct! A single element `0` gives two ways to form sum `0`: include `+0` or `-0`.
* **Case B: `nums[0] != 0`**
  1. `dp[0]++` sets `dp[0] = 1` (1 way to form sum 0: empty set).
  2. If `nums[0] <= requiredSum`, `dp[nums[0]]++` sets `dp[nums[0]] = 1`.
  3. All other values remain `0`.

This two-line initialization unifies non-zero and zero handling without cumbersome nested `if-else` branches.

---

## 5. Deep Walkthrough of User's Solution

The user submitted three implementations:
1. Memoized recursion on `(index, target)`
2. 2D Tabulation DP
3. 1D Space-Optimized Tabulation DP

### The 1D Space-Optimized Algorithm:

```java
public int findTargetSumWays(int[] nums, int target) {
    int sum = 0;
    for (int num : nums) sum += num;

    if (Math.abs(target) > sum || (sum + target) % 2 != 0) {
        return 0;
    }

    int requiredSum = (sum + target) / 2;
    int[] dp = new int[requiredSum + 1];
    
    // Base Case initialization:
    dp[0]++;
    if (nums[0] <= requiredSum) dp[nums[0]]++;

    // Transitions:
    for (int i = 1; i < nums.length; i++) {
        for (int j = requiredSum; j >= 0; j--) {
            int notPick = dp[j];
            int pick = 0;
            if (nums[i] <= j) pick = dp[j - nums[i]];
            dp[j] = pick + notPick;
        }
    }

    return dp[requiredSum];
}
```

### Invariant Mechanics:
1. **State Definition:** `dp[j]` represents the number of ways to form a subset sum of `j` using elements up to the current index.
2. **Reverse Traversal (`j = requiredSum` down to `0`):**
   * When computing `dp[j] = dp[j] + dp[j - nums[i]]`, the value `dp[j - nums[i]]` must represent the previous row `i - 1`.
   * Traversing right-to-left ensures that `dp[j - nums[i]]` has not yet been updated by the current element `nums[i]`, preserving the 0/1 knapsack invariant (each element used at most once).
3. **Loop Termination:**
   * The inner loop runs down to `0` (inclusive). Running down to `0` ensures that when `nums[i] == 0`, `dp[j]` is updated as `dp[j] = dp[j] + dp[j - 0] = 2 * dp[j]`, correctly doubling the ways for all sums!

---

## 6. Multi-Tier Solution Architectures

### Tier 1: Direct Recursion (Branching +/- Signs)
* **Concept:** Direct simulation of expression generation. At each index, branch into `+nums[index]` and `-nums[index]`.
* **Recurrence:** `count(i, currentSum) = count(i + 1, currentSum + nums[i]) + count(i + 1, currentSum - nums[i])`
* **Time Complexity:** `O(2^n)`
* **Space Complexity:** `O(n)` recursion stack

```java
public int findTargetSumWaysBruteForce(int[] nums, int target) {
    return bruteForce(nums, 0, 0, target);
}

private int bruteForce(int[] nums, int index, int currentSum, int target) {
    if (index == nums.length) {
        return (currentSum == target) ? 1 : 0;
    }
    int add = bruteForce(nums, index + 1, currentSum + nums[index], target);
    int subtract = bruteForce(nums, index + 1, currentSum - nums[index], target);
    return add + subtract;
}
```

---

### Tier 2: Top-Down Memoization on Subset Sum (User's Approach)
* **Concept:** Reduce to `requiredSum = (totalSum + target) / 2` and memoize `dp[index][currTarget]`.
* **Time Complexity:** `O(n * requiredSum)`
* **Space Complexity:** `O(n * requiredSum)` DP table + `O(n)` recursion stack

```java
public int findTargetSumWaysMemo(int[] nums, int target) {
    int sum = 0;
    for (int num : nums) sum += num;

    if (Math.abs(target) > sum || (sum + target) % 2 != 0) return 0;
    int requiredSum = (sum + target) / 2;

    int[][] dp = new int[nums.length][requiredSum + 1];
    for (int[] row : dp) Arrays.fill(row, -1);

    return memoHelper(nums.length - 1, requiredSum, nums, dp);
}

private int memoHelper(int index, int target, int[] nums, int[][] dp) {
    if (index == 0) {
        if (target == 0 && nums[0] == 0) return 2;
        if (target == 0 || nums[0] == target) return 1;
        return 0;
    }
    if (dp[index][target] != -1) return dp[index][target];

    int notPick = memoHelper(index - 1, target, nums, dp);
    int pick = 0;
    if (nums[index] <= target) {
        pick = memoHelper(index - 1, target - nums[index], nums, dp);
    }
    return dp[index][target] = notPick + pick;
}
```

---

### Tier 3: 2D Tabulation DP (User's Approach)
* **Concept:** Iterative bottom-up table filling from index 0 to `n - 1`.
* **Time Complexity:** `O(n * requiredSum)`
* **Space Complexity:** `O(n * requiredSum)`

```java
public int findTargetSumWays2D(int[] nums, int target) {
    int sum = 0;
    for (int num : nums) sum += num;

    if (Math.abs(target) > sum || (sum + target) % 2 != 0) return 0;
    int requiredSum = (sum + target) / 2;

    int[][] dp = new int[nums.length][requiredSum + 1];
    dp[0][0]++;
    if (nums[0] <= requiredSum) dp[0][nums[0]]++;

    for (int i = 1; i < nums.length; i++) {
        for (int j = 0; j <= requiredSum; j++) {
            int notPick = dp[i - 1][j];
            int pick = (nums[i] <= j) ? dp[i - 1][j - nums[i]] : 0;
            dp[i][j] = notPick + pick;
        }
    }
    return dp[nums.length - 1][requiredSum];
}
```

---

### Tier 4: 1D Space-Optimized DP (User's Final & Globally Optimal Solution)
* **Concept:** Compress the 2D table into a single 1D array of size `requiredSum + 1` by updating from right to left.
* **Symmetry Optimization:** Since finding subsets summing to `S1` is symmetric to finding subsets summing to `S2`, we can set:
  ```text
  requiredSum = (totalSum - Math.abs(target)) / 2
  ```
  This guarantees that `requiredSum <= totalSum / 2`, bounding the DP array to at most `500` elements even when `target` is large.
* **Time Complexity:** `O(n * requiredSum)`
* **Space Complexity:** `O(requiredSum)`

```java
public int findTargetSumWaysOptimal(int[] nums, int target) {
    int sum = 0;
    for (int num : nums) sum += num;

    if (Math.abs(target) > sum || (sum + target) % 2 != 0) return 0;

    // Use smaller target to minimize array size:
    int requiredSum = (sum - Math.abs(target)) / 2;
    int[] dp = new int[requiredSum + 1];
    dp[0] = 1;

    for (int num : nums) {
        for (int j = requiredSum; j >= num; j--) {
            dp[j] += dp[j - num];
        }
    }

    return dp[requiredSum];
}
```

> **Note on `dp[0] = 1` vs `dp[0]++`:**
> When iterating from `nums[0]` directly inside the main loop (starting from an empty set with `dp[0] = 1`), even zeros are seamlessly handled without explicit base cases!
> For `num = 0`, the inner loop runs down to `j = 0`: `dp[0] += dp[0]` which correctly doubles `dp[0]`.

---

## 7. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **1. Direct Recursion (+/-)** | `O(2^n)` | `O(n)` stack | Intuitive simulation of problem statement. | Exponential TLE for `n > 25`. | Good starting point to explain subproblems. |
| **2. Memoization with Offset** | `O(n * sum)` | `O(n * sum)` | Caches `(index, currentSum)` directly. | Requires 2D offset mapping for negative sums. | Overcomplicated compared to mathematical reduction. |
| **3. Memoized Subset Sum** | `O(n * S)` | `O(n * S)` + `O(n)` stack | Elegant reduction to standard Knapsack. | Auxiliary recursion stack overhead. | Acceptable in interviews. |
| **4. 2D DP Tabulation** | `O(n * S)` | `O(n * S)` | Clean iterative table, no recursion limit. | Matrix allocation `O(n * S)`. | Great stepping stone to 1D optimization. |
| **5. 1D Space-Optimized DP** | `O(n * S)` | `O(S)` | Optimal `O(S)` space, cache-friendly, simple code. | Must iterate backwards to prevent reuse. | **Globally Optimal (Gold Standard)** |

*Here `n = nums.length <= 20`, `S = requiredSum <= 1000`.*

---

## 8. Subtle Pitfalls & Edge Cases

1. **All Zeros in Array (`nums = [0, 0, 0], target = 0`):**
   * Expected ways: `2^3 = 8`.
   * Every zero can be prefixed with either `+` or `-` without changing the total sum.
   * Algorithms that terminate early when `target == 0` will fail on this case!
2. **Negative Target (`target < 0`):**
   * `target` can be negative (e.g., `nums = [1], target = -1`).
   * The equation `sum(P) = (totalSum + target) / 2` still works because `totalSum >= |target|` implies `totalSum + target >= 0`.
   * By symmetry, achieving `-target` is identical to achieving `+target` (just invert all signs in the expression).
3. **Difference Exceeds Total Sum (`|target| > totalSum`):**
   * Handled by `if (Math.abs(target) > sum) return 0;`.
4. **Parity Mismatch (`(totalSum + target) % 2 != 0`):**
   * Example: `nums = [1, 2], target = 2`. `sum = 3`. `sum + target = 5` (odd). Impossible. Handled by modulo check.
5. **Inner Loop Direction:**
   * In 1D DP, iterating left-to-right (`j = 0 to requiredSum`) simulates **unbounded knapsack** (using the same element multiple times).
   * Iterating right-to-left (`j = requiredSum down to 0`) enforces the **0/1 knapsack constraint** (each element used once).

---

## 9. Interview Follow-Up Questions

### Question 1: What if `nums[i]` can contain negative numbers?
* **Answer:** If elements themselves can be negative, the reduction to standard non-negative subset sum fails because dynamic programming on subset sums assumes monotonic partial sums (`sum >= 0`).
* In that scenario, we can:
  1. Take absolute values: Since every number receives either `+` or `-`, `+(-x)` is `-x` and `-(-x)` is `+x`. Thus, assigning signs to `[-2, 3]` is equivalent to assigning signs to `[2, 3]`.
  2. Simply replace every `nums[i]` with `Math.abs(nums[i])` and run the exact same 1D DP!

### Question 2: What if we need to print all valid expressions instead of just counting them?
* **Answer:**
  * If counts are sufficient, DP in `O(n * S)` is optimal.
  * To print all expressions, backtracking with pruning is required:
  * At each step, if remaining maximum achievable sum cannot reach target, prune the branch.
  * Since printing has time complexity proportional to the number of valid expressions (up to `2^n`), backtracking with pruning is optimal.

### Question 3: Can we optimize further when `n` is large (e.g., `n = 40`) and `sum` is very large?
* **Answer:** When `sum` is large (e.g. `10^9`) so pseudo-polynomial DP is too slow, but `n <= 40`, use **Meet in the Middle**:
  1. Split `nums` into two halves of size `n/2 <= 20`.
  2. Generate all `2^20` possible evaluation sums for both halves.
  3. Sort the second half and for each sum `s1` in the first half, use binary search to count matches with `target - s1`.
  4. Time: `O(2^(n/2) * (n/2))`, Space: `O(2^(n/2))`.
