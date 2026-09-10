# Problem 15: Search in Rotated Sorted Array (LeetCode 33)

> **Pattern:** `Pattern 03: Rotated Sorted Array (The Sorted-Half Invariant)`  
> **Curriculum Phase:** `Phase 3: Rotated Sorted Arrays (Problem 15 in Roadmap)`  
> **LeetCode #:** `LC 33`  
> **Difficulty:** `Medium`  
> **Topics:** `Array`, `Binary Search`

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | Array indices: `low = 0, high = nums.length - 1`. |
| **2. The Sorted-Half Invariant** | In any rotated sorted array, splitting at `mid` **always** divides the array into one cleanly sorted half and one rotated half. <br>• If `nums[low] <= nums[mid]`, the **left half** `[low ... mid]` is sorted. <br>• Else, the **right half** `[mid ... high]` is sorted. |
| **3. Target In-Bounds Predicate** | • If left is sorted: Check if `nums[low] <= target && target < nums[mid]`. If yes, search left (`high = mid - 1`), else search right (`low = mid + 1`). <br>• If right is sorted: Check if `nums[mid] < target && target <= nums[high]`. If yes, search right (`low = mid + 1`), else search left (`high = mid - 1`). |
| **4. Target Type & Invariant** | **Exact Match** (Template A: `while (low <= high)`). If `nums[mid] == target`, return immediately. |
| **5. Edge Cases & Hazards** | Single element array (`[1]` target 0); two elements (`[3, 1]` target 1); array not rotated (`[1, 2, 3]`); target at extreme ends; negative numbers. Must use `<=` in `nums[low] <= nums[mid]` so that when `low == mid`, the left half is treated as sorted. |

---

## ChatGPT Pattern Mastery Insight

> **The Universal Invariant of Rotated Sorted Arrays**  
> 
> A sorted array rotated at an unknown pivot index looks like two increasing segments:
> ```text
> Values
>   ^
>   |        /|
>   |       / |
>   |      /  |
>   |     /   |             /|
>   |    /    |            / |
>   |   /     |           /  |
>   |  /      |          /   |
>   | /       |         /    |
>   +---------+--------+-----+---> Index
>    low     pivot    mid   high
> ```
> 
> When you pick `mid = low + (high - low) / 2`:
> 1. The pivot **cannot be in both halves**.
> 2. Therefore, **at least one half is guaranteed to be purely monotonic (cleanly sorted)!**
> 
> **How to spot the clean half:**
> Simply compare the endpoints:
> - If `nums[low] <= nums[mid]`: The left half contains NO cliff / pivot. It is strictly ascending.
> - If `nums[low] > nums[mid]`: The left half contains the cliff. Therefore, the **right half** `[mid ... high]` must be clean and strictly ascending!
> 
> Once you find the clean half, testing if `target` belongs in it is a simple $O(1)$ boundary check:
> `nums[clean_start] <= target && target <= nums[clean_end]`.
> - If it is inside: Discard the messy half!
> - If it is NOT inside: Discard the clean half!
> 
> You reduce the search space by half at every single step $\implies \mathbf{O(\log n)}$ guaranteed!

---

## 1. Problem Statement

There is an integer array `nums` sorted in ascending order (with **distinct values**).

Prior to being passed to your function, `nums` is possibly rotated at an unknown pivot index $k$ ($1 \le k < \text{nums.length}$) such that the resulting array is:
$$[\text{nums}[k], \text{nums}[k+1], \dots, \text{nums}[n-1], \text{nums}[0], \text{nums}[1], \dots, \text{nums}[k-1]]$$

For example, `[0, 1, 2, 4, 5, 6, 7]` might be rotated at pivot index 3 and become `[4, 5, 6, 7, 0, 1, 2]`.

Given the array `nums` after the possible rotation and an integer `target`, return the **index** of `target` if it is in `nums`, or `-1` if it is not in `nums`.

You must write an algorithm with **$O(\log n)$ runtime complexity**.

### Example 1
```text
Input: nums = [4, 5, 6, 7, 0, 1, 2], target = 0
Output: 4
```

### Example 2
```text
Input: nums = [4, 5, 6, 7, 0, 1, 2], target = 3
Output: -1
```

### Example 3
```text
Input: nums = [1], target = 0
Output: -1
```

### Constraints
- $1 \le \text{nums.length} \le 5000$
- $-10^4 \le \text{nums}[i] \le 10^4$
- All values of `nums` are **unique**.
- `nums` is an ascending array that is possibly rotated.
- $-10^4 \le \text{target} \le 10^4$

---

## 2. Deep Walkthrough of User's Solution

