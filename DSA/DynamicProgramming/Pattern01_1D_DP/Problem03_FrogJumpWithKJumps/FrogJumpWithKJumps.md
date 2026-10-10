# Problem 03: Frog Jump with K Jumps (GeeksforGeeks / AtCoder Educational DP - Frog 2)

---

## 1. Problem Statement & Rules

There are n stones numbered 0 to n-1. A frog is initially on stone 0. The height of the i-th stone is given by `height[i]`.

If the frog is on stone i, it can jump to **any** stone i + j where 1 <= j <= k and i + j < n. The energy cost of jumping from stone i to stone i + j is |height[i] - height[i + j]|.

Return the **minimum total energy** required for the frog to reach the last stone (n - 1).

### Constraints
- 1 <= n <= 10^5
- 1 <= k <= 100
- 0 <= height[i] <= 10^4

---

## 2. Core Mental Model: The Multi-Way Branching Recurrence

In Frog 1 (k = 2), the frog had only two choices: jump from i-1 or i-2.
Here, the frog can arrive at stone i from **any of the previous k stones**:
```text
i - 1, i - 2, i - 3, ..., i - k
```

```
Stones:    [i - k]   [i - (k-1)]  ...  [i - 2]   [i - 1]   ──>   [ i ]
Cost:      dp[i-k]     ...             dp[i-2]   dp[i-1]
           + |h - h|                   + |h - h| + |h - h|
```

### The Generalized Recurrence:
```text
dp[i] = min_(1 <= j <= min(k, i)) ( dp[i - j] + |height[i] - height[i - j]| )
```

### Base Case:
- dp[0] = 0 (Already on stone 0, 0 energy spent).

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
- **Time Complexity:** O(k^n) (Each state branches up to k ways).
- **Space Complexity:** O(n) recursion stack depth.
- **Verdict:** TLE for n >= 25.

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
- **Time Complexity:** O(n * k) (n subproblems, each doing k transitions).
- **Space Complexity:** O(n) memo array + O(n) call stack depth.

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
- **Time Complexity:** O(n * k)
- **Space Complexity:** O(n)

---

### Approach 4: Space-Optimized Rolling Buffer (O(k) Space - Senior Interview Nuance)

#### Why an Array of Size k?
In Frog 1 (k = 2), we kept two rolling variables: `prev` (dp[i-1]) and `prev2` (dp[i-2]).
When k is arbitrary (e.g., k = 5 or k = 100), we cannot practically declare 100 individual variables (`prev1, prev2, ..., prev100`). Instead, we store those k rolling values in a **circular buffer of size k**:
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

To compute the answer for stone i, we **only** need the answers for the previous k stones:
```text
{i - 1, i - 2, ..., i - k}
```
Any stone older than i - k (i.e., <= i - k - 1) is **dead and retired**—the frog can never jump from it again!

---

#### 1. What does `(i - j) % k` do? (The Read Operation)
* When the frog is at stone i and considers jumping from stone i - j (where 1 <= j <= k):
  - In a standard O(n) array, that value lives at index `i - j`.
  - In our circular buffer of length k, index `i - j` wraps around to slot:
    ```text
    slot = (i - j) mod k
    ```
* Because j <= i, the term (i - j) >= 0, meaning (i - j) mod k is always non-negative in Java.
* It directly retrieves the optimal cost to reach stone i - j.

---

#### 2. What does `dp[i % k]` do? (The Write Operation)
* Once we have evaluated all k jump options for stone i, we must store the optimal answer for stone i.
* Where should stone i be stored?
  In slot i mod k!
* **The "Aha!" Moment:** Notice that:
  ```text
  (i - k) == i mod k
  ```
  Slot i mod k currently holds the result for stone i - k (the oldest element in our window).
  * During the inner loop, when j = k, we **read** the cost of stone i - k from slot (i - k) mod k = i mod k.
  * **Only AFTER the inner loop finishes reading**, stone i - k officially retires.
  * We then safely **overwrite** that same slot with stone i:
    ```java
    dp[i % k] = minCost;
    ```
  * Stone i replaces stone i - k in the exact slot it vacated!

