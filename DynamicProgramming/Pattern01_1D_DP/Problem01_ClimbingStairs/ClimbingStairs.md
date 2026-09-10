# Problem 01: Climbing Stairs (LeetCode 70 - Easy)

---

## 1. Problem Statement & Rules

You are climbing a staircase. It takes `n` steps to reach the top.

Each time you can either climb **1** or **2** steps. In how many distinct ways can you climb to the top?

### Constraints
- $1 \le n \le 45$

### Visualizing the Choices

```
                        Step n
                       /      \
               take 1 /        \ take 2
                     v          v
                 Step n-1    Step n-2
```

To land on step $n$, you must have come from either:
1. Step $n - 1$ by taking a $1$-step stride.
2. Step $n - 2$ by taking a $2$-step stride.

Therefore:
$$\text{ways}(n) = \text{ways}(n - 1) + \text{ways}(n - 2)$$
This is isomorphic to the **Fibonacci sequence**:
- $n = 1 \implies 1$ way: `[1]`
- $n = 2 \implies 2$ ways: `[1, 1]`, `[2]`
- $n = 3 \implies 3$ ways: `[1, 1, 1]`, `[1, 2]`, `[2, 1]`
- $n = 4 \implies 5$ ways: $3 + 2 = 5$
- $n = 5 \implies 8$ ways: $5 + 3 = 8$

---

## 2. The 4-Stage Dynamic Programming Evolution

The user's comment in their submission outlined the gold-standard interview progression:
$$\text{Pure Recursion} \longrightarrow \text{Memoization (Top-Down)} \longrightarrow \text{Tabulation (Bottom-Up)} \longrightarrow \text{Space-Optimized } O(1)$$

```
                                    ways(5)
                                  /         \
                            ways(4)         ways(3)
                            /     \          /    \
                       ways(3)  ways(2)  ways(2) ways(1)
                       /     \
                   ways(2) ways(1)
```
Notice how subproblem `ways(3)` and `ways(2)` are solved redundantly multiple times. This overlapping subproblem structure is the textbook signal for Dynamic Programming!

---

## 3. All Implementations (From Brute Force to $O(\log n)$)

### Approach 1: Pure Recursion (Brute Force)
```java
public int climbStairs(int n) {
    if (n <= 1) return 1;
    return climbStairs(n - 1) + climbStairs(n - 2);
}
```
- **Time Complexity:** $O(2^n)$ (Binary recursion tree of height $n$).
- **Space Complexity:** $O(n)$ (Call stack depth).
- **Verdict:** TLE (Time Limit Exceeded) on LeetCode for $n \ge 40$.

---

### Approach 2: Top-Down DP (Memoization)
```java
public int climbStairs(int n) {
    int[] memo = new int[n + 1];
    return helper(n, memo);
}

private int helper(int n, int[] memo) {
    if (n <= 1) return 1;
    if (memo[n] != 0) return memo[n];
    return memo[n] = helper(n - 1, memo) + helper(n - 2, memo);
}
```
- **Time Complexity:** $O(n)$ (Each subproblem is computed exactly once).
- **Space Complexity:** $O(n)$ table + $O(n)$ recursion stack $= O(n)$.

---

### Approach 3: Bottom-Up DP (Tabulation)
```java
public int climbStairs(int n) {
    if (n <= 1) return 1;
    int[] dp = new int[n + 1];
    dp[0] = 1;
    dp[1] = 1;
    for (int i = 2; i <= n; i++) {
        dp[i] = dp[i - 1] + dp[i - 2];
    }
    return dp[n];
}
```
- **Time Complexity:** $O(n)$ (Single iterative pass).
- **Space Complexity:** $O(n)$ (DP array, no recursion call stack).

---

### Approach 4: Space-Optimized Iterative (User's Solution - Globally Optimal for Interviews)
Because computing state $i$ only requires the immediate two preceding states $i-1$ and $i-2$, we discard the full array and maintain two rolling variables:
```java
public int climbStairs(int n) {
    if (n <= 1) return 1;
    int prev2 = 1; // ways to step 0
    int prev1 = 1; // ways to step 1

    for (int i = 2; i <= n; i++) {
        int curr = prev1 + prev2;
        prev2 = prev1;
        prev1 = curr;
    }
    return prev1;
}
```
- **Time Complexity:** $O(n)$
- **Space Complexity:** $O(1)$