### User's Code
```java
class Solution {
    public int search(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) return mid;

            // Check if the left half is sorted
            if (nums[low] <= nums[mid]) {
                if (nums[low] <= target && target <= nums[mid]) {
                    high = mid - 1; // Target is within sorted left half
                } else {
                    low = mid + 1;  // Target is in right half
                }
            } 
            // Otherwise, the right half must be sorted
            else {
                if (nums[mid] <= target && target <= nums[high]) {
                    low = mid + 1;  // Target is within sorted right half
                } else {
                    high = mid - 1; // Target is in left half
                }
            }
        }

        return -1;
    }
}
```

### Why This Solution is 100% Optimal & Clean
1. **The `<=` in `nums[low] <= nums[mid]`:**  
   When the subarray size is 2 (e.g. `[3, 1]`, `low = 0, high = 1`), integer division sets `mid = 0`.  
   Here, `low == mid`. Having `<=` ensures `[low ... mid]` (a single element) is considered sorted, directing execution to check if `target` equals or lies in that range. Without `<=`, the algorithm would wrongly assume the right half is sorted!
2. **Elimination Logic:**  
   Because elements are unique, if the target is within the bounds of the cleanly sorted half, it **must** be there if it exists in the array at all. If it is outside those bounds, it **cannot** be in that half, safely eliminating that entire half.
3. **Exact Match Loop:**  
   Using `while (low <= high)` guarantees that single-element search spaces are evaluated. If `nums[mid] == target`, it terminates immediately.

---

## 3. Alternative Approach: The Two-Pass Pivot Search

An alternative way to think about this problem (frequently asked in system design or modular coding interviews):

1. **Pass 1:** Use Binary Search to find the **minimum element index** (the rotation pivot $k$) in $O(\log n)$ (LeetCode 153).
2. **Pass 2:** The pivot splits the array into two sorted subarrays: `[0 ... k - 1]` and `[k ... n - 1]`.
   - Determine which subarray `target` belongs to by comparing with `nums[n - 1]`.
   - Perform a standard binary search on that single sorted subarray in $O(\log n)$.

```java
public int searchTwoPass(int[] nums, int target) {
    int n = nums.length;
    // Step 1: Find pivot (index of minimum element)
    int low = 0, high = n - 1;
    while (low < high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] > nums[high]) {
            low = mid + 1;
        } else {
            high = mid;
        }
    }
    int pivot = low; // Smallest element index

    // Step 2: Decide which sorted half to search
    if (target >= nums[pivot] && target <= nums[n - 1]) {
        low = pivot;
        high = n - 1;
    } else {
        low = 0;
        high = pivot - 1;
    }

    // Step 3: Standard Exact Binary Search
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] == target) return mid;
        else if (nums[mid] < target) low = mid + 1;
        else high = mid - 1;
    }

    return -1;
}
```

---

## 4. Subtle Pitfalls & Edge Cases

1. **Strict `<` vs `<=` Comparison:**
   - In `nums[low] <= nums[mid]`: The equality `<=` is **mandatory** for arrays of length 1 or 2 where `low == mid`.
2. **Array Not Rotated ($k = 0$):**
   - For an unrotated array like `[1, 2, 3, 4, 5]`, `nums[low] <= nums[mid]` is always true, gracefully degrading into a standard binary search.
3. **Single Element Array:**
   - If `nums = [1]` and `target = 0`: `mid = 0`, `nums[mid] != target`, `nums[low] <= nums[mid]` is true, `target <= nums[mid]` is false $\implies low = 1 > high$, loop terminates and returns `-1`.

---

## 5. Comparison Table

| Approach | Time Complexity | Auxiliary Space | Passes | Code Simplicity | Interview Recommendation |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Linear Scan** | $O(n)$ | $O(1)$ | 1 | Trivial | Reject (violates $O(\log n)$ requirement). |
| **Two-Pass (Find Pivot then BS)** | $O(\log n)$ | $O(1)$ | 2 | Modular, uses LC 153 + LC 704 | Good for explaining modular design. |
| **One-Pass (User's Sorted Half)** | $\mathbf{O(\log n)}$ | $\mathbf{O(1)}$ | **1** | Elegant, single loop | 🏆 **Gold Standard for Interviews.** |

---

## 6. Interview Follow-Up Preview: What Breaks When Duplicates Are Allowed?

In **LeetCode 81 (Search in Rotated Sorted Array II)**, duplicates are allowed:
$$\text{nums} = [1, 0, 1, 1, 1] \quad \text{or} \quad [1, 1, 1, 0, 1]$$

When `nums[low] == nums[mid] == nums[high]`:
- You **cannot** determine whether the left half or right half is sorted!
- Resolution: Shrink the search space by moving the pointers inward: `low++` and `high--`.
- Worst-case time complexity degrades from $O(\log n)$ to $O(n)$ (when all elements are identical except one).
