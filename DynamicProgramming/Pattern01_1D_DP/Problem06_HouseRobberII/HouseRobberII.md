# Problem 06: House Robber II (LeetCode 213 - Medium)

---

## 1. Problem Statement & Rules

You are a professional robber planning to rob houses along a street. Each house has a certain amount of money stashed. **All houses at this place are arranged in a circle.**

That means the **first house is the neighbor of the last one**. Meanwhile, adjacent houses have a security system connected, and **it will automatically contact the police if two adjacent houses were broken into on the same night**.

Given an integer array `nums` representing the amount of money of each house, return the **maximum amount of money you can rob tonight without alerting the police**.

---

### Constraints
- $1 \le \text{nums.length} \le 100$
- $0 \le \text{nums}[i] \le 1000$

---

### Circular Neighborhood Topology

```
                  House 0 ($nums[0])
                    /            \
                   /              \
         House n-1 ($nums[n-1])   House 1 ($nums[1])
                 |                  |
         House n-2 ($nums[n-2])   House 2 ($nums[2])
                   \              /
                    \            /
                      House ... 
```

> [!CAUTION]
> **The Circular Barrier:**  
> In standard [House Robber I](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem05_HouseRobber/HouseRobber.md), House `0` and House `n - 1` are on opposite ends of a linear street and could both be robbed freely (e.g. `[100, 1, 1, 100]` yields $100 + 100 = 200$).  
> In **House Robber II**, House `0` and House `n - 1` are **direct neighbors**! They can **NEVER** both be broken into on the same night.

---

### Examples

| Example | Input `nums` | Output | Optimal Robbery Plan | Circular Conflict Avoided |
|---|---|---|---|---|
| **Ex 1** | `[2, 3, 2]` | **`3`** | Rob house 1 ($3) | House 0 ($2) & House 2 ($2) are neighbors; cannot rob both. |
| **Ex 2** | `[1, 2, 3, 1]` | **`4`** | Rob house 0 ($1) & house 2 ($3) $\implies 4$ | House 0 ($1) & house 3 ($1) cannot both be robbed. |
| **Ex 3** | `[1, 2, 3]` | **`3`** | Rob house 2 ($3) | Triangle configuration ($n = 3$); at most 1 house can be robbed. |
| **Ex 4** | `[100, 1, 1, 100]` | **`101`** | Rob house 0 ($100) & house 2 ($1) | In linear, loot is 200. In circle, cannot pick both 100s! |
| **Ex 5** | `[2, 1, 1, 2]` | **`3`** | Rob house 0 ($2) & house 2 ($1) | In linear, double skip gives 4. In circle, indices 0 & 3 are adjacent! |

---

## 2. Core Mental Model & Algorithmic Insights

### 1. The Circle-to-Line Reduction (Canonical Interview Mental Model)

How do we eliminate a circular dependency in dynamic programming?  
We unwrap the cycle by identifying **mutually exclusive and exhaustive cases**:

Because House $0$ and House $n - 1$ are adjacent, **any valid optimal robbery must satisfy at least one of these two conditions**:
1. **Case A: House $n - 1$ is NOT robbed.**  
   If House $n - 1$ is omitted from consideration, House $0$ has no circular conflict! We can freely solve the linear subproblem over indices:
   $$\text{Range } [0 \dots n - 2]$$
2. **Case B: House $0$ is NOT robbed.**  
   If House $0$ is omitted from consideration, House $n - 1$ has no circular conflict! We can freely solve the linear subproblem over indices:
   $$\text{Range } [1 \dots n - 1]$$

```
Full Circle: [House 0, House 1, House 2, ..., House n-2, House n-1]
                   ▲                                       ▲
                   └────────── Adjacent Conflict ──────────┘

Case A (Exclude House n-1):
[House 0, House 1, House 2, ..., House n-2]   --> Standard Linear House Robber I

Case B (Exclude House 0):
[House 1, House 2, ..., House n-2, House n-1] --> Standard Linear House Robber I
```

