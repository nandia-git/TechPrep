# Problem 20: Find Rotation Count in Rotated Sorted Array

> **Pattern:** `Pattern 03: Rotated Sorted Array (Minimum Index Equivalence)`  
> **Curriculum Phase:** `Phase 3: Rotated Sorted Arrays (Problem 20 in Roadmap — Phase Finale!)`  
> **Difficulty:** `Medium`  
> **Classic Reference:** `GeeksforGeeks / Interview Classic`  
> **Topics:** `Array`, `Binary Search`

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | Array indices: `low = 0, high = nums.length - 1`. |
| **2. The Core Equivalence** | In an array initially sorted in ascending order and rotated clockwise by $k$ positions: <br>$$\text{Rotation Count } k == \text{Index of the Minimum Element}$$ |
| **3. Comparison Anchor** | Anchor against `nums[high]`: <br>• If `nums[mid] > nums[high]`, the cliff/minimum is strictly to the right $\implies low = mid + 1$. <br>• If `nums[mid] <= nums[high]`, `mid` could be the minimum index $\implies high = mid$. |
| **4. Target Type & Invariant** | **First False** of `nums[mid] > nums[high]` using `while (low < high)`. Converges when `low == high`, returning the index `low` (or `high`). |
| **5. Edge Cases & Hazards** | Fully unrotated array ($k = 0 \implies$ naturally converges to index 0); single element ($k = 0$); rotation by 1 ($k = 1$); rotation by $n - 1$ ($k = n - 1$). |

---

## ChatGPT Pattern Mastery Insight

> **The Rotation Count $\iff$ Minimum Index Duality**  
> 
> When an ascending array of distinct elements is rotated right (clockwise) by $k$ steps:
> 
> ```text
> Original (k = 0):
> Index:     0   1   2   3   4   5
> Array:    [2,  3,  6, 12, 15, 18]
>            ^
>        Min at index 0 (k = 0 rotations)
> 
> Rotated by k = 2 steps:
> Index:     0   1   2   3   4   5
> Array:   [15, 18,  2,  3,  6, 12]
>                    ^
>               Min at index 2 (k = 2 rotations!)
> 
> Rotated by k = 5 steps:
> Index:     0   1   2   3   4   5
> Array:    [3,  6, 12, 15, 18,  2]
>                                ^
>                           Min at index 5 (k = 5 rotations!)
> ```
> 
> Because the smallest element was originally at index `0`, wherever the smallest element ends up after rotating right is **precisely the number of steps it was shifted**!
> 
> Therefore:
> $$\text{findRotationCount}(nums) \equiv \text{indexOfMinimum}(nums)$$
> 
> In **LC 153**, you returned `nums[low]` (the value).  
> In **Problem 20**, you return `low` (the index itself)!

---

## 1. Problem Statement

Given an integer array `nums` of **distinct** integers that was initially sorted in ascending order and then rotated right (clockwise) by an unknown number of times $k$ ($0 \le k < \text{nums.length}$).

Find the value of $k$ (the **rotation count**).

You must write an algorithm that runs in **$O(\log n)$ time** and **$O(1)$ space**.

### Example 1
```text
Input: nums = [15, 18, 2, 3, 6, 12]
Output: 2
Explanation: The original sorted array was [2, 3, 6, 12, 15, 18]. 
It was rotated right 2 times (the minimum element 2 is at index 2).
```

### Example 2
```text
Input: nums = [7, 9, 11, 12, 5]
Output: 4
Explanation: The original sorted array was [5, 7, 9, 11, 12]. 
It was rotated right 4 times (the minimum element 5 is at index 4).
```

### Example 3
```text
Input: nums = [1, 2, 3, 4, 5]
Output: 0
Explanation: The array is fully sorted and not rotated (k = 0).
```

### Constraints
- $1 \le \text{nums.length} \le 10^5$
- $-10^5 \le \text{nums}[i] \le 10^5$
- All integers in `nums` are **distinct**.
- Array is sorted in ascending order and rotated right between $0$ and $n - 1$ times.

---

## 2. Deep Walkthrough of User's Solution

### User's Code
```java
class Solution {
    public int findRotationCount(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] > nums[high]) {
                // Cliff is strictly to the right
                low = mid + 1;
            } else {
                // mid could be the minimum index itself
                high = mid;
            }
        }

        return high; // low == high
    }
}
```

### Invariant & Convergence Mechanics
1. **The Anchor `nums[high]`:**
   - In any rotated sorted array, the segment to the right of the cliff is strictly smaller than the segment to the left.
   - Comparing `nums[mid]` with `nums[high]` determines which side of the cliff `mid` lies on:
     - If `nums[mid] > nums[high]`: `mid` is on the higher ramp. The minimum element must be to the right $\implies low = mid + 1$.
     - If `nums[mid] <= nums[high]`: `mid` is on the lower ramp (or the array is unrotated). The minimum could be `mid` itself $\implies high = mid$.
2. **Termination:**
   - The loop runs while `low < high`. It terminates when the search space contracts to size 1: `low == high`.
   - Returning `high` (or `low`) gives the exact index of the minimum element, which equals $k$.
3. **Unrotated Invariance:**
   - For an unrotated array `[1, 2, 3, 4, 5]`, `nums[mid] <= nums[high]` is always true.
   - `high` repeatedly contracts towards $0$. The loop finishes with `low == high == 0`, returning $0$ with zero special branches!

---

## 3. Extension: What If Duplicates Are Allowed?

If the array contains duplicate elements (analogous to **LC 154**):
- When `nums[mid] == nums[high]`, we cannot discard half the search space.
- But because `nums[high]` is duplicated at `mid`, decrementing `high--` is safe.
- **Caveat with Duplicates:** If duplicates exist, multiple indices might hold the minimum value. The rotation count is the index of the **first** occurrence of the minimum element that corresponds to the original start of the sorted sequence.

---

## 4. Comparison Table of Rotated Array Operations

| Problem | Goal | Return Value | Invariant Key |
| :--- | :--- | :--- | :--- |
| **LC 33 (Search Unique)** | Find target index | Target index or -1 | Sorted-half range check |
| **LC 153 (Find Min Unique)** | Find minimum value | `nums[low]` (value) | `nums[mid] > nums[high] ? low=mid+1 : high=mid` |
| **LC 81 (Search Duplicates)** | Check target existence | `true` or `false` | 3-way deadlock `low++; high--;` |
| **LC 154 (Find Min Duplicates)**| Find minimum value | `nums[low]` (value) | `nums[mid] == nums[high] ? high-- : ...` |
| **Problem 20 (Rotation Count)** | Find rotation count $k$ | **`low` (index)** | **Identical to LC 153, returning the index!** |
