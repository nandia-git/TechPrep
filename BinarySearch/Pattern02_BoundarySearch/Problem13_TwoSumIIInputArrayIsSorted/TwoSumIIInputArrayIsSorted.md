# Problem 13: Two Sum II - Input Array Is Sorted (LeetCode 167)

> **Pattern:** `Pattern 02: Boundary Search (Binary Search Complement / Two Pointers Elimination)`  
> **Curriculum Phase:** `Phase 2: Boundary Search & Range Queries (Problem 13 in Roadmap)`  
> **LeetCode #:** `LC 167`  
> **Difficulty:** `Medium`  
> **Topics:** `Array`, `Two Pointers`, `Binary Search`

---

## 5-Point Mental Blueprint

| Dimension | User's Approach (Binary Search Complement) | Optimal Two-Pointer Elimination |
| :--- | :--- | :--- |
| **1. Search Space** | Outer loop fixes $i \in [0, n - 2]$. Binary search complement in $j \in [i + 1, n - 1]$. | Pair search space: $left = 0, right = n - 1$. |
| **2. Monotonic Predicate** | $numbers[mid] == target - numbers[i]$ (Exact search). | $sum = numbers[left] + numbers[right]$. Compare $sum$ to $target$. |
| **3. Target Type** | **Exact Match** (Template A: `low <= high`). | **Exact Match** guided by monotonic sum transitions. |
| **4. Boundary Invariant** | If $numbers[mid] < complement$, $low = mid + 1$. Else $high = mid - 1$. | If $sum < target$, no element paired with $left$ can reach target $\implies left++$. If $sum > target$, no element paired with $right$ can drop to target $\implies right--$. |
| **5. Edge Cases & Hazards** | 1-based index conversion (`return new int[]{i + 1, mid + 1}`); duplicate values (e.g. $[0, 0]$ with target $0$); negative numbers. | Integer overflow during sum (constraints fit in 32-bit signed int); exactly one solution guaranteed. |

---

## ChatGPT Pattern Mastery Insight

> **The 2D Matrix Intuition Behind Two Pointers and Binary Search**  
> 
> Why does Two Pointers work so magically on sorted arrays?  
> Consider all possible pair sums as an $n \times n$ matrix $M$, where:
> $$M[i][j] = numbers[i] + numbers[j] \quad (i < j)$$
> 
> Because `numbers` is sorted in ascending order:
> - Every row $i$ is sorted from left to right: $M[i][j] \le M[i][j+1]$.
> - Every column $j$ is sorted from top to bottom: $M[i][j] \le M[i+1][j]$.
> 
> This is identical to **Searching a 2D Sorted Matrix (LC 240)**!
> ```text
>               j = 0   j = 1   j = 2   j = 3 (right)
> i = 0 (left)  [ --,   nums0+1, nums0+2, nums0+3 ]  <-- Top-Right Corner
> i = 1         [ --,     --,   nums1+2, nums1+3 ]
> i = 2         [ --,     --,     --,    nums2+3 ]
> ```
> 
> - **User's Binary Search Approach:** Fix row $i$, and perform a binary search along that row in $O(\log n)$ time. Doing this for all $n$ rows yields $\mathbf{O(n \log n)}$.
> - **Two Pointers Approach:** Start at the **top-right corner** of this sorted matrix ($i = 0, j = n - 1$):
>   - If $M[i][j] > target$, the entire column $j$ is too large $\implies$ eliminate column ($j--$).
>   - If $M[i][j] < target$, the entire row $i$ is too small $\implies$ eliminate row ($i++$).
>   - If $M[i][j] == target$, found!
> 
> Starting at the corner allows us to eliminate an entire row or column in $O(1)$ time, finding the target in **$O(n)$ steps with $O(1)$ space**!

---

## 1. Problem Statement

Given a **1-indexed** array of integers `numbers` that is already sorted in **non-decreasing order**, find two numbers such that they add up to a specific `target` number.

Let these two numbers be `numbers[index1]` and `numbers[index2]` where $1 \le \text{index1} < \text{index2} \le \text{numbers.length}$.

Return the indices of the two numbers, `index1` and `index2`, **added by one** as an integer array `[index1, index2]` of length 2.

The tests are generated such that there is **exactly one solution**. You **may not** use the same element twice.

Your solution must use only **$O(1)$ constant extra space**.

### Example 1
```text
Input: numbers = [2, 7, 11, 15], target = 9
Output: [1, 2]
Explanation: The sum of 2 and 7 is 9. Therefore, index1 = 1, index2 = 2. We return [1, 2].
```

### Example 2
```text
Input: numbers = [2, 3, 4], target = 6
Output: [1, 3]
Explanation: The sum of 2 and 4 is 6. Therefore index1 = 1, index2 = 3. We return [1, 3].
```

### Example 3
```text
Input: numbers = [-1, 0], target = -1
Output: [1, 2]
Explanation: The sum of -1 and 0 is -1. Therefore index1 = 1, index2 = 2. We return [1, 2].
```

### Constraints
- $2 \le \text{numbers.length} \le 3 \cdot 10^4$
- $-1000 \le \text{numbers}[i] \le 1000$
- `numbers` is sorted in **non-decreasing order**.
- $-1000 \le \text{target} \le 1000$
- Exactly one solution exists.

---

## 2. Deep Walkthrough of User's Solution

