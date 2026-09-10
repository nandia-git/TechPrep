# Problem 03: Frog Jump with K Jumps (GeeksforGeeks / AtCoder Educational DP - Frog 2)

---

## 1. Problem Statement & Rules

There are $n$ stones numbered $0$ to $n-1$. A frog is initially on stone $0$. The height of the $i$-th stone is given by `height[i]`.

If the frog is on stone $i$, it can jump to **any** stone $i + j$ where $1 \le j \le k$ and $i + j < n$. The energy cost of jumping from stone $i$ to stone $i + j$ is $|height[i] - height[i + j]|$.

Return the **minimum total energy** required for the frog to reach the last stone ($n - 1$).

### Constraints
- $1 \le n \le 10^5$
- $1 \le k \le 100$
- $0 \le height[i] \le 10^4$

---

## 2. Core Mental Model: The Multi-Way Branching Recurrence

In Frog 1 ($k = 2$), the frog had only two choices: jump from $i-1$ or $i-2$.
Here, the frog can arrive at stone $i$ from **any of the previous $k$ stones**:
$$i - 1, i - 2, i - 3, \dots, i - k$$

```
Stones:    [i - k]   [i - (k-1)]  ...  [i - 2]   [i - 1]   ──>   [ i ]
Cost:      dp[i-k]     ...             dp[i-2]   dp[i-1]
           + |h - h|                   + |h - h| + |h - h|
```

### The Generalized Recurrence:
$$dp[i] = \min_{1 \le j \le \min(k, i)} \Big( dp[i - j] + |height[i] - height[i - j]| \Big)$$

### Base Case:
- $dp[0] = 0$ (Already on stone 0, 0 energy spent).

---

## 3. The 4-Stage DP Evolution

### Approach 1: Pure Recursion (Brute Force)
```java
public int solveRec(int i, int[] height, int k) {
    if (i == 0) return 0;

    int minCost = Integer.MAX_VALUE;
    for (int j = 1; j <= k; j++) {
        if (i - j >= 0) {
            int jump = solveRec(i - j, height, k) + Math.abs(height[i] - height[i - j]);
            minCost = Math.min(minCost, jump);
        }
    }
    return minCost;
}
```
- **Time Complexity:** $O(k^n)$ (Each state branches up to $k$ ways).
- **Space Complexity:** $O(n)$ recursion stack depth.
- **Verdict:** TLE for $n \ge 25$.

---

### Approach 2: Top-Down DP (Memoization)
```java
public int frogJumpMemo(int[] height, int k) {
    int n = height.length;
    int[] memo = new int[n];
    Arrays.fill(memo, -1);
    return solveMemo(n - 1, height, k, memo);
}

private int solveMemo(int i, int[] height, int k, int[] memo) {
    if (i == 0) return 0;
    if (memo[i] != -1) return memo[i];

    int minCost = Integer.MAX_VALUE;
    for (int j = 1; j <= k && i - j >= 0; j++) {
        int jump = solveMemo(i - j, height, k, memo) + Math.abs(height[i] - height[i - j]);
        minCost = Math.min(minCost, jump);
    }
    return memo[i] = minCost;
}
```
- **Time Complexity:** $O(n \cdot k)$ ($n$ subproblems, each doing $k$ transitions).
- **Space Complexity:** $O(n)$ memo array + $O(n)$ call stack depth.

---

### Approach 3: Bottom-Up DP (Tabulation - User's Solution)
```java
public int frogJumpTabulation(int[] height, int k) {
    int n = height.length;
    int[] dp = new int[n];
    dp[0] = 0;

    for (int i = 1; i < n; i++) {
        int minCost = Integer.MAX_VALUE;
        for (int j = 1; j <= k && i - j >= 0; j++) {
            int jump = dp[i - j] + Math.abs(height[i] - height[i - j]);
            minCost = Math.min(minCost, jump);
        }
        dp[i] = minCost;
    }

    return dp[n - 1];
}
```
- **Time Complexity:** $O(n \cdot k)$
- **Space Complexity:** $O(n)$

---

### Approach 4: Space-Optimized Rolling Buffer ($O(k)$ Space - Senior Interview Nuance)

#### Why an Array of Size $k$?
In Frog 1 ($k = 2$), we kept two rolling variables: `prev` ($dp[i-1]$) and `prev2` ($dp[i-2]$).
When $k$ is arbitrary (e.g., $k = 5$ or $k = 100$), we cannot practically declare $100$ individual variables (`prev1, prev2, ..., prev100`). Instead, we store those $k$ rolling values in a **circular buffer of size $k$**:
```java
int[] dp = new int[k];
```

---

#### 🎡 Deep Dive: Demystifying `dp[(i - j) % k]` and `dp[i % k]`

To understand why this circular buffer is 100% bug-free and never loses data, look at how the sliding window moves across stones:

```
Stones:     0   1   2   3   4   5   6   ...  n-1
                    └───┴───┴───┘
               Window of size k=3 needed for Stone 4
```

