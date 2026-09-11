# Problem 02: Unique Paths (LeetCode 62 - Medium)

---

## 1. Problem Statement & Rules

There is a robot on an $m \times n$ grid. The robot is initially located at the **top-left corner** (i.e., `grid[0][0]`). 

The robot tries to move to the **bottom-right corner** (i.e., `grid[m - 1][n - 1]`). The robot can only move either **DOWN** or **RIGHT** at any point in time.

Given the two integers $m$ and $n$, return the **number of possible unique paths** that the robot can take to reach the bottom-right corner.

---

### Constraints
- $1 \le m, n \le 100$
- The test cases are generated so that the answer will be less than or equal to $2 \times 10^9$ (fits in a standard 32-bit signed integer).

---

### Grid Geometry & Directions

```
      Start (0, 0)
        ┌───────┬───────┬───────┬───────┐
        │   🤖  │   ▶   │   ▶   │       │   (Right moves: n - 1 times)
        ├───────┼───────┼───────┼───────┤
        │   ▼   │       │       │       │
        ├───────┼───────┼───────┼───────┤
        │       │       │       │   🎯  │   Goal (m - 1, n - 1)
        └───────┴───────┴───────┴───────┘
          (Down moves: m - 1 times)
```

### Examples

| Example | $m$ (Rows) | $n$ (Cols) | Output | Explanation |
|---|---|---|---|---|
| **Ex 1** | `3` | `7` | **`28`** | Robot takes 2 Down and 6 Right moves $\implies \binom{8}{2} = 28$. |
| **Ex 2** | `3` | `2` | **`3`** | Path 1: `D -> D -> R`<br>Path 2: `D -> R -> D`<br>Path 3: `R -> D -> D` |
| **Ex 3** | `1` | `1` | **`1`** | Already at the destination; 0 moves needed $\implies 1$ trivial path. |
| **Ex 4** | `1` | `10` | **`1`** | Only 1 row; robot can only move Right. |
| **Ex 5** | `10` | `1` | **`1`** | Only 1 column; robot can only move Down. |

---

## 2. Core Mental Model & Algorithmic Insights

### 1. The Grid as a Directed Acyclic Graph (DAG)
Because the robot can only move **DOWN** ($i \to i + 1$) and **RIGHT** ($j \to j + 1$), any path moves strictly in increasing index order. There are **no cycles** possible in this grid!

For any cell $(i, j)$, there are only **two possible predecessors** from which the robot could have entered:
1. From the cell **directly above**: $(i - 1, j)$ via a DOWN move.
2. From the cell **directly to the left**: $(i, j - 1)$ via a RIGHT move.

By the Rule of Sum in combinatorics:
$$\mathbf{dp[i][j] = dp[i - 1][j] + dp[i][j - 1]}$$

```
                (i - 1, j) [Top]
                    │
                    ▼ (Down move)
 (i, j - 1) ──────► (i, j)
   [Left]  (Right move)
```

---

### 2. Base Cases
- **Row 0:** To reach any cell $(0, j)$ on the first row, the robot has no top neighbor and must move exclusively RIGHT from $(0, 0)$. There is exactly **1 path**:
  $$dp[0][j] = 1 \quad \forall \; 0 \le j < n$$
- **Column 0:** To reach any cell $(i, 0)$ on the first column, the robot has no left neighbor and must move exclusively DOWN from $(0, 0)$. There is exactly **1 path**:
  $$dp[i][0] = 1 \quad \forall \; 0 \le i < m$$

---

### 3. The Pascal's Triangle Equivalence
If you rotate the $m \times n$ DP table by 45 degrees, the values in the grid are identical to **Pascal's Triangle**:

```
Grid (3 x 7):
Row 0:   1   1   1   1   1   1   1
Row 1:   1   2   3   4   5   6   7
Row 2:   1   3   6  10  15  21  28  <-- Pascal's Numbers!
```

Every cell $(i, j)$ stores the binomial coefficient:
$$dp[i][j] = \binom{i + j}{i} = \binom{i + j}{j}$$

---

## 3. Deep Walkthrough of User's Solution & 4-Tier Evolution

The user submitted all 4 standard paradigms of dynamic programming:

```
                  Stage 1: Pure Recursion (O(2^(m+n)) Time, O(m+n) Stack)
                                         │
                                         ▼
                   Stage 2: Top-Down Memoization (O(m * n) Time, O(m * n) Space)
                                         │
                                         ▼
                   Stage 3: Bottom-Up Tabulation (O(m * n) Time, O(m * n) Space)
                                         │
                                         ▼
            Stage 4: Space-Optimized Rolling 1D Array (O(m * n) Time, O(n) Space)
```

