# Arranging Coins — Complete Interview Guide

> **Pattern:** `Pattern 01: Exact Search / Mathematical Last True`  
> **Curriculum Phase:** `Phase 1: Reboot — Classic Exact Search (Problem 06)`  
> **LeetCode #:** `LC 441`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 1, high = n (Row count)` |
| **2. Monotonic Predicate** | `(long) mid * (mid + 1) / 2 <= n (Last True condition)` |
| **3. Target Type** | **Last True (Maximize complete rows k)** |
| **4. Boundary Invariant** | If formula <= n, mid is a valid row count: save mid and try larger with low = mid + 1. Else high = mid - 1. |
| **5. Edge Cases & Hazards** | n = 1, large n = 2^31 - 1 causing integer overflow on mid * (mid + 1). |

---

## ChatGPT Pattern Mastery Insight

> Demonstrates how binary search bypasses floating-point precision issues inherent in the quadratic formula sqrt(1 + 8n) while maintaining O(log n) speed.

---


## 1. Problem Statement

You have `n` coins and you want to build a staircase with these coins. The staircase consists of `k` rows where the $i^{\text{th}}$ row has exactly $i$ coins. The last row of the staircase **may be incomplete**.

Given the integer `n`, return the number of **complete rows** of the staircase you will build.

### Example 1
```text
Input: n = 5
Output: 2
Explanation:
Row 1: ¤
Row 2: ¤ ¤
Row 3: ¤ ¤ (incomplete, requires 3 coins)

Rows completed = 2
```

### Example 2
```text
Input: n = 8
Output: 3
Explanation:
Row 1: ¤
Row 2: ¤ ¤
Row 3: ¤ ¤ ¤
Row 4: ¤ ¤ (incomplete, requires 4 coins)

Rows completed = 3
```

### Constraints:
* $1 \le n \le 2^{31} - 1$ (`Integer.MAX_VALUE`)

---

# 2. Core Mental Model: LAST TRUE Boundary Binary Search

To build $k$ complete rows, the total number of coins required is the famous **Gauss summation formula**:

$$\text{Total Coins for } k \text{ rows} = 1 + 2 + 3 + \dots + k = \frac{k(k + 1)}{2}$$

We need to find the **largest integer $k$** such that:

$$\frac{k(k + 1)}{2} \le n$$

### Defining the Monotonic Predicate:
```text
isValid(k) = (k * (k + 1) / 2 <= n)
```

Look at the truth values as $k$ increases (for $n = 8$ coins):

```text
k:           0   1   2   3   4    5
Coins (S):   0   1   3   6  10   15
isValid(k):  T   T   T   T   F    F
                         ↑
                     LAST TRUE
```

This is the quintessential **Pattern B: LAST TRUE** boundary search!

### What to do at `mid`:

```text
isValid(mid) is TRUE  -> mid rows can be built!
                         There might be a larger valid k to the right.
                         Search right -> low = mid + 1;

isValid(mid) is FALSE -> mid rows require more than n coins.
                         mid and all rows > mid are impossible.
                         Search left  -> high = mid - 1;
```

