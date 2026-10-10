# Problem 03: Partition a Set Into Two Subsets With Minimum Absolute Difference
*Classical DP-16 (GeeksforGeeks / Coding Ninjas / Striver DP Series)*

---

## 1. Problem Statement & Mathematical Foundation

Given an array `arr` of `n` positive integers, partition it into two subsets `S1` and `S2` (of any size, non-empty or empty) such that the absolute difference between their sums:
```text
diff = |sum(S1) - sum(S2)|
```
is minimized. Return the minimum possible absolute difference.

### Visual Example:
```text
Input: arr = [1, 6, 11, 5]
Total Sum = 1 + 6 + 11 + 5 = 23
Half-Sum (Target) = 23 / 2 = 11

Possible Partitions:
  Partition A: S1 = [1, 5, 5]? (Elements available: 1, 6, 11, 5)
  Subset 1: [1, 6, 5]  --> sum = 12
  Subset 2: [11]        --> sum = 11
  Difference = |12 - 11| = 1 (Global Minimum!)
Output: 1
```

### Constraints:
* `1 <= n <= 100`
* `1 <= arr[i] <= 100`
* `totalSum <= 10,000`

---

## 2. Core Mathematical Reduction to Subset Sum

Let `totalSum` be the sum of all elements in `arr`.
If subset `S1` has sum `s1`, then subset `S2` automatically has sum:
```text
s2 = totalSum - s1
```
The absolute difference between the two subsets is:
```text
diff = |s2 - s1|
     = |(totalSum - s1) - s1|
     = |totalSum - 2 * s1|
```

### The Optimization Goal:
To minimize `|totalSum - 2 * s1|`, we want:
```text
2 * s1 ≈ totalSum   ===>   s1 ≈ totalSum / 2
```

We only need to search for subset sums `s1` in the range `[0, totalSum / 2]`:
1. Run **Subset Sum DP** up to `target = totalSum / 2`.
2. This identifies every achievable subset sum `s1 <= totalSum / 2`.
3. Scan `s1` backwards from `totalSum / 2` down to `0`.
4. The **very first `s1`** that is achievable (`true`) is the closest to `totalSum / 2`, and guarantees the **minimum absolute difference**:
   `minDiff = totalSum - 2 * s1`

---

## 3. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (Brute Force)
* Explores all subsets up to `target = totalSum / 2`.
* Time Complexity: `O(2^n)`
* Space Complexity: `O(n)` call stack

```java
public int minDifferenceRec(int[] arr) {
    int totalSum = 0;
    for (int x : arr) totalSum += x;
    int target = totalSum / 2;

    for (int s1 = target; s1 >= 0; s1--) {
        if (subsetSum(arr.length - 1, s1, arr)) {
            return totalSum - 2 * s1;
        }
    }
    return totalSum;
}

private boolean subsetSum(int ind, int target, int[] arr) {
    if (target == 0) return true;
    if (ind == 0) return arr[0] == target;

    boolean notPick = subsetSum(ind - 1, target, arr);
    boolean pick = (arr[ind] <= target) ? subsetSum(ind - 1, target - arr[ind], arr) : false;
    return notPick || pick;
}
```

---

### Tier 2: Top-Down Memoization
* Time Complexity: `O(n * totalSum)`
* Space Complexity: `O(n * totalSum)` table + `O(n)` stack

```java
public int minDifferenceMemo(int[] arr) {
    int totalSum = 0;
    for (int x : arr) totalSum += x;
    int target = totalSum / 2, n = arr.length;

    int[][] dp = new int[n][target + 1];
    for (int s1 = 0; s1 <= target; s1++) {
        subsetSumMemo(n - 1, s1, arr, dp);
    }

    for (int s1 = target; s1 >= 0; s1--) {
        if (dp[n - 1][s1] == 1) {
            return totalSum - 2 * s1;
        }
    }
    return totalSum;
}
```

---

### Tier 3: Bottom-Up 2D Tabulation
* Time Complexity: `O(n * totalSum)`
* Space Complexity: `O(n * totalSum)`

```java
public int minDifferenceTab(int[] arr) {
    int totalSum = 0;
    for (int x : arr) totalSum += x;
    int target = totalSum / 2, n = arr.length;

    boolean[][] dp = new boolean[n][target + 1];
    for (int i = 0; i < n; i++) dp[i][0] = true;
    if (arr[0] <= target) dp[0][arr[0]] = true;

    for (int ind = 1; ind < n; ind++) {
        for (int t = 1; t <= target; t++) {
            boolean notPick = dp[ind - 1][t];
            boolean pick = (arr[ind] <= t) ? dp[ind - 1][t - arr[ind]] : false;
            dp[ind][t] = notPick || pick;
        }
    }

    for (int s1 = target; s1 >= 0; s1--) {
        if (dp[n - 1][s1]) {
            return totalSum - 2 * s1;
        }
    }
    return totalSum;
}
```

---

### Tier 4: Space-Optimized 2 Rows (`prev` & `curr`)
* Time Complexity: `O(n * totalSum)`
* Space Complexity: `O(totalSum)`

