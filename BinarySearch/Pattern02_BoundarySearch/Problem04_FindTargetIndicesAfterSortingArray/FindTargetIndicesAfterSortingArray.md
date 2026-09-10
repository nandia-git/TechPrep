# Find Target Indices After Sorting Array (LeetCode 2089) — Binary Search & Single-Pass Counting

> **Pattern:** `Pattern 02: Lower Bound & Single-Pass Counting`  
> **Curriculum Phase:** `Phase 2: Associated Practice`  
> **LeetCode #:** `LC 2089`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = nums.length - 1 (After sorting)` |
| **2. Monotonic Predicate** | `nums[mid] >= target (First True / Lower Bound)` |
| **3. Target Type** | **First True / Lower Bound** |
| **4. Boundary Invariant** | Binary search finds the first occurrence index, then linear scan gathers duplicates; or count elements < target directly in O(n). |
| **5. Edge Cases & Hazards** | Target not present (empty list), all elements equal to target. |

---

## ChatGPT Pattern Mastery Insight

> Connects binary search boundary resolution with optimal O(n) counting sort principles.

---


## 1. Problem Statement

You are given a **0-indexed** integer array `nums` and a target element `target`.

A **target index** is an index `i` such that `nums[i] == target`.

Return a list of the target indices of `nums` after sorting `nums` in **non-decreasing order**. If there are no target indices, return an **empty list**. The returned list must be sorted in **increasing order**.

---

### Examples

#### Example 1
```text
Input: nums = [1, 2, 5, 2, 3], target = 2
Output: [1, 2]
Explanation: After sorting, nums is [1, 2, 2, 3, 5].
The indices where nums[i] == 2 are 1 and 2.
```

#### Example 2
```text
Input: nums = [1, 2, 5, 2, 3], target = 3
Output: [3]
Explanation: After sorting, nums is [1, 2, 2, 3, 5].
The index where nums[i] == 3 is 3.
```

#### Example 3
```text
Input: nums = [1, 2, 5, 2, 3], target = 5
Output: [4]
Explanation: After sorting, nums is [1, 2, 2, 3, 5].
The index where nums[i] == 5 is 4.
```

#### Example 4
```text
Input: nums = [1, 2, 5, 2, 3], target = 4
Output: []
Explanation: 4 does not exist in nums.
```

---

### Constraints
* $1 \le \text{nums.length} \le 100$
* $1 \le \text{nums}[i], \text{target} \le 100$

---

# 2. Core Mental Model

### Pattern A: Binary Search on Sorted Array ($O(n \log n)$)
Once `nums` is sorted, all occurrences of `target` are clustered together in a single **contiguous segment**:
$$[\text{firstIndex}, \; \text{lastIndex}]$$

```text
Sorted nums:   [ 1,    2,    2,    3,    5 ]   target = 2
Index:           0     1     2     3     4
                       ▲     ▲
                     first  last
                  Result: [1, 2]
```

To locate this contiguous segment:
1. **Lower Bound (First Occurrence):**
   * Predicate: `nums[mid] >= target` (Pattern: `F F T T T`, FIRST TRUE).
   * Locates the first index `firstIndex` where `nums[firstIndex] == target`.