---

#### 3. Concrete Trace Table (k = 3, Stones i = 0 to 5)

Let's watch the 3-slot array `dp = new int[3]` evolve as we process stones:

| Stone i | Target Write Slot `i % k` | Reading Jumps `j=1..k` via `(i - j) % k` | Old Value in Slot `i % k` | New Value Written to `dp[i % k]` | `dp` Array Contents `[slot 0, slot 1, slot 2]` |
|:---:|:---:|:---|:---:|:---:|:---:|
| **0** | `0 % 3 = 0` | Base case (no jumps) | — | dp[0] (Stone 0) | `[ Stone 0,  empty,    empty   ]` |
| **1** | `1 % 3 = 1` | j=1 => reads slot (1-1)\%3 = **0** (Stone 0) | — | dp[1] (Stone 1) | `[ Stone 0,  Stone 1,  empty   ]` |
| **2** | `2 % 3 = 2` | j=1 => slot 1 (Stone 1)<br>j=2 => slot 0 (Stone 0) | — | dp[2] (Stone 2) | `[ Stone 0,  Stone 1,  Stone 2 ]` |
| **3** | `3 % 3 = 0` | j=1 => slot 2 (Stone 2)<br>j=2 => slot 1 (Stone 1)<br>j=3 => slot 0 (Stone 0) | Stone 0 *(read first, then replaced!)* | dp[3] (Stone 3) | `[ Stone 3,  Stone 1,  Stone 2 ]` |
| **4** | `4 % 3 = 1` | j=1 => slot 0 (Stone 3)<br>j=2 => slot 2 (Stone 2)<br>j=3 => slot 1 (Stone 1) | Stone 1 *(read first, then replaced!)* | dp[4] (Stone 4) | `[ Stone 3,  Stone 4,  Stone 2 ]` |
| **5** | `5 % 3 = 2` | j=1 => slot 1 (Stone 4)<br>j=2 => slot 0 (Stone 3)<br>j=3 => slot 2 (Stone 2) | Stone 2 *(read first, then replaced!)* | dp[5] (Stone 5) | `[ Stone 3,  Stone 4,  Stone 5 ]` |

#### Look at the magic:
* At Stone 3, the buffer contained `[Stone 0, Stone 1, Stone 2]`. It read all 3, then placed `Stone 3` into slot 0.
* At Stone 4, the buffer contained `[Stone 3, Stone 1, Stone 2]`. It read all 3, then placed `Stone 4` into slot 1.
* At Stone 5, the buffer contained `[Stone 3, Stone 4, Stone 2]`. It read all 3, then placed `Stone 5` into slot 2.
* At the end, the answer for stone n - 1 is simply located at:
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
- **Time Complexity:** O(n * k)
- **Space Complexity:** O(k) (Only k integers in memory instead of 100,000 integers).
- **Why this matters:** When n = 10^5 and k = 3, memory drops from 100,000 integers to just **3 integers** (99.997\% memory reduction)!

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
1. **Accurate Bounds Guard:** `if (i - j >= 0)` guarantees no `IndexOutOfBoundsException` when i < k during early steps.
2. **Deterministic Extremum Initialization:** `mmSteps = Integer.MAX_VALUE` guarantees any valid jump replaces the initial sentinel value.
3. **Correct Final State:** `return dp[n - 1]` returns the accumulated optimal cost to the target destination.

### Micro-Optimization Tip
Instead of running the inner loop k times and checking `if (i - j >= 0)` inside, write:
```java
for (int j = 1; j <= k && i - j >= 0; j++) { ... }
```
This terminates the loop early when j > i rather than checking the condition k - i redundant times on early stones.

