# Problem 02: Partition Equal Subset Sum (LeetCode 416 - Medium)
*Also known as: DP-15 (TakeUForward / Striver DP Series)*

---

## 1. Problem Statement & Mathematical Reduction

Given an integer array `nums`, return `true` if you can partition the array into two non-empty subsets such that the sum of the elements in both subsets is equal, or `false` otherwise.

### Visual Representation:
```text
Input: nums = [1, 5, 11, 5]
Total Sum = 1 + 5 + 11 + 5 = 22 (EVEN)
Target for each partition = 22 / 2 = 11

Subset 1: [1, 5, 5]  --> Sum = 11
Subset 2: [11]        --> Sum = 11
Output: true (Equal partition found)
```

---

### The Mathematical Reduction to 0/1 Knapsack (Subset Sum)
Let `totalSum` be the sum of all elements in `nums`.

1. **Parity Check (Odd Sum Invariant):**
   - If we divide `nums` into two subsets `S1` and `S2` such that `sum(S1) == sum(S2)`:
     `totalSum = sum(S1) + sum(S2) = 2 * sum(S1)`
   - Therefore, `totalSum` **MUST be an EVEN number**.
   - If `totalSum % 2 != 0`, it is mathematically impossible to divide it into two equal integers. Return `false` immediately!

2. **Equivalence to Subset Sum:**
   - If `totalSum` is even, our target for each subset is:
     `target = totalSum / 2`
   - If we can find **ANY** subset `S1` that sums to `target`, the remaining elements `S2` will automatically sum to:
     `totalSum - target = totalSum - (totalSum / 2) = totalSum / 2 = target`
   - Therefore, **Partition Equal Subset Sum reduces 100% to Subset Sum Equal to Target**!

3. **Maximum Element Pruning:**
   - If any single element `nums[i] > totalSum / 2`, it can never be placed into either partition without exceeding the target. Return `false` immediately!

### Constraints:
* `1 <= nums.length <= 200`
* `1 <= nums[i] <= 100`
* `totalSum <= 20,000`, `target <= 10,000`

---

## 2. Core Mental Model: 0/1 Knapsack Decision Tree

At every index `ind` from `n - 1` down to `0`, we have two mutually exclusive choices for element `nums[ind]`:

```text
                             f(ind, target)
                               /        \
                             /            \
          Choice 1: NOT PICK                Choice 2: PICK
                   /                                \
                  v                                  v
         f(ind - 1, target)             f(ind - 1, target - nums[ind])
                                        (Valid only if nums[ind] <= target)
```

### Recurrence Relation:
```text
f(ind, target) = f(ind - 1, target) || f(ind - 1, target - nums[ind])
```

### Base Cases:
1. `target == 0`: Found a valid subset whose sum equals `totalSum / 2`. Return `true`.
2. `ind == 0`: Only the first element `nums[0]` is available. Return `nums[0] == target`.
3. `nums[ind] > target`: We cannot pick `nums[ind]`; only explore the `notPick` branch.

---

## 3. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (Brute Force)
* Time Complexity: `O(2^n)`
* Space Complexity: `O(n)` call stack
* Explores all `2^n` subsets. Fails with Time Limit Exceeded (TLE) for `n > 25`.

```java
public boolean canPartitionRec(int[] nums) {
    int total = 0;
    for (int x : nums) total += x;
    if (total % 2 != 0) return false;

    return solveRec(nums.length - 1, total / 2, nums);
}

private boolean solveRec(int ind, int target, int[] nums) {
    if (target == 0) return true;
    if (ind == 0) return nums[0] == target;

    boolean notPick = solveRec(ind - 1, target, nums);
    boolean pick = (nums[ind] <= target) ? solveRec(ind - 1, target - nums[ind], nums) : false;
    return notPick || pick;
}
```

---

### Tier 2: Top-Down Memoization
* Time Complexity: `O(n * target)` where `target = totalSum / 2`
* Space Complexity: `O(n * target)` memo table + `O(n)` recursion stack
* State table `dp[n][target + 1]`: `0 = uncomputed`, `1 = true`, `2 = false`.

