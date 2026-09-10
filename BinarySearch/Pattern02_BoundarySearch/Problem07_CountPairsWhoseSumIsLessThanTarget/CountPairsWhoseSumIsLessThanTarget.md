# Count Pairs Whose Sum is Less than Target (LeetCode 2824) — Binary Search, Two Pointers & Collections.sort()

> **Pattern:** `Pattern 02: Boundary Search / Two Pointers Equivalence`  
> **Curriculum Phase:** `Phase 2: Boundary Search & Range Queries (Problem 14)`  
> **LeetCode #:** `LC 2824`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `Indices [i + 1, n - 1] for each index i` |
| **2. Monotonic Predicate** | `nums[j] < target - nums[i] (T T T [T] F F)` |
| **3. Target Type** | **Last True (Upper Bound of valid pair)** |
| **4. Boundary Invariant** | Sort array; for each i, binary search the rightmost j satisfying condition. Add (high - i) pairs; or run Two Pointers in O(n) total. |
| **5. Edge Cases & Hazards** | Negative sums, zero valid pairs, all pairs valid. |

---

## ChatGPT Pattern Mastery Insight

> Bridges binary search range counting with the optimal Two-Pointer approach. Explains how sorting preserves unordered pair combinations.

---


## 1. Problem Statement

Given a **0-indexed** integer list `nums` of length `n` and an integer `target`, return the number of pairs `(i, j)` where:
* $0 \le i < j < n$, and
* `nums[i] + nums[j] < target`

---

### Examples

#### Example 1
```text
Input: nums = [-1, 1, 2, 3, 1], target = 2
Output: 3
Explanation: There are 3 pairs of indices that satisfy the conditions in the statement:
- (0, 1) since 0 < 1 and nums[0] + nums[1] = -1 + 1 = 0 < 2
- (0, 2) since 0 < 2 and nums[0] + nums[2] = -1 + 2 = 1 < 2
- (0, 4) since 0 < 4 and nums[0] + nums[4] = -1 + 1 = 0 < 2
Note that (0, 3) is not counted since nums[0] + nums[3] = -1 + 3 = 2 which is not strictly less than 2.
```

#### Example 2
```text
Input: nums = [-6, 2, 5, -2, -7, -1, 3], target = -2
Output: 10
Explanation: There are 10 pairs of indices that satisfy the conditions.
```

---

### Constraints
* $1 \le \text{nums.length} \le 50$
* $-50 \le \text{nums}[i], \text{target} \le 50$

---

# 2. Comprehensive Guide: When and How to Use `Collections.sort()`

> ### Why do we use `Collections.sort()` instead of `Arrays.sort()`?
> * `Arrays.sort()` is designed for **primitive arrays** (`int[]`, `char[]`, `double[]`) and **object arrays** (`Integer[]`, `String[]`).
> * `Collections.sort()` (or `list.sort()`) is designed for **Java Collections Framework lists** (`List<Integer>`, `ArrayList<String>`, `LinkedList<T>`).
> * In this problem, LeetCode passes `List<Integer> nums`, which is a collection. Calling `Arrays.sort(nums)` directly causes a compiler error!

---

### Key Ways to Sort Collections in Java

#### 1. Natural Ascending Order (`Collections.sort(list)`)
Sorts elements according to their natural comparable order (smallest to largest):
```java
List<Integer> nums = new ArrayList<>(Arrays.asList(5, 2, 8, 1));
Collections.sort(nums); // Result: [1, 2, 5, 8]
```

#### 2. Modern Java 8+ In-Place List Sort (`list.sort(...)`)
Starting in Java 8, `List` has a default method `list.sort()`:
```java
nums.sort(Comparator.naturalOrder()); // Ascending: [1, 2, 5, 8]
nums.sort(null);                     // null defaults to natural order
```

#### 3. Reverse / Descending Order
```java
Collections.sort(nums, Collections.reverseOrder());
// or
nums.sort(Comparator.reverseOrder()); // Descending: [8, 5, 2, 1]
```

