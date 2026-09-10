# Problem 05: House Robber (LeetCode 198 - Medium)

---

## 1. Problem Statement & Rules

You are a professional robber planning to rob houses along a street. Each house has a certain amount of money stashed. 

Adjacent houses have security systems connected, and **it will automatically contact the police if two adjacent houses were broken into on the same night**.

Given an integer array `nums` representing the amount of money in each house, return the **maximum amount of money you can rob tonight without alerting the police**.

### Constraints
- $1 \le \text{nums.length} \le 100$
- $0 \le \text{nums}[i] \le 400$

### Examples

| Example | Input `nums` | Output | Optimal Robbery Plan (0-indexed) |
|---|---|---|---|
| **Ex 1** | `[1, 2, 3, 1]` | **`4`** | Rob house 0 ($1) and house 2 ($3) $\implies 1 + 3 = 4$. |
| **Ex 2** | `[2, 7, 9, 3, 1]` | **`12`** | Rob house 0 ($2), house 2 ($9), and house 4 ($1) $\implies 2 + 9 + 1 = 12$. |
| **Ex 3** | `[2, 1, 1, 2]` | **`4`** | Rob house 0 ($2) and house 3 ($2) $\implies 2 + 2 = 4$ *(Skips two adjacent houses in the middle!)* |

---

## 2. Core Mental Model & Algorithmic Insights

### 1. The "Pick vs. Not-Pick" Choice at House $i$
At every house $i$, the robber has exactly two mutually exclusive choices:

```
                            House i (nums[i])
                               /         \
                              /           \
                 Choice A: ROB             Choice B: SKIP
                 (Take nums[i])            (Leave nums[i])
                       |                         |
            House i - 1 is FORBIDDEN     House i - 1 is ELIGIBLE
                       |                         |
              Can only add loot          Max loot is whatever
             from houses up to i - 2    was optimal up to i - 1
                       |                         |
            Loot = nums[i] + dp[i - 2]       Loot = dp[i - 1]
```

### 2. The Recurrence Relation
Defining $dp[i]$ as the **maximum money obtainable considering houses $0$ through $i$**:

$$dp[i] = \max \Big( dp[i - 1],\; \text{nums}[i] + dp[i - 2] \Big)$$

- **Option 1 (Skip house $i$):** If we do not rob house $i$, the best we can do is the maximum amount robbed up to house $i - 1$, which is $dp[i - 1]$.
- **Option 2 (Rob house $i$):** If we rob house $i$, we gain $\text{nums}[i]$, but cannot rob house $i - 1$. The best we could have gathered prior to that is $dp[i - 2]$.

### 3. Base Cases
- **$i = 0$ (Only 1 house):** 
  $$dp[0] = \text{nums}[0]$$
- **$i = 1$ (2 houses):** Since we cannot rob both adjacent houses, we take the maximum between the two:
  $$dp[1] = \max(\text{nums}[0], \text{nums}[1])$$

### 4. Critical Interview Traps to Debunk

> [!WARNING]
> **Trap 1: The Parity Fallacy (Sum of Evens vs. Sum of Odds)**  
> Beginners often assume: *"We either rob all even indices or all odd indices."*  
> **Counterexample:** `nums = [2, 1, 1, 2]`  
> - Sum of evens (indices 0, 2): $2 + 1 = 3$  
> - Sum of odds (indices 1, 3): $1 + 2 = 3$  
> - **Optimal:** Rob indices 0 and 3: $2 + 2 = \mathbf{4}$!  
> The robber can skip **two or more** houses in a row to align with high-value targets.

> [!WARNING]
> **Trap 2: The Greedy Choice Fallacy**  
> Picking the highest available house greedily fails because taking a high-value house locks out both its neighbors:  
> `nums = [10, 100, 10]` $\implies$ greedy takes 100 (total = 100).  
> `nums = [70, 100, 70]` $\implies$ greedy takes 100 (total = 100), but skipping 100 allows $70 + 70 = 140$!

---

## 3. Deep Walkthrough of User's Solution & Evolution

The user submitted an exceptional progression covering all 4 standard paradigms of dynamic programming.

