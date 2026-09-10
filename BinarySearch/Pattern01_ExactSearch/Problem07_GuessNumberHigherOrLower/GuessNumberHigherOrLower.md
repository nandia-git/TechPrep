# Guess Number Higher or Lower — Complete Interview Guide

> **Pattern:** `Pattern 01: API-Driven Exact Match`  
> **Curriculum Phase:** `Phase 1: Associated Practice`  
> **LeetCode #:** `LC 374`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 1, high = n (Value range)` |
| **2. Monotonic Predicate** | `guess(mid) == 0 (Exact hit), -1 (Target is lower), 1 (Target is higher)` |
| **3. Target Type** | **Exact Match (Template A)** |
| **4. Boundary Invariant** | If guess(mid) == 0, return mid. If guess(mid) == -1, high = mid - 1. If guess(mid) == 1, low = mid + 1. |
| **5. Edge Cases & Hazards** | n = 2^31 - 1 where (low + high) / 2 causes severe 32-bit overflow. |

---

## ChatGPT Pattern Mastery Insight

> Standard interactive binary search against an external black-box comparator function.

---


## 1. Problem Statement

We are playing the Guess Game. The game is as follows:
* I pick a number from $1$ to $n$. You have to guess which number I picked (the number stays the same throughout the game).
* Every time you guess wrong, I will tell you whether the number I picked is higher or lower than your guess.
* You call a pre-defined API `int guess(int num)`, which returns three possible results:
  * `-1`: Your guess is higher than the number I picked ($num > pick$).
  * `1`: Your guess is lower than the number I picked ($num < pick$).
  * `0`: Your guess is equal to the number I picked ($num == pick$).

**Goal:** Return the number that I picked while **minimizing the number of API calls**.

### Example 1
```text
Input: n = 10, pick = 6
Output: 6
Explanation:
guess(5) -> 1  (5 is lower than pick -> pick is higher -> search [6, 10])
guess(8) -> -1 (8 is higher than pick -> pick is lower -> search [6, 7])
guess(6) -> 0  (Correct! Return 6)
```

### Example 2
```text
Input: n = 1, pick = 1
Output: 1
```

### Example 3
```text
Input: n = 2, pick = 1
Output: 1
```

### Constraints
* $1 \le n \le 2^{31} - 1$ (`Integer.MAX_VALUE`)
* $1 \le pick \le n$

---

# 2. Core Mental Model: 3-Way Exact Search

This problem is a classic **3-way decision tree** on a sorted range $[1, n]$:

```text
               guess(mid)
              /    |     \
            -1     0      1
           /       |       \
     mid > pick  MATCH    mid < pick
    (Search left) (Return) (Search right)
   high = mid - 1          low = mid + 1
```

### The Common Pitfall: API Return Value Sign Inversion
Many candidates confuse the signs because `-1` usually means "smaller" in comparator functions:
* `guess(mid) == -1` means **your guess is HIGHER** than the target ($mid > pick$). Therefore, you must search **LOWER**: `high = mid - 1`.
* `guess(mid) == 1` means **your guess is LOWER** than the target ($mid < pick$). Therefore, you must search **HIGHER**: `low = mid + 1`.

---

# 3. Deep Walkthrough of User's Solution

```java
/** 
 * Forward declaration of guess API.
 * @param  num   your guess
 * @return       -1 if num is higher than the picked number
 *                1 if num is lower than the picked number
 *               otherwise return 0
 * int guess(int num);
 */

public class Solution extends GuessGame {
    public int guessNumber(int n) {
        int low = 1;
        int high = n;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (guess(mid) == 0) {
                return mid;
            } else if (guess(mid) == -1) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return -1;
    }
}
```

### Key Mechanics:
1. **Midpoint Overflow Protection:**
   - $n$ can be up to $2^{31} - 1$.
   - Writing `(low + high) / 2` will overflow into a negative number when $low + high > 2^{31} - 1$.
   - `low + (high - low) / 2` is **strictly required**.
2. **Exact Match Loop (`low <= high`):**
   - The loop runs until the exact match is found. Because $1 \le pick \le n$ is guaranteed, the loop will **always** hit `guess(mid) == 0` and return inside the loop.
3. **Optimizing API Calls:**
   - Storing `int res = guess(mid)` in a variable instead of calling `guess(mid)` twice per iteration cuts API calls in half when the guess is wrong!
   ```java
   int res = guess(mid);
   if (res == 0) return mid;
   else if (res == -1) high = mid - 1;
   else low = mid + 1;
   ```