---

### Approach 5: Matrix Exponentiation ($O(\log n)$ Time - Senior Interview Flex)

```java
public int climbStairsMatrix(int n) {
    if (n <= 1) return 1;
    int[][] T = {{1, 1}, {1, 0}};
    power(T, n);
    return T[0][0]; // Equivalent to F(n+1)
}

private void power(int[][] M, int p) {
    int[][] res = {{1, 0}, {0, 1}}; // Identity matrix
    while (p > 0) {
        if ((p & 1) == 1) multiply(res, M);
        multiply(M, M);
        p >>= 1;
    }
    M[0][0] = res[0][0]; M[0][1] = res[0][1];
    M[1][0] = res[1][0]; M[1][1] = res[1][1];
}

private void multiply(int[][] A, int[][] B) {
    int x = A[0][0]*B[0][0] + A[0][1]*B[1][0];
    int y = A[0][0]*B[0][1] + A[0][1]*B[1][1];
    int z = A[1][0]*B[0][0] + A[1][1]*B[1][0];
    int w = A[1][0]*B[0][1] + A[1][1]*B[1][1];
    A[0][0] = x; A[0][1] = y;
    A[1][0] = z; A[1][1] = w;
}
```

---

#### 🎓 Deep Dive: How & Why Matrix Exponentiation Works

#### 1. Intuitive Derivation of the Transition Matrix ($T = \begin{pmatrix} 1 & 1 \\ 1 & 0 \end{pmatrix}$)

Look directly at the inside of your iterative `for` loop:
```java
int curr = 1 * prev1 + 1 * prev2;       // New top value (next step)
int next_prev2 = 1 * prev1 + 0 * prev2; // Old prev1 slides into prev2
```

Notice the coefficients in front of `prev1` and `prev2`:
* To compute `curr`: you take **`1`** of `prev1` and **`1`** of `prev2`.
* To slide `prev1` into `next_prev2`: you take **`1`** of `prev1` and **`0`** of `prev2`.

Arranging those 4 coefficients into a $2 \times 2$ grid gives our **Transition Matrix $T$**:
$$T = \begin{pmatrix} 1 & 1 \\ 1 & 0 \end{pmatrix}$$

##### The Matrix-Vector Multiplication Mechanics
Recall how matrix-vector multiplication works (row dot-product with column):
$$\begin{pmatrix} a & b \\ c & d \end{pmatrix} \begin{pmatrix} x \\ y \end{pmatrix} = \begin{pmatrix} a \cdot x + b \cdot y \\ c \cdot x + d \cdot y \end{pmatrix}$$

Now let $x = \text{prev1} = F_k$ and $y = \text{prev2} = F_{k-1}$:
$$\begin{pmatrix} 1 & 1 \\ 1 & 0 \end{pmatrix} \begin{pmatrix} \text{prev1} \\ \text{prev2} \end{pmatrix} = \begin{pmatrix} 1 \cdot \text{prev1} + 1 \cdot \text{prev2} \\ 1 \cdot \text{prev1} + 0 \cdot \text{prev2} \end{pmatrix} = \begin{pmatrix} \text{prev1} + \text{prev2} \\ \text{prev1} \end{pmatrix} = \begin{pmatrix} F_{k+1} \\ F_k \end{pmatrix}$$

##### Concrete Numerical Trace
Suppose we are at step $k = 2$:
* $F_2 = 2$ (`prev1 = 2`)
* $F_1 = 1$ (`prev2 = 1`)
Our state vector is $\begin{pmatrix} 2 \\ 1 \end{pmatrix}$.

Multiply by $T$:
$$\begin{pmatrix} 1 & 1 \\ 1 & 0 \end{pmatrix} \begin{pmatrix} 2 \\ 1 \end{pmatrix} = \begin{pmatrix} (1 \times 2) + (1 \times 1) \\ (1 \times 2) + (0 \times 1) \end{pmatrix} = \begin{pmatrix} 2 + 1 \\ 2 + 0 \end{pmatrix} = \begin{pmatrix} \mathbf{3} \\ \mathbf{2} \end{pmatrix} = \begin{pmatrix} F_3 \\ F_2 \end{pmatrix}$$

