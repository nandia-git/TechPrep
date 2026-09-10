# Problem 25: Koko Eating Bananas (LeetCode 875 - Medium)

---

## 1. Problem Statement & Rules

Koko loves to eat bananas. There are `n` piles of bananas, where the $i$-th pile has `piles[i]` bananas. The guards have gone and will return in `h` hours.

Koko can decide her bananas-per-hour eating speed of `k`. Each hour, she chooses some pile of bananas and eats `k` bananas from that pile:
- If the pile has fewer than `k` bananas, she eats all of them and will **not** eat any more bananas during that hour.
- She wants to finish eating all the bananas before the guards return.

Return the **minimum integer `k`** such that she can eat all the bananas within `h` hours.

### Constraints
- $1 \le piles.length \le 10^4$
- $piles.length \le h \le 10^9$
- $1 \le piles[i] \le 10^9$

---

## 2. Core Mental Model: Binary Search on Answer Space (First True)

```
Speed (k):      1     2     3     4     5     6  ... max(piles)
Hours T(k):    27    15    10     8     7     6  ... n
Feasible (<=h): F     F     F    [T]    T     T  ... T
                                  ^
                               First True
```

### Why Search the Answer Space?
- Direct sorting or greedy selection of piles does not tell us the optimal speed $k$.
- However, the problem has a **strictly monotonic decision function**:
  - As speed $k$ increases, the total hours $T(k) = \sum_{i=0}^{n-1} \lceil piles[i] / k \rceil$ **strictly decreases or stays the same**.
  - If speed $k$ is fast enough to finish within $h$ hours ($T(k) \le h$), any speed greater than $k$ ($k+1, k+2, \dots$) will *also* finish within $h$ hours.
  - If speed $k$ cannot finish within $h$ hours, no smaller speed can either.
- The decision profile across the speed domain is:
  $$\mathbf{[F, F, F, \dots, F, \underline{T}, T, T, \dots, T]}$$
- This is the canonical **First True** binary search problem: find the smallest $k$ where $P(k) = \text{true}$.

---

## 3. The Search Space $[low, high]$

1. **Lower Bound (`low = 1`):**
   - Koko must eat at least $1$ banana per hour ($k \ge 1$). Speed cannot be $0$ (division by zero).
2. **Upper Bound (`high = max(piles)`):**
   - Why not $\sum piles$? Because Koko can eat from **at most one pile per hour**.
   - If $k = \max(piles)$, Koko eats every pile in exactly $1$ hour.
   - Total hours needed at $k = \max(piles)$ is $n = piles.length$.
   - By problem constraints, $h \ge piles.length$. Thus, $\max(piles)$ is **always guaranteed to be feasible**! Eating faster than $\max(piles)$ yields zero additional benefit.

---

## 4. Deep Walkthrough of User's Solution

```java
public int minEatingSpeed(int[] piles, int h) {
    long low = 1;
    long high = 0;
    for (int pile : piles) high = Math.max(high, pile);

    // First True Template: F F F F [T] T T T
    while (low < high) {
        long mid = low + (high - low) / 2;
        if (isValid(mid, piles, h)) {
            high = mid;      // mid is feasible, keep it in candidate pool
        } else {
            low = mid + 1;   // mid is too slow, discard it
        }
    }
    return (int) low;
}

private boolean isValid(long k, int[] piles, int h) {
    long hoursRequired = 0;
    for (int pile : piles) {
        hoursRequired += (pile + k - 1) / k; // Ceiling division
        if (hoursRequired > h) return false; // Early pruning
    }
    return true;
}
```

### Key Engineering Highlights
1. **First True Invariant:**
   - When `isValid(mid)` is true, `mid` could be the answer, so `high = mid`.
   - When `isValid(mid)` is false, `mid` cannot be the answer, so `low = mid + 1`.
   - Loop exits when `low == high`, guaranteed to point to the minimal valid speed.
2. **Ceiling Division Without Float:**
   - `(pile + k - 1) / k` computes $\lceil pile / k \rceil$ accurately without IEEE-754 precision hazards.
3. **64-bit Accumulator:**
   - `long hoursRequired = 0;` prevents 32-bit overflow when $k=1$ and sum of hours reaches $10^4 \times 10^9 = 10^{13}$.
4. **Early Exit Pruning:**
   - `if (hoursRequired > h) return false;` short-circuits the $O(N)$ validation loop as soon as the limit is breached, dramatically improving runtime on slow candidates.

---

## 5. Subtle Pitfalls & Edge Cases

1. **Integer Overflow on `hoursRequired`:**
   - If `hoursRequired` were `int`, a test case with $10^4$ piles of $10^9$ bananas and $k = 1$ would cause `hoursRequired` to wrap around into negative numbers, causing `isValid` to falsely return `true`!
2. **Floating-Point Precision Loss:**
   - Using `(int) Math.ceil((double) pile / k)` fails for numbers near $10^9$ because `double` has only 53 bits of mantissa, leading to off-by-one errors on boundary divisions.
3. **Alternative Ceiling Division Formula:**
   - `(pile + k - 1) / k` can theoretically overflow `int` if both `pile` and `k` are $10^9$. Casting `k` to `long` (as the user did) prevents this.
   - Another overflow-safe alternative is `(pile - 1) / k + 1`.

---

## 6. Complexity Analysis & Comparison

| Approach | Time Complexity | Space Complexity | Max Operations | Interview Verdict |
|---|---|---|---|---|
| **Brute Force Linear Scan** | $O(\max(piles) \times N)$ | $O(1)$ | $10^9 \times 10^4 = 10^{13}$ | ❌ Times out severely |
| **Binary Search on Answer (Optimal)** | $O(N \log(\max(piles)))$ | $O(1)$ | $10^4 \times 30 \approx 3 \times 10^5$ | 🟢 **Globally Optimal** ($< 20\text{ ms}$) |

$$\log_2(10^9) \approx 30 \text{ iterations}$$
Each iteration scans $N = 10^4$ elements. Total operations $\approx 30 \times 10^4 = 300,000 \ll 10^8$ operations/sec.

---

## 7. Interview Follow-Up Questions

1. **What if Koko could split an hour across multiple piles?**
   - If Koko doesn't waste the remaining hour on a pile, the problem collapses into a simple math formula:
     $$\text{totalBananas} = \sum piles[i], \quad k = \left\lceil \frac{\text{totalBananas}}{h} \right\rceil$$
   - Binary search is only required because of the **greedy discrete penalty** (wasting the rest of the hour).
2. **What if $h < piles.length$?**
   - It is impossible to finish because she can visit at most $h$ piles in $h$ hours. The problem constraints guarantee $h \ge piles.length$.
3. **What if the piles array is streamed dynamically?**
   - We maintain a running $\max$ and frequency histogram/summary sketches to re-evaluate feasible speeds without buffering all piles in memory.