When the loop terminates (`low > high`):
> **`high` naturally holds the LAST TRUE position (the maximum complete rows)!**

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int arrangeCoins(int n) {
        int low = 0;
        int high = n;

        // LAST TRUE: T T T T F F
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (isLevelValid(mid, n)) {
                low = mid + 1;   // Search right for a larger valid row count
            } else {
                high = mid - 1;  // Eliminate mid and everything to its right
            }
        }
        return high;             // high is the last valid row count
    }

    public boolean isLevelValid(int level, int n) {
        long sum = (long) level * ((long) level + 1) / 2;
        return sum <= n;
    }
}
```

### Key Highlights of Your Code:

1. **64-bit Long Casting (Crucial for Overflow Prevention):**
   - For $n = 2^{31} - 1$, $mid$ in early iterations is $\approx 10^9$.
   - $mid \times (mid + 1) \approx 10^{18} > 2^{31} - 1$.
   - Without `(long)`, the multiplication overflows into negative numbers, causing `sum <= n` to evaluate as `true` incorrectly!
   - Your cast `(long) level * ((long) level + 1)` correctly performs 64-bit arithmetic.

2. **Clean `while (low <= high)` and `return high`:**
   - Adheres to the canonical **LAST TRUE** template derived in Problem 2 (Sqrt(x)).
   - Converges when `low > high`, leaving `high` as the maximum valid answer.

---

# 4. All Alternative & Optimal Solutions

---

### Approach 1: Binary Search (Optimal Integer-Only Solution)
* **Time Complexity:** $O(\log n)$ (at most 31 iterations for $n = 2^{31} - 1$).
* **Space Complexity:** $O(1)$.
* Works purely with integer arithmetic without requiring floating-point square root hardware.

---

### Approach 2: Pure Mathematical Formula (Globally Optimal $O(1)$)
We can solve the quadratic inequality directly!

$$\frac{k(k + 1)}{2} \le n$$
$$k^2 + k - 2n \le 0$$

Complete the square:
$$\left(k + \frac{1}{2}\right)^2 - \frac{1}{4} - 2n \le 0$$
$$\left(k + \frac{1}{2}\right)^2 \le 2n + \frac{1}{4} = \frac{8n + 1}{4}$$
$$k + \frac{1}{2} \le \frac{\sqrt{8n + 1}}{2}$$
$$k \le \frac{\sqrt{8n + 1} - 1}{2}$$

Therefore, the maximum integer $k$ is simply the floor:

$$k = \left\lfloor \frac{\sqrt{8n + 1} - 1}{2} \right\rfloor$$

```java
class Solution {
    public int arrangeCoinsMath(int n) {
        // Use 8.0 * n to prevent 32-bit integer overflow in 8 * n
        return (int) ((Math.sqrt(8.0 * n + 1) - 1) / 2);
    }
}
```

* **Time Complexity:** **$O(1)$** — Direct arithmetic evaluation.
* **Space Complexity:** **$O(1)$**.
* **Crucial Detail:** `8.0 * n` must be used because $8 \times (2^{31} - 1) \approx 1.7 \times 10^{10}$, which overflows 32-bit `int`. Using `8.0` promotes the calculation to 64-bit `double`.

---

### Approach 3: Linear Simulation (Brute Force)
Simulate building the staircase row by row:
* Subtract $1$ coin for row 1.
* Subtract $2$ coins for row 2.
* Subtract $3$ coins for row 3, and so on, until the remaining coins cannot fill the next row.

```java
public int arrangeCoinsLinear(int n) {
    int i = 1;
    while (n >= i) {
        n -= i;
        i++;
    }
    return i - 1;
}
```

* **Time Complexity:** $O(\sqrt{n})$ (takes $\sqrt{2n} \approx 65,536$ operations for $n = 2^{31} - 1$).
* **Space Complexity:** $O(1)$.
* **Drawback:** Inefficient for large $n$.

---

# 5. Comparison Table

| Approach | Time Complexity | Space Complexity | Operations ($n = 2^{31} - 1$) | Overflow Risk | Verdict |
|:---|:---|:---|:---|:---|:---|
| **Math Formula** | **$O(1)$** | **$O(1)$** | **1 operation** | Prevented with `8.0 * n` | **Globally Optimal** |
| **Binary Search** *(User)* | **$O(\log n)$** | **$O(1)$** | **$\le 31$ iterations** | Prevented with `(long)` | **Best Integer-Only Method** |
| **Linear Simulation** | $O(\sqrt{n})$ | $O(1)$ | $\approx 65,535$ iterations | None | Suboptimal |

---

# 6. Subtle Pitfalls & Edge Cases

1. **Integer Overflow in $k(k + 1)$:**
   - For $k = 65,535$, $k \times (k + 1) \approx 4.3 \times 10^9 > 2^{31} - 1$.
   - Always cast to `long` before multiplying!
2. **Integer Overflow in Math Formula ($8n + 1$):**
   - Writing `(int) ((Math.sqrt(8 * n + 1) - 1) / 2)` is a bug because `8 * n` overflows `int` first!
   - Write `8.0 * n` or `(long) 8 * n`.
3. **Small Boundaries ($n = 1, 2, 3$):**
   - $n = 1 \implies 1$ row.
   - $n = 2 \implies 1$ row (row 2 requires 2 coins, only 1 left).
   - $n = 3 \implies 2$ rows exact ($1 + 2 = 3$).

---

# 7. Interview Strategy

1. **Start with the Binary Search formulation:**
   - State the Gauss sum $\frac{k(k+1)}{2}$.
   - Classify it as a **LAST TRUE** boundary search (`T T T T F F F F`).
   - Mention the `(long)` cast to avoid overflow.
2. **Deliver the Mathematical $O(1)$ follow-up:**
   - *"We can also solve the quadratic equation $k^2 + k - 2n = 0$ directly using the quadratic formula to achieve $O(1)$ time."*
   - Mention using `8.0 * n` to prevent overflow in the discriminant.
   - Interviewers love this two-step progression (algorithmic + mathematical mastery)!