Multiply by $T$ again to take another step:
$$\begin{pmatrix} 1 & 1 \\ 1 & 0 \end{pmatrix} \begin{pmatrix} 3 \\ 2 \end{pmatrix} = \begin{pmatrix} (1 \times 3) + (1 \times 2) \\ (1 \times 3) + (0 \times 2) \end{pmatrix} = \begin{pmatrix} 3 + 2 \\ 3 + 0 \end{pmatrix} = \begin{pmatrix} \mathbf{5} \\ \mathbf{3} \end{pmatrix} = \begin{pmatrix} F_4 \\ F_3 \end{pmatrix}$$

##### Why This Connects to $T^n$
Advancing 1 step forward in your loop is equivalent to **multiplying by $T$ once**.
Advancing $n$ steps forward from base state $\begin{pmatrix} F_1 \\ F_0 \end{pmatrix} = \begin{pmatrix} 1 \\ 1 \end{pmatrix}$ is equivalent to multiplying by $T$ $n$ times:
$$\begin{pmatrix} F_{n+1} \\ F_n \end{pmatrix} = \underbrace{T \times T \times \dots \times T}_{n \text{ times}} \begin{pmatrix} F_1 \\ F_0 \end{pmatrix} = \mathbf{T^n} \begin{pmatrix} F_1 \\ F_0 \end{pmatrix}$$

By mathematical induction:
$$T^n = \begin{pmatrix} 1 & 1 \\ 1 & 0 \end{pmatrix}^n = \begin{pmatrix} F_{n+1} & F_n \\ F_n & F_{n-1} \end{pmatrix}$$
Notice that the top-left element $T^n[0][0]$ is always $F_{n+1} = \text{ways}(n)$!

---

#### 2. What is the Identity Matrix ($I$) and Why Do We Need It?

In standard scalar math, when accumulating a running product:
* For addition, you start with the **additive identity**: `int sum = 0;` ($x + 0 = x$)
* For scalar multiplication, you start with the **multiplicative identity**: `long product = 1;` ($x \times 1 = x$)

In matrix arithmetic, the **Identity Matrix ($I$)** is the matrix equivalent of the number $1$:
$$I = \begin{pmatrix} 1 & 0 \\ 0 & 1 \end{pmatrix}$$

For any matrix $M$:
$$M \times I = I \times M = M$$

**Verification:**
$$\begin{pmatrix} a & b \\ c & d \end{pmatrix} \begin{pmatrix} 1 & 0 \\ 0 & 1 \end{pmatrix} = \begin{pmatrix} a \cdot 1 + b \cdot 0 & a \cdot 0 + b \cdot 1 \\ c \cdot 1 + d \cdot 0 & c \cdot 0 + d \cdot 1 \end{pmatrix} = \begin{pmatrix} a & b \\ c & d \end{pmatrix}$$

In our code:
```java
int[][] res = {{1, 0}, {0, 1}}; // Initialized to Identity Matrix
```
If you initialized `res` to all zeros (`{{0, 0}, {0, 0}}`), multiplying any matrix by it would result in all zeros (just like multiplying by 0 in scalar math). $I$ ensures that the first multiplication $res \times M$ correctly becomes $M$.

---

#### 3. The Grand Analogy: How Scalar $a^b$ Becomes Matrix $M^b$ in $O(\log b)$

To truly understand Matrix Exponentiation, let's start with regular numbers you already know: **How do we compute $a^b$ (e.g., $3^{13}$) in $O(\log b)$ time?**

---

##### Part A: Regular Scalar Fast Power ($a^b$ in $O(\log b)$)

Suppose you want to compute $3^{13}$.
- **Naive approach:** $3 \times 3 \times 3 \times \dots$ (13 times) $\implies 12$ multiplications ($O(b)$ time).
- **The Binary Insight:** Write the exponent $13$ in binary:
  $$13 = 8 + 4 + 1 = 1101_2$$
  Therefore:
  $$3^{13} = 3^8 \times 3^4 \times 3^1$$

Notice the powers of 3: $3^1 \to 3^2 \to 3^4 \to 3^8 \to 3^{16}$.
Every term is simply the **square of the previous term**:
* $3^2 = 3 \times 3 = 9$
* $3^4 = 9 \times 9 = 81$
* $3^8 = 81 \times 81 = 6561$

Instead of multiplying by $3$ thirteen times, we can just **keep squaring the base** (`a = a * a`), and whenever the current binary bit of the exponent is `1`, we multiply that squared base into our running result (`res = res * a`)!

