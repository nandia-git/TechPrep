# Problem 08: Find First and Last Position of Element in Sorted Array (LeetCode 34)

> **Pattern:** `Pattern 02: Boundary Search (First True & Last True / Lower Bound & Upper Bound)`  
> **Curriculum Phase:** `Phase 2: Boundary Search & Range Queries (Problem 07 in Roadmap)`  
> **LeetCode #:** `LC 34`  
> **Difficulty:** `Medium`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | First Occurrence: `low = 0, high = nums.length` (half-open $[0, n)$). Last Occurrence: `low = 0, high = nums.length - 1` (closed $[0, n - 1]$). |
| **2. Monotonic Predicate** | **First Position:** $nums[mid] \ge target$ (`F F F [T] T T`). <br>**Last Position:** $nums[mid] \le target$ (`T T T [T] F F`). |
| **3. Target Type** | **Dual Boundary Search:** First True for start index, Last True for end index. |
| **4. Boundary Invariant** | **First:** When $nums[mid] \ge target$, $mid$ could be the first occurrence $\implies high = mid$. When $< target$, $low = mid + 1$.<br>**Last:** When $nums[mid] \le target$, $mid$ could be the last occurrence $\implies low = mid + 1$. When $> target$, $high = mid - 1$. |
| **5. Edge Cases & Hazards** | Empty array ($nums = []$), target not in array, target smaller than all, target larger than all, array of identical elements. |

---

## ChatGPT Pattern Mastery Insight

> **The Rosetta Stone of Boundary Search:**  
> This problem is universally considered the foundational interview test for boundary binary search.
> 
> Interviewers use this to evaluate whether you understand how to navigate duplicate values. In an array with duplicates, exact match binary search (`nums[mid] == target`) lands arbitrarily on *any* index containing `target`. To find the boundaries, you must discard the exact hit and ask:
> * *"Can there be an occurrence further to the left?"* $\implies$ search left ($high = mid$ or $high = mid - 1$).
> * *"Can there be an occurrence further to the right?"* $\implies$ search right ($low = mid + 1$).
> 
> Once you master this, computing the total count of occurrences becomes trivial:
> $$\text{count}(target) = \text{last} - \text{first} + 1$$

---

## 1. Problem Statement

Given an array of integers `nums` sorted in non-decreasing order, find the starting and ending position of a given `target` value.

If `target` is not found in the array, return `[-1, -1]`.

You must write an algorithm with **$O(\log n)$ runtime complexity**.

### Example 1
```text
Input: nums = [5, 7, 7, 8, 8, 10], target = 8
Output: [3, 4]
```

### Example 2
```text
Input: nums = [5, 7, 7, 8, 8, 10], target = 6
Output: [-1, -1]
```

### Example 3
```text
Input: nums = [], target = 0
Output: [-1, -1]
```

### Constraints
* $0 \le \text{nums.length} \le 10^5$
* $-10^9 \le \text{nums}[i] \le 10^9$
* `nums` is a non-decreasing array.
* $-10^9 \le \text{target} \le 10^9$

---

## 2. Core Mental Model: Dissecting the Two Boundaries

In sorted array `[5, 7, 7, 8, 8, 10]` with `target = 8`:

### Boundary 1: Finding the First Position (`findFirst`)
We convert the array into the monotonic boolean predicate: **$nums[i] \ge 8$**

```text
Index:     0    1    2    3    4    5
Array:     5    7    7    8    8   10
nums >= 8: F    F    F    T    T    T
                          ↑
                      First True (Index 3)
```
* If $nums[mid] < target$, the target cannot be at or to the left of $mid \implies low = mid + 1$.
* If $nums[mid] \ge target$, $mid$ could be our answer $\implies high = mid$.
* Search space contracts until $low == high$.

---

### Boundary 2: Finding the Last Position (`findLast`)
We convert the array into the monotonic boolean predicate: **$nums[i] \le 8$**

```text
Index:     0    1    2    3    4    5
Array:     5    7    7    8    8   10
nums <= 8: T    T    T    T    T    F
                               ↑
                           Last True (Index 4)
```
* If $nums[mid] \le target$, $mid$ could be our answer, but there might be a later occurrence $\implies low = mid + 1$.
* If $nums[mid] > target$, $mid$ is strictly too large $\implies high = mid - 1$.
* When the loop `while (low <= high)` terminates, `high` lands exactly on the last index $\le target$.

---

