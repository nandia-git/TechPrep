# Problem 16: Find Minimum in Rotated Sorted Array (LeetCode 153)

> **Pattern:** `Pattern 03: Rotated Sorted Array (Inflection Point / First True < nums[0] vs nums[high] Anchor)`  
> **Curriculum Phase:** `Phase 3: Rotated Sorted Arrays (Problem 16 in Roadmap)`  
> **LeetCode #:** `LC 153`  
> **Difficulty:** `Medium`  
> **Topics:** `Array`, `Binary Search`

---

## 5-Point Mental Blueprint

| Dimension | User's Approach (Anchor at `nums[0]`) | Canonical Approach (Anchor at `nums[high]`) |
| :--- | :--- | :--- |
| **1. Search Space** | `low = 0, high = nums.length` (Search space allows landing at index $n$ if unrotated). | `low = 0, high = nums.length - 1` (Search space strictly within array indices). |
| **2. Monotonic Predicate** | $P(mid): nums[mid] < nums[0]$ (`F F F [T] T T`). Segment 1 is $\ge nums[0]$ (False); Segment 2 is $< nums[0]$ (True). | $P(mid): nums[mid] > nums[high]$. If True, cliff is to the right $\implies low = mid + 1$. If False, `mid` could be min $\implies high = mid$. |
| **3. Target Type** | **First True** (The smallest index where value is $< nums[0]$). | **First False** of `nums[mid] > nums[high]` (The smallest index of the second segment). |
| **4. Boundary Invariant** | If $nums[mid] \ge nums[0] \implies low = mid + 1$. Else $high = mid$. Post-check: `high == n ? nums[0] : nums[high]`. | If $nums[mid] > nums[high] \implies low = mid + 1$. Else $high = mid$. Always terminates at `nums[low]`. |
| **5. Edge Cases & Hazards** | Fully unrotated array (never enters True; handled by $high == n$ check); size 1 array; size 2 array; negative numbers. | Size 1 (`low == high`); all elements distinct. No post-checks required. |

---

## ChatGPT Pattern Mastery Insight

> **The Tale of Two Anchors: Comparing Against `nums[0]` vs `nums[high]`**  
>
> In a rotated sorted array without duplicates, elements form two increasing ramps separated by a single cliff:
> ```text
> Values
>   ^
>   |        /| (Ramp 1: all values >= nums[0] and > nums[n-1])
>   |       / |
>   |      /  |
>   |     /   |
>   |    /    |             /| (Ramp 2: all values < nums[0] and <= nums[n-1])
>   |   /     |            / |
>   |  /      |   CLIFF   /  |
>   | /       |     ↓    /   |
>   +---------+---------+----+---> Index
>    0      pivot-1   pivot n-1
>                      ↑
>                 MINIMUM ELEMENT
> ```
>
> ### Anchor A: Comparing Against `nums[0]` (User's Intuition)
> - Every element in Ramp 1 has `nums[i] >= nums[0]`.
> - Every element in Ramp 2 has `nums[i] < nums[0]`.
> - This forms a clean **First True** pattern:
>   $$\text{Predicate: } nums[mid] < nums[0] \implies [F, F, F, \dots, F, \mathbf{T}, T, T]$$
> - **The Catch:** What if the array was rotated $n$ times (meaning it is completely unrotated, like `[1, 2, 3, 4]`)?  
>   Then Ramp 2 does not exist! The boolean array is `[F, F, F, F]`.  
>   By expanding the search space to `high = n`, binary search lands on $n$. A simple post-check `high == n ? nums[0] : nums[high]` resolves it cleanly!
>
> ### Anchor B: Comparing Against `nums[high]` (The Canonical Interview Favorite)
> - If `nums[mid] > nums[high]`: $mid$ is on Ramp 1. The minimum must lie strictly to the right $\implies low = mid + 1$.
> - If `nums[mid] <= nums[high]`: $mid$ is on Ramp 2 (or the array is unrotated). The minimum could be $mid$ itself or to the left $\implies high = mid$.
> - **The Beauty of Anchor B:** When the array is unrotated (`[1, 2, 3, 4]`), `nums[mid] <= nums[high]` is ALWAYS true. `high` contracts towards $0$, naturally converging on `nums[0]` **with zero special cases**!

---

## 1. Problem Statement

Suppose an array of length $n$ sorted in ascending order is rotated between $1$ and $n$ times.

Given the sorted rotated array `nums` of **unique** elements, return the **minimum element** of this array.

You must write an algorithm that runs in **$O(\log n)$ time**.

### Example 1
```text
Input: nums = [3, 4, 5, 1, 2]
Output: 1
Explanation: The original array was [1, 2, 3, 4, 5] rotated 3 times.
```

### Example 2
```text
Input: nums = [4, 5, 6, 7, 0, 1, 2]
Output: 0
Explanation: The original array was [0, 1, 2, 4, 5, 6, 7] and it was rotated 4 times.
```