```
                      Stage 1: Pure Recursion (O(2^n) Time, O(n) Stack)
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

### Invariant State Analysis in the User's Space-Optimized Code

```java
public int rob(int[] nums) {
    int n = nums.length;
    if (n == 1) return nums[0];

    int prev = 0;   // represents dp[i - 1]
    int prev2 = 0;  // represents dp[i - 2]
    if (n > 1) {
        prev = Math.max(nums[0], nums[1]);
        prev2 = nums[0];
    }

    // Redundant checks noted in review:
    if (n == 1) return nums[0];
    if (n == 2) return Math.max(nums[0], nums[1]);

    for (int i = 2; i < n; i++) {
        int curr = Math.max(nums[i] + prev2, prev);
        prev2 = prev;
        prev = curr;
    }

    return prev;
}
```

### Architectural Code Review & Cleanups:
1. **Redundant Conditionals:**
   - `if (n == 1)` was checked at the beginning of the function, so checking it again below `prev = ...` is dead code.
   - `if (n == 2)` is also handled naturally without an explicit return: when $n = 2$, the loop condition `i < 2` with `i = 2` never executes, and the method directly returns `prev`, which was initialized to $\max(\text{nums}[0], \text{nums}[1])$.
2. **Canonical Formulation:**
   We can initialize `prev2 = nums[0]` and `prev1 = Math.max(nums[0], nums[1])` directly after handling `nums.length == 1`.

---

## 4. Visual Step-by-Step Decision Trace

Let us trace `nums = [2, 7, 9, 3, 1]` step-by-step:

```
Indices:    0    1    2    3    4
Values:    [2,   7,   9,   3,   1]
```

```
---------------------------------------------------------------------------------------------------
Step | House Value | Option A: Rob (nums[i] + prev2) | Option B: Skip (prev1) | Choice | dp[i] Value
---------------------------------------------------------------------------------------------------
i=0  |    $2       | Base case: nums[0]             | -                      | Rob    | dp[0] = 2
i=1  |    $7       | nums[1] = $7                   | nums[0] = $2           | Rob    | dp[1] = 7
i=2  |    $9       | 9 + prev2(2) = $11             | prev1 = $7             | Rob    | dp[2] = 11
i=3  |    $3       | 3 + prev2(7) = $10             | prev1 = $11            | Skip   | dp[3] = 11
i=4  |    $1       | 1 + prev2(11) = $12            | prev1 = $11            | Rob    | dp[4] = 12
---------------------------------------------------------------------------------------------------
Optimal Loot: $12
Houses Robbed: Index 0 ($2) + Index 2 ($9) + Index 4 ($1) = $12
```

---

## 5. All Implementation Paradigms

### Approach 1: Pure Recursion (Brute Force)
```java
class SolutionRecursion {
    public int rob(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        return robHelper(nums.length - 1, nums);
    }

    private int robHelper(int idx, int[] nums) {
        if (idx == 0) return nums[0];
        if (idx == 1) return Math.max(nums[0], nums[1]);

        int robCurrent = nums[idx] + robHelper(idx - 2, nums);
        int skipCurrent = robHelper(idx - 1, nums);

        return Math.max(robCurrent, skipCurrent);
    }
}
```
- **Time Complexity:** $O(2^n)$ — each state branches into two subproblems, forming a binary tree of depth $n$.
- **Space Complexity:** $O(n)$ — recursion call stack depth.

---

### Approach 2: Top-Down Dynamic Programming (Memoization)
```java
import java.util.Arrays;

class SolutionMemoization {
    public int rob(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        int[] memo = new int[n];
        Arrays.fill(memo, -1);
        return robMemo(n - 1, nums, memo);
    }

