# Problem 02: Frog Jump (GeeksforGeeks / Coding Ninjas / AtCoder Frog 1)

---

## 1. Problem Statement & Rules

There are $n$ stones numbered $0$ to $n-1$. A frog is initially on stone $0$. The height of the $i$-th stone is given by `height[i]`.

If the frog is on stone $i$, it can jump to either:
1. Stone $i + 1$ (1-step jump) with an energy cost of $|height[i] - height[i + 1]|$.
2. Stone $i + 2$ (2-step jump) with an energy cost of $|height[i] - height[i + 2]|$.

Return the **minimum total energy** required for the frog to reach the last stone ($n - 1$).

### Constraints
- $1 \le n \le 10^5$
- $0 \le height[i] \le 10^4$

---

## 2. Why a Greedy Solution FAILS (Crucial Interview Insight)

A common junior developer trap is trying a **Greedy approach**:
> *"At stone $i$, compare the cost of jumping to stone $i+1$ vs stone $i+2$, and take whichever jump has the lower immediate cost."*

### ❌ The Greedy Trap Explained
A greedy strategy makes a **locally optimal decision** without knowing future heights. Choosing a cheaper jump now can force the frog onto a stone that has a catastrophic, massive cliff penalty on the very next jump!

### 🔍 Concrete Counterexample: `height = [30, 20, 50, 90]`

Let's trace what a Greedy frog does vs what the Optimal DP path achieves on $4$ stones:

```
Heights:   Stone 0 (30)   Stone 1 (20)   Stone 2 (50)   Stone 3 (90)
```

#### What the Greedy Frog Does:
1. **At Stone 0 (Height 30):**
   - Jump to Stone 1 (Height 20): Cost is $|30 - 20| = \mathbf{10}$.
   - Jump to Stone 2 (Height 50): Cost is $|30 - 50| = \mathbf{20}$.
   - **Greedy decision:** $10 < 20 \implies$ **Jump to Stone 1!**
   - *Total energy so far: 10.*
2. **At Stone 1 (Height 20):**
   - The frog must reach Stone 3 (Height 90).
   - Jump to Stone 2 (50): Cost is $|20 - 50| = 30$.
   - Jump directly to Stone 3 (90): Cost is $|20 - 90| = 70$.
   - Whichever path the frog takes from Stone 1:
     - Path $0 \to 1 \to 3$: Cost = $10 + 70 = \mathbf{80}$.
     - Path $0 \to 1 \to 2 \to 3$: Cost = $10 + 30 + |50 - 90| = 10 + 30 + 40 = \mathbf{80}$.
   - **Greedy Total Cost = 80**.

#### What the Optimal Dynamic Programming Path Does:
What if the frog accepted the locally "worse" jump at step 1?
1. **At Stone 0 (Height 30):** Jump to Stone 2 (Height 50).
   - Cost is $|30 - 50| = \mathbf{20}$.
2. **At Stone 2 (Height 50):** Jump to Stone 3 (Height 90).
   - Cost is $|50 - 90| = \mathbf{40}$.
3. **Total Cost = $20 + 40 = \mathbf{60}$!**

$$\mathbf{60 < 80}$$

> **Key Takeaway:** The locally cheaper jump (cost 10) trapped the frog into an overall cost of 80. Dynamic Programming is required because we must evaluate **global path optimality** rather than local greediness.

---

## 3. Core Mental Model: Subproblem Recurrence

To land on stone $i$, the frog must have jumped from either:
1. **Stone $i - 1$:** The total cost is the minimum cost to reach stone $i-1$, plus the energy to jump from $i-1$ to $i$:
   $$\text{cost}_1 = dp[i - 1] + |height[i] - height[i - 1]|$$
2. **Stone $i - 2$:** The total cost is the minimum cost to reach stone $i-2$, plus the energy to jump from $i-2$ to $i$:
   $$\text{cost}_2 = dp[i - 2] + |height[i] - height[i - 2]|$$

### The Recurrence Relation:
$$dp[i] = \min(\text{cost}_1, \text{cost}_2)$$

### Base Cases:
- $dp[0] = 0$ (Already on stone 0, zero energy needed).
- $dp[1] = |height[1] - height[0]|$ (Can only be reached from stone 0).

---

## 4. The 4-Stage DP Evolution

### Approach 1: Pure Recursion (Brute Force)
```java
public int frogJumpRec(int i, int[] height) {
    if (i == 0) return 0;
    int jumpOne = frogJumpRec(i - 1, height) + Math.abs(height[i] - height[i - 1]);
    int jumpTwo = Integer.MAX_VALUE;
    if (i > 1) {
        jumpTwo = frogJumpRec(i - 2, height) + Math.abs(height[i] - height[i - 2]);
    }
    return Math.min(jumpOne, jumpTwo);
}
```
- **Time Complexity:** $O(2^n)$
- **Space Complexity:** $O(n)$ recursion stack