> [!NOTE]
> **What if NEITHER House $0$ nor House $n - 1$ is robbed?**  
> Such a robbery plan only picks houses from `1 .. n - 2`.  
> Notice that `1 .. n - 2` is a subset of **both** Case A (`0 .. n - 2`) and Case B (`1 .. n - 1`).  
> Therefore, taking $\max(\text{Case A}, \text{Case B})$ is **strictly exhaustive and complete**!

$$\text{Answer} = \begin{cases} \text{nums}[0] & \text{if } n = 1 \\ \max\big(\text{nums}[0], \text{nums}[1]\big) & \text{if } n = 2 \\ \max\Big(\text{robLinear}(0, n - 2),\; \text{robLinear}(1, n - 1)\Big) & \text{if } n \ge 3 \end{cases}$$

---

### 2. The User's Creative Formulation: Unified Dual-State DP

Instead of running two independent linear passes, the user designed a state machine that tracks the status of House $0$ as a second dimension:

- **State Representation:**
  - $dp[i][1]$: Maximum loot from houses $0 \dots i$ where House $0$ is **ALLOWED** to be robbed.
  - $dp[i][0]$: Maximum loot from houses $0 \dots i$ where House $0$ is **FORBIDDEN** to be robbed.

- **Transitions for $i < n - 1$ (Intermediate Houses):**
  - **Not Robbing House $i$:**
    $$dp[i][1] = dp[i - 1][1]$$
    $$dp[i][0] = dp[i - 1][0]$$
  - **Robbing House $i$:**
    $$dp[i][1] = \text{nums}[i] + dp[i - 2][1]$$
    $$dp[i][0] = \text{nums}[i] + dp[i - 2][0]$$

- **The Boundary at $i = n - 1$ (The Circular Collision Point):**
  When evaluating whether to rob the final house $n - 1$:
  - If we **rob house $n - 1$**, House $0$ **MUST NOT** be robbed!
    $$\text{pick} = \text{nums}[n - 1] + dp[n - 3][0] \quad (\text{forced to take the state where house 0 was forbidden!})$$
  - If we **skip house $n - 1$**, House $0$ was permitted:
    $$\text{notPick} = dp[n - 2][1]$$
  - The final answer is:
    $$dp[n - 1][1] = \max\Big(dp[n - 2][1],\; \text{nums}[n - 1] + dp[n - 3][0]\Big)$$

Notice that $dp[n - 2][1]$ corresponds exactly to **Case A** (`0 .. n - 2`), and $\text{nums}[n - 1] + dp[n - 3][0]$ corresponds to picking house $n - 1$ in **Case B** (`1 .. n - 1`)!

---

## 3. Deep Walkthrough of User's Solution & Evolution

The user submitted an exceptional progression across all 3 DP paradigms:

```
                  Sol 1: Dual-State Recursion (canPickZero flag)
                                       │
                                       ▼
                  Sol 2: Top-Down Memoization (dp[n][2] table)
                                       │
                                       ▼
                  Sol 3: Bottom-Up Tabulation (dp[n][2] table)
                                       │
                                       ▼
               [Optimization]: Rolling 4 Variables (O(1) Space)
```

### Analysis of User's Sol 3 (Tabulation)

```java
public int rob(int[] nums) {
    int n = nums.length;
    int[][] dp = new int[n][2];

    // Base case: idx = 0
    dp[0][1] = nums[0]; // house 0 allowed
    dp[0][0] = 0;       // house 0 forbidden

    if (n == 1) return dp[0][1];

    // Base case: idx = 1
    dp[1][1] = Math.max(nums[0], nums[1]);
    dp[1][0] = nums[1];

    for (int idx = 2; idx < n; idx++) {
        int notPickTrue = dp[idx - 1][1];
        int notPickFalse = dp[idx - 1][0];

        int pickTrue;
        int pickFalse;

        if (idx == n - 1) {
            // Picking last house means house 0 cannot be picked
            pickTrue = nums[idx] + dp[idx - 2][0];
            pickFalse = nums[idx] + dp[idx - 2][0];
        } else {
            pickTrue = nums[idx] + dp[idx - 2][1];
            pickFalse = nums[idx] + dp[idx - 2][0];
        }

        dp[idx][1] = Math.max(notPickTrue, pickTrue);
        dp[idx][0] = Math.max(notPickFalse, pickFalse);
    }

    return dp[n - 1][1];
}
```