#### 4. Custom Comparator with Lambdas
```java
// Sort pairs by first value, then second value:
list.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
```

---

### `Arrays.sort()` vs. `Collections.sort()` Comparison Cheat Sheet

| Feature | `Arrays.sort()` | `Collections.sort()` / `list.sort()` |
| :--- | :--- | :--- |
| **Applicable Types** | `int[]`, `double[]`, `Object[]` | `List<Integer>`, `ArrayList<T>`, `LinkedList<T>` |
| **Import Required** | `java.util.Arrays` | `java.util.Collections` / `java.util.List` |
| **Algorithm Used** | Dual-Pivot Quicksort (primitives) / TimSort (objects) | **TimSort** (Hybrid of MergeSort & InsertionSort) |
| **Time Complexity** | $O(n \log n)$ average | $O(n \log n)$ guaranteed worst-case |
| **Space Complexity** | $O(\log n)$ recursion stack | $O(n)$ temporary run buffer |
| **Stability** | Unstable for primitives, stable for objects | **Guaranteed Stable** (preserves equal element order) |

---

# 3. Core Mental Model

### Does Sorting Break the Condition $i < j$?
* The problem asks for the number of pairs $(i, j)$ with $i < j$ and $nums[i] + nums[j] < target$.
* In set theory, the pair $\{nums[i], nums[j]\}$ is an **unordered pair of elements**.
* Any two distinct elements $\{A, B\}$ can always be ordered by their indices so that the earlier one comes first.
* Therefore, **reordering the elements does not change which pairs can be formed!** Sorting is completely valid and preserves the exact count of valid pairs.

---

### Method 1: Two Pointers ($O(n \log n)$ Sort + $O(n)$ Scan — **Globally Optimal!**)

After sorting `nums`:
1. Place pointer `left = 0` and pointer `right = n - 1`.
2. Check `nums[left] + nums[right]`:
   * **If `nums[left] + nums[right] < target`:**
     * Since `nums` is sorted in ascending order, if `nums[left] + nums[right] < target`, then `nums[left]` paired with **ANY element between `left + 1` and `right`** will ALSO have sum $< target$!
     * Count of valid pairs with `left`:
       $$\text{count} += (\text{right} - \text{left})$$
     * Having counted all valid pairs for `nums[left]`, advance `left++`.
   * **If `nums[left] + nums[right] >= target`:**
     * The sum is too large. Even when paired with the smallest available element `nums[left]`, `nums[right]` exceeds the budget.
     * Therefore, `nums[right]` cannot form a valid pair with `nums[left]` or any element greater than `nums[left]`.
     * Decrement `right--`.

```text
nums = [-7, -6, -2, -1, 2, 3, 5], target = -2

Step 1: left = 0 (-7), right = 6 (5)
  sum = -7 + 5 = -2 (Not < -2) -> right-- (5)

Step 2: left = 0 (-7), right = 5 (3)
  sum = -7 + 3 = -4 < -2
  All pairs (-7, -6), (-7, -2), (-7, -1), (-7, 2), (-7, 3) are valid!
  count += (5 - 0) = 5 pairs!
  left++

Step 3: left = 1 (-6), right = 5 (3)
  sum = -6 + 3 = -3 < -2
  count += (5 - 1) = 4 pairs! (total = 9)
  left++
...
Runs in only n steps!
```

---

### Method 2: User's Binary Search ($O(n \log n)$)

For each fixed element at index `i`, we want to find all indices $j > i$ such that:
$$nums[j] < target - nums[i]$$

In a sorted list, all values strictly smaller than $(target - nums[i])$ form a contiguous block from index $i + 1$ up to some index `high`.
* Predicate: `nums[mid] < target - nums[i]` (LAST TRUE: `T T T F F`).
* At termination, `high` is the last index satisfying the condition.
* If $high \ge i + 1$, the number of valid pairs is:
  $$\text{valid pairs} = high - i$$