    private int robMemo(int idx, int[] nums, int[] memo) {
        if (idx == 0) return nums[0];
        if (idx == 1) return Math.max(nums[0], nums[1]);
        if (memo[idx] != -1) return memo[idx];

        int robCurrent = nums[idx] + robMemo(idx - 2, nums, memo);
        int skipCurrent = robMemo(idx - 1, nums, memo);

        return memo[idx] = Math.max(robCurrent, skipCurrent);
    }
}
```
- **Time Complexity:** $O(n)$ — each index from $0$ to $n-1$ is computed once.
- **Space Complexity:** $O(n)$ — $O(n)$ recursion call stack + $O(n)$ memo array.

---

### Approach 3: Bottom-Up Dynamic Programming (Tabulation)
```java
class SolutionTabulation {
    public int rob(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        if (n == 1) return nums[0];

        int[] dp = new int[n];
        dp[0] = nums[0];
        dp[1] = Math.max(nums[0], nums[1]);

        for (int i = 2; i < n; i++) {
            dp[i] = Math.max(dp[i - 1], nums[i] + dp[i - 2]);
        }

        return dp[n - 1];
    }
}
```
- **Time Complexity:** $O(n)$ — single linear loop from index $2$ to $n-1$.
- **Space Complexity:** $O(n)$ — explicit 1D array table.

---

### Approach 4: Rolling Variables (Space-Optimized $O(1)$) — 🌟 Globally Optimal
```java
class SolutionSpaceOptimized {
    public int rob(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        if (n == 1) return nums[0];

        int prev2 = nums[0];                  // represents dp[i - 2]
        int prev1 = Math.max(nums[0], nums[1]); // represents dp[i - 1]

        for (int i = 2; i < n; i++) {
            int curr = Math.max(prev1, nums[i] + prev2);
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }
}
```
- **Time Complexity:** $O(n)$ — single pass.
- **Space Complexity:** $O(1)$ — only two integer registers maintained.

---

### Approach 5: Solution Reconstruction (Finding the Exact Houses Robbed)
In high-tier interviews (e.g., Google / Meta), you will often be asked:
*"The DP table tells us the maximum amount ($12), but which exact houses did the thief break into?"*

#### The Core Mental Model: "Interrogating" the DP Table
Dynamic Programming computes the optimal numerical value, but standard DP loses the history of choices. To reconstruct the exact robbery plan, we **backtrack from house $n - 1$ down to house $0$**.

Recall our recurrence relation:
$$dp[curr] = \max \Big( \underbrace{dp[curr - 1]}_{\text{Choice 1: SKIP house } curr}, \quad \underbrace{\text{nums}[curr] + dp[curr - 2]}_{\text{Choice 2: ROB house } curr} \Big)$$

Because $dp[curr]$ was chosen from the maximum of these two values, at least one of them must equal $dp[curr]$. We check:

```
                     Is dp[curr] == nums[curr] + dp[curr - 2] ?
                                  /            \
                           YES   /              \   NO
                                v                v
                      We ROBBED house curr!     We SKIPPED house curr!
                      - Record house 'curr'     - Do NOT record 'curr'
                      - House curr-1 was        - Previous decision was
                        FORBIDDEN (alarm)         at house curr-1
                      - Jump back 2 houses:     - Step back 1 house:
                        curr = curr - 2           curr = curr - 1
```

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class SolutionReconstruction {
    public static List<Integer> getRobbedHouses(int[] nums) {
        List<Integer> houses = new ArrayList<>();
        if (nums == null || nums.length == 0) return houses;
        int n = nums.length;
        if (n == 1) {
            houses.add(0);
            return houses;
        }

        // 1. Build the standard DP table
        int[] dp = new int[n];
        dp[0] = nums[0];
        dp[1] = Math.max(nums[0], nums[1]);

        for (int i = 2; i < n; i++) {
            dp[i] = Math.max(dp[i - 1], nums[i] + dp[i - 2]);
        }

        // 2. Backtrack backwards from house n - 1
        int curr = n - 1;
        while (curr >= 0) {
            if (curr == 0) {
                houses.add(0, 0); // Only house 0 remains -> rob house 0
                break;
            } else if (curr == 1) {
                // Determine whether house 1 or house 0 was chosen for dp[1]
                if (dp[1] == nums[1]) {
                    houses.add(0, 1);
                } else {
                    houses.add(0, 0);
                }
                break;
            } else {
                // Did my value come from robbing house curr?
                if (dp[curr] == nums[curr] + dp[curr - 2]) {
                    houses.add(0, curr); // Robbed house curr
                    curr -= 2;           // House curr - 1 was locked; jump back 2 steps
                } else {
                    curr -= 1;           // Skipped house curr; step back 1
                }
            }
        }

        return houses;
    }
}
```

---

#### 💡 Deep Dive: How Does `houses.add(0, 0)` Work in Java?

A common question is: *“Isn’t only `houses.add(val)` allowed? What does `houses.add(0, 0)` mean?”*

Java's `List` interface (and `ArrayList`) provides **two overloaded versions** of `.add()`:

| Signature | Behavior | Example |
|---|---|---|
| **`list.add(element)`** | Appends `element` to the **end** of the list. | `houses.add(5);` $\implies$ `[..., 5]` |
| **`list.add(index, element)`** | Inserts `element` at a **specific index**, shifting subsequent elements to the right. | `houses.add(0, 5);` $\implies$ `[5, ...]` *(prepends to front)* |

In `houses.add(0, 0)`:
```java
houses.add(  0   ,    0   );
             ▲        ▲
           index    value
```
- The **first `0`** is the target index: index $0$ represents the **very front** of the list.
- The **second `0`** is the value being inserted: house index $0$.

#### Trace of List State During Backward Traversal
Because the `while` loop iterates backwards from the end (`curr = 4` $\to$ `2` $\to$ `0`), inserting each element at index `0` keeps the final list sorted in chronological order:
1. Initially: `houses = []`
2. Rob house 4: `houses.add(0, 4)` $\implies$ `[4]`
3. Rob house 2: `houses.add(0, 2)` $\implies$ inserts `2` at index 0, pushing `4` right $\implies$ `[2, 4]`
4. Rob house 0: `houses.add(0, 0)` $\implies$ inserts `0` at index 0, pushing `2, 4` right $\implies$ `[0, 2, 4]`

> [!TIP]
> **Alternative: Append & Reverse**  
> Inserting at index `0` of an `ArrayList` shifts elements in $O(k)$ time. For production code or large lists, you can simply append to the back using standard `houses.add(curr)` and reverse at the end:
> ```java
> houses.add(curr); // O(1) append to end
> // after loop completes:
> Collections.reverse(houses); // O(k) reverse
> ```

---

#### Concrete Numerical Walkthrough of the Backtracking Loop

Consider `nums = [2, 7, 9, 3, 1]` with computed `dp = [2, 7, 11, 11, 12]`:

```
Index:    0    1    2    3    4
nums:   [ 2,   7,   9,   3,   1 ]
dp:     [ 2,   7,  11,  11,  12 ]
```

1. **At `curr = 4`:** (`nums[4] = 1`, `dp[4] = 12`)
   - Check: `dp[4] == nums[4] + dp[2]` $\implies 12 == 1 + 11$ (**TRUE**).
   - **Action:** Rob House 4. Prepend 4 $\implies$ `houses = [4]`.
   - **Next:** `curr = 4 - 2 = 2` (House 3 was skipped).

2. **At `curr = 2`:** (`nums[2] = 9`, `dp[2] = 11`)
   - Check: `dp[2] == nums[2] + dp[0]` $\implies 11 == 9 + 2$ (**TRUE**).
   - **Action:** Rob House 2. Prepend 2 $\implies$ `houses = [2, 4]`.
   - **Next:** `curr = 2 - 2 = 0` (House 1 was skipped).

3. **At `curr = 0`:**
   - Base case `curr == 0` triggers!
   - **Action:** Rob House 0. Prepend 0 $\implies$ `houses = [0, 2, 4]`.
   - `break;`

**Final Stolen Houses:** `[0, 2, 4]` with values `2 + 9 + 1 = $12`.

---

## 6. Comprehensive Complexity & Trade-off Comparison

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **1. Pure Recursion** | $O(2^n)$ | $O(n)$ stack | Easiest to formulate; reveals subproblem DAG. | Exponential TLE; massive duplicate calls. | Use only to articulate the state transition. |
| **2. Memoization** | $O(n)$ | $O(n)$ table + $O(n)$ stack | Natural top-down transition; computes only reachable states. | Call stack overhead; susceptible to stack overflow for large $n$. | Great bridge from recursion to DP. |
| **3. Tabulation** | $O(n)$ | $O(n)$ table | Iterative; no recursion overhead; easy to inspect for path reconstruction. | Uses $O(n)$ auxiliary array. | Very safe and standard. |
| **4. Space-Optimized** | $O(n)$ | $\mathbf{O(1)}$ | **Globally optimal**; uses constant auxiliary variables. | Cannot directly backtrack to reconstruct robbed houses without recomputation. | **The expected gold standard for interviews.** |
| **5. Reconstruction** | $O(n)$ | $O(n)$ table | Produces both maximum loot and actual indices robbed. | Requires keeping the full DP table. | Crucial for follow-up questions. |

---

## 7. High-Yield Interview Follow-Up Questions

### Follow-Up 1: House Robber II (LeetCode 213 - Houses in a Circle)
- **Twist:** All houses at this place are arranged in a circle. That means the **first house is the neighbor of the last one**.
- **Solution Strategy:**
  Since house $0$ and house $n - 1$ cannot both be robbed:
  1. Case 1: Rob houses in range `nums[0 .. n-2]` (ignore house $n-1$).
  2. Case 2: Rob houses in range `nums[1 .. n-1]` (ignore house $0$).
  3. Return $\max(\text{Case 1}, \text{Case 2})$.
  This reduces directly to running House Robber 1 twice in $O(n)$ time and $O(1)$ space!

### Follow-Up 2: House Robber III (LeetCode 337 - Houses on a Binary Tree)
- **Twist:** The thief found that all houses form a Binary Tree. If two directly linked houses were broken into on the same night, the alarm sounds.
- **Solution Strategy (Tree DP):**
  Post-order traversal returning an `int[] {robThisNode, skipThisNode}`:
  - `robThisNode = node.val + left.skipThisNode + right.skipThisNode`
  - `skipThisNode = max(left.rob, left.skip) + max(right.rob, right.skip)`
  Time: $O(n)$, Space: $O(h)$.

### Follow-Up 3: Can House Values Be Negative?
- If house values can be negative, robbing a house could decrease the overall total.
- If we are allowed to rob **zero** houses, then the base case becomes $dp[i] = \max(0, \dots)$, ensuring the answer never drops below $0$.