### Invariant & Correctness Proof
1. **Base Cases:**
   - For $idx = 0$: If house 0 is allowed, $dp[0][1] = \text{nums}[0]$. If forbidden, $dp[0][0] = 0$.
   - For $idx = 1$: If house 0 is allowed, we choose between house 0 and house 1 $\implies \max(nums[0], nums[1])$. If forbidden, we can only take house 1 $\implies nums[1]$.
2. **Inductive Step:**
   - At each intermediate house $idx < n - 1$, the transitions preserve whether house 0 was eligible.
   - At the final house $idx = n - 1$, robbing it forces the loot from $idx - 2$ to come from $dp[idx - 2][0]$ (where house 0 was strictly excluded).
   - Therefore, no execution path can rob both house 0 and house $n - 1$.

---

## 4. Subtle Pitfalls & Edge Cases

### 1. Small Array Boundaries ($n = 1, 2, 3$)

| Length $n$ | Circle Structure | Behavior | Code Handling |
|---|---|---|---|
| **$n = 1$** | Single house `[10]` | Only 1 house exists; it has no neighbor to conflict with. Return `nums[0]`. | `if (n == 1) return nums[0];` |
| **$n = 2$** | Two houses `[1, 2]` | House 0 and House 1 are adjacent from both left and right! Can only rob 1 house. | `Math.max(nums[0], nums[1])` |
| **$n = 3$** | Triangle `[2, 3, 2]` | Every house is adjacent to both other houses. Can rob at most 1 house. | $\max(nums[0], nums[1], nums[2])$ |

### 2. The Endpoint Dilemma: `[100, 1, 1, 100]`
- In **Linear House Robber 1**: Rob house 0 and house 3 $\implies 100 + 100 = 200$.
- In **Circular House Robber 2**: House 0 and house 3 are adjacent!
  - Case A (exclude house 3): `[100, 1, 1]` $\implies$ rob 0 and 2: $100 + 1 = 101$.
  - Case B (exclude house 0): `[1, 1, 100]` $\implies$ rob 1 and 3: $1 + 100 = 101$.
  - Result: $\max(101, 101) = \mathbf{101}$.

### 3. The Double Skip Trap in Circles: `[2, 1, 1, 2]`
- In linear House Robber 1, the robber skips two consecutive middle houses to rob both 2s: indices 0 and 3 $\implies 2 + 2 = 4$.
- In a circle of length 4, house 0 and house 3 are adjacent! The independent sets of size 2 are $\{0, 2\}$ and $\{1, 3\}$, both giving $2 + 1 = \mathbf{3}$.

---

## 5. Visual Step-by-Step Execution Trace

Let us trace `nums = [1, 2, 3, 1]` ($n = 4$):

```
Circle:  House 0 ($1) --- House 1 ($2)
              |                |
         House 3 ($1) --- House 2 ($3)
```

### Subproblem A: Exclude House 3 (Range `[0 .. 2]`: `[1, 2, 3]`)
```
-----------------------------------------------------------------------------
Step | House | Option Rob (nums[i] + prev2) | Option Skip (prev1) | Choice | dp
-----------------------------------------------------------------------------
i=0  |  $1   | nums[0] = $1                 | -                   | Rob    | 1
i=1  |  $2   | nums[1] = $2                 | prev1 = $1          | Rob    | 2
i=2  |  $3   | 3 + prev2(1) = $4            | prev1 = $2          | Rob    | 4
-----------------------------------------------------------------------------
=> Subproblem A Max Loot: $4  (Robbed Houses: [0, 2])
```

