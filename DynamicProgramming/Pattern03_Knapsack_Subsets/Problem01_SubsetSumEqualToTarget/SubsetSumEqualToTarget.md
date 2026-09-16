# Problem 01: Subset Sum Equal to Target (DP-14)
*Foundational Gateway to 0/1 Knapsack & Subset Dynamic Programming*
*Platform References: Coding Ninjas, GeeksforGeeks, LeetCode 416 Foundation*

---

## 1. Problem Statement & Rules

We are given an array `arr` of `n` positive integers and an integer `k` representing our target sum.

We need to determine whether there exists a non-empty or empty subset of elements in `arr` whose sum is exactly equal to `k`.
* Return `true` if such a subset exists.
* Return `false` otherwise.

### Visual Example:
```text
Input:  arr = [1, 2, 3, 4], k = 4
Output: true

Explanation:
Multiple subsets sum to 4:
  - Subset [1, 3] -> 1 + 3 = 4
  - Subset [4]    -> 4 = 4
Both satisfy the condition, so return true.
```

### Constraints:
* `1 <= n <= 1000`
* `0 <= k <= 1000`
* `1 <= arr[i] <= 1000`

---

## 2. Why a Greedy Solution Doesn't Work

A natural first instinct is to try a Greedy approach:
* **Idea 1 (Greedy Descending):** Sort `arr` in descending order. Repeatedly pick the largest number `<= target`.
* **Idea 2 (Greedy Ascending):** Sort `arr` in ascending order. Repeatedly pick the smallest number.

### Concrete Counterexample:
```text
arr = [6, 5, 5, 2],  target k = 10
```

1. **Greedy Descending:**
   - Sorted: `[6, 5, 5, 2]`
   - Pick `6`: remaining target = `10 - 6 = 4`.
   - Next candidate `5 > 4` (skip).
   - Next candidate `5 > 4` (skip).
   - Pick `2`: remaining target = `4 - 2 = 2`.
   - Array exhausted with remaining target `2 != 0`.
   - **Greedy Output: false** (INCORRECT!)
   - **True Answer:** Subset `[5, 5]` sums to `10` (`true`).

2. **Greedy Ascending:**
   - Sorted: `[2, 5, 5, 6]`
   - Pick `2`: remaining target = `8`.
   - Pick `5`: remaining target = `3`.
   - Next `5 > 3`, `6 > 3`.
   - **Greedy Output: false** (INCORRECT!)