---

### Analysis of User's Stage 4 (1D In-Place Space Optimization)

```java
public int uniquePaths(int m, int n) {
    int[] dp = new int[n];
    
    Arrays.fill(dp, 1);
    for (int i = 1; i < m; i++) {
        for (int j = 1; j < n; j++) {
            dp[j] = dp[j] + dp[j - 1];
        }
    }

    return dp[n - 1];
}
```

### Invariant & Correctness Proof
At row $i$ and column $j$:
1. **`dp[j]` before update:** Contains the value from the previous row $i - 1$ at column $j$ (the cell directly above: $dp[i - 1][j]$).
2. **`dp[j - 1]` after update:** Has already been updated in the current inner loop iteration for row $i$, so it contains the value from cell $(i, j - 1)$ (the cell directly to the left: $dp[i][j - 1]$).
3. **The update `dp[j] = dp[j] + dp[j - 1]`** evaluates precisely to:
   $$dp_{\text{new}}[j] = dp_{\text{old}}[j] + dp_{\text{new}}[j - 1] \iff dp[i][j] = dp[i - 1][j] + dp[i][j - 1]$$
4. **Result:** Compresses memory from $O(m \times n)$ down to **$O(n)$** with zero array reallocations!

> [!TIP]
> **Orientation Optimization ($O(\min(m, n))$ Memory):**  
> If $m < n$, we can transpose the iteration so the 1D array length is $\min(m, n)$:
> ```java
> if (m > n) return uniquePaths(n, m); // Ensure n is always <= m!
> ```

---

## 4. The Globally Optimal Interview Solution: Combinatorics ($O(\min(m, n))$ Time, $O(1)$ Space)

---

### Step 1: The Physical Move Intuition
To travel from top-left $(0, 0)$ to bottom-right $(m - 1, n - 1)$:
- The robot must make **exactly $m - 1$ DOWN steps** ($D$).
- The robot must make **exactly $n - 1$ RIGHT steps** ($R$).
- **Total steps = $(m - 1) + (n - 1) = m + n - 2$**.

Every single unique path is simply a different sequence of these $D$'s and $R$'s.  
For example, in a $3 \times 2$ grid:
- Down moves needed: $3 - 1 = 2$ (`D`, `D`)
- Right moves needed: $2 - 1 = 1$ (`R`)
- Total moves: $3$
- The unique paths are the different rearrangements of `[D, D, R]`:
  1. `D -> D -> R`
  2. `D -> R -> D`
  3. `R -> D -> D`

Total unique paths = **3**. But how do we compute this mathematically for any $m$ and $n$?

---

### Step 2: What is `!` (Factorial) with Simple Math Logic?

The exclamation mark `!` represents a **Factorial**:
$$k! = k \times (k - 1) \times (k - 2) \times \dots \times 2 \times 1$$

#### The Intuition: "Arranging Items in Slots"
Suppose you have 3 **distinct** letters: `[A, B, C]`. How many unique words can you make?
- For the **1st slot**, you have **3** choices (`A`, `B`, or `C`).
- For the **2nd slot**, you have **2** choices remaining.
- For the **3rd slot**, you have **1** choice remaining.
- **Total arrangements = $3 \times 2 \times 1 = 3! = 6$ ways**:
  `ABC`, `ACB`, `BAC`, `BCA`, `CAB`, `CBA`.

---

### Step 3: Why Do We Divide by `!`? (Handling Duplicate Moves)

In our grid path, the moves are **NOT distinct**:
- All `D` moves are identical to each other.
- All `R` moves are identical to each other.

Imagine for a moment that the two `D` moves were labeled as different: $D_1$ and $D_2$.  
Then we would have $3! = 6$ arrangements:
```
  Arrangements with Distinct D's         Actual Path for Robot
  ---------------------------------       ---------------------
  (D1, D2, R)  and  (D2, D1, R)    ───►   D -> D -> R   (Counted twice!)
  (D1, R, D2)  and  (D2, R, D1)    ───►   D -> R -> D   (Counted twice!)
  (R, D1, D2)  and  (R, D2, D1)    ───►   R -> D -> D   (Counted twice!)
```

Because swapping $D_1$ and $D_2$ does not change the path, every real path is **overcounted $2! = 2 \times 1 = 2$ times**!

To remove the duplicate overcounting:
- **Divide by $(m - 1)!$** to eliminate duplicates from identical `D` moves.
- **Divide by $(n - 1)!$** to eliminate duplicates from identical `R` moves.

