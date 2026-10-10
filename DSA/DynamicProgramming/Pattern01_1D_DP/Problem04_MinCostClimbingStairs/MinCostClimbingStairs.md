# Problem 04: Min Cost Climbing Stairs (LeetCode 746 - Easy)

---

## 1. Problem Statement & Rules

You are given an integer array `cost` where `cost[i]` is the cost of the `i`-th step on a staircase. Once you pay the cost, you can either climb **one** or **two** steps.

You can either start from the step with index `0`, or the step with index `1`.

Return the **minimum cost to reach the top of the floor**.

### Constraints
- `2 <= cost.length <= 1000`
- `0 <= cost[i] <= 999`

### Examples

| Example | Input `cost` | Output | Optimal Path & Explanation |
|---|---|:---:|---|
| **Ex 1** | `[10, 15, 20]` | **`15`** | Start at index 1, pay 15, and take 2 steps to reach the top. Total cost = 15. |
| **Ex 2** | `[1, 100, 1, 1, 1, 100, 1, 1, 100, 1]` | **`6`** | Start at index 0: pay 1 -> jump to 2 -> pay 1 -> jump to 4 -> pay 1 -> jump to 6 -> pay 1 -> jump to 7 -> pay 1 -> jump to 9 -> pay 1 -> reach top. Total = 1 + 1 + 1 + 1 + 1 + 1 = 6. |

---

## 2. Core Mental Model & Algorithmic Mechanics

### 1. Where is the "Top of the Floor"?
A common beginner trap is confusing index `n - 1` with the top of the floor.  
If `cost.length = n`:
- The stairs are at indices `0, 1, 2, ..., n - 1`.
- The **"top of the floor"** is at **index `n`**!
- You can step onto index `n` either from:
  1. Step `n - 1` (by taking a 1-step leap)
  2. Step `n - 2` (by taking a 2-step leap)

```text
Staircase:
               [ TOP (Floor n) ]  <-- Goal! (Free to stand on)
                  /         \
         1-step  /           \  2-steps
                v             v
          [ Step n - 1 ]  [ Step n - 2 ]  (Pay cost[n-1] or cost[n-2] to leave)
                │             │
               ...           ...
             [ Step 1 ]    [ Step 0 ]     (Free to START at index 0 or 1)
```

### 2. The Recurrence Relation (Landing-Based State Definition)

Let `dp[i]` represent the **minimum cost to reach step `i`**.

To land on step `i`, you must come from either:
- Step `i - 1` (accumulated cost `dp[i - 1]`, plus paying `cost[i - 1]` to jump from it).
- Step `i - 2` (accumulated cost `dp[i - 2]`, plus paying `cost[i - 2]` to jump from it).

```text
dp[i] = min( dp[i - 1] + cost[i - 1], dp[i - 2] + cost[i - 2] )
```

### 3. Base Cases
Since the problem states: *"You can start from step 0 or step 1"*, you can begin standing on either step for **free** (you only pay when you *leave* that step):
```text
dp[0] = 0
dp[1] = 0
```
Target answer: `dp[n]` (where `n = cost.length`).

---

## 3. The 4-Stage Dynamic Programming Evolution

The user submitted an optimal progression covering all 4 standard paradigms of dynamic programming:

```text
                       Stage 1: Pure Recursion (O(2^n) Time, O(n) Call Stack)
                                          │
                                          ▼
                    Stage 2: Top-Down Memoization (O(n) Time, O(n) Space)
                                          │
                                          ▼
                    Stage 3: Bottom-Up Tabulation (O(n) Time, O(n) Space)
                                          │
                                          ▼
                Stage 4: Rolling Variables Space Optimization (O(n) Time, O(1) Space)
```

---

### Stage 1: Pure Recursion (Brute-Force Decision Tree)

```java
// Time Complexity:  O(2^n) - Exponential branching
// Space Complexity: O(n) call stack
public int minCostClimbingStairs(int[] cost) {
    return minHelper(cost.length, cost);
}

public int minHelper(int index, int[] cost) {
    if (index <= 1) return 0; // Base cases: step 0 or step 1 cost 0 to reach

    return Math.min(
        cost[index - 1] + minHelper(index - 1, cost),
        cost[index - 2] + minHelper(index - 2, cost)
    );
}
```

* **Why it times out (TLE):** Subproblems `minHelper(index - 1)` and `minHelper(index - 2)` overlap heavily. For `n = 40`, `2^40` exceeds `10^12` operations.

---

### Stage 2: Top-Down Memoization (Cached Recursion)

```java
// Time Complexity:  O(n)
// Space Complexity: O(n) memo array + O(n) call stack
public int minCostClimbingStairs(int[] cost) {
    int[] dp = new int[cost.length + 1];
    Arrays.fill(dp, -1);
    return minHelper(cost.length, cost, dp);
}

public int minHelper(int index, int[] cost, int[] dp) {
    if (index <= 1) return 0;
    if (dp[index] != -1) return dp[index];

    return dp[index] = Math.min(
        cost[index - 1] + minHelper(index - 1, cost, dp),
        cost[index - 2] + minHelper(index - 2, cost, dp)
    );
}
```

* **Why it works:** Every index `0` to `n` is solved exactly once. Subsequent calls resolve in `O(1)` from `dp[index]`.

---

### Stage 3: Bottom-Up Tabulation (Iterative Table)