```java
public boolean canPartitionMemo(int[] nums) {
    int total = 0, maxVal = 0;
    for (int x : nums) {
        total += x;
        maxVal = Math.max(maxVal, x);
    }
    if (total % 2 != 0 || maxVal > total / 2) return false;

    int target = total / 2;
    int[][] dp = new int[nums.length][target + 1];
    return solveMemo(nums.length - 1, target, nums, dp);
}

private boolean solveMemo(int ind, int target, int[] nums, int[][] dp) {
    if (target == 0) return true;
    if (ind == 0) return nums[0] == target;
    if (dp[ind][target] != 0) return dp[ind][target] == 1;

    boolean notPick = solveMemo(ind - 1, target, nums, dp);
    boolean pick = (nums[ind] <= target) ? solveMemo(ind - 1, target - nums[ind], nums, dp) : false;

    boolean result = notPick || pick;
    dp[ind][target] = result ? 1 : 2;
    return result;
}
```

---

### Tier 3: Bottom-Up 2D Tabulation
* Time Complexity: `O(n * target)`
* Space Complexity: `O(n * target)`
* Iteratively builds matrix from row `0` to row `n - 1`.

```java
public boolean canPartitionTab(int[] nums) {
    int total = 0, maxVal = 0;
    for (int x : nums) {
        total += x;
        maxVal = Math.max(maxVal, x);
    }
    if (total % 2 != 0 || maxVal > total / 2) return false;

    int target = total / 2, n = nums.length;
    boolean[][] dp = new boolean[n][target + 1];

    for (int i = 0; i < n; i++) dp[i][0] = true;
    if (nums[0] <= target) dp[0][nums[0]] = true;

    for (int ind = 1; ind < n; ind++) {
        for (int t = 1; t <= target; t++) {
            boolean notPick = dp[ind - 1][t];
            boolean pick = (nums[ind] <= t) ? dp[ind - 1][t - nums[ind]] : false;
            dp[ind][t] = notPick || pick;
        }
    }
    return dp[n - 1][target];
}
```

---

### Tier 4: Space-Optimized 2 Rows (`prev` & `curr`)
* Time Complexity: `O(n * target)`
* Space Complexity: `O(target)` using two 1D boolean arrays of size `target + 1`.

```java
public boolean canPartitionTwoRows(int[] nums) {
    int total = 0, maxVal = 0;
    for (int x : nums) {
        total += x;
        maxVal = Math.max(maxVal, x);
    }
    if (total % 2 != 0 || maxVal > total / 2) return false;

    int target = total / 2, n = nums.length;
    boolean[] prev = new boolean[target + 1];
    prev[0] = true;
    if (nums[0] <= target) prev[nums[0]] = true;

    for (int i = 1; i < n; i++) {
        boolean[] curr = new boolean[target + 1];
        curr[0] = true;
        for (int t = 1; t <= target; t++) {
            boolean notPick = prev[t];
            boolean pick = (nums[i] <= t) ? prev[t - nums[i]] : false;
            curr[t] = notPick || pick;
        }
        prev = curr;
    }
    return prev[target];
}
```

---

### Tier 5: Senior / Staff Flex: Single 1D Array Backwards Traversal
* **Core Invariant:** By iterating `t` from `target` **DOWN** to `num`, `dp[t - num]` represents the value from the **previous items** because it sits to the left and has not yet been touched in the current pass!
* **Zero Row Copying:** Eliminates `curr` array completely.
* **Early Exit Shortcut:** If `dp[target]` becomes `true` mid-way, terminate immediately!

```java
public boolean canPartitionSingleArray(int[] nums) {
    int total = 0, maxVal = 0;
    for (int x : nums) {
        total += x;
        maxVal = Math.max(maxVal, x);
    }
    if (total % 2 != 0 || maxVal > total / 2) return false;

    int target = total / 2;
    boolean[] dp = new boolean[target + 1];
    dp[0] = true; // Base case: sum 0 achievable via empty subset

    for (int num : nums) {
        // Traverse backwards so dp[t - num] represents previous row!
        for (int t = target; t >= num; t--) {
            if (dp[t - num]) {
                dp[t] = true;
            }
        }
        // Early exit if target already achieved!
        if (dp[target]) return true;
    }

    return dp[target];
}
```

---