### User's Code Mechanics
```java
class Solution {
    public int[] twoSum(int[] numbers, int target) {
        for (int i = 0; i < numbers.length; i++) {
            int num1 = numbers[i];
            int num2idx = findNum(target - num1, numbers, i + 1);
            if (num2idx != -1) {
                return new int[]{i + 1, num2idx + 1};
            }
        }
        return null;
    }

    public int findNum(int x, int[] numbers, int start) {
        int low = start;
        int high = numbers.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (numbers[mid] == x) return mid;
            else if (numbers[mid] > x) high = mid - 1;
            else low = mid + 1;
        }
        return -1;
    }
}
```

### Why This Solution Works
1. **Search Space Discipline:** Setting `start = i + 1` guarantees that an element is never paired with itself, and avoids redundant checks of previously evaluated pairs.
2. **Standard Exact Search:** `while (low <= high)` correctly locates the exact complement in $O(\log n)$ time.
3. **1-Based Indexing:** Returns `{i + 1, num2idx + 1}`, directly fulfilling the problem's 1-indexed output requirement.
4. **Complexity:**
   - **Time Complexity:** $O(n \log n)$ — for each of the $n$ elements, a binary search of length $\le n$ is performed.
   - **Space Complexity:** $O(1)$ auxiliary space.

---

## 3. The Globally Optimal Solution: Two Pointers ($O(n)$ Time, $O(1)$ Space)

```java
public int[] twoSumOptimal(int[] numbers, int target) {
    int left = 0;
    int right = numbers.length - 1;

    while (left < right) {
        int sum = numbers[left] + numbers[right];

        if (sum == target) {
            return new int[]{left + 1, right + 1}; // Convert to 1-based indexing
        } else if (sum < target) {
            left++;  // Sum too small: advance left to increase sum
        } else {
            right--; // Sum too large: retreat right to decrease sum
        }
    }

    return new int[]{-1, -1}; // Problem guarantees exactly one solution exists
}
```

### Mathematical Proof of Correctness (Why Elimination is Safe)
At any step with pointers `left` and `right`:
1. **If $numbers[left] + numbers[right] < target$:**
   Since the array is sorted:
   $$\forall k \le right, \quad numbers[left] + numbers[k] \le numbers[left] + numbers[right] < target$$
   $numbers[left]$ cannot form a valid pair with $numbers[right]$ **or any element to the left of $right$**.  
   Therefore, $numbers[left]$ cannot participate in ANY valid solution. Incrementing `left++` safely eliminates it with zero risk of missing the answer.
2. **If $numbers[left] + numbers[right] > target$:**
   Since the array is sorted:
   $$\forall k \ge left, \quad numbers[k] + numbers[right] \ge numbers[left] + numbers[right] > target$$
   $numbers[right]$ cannot form a valid pair with $numbers[left]$ **or any element to the right of $left$**.  
   Therefore, $numbers[right]$ cannot participate in ANY valid solution. Decrementing `right--` safely eliminates it.

---

## 4. Accelerated Hybrid: Two Pointers with Binary Search Jumps

When $n$ is very large and the array has heavily skewed values (e.g. $[1, 2, 3, \dots, 10^6]$ with $target = 10^6$), linear pointer increments (`left++`) can take many steps.  
We can accelerate Two Pointers by **binary searching the next pointer jump**:
- When $sum < target$, binary search the next `left` index such that $numbers[left] \ge target - numbers[right]$.
- When $sum > target$, binary search the next `right` index such that $numbers[right] \le target - numbers[left]$.

This hybrid achieves $O(k \log n)$ where $k \le n$ is the number of jumps.

---

## 5. Comparison Table of All Approaches

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Brute Force** | $O(n^2)$ | $O(1)$ | Simple nested loops. | Times out on $n = 3 \cdot 10^4$. | Reject in interviews. |
| **2. Hash Map (LC 1 approach)** | $O(n)$ | $O(n)$ | Standard for unsorted arrays. | Fails the $O(1)$ space constraint! | Mention to contrast with LC 1. |
| **3. Binary Search (User)** | $O(n \log n)$ | $O(1)$ | Meets $O(1)$ space; natural sorted array utilization. | Slightly sub-optimal time. | ⭐ Strong working solution. |
| **4. Two Pointers (Optimal)** | $\mathbf{O(n)}$ | $\mathbf{O(1)}$ | Optimal time & space; single pass; minimal lines of code. | Requires array to be pre-sorted. | 🏆 **Interviewer Expected Solution.** |

---

## 6. Interview Follow-Up Questions

### Follow-Up 1: How does this generalize to 3Sum (LC 15) and 4Sum (LC 18)?
- **Answer:** Sort the array first ($O(n \log n)$).
  - For **3Sum**: Fix one element $numbers[i]$, then run Two Pointers on the remaining subarray in $O(n)$ time. Total time: $O(n^2)$.
  - For **4Sum**: Fix two elements with nested loops ($O(n^2)$), then run Two Pointers for the remaining two. Total time: $O(n^3)$.
  - For **$k$-Sum**: Generalizes to $O(n^{k-1})$ using recursion.

### Follow-Up 2: What if the array contains duplicate pairs and we must return ALL unique pairs?
- **Answer:** When a match `sum == target` is found, add the pair, then skip duplicates:
  ```java
  while (left < right && numbers[left] == numbers[left + 1]) left++;
  while (left < right && numbers[right] == numbers[right - 1]) right--;
  left++;
  right--;
  ```