---

# 4. Deep Walkthrough of User's Solution

```java
class Solution {
    public int countPairs(List<Integer> nums, int target) {
        Collections.sort(nums);
        int count = 0;
        for (int i = 0; i < nums.size() - 1; i++) {
            int val = nums.get(i);
            int val2 = target - val;
            int e = exists(val2, i + 1, nums);
            if (e != -1) {
                count += e - i;
            }
        }
        return count;
    }

    public int exists(int val, int idx, List<Integer> nums) {
        int low = idx;
        int high = nums.size() - 1;

        // find last value < val: T T T [T] F F -> Last true
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums.get(mid) >= val) high = mid - 1;
            else low = mid + 1;
        }

        return high;
    }
}
```

### Execution Mechanics:
1. **`Collections.sort(nums)`:** Sorts the list in ascending order using TimSort.
2. **Outer Loop ($i = 0 \dots n - 2$):** Considers each element as the first member of the pair.
3. **`exists(val2, i + 1, nums)`:**
   * Searches the range $[i + 1, n - 1]$.
   * When `nums[mid] >= val`: too large $\implies high = mid - 1$.
   * When `nums[mid] < val`: valid candidate; look right $\implies low = mid + 1$.
   * Returns `high` (the rightmost index $< val2$).
4. **Subtle Edge Case Handled Safely:**
   * If no element in $[i + 1, n - 1]$ is $< val2$, `high` ends at $(i + 1) - 1 = i$.
   * Then $e - i = i - i = 0$, so adding $e - i$ adds $0$, producing no false counts!

---

# 5. Subtle Pitfalls & Edge Cases

1. **Negative Numbers:**
   * Elements can be negative (e.g., `nums = [-7, -2]`, `target = -2`).
   * $-7 + (-2) = -9 < -2$. Negative numbers naturally make the sum smaller, handled seamlessly by sorting.
2. **Strict Inequality (`< target` vs `<= target`):**
   * The condition is strictly `< target`. If $nums[i] + nums[j] == target$, it is **not** a valid pair.
3. **No Valid Pairs:**
   * Example: `nums = [2, 3, 4]`, `target = 5`. Smallest sum is $2 + 3 = 5 \not< 5$. Returns `0`.
4. **All Pairs Valid:**
   * When all pairs are $< target$, the total count is $\frac{n(n - 1)}{2}$.

---

# 6. All Alternative & Optimal Solutions

### Approach 1: User's Binary Search ($O(n \log n)$ Time, $O(1)$ Space)
* Sorts the list, then binary searches for each of the $n$ elements.
* Time: $O(n \log n)$ to sort + $n \times O(\log n) = O(n \log n)$.

---

### Approach 2: Two Pointers ($O(n \log n)$ Time, $O(1)$ Space — **Globally Optimal**)

Single pass after sorting:

```java
public int countPairsTwoPointers(List<Integer> nums, int target) {
    Collections.sort(nums);
    int count = 0;
    int left = 0;
    int right = nums.size() - 1;

    while (left < right) {
        if (nums.get(left) + nums.get(right) < target) {
            // All elements between left and right form a valid pair with nums[left]
            count += (right - left);
            left++;
        } else {
            right--;
        }
    }

    return count;
}
```

---

### Approach 3: Brute Force Nested Loops ($O(n^2)$ Time, $O(1)$ Space)

```java
public int countPairsBruteForce(List<Integer> nums, int target) {
    int count = 0;
    int n = nums.size();
    for (int i = 0; i < n; i++) {
        for (int j = i + 1; j < n; j++) {
            if (nums.get(i) + nums.get(j) < target) {
                count++;
            }
        }
    }
    return count;
}
```

---

### Approach 4: High-Performance Primitive `int[]` Two Pointers ($O(n \log n)$ Time, $O(n)$ Space)