### Example 3
```text
Input: nums = [11, 13, 15, 17]
Output: 11
Explanation: The original array was [11, 13, 15, 17] and it was rotated 4 times (unrotated).
```

### Constraints
- $n == \text{nums.length}$
- $1 \le n \le 5000$
- $-5000 \le \text{nums}[i] \le 5000$
- All the integers of `nums` are **unique**.
- `nums` is sorted and rotated between $1$ and $n$ times.

---

## 2. Deep Walkthrough of User's Solution

### User's Code
```java
class Solution {
    public int findMin(int[] nums) {
        int low = 0;
        int high = nums.length;

        // First True: F F F [T] T T
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= nums[0]) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return high == nums.length ? nums[0] : nums[high];
    }
}
```

### Invariant & Boundary Analysis
1. **Target:** Find the first element belonging to Ramp 2 ($nums[mid] < nums[0]$).
2. **Search Space $[0, n]$:**  
   Setting `high = nums.length` is intentional. If no element in the array is smaller than `nums[0]` (i.e. the array is fully unrotated), `low` and `high` converge at index $n$.
3. **The Ternary Return:**  
   `high == nums.length ? nums[0] : nums[high]` correctly catches the unrotated case and returns `nums[0]`.

---

## 3. The Canonical Interview Solution: Anchoring at `nums[high]`

```java
public int findMinCanonical(int[] nums) {
    int low = 0;
    int high = nums.length - 1;

    while (low < high) {
        int mid = low + (high - low) / 2;

        if (nums[mid] > nums[high]) {
            // mid is in the upper ramp; minimum is strictly to the right
            low = mid + 1;
        } else {
            // mid is in the lower ramp (or array is unrotated);
            // mid could be the minimum itself!
            high = mid;
        }
    }

    // Loop terminates when low == high, pointing directly to the minimum
    return nums[low];
}
```

### Why Can't We Compare Against `nums[low]`? (The Classic Interview Trap)
Many candidates try:
```java
if (nums[mid] > nums[low]) low = mid + 1; // BUG!
```
Consider an unrotated array: `[1, 2, 3, 4, 5]`.
- Here, `nums[mid] = 3 > nums[low] = 1`.
- If you advance `low = mid + 1`, you discard `1`, which is the actual minimum!
- `nums[low]` cannot distinguish between an unrotated array and a rotated array where `mid` is in Ramp 1.  
- **`nums[high]` always works** because in an unrotated array `nums[mid] <= nums[high]` always holds, properly moving `high` left towards `nums[0]`.

---

## 4. Subtle Pitfalls & Edge Cases

1. **Size 1 Array (`[1]`):**
   - User's approach: `low = 0, high = 1, mid = 0`. `nums[0] >= nums[0] \implies low = 1`. Loop terminates. `high == 1 == n \implies nums[0] = 1`.
   - Canonical approach: `low = 0, high = 0`. Loop `low < high` never executes, immediately returns `nums[0] = 1`.
2. **Size 2 Array (`[2, 1]` vs `[1, 2]`):**
   - `[2, 1]`: `mid = 0`, `nums[0] = 2 > nums[1] = 1 \implies low = 1`. Terminates at `nums[1] = 1`.
   - `[1, 2]`: `mid = 0`, `nums[0] = 1 <= nums[1] = 2 \implies high = 0`. Terminates at `nums[0] = 1`.
3. **Duplicates (Preview of LC 154):**
   - If duplicates are present (`[3, 3, 1, 3]`), `nums[mid] == nums[high]` gives NO information about which half contains the min. The boundary must be decremented: `high--`.

---

## 5. Comparison Table

| Approach | Anchor Point | Search Space | Unrotated Handling | Time Complexity | Space Complexity | Interview Rating |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Linear Scan** | None | $[0, n - 1]$ | Trivial | $O(n)$ | $O(1)$ | Reject ($O(\log n)$ required). |
| **User's First True** | `nums[0]` | $[0, n]$ | Ternary post-check (`high == n ? nums[0] : ...`) | $\mathbf{O(\log n)}$ | $\mathbf{O(1)}$ | ⭐ **Excellent mental model.** |
| **Canonical Anchor** | `nums[high]` | $[0, n - 1]$ | Built-in (naturally contracts to index 0) | $\mathbf{O(\log n)}$ | $\mathbf{O(1)}$ | 🏆 **Interviewer Gold Standard.** |

---

## 6. Interview Follow-Up Questions

### Follow-Up 1: How does this connect to LC 33 (Search in Rotated Array)?
- This $O(\log n)$ minimum search is the exact first pass used in the **Two-Pass Solution** of LC 33! Finding the minimum element gives the rotation offset $k$.

### Follow-Up 2: What if the array has duplicates?
- In **LC 154 (Find Minimum in Rotated Sorted Array II)**, when `nums[mid] == nums[high]`, we cannot discard either half safely. We must do `high--`, degrading the worst-case runtime to $O(n)$.
