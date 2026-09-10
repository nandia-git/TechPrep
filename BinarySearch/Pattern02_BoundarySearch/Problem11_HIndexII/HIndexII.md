# Problem 11: H-Index II (LeetCode 275)

> **Pattern:** `Pattern 02: Boundary Search (First True / Minimize Index to Maximize H)`  
> **Curriculum Phase:** `Phase 2: Boundary Search & Range Queries (Problem 11 in Roadmap)`  
> **LeetCode #:** `LC 275`  
> **Difficulty:** `Medium`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | Paper index: `low = 0, high = n - 1` (Indices in sorted citations array). |
| **2. Monotonic Predicate** | $P(mid): citations[mid] \ge n - mid$ (`F F F [T] T T`). |
| **3. Target Type** | **First True** (The smallest index $mid$ that satisfies $citations[mid] \ge n - mid$, maximizing $h = n - mid$). |
| **4. Boundary Invariant** | If $citations[mid] < n - mid$, the condition is False $\implies low = mid + 1$. If $\ge n - mid$, $mid$ is valid $\implies high = mid$ (or $high = mid - 1$ in closed template). |
| **5. Edge Cases & Hazards** | All citations are 0 ($[0, 0, 0] \implies h = 0$); single paper with 0 citations ($[0] \implies 0$); all papers have citations $\ge n$ ($[10, 20, 30] \implies 3$); single paper ($[100] \implies 1$). |

---

## ChatGPT Pattern Mastery Insight

> **Inverting the Goal: Maximize $H$ by Minimizing Index $mid$:**  
> The problem asks to **maximize** the $h$-index.
> 
> Naturally, candidates often reach for the "Last True" template trying to maximize something. But notice the mathematical relation:
> $$h = n - mid$$
> Because the array is sorted, as the index $mid$ increases from left to right:
> * $citations[mid]$ **increases** (more citations).
> * Candidate paper count $n - mid$ **decreases** (fewer papers).
> 
> At some transition index, $citations[mid]$ crosses and exceeds $n - mid$:
> ```text
> index:              0      1      2      3      4
> citations:          0      1      3      5      6
> h = (n - index):    5      4      3      2      1
> citations >= h:     F      F      T      T      T
>                                   ↑
>                              First True (Index 2 -> h = 3)
> ```
> To get the **largest** $h = n - mid$, you must pick the **smallest** valid $mid$.  
> Hence, this is a quintessential **First True** boundary problem!

---

## 1. Problem Statement

Given an array of integers `citations` where `citations[i]` is the number of citations a researcher received for their $i^{\text{th}}$ paper and `citations` is sorted in **ascending order**, return the researcher's **$h$-index**.

According to the definition of $h$-index:
> A scientist has an index $h$ if $h$ of their $n$ papers have **at least $h$ citations each**, and the other $n - h$ papers have **no more than $h$ citations each**.

If there are several possible values for $h$, the **maximum** one is taken as the $h$-index.

You must write an algorithm that runs in **$O(\log n)$ time**.

### Example 1
```text
Input: citations = [0, 1, 3, 5, 6]
Output: 3
Explanation: [0, 1, 3, 5, 6] means the researcher has 5 papers in total.
Since 3 papers have at least 3 citations each and the remaining 2 have no more than 3 citations each, their h-index is 3.
```

### Example 2
```text
Input: citations = [1, 2, 100]
Output: 2
Explanation: 2 papers have at least 2 citations each (papers with 2 and 100 citations).
```

### Constraints
* $n == \text{citations.length}$
* $1 \le n \le 10^5$
* $0 \le \text{citations}[i] \le 1000$
* `citations` is sorted in **ascending order**.

---

## 2. Core Mental Model

Let $n$ be the total number of papers.  
If we select index $mid$:
* There are exactly $n - mid$ papers from index $mid$ to $n - 1$.
* Because `citations` is sorted in ascending order, $citations[mid]$ is the **minimum citation count** among all these $n - mid$ papers.
* Therefore, if $citations[mid] \ge n - mid$, then **every one of these $n - mid$ papers has at least $n - mid$ citations!**

$$\text{Valid Condition } P(mid): citations[mid] \ge n - mid$$