---

### Approach 2: Top-Down DP (Memoization)
```java
public int frogJumpMemo(int[] height) {
    int n = height.length;
    int[] memo = new int[n];
    Arrays.fill(memo, -1);
    return solve(n - 1, height, memo);
}

private int solve(int i, int[] height, int[] memo) {
    if (i == 0) return 0;
    if (memo[i] != -1) return memo[i];

    int jumpOne = solve(i - 1, height, memo) + Math.abs(height[i] - height[i - 1]);
    int jumpTwo = Integer.MAX_VALUE;
    if (i > 1) {
        jumpTwo = solve(i - 2, height, memo) + Math.abs(height[i] - height[i - 2]);
    }
    return memo[i] = Math.min(jumpOne, jumpTwo);
}
```
- **Time Complexity:** $O(n)$
- **Space Complexity:** $O(n)$ memo array + $O(n)$ call stack

---

### Approach 3: Bottom-Up DP (Tabulation)
```java
public int frogJumpTab(int[] height) {
    int n = height.length;
    if (n <= 1) return 0;

    int[] dp = new int[n];
    dp[0] = 0;

    for (int i = 1; i < n; i++) {
        int jumpOne = dp[i - 1] + Math.abs(height[i] - height[i - 1]);
        int jumpTwo = Integer.MAX_VALUE;
        if (i > 1) {
            jumpTwo = dp[i - 2] + Math.abs(height[i] - height[i - 2]);
        }
        dp[i] = Math.min(jumpOne, jumpTwo);
    }
    return dp[n - 1];
}
```
- **Time Complexity:** $O(n)$
- **Space Complexity:** $O(n)$

---

### Approach 4: Space-Optimized Iterative (User's Solution - Globally Optimal)
Notice that computing $dp[i]$ only ever requires $dp[i-1]$ (`prev`) and $dp[i-2]$ (`prev2`). We can drop the array entirely!

```java
public int frogJump(int[] height) {
    if (height == null || height.length <= 1) return 0;
    int n = height.length;

    int prev = 0;  // dp[i - 1]
    int prev2 = 0; // dp[i - 2]

    for (int i = 1; i < n; i++) {
        int jumpOne = prev + Math.abs(height[i] - height[i - 1]);
        int jumpTwo = Integer.MAX_VALUE;
        if (i > 1) {
            jumpTwo = prev2 + Math.abs(height[i] - height[i - 2]);
        }

        int curr = Math.min(jumpOne, jumpTwo);
        prev2 = prev;
        prev = curr;
    }

    return prev;
}
```
- **Time Complexity:** $O(n)$
- **Space Complexity:** $O(1)$

---

## 5. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **Greedy** | $O(n)$ | $O(1)$ | Simple | ❌ **Wrong Answer** (trapped by local optima) | Never use |
| **Pure Recursion** | $O(2^n)$ | $O(n)$ | Natural formulation | Exponential time (TLE) | Explanatory only |
| **Memoization** | $O(n)$ | $O(n)$ | Avoids redundant calls | Recursion stack overhead | Acceptable |
| **Tabulation** | $O(n)$ | $O(n)$ | Iterative, cache-friendly | Uses $O(n)$ memory | Solid |
| **Space-Optimized (User)** | $O(n)$ | $O(1)$ | Minimal memory, fast | None | 🟢 **Globally Optimal** |

---

## 6. Interview Follow-Up Questions

1. **What if the frog can jump up to $k$ steps ($1, 2, \dots, k$)? (Frog Jump with $k$ distances - AtCoder Frog 2)**
   - The transition expands to:
     $$dp[i] = \min_{1 \le j \le k, i - j \ge 0} (dp[i - j] + |height[i] - height[i - j]|)$$
   - **Time Complexity:** $O(n \cdot k)$
   - **Space Complexity:** $O(k)$ by storing a circular rolling array of size $k$!
2. **Can the frog jump backwards?**
   - If backwards jumps are allowed without constraints, infinite cycles can form. If backwards jumps are restricted (like in LeetCode 1654), it transforms into a **BFS on a state graph** rather than 1D DP.
3. **What if each stone also has a food cost or coin reward?**
   - Add/subtract the stone's static value to the jump energy: $dp[i] = \min(dp[i-j] + |height[i] - height[i-j]| + \text{cost}[i])$.