To compute the answer for stone $i$, we **only** need the answers for the previous $k$ stones:
$$\{i - 1, i - 2, \dots, i - k\}$$
Any stone older than $i - k$ (i.e., $\le i - k - 1$) is **dead and retired**—the frog can never jump from it again!

---

#### 1. What does `(i - j) % k` do? (The Read Operation)
* When the frog is at stone $i$ and considers jumping from stone $i - j$ (where $1 \le j \le k$):
  - In a standard $O(n)$ array, that value lives at index `i - j`.
  - In our circular buffer of length $k$, index `i - j` wraps around to slot:
    $$\text{slot} = (i - j) \pmod k$$
* Because $j \le i$, the term $(i - j) \ge 0$, meaning $(i - j) \pmod k$ is always non-negative in Java.
* It directly retrieves the optimal cost to reach stone $i - j$.

---

#### 2. What does `dp[i % k]` do? (The Write Operation)
* Once we have evaluated all $k$ jump options for stone $i$, we must store the optimal answer for stone $i$.
* Where should stone $i$ be stored?
  In slot $i \pmod k$!
* **The "Aha!" Moment:** Notice that:
  $$(i - k) \equiv i \pmod k$$
  Slot $i \pmod k$ currently holds the result for stone $i - k$ (the oldest element in our window).
  * During the inner loop, when $j = k$, we **read** the cost of stone $i - k$ from slot $(i - k) \pmod k = i \pmod k$.
  * **Only AFTER the inner loop finishes reading**, stone $i - k$ officially retires.
  * We then safely **overwrite** that same slot with stone $i$:
    ```java
    dp[i % k] = minCost;
    ```
  * Stone $i$ replaces stone $i - k$ in the exact slot it vacated!

---

#### 3. Concrete Trace Table ($k = 3$, Stones $i = 0$ to $5$)

Let's watch the 3-slot array `dp = new int[3]` evolve as we process stones:

| Stone $i$ | Target Write Slot `i % k` | Reading Jumps `j=1..k` via `(i - j) % k` | Old Value in Slot `i % k` | New Value Written to `dp[i % k]` | `dp` Array Contents `[slot 0, slot 1, slot 2]` |
|:---:|:---:|:---|:---:|:---:|:---:|
| **$0$** | `0 % 3 = 0` | Base case (no jumps) | — | $dp[0]$ (Stone 0) | `[ Stone 0,  empty,    empty   ]` |
| **$1$** | `1 % 3 = 1` | $j=1 \implies$ reads slot $(1-1)\%3 =$ **$0$** (Stone 0) | — | $dp[1]$ (Stone 1) | `[ Stone 0,  Stone 1,  empty   ]` |
| **$2$** | `2 % 3 = 2` | $j=1 \implies$ slot 1 (Stone 1)<br>$j=2 \implies$ slot 0 (Stone 0) | — | $dp[2]$ (Stone 2) | `[ Stone 0,  Stone 1,  Stone 2 ]` |
| **$3$** | `3 % 3 = 0` | $j=1 \implies$ slot 2 (Stone 2)<br>$j=2 \implies$ slot 1 (Stone 1)<br>$j=3 \implies$ slot 0 (Stone 0) | Stone 0 *(read first, then replaced!)* | $dp[3]$ (Stone 3) | `[ Stone 3,  Stone 1,  Stone 2 ]` |
| **$4$** | `4 % 3 = 1` | $j=1 \implies$ slot 0 (Stone 3)<br>$j=2 \implies$ slot 2 (Stone 2)<br>$j=3 \implies$ slot 1 (Stone 1) | Stone 1 *(read first, then replaced!)* | $dp[4]$ (Stone 4) | `[ Stone 3,  Stone 4,  Stone 2 ]` |
| **$5$** | `5 % 3 = 2` | $j=1 \implies$ slot 1 (Stone 4)<br>$j=2 \implies$ slot 0 (Stone 3)<br>$j=3 \implies$ slot 2 (Stone 2) | Stone 2 *(read first, then replaced!)* | $dp[5]$ (Stone 5) | `[ Stone 3,  Stone 4,  Stone 5 ]` |

#### Look at the magic:
* At Stone 3, the buffer contained `[Stone 0, Stone 1, Stone 2]`. It read all 3, then placed `Stone 3` into slot 0.
* At Stone 4, the buffer contained `[Stone 3, Stone 1, Stone 2]`. It read all 3, then placed `Stone 4` into slot 1.
* At Stone 5, the buffer contained `[Stone 3, Stone 4, Stone 2]`. It read all 3, then placed `Stone 5` into slot 2.
* At the end, the answer for stone $n - 1$ is simply located at:
  ```java
  return dp[(n - 1) % k];
  ```

---

