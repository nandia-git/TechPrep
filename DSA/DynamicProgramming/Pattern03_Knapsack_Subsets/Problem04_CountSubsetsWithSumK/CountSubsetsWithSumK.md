# Problem 04: Count Subsets with Sum K
*Classical DP-17 (GeeksforGeeks / Coding Ninjas / Perfect Sum Problem)*

---

## 1. Problem Statement & Mathematical Foundation

Given an array `arr` of non-negative integers and an integer `K`, count the total number of subsets whose elements sum up to exactly `K`.

Since the answer can be very large, return the result modulo `1,000,000,007` (`10^9 + 7`).

### Visual Example:
```text
Input: arr = [1, 2, 3], K = 4

All Subsets:
  []             sum = 0
  [1]            sum = 1
  [2]            sum = 2
  [3]            sum = 3
  [1, 2]         sum = 3
  [1, 3]         sum = 4  <-- Match!
  [2, 3]         sum = 5
  [1, 2, 3]      sum = 6

Total subsets with sum 4: 1 (subset [1, 3])
Output: 1
```

### Constraints:
* `1 <= arr.length <= 1000`
* `0 <= arr[i] <= 1000` (**Notice: elements can be 0!**)
* `0 <= K <= 1000`

---

## 2. Core Mental Model: From Existence (`||`) to Counting (`+`)

In **Problem 01 (Subset Sum Equal to Target)**, we checked if a subset sum was *achievable* (boolean):
```text
canForm(ind, target) = canForm(ind - 1, target)  ||  canForm(ind - 1, target - arr[ind])
```

In **Count Subsets with Sum K**, every valid choice creates an independent set of solutions.
Therefore, the boolean OR (`||`) turns directly into **integer addition (`+`)**:

```text
count(ind, target) = count(ind - 1, target)  +  count(ind - 1, target - arr[ind])
                     \___________________/      \______________________________/
                           notPick                           pick
```

### The Transition Function:
```text
ways[i][t] = (ways[i - 1][t] + ways[i - 1][t - arr[i]]) % 1000000007
```

---

## 3. The Famous Zero (`0`) Hazard (Why Most Submissions Fail)

This problem is infamous in technical interviews because of one subtle element: **the number `0`**.

### What happens when `arr` contains zeros?
Consider `arr = [0, 0, 1]` and `K = 1`:
The valid subsets summing to 1 are:
1. `[1]`
2. `[0, 1]` (using the first zero)
3. `[0, 1]` (using the second zero)
4. `[0, 0, 1]` (using both zeros)

Total = **4 subsets**!
Notice: The single non-zero subset `[1]` gave rise to `4` subsets because each zero can either be **included** or **excluded** without altering the sum!

### The General Rule for Zeros:
For any combination of positive numbers that sum to `K`, if the array contains `z` zeros, those zeros can form `2^z` combinations:
```text
totalWays = (ways using positive elements) * 2^z
```

### Two Clean Ways to Handle Zeros:

#### Method A: Unified DP Transitions (Loop from `t = 0`)
Instead of starting the target loop at `t = 1`, start from `t = 0`.
When `arr[i] == 0` and `t = 0`:
```text
notPick = dp[0]
pick = dp[0 - 0] = dp[0]
curr[0] = notPick + pick = 2 * dp[0]
```
This automatically doubles the count for every sum `t`!

#### Method B: Zero-Factoring (Mathematical Decoupling)
1. Count the number of zeros `z` in `arr`.
2. Filter `arr` to keep only positive elements (`arr[i] > 0`).
3. Run standard DP on positive elements with the simple base case: `dp[0] = 1`.
4. Return `(dp[K] * 2^z) % 1000000007`.

### Deep Dive: Why Does `(dp[K] * 2^z)` Work? (Combinatorial Proof from First Principles)

This technique comes from a fundamental principle in combinatorics: **The Rule of Product (Independent Choices)**.

#### 1. What Does Adding a `0` Do to a Sum?
Adding `0` to any integer does not change its value:
```text
Sum + 0 = Sum
```
Whether you include a zero or exclude a zero, the total sum of the subset remains identical.

#### 2. How Many Subsets Can Be Formed from `z` Zeros?
Suppose an array contains `z = 3` zeros: `{0a, 0b, 0c}`.
For each zero, there are **2 independent binary choices**:
* Pick it, OR
* Do NOT pick it.