---

## 5. Subtle Pitfalls & Edge Cases

1. **k >= n (Super-Frog):**
   - If k >= n - 1, the frog can leap from stone 0 directly to stone n-1 in a single jump!
   - The cost for that direct jump is |height[0] - height[n-1]|.
   - The algorithm naturally handles this because j will test j = n - 1.
2. **k = 1 (Linear Trail):**
   - When k = 1, the frog has no choices; it must step onto every single stone sequentially.
   - The total cost is simply sum (from i=1 to n-1) |height[i] - height[i-1]|.
3. **Array vs `List<Integer>` Overhead in Java:**
   - Using `List<Integer>` incurs boxing/unboxing overhead (`Integer.valueOf` / `intValue()`). In high-performance or tight memory benchmarks, primitive `int[]` runs ~ 3-5 * faster and avoids cache misses.

---

## 6. Comparison Table of Approaches

| Approach | Time Complexity | Space Complexity | Max Operations (n=10^5, k=100) | Memory Footprint | Interview Recommendation |
|---|---|---|---|---|---|
| **Pure Recursion** | O(k^n) | O(n) | infinity (TLE) | Stack overflow | ❌ Unacceptable |
| **Top-Down Memo** | O(n * k) | O(n) | 10^7 | O(n) heap + stack | 🟡 Good discussion |
| **Bottom-Up Tabulation (User)** | O(n * k) | O(n) | 10^7 (~ 25 ms) | O(n) primitive array | 🟢 **Standard Gold** |
| **Space-Optimized Circular Buffer** | O(n * k) | O(k) | 10^7 (~ 25 ms) | **O(k) cache-resident** | 💎 **Senior / Staff Flex** |

---

## 7. Deep Dive: High-Yield Interview Follow-Up Solutions

---

### Follow-Up 1: Optimizing Below O(n * k) — Why Monotonic Queue Fails & How Segment Trees Solve It

#### Q: When k is large (e.g., k = 10^5, n = 10^5), O(n * k) = 10^10 operations gives TLE. Can we optimize below O(n * k)?

#### Part A: Why Standard Monotonic Deque (Sliding Window Minimum) FAILS
In standard Sliding Window Minimum problems (like LeetCode 239 or Jumping with constant step cost), the transition is:
```text
dp[i] = cost[i] + min_{i-k <= j < i} ( dp[j] )
```
Here, the candidate value inside the `min` is purely `dp[j]`, which depends **only on source index j**.
- If stone `A < B` and `dp[A] >= dp[B]`, stone `B` is both *newer* (will expire later) and *cheaper* than `A`.
- Therefore, stone `A` can **never** be the optimal choice for any future stone `i >= B`.
- This strict, unconditional dominance allows a Monotonic Deque to discard `A` forever, giving `O(1)` amortized time per stone (`O(n)` total).

**However, in Frog Jump with K Jumps, the transition is:**
```text
dp[i] = min_{i-k <= j < i} ( dp[j] + |height[i] - height[j]| )
```
Notice the term `|height[i] - height[j]|`. It couples **both** current stone `i` and past stone `j`!
- Even if `dp[A] > dp[B]`, stone `A` might have `height[A] = 100`, while `height[B] = 10`.
- If a future stone has `height[i] = 100`, jump from `A` incurs `|100 - 100| = 0` height penalty, whereas jump from `B` incurs `|100 - 10| = 90` penalty!
- Because candidate dominance depends on the **unknown future height** `height[i]`, a candidate that looks worse right now can suddenly become the global winner later.
- **Conclusion:** A simple 1D monotonic deque cannot solve this directly.

---

#### Part B: The Algebraic Breakthrough — Decoupling i and j
To decouple `i` and `j`, we eliminate the absolute value sign by splitting the search space into two cases based on whether the frog jumps **up** or **down**:

##### Case 1: Jumping UP or Level (height[j] <= height[i])
When `height[i] >= height[j]`, `|height[i] - height[j]| = height[i] - height[j]`.
The recurrence becomes:
```text
dp[i] = min ( dp[j] + height[i] - height[j] )
      = height[i] + min_{j} ( dp[j] - height[j] )
```
> **Key Insight:** `height[i]` has been factored completely OUT of the `min`!  
> Inside the `min`, the expression `(dp[j] - height[j])` depends **strictly on past stone j**!

##### Case 2: Jumping DOWN (height[j] > height[i])
When `height[i] < height[j]`, `|height[i] - height[j]| = -(height[i] - height[j]) = height[j] - height[i]`.
The recurrence becomes:
```text
dp[i] = min ( dp[j] + height[j] - height[i] )
      = -height[i] + min_{j} ( dp[j] + height[j] )
```
> **Key Insight:** `-height[i]` has been factored completely OUT of the `min`!  
> Inside the `min`, the expression `(dp[j] + height[j])` depends **strictly on past stone j**!

---

#### Part C: The Segment Tree Architecture
To query the minimum over both height ranges in `O(log(MAX_H))` time, we maintain **Two Coordinate-Indexed Segment Trees** (or Fenwick Trees) over the height domain `[0, MAX_H]`:

1. **Tree 1 (`treeUp`):** Stores `dp[j] - height[j]` at coordinate `height[j]`.
   - Query: `treeUp.query(0, height[i])` gives `min (dp[j] - height[j])` for all stones with `height[j] <= height[i]`.
   - Candidate cost: `height[i] + treeUp.query(0, height[i])`.

2. **Tree 2 (`treeDown`):** Stores `dp[j] + height[j]` at coordinate `height[j]`.
   - Query: `treeDown.query(height[i] + 1, MAX_H)` gives `min (dp[j] + height[j])` for all stones with `height[j] > height[i]`.
   - Candidate cost: `-height[i] + treeDown.query(height[i] + 1, MAX_H)`.

3. **Overall Minimum:**
   ```text
   dp[i] = min(
       height[i]  + treeUp.query(0, height[i]),
       -height[i] + treeDown.query(height[i] + 1, MAX_H)
   )
   ```

4. **Maintaining the Sliding Window of size k:**
   - After computing `dp[i]`, insert stone `i` into both trees at coordinate `height[i]`.
   - If `i >= k`, stone `i - k` expires from the window: remove / clear stone `i - k` from both trees.

#### Complexity:
- **Time Complexity:** `O(n * log(MAX_H))` (or `O(n * log n)` with coordinate compression).
  - For `n = 10^5, k = 10^5`, operations drop from `10^10` (10 seconds, TLE) to `10^5 * 17 ~ 1.7 * 10^6` (less than 20 ms)!
- **Space Complexity:** `O(MAX_H)` or `O(n)` for the segment trees.

---

### Follow-Up 2: Quadratic Energy Cost (height[i] - height[j])^2 + C (The Famous "Frog 3" Problem)

#### Q: In AtCoder DP Contest (Problem Z - Frog 3), the jump energy cost is quadratic:
```text
cost(j -> i) = (height[i] - height[j])^2 + C
```
Can we solve this in **O(n)** time?

#### Part A: Algebraic Transformation to the Equation of a Line (y = m * x + b)
Let us expand the quadratic term:
```text
(height[i] - height[j])^2 = height[i]^2 - 2 * height[i] * height[j] + height[j]^2
```

Substitute this into the DP recurrence:
```text
dp[i] = min_{j < i} ( dp[j] + (height[i] - height[j])^2 + C )
      = min_{j < i} ( dp[j] + height[i]^2 - 2 * height[i] * height[j] + height[j]^2 + C )
```

Now group terms into:
1. Terms depending only on current stone `i` (can be pulled out of the `min`):
2. Terms coupling `i` and `j`:
3. Terms depending only on past stone `j`:

```text
dp[i] = (height[i]^2 + C) + min_{j < i} [ (-2 * height[j]) * height[i] + (dp[j] + height[j]^2) ]
```

Look closely at the expression inside `min_{j < i} [ ... ]`:
```text
Line_j(x) = m_j * x + b_j

where:
  x   = height[i]             (the query point for stone i)
  m_j = -2 * height[j]        (the slope of the line contributed by stone j)
  b_j = dp[j] + height[j]^2   (the y-intercept of the line contributed by stone j)
```

> **The Big Revelation:**  
> Finding `dp[i]` is mathematically identical to:  
> **"Given a collection of lines from previous stones, find the minimum y-value among all lines at x = height[i]!"**

---

#### Part B: The Convex Hull Trick (CHT) & The Lower Envelope
In 2D geometry, the lower boundary formed by the intersection of multiple straight lines is called the **Lower Envelope** (a convex shape):

```text
  y
  │
  │     \           / Line 3
  │Line 1\  Line 2 /
  │       \  ___  /
  │        \/   \/
  │         \___/   <-- The Lower Envelope (Minimum y for any x)
  └────────────────────────── x
           x = height[i]
```

#### Why We Can Solve This in O(n) Total Time:
When heights are strictly increasing (`height[0] < height[1] < ... < height[n-1]`):
1. **Slopes are decreasing:** `m_j = -2 * height[j]` becomes more and more negative as `j` increases (`m_0 > m_1 > m_2 ...`).
2. **Query points are increasing:** `x = height[i]` moves strictly from left to right.

Because both slopes and query points are monotonic, we can maintain the active lower envelope lines in a **Monotonic Deque of Lines**:
1. **Querying min at `x = height[i]`:**  
   The optimal line is always at the front of the deque. While line 0 is worse than line 1 at `x = height[i]`, permanently pop line 0 from the front:
   ```java
   while (deque.size() >= 2 && deque.get(0).eval(x) >= deque.get(1).eval(x)) {
       deque.pollFirst();
   }
   long minY = deque.peekFirst().eval(x);
   dp[i] = minY + (long) height[i] * height[i] + C;
   ```
2. **Adding the new line for stone `i`:**  
   A new line with slope `m_i = -2 * height[i]` is added to the back. If the new line makes the previous line completely redundant (the intersection of line `N` and `N-1` happens to the right of line `N-1` and `N-2`), pop the previous line from the back.

#### Complexity:
- Each line is inserted into the deque once and popped at most once.
- Amortized time per stone: **`O(1)`**.
- **Total Time Complexity:** **`O(n)` linear time!**
- **Total Space Complexity:** **`O(n)`** for the deque.

---

### Follow-Up 3: Variable Jump Limits (`maxJumps[i]`) & Trampolines

#### Q: What if each stone `i` has its own individual trampoline power `maxJumps[i]`, meaning from stone `i` you can jump at most `maxJumps[i]` stones forward?

#### Pull DP vs Push DP Perspective:
- **Pull DP (Looking backward):**
  Stone `i` asks: *"Who could have jumped to me?"*  
  Stone `j` can jump to `i` if and only if `j + maxJumps[j] >= i`.  
  Because `maxJumps[j]` is different for every stone, the historical candidate window `[j]` is no longer a simple contiguous range `[i - k, i - 1]`.
- **Push DP (Looking forward — Much Cleaner!):**
  Stone `i` has already computed its optimal `dp[i]`. It then "pushes" its value forward to update its reachable neighbors:
  ```java
  for (int i = 0; i < n; i++) {
      for (int step = 1; step <= maxJumps[i] && i + step < n; step++) {
          int next = i + step;
          dp[next] = Math.min(dp[next], dp[i] + Math.abs(height[next] - height[i]));
      }
  }
  ```
  Push DP naturally respects variable forward jump limits without needing complex inverted interval logic.
