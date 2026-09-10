# Problem 17: Search in Rotated Sorted Array II (LeetCode 81)

> **Pattern:** `Pattern 03: Rotated Sorted Array (Duplicates & The 3-Way Deadlock)`  
> **Curriculum Phase:** `Phase 3: Rotated Sorted Arrays (Problem 17 in Roadmap)`  
> **LeetCode #:** `LC 81`  
> **Difficulty:** `Medium`  
> **Topics:** `Array`, `Binary Search`

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | Array indices: `low = 0, high = nums.length - 1`. |
| **2. The 3-Way Deadlock Invariant** | If `nums[low] == nums[mid] == nums[high]`, the inflection point (cliff) could be in **either** the left or right half. You **cannot** determine which half is sorted. |
| **3. Deadlock Resolution** | Because `nums[mid] == target` is checked first, if `nums[low] == nums[mid] == nums[high]`, neither `nums[low]` nor `nums[high]` can be the target. We safely contract both boundaries: `low++; high--; continue;`. |
| **4. Unambiguous Branching** | Once the deadlock is broken: <br>• If `nums[low] <= nums[mid]`, the **left half** is guaranteed to be sorted. Check if `nums[low] <= target && target <= nums[mid]`. <br>• Else, the **right half** is sorted. Check if `nums[mid] <= target && target <= nums[high]`. |
| **5. Edge Cases & Complexity Hazard** | All elements identical (`[1, 1, 1, 1, 1]` with target `2`) degrades binary search to **$O(n)$** linear scan; single-element array; target located at the duplicate boundaries. |

---

## ChatGPT Pattern Mastery Insight

> **The 3-Way Equality Deadlock: Why Duplicates Break Pure $O(\log n)$**  
> 
> In **LC 33 (Unique Elements)**, comparing `nums[low] <= nums[mid]` gave 100% certainty that the left half was sorted.
> 
> With duplicates, consider these two arrays with $target = 0$:
> ```text
> Array A: [ 1,  0,  1,  1,  1 ]      Array B: [ 1,  1,  1,  0,  1 ]
>            ^       ^       ^                   ^       ^       ^
>           low     mid    high                 low     mid    high
> ```
> In both cases:
> $$\text{nums}[low] == \text{nums}[mid] == \text{nums}[high] == 1$$
> - In Array A, the target `0` is in the **left** half `[low ... mid]`.
> - In Array B, the target `0` is in the **right** half `[mid ... high]`.
> 
> There is **zero information** available to deduce which half is sorted or where the cliff lies without looking at more elements!
> 
> ### The Elegant Resolution:
> ```java
> if (nums[low] == nums[high] && nums[low] == nums[mid]) {
>     low++;
>     high--;
>     continue;
> }
> ```
> **Why is this 100% safe?**
> 1. We already evaluated `if (nums[mid] == target) return true;`.
> 2. Since `nums[low] == nums[high] == nums[mid]`, we know that neither `nums[low]` nor `nums[high]` equals `target`.
> 3. Discarding both `low` and `high` loses zero valid solutions and shrinks the ambiguous boundary until the deadlock breaks.
> 
> ### Complexity Implication:
> - **Average Case:** $O(\log n)$ when duplicates are sparse.
> - **Worst Case:** $O(n)$ when all elements are identical (`[1, 1, 1, 1, 1]` looking for `2`). Every iteration only shrinks by 2 elements.

---

## 1. Problem Statement

There is an integer array `nums` sorted in non-decreasing order (not necessarily with distinct values).

Before being passed to your function, `nums` is rotated at an unknown pivot index $k$ ($0 \le k < \text{nums.length}$) such that the resulting array is:
$$[\text{nums}[k], \text{nums}[k+1], \dots, \text{nums}[n-1], \text{nums}[0], \text{nums}[1], \dots, \text{nums}[k-1]]$$

Given the array `nums` after the rotation and an integer `target`, return `true` if `target` is in `nums`, or `false` if it is not in `nums`.

You must decrease the overall operation steps as much as possible.

### Example 1
```text
Input: nums = [2, 5, 6, 0, 0, 1, 2], target = 0
Output: true
```

### Example 2
```text
Input: nums = [2, 5, 6, 0, 0, 1, 2], target = 3
Output: false
```

### Constraints
- $1 \le \text{nums.length} \le 5000$
- $-10^4 \le \text{nums}[i] \le 10^4$
- `nums` is guaranteed to be rotated at some pivot.
- $-10^4 \le \text{target} \le 10^4$

---

## 2. Deep Walkthrough of User's Solution

### User's Code
```java
class Solution {
    public boolean search(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) return true;

            // Step 1: Detect and bypass the 3-way duplicate deadlock
            if (nums[low] == nums[high] && nums[low] == nums[mid]) {
                low++;
                high--;
                continue;
            }

            // Step 2: Left half is sorted
            if (nums[low] <= nums[mid]) {
                if (nums[low] <= target && target <= nums[mid]) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            } 
            // Step 3: Right half is sorted
            else {
                if (nums[mid] <= target && target <= nums[high]) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }
        return false;
    }
}
```

### Why This Solution is Optimal
1. **Target Evaluation Priority:**  
   Checking `nums[mid] == target` before shrinking `low` and `high` ensures we never accidentally discard a target that matches the duplicate value.
2. **Clean Deadlock Pruning:**  
   When `nums[low] == nums[mid] == nums[high]`, executing `low++; high--; continue;` removes the duplicate endpoints simultaneously, pruning the ambiguous noise.
3. **Guaranteed Soundness After Pruning:**  
   Once the deadlock condition is false, either `nums[low] != nums[mid]` or `nums[mid] != nums[high]`. At that point, the standard rotated sorted array logic from LC 33 is 100% mathematically valid!

---

## 3. LC 33 vs LC 81: The Side-by-Side Comparison

| Dimension | LC 33 (Unique Elements) | LC 81 (Duplicates Allowed) |
| :--- | :--- | :--- |
| **Input Guarantee** | All values are strictly unique. | Values can be duplicated arbitrarily. |
| **Sorted-Half Detection** | `nums[low] <= nums[mid]` unconditionally proves left half is sorted. | Deadlock when `nums[low] == nums[mid] == nums[high]`. |
| **Deadlock Handling** | Never occurs. | Must contract boundaries: `low++; high--;`. |
| **Return Type** | Exact index (`int`) or `-1`. | Existence boolean (`boolean`). |
| **Best / Average Time** | $O(\log n)$ | $O(\log n)$ |
| **Worst-Case Time** | $\mathbf{O(\log n)}$ | $\mathbf{O(n)}$ (e.g. `[1, 1, 1, 1, 1]`) |
| **Auxiliary Space** | $O(1)$ | $O(1)$ |

---

## 4. Subtle Pitfalls & Edge Cases

1. **Missing `nums[mid] == target` before `low++` / `high--`:**
   - If you contract boundaries before checking `nums[mid] == target`, you might skip the target when `target == nums[low] == nums[mid] == nums[high]`. Checking `mid` first completely eliminates this hazard.
2. **All Elements Identical (`[1, 1, 1, 1, 1]` with target `0`):**
   - Each iteration shrinks `low` by 1 and `high` by 1.
   - Loop runs $\lceil n / 2 \rceil$ times and safely returns `false`.
3. **Pivot Buried in Duplicates (`[1, 1, 1, 0, 1]` with target `0`):**
   - First iteration shrinks `low` to 1 and `high` to 3.
   - Subarray becomes `[1, 1, 0]`. Now `nums[low] = 1, nums[high] = 0` (no deadlock!).
   - Standard binary search immediately pinpoints `0`.