By the multiplication rule, there are `2 * 2 * 2 = 2^3 = 8` possible subsets of zeros:
```text
1. { }                    sum = 0
2. { 0a }                 sum = 0
3. { 0b }                 sum = 0
4. { 0c }                 sum = 0
5. { 0a, 0b }             sum = 0
6. { 0a, 0c }             sum = 0
7. { 0b, 0c }             sum = 0
8. { 0a, 0b, 0c }         sum = 0
```
**Every single one of these 2^z subsets has a sum of EXACTLY 0.**

#### 3. Combining Subsets of Zeros with Positive Subsets
Now suppose your positive elements are `[1, 3]`, and target `K = 4`.
Standard DP on positive numbers finds **1 subset** that sums to 4:
```text
P = {1, 3}  (sum = 4)
```

You can now take that subset `P = {1, 3}` and attach **any of the 8 subsets of zeros** to it. The sum remains `4`:
```text
{1, 3} U { }             =  {1, 3}              --> sum = 4
{1, 3} U { 0a }          =  {1, 3, 0a}          --> sum = 4
{1, 3} U { 0b }          =  {1, 3, 0b}          --> sum = 4
{1, 3} U { 0c }          =  {1, 3, 0c}          --> sum = 4
{1, 3} U { 0a, 0b }      =  {1, 3, 0a, 0b}      --> sum = 4
{1, 3} U { 0a, 0c }      =  {1, 3, 0a, 0c}      --> sum = 4
{1, 3} U { 0b, 0c }      =  {1, 3, 0b, 0c}      --> sum = 4
{1, 3} U { 0a, 0b, 0c }  =  {1, 3, 0a, 0b, 0c}  --> sum = 4
```

That single positive subset automatically blossoms into **`1 * 2^3 = 8` distinct valid subsets**!

If the positive numbers had `M` different subsets summing to `K`, each of those `M` subsets can independently combine with any of the `2^z` subsets of zeros:
```text
Total Valid Subsets = (dp[K] from positive numbers) * 2^z
```

#### 4. What if Target `K = 0`?
Does this still hold when `K = 0`? **Yes, perfectly!**
* For positive numbers (`arr[i] > 0`), the only subset that sums to `0` is the **empty set `{}`**.
* Hence, `dp[0] = 1`.
* Total subsets with sum `0`:
  ```text
  dp[0] * 2^z = 1 * 2^z = 2^z
  ```
* With `z` zeros, every subset formed purely of zeros sums to `0`. That is exactly `2^z` subsets!

#### 5. Why Interviewers Love This Decoupling
In traditional DP, zeros cause endless subtle bugs:
* Does `dp[0]` start at 1 or 2?
* What if `arr[0] == 0`?
* Does the target loop start at 0 or 1?
* Does backwards 1D DP correctly double all states?

By **filtering out the zeros first**:
1. All remaining elements are strictly positive (`arr[i] > 0`).
2. The DP table is completely standard: `dp[0] = 1`, and every positive number only increases the sum.
3. You execute clean DP without worrying about zeros, then apply a single clean mathematical factor: `(dp[K] * pow2(z)) % MOD`.

---

## 4. Deep Walkthrough of User's Solution

The user submitted a **2-row space-optimized solution** (`dp` and `curr`).

### Key Strengths in User's Code:
1. **Handling index 0 with `+= 1`:**
   ```java
   dp[0] = 1;
   if (arr[0] <= K) dp[arr[0]] += 1;
   ```
   If `arr[0] == 0`, `dp[0]` becomes `1 + 1 = 2`! This correctly recognizes that a single zero element yields 2 subsets with sum 0: `{}` and `{0}`.
2. **Starting target loop at `t = 0`:**
   ```java
   for (int t = 0; t <= K; t++) { ... }
   ```
   Starting from `t = 0` allows zeros at subsequent indices to double the counts for sum 0 and all other sums.

### Refinement & Subtlety:
In the user's loop:
```java
int[] curr = new int[K + 1];
curr[0] = 1; // <--- Redundant!
for (int t = 0; t <= K; t++) {
    int notTake = dp[t];
    int take = (arr[i] <= t) ? dp[t - arr[i]] : 0;
    curr[t] = take + notTake; // Overwrites curr[0] when t = 0!
}
```
Writing `curr[0] = 1` right before the inner loop is immediately overwritten when `t = 0`. Because `t = 0` computes `curr[0] = dp[0] + ...`, the code correctly uses `dp[0]` instead of 1.