---

# 4. All Alternative & Optimal Solutions

---

### Approach 1: Binary Search (Optimal)
* **Time Complexity:** $O(\log_2 n)$ calls ($\le 31$ calls for $n = 2^{31} - 1$)
* **Space Complexity:** $O(1)$
* Each API call cuts the search space exactly in half.

---

### Approach 2: Ternary Search (Divide into 3 Parts)
Instead of dividing the range into 2 halves, we divide into 3 equal parts using two midpoints:
$$m_1 = low + \frac{high - low}{3}, \quad m_2 = high - \frac{high - low}{3}$$

```java
public int guessNumberTernary(int n) {
    int low = 1, high = n;

    while (low <= high) {
        int m1 = low + (high - low) / 3;
        int m2 = high - (high - low) / 3;

        int res1 = guess(m1);
        int res2 = guess(m2);

        if (res1 == 0) return m1;
        if (res2 == 0) return m2;

        if (res1 == -1) {
            high = m1 - 1;
        } else if (res2 == 1) {
            low = m2 + 1;
        } else {
            low = m1 + 1;
            high = m2 - 1;
        }
    }

    return -1;
}
```

---

# 5. The Classic Interview Question: Binary Search vs. Ternary Search

Interviewers frequently ask:

> *"Ternary Search divides the search space into 3 parts, reducing the number of iterations to $\log_3(n)$. Isn't Ternary Search faster than Binary Search?"*

### The Mathematical Answer: **NO! Binary Search makes FEWER API calls.**

Let's calculate the total number of comparisons / API calls for both:

#### Binary Search:
* Number of iterations: $\log_2 n$
* API calls per iteration: **1**
$$\text{Total API Calls} = 1 \times \log_2 n = \mathbf{\log_2 n}$$

#### Ternary Search:
* Number of iterations: $\log_3 n$
* API calls per iteration: **2** (evaluating both $m_1$ and $m_2$)
$$\text{Total API Calls} = 2 \times \log_3 n$$

Using the change-of-base formula $\log_3 n = \frac{\log_2 n}{\log_2 3}$:
$$\text{Total API Calls} = 2 \times \frac{\log_2 n}{1.585} \approx \mathbf{1.26 \times \log_2 n}$$

### Comparison on $n = 2^{31} - 1 \approx 2.14 \times 10^9$:
* **Binary Search:** $\log_2(2^{31}) = \mathbf{31 \text{ API calls}}$
* **Ternary Search:** $1.26 \times 31 \approx \mathbf{39 \text{ API calls}}$

> **Conclusion:** Although Ternary Search does fewer iterations, it does **$26\%$ more total API calls** because each iteration requires two calls! Binary Search is mathematically superior when minimizing API probes.

---

# 6. Comparison Table

| Approach | Iterations | API Calls per Iteration | Total API Calls ($n = 2^{31} - 1$) | Auxiliary Space | Verdict |
|:---|:---|:---|:---|:---|:---|
| **Binary Search** *(User's Code)* | $\log_2 n$ | **1** | **$\le 31$ calls** | **$O(1)$** | **Optimal** in practice and theory |
| **Ternary Search** | $\log_3 n$ | 2 | $\approx 39$ calls | $O(1)$ | Slower due to 2 calls per step |
| **Linear Scan** | $n$ | 1 | Up to $2,147,483,647$ calls | $O(1)$ | Time Limit Exceeded |

---

# 7. Subtle Pitfalls & Edge Cases

1. **Midpoint Integer Overflow:**
   - In test cases where $n = Integer.MAX\_VALUE$, `(low + high) / 2` overflows to negative.
   - Always use `low + (high - low) / 2`.

2. **Calling the API Multiple Times per Iteration:**
   - In:
     ```java
     if (guess(mid) == 0) return mid;
     else if (guess(mid) == -1) ...
     ```
     You are calling `guess(mid)` twice when it's not 0!
   - Cache it: `int res = guess(mid);` to strictly adhere to the requirement of minimizing API calls.

3. **Boundary Targets:**
   - $pick = 1$ (first element) $\implies$ `high` shrinks all the way to `1`.
   - $pick = n$ (last element) $\implies$ `low` grows all the way to $n$.
   - Both converge cleanly in $\log_2 n$ steps.
