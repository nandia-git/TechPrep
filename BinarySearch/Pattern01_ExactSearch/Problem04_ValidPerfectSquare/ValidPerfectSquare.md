# Valid Perfect Square — Complete Interview Guide

> **Pattern:** `Pattern 01: Classic Exact Match (Numerical Domain)`  
> **Curriculum Phase:** `Phase 1: Reboot — Classic Exact Search (Problem 04)`  
> **LeetCode #:** `LC 367`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 1, high = num (Value domain)` |
| **2. Monotonic Predicate** | `(long) mid * mid == num` |
| **3. Target Type** | **Exact Match (Template A: low <= high)** |
| **4. Boundary Invariant** | If mid * mid == num, return true. If mid * mid < num, low = mid + 1. If mid * mid > num, high = mid - 1. |
| **5. Edge Cases & Hazards** | num = 1, 32-bit integer overflow on multiplication requiring (long) cast. |

---

## ChatGPT Pattern Mastery Insight

> Reinforces that binary search is an abstract algorithmic property of monotonic functions, requiring zero allocated memory.

---


## 1. Problem Statement

Given a positive integer `num`, return `true` if `num` is a **perfect square** or `false` otherwise.

A **perfect square** is an integer that is the square of an integer (i.e., there exists an integer $x$ such that $x \times x = num$).

**Constraint:** You must **not** use any built-in library function, such as `Math.sqrt`.

### Example 1
```text
Input: num = 16
Output: true
Explanation: 4 * 4 = 16 and 4 is an integer.
```

### Example 2
```text
Input: num = 14
Output: false
Explanation: 3.742 * 3.742 = 14, but 3.742 is not an integer.
```

### Constraints:
* $1 \le num \le 2^{31} - 1$ (`Integer.MAX_VALUE`)

---

# 2. Core Mental Model: Exact Match Binary Search

The function $f(x) = x^2$ is **strictly monotonically increasing** for all integers $x \ge 0$:

```text
x:    0   1   2   3    4    5    6    ...
x²:   0   1   4   9   16   25   36    ...
      Strictly increasing search space -> Binary Search applies!
```

Since the space is sorted, at any candidate $mid$:

```text
mid² == num   -> Found! Return true.
mid² >  num   -> mid is too large -> answer must be to the left  -> high = mid - 1
mid² <  num   -> mid is too small -> answer must be to the right -> low  = mid + 1
```

If the search space is exhausted (`low > high`) without finding an exact match, `num` is **not a perfect square**.

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public boolean isPerfectSquare(int num) {
        int low = 0;
        int high = num;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if ((long) mid * mid == num) {
                return true;
            } else if ((long) mid * mid > num) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return false;
    }
}
```

### Key Highlights of Your Code:

1. **Exact Match Loop (`low <= high`):**
   - Because we are looking for a single exact integer whose square equals `num`, the standard exact search condition `while (low <= high)` is completely natural.
   - If found, it returns `true` immediately.

2. **Crucial 64-Bit Integer Casting:**
   - `(long) mid * mid`: The cast happens **before** multiplication.
   - If `mid = 1,000,000`, `mid * mid = 1,000,000,000,000`, which overflows 32-bit signed integers ($2 \times 10^9$).
   - Casting `mid` to `long` ensures the multiplication occurs in 64-bit space, preventing integer wrap-around.

3. **Overflow-Safe Midpoint:**
   - `low + (high - low) / 2` prevents `low + high` from overflowing when `high` is close to `Integer.MAX_VALUE`.

---

# 4. Critical Optimization: Tightening the Upper Bound ($high$)

In your solution:
```java
int low = 1;
int high = num;
```
For $num = 1,000,000$, we search between $1$ and $1,000,000$.

Notice:
For any $num \ge 4$:
$$\left(\frac{num}{2}\right)^2 = \frac{num^2}{4} \ge num$$

* For $num = 16$: $\sqrt{16} = 4 \le 16 / 2 = 8$.
* For $num = 100$: $\sqrt{100} = 10 \le 100 / 2 = 50$.
* For $num = 10^6$: $\sqrt{10^6} = 1000 \le 10^6 / 2 = 500,000$.

Therefore, for all $num > 1$, the square root is **guaranteed to be $\le num / 2$**!

### Optimized Initialization:
```java
if (num < 2) return true; // 1 * 1 = 1

