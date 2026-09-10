# Problem 23: Find in Mountain Array (LeetCode 1095 - Hard)

---

## 1. Problem Statement & Rules

An array `arr` is a **mountain array** if and only if:
- `arr.length >= 3`
- There exists some index `i` with `0 < i < arr.length - 1` such that:
  - `arr[0] < arr[1] < ... < arr[i - 1] < arr[i]` (strictly increasing)
  - `arr[i] > arr[i + 1] > ... > arr[arr.length - 1]` (strictly decreasing)

Given a mountain array `mountainArr`, return the **minimum index** `k` such that `mountainArr.get(k) == target`. If such an index does not exist, return `-1`.

### API Interface
You cannot access the mountain array directly. You may only interact via the `MountainArray` interface:
```java
interface MountainArray {
    public int get(int index);
    public int length();
}
```

### Constraints & Call Budget
- $3 \le \text{mountainArr.length()} \le 10^4$
- $0 \le \text{target} \le 10^9$
- $0 \le \text{mountainArr.get(index)} \le 10^9$
- **Call Budget:** At most **100 calls** to `mountainArr.get(index)`. Exceeding this budget causes an automatic *Wrong Answer*.

---

## 2. Core Mental Model: Tri-Phase Binary Search

```
           Peak (P)
              /\
             /  \
            /    \
Ascending  /      \  Descending
Slope     /        \ Slope
[0 ... P]           [P+1 ... n-1]
```

### Why a Single Binary Search Cannot Work
A mountain array is **not monotonic** over its entire domain $[0, n-1]$. A single binary search comparison `arr[mid] vs target` fails because a value smaller than `target` could lie either to the left (on the rising slope) or to the right (on the falling slope).

However, a mountain array is piecewise monotonic:
1. The sub-array $[0, P]$ is **strictly increasing** ($arr[i] < arr[i+1]$).
2. The sub-array $[P, n-1]$ is **strictly decreasing** ($arr[i] > arr[i+1]$).