```java
// Standard Binary Exponentiation for numbers: a^b in O(log b)
long power(long a, long b) {
    long res = 1; // 1 is multiplicative identity
    while (b > 0) {
        if ((b & 1) == 1) { // If lowest bit is 1, take current power
            res = res * a;
        }
        a = a * a; // Square the base: a -> a^2 -> a^4 -> a^8...
        b >>= 1;   // Shift exponent right (b = b / 2)
    }
    return res;
}
```

###### 🔍 Trace of $3^{13}$ ($b = 13 = 1101_2$):
| Step | Exponent $b$ | Bit (`b & 1`) | Running Result `res` | Base $a$ | Next $b$ (`b >>= 1`) |
|---|---|---|---|---|---|
| **Init** | $13$ (`1101`) | — | `res = 1` | $a = 3$ ($3^1$) | — |
| **Iter 1** | $13$ (`1101`) | **1** (Odd) | `res = 1 * 3 = 3` | $a = 3 \times 3 = 9$ ($3^2$) | $b = 6$ (`0110`) |
| **Iter 2** | $6$ (`0110`) | **0** (Even) | `res = 3` *(skipped)* | $a = 9 \times 9 = 81$ ($3^4$) | $b = 3$ (`0011`) |
| **Iter 3** | $3$ (`0011`) | **1** (Odd) | `res = 3 * 81 = 243` | $a = 81 \times 81 = 6561$ ($3^8$) | $b = 1$ (`0001`) |
| **Iter 4** | $1$ (`0001`) | **1** (Odd) | `res = 243 * 6561 = 1,594,323` | $a = 6561 \times 6561$ | $b = 0$ (`0000`) |
| **End** | $0$ | — | **$1,594,323$ ($= 3^{13}$)** | Loop terminates | — |

**Result:** In just **4 multiplications** (instead of 13), we calculated $3^{13}$!

---

##### Part B: Direct 1-to-1 Mapping from Scalar $a^b$ to Matrix $M^b$

Now, what if the base is not a number $a = 3$, but a matrix $M = \begin{pmatrix} 1 & 1 \\ 1 & 0 \end{pmatrix}$?

**The algorithm is 100% identical!** 
We don't change a single step of the logic. We only replace the scalar operations with matrix equivalents:

| Concept | Scalar Fast Power ($a^b$) | Matrix Fast Power ($M^b$) | Why the exact 1-to-1 match? |
|---|---|---|---|
| **The Base** | `long a = 3;` | `int[][] M = {{1, 1}, {1, 0}};` | The object being multiplied |
| **The Exponent** | `long b = 13;` | `int p = 13;` | Still just a normal integer! |
| **Starting Identity** | `long res = 1;` | `int[][] res = {{1, 0}, {0, 1}};` | $x \times 1 = x$, and $M \times I = M$ |
| **If bit is 1 (`& 1`)** | `res = res * a;` | `multiply(res, M);` | Accumulate current power into `res` |
| **Square the Base** | `a = a * a;` | `multiply(M, M);` | $M \to M^2 \to M^4 \to M^8 \dots$ |
| **Halve the Exponent** | `b >>= 1;` | `p >>= 1;` | Move to next binary bit |

---

##### Part C: Side-by-Side Code Comparison

Look at the two implementations side by side:

```java
// ==========================================
// 1. SCALAR VERSION (a^b)
// ==========================================
long powerScalar(long a, long b) {
    long res = 1;

    while (b > 0) {
        if ((b & 1) == 1) {
            res = res * a;
        }
        a = a * a;
        b >>= 1;
    }

    return res;
}

// ==========================================
// 2. MATRIX VERSION (M^p)
// ==========================================
void powerMatrix(int[][] M, int p) {
    int[][] res = {{1, 0}, {0, 1}}; // Identity matrix (the matrix "1")

    while (p > 0) {
        if ((p & 1) == 1) {
            multiply(res, M);       // res = res * M
        }
        multiply(M, M);             // M = M * M
        p >>= 1;
    }

    // Copy res back to M
    copy(M, res);
}
```