### Subproblem B: Exclude House 0 (Range `[1 .. 3]`: `[2, 3, 1]`)
```
-----------------------------------------------------------------------------
Step | House | Option Rob (nums[i] + prev2) | Option Skip (prev1) | Choice | dp
-----------------------------------------------------------------------------
i=1  |  $2   | nums[1] = $2                 | -                   | Rob    | 2
i=2  |  $3   | nums[2] = $3                 | prev1 = $2          | Rob    | 3
i=3  |  $1   | 1 + prev2(2) = $3            | prev1 = $3          | Tie    | 3
-----------------------------------------------------------------------------
=> Subproblem B Max Loot: $3  (Robbed Houses: [2])
```

### Final Resolution:
$$\text{Final Max} = \max(\text{Subproblem A}, \text{Subproblem B}) = \max(4, 3) = \mathbf{4}$$
Optimal houses robbed: **`[0, 2]`** with values **`$1 + $3 = $4`**.

---

## 6. All Implementations Side-by-Side

### Approach 1: Canonical 2-Pass Linear Space-Optimized (**Globally Optimal for Interviews**)
```java
public class Solution {
    public int rob(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        if (n == 1) return nums[0];
        if (n == 2) return Math.max(nums[0], nums[1]);

        return Math.max(robLinear(nums, 0, n - 2), robLinear(nums, 1, n - 1));
    }

    private int robLinear(int[] nums, int start, int end) {
        int prev2 = 0;
        int prev1 = 0;

        for (int i = start; i <= end; i++) {
            int curr = Math.max(prev1, nums[i] + prev2);
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }
}
```

### Approach 2: User's Dual-State Tabulation
```java
public int rob(int[] nums) {
    int n = nums.length;
    int[][] dp = new int[n][2];

    dp[0][1] = nums[0];
    dp[0][0] = 0;

    if (n == 1) return dp[0][1];

    dp[1][1] = Math.max(nums[0], nums[1]);
    dp[1][0] = nums[1];

    for (int idx = 2; idx < n; idx++) {
        int notPickTrue = dp[idx - 1][1];
        int notPickFalse = dp[idx - 1][0];

        int pickTrue = (idx == n - 1) ? (nums[idx] + dp[idx - 2][0]) : (nums[idx] + dp[idx - 2][1]);
        int pickFalse = nums[idx] + dp[idx - 2][0];

        dp[idx][1] = Math.max(notPickTrue, pickTrue);
        dp[idx][0] = Math.max(notPickFalse, pickFalse);
    }

    return dp[n - 1][1];
}
```

### Approach 3: Space-Optimized Dual-State (4 Rolling Variables)
```java
public int robDualStateSpaceOptimized(int[] nums) {
    int n = nums.length;
    if (n == 1) return nums[0];
    if (n == 2) return Math.max(nums[0], nums[1]);

    int prev2True = nums[0], prev2False = 0;
    int prev1True = Math.max(nums[0], nums[1]), prev1False = nums[1];

    for (int idx = 2; idx < n; idx++) {
        int pickTrue = (idx == n - 1) ? (nums[idx] + prev2False) : (nums[idx] + prev2True);
        int pickFalse = nums[idx] + prev2False;

        int currTrue = Math.max(prev1True, pickTrue);
        int currFalse = Math.max(prev1False, pickFalse);

        prev2True = prev1True;
        prev2False = prev1False;
        prev1True = currTrue;
        prev1False = currFalse;
    }

    return prev1True;
}
```

---

## 7. Path Reconstruction (Recovering Robbed Houses in a Circle)

To report the actual houses robbed, we reconstruct both ranges using backward dynamic programming and return the plan that yields greater loot:

```java
public static RobResult robWithReconstruction(int[] nums) {
    int n = nums.length;
    if (n == 1) return new RobResult(nums[0], "[0 .. 0]", List.of(0));
    if (n == 2) {
        int best = nums[0] >= nums[1] ? 0 : 1;
        return new RobResult(nums[best], "[" + best + " .. " + best + "]", List.of(best));
    }

    RobRangeResult resA = reconstructRange(nums, 0, n - 2);
    RobRangeResult resB = reconstructRange(nums, 1, n - 1);

    if (resA.maxLoot >= resB.maxLoot) {
        return new RobResult(resA.maxLoot, String.format("Range [0 .. %d] (House %d locked out)", n - 2, n - 1), resA.houses);
    } else {
        return new RobResult(resB.maxLoot, String.format("Range [1 .. %d] (House 0 locked out)", n - 1), resB.houses);
    }
}
```

---

## 8. Comprehensive Complexity & Trade-off Comparison

| Approach | Time Complexity | Space Complexity | Passes | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|---|
| **1. Dual-State Recursion** | $O(2^n)$ | $O(n)$ stack | 1 | Natural intuitive derivation from choices. | Exponential TLE; duplicates. | Whiteboard conceptual proof only. |
| **2. Dual-State Memoization** | $O(n)$ | $O(n)$ table + stack | 1 | Caches reachable states directly. | Call stack recursion overhead. | Good conceptual transition. |
| **3. Dual-State Tabulation** | $O(n)$ | $O(n)$ table | 1 | Solves circular problem in a **single pass**! | Uses $2n$ table; slightly complex boundary check at $n-1$. | Demonstrates strong state modeling. |
| **4. Dual-State Space-Optimized** | $O(n)$ | $\mathbf{O(1)}$ (4 vars) | 1 | Single-pass $O(1)$ memory. | 4 variables to track and update. | Highly impressive algorithmic display. |
| **5. Canonical 2-Pass Linear** | $O(n)$ ($2n - 2$ ops) | $\mathbf{O(1)}$ (2 vars) | 2 | **Easiest to explain; reuses House Robber 1 code verbatim; cleanest code.** | Runs 2 small loops instead of 1. | 🏆 **Gold Standard for Interviews.** |
| **6. Reconstruction Backtracker** | $O(n)$ | $O(n)$ table | 2 | Returns exact indices of houses robbed. | Requires keeping table for range. | Essential for follow-up questions. |

---

## 9. High-Yield Interview Follow-Up Questions

### Follow-Up 1: What if Houses Are Arranged in an Arbitrary Graph (Not Just a Circle)?
- **Problem:** Finding the maximum weight independent set on a general graph.
- **Complexity:** This is the **Maximum Weight Independent Set (MWIS)** problem, which is **NP-hard** on arbitrary graphs!
- **Special Cases:**
  - **Trees:** Solvable in $O(V)$ using Tree DP ([House Robber III / LeetCode 337](https://leetcode.com/problems/house-robber-iii/)).
  - **Bipartite Graphs:** Solvable in polynomial time using min-cut / max-flow.
  - **Interval / Chordal Graphs:** Solvable with greedy algorithms or DP.

### Follow-Up 2: What if Robbing a House Locks Out $k$ Adjacent Houses on Either Side in the Circle?
- If adjacent separation requires distance $> k$:
  - Transition becomes: $\text{choice} = \text{nums}[i] + dp[i - (k + 1)]$.
  - In a circle, house 0 conflicts with the last $k$ houses. We split the circle into $k + 1$ linear subproblems fixing which starting house in $\{0, 1, \dots, k\}$ is chosen or skipped!

### Follow-Up 3: What if House Values Can Be Negative?
- If houses have negative cash (a debt or trap):
  - In linear House Robber, we can choose to rob **no houses at all** $\implies$ floor at 0.
  - If we must rob at least one house, the answer is $\max(\dots)$ with base case initializing to $-\infty$ rather than 0.

---

## 10. Java Verification Test Suite
The full test suite with all implementations, step-by-step visual trace, and 15 rigorous test cases is available at:
👉 [`HouseRobberII.java`](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem06_HouseRobberII/HouseRobberII.java)