This gives the universal **Combinations formula**:
$$\mathbf{\text{Total Unique Paths} = \frac{(\text{Total Moves})!}{(\text{Down Moves})! \times (\text{Right Moves})!} = \frac{(m + n - 2)!}{(m - 1)! \times (n - 1)!} = \binom{m + n - 2}{m - 1}}$$

---

### Step 4: The "Magic" Cancellation (Why We Don't Compute Huge Factorials)

Suppose $m = 3$ and $n = 7$:
- Total moves: $N = 3 + 7 - 2 = 8$.
- Down moves: $k = 3 - 1 = 2$.
- Right moves: $N - k = 7 - 1 = 6$.

Let's write out the full factorials explicitly without skipping any numbers:

$$\binom{8}{2} = \frac{8!}{2! \times 6!} = \frac{8 \times 7 \times \mathbf{6 \times 5 \times 4 \times 3 \times 2 \times 1}}{(2 \times 1) \times \mathbf{(6 \times 5 \times 4 \times 3 \times 2 \times 1)}}$$

Notice that the entire tail $\mathbf{6 \times 5 \times 4 \times 3 \times 2 \times 1}$ ($6!$) appears in **both** the numerator and denominator!

We can cancel it out completely:

$$\binom{8}{2} = \frac{8 \times 7 \times \cancel{\mathbf{6 \times 5 \times 4 \times 3 \times 2 \times 1}}}{(2 \times 1) \times \cancel{\mathbf{(6 \times 5 \times 4 \times 3 \times 2 \times 1)}}} = \frac{8 \times 7}{2 \times 1} = \frac{8 \times 7}{1 \times 2}$$

Look closely at what remains:
- **Numerator:** Exactly **2** numbers counting down from $8$: $[8, 7]$
- **Denominator:** Exactly **2** numbers counting up from $1$: $[1, 2]$

> [!TIP]
> **The Key Mathematical Pattern:**  
> In **any** $\binom{N}{k}$, the larger factorial $(N - k)!$ always cancels out completely!  
> What is left is:
> - The top has **$k$ numbers** counting down: $N \times (N - 1) \times (N - 2) \times \dots \times (N - k + 1)$
> - The bottom has **$k$ numbers** counting up: $1 \times 2 \times 3 \times \dots \times k$

---

### Step 5: Why Naive Code Fails (The Integer Overflow Disaster)

Why can't we just write a simple `factorial()` function in Java?
```java
// ❌ WRONG: THIS WILL OVERFLOW AND RETURN GARBAGE / NEGATIVE NUMBERS!
return fact(m + n - 2) / (fact(m - 1) * fact(n - 1));
```

Look at how dangerously fast factorials grow:
- $10! = 3,628,800$
- $13! = 6,227,020,800$ $\implies$ **overflows a 32-bit `int`** (max $\approx 2.14 \times 10^9$)
- $21! \approx 5.1 \times 10^{19}$ $\implies$ **overflows a 64-bit `long`** (max $\approx 9.22 \times 10^{18}$)

If $m = 100$ and $n = 100$, $N = 198$.  
$198!$ has **over 370 digits**! The computer will overflow and crash into negative values during `fact(198)` before it ever reaches the division sign.

---

### Step 6: How $\frac{8!}{2! \times 6!}$ Gets Converted Into the `for` Loop (The Detailed Bridge)

Let us connect the math to the code piece-by-piece so there is zero mystery.

#### The Simplified Math We Want to Calculate:
$$\frac{8 \times 7}{1 \times 2}$$

Notice that we can split this single fraction into a product of **2 smaller fractions**:
$$\frac{8 \times 7}{1 \times 2} = \left( \frac{8}{1} \right) \times \left( \frac{7}{2} \right)$$

Look at the two terms:
- **Term 1:** Numerator $= 8$, Denominator $= 1 \implies \frac{8}{1}$
- **Term 2:** Numerator $= 7$, Denominator $= 2 \implies \frac{7}{2}$

#### How Do We Generate These Numbers in a `for` Loop?
Since there are **$k = 2$ terms**, our loop should run **$k$ times**:
```java
for (int i = 1; i <= k; i++)
```

Now watch how each iteration $i$ generates the exact numbers we need:

| Loop Iteration $i$ | Target Numerator | How Formula `(totalSteps - i + 1)` Produces It | Target Denominator | How Formula `i` Produces It | Fraction Formed |
|:---:|:---:|:---:|:---:|:---:|:---:|
| **$i = 1$** | **`8`** | $8 - 1 + 1 = \mathbf{8}$ | **`1`** | $i = \mathbf{1}$ | $\mathbf{\frac{8}{1}}$ |
| **$i = 2$** | **`7`** | $8 - 2 + 1 = \mathbf{7}$ | **`2`** | $i = \mathbf{2}$ | $\mathbf{\frac{7}{2}}$ |