### Tier 6: Ultra-Fast Bitwise DP via `BigInteger` (Hardware Parallelism)
* Since the entire DP table is a boolean sequence (`dp[t] in {true, false}`), we represent the entire table as a **single binary bitmask**.
* Adding `num` to all existing achievable sums is a simple **Left Bit-Shift (`bit << num`)**.
* Combining with non-pick is a single **Bitwise OR (`bit | (bit << num)`)**.
* **Zero Inner Loops:** Evaluates 64 target transitions in parallel per machine cycle!

```java
import java.math.BigInteger;

public boolean canPartitionBigInteger(int[] nums) {
    int total = 0, maxVal = 0;
    for (int x : nums) {
        total += x;
        maxVal = Math.max(maxVal, x);
    }
    if (total % 2 != 0 || maxVal > total / 2) return false;

    int target = total / 2;
    // Bit 0 is ON (sum 0 is achievable)
    BigInteger bit = BigInteger.ONE;

    for (int num : nums) {
        // bit = bit | (bit << num)
        bit = bit.or(bit.shiftLeft(num));

        // Early exit: check if bit target is ON
        if (bit.testBit(target)) return true;
    }

    return bit.testBit(target);
}
```

---

## 4. Subtle Pitfalls & Boundary Conditions

1. **The Parity Trap:**
   - Never run the DP loop without checking `totalSum % 2 != 0` first!
   - If `totalSum` is odd, `totalSum / 2` truncates in integer division (e.g. `11 / 2 = 5`), which causes false positives!
2. **Single Element Exceeds Target:**
   - If `max(nums) > totalSum / 2`, no valid partition is possible. Checking this up front avoids allocating DP memory.
3. **Single Element Arrays:**
   - An array with only 1 element (e.g. `nums = [2]`) cannot be partitioned into two non-empty subsets.
   - `totalSum = 2`, `target = 1`. Since `2 > 1`, it correctly returns `false`.

---

## 5. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Auxiliary Memory | Array Allocations | Practical Interview Verdict |
|---|---|---|---|---|---|
| **1. Pure Recursion** | O(2^n) | O(n) | O(n) stack | 0 | Baseline mental model only |
| **2. Top-Down Memoization** | O(n * target) | O(n * target) | ~200 KB + stack | 1 2D array | Good for sparse state spaces |
| **3. Bottom-Up 2D Tabulation** | O(n * target) | O(n * target) | ~200 KB | 1 2D array | Standard bottom-up answer |
| **4. Space-Optimized (2 Rows)** | O(n * target) | O(target) | ~10 KB | 1 per item | User's solution (Standard pass) |
| **5. Space-Optimized (1D Backwards)** | **O(n * target)** | **O(target)** | **~10 KB** | **1 array total** | 💎 **Optimal Senior Interview Answer** |
| **6. Bitwise DP (`BigInteger`)** | **O(n * target / 64)** | **O(target / 64)** | **~1.2 KB** | **1 BigInteger** | 🚀 **Competitive Programming Gold** |

---

## 6. High-Yield Interview Follow-Up Questions

### Follow-Up 1: Partition Array Into Two Arrays to Minimize Sum Difference (LeetCode 2035)
* **Question:** What if the array cannot be partitioned equally, and we want to find the partition that minimizes `abs(sum(S1) - sum(S2))`?
* **Approach:**
  - Run the 1D DP or BitSet up to `totalSum / 2`.
  - Scan `t` backwards from `totalSum / 2` down to `0`.
  - The very first `t` where `dp[t] == true` gives the subset sum closest to half!
  - Minimum difference = `totalSum - 2 * t`.

### Follow-Up 2: Partition to K Equal Sum Subsets (LeetCode 698 - Medium/Hard)
* **Question:** Can we partition the array into `K` equal subsets instead of 2?
* **Why 0/1 Knapsack fails for arbitrary K:**
  - For `K = 2`, knowing `sum(S1) == target` automatically guarantees `sum(S2) == target`.
  - For `K > 2`, having one subset sum to `target` does NOT guarantee the remaining elements can be partitioned into `K - 1` subsets!
  - This requires **Backtracking with Bitmask DP** (`dp[mask]` storing current bucket sum), running in `O(K * 2^n)`.