#### 4. The Code
```java
public int frogJumpSpaceOptimized(int[] height, int k) {
    int n = height.length;
    if (n <= 1) return 0;

    // Buffer storing only the last k values: dp[i % k]
    int[] dp = new int[k];
    dp[0] = 0;

    for (int i = 1; i < n; i++) {
        int minCost = Integer.MAX_VALUE;

        // Read up to k previous stones from circular slots
        for (int j = 1; j <= k && i - j >= 0; j++) {
            int jump = dp[(i - j) % k] + Math.abs(height[i] - height[i - j]);
            minCost = Math.min(minCost, jump);
        }

        // Overwrite the slot of the retired stone (i - k) with stone i
        dp[i % k] = minCost;
    }

    // Final answer for stone n - 1
    return dp[(n - 1) % k];
}
```
- **Time Complexity:** $O(n \cdot k)$
- **Space Complexity:** $O(k)$ (Only $k$ integers in memory instead of $100,000$ integers).
- **Why this matters:** When $n = 10^5$ and $k = 3$, memory drops from $100,000$ integers to just **$3$ integers** ($99.997\%$ memory reduction)!

---

## 4. Deep Walkthrough of User's Solution

```java
// Base case: cost to reach first stone is 0
dp[0] = 0;

// Iterate over each stone
for (int i = 1; i < n; i++) {
    int mmSteps = Integer.MAX_VALUE;

    // Try all possible jump lengths from 1 to k
    for (int j = 1; j <= k; j++) {
        if (i - j >= 0) {
            int jump = dp[i - j] + Math.abs(height.get(i) - height.get(i - j));
            mmSteps = Math.min(mmSteps, jump);
        }
    }

    dp[i] = mmSteps;
}

return dp[n - 1];
```

### Strengths
1. **Accurate Bounds Guard:** `if (i - j >= 0)` guarantees no `IndexOutOfBoundsException` when $i < k$ during early steps.
2. **Deterministic Extremum Initialization:** `mmSteps = Integer.MAX_VALUE` guarantees any valid jump replaces the initial sentinel value.
3. **Correct Final State:** `return dp[n - 1]` returns the accumulated optimal cost to the target destination.

### Micro-Optimization Tip
Instead of running the inner loop $k$ times and checking `if (i - j >= 0)` inside, write:
```java
for (int j = 1; j <= k && i - j >= 0; j++) { ... }
```
This terminates the loop early when $j > i$ rather than checking the condition $k - i$ redundant times on early stones.

---

## 5. Subtle Pitfalls & Edge Cases

1. **$k \ge n$ (Super-Frog):**
   - If $k \ge n - 1$, the frog can leap from stone $0$ directly to stone $n-1$ in a single jump!
   - The cost for that direct jump is $|height[0] - height[n-1]|$.
   - The algorithm naturally handles this because $j$ will test $j = n - 1$.
2. **$k = 1$ (Linear Trail):**
   - When $k = 1$, the frog has no choices; it must step onto every single stone sequentially.
   - The total cost is simply $\sum_{i=1}^{n-1} |height[i] - height[i-1]|$.
3. **Array vs `List<Integer>` Overhead in Java:**
   - Using `List<Integer>` incurs boxing/unboxing overhead (`Integer.valueOf` / `intValue()`). In high-performance or tight memory benchmarks, primitive `int[]` runs $\approx 3-5\times$ faster and avoids cache misses.

---

## 6. Comparison Table of Approaches

| Approach | Time Complexity | Space Complexity | Max Operations ($n=10^5, k=100$) | Memory Footprint | Interview Recommendation |
|---|---|---|---|---|---|
| **Pure Recursion** | $O(k^n)$ | $O(n)$ | $\infty$ (TLE) | Stack overflow | ❌ Unacceptable |
| **Top-Down Memo** | $O(n \cdot k)$ | $O(n)$ | $10^7$ | $O(n)$ heap + stack | 🟡 Good discussion |
| **Bottom-Up Tabulation (User)** | $O(n \cdot k)$ | $O(n)$ | $10^7$ ($\approx 25$ ms) | $O(n)$ primitive array | 🟢 **Standard Gold** |
| **Space-Optimized Circular Buffer** | $O(n \cdot k)$ | $O(k)$ | $10^7$ ($\approx 25$ ms) | **$O(k)$ cache-resident** | 💎 **Senior / Staff Flex** |

---

## 7. High-Yield Interview Follow-Up Questions

1. **Can we optimize time below $O(n \cdot k)$ using a Monotonic Queue (Sliding Window Min)?**
   - In standard Sliding Window Min, the function to minimize is just $dp[j]$.
   - Here, the function to minimize is $dp[j] + |height[i] - height[j]|$.
   - Because the term $|height[i] - height[j]|$ depends on **both** current stone $i$ and source stone $j$, standard monotonic deques cannot be applied directly without removing the absolute value.
   - If $height$ is monotonic (or separated into $height[i] \ge height[j]$ vs $height[i] < height[j]$), we can maintain **two Segment Trees or Fenwick Trees** to achieve **$O(n \log k)$**!
2. **What if the jump energy cost is quadratic: $(height[i] - height[j])^2 + C$?**
   - Quadratic costs can be optimized to $O(n)$ using **Convex Hull Trick (CHT)** / Li Chao Trees!