### The 3-Phase Architecture
1. **Phase 1 — Find Peak Index ($P$):**
   - Use the peak-finding algorithm from [LC 852 (Peak Index in Mountain Array)](file:///c:/Study/DSA/BinarySearch/Pattern04_PeakAndMountain/Problem22_PeakIndexInAMountainArray/PeakIndexInAMountainArray.md).
   - Invariant: If `arr[mid] < arr[mid + 1]`, slope is rising $\implies$ peak is in $[mid + 1, high]$.
   - Else, slope is falling or at peak $\implies$ peak is in $[low, mid]$.
   - Terminates in $\lceil \log_2(n) \rceil$ iterations.

2. **Phase 2 — Search Ascending Slope $[0, P]$:**
   - Standard ascending binary search.
   - If `arr[mid] == target`, **return `mid` immediately!**
   - Because the ascending slope has indices $\le P$, any match here is guaranteed to have a smaller index than any potential match on the descending slope ($> P$). This satisfies the **minimum index** requirement without even touching the right slope!

3. **Phase 3 — Search Descending Slope $[P + 1, n - 1]$:**
   - Only executed if Phase 2 fails.
   - Strictly decreasing binary search with **reversed comparison polarity**:
     - `arr[mid] > target` $\implies$ target is smaller $\implies$ move right ($low = mid + 1$).
     - `arr[mid] < target` $\implies$ target is larger $\implies$ move left ($high = mid - 1$).
   - If found, return `mid`. Otherwise, return `-1`.

---

## 3. Call Budget Arithmetic

Is 100 calls sufficient? Let $N = 10^4$:
$$\lceil \log_2(10000) \rceil = 14$$

| Phase | Search Range | Steps | Calls per Step | Max Calls |
|---|---|---|---|---|
| **1. Peak Finding** | $[1, n-2]$ | $\le 14$ | $2$ (`mid`, `mid+1`) | $\le 28$ |
| **2. Ascending Slope** | $[0, P]$ | $\le 14$ | $1$ (`mid`) | $\le 14$ |
| **3. Descending Slope** | $[P+1, n-1]$ | $\le 14$ | $1$ (`mid`) | $\le 14$ |
| **Total Worst Case** | — | — | — | **$\le 56$ calls** |

$56 \ll 100$, well within the budget! Caching with a `Map<Integer, Integer>` or array cache reduces duplicate calls further.

---

## 4. Deep Walkthrough of User's Solution

The user implemented the 3-phase binary search with proactive caching via `HashMap<Integer, Integer>`:

```java
// Phase 1: Peak finding
int low = 1, high = n - 2;
while (low < high) {
    int mid = low + (high - low) / 2;
    int midVal = getCached(mid);
    int nextVal = getCached(mid + 1);
    if (midVal < nextVal) low = mid + 1;
    else high = mid;
}
int peakIndex = high;

// Phase 2: Ascending slope [0, peakIndex]
low = 0; high = peakIndex;
while (low <= high) {
    int mid = low + (high - low) / 2;
    int midVal = getCached(mid);
    if (midVal == target) return mid;
    else if (midVal < target) low = mid + 1;
    else high = mid - 1;
}

// Phase 3: Descending slope [peakIndex, n - 1]
low = peakIndex; high = n - 1;
while (low <= high) {
    int mid = low + (high - low) / 2;
    int midVal = getCached(mid);
    if (midVal == target) return mid;
    else if (midVal > target) low = mid + 1;  // Downhill: larger -> go right
    else high = mid - 1;                     // Downhill: smaller -> go left
}
```

### Strengths
1. **Safety First:** The `HashMap` caching prevents accidental duplicate calls during boundary evaluations.
2. **Correct Early Exit:** Returning as soon as a match is found on the ascending slope guarantees the minimum index.
3. **Correct Reversed Polarity:** Downhill slope checks inverted comparison correctly (`midVal > target -> low = mid + 1`).

### Opportunities for Optimization
1. **Right Slope Starting Bound:** Since `peakIndex` is already checked in Phase 2, Phase 3 can start at `low = peakIndex + 1`.
2. **Access Abstraction:** Rather than writing manual `if (map.containsKey(mid))` logic in every loop, encapsulate it in a memoized helper:
   ```java
   private int get(int i, MountainArray arr, Map<Integer, Integer> cache) {
       return cache.computeIfAbsent(i, arr::get);
   }
   ```

---

## 5. Subtle Pitfalls & Edge Cases

1. **Reversed Comparison Polarity on Descending Slope:**
   - In an increasing array: `arr[mid] < target` means go right (`low = mid + 1`).
   - In a decreasing array: `arr[mid] < target` means target is *larger*, which lies to the *left* (`high = mid - 1`)!
   - Mixing up this condition leads to infinite loops or incorrect `-1` returns.

2. **The "Minimum Index" Invariant:**
   - If `target` exists on both slopes (e.g. $[1, 3, 5, 3, 1]$ with `target = 3`), both index 1 and index 3 match.
   - Searching the ascending slope $[0, P]$ *first* guarantees returning the smaller index (1) without needing to evaluate the descending slope.

3. **Peak Boundary Invariant:**
   - A mountain array guarantees strictly increasing before peak and strictly decreasing after.
   - The peak cannot be at index $0$ or index $n-1$. Thus, peak search space is strictly $[1, n-2]$.

4. **Call Count Overhead:**
   - Calling `arr.get(mid)` multiple times inside the same iteration (e.g., once for `< target` and once for `== target`) doubles API usage.
   - Always store `int midVal = get(mid)` in a local variable!

---

## 6. Comparison of Approaches

| Approach | Time Complexity | Space Complexity | Max API Calls | Call Budget Safety | Interview Recommendation |
|---|---|---|---|---|---|
| **Linear Scan** | $O(N)$ | $O(1)$ | Up to $10,000$ | ❌ Fails ($> 100$ calls) | Disqualified by problem constraints |
| **Tri-Phase BS (No Cache)** | $O(\log N)$ | $O(1)$ | $\approx 56$ | 🟢 Safe ($56 < 100$) | Acceptable, but duplicate queries exist |
| **Tri-Phase BS + Memoized Cache (Optimal)** | $O(\log N)$ | $O(\log N)$ | $\approx 35 - 45$ | 🟢 Highly Safe ($< 50$) | **Globally Optimal for Interviews** |

---

## 7. Interview Follow-Up Questions

1. **What if the call budget was reduced to 30 calls?**
   - In Phase 1, `mid` and `mid + 1` takes 2 calls per step ($2 \times 14 = 28$ calls), leaving only 2 calls for slopes!
   - *Optimization:* Use **Golden Section Search** or **Ternary Search** with point reuse, or bound the peak search range dynamically based on target comparison.
2. **What if the array could have duplicate elements (Bitonic with plateaus)?**
   - If plateaus exist (e.g., $[1, 2, 2, 2, 3, 2, 1]$), binary search on local slopes fails because `arr[mid] == arr[mid+1]` gives no directional gradient.
   - Worst-case complexity degrades to $O(N)$, making a sub-100 call limit impossible without probabilistic or randomized guarantees.
3. **Can we generalize this to multi-peak arrays?**
   - If there are $K$ peaks, divide-and-conquer or extreme-point sampling is required; binary search alone cannot guarantee finding all peaks without inspecting slopes.
