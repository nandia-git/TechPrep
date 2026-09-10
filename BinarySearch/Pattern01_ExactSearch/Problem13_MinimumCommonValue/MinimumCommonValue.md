# Minimum Common Value (LeetCode 2540) — Two Pointers & Binary Search

> **Pattern:** `Pattern 01: Smallest Exact Common Match`  
> **Curriculum Phase:** `Phase 1: Associated Practice`  
> **LeetCode #:** `LC 2540`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = nums2.length - 1` |
| **2. Monotonic Predicate** | `nums2[mid] == nums1[i]` |
| **3. Target Type** | **Exact Match (First common hit)** |
| **4. Boundary Invariant** | Binary search each nums1 element in nums2, or run Two Pointers scan from left to right in O(n + m). |
| **5. Edge Cases & Hazards** | No common elements (return -1), arrays of widely differing sizes. |

---

## ChatGPT Pattern Mastery Insight

> Shows when Binary Search beats Two Pointers: if n = 10 and m = 10^7, O(n log m) = ~230 ops vs O(m) = 10^7 ops!

---


## 1. Problem Statement

Given two integer arrays `nums1` and `nums2`, sorted in **non-decreasing order**, return the **minimum integer common** to both arrays. If there is no common integer amongst `nums1` and `nums2`, return `-1`.

Note that an integer is said to be common to `nums1` and `nums2` if both arrays have **at least one occurrence** of that integer.

---

### Examples

#### Example 1
```text
Input: nums1 = [1, 2, 3], nums2 = [2, 4]
Output: 2
Explanation: The smallest element common to both arrays is 2, so we return 2.
```

#### Example 2
```text
Input: nums1 = [1, 2, 3, 6], nums2 = [2, 3, 4, 5]
Output: 2
Explanation: There are two common elements in the array 2 and 3 out of which 2 is the smallest, so 2 is returned.
```

#### Example 3
```text
Input: nums1 = [1, 3, 5], nums2 = [2, 4, 6]
Output: -1
Explanation: There are no common elements in nums1 and nums2, so return -1.
```

---

### Constraints
* $1 \le \text{nums1.length}, \text{nums2.length} \le 10^5$
* $1 \le \text{nums1}[i], \text{nums2}[j] \le 10^9$
* Both `nums1` and `nums2` are sorted in **non-decreasing order**.

---

# 2. Core Mental Model

Since both arrays are already sorted in ascending order, there are two primary algorithmic perspectives:

---

### Method 1: Two Pointers ($O(n + m)$ Time, $O(1)$ Space) — **Optimal for Similar Sizes ($n \approx m$)**

Maintain pointer `i` at `nums1[0]` and pointer `j` at `nums2[0]`:
* If `nums1[i] == nums2[j]`:
  * Since we process both arrays in ascending order, the very first match we encounter is **guaranteed to be the minimum common value**! Return it immediately.
* If `nums1[i] < nums2[j]`:
  * `nums1[i]` is strictly smaller than the current element in `nums2`. Since `nums2` is sorted, `nums1[i]` cannot match `nums2[j]` or anything after it. Move $i++$!
* If `nums1[i] > nums2[j]`:
  * `nums2[j]` is strictly smaller. Move $j++$!

```text
nums1 = [ 1,   2,   3,   6 ]      nums2 = [ 2,   3,   4,   5 ]
          ▲                                 ▲
        i = 0                             j = 0
nums1[0] = 1 < nums2[0] = 2 -> i++

nums1 = [ 1,   2,   3,   6 ]      nums2 = [ 2,   3,   4,   5 ]
               ▲                            ▲
             i = 1                        j = 0
nums1[1] = 2 == nums2[0] = 2 -> MATCH! Return 2!
```

---

### Method 2: Binary Search ($O(n \log m)$) — **Optimal for Asymmetric Sizes ($n \ll m$)**

For each element `num` in `nums1`, binary search for its existence in `nums2`:
* Because `nums1` is sorted, the first `num` that exists in `nums2` is the minimum common value.
* Search takes $O(\log m)$ per element.

---

### Deep Interview Trade-Off: When is Binary Search Faster Than Two Pointers?

| Scenario | Array Sizes | Two Pointers $O(n + m)$ | Binary Search $O(n \log m)$ | Winner |
| :--- | :--- | :--- | :--- | :--- |
| **Similar Lengths** | $n = 10^5, m = 10^5$ | $\approx 2 \times 10^5$ ops | $10^5 \times \log_2(10^5) \approx 1.7 \times 10^6$ ops | **Two Pointers ($8\times$ faster)** |
| **Heavily Asymmetric** | $n = 5, m = 10^7$ | $\approx 10^7$ ops | $5 \times \log_2(10^7) \approx 5 \times 24 = \mathbf{120}$ ops | **Binary Search ($80,000\times$ faster!)** |