```java
public int minDifferenceTwoRows(int[] arr) {
    int totalSum = 0;
    for (int x : arr) totalSum += x;
    int target = totalSum / 2, n = arr.length;

    boolean[] prev = new boolean[target + 1];
    prev[0] = true;
    if (arr[0] <= target) prev[arr[0]] = true;

    for (int ind = 1; ind < n; ind++) {
        boolean[] curr = new boolean[target + 1];
        curr[0] = true;
        for (int t = 1; t <= target; t++) {
            boolean notPick = prev[t];
            boolean pick = (arr[ind] <= t) ? prev[t - arr[ind]] : false;
            curr[t] = notPick || pick;
        }
        prev = curr;
    }

    for (int s1 = target; s1 >= 0; s1--) {
        if (prev[s1]) return totalSum - 2 * s1;
    }
    return totalSum;
}
```

---

### Tier 5: Senior / Staff Flex: Single 1D Array Backwards Traversal
* Time Complexity: `O(n * totalSum)`
* Space Complexity: `O(totalSum)` with **1 single 1D array**!

```java
public int minDifferenceSingleArray(int[] arr) {
    int totalSum = 0;
    for (int x : arr) totalSum += x;
    int target = totalSum / 2;

    boolean[] dp = new boolean[target + 1];
    dp[0] = true;

    for (int num : arr) {
        for (int t = target; t >= num; t--) {
            if (dp[t - num]) dp[t] = true;
        }
    }

    for (int s1 = target; s1 >= 0; s1--) {
        if (dp[s1]) return totalSum - 2 * s1;
    }
    return totalSum;
}
```

---

### Tier 6: Ultra-Fast Bitwise DP via `BigInteger` (Hardware Parallelism)
* We encode the entire boolean DP table inside a single binary integer!
* `bs = bs.or(bs.shiftLeft(num))` replaces the entire nested DP loop with hardware bit-shifts.
* Time Complexity: `O(n * totalSum / 64)`
* Space Complexity: `O(totalSum / 64)`

```java
import java.math.BigInteger;

public int minDifferenceBitSet(int[] arr) {
    int totalSum = 0;
    for (int x : arr) totalSum += x;
    int target = totalSum / 2;

    // Bit 0 is ON (sum 0 is achievable)
    BigInteger bs = BigInteger.ONE;

    for (int num : arr) {
        bs = bs.or(bs.shiftLeft(num));
    }

    // Scan backwards from target down to 0
    for (int s1 = target; s1 >= 0; s1--) {
        if (bs.testBit(s1)) {
            return totalSum - 2 * s1;
        }
    }
    return totalSum;
}
```

---

## 4. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Auxiliary Memory | Array Allocations | Practical Interview Verdict |
|---|---|---|---|---|---|
| **1. Pure Recursion** | O(2^n) | O(n) | O(n) stack | 0 | Baseline mental model only |
| **2. Top-Down Memoization** | O(n * totalSum) | O(n * totalSum) | ~100 KB + stack | 1 2D array | Good for sparse state spaces |
| **3. Bottom-Up 2D Tabulation** | O(n * totalSum) | O(n * totalSum) | ~100 KB | 1 2D array | Standard bottom-up answer |
| **4. Space-Optimized (2 Rows)** | O(n * totalSum) | O(totalSum) | ~10 KB | 1 per item | User's solution (Standard pass) |
| **5. Space-Optimized (1D Backwards)** | **O(n * totalSum)** | **O(totalSum)** | **~5 KB** | **1 array total** | 💎 **Optimal Senior Interview Answer** |
| **6. Bitwise DP (`BigInteger`)** | **O(n * totalSum / 64)** | **O(totalSum / 64)** | **~80 bytes** | **1 BigInteger** | 🚀 **Competitive Programming Gold** |

---

## 5. The Critical Transition Note: Why This Fails for LeetCode 2035 (Hard)

When moving from this classical problem to **LeetCode 2035 (Hard)**, three major constraints change:

1. **Equal Subset Size Constraint:**
   - In LeetCode 2035, the array has length `2 * n`, and each subset MUST have length **EXACTLY `n`**!
   - Classical DP only checks if sum `s` is achievable; it does NOT track how many elements were chosen.
2. **Massive Value Range & Negative Numbers:**
   - In LeetCode 2035, `-10^7 <= nums[i] <= 10^7`.
   - Total sum reaches `300,000,000` (300 million). Allocating a DP array or BitSet of size 300 million causes an immediate **Memory Limit Exceeded (MLE)**!
3. **The Solution Moves to Binary Search:**
   - Because `2 * n <= 30` (`n <= 15`), this problem is solved using **Meet in the Middle + Binary Search** in `O(n^2 * 2^n)`.
   - Complete in-depth guide and Java test suite:
     [`BinarySearch/Pattern09_HardVariants/Problem01_PartitionArrayIntoTwoArraysToMinimizeSumDifference`](file:///c:/Study/DSA/BinarySearch/Pattern09_HardVariants/Problem01_PartitionArrayIntoTwoArraysToMinimizeSumDifference/PartitionArrayIntoTwoArraysToMinimizeSumDifference.md)