Look at why the numerator formula is `totalSteps - i + 1`:
- At $i = 1$: `totalSteps - 1 + 1` $= totalSteps$ (starts at the maximum, $8$).
- At $i = 2$: `totalSteps - 2 + 1` $= totalSteps - 1$ (decreases by 1 to $7$).
- At $i = 3$: `totalSteps - 3 + 1` $= totalSteps - 2$ (decreases by 1 to $6$, and so on).

It literally counts down: $8, 7, 6, \dots$!  
Meanwhile, the denominator `i` counts up: $1, 2, 3, \dots$!

---

#### The Java Code:
```java
public static int uniquePathsCombinatorics(int m, int n) {
    int totalSteps = m + n - 2; // e.g., 8
    int k = Math.min(m - 1, n - 1); // e.g., min(2, 6) = 2

    long result = 1; // Accumulator starts at 1
    for (int i = 1; i <= k; i++) {
        // Multiply by the next descending numerator, then immediately divide by i
        result = result * (totalSteps - i + 1) / i;
    }

    return (int) result;
}
```

---

#### Step-by-Step State of Variables During Execution ($m = 3, n = 7$):

Let's watch what the computer memory does line-by-line:

- **Before Loop:**
  `totalSteps = 8`, `k = 2`, `result = 1`

- **Iteration 1 ($i = 1$):**
  - Numerator part: `(totalSteps - i + 1) = (8 - 1 + 1) = 8`
  - Multiplication: `result * 8 = 1 * 8 = 8`
  - Division: `8 / i = 8 / 1 = 8`
  - Memory now holds: `result = 8` (which is $\frac{8}{1}$)

- **Iteration 2 ($i = 2$):**
  - Numerator part: `(totalSteps - i + 1) = (8 - 2 + 1) = 7`
  - Multiplication: `result * 7 = 8 * 7 = 56`
  - Division: `56 / i = 56 / 2 = 28`
  - Memory now holds: `result = 28` (which is $\frac{8 \times 7}{1 \times 2}$)

- **Loop Terminated ($i = 3 > k$):**
  - Returns `(int) result = 28`!

---

### Step 7: A Second Example to Cement the Pattern ($\binom{10}{3}$)

Suppose we have a grid where $totalSteps = 10$ and $k = 3$:
$$\binom{10}{3} = \frac{10!}{3! \times 7!} = \frac{10 \times 9 \times 8 \times \cancel{7!}}{(1 \times 2 \times 3) \times \cancel{7!}} = \frac{10 \times 9 \times 8}{1 \times 2 \times 3} = \left(\frac{10}{1}\right) \times \left(\frac{9}{2}\right) \times \left(\frac{8}{3}\right)$$

Watch how the loop executes for $k = 3$:
1. **$i = 1$:** `result = 1 * (10 - 1 + 1) / 1 = 1 * 10 / 1 = 10`
2. **$i = 2$:** `result = 10 * (10 - 2 + 1) / 2 = 10 * 9 / 2 = 90 / 2 = 45`
3. **$i = 3$:** `result = 45 * (10 - 3 + 1) / 3 = 45 * 8 / 3 = 360 / 3 = 120`

Final Answer = **120**!

---

### Step 8: Why Integer Division `/ i` NEVER Loses Decimals

> [!NOTE]
> **Common Concern:**  
> *"In Java, integer division `7 / 2 = 3` discards decimals! Won't `result * ... / i` lose precision?"*  
>
> **The Beautiful Mathematical Proof:**  
> Look at the order of operations in Java:  
> `result = (result * (totalSteps - i + 1)) / i;`  
> Notice that **multiplication happens FIRST**, before division!  
>
> At step $i$, `result` already represents $\binom{\text{something}}{i - 1}$.  
> When you multiply by the next term, the numerator becomes the product of $i$ **consecutive integers**.  
> **Universal Math Fact:** The product of any $i$ consecutive integers is **always divisible by $i!$ without any remainder!**  
> - For $i = 2$: one of any two consecutive numbers is always even (divisible by 2).
> - For $i = 3$: one of any three consecutive numbers is always divisible by 3.
> - Therefore, `(result * numerator)` is **guaranteed to be an exact multiple of $i$**.  
> There is **NEVER a fractional remainder**! The division is always 100% exact integer arithmetic.

---

## 5. Visual Step-by-Step Decision Trace

Let us trace a $3 \times 7$ grid:

```
========================================================================================
Row \ Col |   Col 0   |   Col 1   |   Col 2   |   Col 3   |   Col 4   |   Col 5   |   Col 6
========================================================================================
 Row 0    |     1     |     1     |     1     |     1     |     1     |     1     |     1   
 Row 1    |     1     |     2     |     3     |     4     |     5     |     6     |     7   
 Row 2    |     1     |     3     |     6     |    10     |    15     |    21     |    28   
========================================================================================
```

- Total Steps: $(3 - 1) + (7 - 1) = 8$ steps.
- Combinatorics: $\binom{8}{2} = \frac{8 \times 7}{2 \times 1} = \mathbf{28}$.
- Final Destination `dp[2][6]` = **`28`**.

---

## 6. Subtle Pitfalls & Edge Cases

| Scenario | Values | Expected | Why / How It Behaves |
|---|---|:---:|---|
| **Single Cell** | $m = 1, n = 1$ | **`1`** | Robot starts at $(0, 0)$ and is already at $(0, 0)$. Total steps $= 0$. $\binom{0}{0} = 1$. |
| **Single Row** | $m = 1, n = 10$ | **`1`** | Robot cannot move Down. Only path is moving Right 9 times. |
| **Single Column** | $m = 10, n = 1$ | **`1`** | Robot cannot move Right. Only path is moving Down 9 times. |
| **Symmetric Grid** | $m = 7, n = 3$ | **`28`** | Swapping rows and columns produces identical path counts ($\binom{8}{2} = \binom{8}{6} = 28$). |
| **32-Bit Overflow** | $m = 23, n = 12$ | **`193,536,720`** | Fits in 32-bit signed int, but naive intermediate multiplication overflows unless using 64-bit `long result`. |

---

## 7. Comprehensive Complexity & Trade-off Comparison

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **1. Recursion** | $O(2^{m+n})$ | $O(m + n)$ stack | Direct translation of subproblems. | Exponential TLE; massive overlapping subproblems. | Whiteboard only. |
| **2. Memoization** | $O(m \cdot n)$ | $O(m \cdot n)$ table + stack | Computes only reachable states. | Call stack recursion overhead. | Good bridge. |
| **3. Tabulation** | $O(m \cdot n)$ | $O(m \cdot n)$ table | Iterative; easy to reconstruct path. | Allocates full $m \times n$ matrix. | Very standard and safe. |
| **4. 1D Array Space-Optimized** | $O(m \cdot n)$ | $\mathbf{O(n)}$ | In-place update; minimal allocations. | Cannot easily reconstruct paths. | **Standard DP Gold Standard.** |
| **5. Combinatorics Math** | $\mathbf{O(\min(m, n))}$ | $\mathbf{O(1)}$ | **Instantaneous calculation; $O(1)$ auxiliary space.** | Breaks if obstacles are added ([Unique Paths II](https://leetcode.com/problems/unique-paths-ii/)). | 🏆 **Interviewer Wow Factor! Mention both DP & Math.** |

---

## 8. High-Yield Interview Follow-Up Questions

### Follow-Up 1: Unique Paths II (LeetCode 63 - Grid with Obstacles)
- **Twist:** An obstacle grid where `grid[i][j] = 1` represents an obstacle the robot cannot pass through.
- **Why Combinatorics Breaks:** Obstacles destroy the uniform symmetry of grid paths. $\binom{m+n-2}{m-1}$ is no longer valid.
- **Why DP Shines:** Simply add a guard condition:
  $$\text{if } \text{obstacleGrid}[i][j] == 1 \implies dp[i][j] = 0$$
  Otherwise: $dp[i][j] = dp[i - 1][j] + dp[i][j - 1]$.

### Follow-Up 2: Minimum Path Sum (LeetCode 64)
- **Twist:** Each cell has a non-negative weight. Find a path from top-left to bottom-right that minimizes the sum of numbers along its path.
- **Transition:** Instead of summing paths ($+$), take the minimum path cost ($\min$):
  $$dp[i][j] = \text{grid}[i][j] + \min\big(dp[i - 1][j],\; dp[i][j - 1]\big)$$

### Follow-Up 3: What if Diagonal Moves are Allowed (King's Moves)?
- If the robot can move **DOWN**, **RIGHT**, and **DIAGONALLY DOWN-RIGHT**:
  $$dp[i][j] = dp[i - 1][j] + dp[i][j - 1] + dp[i - 1][j - 1]$$
  These counts are the famous **Delannoy numbers**!

---

## 9. Java Verification Test Suite
The full test suite with all 6 implementations, combinatorics calculation, visual trace, and 13 unit tests is available at:
👉 [`UniquePaths.java`](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem02_UniquePaths/UniquePaths.java)