## 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int[] searchRange(int[] nums, int target) {
        int first = findFirst(nums, target);
        int last = findLast(nums, target);
        return new int[]{first, last};
    }

    public int findFirst(int[] nums, int target) {
        int low = 0;
        int high = nums.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < target) low = mid + 1;
            else high = mid;
        }
        return high == nums.length ? -1 : nums[high] != target ? -1 : high;
    }

    public int findLast(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] <= target) low = mid + 1;
            else high = mid - 1;
        }
        return high == -1 ? -1 : nums[high] != target ? -1 : high;
    }
}
```

### Invariant Analysis
1. **Half-Open vs. Closed Ranges:**
   * In `findFirst`, you chose the **half-open interval $[0, n)$** (`high = nums.length`, `while (low < high)`). When $nums = []$, $low = 0, high = 0$, the loop skips immediately and `high == nums.length` evaluates to `0 == 0` (true), safely returning `-1` without index out-of-bounds!
   * In `findLast`, you chose the **closed interval $[0, n - 1]$** (`while (low <= high)`). When $nums = []$, $high = -1$, loop skips, and `high == -1` evaluates to true, returning `-1`.
2. **Two Clean Boundary Checks:**
   * `findFirst`: Checks `high == nums.length` (target exceeds all elements) and `nums[high] != target` (target absent).
   * `findLast`: Checks `high == -1` (target smaller than all elements) and `nums[high] != target` (target absent).

### Interview Optimization Opportunity:
If `first == -1`, the target does not exist at all! You can immediately return `[-1, -1]` and skip `findLast()` entirely:
```java
int first = findFirst(nums, target);
if (first == -1) return new int[]{-1, -1};
int last = findLast(nums, target);
return new int[]{first, last};
```

---

## 4. All Alternative & Optimal Implementations

### Approach 1: User's Dual Template (Separate First & Last Helpers)
* **Time Complexity:** $2 \times O(\log n) = O(\log n)$
* **Space Complexity:** $O(1)$ auxiliary
* **Pros:** Directly illustrates both First True (`low < high`) and Last True (`low <= high`) boundary mechanics.

---

### Approach 2: The Unified `lowerBound` Helper (C++ STL Idiom)
Instead of writing two different binary search functions, we can reuse a single `lowerBound(nums, val)` function:
* $\text{first} = \text{lowerBound}(nums, target)$ (First element $\ge target$)
* $\text{last} = \text{lowerBound}(nums, target + 1) - 1$ (One position before the first element $\ge target + 1$)

```java
class SolutionUnified {
    public int[] searchRange(int[] nums, int target) {
        int first = lowerBound(nums, target);
        // If target is out of bounds or not present
        if (first == nums.length || nums[first] != target) {
            return new int[]{-1, -1};
        }
        int last = lowerBound(nums, target + 1) - 1;
        return new int[]{first, last};
    }

    // Finds the first index where nums[i] >= target (lower_bound)
    private int lowerBound(int[] nums, int target) {
        int low = 0, high = nums.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
```
* **Why Interviewers Love This:** It eliminates code duplication entirely and showcases deep knowledge of standard algorithmic library primitives (`lower_bound` / `upper_bound`).

---

### Approach 3: Candidate Variable Retention (`ans = mid`)
Explicitly record candidate indices inside a standard `while (low <= high)` loop:

```java
public int findBound(int[] nums, int target, boolean isFirst) {
    int low = 0, high = nums.length - 1;
    int ans = -1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] == target) {
            ans = mid;
            if (isFirst) {
                high = mid - 1; // Keep looking left
            } else {
                low = mid + 1;  // Keep looking right
            }
        } else if (nums[mid] < target) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }
    return ans;
}
```

---

### Approach 4: Linear Scan Baseline ($O(n)$ Time)
```java
public int[] searchRangeLinear(int[] nums, int target) {
    int first = -1, last = -1;
    for (int i = 0; i < nums.length; i++) {
        if (nums[i] == target) {
            if (first == -1) first = i;
            last = i;
        }
    }
    return new int[]{first, last};
}
```

---

## 5. Comparison Table

| Approach | Time Complexity | Space Complexity | Code Simplicity | Robustness | Interview Verdict |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User Dual Template** | $O(\log n)$ | $O(1)$ | Moderate (2 methods) | High | **Excellent; clearly derives invariants** |
| **2. Unified `lowerBound`** | $O(\log n)$ | $O(1)$ | **Highest (1 helper)** | High | **Top Google/Meta recommendation** |
| **3. Candidate Retention** | $O(\log n)$ | $O(1)$ | Good (1 helper) | High | Very intuitive to explain |
| **4. Linear Scan** | $O(n)$ | $O(1)$ | High | High | Fails $O(\log n)$ requirement |

---

## 6. Interview Follow-Up Questions

### Q1: How do you count the number of occurrences of `target` in $O(\log n)$?
* **Answer:** Find boundaries using `searchRange`. If `first == -1`, count is 0; otherwise, $\text{count} = \text{last} - \text{first} + 1$.

### Q2: What if the array contains duplicate floating-point numbers (`double[]`)?
* **Answer:** We cannot use `target + 1` for upper bound because floats are continuous! Instead, we must use a strict upper bound predicate: $nums[mid] > target$, or an epsilon threshold: $|nums[mid] - target| < 10^{-7}$.

### Q3: What if $nums$ is an unbounded infinite stream?
* **Answer:** Use **Exponential Search** to double bounds ($high = 1, 2, 4, 8, \dots$) until $nums[high] \ge target$, then run boundary binary search within $[high / 2, high]$.