---

## 5. Multi-Tier Solution Architectures

### Tier 1: Pure Recursion (Clean `ind < 0` Base Case)
* By recursing down to `ind < 0`, all zero-edge-cases naturally disappear!
* Time Complexity: `O(2^n)`
* Space Complexity: `O(n)` call stack

```java
public int countSubsetsRec(int[] arr, int K) {
    return recHelper(arr.length - 1, K, arr);
}

private int recHelper(int ind, int target, int[] arr) {
    if (ind < 0) {
        return (target == 0) ? 1 : 0;
    }

    int notPick = recHelper(ind - 1, target, arr);
    int pick = 0;
    if (arr[ind] <= target) {
        pick = recHelper(ind - 1, target - arr[ind], arr);
    }

    return (notPick + pick) % 1_000_000_007;
}
```

---

### Tier 2: Top-Down Memoization
* Time Complexity: `O(n * K)`
* Space Complexity: `O(n * K)` table + `O(n)` call stack

```java
public int countSubsetsMemo(int[] arr, int K) {
    int n = arr.length;
    int[][] memo = new int[n][K + 1];
    for (int[] row : memo) Arrays.fill(row, -1);
    return memoHelper(n - 1, K, arr, memo);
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
* Time Complexity: `O(n * K)`
* Space Complexity: `O(n * K)`

```java
public int countSubsetsTab(int[] arr, int K) {
    int n = arr.length, MOD = 1_000_000_007;
    int[][] dp = new int[n][K + 1];

    if (arr[0] == 0) {
        dp[0][0] = 2;
    } else {
        dp[0][0] = 1;
        if (arr[0] <= K) dp[0][arr[0]] = 1;
    }

    for (int ind = 1; ind < n; ind++) {
        for (int t = 0; t <= K; t++) {
            int notPick = dp[ind - 1][t];
            int pick = (arr[ind] <= t) ? dp[ind - 1][t - arr[ind]] : 0;
            dp[ind][t] = (notPick + pick) % MOD;
        }
    }

    return dp[n - 1][K];
}
```

---

### Tier 4: Space-Optimized 2 Rows (`prev` & `curr`)
* Time Complexity: `O(n * K)`
* Space Complexity: `O(K)`
* This is the user's implementation.

```java
public int countSubsetsTwoRows(int[] arr, int K) {
    int MOD = 1_000_000_007;
    int[] dp = new int[K + 1];

    dp[0] = 1;
    if (arr[0] <= K) dp[arr[0]] = (dp[arr[0]] + 1) % MOD;

    for (int i = 1; i < arr.length; i++) {
        int[] curr = new int[K + 1];
        for (int t = 0; t <= K; t++) {
            int notTake = dp[t];
            int take = (arr[i] <= t) ? dp[t - arr[i]] : 0;
            curr[t] = (take + notTake) % MOD;
        }
        dp = curr;
    }

    return dp[K];
}
```

---

### Tier 5: Single 1D Array Backwards Traversal (Staff / Senior Flex)
* Time Complexity: `O(n * K)`
* Space Complexity: `O(K)` with **only 1 single array**!
* **Why it handles 0 seamlessly:**
  When `num == 0`, `t` loops from `K` down to `0`.
  For every `t`: `dp[t] = (dp[t] + dp[t - 0]) = 2 * dp[t]`.
  Every single reachable subset count is automatically doubled!

```java
public int countSubsets1D(int[] arr, int K) {
    int MOD = 1_000_000_007;
    int[] dp = new int[K + 1];
    dp[0] = 1;

    for (int num : arr) {
        for (int t = K; t >= num; t--) {
            dp[t] = (dp[t] + dp[t - num]) % MOD;
        }
    }

    return dp[K];
}
```

---

### Tier 6: Mathematical Zero-Factoring (Interview Favorite)
* Decouple the zero-handling from the DP logic:
  1. Run 1D DP on non-zero elements only (`arr[i] > 0`).
  2. Multiply final answer by `2^z % MOD`.
* Eliminates all zero base-case ambiguity.

```java
public int countSubsetsZeroFactoring(int[] arr, int K) {
    int MOD = 1_000_000_007;
    int zeroCount = 0;
    List<Integer> positives = new ArrayList<>();
    for (int num : arr) {
        if (num == 0) zeroCount++;
        else positives.add(num);
    }

    int[] dp = new int[K + 1];
    dp[0] = 1;

    for (int num : positives) {
        for (int t = K; t >= num; t--) {
            dp[t] = (dp[t] + dp[t - num]) % MOD;
        }
    }

    long ways = dp[K];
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

## 6. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Extra Allocations | Zero Hazard Handling | Practical Interview Verdict |
|---|---|---|---|---|---|
| **1. Pure Recursion** | O(2^n) | O(n) | Stack frames | Clean with `ind < 0` | Mental baseline only |
| **2. Top-Down Memoization** | O(n * K) | O(n * K) | 1 2D array + stack | Requires `ind == 0` checks | Good for sparse target spaces |
| **3. Bottom-Up 2D Tabulation** | O(n * K) | O(n * K) | 1 2D array | Explicit row 0 base cases | Standard textbook answer |
| **4. Space-Optimized (2 Rows)** | O(n * K) | O(K) | 1 array per item | Handled via `t = 0` loop | User's solution (Solid pass) |
| **5. Space-Optimized (1D Backwards)** | **O(n * K)** | **O(K)** | **1 array total** | **Naturally doubles when num=0** | 💎 **Optimal Senior Choice** |
| **6. Zero-Factoring** | **O(n * K + log z)** | **O(K)** | **1 array total** | **Completely mathematically isolated** | 🚀 **Interviewer Favorite** |

---

## 7. Subtle Pitfalls & Edge Cases

1. **The `0` Element Doubling Trap:**
   If target is `0` and array is `[0, 0]`, the answer is **4** (`{}`, `{0}`, `{0}`, `{0, 0}`), NOT 1.
2. **Modulo Arithmetic:**
   Subsets count grows as `2^n`. For `n = 100`, counts exceed `long` limits. Always apply `% 1_000_000_007` at each addition:
   ```java
   curr[t] = (take + notTake) % MOD;
   ```
3. **Inner Loop Direction in 1D DP:**
   Must iterate **right-to-left** (`t = K` down to `num`).
   If you iterate left-to-right (`t = num` up to `K`), the same element will be counted multiple times (Unbounded Knapsack / Coin Change II behavior).

---

## 8. Extension: What If Elements Can Be Negative? (Data Structure Trade-Offs)

When array elements can be negative, running subset sums can drop below zero (e.g. `sum = -15`).
In Java, arrays cannot have negative indices (`dp[-15]` throws `ArrayIndexOutOfBoundsException`).

How do we represent negative state spaces? There are **two primary data structure paradigms**:

---

### Option A: Primitive `int[]` with an OFFSET (Fastest & Most Common)

If the sum of all elements is bounded (e.g., total absolute sum <= 100,000), you **still use a primitive `int[]`**, but you shift every sum by an **`offset`**.

#### The Mathematical Coordinate Shift:
```text
minSum = sum of all negative elements in arr  (e.g., -20)
maxSum = sum of all positive elements in arr  (e.g., +30)
offset = Math.abs(minSum)                    (here, 20)

actual_index = current_sum + offset
```

Every sum in `[minSum, maxSum]` maps to a non-negative index in `[0, maxSum - minSum]`:
* `Sum = -20  ===>  Index = -20 + 20 = 0`
* `Sum =   0  ===>  Index =   0 + 20 = 20`
* `Sum = +30  ===>  Index =  30 + 20 = 50`

Total array size needed:
```text
size = maxSum - minSum + 1
```

#### Code Implementation (Offset Array):
```java
public int countSubsetsWithNegativesOffset(int[] arr, int K) {
    int minSum = 0, maxSum = 0;
    for (int num : arr) {
        if (num < 0) minSum += num;
        else maxSum += num;
    }

    // Target K is impossible if it falls outside achievable bounds
    if (K < minSum || K > maxSum) return 0;

    int offset = Math.abs(minSum);
    int totalRange = maxSum - minSum + 1;
    int[] dp = new int[totalRange];

    // Base case: Empty set has sum = 0 -> maps to index 'offset'
    dp[offset] = 1;

    for (int num : arr) {
        int[] next = new int[totalRange];
        for (int sum = minSum; sum <= maxSum; sum++) {
            int currentIdx = sum + offset;
            if (dp[currentIdx] == 0) continue;

            // Choice 1: Do not pick current element
            next[currentIdx] = (next[currentIdx] + dp[currentIdx]) % MOD;

            // Choice 2: Pick current element
            int newSum = sum + num;
            if (newSum >= minSum && newSum <= maxSum) {
                int newIdx = newSum + offset;
                next[newIdx] = (next[newIdx] + dp[currentIdx]) % MOD;
            }
        }
        dp = next;
    }

    return dp[K + offset];
}
```
* **Time Complexity:** `O(n * (maxSum - minSum))`
* **Space Complexity:** `O(maxSum - minSum)`
* **Pros:** Blazing fast cache locality, zero object allocation overhead, exact `O(1)` index access.
* **Standard LeetCode Reference:** **LeetCode 494 (Target Sum)**.

---

### Option B: `Map<Integer, Integer>` / `HashMap` (For Sparse / Dynamic Ranges)

If intermediate sums are sparse, or computing `maxSum - minSum` produces an array that is too large, use a **`HashMap`**:
* **Key:** The achievable `sum` (can be negative, 0, or positive natively).
* **Value:** The number of `ways` to form that sum.

#### Code Implementation (HashMap DP):
```java
public int countSubsetsWithNegativesMap(int[] arr, int K) {
    Map<Integer, Integer> dp = new HashMap<>();
    dp.put(0, 1); // Empty set gives sum 0 in 1 way

    for (int num : arr) {
        // Start with existing ways (not pick current num)
        Map<Integer, Integer> next = new HashMap<>(dp);

        for (Map.Entry<Integer, Integer> entry : dp.entrySet()) {
            int prevSum = entry.getKey();
            int ways = entry.getValue();

            int newSum = prevSum + num;
            next.put(newSum, (next.getOrDefault(newSum, 0) + ways) % MOD);
        }
        dp = next;
    }

    return dp.getOrDefault(K, 0);
}
```
* **Time Complexity:** `O(n * unique_sums)`
* **Space Complexity:** `O(unique_sums)`
* **Pros:** Keys naturally support negative numbers; zero offset math; only stores reachable states.
* **Cons:** Slower than flat arrays due to hash collision checks, hashing, and `Integer` autoboxing overhead.

---

### Option C: What if `n <= 35` and Values are Huge (e.g. `10^7`)?

If values can be `+/- 10^7`, both the array (MLE) and HashMap (MLE/TLE) fail because there are too many unique sums.
* **The Solution:** **Meet in the Middle + Binary Search** (the exact technique used in LeetCode 2035).

---

### Decision Matrix: When to Use Which Data Structure

| Constraints | Range of Sums | Recommended Data Structure | Why |
|---|---|---|---|
| Non-negative elements (`arr[i] >= 0`) | `totalSum <= 10^5` | Primitive `int[K + 1]` | Simplest, 1D backwards loop |
| Negative elements, bounded sum | `maxSum - minSum <= 10^5` | **Primitive `int[]` with `offset`** | Cache friendly, `O(1)` access, 0 garbage collection |
| Negative elements, sparse sums | `unique_sums <= 10^4` | **`HashMap<Integer, Integer>`** | Handles negatives naturally without bounds math |
| Negative elements, massive values (`10^7`) | `n <= 35` | **Meet in the Middle** | Halves `2^n` search space; DP is impossible |

---

### Critical Interview Distinction: Subset Sum vs Subarray Sum

Interviewers frequently use negative numbers to test if a candidate understands the difference between subsequences and subarrays:

```text
+-------------------------------------------------------------------------------+
| Problem Type          | Constraint           | Optimal Algorithm & Data Struc |
|-----------------------|----------------------|--------------------------------|
| Count Subsets Sum = K | Any elements         | Knapsack DP (Offset int[] / Map)|
| (Subsequences)        | (Non-contiguous)     | Time: O(n * sumRange)          |
|-----------------------|----------------------|--------------------------------|
| Count Subarrays Sum=K | Contiguous elements  | Prefix Sum + HashMap (LC 560)  |
| (Subarrays)           | (Must be adjacent)   | Time: O(n) Time, O(n) Space    |
+-------------------------------------------------------------------------------+
```
* **Never use Knapsack DP for contiguous subarrays.**
* **Never use simple sliding window for subarrays if numbers can be negative** (the window sum is no longer monotonic — use Prefix Sum + HashMap instead!).