Every single line in `powerMatrix` is an exact clone of `powerScalar`!
* In scalar, multiplying two numbers takes $O(1)$ time.
* In a $2 \times 2$ matrix, multiplying two matrices takes $(2 \times 2 \times 2) = 8$ scalar multiplications and $4$ additions $\implies$ **still $O(1)$ time!**
* Therefore, the entire loop runs in:
  $$\text{number of bits in } n = \log_2(n) \text{ iterations} \times O(1) \text{ matrix mult} = \mathbf{O(\log n) \text{ time!}}$$

---

## 4. Deep Walkthrough of User's Solution

```java
if (n <= 1) return 1;
int prev1 = 1;
int prev2 = 1;
int curr = 0;

for (int i = 2; i <= n; i++) {
    curr = prev1 + prev2;
    prev2 = prev1;
    prev1 = curr;
}

return prev1;
```

### Invariant & Base Case Proof
* **Base Case:** At $n = 0$, there is $1$ way (standing still, the empty sequence). At $n = 1$, there is $1$ way (taking a $1$-step). Thus, `prev2 = 1` and `prev1 = 1`.
* **Loop Invariant:** At the beginning of iteration $i$:
  - `prev2` stores $\text{ways}(i - 2)$
  - `prev1` stores $\text{ways}(i - 1)$
* **Transition:** `curr = prev1 + prev2` computes $\text{ways}(i)$.
* **Shift:** `prev2 = prev1` and `prev1 = curr` prepares the rolling window for step $i + 1$.
* **Termination:** When the loop finishes at $i = n$, `prev1` holds $\text{ways}(n)$.

---

## 5. Subtle Pitfalls & Edge Cases

1. **Base Case $n = 0$ vs $n = 1$:**
   - In combinatorial problems, $\text{ways}(0) = 1$ is an essential identity (1 way to take 0 steps: do nothing). If you set $\text{ways}(0) = 0$, the formula $\text{ways}(2) = \text{ways}(1) + \text{ways}(0) = 1 + 0 = 1$ produces the wrong result! $\text{ways}(2)$ must be $2$.
2. **Integer Overflow for Large $N$:**
   - For $n \le 45$, $\text{ways}(45) = 1,836,311,903$, which fits within a signed 32-bit integer (`Integer.MAX_VALUE` is $2,147,483,647$).
   - For $n \ge 47$, $\text{ways}(n)$ overflows 32-bit `int` and requires `long` or modulo arithmetic ($10^9 + 7$).
3. **Binet's Formula Precision Loss:**
   - While $F(n) = \frac{1}{\sqrt{5}}\left(\phi^n - \psi^n\right)$ gives an $O(1)$ math formula, floating-point rounding errors in `Math.pow` and `Math.sqrt` make it unreliable in production for large $n$.

---

## 6. Comparison Table of Approaches

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Verdict |
|---|---|---|---|---|---|
| **1. Pure Recursion** | $O(2^n)$ | $O(n)$ | Matches definition | Exponential runtime (TLE) | ❌ Must not stop here |
| **2. Top-Down Memo** | $O(n)$ | $O(n)$ | Intuitive cache | Stack overhead | 🟡 Good discussion starter |
| **3. Bottom-Up Tabulation** | $O(n)$ | $O(n)$ | No recursion | $O(n)$ extra memory | 🟡 Solid |
| **4. Space-Optimized (User)** | $O(n)$ | $O(1)$ | Optimal memory, clean | None | 🟢 **Standard Interview Gold** |
| **5. Matrix Exponentiation** | $O(\log n)$ | $O(1)$ | Sub-linear time | Higher code complexity | 💎 **Senior/Staff Flex** |

---

## 7. High-Yield Interview Follow-Up Questions

1. **What if you can climb 1, 2, or up to $k$ steps at a time?**
   - Recurrence generalizes to:
     $$\text{ways}(n) = \sum_{j=1}^{\min(k, n)} \text{ways}(n - j)$$
   - Can be computed in $O(n \cdot k)$ with a simple loop, or optimized to $O(n)$ using a **Sliding Window Sum** over the last $k$ values!
2. **What if each step has a cost, and we want the minimum total cost to reach the top?**
   - This transforms the problem from *counting paths* to *optimization* $\implies$ [LC 746 — Min Cost Climbing Stairs](https://leetcode.com/problems/min-cost-climbing-stairs/):
     $$dp[i] = \text{cost}[i] + \min(dp[i-1], dp[i-2])$$
3. **What if some steps are broken (forbidden)?**
   - Introduce a boolean check: if step $i$ is broken, set $\text{ways}(i) = 0$.
