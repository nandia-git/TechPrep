# Binary Search (LeetCode 704) — The Foundation

> **Pattern:** `Pattern 01: Classic Exact Match`  
> **Curriculum Phase:** `Phase 1: Reboot — Classic Exact Search (Problem 01)`  
> **LeetCode #:** `LC 704`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = nums.length - 1 (Indices)` |
| **2. Monotonic Predicate** | `nums[mid] == target (Exact match) / nums[mid] < target (Direction)` |
| **3. Target Type** | **Exact Match (Template A: low <= high)** |
| **4. Boundary Invariant** | nums[mid] has been tested. If < target, low = mid + 1. If > target, high = mid - 1. Search interval is closed [low, high] and empty when low > high. |
| **5. Edge Cases & Hazards** | Target smaller than all elements, larger than all, single-element array, overflow avoidance via mid = low + (high - low) / 2. |

---

## ChatGPT Pattern Mastery Insight

> The foundation of all binary search. Master why while (low <= high) guarantees testing every single candidate, and why both pointers shrink strictly by 1.

---


## 1. Problem Statement

Given an array of integers `nums` which is sorted in ascending order, and an integer `target`, write a function to search `target` in `nums`. If `target` exists, then return its index. Otherwise, return `-1`.

You must write an algorithm with **$O(\log n)$ runtime complexity**.

### Example 1
```text
Input: nums = [-1, 0, 3, 5, 9, 12], target = 9
Output: 4
Explanation: 9 exists in nums and its index is 4.
```

### Example 2
```text
Input: nums = [-1, 0, 3, 5, 9, 12], target = 2
Output: -1
Explanation: 2 does not exist in nums so return -1.
```

### Constraints:
* $1 \le \text{nums.length} \le 10^4$
* $-10^4 < \text{nums}[i], \text{target} < 10^4$
* All integers in `nums` are **unique**.
* `nums` is sorted in ascending order.

---

# 2. Core Mental Model: Exact Search vs. Boundary Search

Throughout problems 1 to 9, we studied **Boundary Search** (*First True / Last True*).
Here, we examine the purest form of **Exact Match Binary Search**.

```text
               Target Search Space: [low, high]
                             │
                      mid = low + (high - low) / 2
                             │
            ┌────────────────┼────────────────┐
            ▼                ▼                ▼
     nums[mid] == target  nums[mid] > target  nums[mid] < target
         EXACT HIT!        Target is left      Target is right
         Return mid        high = mid - 1       low = mid + 1
```

### The Search Space Invariant:
At every iteration, we maintain the invariant:
> **If `target` exists in the array, it MUST be located in the closed interval `[low, high]`.**

1. **Why `while (low <= high)`?**
   - When `low < high`, there are 2 or more candidate elements.
   - When `low == high`, there is still **exactly 1 candidate element** that has not been checked.
   - Only when `low > high` has the search space become **empty**, proving that `target` does not exist in `nums`.
2. **Why `mid - 1` and `mid + 1`?**
   - Because `nums[mid]` has already been tested and confirmed NOT to be the target.
   - It is safe and optimal to eliminate `mid` completely.

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int search(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) {
                return mid;
            } else if (nums[mid] > target) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return -1;
    }
}
```

### Highlights & Engineering Decisions:
1. **Midpoint Overflow:**
   - Formula: `int mid = low + (high - low) / 2;`
   - Using `(low + high) / 2` is a famous bug first described by Joshua Bloch (author of *Effective Java*). When `low + high > 2^{31} - 1`, the addition wraps into negative numbers.
2. **Strictly Halving the Search Space:**
   - Each iteration cuts the remaining range by half: $n \to \frac{n}{2} \to \frac{n}{4} \dots \to 1$.
   - Maximum iterations: $\lfloor \log_2(n) \rfloor + 1$.
   - For $n = 10,000$, it takes at most **14 comparisons**!

---

# 4. All Alternative Implementations

---

### Approach 1: Classic 3-Branch Iterative (User's Solution)
* **Time Complexity:** $O(\log n)$
* **Space Complexity:** $O(1)$
* Optimal, standard, and easy to explain.

---

### Approach 2: Lower Bound / First True Formulation
Instead of a 3-way check (`==`, `>`, `<`), we can use the universal **Lower Bound** template (`First True` where `nums[i] >= target`):

```java
public int searchLowerBound(int[] nums, int target) {
    int low = 0;
    int high = nums.length; // Range [0, n]

    // FIRST TRUE: find first index where nums[mid] >= target
    while (low < high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] >= target) {
            high = mid;      // keep mid
        } else {
            low = mid + 1;   // eliminate left
        }
    }

    // Check if the converged index is an exact match
    if (low < nums.length && nums[low] == target) {
        return low;
    }
    return -1;
}
```

#### Why Learn This Formulation?
* This is how standard libraries (like C++ `std::lower_bound` or Java `Arrays.binarySearch`) are built.
* It works seamlessly even if the array contains duplicate elements (it always returns the **first occurrence**).
* It does only **1 comparison per iteration** (`nums[mid] >= target`) instead of two.

---

### Approach 3: Recursive Binary Search
We can divide and conquer recursively:

```java
public int searchRecursive(int[] nums, int target) {
    return helper(nums, target, 0, nums.length - 1);
}