Eliminates the object reference overhead and pointer-chasing of `List<Integer>` by dumping elements into a primitive `int[]` array, sorting with CPU cache-friendly dual-pivot quicksort, and scanning with two pointers.

```java
public int countPairsPrimitive(List<Integer> nums, int target) {
    int n = nums.size();
    int[] arr = new int[n];
    for (int i = 0; i < n; i++) {
        arr[i] = nums.get(i); // unbox Integer -> primitive int
    }

    // Dual-Pivot Quicksort directly on contiguous 32-bit primitive integers
    Arrays.sort(arr);

    int count = 0;
    int left = 0;
    int right = n - 1;

    while (left < right) {
        if (arr[left] + arr[right] < target) {
            count += (right - left);
            left++;
        } else {
            right--;
        }
    }

    return count;
}
```

---

# 7. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Two Pointers (List)** | $O(n \log n)$ | $O(1)$ auxiliary | **Fastest on existing list, single linear scan** | Boxing overhead on `.get(i)` | **Standard interview answer** |
| **2. Two Pointers (Primitive `int[]`)** | $O(n \log n)$ | $O(n)$ space | **Maximum cache locality, Dual-Pivot Quicksort, zero boxing** | Requires copying into `int[]` | **Production & systems programming** |
| **3. User: BS** | $O(n \log n)$ | $O(1)$ auxiliary | Clear LAST TRUE range query | $O(n \log n)$ search steps vs $O(n)$ scan | Great binary search practice |
| **4. Brute Force** | $O(n^2)$ | $O(1)$ auxiliary | No sorting required | Inefficient for large $n$ | Small arrays ($n \le 50$) |

---

# 8. Interview Follow-Up Questions

### Q1: Can Two Pointers handle 3-sum or $k$-sum less than target?
* **Answer:** Yes! For 3-Sum less than target, sort the array, fix the first element in an outer loop $i \in [0, n - 1]$ in $O(n)$, and run Two Pointers on the remaining range $[i + 1, n - 1]$ in $O(n)$, yielding an overall $O(n^2)$ algorithm.

### Q2: What if the list is an immutable stream and cannot be sorted in-place? How do we convert to `int[]` to avoid `Integer` boxing?
* **Answer:** 
  1. **Why do we avoid `Integer` objects?**
     * **Memory Bloat:** In 64-bit JVMs, each `Integer` object requires **16 bytes** (12 bytes mark/class word header + 4 bytes integer payload), plus an **8-byte object reference** in the `ArrayList`. Total = **24 bytes per number** compared to just **4 bytes** for primitive `int` (a **6x memory difference**).
     * **Cache Misses & Pointer Chasing:** `ArrayList<Integer>` stores references scattered across the heap. Calling `nums.get(i)` requires dereferencing pointers, destroying CPU L1/L2 data cache locality. In contrast, `int[]` is a contiguous block of memory with spatial locality and hardware prefetching.
     * **Dual-Pivot Quicksort:** `Arrays.sort(int[])` uses primitive Dual-Pivot Quicksort, which runs significantly faster and uses no run-buffer memory compared to object TimSort.
  2. **How to convert `List<Integer>` to `int[]`:**
     * **Method A: Fast Manual Loop (Recommended in Interviews):**
       ```java
       int n = nums.size();
       int[] arr = new int[n];
       for (int i = 0; i < n; i++) {
           arr[i] = nums.get(i); // single allocation, zero stream overhead
       }
       ```
     * **Method B: Java 8 Stream API:**
       ```java
       int[] arr = nums.stream().mapToInt(Integer::intValue).toArray();
       ```
       *(Note: Stream pipelines allocate iterator and intermediate pipeline objects, adding small runtime constant factors compared to the simple `for` loop).*
     * **Why `nums.toArray()` doesn't work:** `nums.toArray()` returns `Object[]` and `nums.toArray(new Integer[0])` returns `Integer[]`. Because Java generics cannot represent primitive types, there is no built-in `List.toIntArray()` without looping or streams.