### Theoretical Insight:
The Subset Sum problem is a classical **NP-complete** decision problem (specifically, weakly NP-complete, solvable in pseudo-polynomial time `O(n * k)` via DP).
Greedy choice properties require **matroid structures** or strict exchange properties (like Fractional Knapsack or Kruskal's MST), which discrete integer sums lack. A local optimal pick can permanently destroy our ability to hit the exact global sum.

Therefore, we must evaluate all combinations using **Pick vs. Non-Pick Dynamic Programming**.

---

## 3. Core Mental Model: 0/1 Knapsack Decision Framework

At every index `ind` (from `n - 1` down to `0`), we make a binary choice for element `arr[ind]`:

```text
                             f(ind, target)
                               /        \
                             /            \
          Choice 1: NOT TAKE                Choice 2: TAKE
                   /                                \
                  v                                  v
         f(ind - 1, target)             f(ind - 1, target - arr[ind])
                                        (Valid only if arr[ind] <= target)
```

### Recurrence Relation:
```text
f(ind, target) = f(ind - 1, target) || f(ind - 1, target - arr[ind])
```

### Base Cases:
1. `target == 0`: We have successfully matched the exact target sum through previous picks. Return `true` immediately.
2. `ind == 0`: We are at the very first element `arr[0]`. Since no further elements exist to combine, we can only form `target` if `arr[0] == target`.
3. Out of bounds / invalid pick: If `arr[ind] > target`, we cannot take `arr[ind]`. We only explore the `notTaken` branch.

---

## 4. The Grand Dimensionality Reduction Law in Dynamic Programming

In this problem, we witness the complete spectrum of the Dimensionality Reduction Hierarchy:

```text
========================================================================================
                      THE DIMENSIONALITY REDUCTION SPECTRUM
========================================================================================

  1. Pure Recursion            Time: O(2^n)        Space: O(n) call stack
     Explores all 2^n subsequences. TLE for n > 25.

  2. Top-Down Memoization      Time: O(n * k)      Space: O(n * k) + O(n) stack
     Caches subproblems in dp[n][k + 1].

  3. 2D Bottom-Up Tabulation   Time: O(n * k)      Space: O(n * k) table
     Fills table iteratively without call-stack recursion.

  4. 2-Row Rolling Arrays      Time: O(n * k)      Space: O(k)  [Two 1D arrays: prev & cur]
     Notice dp[ind][target] only depends on row ind - 1.
     Store only prev[k + 1] and cur[k + 1].

  5. Single 1D Array (Backwards) Time: O(n * k)    Space: O(k)  [ONE 1D array!]
     Traverse target from k DOWN to arr[ind].
     ELIMINATES the second array completely!

  6. BitSet Hardware Shift     Time: O(n * k / 64) Space: O(k / 64)
     Uses 64-bit parallel CPU register operations: dp = dp | (dp << arr[i]).
========================================================================================
```

---

## 5. The Critical 1D Array Backwards Traversal Invariant (Tier 5 Deep Dive)

Why can we collapse two 1D arrays (`prev` and `cur`) into a **single 1D array** simply by reversing the inner loop direction?

### A. The 2D Dependency Diagram
In the original 2D DP matrix, cell `dp[i][target]` depends on exactly two cells from the previous row:
```text
Row i - 1:   ...  dp[i - 1][target - num]  ...  dp[i - 1][target]
                           \                         |
                            \ (TAKE)                 | (NOT TAKE)
                             \                       |
Row i:                        ===>              dp[i][target]
```
Notice the geometry of the dependency:
1. `dp[i - 1][target]` is directly **above** the current cell (same target column).
2. `dp[i - 1][target - num]` is strictly to the **LEFT** of the current cell (`target - num < target`).

---

### B. The Catastrophic Left-to-Right Bug (Why 0 -> k Fails)

Suppose `arr = [3]`, target `k = 9`. We only have a SINGLE `3`. We should only be able to form sum `0` and sum `3`. Sums `6` and `9` are impossible.

Let us trace a single 1D array traversing **Left-to-Right (`target = num` up to `k`)**:
```java
// DANGEROUS BUGGY LOOP:
for (int target = num; target <= k; target++) {
    dp[target] = dp[target] || dp[target - num];
}
```

```text
Initial Array:
Target:    0    1    2    3    4    5    6    7    8    9
dp:      [ T,   F,   F,   F,   F,   F,   F,   F,   F,   F ]

Step 1 (target = 3):
dp[3] = dp[3] || dp[3 - 3] = F || dp[0] = F || T = TRUE!
Array now:
dp:      [ T,   F,   F,   T,   F,   F,   F,   F,   F,   F ]

Step 2 (target = 6):
dp[6] = dp[6] || dp[6 - 3] = F || dp[3].
LOOK AT dp[3]! It was JUST turned TRUE in Step 1!
So dp[6] = F || T = TRUE! (Element 3 used TWICE!)
Array now:
dp:      [ T,   F,   F,   T,   F,   F,   T,   F,   F,   F ]

Step 3 (target = 9):
dp[9] = dp[9] || dp[9 - 3] = F || dp[6] = F || T = TRUE! (Element 3 used THREE TIMES!)
Array now:
dp:      [ T,   F,   F,   T,   F,   F,   T,   F,   F,   T ]
```

> **Catastrophic Consequence:** Left-to-right evaluation creates a cascade where an item updates a smaller target, and that newly updated smaller target is immediately read to update a larger target in the SAME pass. This permits **infinite reuse** of each item (Unbounded Knapsack / Coin Change)!

---

### C. The Right-to-Left Solution (Why k -> num Works)

Now trace the exact same array traversing **Right-to-Left (`target = k` DOWN to `num`)**:
```java
// SAFE 0/1 KNAPSACK LOOP:
for (int target = k; target >= num; target--) {
    dp[target] = dp[target] || dp[target - num];
}
```

```text
Initial Array:
Target:    0    1    2    3    4    5    6    7    8    9
dp:      [ T,   F,   F,   F,   F,   F,   F,   F,   F,   F ]

Step 1 (target = 9):
dp[9] = dp[9] || dp[9 - 3] = dp[9] || dp[6].
Has dp[6] been updated yet? NO! It is still untouched from row i-1 (FALSE).
dp[9] = F || F = FALSE.

Step 2 (target = 6):
dp[6] = dp[6] || dp[6 - 3] = dp[6] || dp[3].
Has dp[3] been updated yet? NO! It is still untouched (FALSE).
dp[6] = F || F = FALSE.

...

Step 7 (target = 3):
dp[3] = dp[3] || dp[3 - 3] = dp[3] || dp[0] = F || T = TRUE!

Final Array after element 3:
Target:    0    1    2    3    4    5    6    7    8    9
dp:      [ T,   F,   F,   T,   F,   F,   F,   F,   F,   F ]
```

---

### D. Step-by-Step Multi-Element Trace: `arr = [2, 5]`, target `k = 7`

Let us trace how two numbers combine using just ONE array:

#### Initial State (Before any items):
Only sum `0` is true (empty subset):
```text
Target:   0    1    2    3    4    5    6    7
dp:     [ T,   F,   F,   F,   F,   F,   F,   F ]
```

#### Pass 1: Process `num = 2` (Right to Left: `target = 7 down to 2`):
* `target = 7 down to 3`: `dp[target - 2]` is `F` -> unchanged.
* `target = 2`: `dp[2] = dp[2] || dp[2 - 2] = F || dp[0] = T`!
```text
After num = 2:
Target:   0    1    2    3    4    5    6    7
dp:     [ T,   F,   T,   F,   F,   F,   F,   F ]  (Sums 0 and 2 are possible)
```

#### Pass 2: Process `num = 5` (Right to Left: `target = 7 down to 5`):
* **`target = 7`:**
  Look left at `dp[7 - 5] = dp[2]`.
  What is in `dp[2]` right now? **`T` (from item 2)!**
  Has `dp[2]` been overwritten by item 5 yet? **NO, because we started at 7 and haven't walked down to 2!**
  `dp[7] = dp[7] || dp[2] = F || T = TRUE!` (Formed by `2 + 5 = 7`!)
  ```text
  dp:   [ T,   F,   T,   F,   F,   F,   F,   T ]  (Index 7 updated!)
  ```
* **`target = 6`:**
  Look left at `dp[6 - 5] = dp[1]`.
  `dp[1]` is `F` -> `dp[6]` stays `F`.
* **`target = 5`:**
  Look left at `dp[5 - 5] = dp[0]`.
  `dp[0]` is `T` -> `dp[5]` becomes `T`!
  ```text
  dp:   [ T,   F,   T,   F,   F,   T,   F,   T ]  (Index 5 updated!)
  ```

#### What about `target < 5` (indices 0, 1, 2, 3, 4)?
* If you have an item of value `5`, you can **NEVER** use it to form a sum smaller than `5`.
* For targets `< 5`, the only option was `NOT TAKE`, meaning their values must remain whatever they were in the previous pass.
* And because those values are **ALREADY** sitting in `dp[0...4]`, **WE DO NOTHING!**
* Stopping the loop at `target >= num` automatically preserves them with zero code and zero copies!

---

### E. The 3 Golden Invariants of the 1D Array Optimization

1. **Direction of Read:** To update `dp[target]`, you only ever read values to your **left** (`target - num`). You never look to your right.
2. **Untouched Past:** By moving **right to left**, everything to your left represents the **past** (row `i - 1`).
3. **Automatic Retention:** Any target smaller than `num` cannot take `num`, so its value is automatically retained from the previous iteration by stopping the loop at `target = num`.

```java
boolean[] dp = new boolean[k + 1];
dp[0] = true;

for (int num : arr) {
    // 1. Traverse right-to-left:
    // 2. Stop at 'num' because targets < num keep their previous values automatically!
    for (int target = k; target >= num; target--) {
        if (dp[target - num]) {
            dp[target] = true;
        }
    }
}
```

---

## 6. Multi-Tier Implementation Walkthrough

### Tier 1: Pure Recursion (Brute Force)
* Explores all `2^n` pick/non-pick subsets.
```java
public boolean subsetSumRec(int ind, int target, int[] arr) {
    if (target == 0) return true;
    if (ind == 0) return arr[0] == target;

    boolean notTaken = subsetSumRec(ind - 1, target, arr);
    boolean taken = false;
    if (arr[ind] <= target) {
        taken = subsetSumRec(ind - 1, target - arr[ind], arr);
    }
    return notTaken || taken;
}
```

---

### Tier 2: Top-Down Memoization
* Stores visited `(ind, target)` pairs in an `int[n][k + 1]` table (`0 = unvisited`, `1 = true`, `2 = false`).
```java
public boolean subsetSumMemo(int ind, int target, int[] arr, int[][] dp) {
    if (target == 0) return true;
    if (ind == 0) return arr[0] == target;

    if (dp[ind][target] != 0) return dp[ind][target] == 1;

    boolean notTaken = subsetSumMemo(ind - 1, target, arr, dp);
    boolean taken = false;
    if (arr[ind] <= target) {
        taken = subsetSumMemo(ind - 1, target - arr[ind], arr, dp);
    }

    boolean res = notTaken || taken;
    dp[ind][target] = res ? 1 : 2;
    return res;
}
```

---

### Tier 3: Bottom-Up 2D Tabulation
* Iterative matrix filling from `ind = 1` to `n - 1` and `target = 1` to `k`.
```java
public boolean subsetSumTabulation(int[] arr, int k) {
    int n = arr.length;
    boolean[][] dp = new boolean[n][k + 1];

    for (int i = 0; i < n; i++) dp[i][0] = true;
    if (arr[0] <= k) dp[0][arr[0]] = true;

    for (int ind = 1; ind < n; ind++) {
        for (int target = 1; target <= k; target++) {
            boolean notTaken = dp[ind - 1][target];
            boolean taken = (arr[ind] <= target) ? dp[ind - 1][target - arr[ind]] : false;
            dp[ind][target] = notTaken || taken;
        }
    }
    return dp[n - 1][k];
}
```

---

### Tier 4: Space-Optimized 2 Rows (User's Solution)
* Reduces space to two 1D arrays: `prev` and `cur`.
```java
public boolean subsetSumTwoRows(int[] arr, int k) {
    int n = arr.length;
    boolean[] prev = new boolean[k + 1];
    prev[0] = true;
    if (arr[0] <= k) prev[arr[0]] = true;

    for (int ind = 1; ind < n; ind++) {
        boolean[] cur = new boolean[k + 1];
        cur[0] = true;
        for (int target = 1; target <= k; target++) {
            boolean notTaken = prev[target];
            boolean taken = (arr[ind] <= target) ? prev[target - arr[ind]] : false;
            cur[target] = notTaken || taken;
        }
        prev = cur;
    }
    return prev[k];
}
```

---

### Tier 5: Senior / Staff Flex: Single 1D Array Backwards Traversal
* **Memory:** Exactly `k + 1` boolean primitives.
* **Allocations:** Exactly 1 array allocated in total (no per-row array creations, 0 GC overhead).
* **Early Exit:** Terminate the instant `dp[k] == true`.

```java
public boolean subsetSumSingleArray(int[] arr, int k) {
    if (k == 0) return true;

    // Prune 1: Total sum sanity check
    int total = 0;
    for (int x : arr) total += x;
    if (total < k) return false;

    boolean[] dp = new boolean[k + 1];
    dp[0] = true; // Base case: sum 0 is always possible via empty subset

    for (int num : arr) {
        // Traverse backwards so dp[target - num] comes from previous items!
        for (int target = k; target >= num; target--) {
            if (dp[target - num]) {
                dp[target] = true;
            }
        }
        // Prune 2: Early exit as soon as target is reachable!
        if (dp[k]) return true;
    }
    return dp[k];
}
```

---

### Tier 6: Ultra-Fast BitSet Parallel DP (Deep Dive)

#### A. The Core Mental Model
In standard DP, we store booleans in an array:
`dp[target] = true` means target is achievable.
`dp[target] = false` means target is not achievable.

In BitSet DP, we view the **entire boolean array as a single binary number (bitmask)**:
* Bit `0` represents target `0`.
* Bit `1` represents target `1`.
* Bit `t` represents target `t`.

```text
Target index:     ...  8  7  6  5  4  3  2  1  0
Bitmask value:         0  0  0  1  0  1  1  0  1
Interpretation: Sums 0, 2, 3, and 5 are achievable!
```

---

#### B. The Left-Shift Discovery (`<< num`)
Suppose we have a set of achievable sums encoded in `bitmask`.
Now, a new number `num` arrives. What new sums can we create?
Every previous sum `S` can now become `S + num`!

In binary arithmetic, **adding `num` to all bit positions is identical to a Left Bit-Shift by `num` positions (`bitmask << num`)!**

```text
Let current achievable sums = {0, 2}
Bitmask:                   0 0 0 0 0 1 0 1  (Bits 0 and 2 are ON)

A new element num = 3 arrives.
Shift bitmask left by 3:
bitmask << 3:              0 0 1 0 1 0 0 0  (Bits 0+3=3 and 2+3=5 are now ON!)

What are ALL achievable sums now?
Either we DID NOT pick 3 (old sums) OR we DID pick 3 (new sums)!
Combine them with Bitwise OR (|):

    Old Sums:              0 0 0 0 0 1 0 1  (0, 2)
  | New Sums (<< 3):       0 0 1 0 1 0 0 0  (3, 5)
  -----------------------------------------
    Updated Bitmask:       0 0 1 0 1 1 0 1  (0, 2, 3, 5 are all achievable!)
```

---

#### C. Concrete Full Execution Trace
Let `arr = [2, 3, 5]`, target `k = 8`.

```text
1. Start: Only sum 0 is possible:
   bitmask = ...00000001 (Bit 0 is ON)

2. Process num = 2:
   bitmask = bitmask | (bitmask << 2)
   bitmask = 00000001 | 00000100 = 00000101
   Achievable sums: {0, 2}

3. Process num = 3:
   bitmask = bitmask | (bitmask << 3)
   bitmask = 00000101 | 00101000 = 00101101
   Achievable sums: {0, 2, 3, 5}

4. Process num = 5:
   bitmask = bitmask | (bitmask << 5)
   bitmask = 00101101 | (00101101 << 5)
           = 00101101 | 010110100000
           = ...10111101
   Notice: Bit 8 is ON! (5 + 3 = 8)

5. Query Result:
   Is bit 8 ON? YES (1) -> Return TRUE!
```

---

#### D. Why Couldn't We Write `bs = bs | (bs << num)` Directly on `java.util.BitSet`?

This is a common source of confusion:
* In languages like **C++**, `std::bitset` overloads the `<<` and `|` operators, so you can literally write:
  ```cpp
  bitset<10005> bs;
  bs[0] = 1;
  for (int num : arr) bs |= (bs << num); // Valid C++ syntax!
  ```
* **In Java, there is NO operator overloading.**
  You cannot use `<<` or `|` on objects like `java.util.BitSet`.
  Furthermore, the Java standard library designers never added a `.shiftLeft(num)` method to `BitSet`!
  That is why older Java code uses a simulated for-loop (`bs.get(i)` and `bs.set(i + num)`).

---

#### E. Pure Zero-Loop Java Implementations: `long` and `BigInteger`

We do NOT need an inner `for` loop if we use the right Java types!

##### Option 1: Primitive `long` Bitmask (for `k <= 62`)
If target `k <= 62` (fits in a 64-bit integer), we can write the **exact** hardware-level bitwise operations with ZERO loops:

```java
public boolean subsetSumLongBitmask(int[] arr, int k) {
    if (k == 0) return true;
    if (k > 62) throw new IllegalArgumentException("k exceeds 62 bits");

    long bs = 1L; // Bit 0 is 1 (sum 0 is achievable)

    for (int num : arr) {
        if (num <= k) {
            bs |= (bs << num); // PURE HARDWARE BIT SHIFT & OR!
        }
        if (((bs >> k) & 1L) == 1L) return true; // Is bit k set?
    }
    return ((bs >> k) & 1L) == 1L;
}
```

##### Option 2: `java.math.BigInteger` (for ANY Arbitrary `k` — LeetCode Scale)
Java's `BigInteger` supports arbitrary-length bit manipulation AND includes built-in `.shiftLeft()` and `.or()` methods:

```java
import java.math.BigInteger;

public boolean subsetSumBigInteger(int[] arr, int k) {
    if (k == 0) return true;

    // BigInteger.ONE has bit 0 set to 1 (binary: ...0001)
    BigInteger bs = BigInteger.ONE;

    for (int num : arr) {
        // EXACT direct translation of: bs = bs | (bs << num)
        // ZERO inner for-loops! All 64-bit words shifted in native CPU assembly!
        bs = bs.or(bs.shiftLeft(num));

        // Early exit: check if bit k is turned ON (1)
        if (bs.testBit(k)) return true;
    }

    return bs.testBit(k);
}
```

#### F. Complexity & Memory Comparison:
* **Runtime:** `O(n * k / 64)`. The CPU shifts 64 bits in parallel per machine word.
* **Memory:** `O(k / 64)`. Stores 64 boolean flags in a single 8-byte word.
* **Readability:** 5 lines of code, zero manual loop index arithmetic!

---

#### G. Can BigInteger / BitSet Be Used in ANY Knapsack Problem?

A critical interview question: **Can we use this `BigInteger` / BitSet trick for every knapsack or take/not-take problem?**

The short answer: **It works like magic whenever the DP state is BOOLEAN (Reachability / Feasibility: Yes/No), but CANNOT directly solve problems that ask to MAXIMIZE VALUE or COUNT WAYS.**

```text
Is the DP table storing BOOLEANS (true/false)?
  ├── YES: Use BigInteger / BitSet! (64x speedup, 5 lines of code)
  └── NO  (it stores max profits, min costs, or combination counts): Must use regular integer arrays.
```

##### 1. Where BigInteger Works 100% (Feasibility / Reachability Family)
Whenever the problem asks: *"Can we form target K?"* or *"What are ALL possible sums we can form?"*:

| Problem | Question Asked | Can BigInteger be used? | How? |
|---|---|:---:|---|
| **Subset Sum (DP-14)** | Does a subset with sum `k` exist? | **YES** | `bs.testBit(k)` |
| **Partition Equal Subset Sum (LC 416)** | Can array be split into two equal halves? | **YES** | Target is `sum / 2`. Check `bs.testBit(sum / 2)`. |
| **Partition with Minimum Difference (LC 2035 / DP-16)** | Split array into two sets `S1, S2` to minimize `abs(S1 - S2)`. | **YES** | Run `BigInteger` on all numbers. Then check all bits from `sum / 2` down to `0`. The first bit that is `1` gives the optimal subset sum! |
| **Target Sum (LC 494 - Reachability)** | Can we assign `+/-` to reach target? | **YES** | Transforms to finding if subset sum `(totalSum + target) / 2` is reachable. |

##### 2. Where BigInteger Fails Directly: Value Optimization (Standard 0/1 Knapsack)
* In standard 0/1 Knapsack, each item has a `weight` AND a `value` (profit).
* Objective: Maximize total profit without exceeding weight limit `W`.
* `dp[w]` must store an **integer value / profit** (e.g. `dp[7] = 120`), not just `true/false`.
* A binary bit can only store `0` or `1`. It cannot store `120` or evaluate `Math.max(val1, val2)`.
* *(Exception: If every item's `value == weight`, it reduces back to Subset Sum, and BigInteger works!)*

##### 3. Where BigInteger Fails Directly: Counting Problems ("How Many Subsets?")
* Problem: *"Count the total number of subsets that sum to K (DP-17)"*.
* In binary logic: `1 | 1 = 1` (**Bitwise OR saturates**).
* Whether there is `1` way or `100` ways to make sum `5`, bit 5 remains `1`. It records existence, not frequency. Regular integer DP is required to count distinct ways.

---

## 7. Subtle Traps & Edge Cases

1. **Target = 0:**
   - An empty subset always sums to `0`. If `k == 0`, immediately return `true`.
2. **Total Sum < k:**
   - If the sum of all elements in `arr` is strictly less than `k`, no subset can ever sum to `k`. Early return `false` saves `O(n * k)` loop iterations.
3. **Array with Zeroes (`arr[i] == 0`):**
   - For positive integers (`arr[i] >= 1`), `target == 0` has only 1 way (empty subset).
   - If `arr[i] == 0` were allowed, every zero can either be included or excluded without altering the sum, multiplying the number of valid subsets by `2^(number of zeros)`.
4. **Early Exit Optimization:**
   - In 1D DP, if `dp[k] == true` at any point during the outer loop, we can terminate immediately without processing remaining items!

---

## 8. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Auxiliary Memory | Array Allocations | Practical Interview Recommendation |
|---|---|---|---|---|---|
| **1. Pure Recursion** | O(2^n) | O(n) | O(n) stack | 0 | Baseline mental model only |
| **2. Top-Down Memoization** | O(n * k) | O(n * k) | n * k ints + stack | 1 2D array | Good for sparse targets |
| **3. Bottom-Up 2D Tabulation** | O(n * k) | O(n * k) | n * k booleans | 1 2D array | Clean table visualization |
| **4. Two 1D Arrays (`prev`/`cur`)** | O(n * k) | O(k) | 2 * (k + 1) booleans | 1 per item | User's solution (Standard pass) |
| **5. Single 1D Array (Backwards)** | **O(n * k)** | **O(k)** | **k + 1 booleans** | **1 array total** | 💎 **Staff / Senior Interview Flex** |
| **6. BitSet Parallel Shift** | **O(n * k / 64)** | **O(k / 64)** | 64x bit compression | 1 BitSet | 🚀 **Competitive Programming Gold** |

---

## 9. High-Yield Interview Follow-Ups

1. **LeetCode 416: Partition Equal Subset Sum:**
   - Can the array be partitioned into two subsets with equal sum?
   - Target is simply `totalSum / 2`. If `totalSum` is odd, return `false` immediately. Otherwise, run `subsetSum(arr, totalSum / 2)`!
2. **LeetCode 494: Target Sum:**
   - Assign `+` or `-` to each element to reach target `S`.
   - `S1 - S2 = S` and `S1 + S2 = totalSum` -> `S1 = (totalSum + S) / 2`.
   - Directly transforms into finding the count of subsets with sum `S1`!
3. **Subset Sum with Path Reconstruction:**
   - How to return the actual elements that form sum `k`?
   - In 2D DP, start at `(n - 1, k)`. If `dp[ind - 1][k]` is true, element `ind` wasn't needed. Otherwise, element `ind` was picked; add `arr[ind]` to output and jump to `(ind - 1, k - arr[ind])`.