Evaluating over `citations = [0, 1, 3, 5, 6]` ($n = 5$):
* $mid = 0: citations[0] = 0 \ge 5$ $\implies$ **False**
* $mid = 1: citations[1] = 1 \ge 4$ $\implies$ **False**
* $mid = 2: citations[2] = 3 \ge 3$ $\implies$ **True** (Candidate $h = 5 - 2 = 3$)
* $mid = 3: citations[3] = 5 \ge 2$ $\implies$ **True** (Candidate $h = 5 - 3 = 2$)
* $mid = 4: citations[4] = 6 \ge 1$ $\implies$ **True** (Candidate $h = 5 - 4 = 1$)

We want the maximum $h$, which occurs at the **First True index** ($mid = 2 \implies h = 3$).

---

## 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int hIndex(int[] citations) {
        int n = citations.length;
        int low = 0;
        int high = n - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (citations[mid] < n - mid) low = mid + 1;
            else high = mid;
        }

        return citations[high] < n - high ? 0 : n - high;
    }
}
```

### Invariant & Boundary Analysis:
1. **Loop Condition (`low < high`):**
   * Uses the standard First True template.
   * When `citations[mid] < n - mid`, the condition fails $\implies$ answer must lie to the right (`low = mid + 1`).
   * When `citations[mid] >= n - mid`, $mid$ is valid $\implies$ keep $mid$ as candidate and search left (`high = mid`).
2. **Post-Loop Check (`citations[high] < n - high ? 0 : n - high`):**
   * If all citations are 0 (e.g., `[0, 0, 0]`), the condition is False everywhere.
   * `low` and `high` converge to $n - 1$.
   * $citations[n - 1] = 0 < 1$. The ternary check safely detects this and returns `0`.

---

## 4. Alternative Implementations

### Approach 1: User's First True Template (`low < high`)
* **Time:** $O(\log n)$
* **Space:** $O(1)$ auxiliary
* **Pros:** Directly models First True logic with explicit post-loop check.

---

### Approach 2: Clean Closed-Interval Template (`while (low <= high)`)
In the closed template, `low` naturally points to the first valid index upon loop termination, completely eliminating the need for a post-loop ternary check:

```java
public int hIndexClean(int[] citations) {
    int n = citations.length;
    int low = 0, high = n - 1;

    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (citations[mid] >= n - mid) {
            high = mid - 1; // Try to find a smaller index (larger h)
        } else {
            low = mid + 1;  // Citations too small, search right
        }
    }

    // Upon termination, low is the first index where citations[low] >= n - low
    return n - low;
}
```
* **Why this works seamlessly:**
  * If no elements qualify (e.g. `[0, 0, 0]`), `low` ends at index $n$, and `n - low = n - n = 0`!
  * If all elements qualify (e.g. `[10, 11, 12]`), `low` ends at index $0$, and `n - low = n - 0 = n`!
  * No extra `if` or ternary check is required.

---

### Approach 3: Linear Scan Baseline ($O(n)$ Time)
```java
public int hIndexLinear(int[] citations) {
    int n = citations.length;
    for (int i = 0; i < n; i++) {
        if (citations[i] >= n - i) {
            return n - i;
        }
    }
    return 0;
}
```

---

## 5. Comparison Table

| Approach | Time Complexity | Space Complexity | Lines of Code | Edge Case Handling | Interview Verdict |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: First True (`low < high`)** | $O(\log n)$ | $O(1)$ | ~15 | Ternary check on `high` | **Very strong; clear mental diagram** |
| **2. Clean Closed (`low <= high`)** | $O(\log n)$ | $O(1)$ | **10** | **Automatic (`n - low`)** | **Top Google/Meta recommendation** |
| **3. Linear Scan** | $O(n)$ | $O(1)$ | ~7 | Trivial | Fails $O(\log n)$ requirement |

---

## 6. Interview Follow-Up Questions

### Q1: What is the difference between LC 274 (H-Index I) and LC 275 (H-Index II)?
* **Answer:**
  * In **LC 274**, the citations array is **unsorted**. Sorting takes $O(n \log n)$, or we can use bucket sort (counting array) in $O(n)$ time.
  * In **LC 275**, the citations array is **pre-sorted in ascending order**, which allows binary search to achieve optimal **$O(\log n)$** time.

### Q2: Can this be framed as Binary Search on Answer Space (Pattern 05)?
* **Answer:** Yes! The answer $h$ must lie in $[0, n]$. We can binary search $h \in [0, n]$:
  * For candidate $h$, check if $citations[n - h] \ge h$ in $O(1)$ time.
  * Binary searching $h \in [0, n]$ also takes $O(\log n)$ time.
