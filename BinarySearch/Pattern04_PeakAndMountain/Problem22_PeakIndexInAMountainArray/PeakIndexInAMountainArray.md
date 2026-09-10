# Problem 22: Peak Index in a Mountain Array (LeetCode 852)

> **Pattern:** `Pattern 04: Peak & Mountain (Strict Unimodal Mountain / First True Descending)`  
> **Curriculum Phase:** `Phase 4: Peak, Mountain & Bitonic Structures (Problem 22 in Roadmap)`  
> **LeetCode #:** `LC 852`  
> **Difficulty:** `Medium / Easy`  
> **Topics:** `Array`, `Binary Search`

---

## 5-Point Mental Blueprint

| Dimension | User's Bounded Search Space Approach | Canonical First True Approach |
| :--- | :--- | :--- |
| **1. Search Space** | `low = 1, high = arr.length - 2` (Guaranteed peak is never at index 0 or $n - 1$). | `low = 0, high = arr.length - 1`. |
| **2. Monotonic Predicate** | Checks both neighbors: `arr[mid] > arr[mid - 1] && arr[mid] > arr[mid + 1]`. | Predicate $P(mid): arr[mid] > arr[mid + 1]$ (`F F F [T] T T`). |
| **3. Safety Invariant** | Because $low \ge 1$ and $high \le n - 2$, $mid$ is strictly in $[1, n - 2]$. `mid - 1` and `mid + 1` are **always unconditionally within bounds**! | Because `low < high`, $mid < high \le n - 1$, so $mid + 1$ is always within bounds. |
| **4. Target Type** | **Exact Match** on summit using `while (low <= high)` with direct return. | **First True** of $arr[mid] > arr[mid + 1]$ using `while (low < high)`. |
| **5. Constraints & Guarantee** | Length $\ge 3$; strictly one summit; strictly increasing then strictly decreasing. | Zero edge case branching required. |

---

## ChatGPT Pattern Mastery Insight

> **The 3 Evolutionary Stages of Mountain Problems in DSA**  
> 
> Interviewers use three distinct mountain array problems to test escalating depths of binary search mastery:
> 
> ```text
> Stage 1: LC 162 — Find Peak Element (Medium)
>          • Arbitrary unsorted array
>          • Multiple peaks and valleys
>          • Boundaries are -infinity
>          • Binary search follows ANY ascending slope
> 
> Stage 2: LC 852 — Peak Index in a Mountain Array (Medium/Easy)  <-- YOU ARE HERE
>          • STRICTLY UNIMODAL (Exactly ONE peak)
>          • No valleys, no plateaus
>          • First part strictly climbs, second part strictly falls
>          • Transforms into pure FIRST TRUE binary search: arr[mid] > arr[mid + 1]
> 
> Stage 3: LC 1095 — Find in Mountain Array (Hard)  <-- NEXT CHALLENGE!
>          • Hidden array with call budget (max 100 calls to MountainArray.get())
>          • Tri-Phase Binary Search:
>            1. Find peak index (LC 852)
>            2. Binary search on ascending left slope (LC 704)
>            3. Binary search on descending right slope (Reversed exact search)
> ```
> 
> In LC 852, because the mountain is strictly unimodal, the condition **`arr[mid] > arr[mid + 1]`** yields a clean boolean progression:
> ```text
> Index:                     0     1     2     ...   peak-1   [peak]   peak+1  ...  n-1
> arr[mid] > arr[mid + 1]:   F     F     F     ...     F       [T]       T     ...   T
>                                                               ↑
>                                                        FIRST TRUE!
> ```
> The peak is literally the **First True** element where the slope turns downward!

---

## 1. Problem Statement

An array `arr` is a **mountain array** if and only if:
- $\text{arr.length} \ge 3$
- There exists some index $i$ with $0 < i < \text{arr.length} - 1$ such that:
  - $\text{arr}[0] < \text{arr}[1] < \dots < \text{arr}[i - 1] < \text{arr}[i]$
  - $\text{arr}[i] > \text{arr}[i + 1] > \dots > \text{arr}[\text{arr.length} - 1]$

Given a mountain array `arr`, return the index $i$ of the peak element.

You must solve it in **$O(\log(\text{arr.length}))$ time complexity**.

### Example 1
```text
Input: arr = [0, 1, 0]
Output: 1
```

### Example 2
```text
Input: arr = [0, 2, 1, 0]
Output: 1
```

### Example 3
```text
Input: arr = [0, 10, 5, 2]
Output: 1
```

### Constraints
- $3 \le \text{arr.length} \le 10^5$
- $0 \le \text{arr}[i] \le 10^6$
- `arr` is guaranteed to be a mountain array.

---

## 2. Deep Walkthrough of User's Solution

### User's Code
```java
class Solution {
    public int peakIndexInMountainArray(int[] arr) {
        // Prune index 0 and n - 1 immediately
        int low = 1;
        int high = arr.length - 2;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (arr[mid] > arr[mid - 1] && arr[mid] > arr[mid + 1]) {
                return mid; // Peak found
            } else if (arr[mid] < arr[mid + 1]) {
                low = mid + 1; // Climbing uphill
            } else {
                high = mid - 1; // Downhill
            }
        }

        return -1;
    }
}
```

### Why Bounding `[1, n - 2]` is a Masterstroke
1. **Mathematical Soundness:**  
   The problem definition specifies $0 < i < n - 1$. The peak can **never** be at index $0$ or index $n - 1$. Excluding them from the start narrows the search space immediately.
2. **Elimination of Boundary Checks:**  
   Because $low \ge 1$ and $high \le n - 2$, $mid$ is guaranteed to satisfy:
   $$1 \le mid \le n - 2$$
   This means `mid - 1` is $\ge 0$ and `mid + 1` is $\le n - 1$ on **every single iteration**.  
   No `mid == 0` or `mid == n - 1` guards are ever needed!

---

## 3. The Canonical First True Solution (`arr[mid] > arr[mid + 1]`)

```java
public int peakIndexInMountainArray(int[] arr) {
    int low = 0;
    int high = arr.length - 1;

    // First True of: arr[mid] > arr[mid + 1]
    while (low < high) {
        int mid = low + (high - low) / 2;

        if (arr[mid] < arr[mid + 1]) {
            low = mid + 1; // Still climbing up -> peak is strictly to the right
        } else {
            high = mid;    // Descending -> mid could be the summit itself
        }
    }

    return low; // Converges on the exact peak
}
```

---

## 4. Comparison Table

| Approach | Search Space | Loop Template | Comparisons per Step | Out-of-Bounds Risk | Interview Rating |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Linear Scan** | $[0, n - 1]$ | `for (int i = 1 ...)` | 1 | Guarded | Reject ($O(\log n)$ required). |
| **User's Bounded Space** | $[1, n - 2]$ | `while (low <= high)` | 2 | **Zero (indices safe by design)** | ⭐ **Exceptional domain awareness.** |
| **Canonical First True** | $[0, n - 1]$ | `while (low < high)` | **1** | **Zero ($mid < high$)** | 🏆 **Gold Standard for Interviews.** |

---

## 5. Summary & Transition to LC 1095

In LC 852, you have mastered isolating the single peak of a unimodal sequence in $O(\log n)$.  
This exact function is the **foundation of Phase 4's hardest problem: LC 1095 (Find in Mountain Array)**!