2. **Expansion / Upper Bound:**
   * Either scan linearly while `nums[i] == target` (User's approach), OR
   * Use a second binary search for Upper Bound (`nums[mid] <= target`, LAST TRUE).

---

### Pattern B: Single-Pass Counting ($O(n)$ Time, $O(1)$ Space) — **Globally Optimal Without Sorting!**

Ask the fundamental question:  
> *"What determines the final position of `target` in a sorted array?"*

In any sorted array:
1. Every element **strictly smaller than `target`** will be placed **before `target`**.
   Therefore, the **first occurrence** of `target` will be at index:
   $$\text{lessCount} = \text{number of elements in } nums < target$$
2. How many times does `target` appear?
   $$\text{targetCount} = \text{number of elements in } nums == target$$
3. Therefore, in the sorted array, `target` will occupy the indices:
   $$[\text{lessCount}, \; \text{lessCount} + 1, \; \dots, \; \text{lessCount} + \text{targetCount} - 1]$$

```text
Example: nums = [1, 2, 5, 2, 3], target = 2

Single pass through unsorted nums:
- Elements < 2:  [1]            -> lessCount = 1
- Elements == 2: [2, 2]         -> targetCount = 2

Without sorting, we instantly know:
First index = lessCount = 1
Total count = 2
Indices are: 1, 2 -> Return [1, 2]!
```

* **No sorting needed!**
* **Time:** $O(n)$ strictly linear.
* **Space:** $O(1)$ auxiliary.
* Runs in **0ms** on LeetCode!

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public List<Integer> targetIndices(int[] nums, int target) {
        Arrays.sort(nums);
        int low = 0;
        int high = nums.length - 1;

        // first T (Lower Bound)
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < target) low = mid + 1;
            else high = mid;
        }

        List<Integer> list = new ArrayList<>();

        for (int i = low; i < nums.length; i++) {
            if (nums[i] == target) list.add(i);
            else break;
        }

        return list;
    }
}
```

### Execution Mechanics & Invariants:
1. **Sorting:** `Arrays.sort(nums)` takes $O(n \log n)$.
2. **Binary Search (`low < high`):**
   * Predicate: `nums[mid] >= target`.
   * When `nums[mid] < target`: `mid` is too small $\implies low = mid + 1$.
   * When `nums[mid] >= target`: `mid` could be the first occurrence $\implies high = mid$.
   * At loop termination (`low == high`), `low` is the **lower bound index** (first element $\ge target$).
3. **Linear Collection:**
   * Starting at `low`, iterate while `nums[i] == target`.
   * As soon as `nums[i] != target`, break immediately.
4. **Graceful Handling of Absent Target:**
   * What if `target` is not in `nums`?
     * If `target` is smaller than all elements (e.g. `nums = [2, 3], target = 1`): `low` ends at `0`. The loop checks `nums[0] == 1` (False) and breaks immediately. Returns `[]`.
     * If `target` is larger than all elements (e.g. `nums = [1, 2], target = 5`): `low` ends at `1`. The loop checks `nums[1] == 5` (False) and breaks immediately. Returns `[]`.
     * The linear collection loop safely guards against missing targets without needing an explicit check!

---

# 4. Subtle Pitfalls & Edge Cases

1. **Target Not in Array:**
   * `nums = [1, 2, 5, 2, 3], target = 4`.
   * Returns an empty list `[]`.
2. **Target Appears Once vs Multiple Times:**
   * Single occurrence: `[3]`.
   * Multiple occurrences: `[1, 2]`.
3. **All Elements Equal to Target:**
   * `nums = [2, 2, 2, 2], target = 2`.
   * Returns `[0, 1, 2, 3]`.
4. **Target Greater Than All Elements:**
   * Binary search points to index `n - 1`. Check `nums[low] == target` fails and returns `[]`.
5. **Target Smaller Than All Elements:**
   * Binary search points to index `0`. Check `nums[low] == target` fails and returns `[]`.

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Binary Search (Lower Bound + Linear Scan)
* **Time Complexity:** $O(n \log n)$
* **Space Complexity:** $O(1)$ auxiliary
* Clean and intuitive.

---

### Approach 2: Pure Dual Binary Search ($O(n \log n)$ Sort, $O(\log n)$ Search)

Find both the first occurrence and the last occurrence strictly using binary search:

```java
public List<Integer> targetIndicesDualBS(int[] nums, int target) {
    Arrays.sort(nums);
    List<Integer> list = new ArrayList<>();

    int first = findFirst(nums, target);
    if (first == -1) return list; // target not found

    int last = findLast(nums, target);

    for (int i = first; i <= last; i++) {
        list.add(i);
    }
    return list;
}

// Lower bound: first index where nums[i] == target
private int findFirst(int[] nums, int target) {
    int low = 0, high = nums.length - 1, ans = -1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] == target) {
            ans = mid;
            high = mid - 1; // look left
        } else if (nums[mid] < target) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }
    return ans;
}

// Upper bound: last index where nums[i] == target
private int findLast(int[] nums, int target) {
    int low = 0, high = nums.length - 1, ans = -1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] == target) {
            ans = mid;
            low = mid + 1; // look right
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

### Approach 3: Single-Pass Counting ($O(n)$ Time, $O(1)$ Space — **Globally Optimal 0ms**)

No sorting required at all!

```java
public List<Integer> targetIndicesCounting(int[] nums, int target) {
    int lessCount = 0;
    int targetCount = 0;

    // Single pass to count smaller elements and target occurrences
    for (int num : nums) {
        if (num < target) {
            lessCount++;
        } else if (num == target) {
            targetCount++;
        }
    }

    // In the sorted array, target will occupy indices:
    // [lessCount, lessCount + targetCount - 1]
    List<Integer> result = new ArrayList<>();
    for (int i = 0; i < targetCount; i++) {
        result.add(lessCount + i);
    }

    return result;
}
```

---

### Approach 4: Simple Sort + Full Scan ($O(n \log n)$)

```java
public List<Integer> targetIndicesSortAndScan(int[] nums, int target) {
    Arrays.sort(nums);
    List<Integer> list = new ArrayList<>();
    for (int i = 0; i < nums.length; i++) {
        if (nums[i] == target) {
            list.add(i);
        }
    }
    return list;
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Single-Pass Counting** | $O(n)$ | $O(1)$ auxiliary | **Globally optimal (0ms)**, no sorting needed | Requires mathematical insight | **Best interview answer** |
| **2. User: BS + Scan** | $O(n \log n)$ | $O(1)$ auxiliary | Fast search once sorted | Modifies array / sorts | Good binary search practice |
| **3. Dual Binary Search** | $O(n \log n)$ | $O(1)$ auxiliary | Pure $O(\log n)$ search phase | More lines of code | Classic LeetCode 34 pattern |
| **4. Sort + Linear Scan** | $O(n \log n)$ | $O(1)$ auxiliary | Easiest to write | Scans entire array | Quick baseline |

---

# 7. Interview Follow-Up Questions

### Q1: Can we solve this problem in $O(n)$ time without modifying the input array?
* **Answer:** Yes! **Approach 3 (Single-Pass Counting)** counts elements $< target$ and elements $== target$ in $O(n)$ time without sorting or modifying `nums` at all.

### Q2: What if the array is already sorted?
* **Answer:** If `nums` is pre-sorted, sorting is bypassed ($0$ ms). Use **Approach 2 (Dual Binary Search)** to find `first` and `last` in $O(\log n)$ time, then output the indices in $O(\text{targetCount})$ time. Total time becomes $O(\log n + k)$.