```java
// Time Complexity:  O(n)
// Space Complexity: O(n) table
public int minCostClimbingStairs(int[] cost) {
    int n = cost.length;
    int[] dp = new int[n + 1];
    dp[0] = 0;
    dp[1] = 0;

    for (int i = 2; i <= n; i++) {
        dp[i] = Math.min(
            dp[i - 1] + cost[i - 1],
            dp[i - 2] + cost[i - 2]
        );
    }

    return dp[n];
}
```

* **Advantage:** Eliminates recursive call stack frames and function call overhead. Fills states iteratively from `i = 2` to `n`.

---

### Stage 4: Rolling Variables Space Optimization (O(1) Memory)

Notice the transition dependency:
```text
dp[i] = min( prev1 + cost[i - 1], prev2 + cost[i - 2] )
```
To calculate `curr = dp[i]`, we only need:
- `prev1 = dp[i - 1]`
- `prev2 = dp[i - 2]`

We can discard the rest of the array and maintain two rolling integer variables:

```java
// Time Complexity:  O(n)
// Space Complexity: O(1) Auxiliary Space
public int minCostClimbingStairs(int[] cost) {
    int prev2 = 0; // dp[0]
    int prev1 = 0; // dp[1]

    for (int i = 2; i <= cost.length; i++) {
        int curr = Math.min(
            prev1 + cost[i - 1],
            prev2 + cost[i - 2]
        );
        prev2 = prev1;
        prev1 = curr;
    }

    return prev1;
}
```

---

## 4. Alternative Perspective: Forward DP (Leaving-Based)

In interviews, some candidates prefer formulating the DP by thinking **forward** instead of backward:
- Let `dp[i]` = *Minimum cost to reach the top starting FROM step `i`*.
- Recurrence:
  ```text
  dp[i] = cost[i] + min(dp[i + 1], dp[i + 2])
  ```
- Base Cases:
  ```text
  dp[n - 1] = cost[n - 1]
  dp[n - 2] = cost[n - 2]
  ```
- Target: `min(dp[0], dp[1])`.

```java
public int minCostClimbingStairsForward(int[] cost) {
    int n = cost.length;
    int next2 = cost[n - 1]; // cost to reach top from step n-1
    int next1 = cost[n - 2]; // cost to reach top from step n-2

    for (int i = n - 3; i >= 0; i--) {
        int curr = cost[i] + Math.min(next1, next2);
        next2 = next1;
        next1 = curr;
    }

    return Math.min(next1, next2);
}
```

> [!TIP]
> **Why the User's Backward Approach is Preferred in Interviews:**  
> The user's approach (`dp[0] = 0, dp[1] = 0`) has simpler, cleaner base cases (`0` and `0`) compared to initializing `cost[n - 1]` and `cost[n - 2]`, and directly returns `prev1` without a final `Math.min`.

---

## 5. Comprehensive Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Verdict |
|---|:---:|:---:|---|---|---|
| **Pure Recursion** | `O(2^n)` | `O(n)` stack | Natural starting point | TLE on `n > 40` | Do not submit |
| **Top-Down Memoization** | `O(n)` | `O(n)` memo + stack | Intuitive state transition | Extra memory overhead | Good for explaining recurrence |
| **Bottom-Up Tabulation** | `O(n)` | `O(n)` array | No call stack overflow | Allocates `O(n)` array | Solid intermediate solution |
| **Rolling Variables (User)** | `O(n)` | `O(1)` | Minimalist, 0 heap memory | State history discarded | **Globally Optimal Interview Winner** |
| **In-Place Modification** | `O(n)` | `O(1)` | Reuses `cost` array | Mutates input arguments (anti-pattern) | Avoid (fails concurrent production code) |

---

## 6. Visual Step-by-Step Trace (`cost = [10, 15, 20]`)

```text
Array: cost = [10, 15, 20] (n = 3)
Initial:
  prev2 = dp[0] = 0 (Free to start at 0)
  prev1 = dp[1] = 0 (Free to start at 1)

Step i = 2 (Landing on step 2):
  Option A (From step 1): prev1 + cost[1] = 0 + 15 = 15
  Option B (From step 0): prev2 + cost[0] = 0 + 10 = 10
  curr = min(15, 10) = 10 -> dp[2] = 10
  Update: prev2 = 0, prev1 = 10

Step i = 3 (Landing on Floor 3 - Top!):
  Option A (From step 2): prev1 + cost[2] = 10 + 20 = 30
  Option B (From step 1): prev2 + cost[1] = 0 + 15 = 15
  curr = min(30, 15) = 15 -> dp[3] = 15
  Update: prev2 = 10, prev1 = 15

Final Result: dp[3] = 15 (Start on step 1, pay 15, jump 2 steps to floor).
```

---

## 7. R-D-C-E Interview Evaluation

- **R (Recognized): 10/10** — Instantly identified as a 1D linear recurrence with non-negative costs and 1-or-2-step choices.
- **D (Derived): 10/10** — Accurately defined the state as "cost to reach step `i`", with clean `0, 0` base cases.
- **C (Coded): 10/10** — Wrote all 4 canonical paradigms (Recursion -> Memo -> Tabulation -> Space O(1)) bug-free.
- **E (Explained): 10/10** — Clean variable tracking (`prev1`, `prev2`, `curr`), correct boundary loop `2 <= i <= cost.length`.

**Badge:** 🟢 **Independent / SDE-3 Production Ready**