long low = 2;
long high = num / 2; // Cuts the search space in half immediately!
```

---

# 5. All Alternative & Optimal Solutions

Interviewers frequently ask for alternative mathematical or iterative approaches. Here are the 4 main ways to solve this problem:

---

### Approach 1: Binary Search (Optimal for Interviews)
* **Time Complexity:** $O(\log num)$
* **Space Complexity:** $O(1)$
* Standard, intuitive, and robust against overflow with `long`.

---

### Approach 2: Newton's Method (The Rectangle Averaging Intuition)

Newton's method (historically known as the **Babylonian Method**) is simple to understand without calculus using the **Rectangle Analogy**:

#### 1. The Rectangle Analogy:
Suppose you want to find the square root of $16$.
A square root is just the side length of a **square** whose area is $16$:
$$\text{side} \times \text{side} = 16$$

Now, make a wild guess for the side, say **$r = 8$**.
If one side of a rectangle of area $16$ is $8$, what must the other side be?
$$\text{other side} = \frac{\text{area}}{\text{guess}} = \frac{16}{8} = 2$$

Notice what happened:
* Your guess **$8$** was **too large**.
* The counterpart side **$2$** became **too small**.
* The real answer ($\sqrt{16} = 4$) **MUST lie somewhere in between $8$ and $2$**!

#### 2. How to Make a Better Guess:
What is the most logical next guess between $8$ and $2$?
> **Take their average!**

$$\text{next guess} = \frac{8 + 2}{2} = 5$$

Now repeat with guess $r = 5$:
* $\text{other side} = \frac{16}{5} = 3.2$
* $\text{next guess} = \frac{5 + 3.2}{2} = 4.1$

Now repeat with guess $r = 4.1$:
* $\text{other side} = \frac{16}{4.1} \approx 3.902$
* $\text{next guess} = \frac{4.1 + 3.902}{2} = 4.001$

In just **3 steps**, we zoomed from $8$ directly to $4.001$!

#### 3. Translating This to Code:
$$\text{next guess} = \frac{r + \frac{num}{r}}{2}$$

In Java:
```java
r = (r + num / r) / 2;
```

#### 4. The Complete Implementation:

```java
public boolean isPerfectSquareNewton(int num) {
    if (num < 1) return false;
    long r = num;

    // As long as r^2 > num, r is still an overestimate
    while (r * r > num) {
        r = (r + num / r) / 2; // Average r and (num / r)
    }

    // Loop ends when r^2 <= num.
    // If num is a perfect square, r will land EXACTLY on sqrt(num)!
    return r * r == num;
}
```

#### 5. Step-by-Step Integer Trace:

**Case A: $num = 16$ (Perfect Square)**
* Initial: $r = 16$
* Step 1: $16^2 = 256 > 16 \implies r = (16 + 16/16) / 2 = (16 + 1)/2 = 8$
* Step 2: $8^2 = 64 > 16 \implies r = (8 + 16/8) / 2 = (8 + 2)/2 = 5$
* Step 3: $5^2 = 25 > 16 \implies r = (5 + 16/5) / 2 = (5 + 3)/2 = 4$
* Step 4: $4^2 = 16 > 16$ is **FALSE** $\to$ Loop terminates!
* Check: $4 \times 4 == 16 \implies$ **`true`**!

**Case B: $num = 14$ (Non-Square)**
* Initial: $r = 14$
* Step 1: $14^2 > 14 \implies r = (14 + 14/14)/2 = 7$
* Step 2: $7^2 = 49 > 14 \implies r = (7 + 14/7)/2 = (7 + 2)/2 = 4$
* Step 3: $4^2 = 16 > 14 \implies r = (4 + 14/4)/2 = (4 + 3)/2 = 3$
* Step 4: $3^2 = 9 > 14$ is **FALSE** $\to$ Loop terminates!
* Check: $3 \times 3 == 14$ is **FALSE** $\implies$ **`false`**!

#### 6. Why is it so Fast?
This method has **quadratic convergence**—the number of accurate digits literally doubles every step. Even for $num = 2,147,483,647$, it finishes in only **$\approx 6$ iterations**!

---

### Approach 3: Mathematical Odd Number Sum Trick
A beautiful property of square numbers discovered by the ancient Greeks:

> **Every square $n^2$ is the sum of the first $n$ odd positive integers:**

$$1 = 1 = 1^2$$
$$1 + 3 = 4 = 2^2$$
$$1 + 3 + 5 = 9 = 3^2$$
$$1 + 3 + 5 + 7 = 16 = 4^2$$
$$1 + 3 + 5 + 7 + 9 = 25 = 5^2$$

### Algorithm:
Repeatedly subtract consecutive odd numbers ($1, 3, 5, 7, \dots$) from `num`.
* If `num` reduces **exactly to 0**, it is a perfect square!
* If `num` drops below 0, it is not.

```java
public boolean isPerfectSquareMathOddSum(int num) {
    int odd = 1;
    while (num > 0) {
        num -= odd;
        odd += 2;
    }
    return num == 0;
}
```
* **Time Complexity:** $O(\sqrt{num})$ — Takes $\sqrt{num}$ subtractions.
* **Space Complexity:** $O(1)$.
* **Interview Note:** Mentioning this math property demonstrates deep mathematical intuition!

---

### Approach 4: Linear Scan
Check every integer $i = 1, 2, 3 \dots$ while $i \times i \le num$.

```java
public boolean isPerfectSquareLinear(int num) {
    for (long i = 1; i * i <= num; i++) {
        if (i * i == num) return true;
    }
    return false;
}
```
* **Time Complexity:** $O(\sqrt{num})$ (too slow for $num \approx 2 \times 10^9$, takes $46,340$ operations).
* **Space Complexity:** $O(1)$.

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Overflow Risk | Best Used When |
|:---|:---|:---|:---|:---|
| **Binary Search** *(User's Code)* | **$O(\log num)$** | **$O(1)$** | None (with `long`) | **Optimal interview standard**; intuitive and bug-free |
| **Newton-Raphson** | **$O(\log num)$** | **$O(1)$** | None (with `long`) | **Fastest in practice**; converges in $\approx 5$ iterations |
| **Odd Number Sum** | $O(\sqrt{num})$ | $O(1)$ | None | Great math trivia to impress interviewers |
| **Linear Scan** | $O(\sqrt{num})$ | $O(1)$ | None | Baseline brute force |

---

# 7. Subtle Pitfalls & Edge Cases

1. **Integer Overflow:**
   - For $num = 2147483647$, `mid` in early iterations is $\approx 10^9$.
   - `mid * mid = 10^{18} > 2^{31} - 1`.
   - **Correct:** `(long) mid * mid`
   - **Bug:** `(long) (mid * mid)` (multiplies as 32-bit `int` first, overflows into negative numbers, then casts corrupted result).

2. **Boundary $num = 1$:**
   - $1 \times 1 = 1 \implies$ `true`.
   - With `low = 1, high = 1`, `mid = 1`, `1 * 1 == 1` $\implies$ returns `true` immediately.

3. **Non-squares just below/above squares:**
   - e.g., $15$ (below $16$), $17$ (above $16$).
   - The binary search properly converges with `low > high` and returns `false`.

---

# 8. Interview Strategy & Summary

1. **Lead with Binary Search:**
   - Explain that $f(x) = x^2$ is monotonically increasing.
   - Mention the tighter upper bound: `high = num / 2` for $num \ge 4$.
   - Emphasize the `(long) mid * mid` 64-bit cast to prevent 32-bit signed overflow.
2. **Offer the Follow-ups:**
   - Mention **Newton's Method** for quadratic convergence.
   - Mention the **Odd Numbers Sum** property ($\sum_{k=1}^n (2k - 1) = n^2$) as a mathematical curiosity.

---

# 9. Follow-Up: Can Newton's Method Find the Exact Answer in Decimals with `double`?

**Yes, absolutely!** In fact, this is **how `Math.sqrt()` and hardware FPU calculators compute square roots in real-world systems.**

While an irrational root like $\sqrt{14} = 3.74165738677...$ has infinite non-repeating digits, Newton's method with `double` computes the value to the **full physical limit of 64-bit floating-point precision ($\approx 15–17$ decimal places)** in just **5 or 6 iterations**.

---

### How to Implement It with `double`

Because floating-point calculations rarely produce exact equality (`r * r == num`), we stop when the error is smaller than a tiny threshold, known as **epsilon ($\epsilon$)**:

```java
public static double sqrtDouble(double num) {
    if (num < 0) throw new IllegalArgumentException("Negative input");
    if (num == 0) return 0.0;

    double r = num;
    double epsilon = 1e-15; // 15 decimal places of accuracy (limit of 64-bit double)

    // Keep refining until the error |r^2 - num| is negligible
    while (Math.abs(r * r - num) > epsilon) {
        r = (r + num / r) / 2.0;
    }

    return r;
}
```

---

### Step-by-Step Trace: Calculating $\sqrt{2.0}$

$$\text{True mathematical value of } \sqrt{2} = \mathbf{1.414213562373095...}$$

* **Initial Guess:** $r_0 = 2.0$
* **Iteration 1:** $r_1 = \frac{2.0 + \frac{2}{2.0}}{2} = \mathbf{1.5}$ *(1 decimal place correct)*
* **Iteration 2:** $r_2 = \frac{1.5 + \frac{2}{1.5}}{2} = \mathbf{1.41}6666666666667$ *(2 decimal places correct)*
* **Iteration 3:** $r_3 = \frac{1.41666... + \frac{2}{1.41666...}}{2} = \mathbf{1.41421}56862745097$ *(5 decimal places correct)*
* **Iteration 4:** $r_4 = \frac{1.414215... + \frac{2}{1.414215...}}{2} = \mathbf{1.41421356237}46899$ *(11 decimal places correct)*
* **Iteration 5:** $r_5 = \mathbf{1.414213562373095}$ *(Full 15 decimal places reached!)*

At Step 5:
$$|r_5^2 - 2.0| \approx 4.4 \times 10^{-16} < 10^{-15} \implies \text{Done!}$$

It matches Java's native `Math.sqrt(2)` **bit-for-bit** in only **5 iterations**!

---

### Why It Converges So Fast: Quadratic Convergence

| Method | Convergence Type | How Precision Grows | Iterations for 15 Decimals |
|:---|:---|:---|:---|
| **Binary Search** | **Linear** | Halves the search space each step ($\approx 1$ bit gained per step) | **$\approx 50$ iterations** |
| **Newton's Method** | **Quadratic** | **Doubles** the number of correct digits each step ($1 \to 2 \to 4 \to 8 \to 16$) | **$\approx 5$ iterations** |

> **Interview Gold:** If an interviewer asks *"How would you find $\sqrt{x}$ for a floating-point number up to $10^{-6}$ precision?"*, using Newton's method with `epsilon = 1e-6` demonstrates mastery of numerical computing!