private int helper(int[] nums, int target, int low, int high) {
    if (low > high) return -1;

    int mid = low + (high - low) / 2;
    if (nums[mid] == target) return mid;
    if (nums[mid] > target) return helper(nums, target, low, mid - 1);
    return helper(nums, target, mid + 1, high);
}
```

* **Time Complexity:** $O(\log n)$
* **Space Complexity:** $O(\log n)$ auxiliary space due to the recursive call stack.
* **Verdict:** Iterative is preferred because it avoids stack overhead.

---

### Approach 4: Linear Scan (Brute Force)
```java
public int searchLinear(int[] nums, int target) {
    for (int i = 0; i < nums.length; i++) {
        if (nums[i] == target) return i;
    }
    return -1;
}
```
* **Time Complexity:** $O(n)$
* **Space Complexity:** $O(1)$

---

# 5. Comparison Table

| Approach | Time Complexity | Auxiliary Space | Comparisons / Step | Pros | Cons |
|:---|:---|:---|:---|:---|:---|
| **3-Branch Iterative** *(User)* | **$O(\log n)$** | **$O(1)$** | 1 to 2 | Intuitive, early exit on match | 2 checks per loop |
| **Lower Bound (First True)** | **$O(\log n)$** | **$O(1)$** | **1** | Canonical STL pattern, handles duplicates | No early exit |
| **Recursive** | $O(\log n)$ | $O(\log n)$ | 1 to 2 | Elegant recursive structure | Call stack overhead |
| **Linear Scan** | $O(n)$ | $O(1)$ | 1 | Works on unsorted arrays | Fails $O(\log n)$ constraint |

---

# 6. Subtle Pitfalls & Edge Cases

1. **Single-Element Arrays ($n = 1$):**
   - `nums = [5], target = 5`: `low = 0, high = 0`. `mid = 0`. `nums[0] == 5` $\implies$ returns `0`.
   - `nums = [5], target = 2`: `low = 0, high = 0`. `mid = 0`. `5 > 2 \implies high = -1`. Loop ends (`low > high`) $\implies$ returns `-1`.
2. **Two-Element Arrays ($n = 2$):**
   - Ensure `mid` calculation doesn't cause infinite loops when `low + 1 == high`.
3. **Target Outside Array Range:**
   - `target < nums[0]`: `high` moves left repeatedly until `high = -1`. Returns `-1`.
   - `target > nums[n - 1]`: `low` moves right repeatedly until `low = n`. Returns `-1`.
4. **Negative Numbers:**
   - Since $-10^4 < nums[i] < 10^4$, ensure comparison operations handle negative values properly.

---

# 7. Classic Interview Follow-Up Questions

### Follow-up 1: *"What if the array has duplicates and we want the FIRST occurrence?"*
* Switch from 3-branch exact search to **Lower Bound (First True)**:
  - If `nums[mid] >= target`: `high = mid;` (do not stop at match, keep searching left).
  - If `nums[mid] < target`: `low = mid + 1;`

### Follow-up 2: *"What if the array size is infinite or unknown (e.g., streaming API)?"*
* Use **Exponential / Galloping Search**:
  1. Start with range $[0, 1]$.
  2. Double the index ($1, 2, 4, 8, 16, \dots$) until `reader.get(high) >= target`.
  3. Run binary search on $[high / 2, high]$ in $O(\log \text{index})$ time!

### Follow-up 3: *"What if the sorted array was rotated around an unknown pivot?"*
* This is **LeetCode 33 (Search in Rotated Sorted Array)**:
  - Check which half ($[low, mid]$ or $[mid, high]$) is normally sorted, then check if `target` falls within that sorted half!