> [!TIP]
> **Key Interview Takeaway:**  
> When both arrays are comparable in size ($n \approx m$), **Two Pointers** is optimal.  
> When one array is vastly smaller ($n \ll m$), **Binary Search on the larger array** dominates because $\log m \ll m$.

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int getCommon(int[] nums1, int[] nums2) {
        for (int num : nums1) {
            if (inArray(num, nums2)) return num;
        }
        return -1;
    }

    public boolean inArray(int x, int[] nums) {
        int low = 0;
        int high = nums.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == x) return true;
            else if (nums[mid] > x) high = mid - 1;
            else low = mid + 1;
        }
        return false;
    }
}
```

### Execution Mechanics:
1. **Iterate sequentially through `nums1`:**
   * Because `nums1` is sorted, numbers are tested in strictly increasing order ($nums1[0] \le nums1[1] \le \dots$).
   * The first number that returns `true` from `inArray` is guaranteed to be the minimum common value.
2. **`inArray` (Exact Match Binary Search):**
   * Standard 3-branch binary search on `nums2`.
   * When `nums[mid] == x`: found, returns `true`.
   * When `nums[mid] > x`: target is smaller, look left $\implies high = mid - 1$.
   * When `nums[mid] < x`: target is larger, look right $\implies low = mid + 1$.
3. **If loop completes with no match:** Returns `-1`.

---

# 4. Subtle Pitfalls & Edge Cases

1. **No Common Elements:**
   * `nums1 = [1, 3, 5]`, `nums2 = [2, 4, 6]`.
   * Two pointers advance alternately until both pointers reach the end. Returns `-1`.
2. **Match at the Very First Element:**
   * `nums1 = [2, 5, 8]`, `nums2 = [2, 9, 10]`.
   * Instantly returns `2` in $O(1)$ comparisons.
3. **Arrays with Heavy Duplicates:**
   * `nums1 = [2, 2, 2, 2]`, `nums2 = [2, 2]`.
   * Handled cleanly without extra conditions.
4. **Disjoint Value Ranges:**
   * `nums1 = [1, 2, 3]`, `nums2 = [100, 200, 300]`.
   * Pointers for `nums1` advance to the end without matching.
5. **Array Sizes $n \gg m$ vs $n \ll m$:**
   * In binary search, always search the **larger** array while iterating over the **smaller** array:
     ```java
     if (nums1.length > nums2.length) return getCommon(nums2, nums1);
     ```

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Binary Search ($O(n \log m)$ Time, $O(1)$ Space)
* Iterates through `nums1` and binary searches in `nums2`.
* Time: $O(n \log m)$.

---

### Approach 2: Two Pointers ($O(n + m)$ Time, $O(1)$ Space — **Globally Optimal for Similar Sizes**)

```java
public int getCommonTwoPointers(int[] nums1, int[] nums2) {
    int i = 0, j = 0;
    int n = nums1.length, m = nums2.length;

    while (i < n && j < m) {
        if (nums1[i] == nums2[j]) {
            return nums1[i]; // Smallest common match
        } else if (nums1[i] < nums2[j]) {
            i++;
        } else {
            j++;
        }
    }

    return -1;
}
```

---

### Approach 3: Adaptive Binary Search ($O(\min(n, m) \log(\max(n, m)))$ Time, $O(1)$ Space)

Always iterate over the smaller array to minimize the number of binary searches:

```java
public int getCommonAdaptiveBS(int[] nums1, int[] nums2) {
    // Ensure nums1 is the smaller array
    if (nums1.length > nums2.length) {
        return getCommonAdaptiveBS(nums2, nums1);
    }

    for (int num : nums1) {
        if (binarySearch(nums2, num)) {
            return num;
        }
    }
    return -1;
}

private boolean binarySearch(int[] nums, int target) {
    int low = 0, high = nums.length - 1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] == target) return true;
        else if (nums[mid] < target) low = mid + 1;
        else high = mid - 1;
    }
    return false;
}
```

---

### Approach 4: Hash Set ($O(n + m)$ Time, $O(n)$ Space)

Insert all elements of `nums1` into a `HashSet`, then find the first element of `nums2` present in the set:

```java
public int getCommonHashSet(int[] nums1, int[] nums2) {
    Set<Integer> set = new HashSet<>();
    for (int num : nums1) set.add(num);

    for (int num : nums2) {
        if (set.contains(num)) return num;
    }
    return -1;
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Two Pointers** | $O(n + m)$ | $O(1)$ auxiliary | **Fastest when $n \approx m$**, single pass | Inefficient if $n \ll m$ | Standard interview choice |
| **2. Adaptive BS** | $O(\min(n, m) \log(\max(n, m)))$ | $O(1)$ auxiliary | **Vastly superior if $n \ll m$** | Slightly more comparisons if $n \approx m$ | When sizes differ by orders of magnitude |
| **3. User: BS** | $O(n \log m)$ | $O(1)$ auxiliary | Clean separation | Unfavorable if $n > m$ | Good baseline BS |
| **4. Hash Set** | $O(n + m)$ | $O(n)$ | Unordered data compatible | High memory overhead | When inputs are not sorted |

---

# 7. Interview Follow-Up Questions

### Q1: What if `nums1` has size 10 and `nums2` has size $10^9$ (1 billion elements)?
* **Answer:** Two Pointers would take up to $10^9$ steps! Using **Binary Search**, we only perform 10 searches of $\log_2(10^9) \approx 30$ operations each $\implies 300$ operations total. Binary search is astronomically faster here.

### Q2: What if neither array was sorted?
* **Answer:** Use **Approach 4 (HashSet)** in $O(n + m)$ time, keeping track of the minimum common element found.
