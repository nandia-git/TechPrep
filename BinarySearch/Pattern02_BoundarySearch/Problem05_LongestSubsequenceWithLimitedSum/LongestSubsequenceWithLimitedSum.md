# Longest Subsequence With Limited Sum (LeetCode 2389) — Greedy, Prefix Sums & Upper Bound Binary Search

> **Pattern:** `Pattern 02: Prefix Sum + Upper Bound (Last True)`  
> **Curriculum Phase:** `Phase 2: Associated Practice`  
> **LeetCode #:** `LC 2389`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = prefix.length - 1` |
| **2. Monotonic Predicate** | `prefix[mid] <= query (T T T [T] F F)` |
| **3. Target Type** | **Last True / Upper Bound** |
| **4. Boundary Invariant** | Sort array greedily, build prefix sum; binary search Last True <= query. Resulting subsequence length is high + 1. |
| **5. Edge Cases & Hazards** | Query smaller than smallest prefix sum (returns 0), query larger than entire array sum. |

---

## ChatGPT Pattern Mastery Insight

> Combines Greedy + Prefix Sums + Binary Search to answer offline queries in O((n + m) log n).

---


## 1. Problem Statement

You are given an integer array `nums` of length `n`, and an integer array `queries` of length `m`.

Return an array `answer` of length `m` where `answer[i]` is the **maximum size of a subsequence** that you can take from `nums` such that the **sum of its elements is less than or equal to `queries[i]`**.

A **subsequence** is an array that can be derived from another array by deleting some or no elements without changing the order of the remaining elements.

---

### Examples

#### Example 1
```text
Input: nums = [4, 5, 2, 1], queries = [3, 10, 21]
Output: [2, 3, 4]
Explanation: We query as follows:
- For queries[0] = 3: The subsequence [2, 1] has a sum of 3, which is <= 3. 
  The maximum size of such a subsequence is 2.
- For queries[1] = 10: The subsequence [4, 5, 1] or [4, 2, 1] has sum <= 10. 
  The maximum size is 3 (e.g. [4, 2, 1] sum = 7 <= 10; adding 5 exceeds 10).
- For queries[2] = 21: All 4 elements sum to 12 <= 21. 
  The maximum size is 4.
```

#### Example 2
```text
Input: nums = [2, 3, 4, 5], queries = [1]
Output: [0]
Explanation: The empty subsequence is the only subsequence having a sum <= 1, so answer[0] = 0.
```

---

### Constraints
* $n == \text{nums.length}$
* $m == \text{queries.length}$
* $1 \le n, m \le 1000$
* $1 \le \text{nums}[i] \le 10^6$
* $1 \le \text{queries}[i] \le 10^9$

---

# 2. Core Mental Model

### Step 1: The Greedy Choice Property
A subsequence allows picking **any subset** of elements from `nums`. The order in which we pick them does not matter for their sum.

To **maximize the count** of chosen elements while staying within a budget $Q$:
* Which numbers should we choose first?
* **Always pick the smallest available numbers!**
* Picking a larger number instead of a smaller one uses up more of the budget $Q$ without providing any additional elements.

Therefore, sorting `nums` in **ascending order** is provably optimal.

---

### Step 2: The Monotonic Prefix Sum Array
Once `nums` is sorted:
$$\text{nums} = [1, 2, 4, 5]$$

Compute its cumulative running sum (prefix sum):
$$\text{prefix} = [1, 3, 7, 12]$$

Meaning of `prefix[i]`:
* `prefix[0] = 1`: Minimum sum to pick **1** element.
* `prefix[1] = 3`: Minimum sum to pick **2** elements.
* `prefix[2] = 7`: Minimum sum to pick **3** elements.
* `prefix[3] = 12`: Minimum sum to pick **4** elements.

Because all $\text{nums}[i] \ge 1$ (strictly positive), the `prefix` array is **strictly monotonically increasing**:
$$\text{prefix}[0] < \text{prefix}[1] < \text{prefix}[2] < \dots < \text{prefix}[n - 1]$$

---

### Step 3: Binary Search on Prefix Sums (LAST TRUE / Upper Bound)

For each query $Q$, we want to find the **maximum number of elements** whose sum is $\le Q$.
This translates directly to finding the **last index `high`** where:
$$\text{prefix}[mid] \le Q$$

```text
prefix:      [ 1,     3,     7,     12 ]   Query Q = 10
Index:         0      1      2       3
Predicate:     T      T      T       F
                             ▲
                       high = 2 (prefix[2] = 7 <= 10)

Result: Size = high + 1 = 2 + 1 = 3 elements!
```

* If $Q < \text{prefix}[0]$ (e.g. $Q = 0$): `high` ends at `-1` $\implies$ Size = `high + 1 = 0`.
* If $Q \ge \text{prefix}[n - 1]$: `high` ends at $n - 1$ $\implies$ Size = `n`.

> [!TIP]
> Notice that `high + 1` automatically gives the exact answer for all cases, including when no elements can be picked (`high = -1` gives `-1 + 1 = 0`).  
> Furthermore, since binary search terminates with `low = high + 1`, **returning `low` directly gives the exact size!**

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int[] answerQueries(int[] nums, int[] queries) {
        Arrays.sort(nums);
        int[] prefix = new int[nums.length];
        prefix[0] = nums[0];

        for (int i = 1; i < nums.length; i++) {
            prefix[i] = prefix[i - 1] + nums[i];
        }

        int[] ans = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int x = getLastLessEqual(queries[i], prefix);
            if (x == -1) ans[i] = 0;
            else ans[i] = x + 1;
        }
        return ans;
    }

    public int getLastLessEqual(int target, int[] prefix) {
        // last: T T T F F
        int low = 0;
        int high = prefix.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (prefix[mid] <= target) low = mid + 1;
            else high = mid - 1;
        }

        return high;
    }
}
```

### Execution Mechanics & Invariants:
1. **Sorting:** `Arrays.sort(nums)` takes $O(n \log n)$ to sort elements greedily.
2. **Prefix Sum Construction:** `prefix[i] = prefix[i - 1] + nums[i]` takes $O(n)$ time.
3. **`getLastLessEqual` (LAST TRUE Pattern):**
   * Predicate: `prefix[mid] <= target`.
   * When `prefix[mid] <= target`: `mid` is a valid candidate; we check right $\implies low = mid + 1$.
   * When `prefix[mid] > target`: `mid` exceeds the budget; we check left $\implies high = mid - 1$.
   * At loop termination, `high` is the index of the largest prefix sum $\le target$.
   * If even `prefix[0] > target`, `high` becomes `-1`.
4. **Answer Mapping:**
   * If `x == -1`: No elements fit in the budget $\implies ans[i] = 0$.
   * Otherwise: Elements from index $0$ through $x$ can be taken $\implies ans[i] = x + 1$.

---

# 4. Subtle Pitfalls & Edge Cases

1. **Query Smaller Than Smallest Element ($Q < nums[0]$):**
   * `x = -1` $\implies ans[i] = 0$. Handled cleanly.
2. **Query Larger Than Total Sum ($Q \ge prefix[n-1]$):**
   * `x = n - 1` $\implies ans[i] = n$. All elements can be selected.
3. **Integer Overflow Check:**
   * Constraints: $nums[i] \le 10^6$ and $n \le 1000$.
   * Maximum possible prefix sum = $1000 \times 10^6 = 10^9$.
   * Since $10^9 < 2.14 \times 10^9$ (`Integer.MAX_VALUE`), the prefix sums **safely fit within standard 32-bit signed integers** (`int`).
4. **Single Element Array ($n = 1$):**
   * `nums = [5], queries = [4, 5, 6]` $\implies ans = [0, 1, 1]$.

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Greedy Sort + Prefix Sum + Binary Search
* **Time Complexity:** $O(n \log n + m \log n)$
* **Space Complexity:** $O(n)$ for prefix array
* Clean and modular.

---

### Approach 2: In-Place Prefix Sum ($O(n \log n + m \log n)$ Time, $O(1)$ Space)

We don't even need a separate `prefix` array! We can accumulate the prefix sum directly in `nums`:

```java
public int[] answerQueriesInPlace(int[] nums, int[] queries) {
    Arrays.sort(nums);
    for (int i = 1; i < nums.length; i++) {
        nums[i] += nums[i - 1]; // In-place prefix sum
    }

    int[] ans = new int[queries.length];
    for (int i = 0; i < queries.length; i++) {
        ans[i] = upperBound(nums, queries[i]);
    }
    return ans;
}

// Directly returns the count of elements <= target
private int upperBound(int[] arr, int target) {
    int low = 0, high = arr.length - 1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (arr[mid] <= target) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }
    return low; // low is identically equal to high + 1
}
```

---

### Approach 3: Using Java Built-In `Arrays.binarySearch` ($O(n \log n + m \log n)$)

Java's `Arrays.binarySearch` returns:
* `index >= 0`: Exact match found. The count is `index + 1`.
* `index < 0`: Not found. Returns `-(insertion_point) - 1`.
* In both cases, the count of elements $\le target$ is:
  ```java
  int idx = Arrays.binarySearch(nums, queries[i]);
  ans[i] = idx >= 0 ? idx + 1 : -idx - 1;
  ```

---

### Approach 4: Offline Two-Pointer Scan ($O(n \log n + m \log m)$ Time, $O(m)$ Space)

If queries are sorted offline by value, we can use a two-pointer sliding window without binary searching:

```java
public int[] answerQueriesOffline(int[] nums, int[] queries) {
    Arrays.sort(nums);
    int m = queries.length;
    Integer[] queryIndices = new Integer[m];
    for (int i = 0; i < m; i++) queryIndices[i] = i;

    // Sort query indices by query values ascending
    Arrays.sort(queryIndices, (a, b) -> Integer.compare(queries[a], queries[b]));

    int[] ans = new int[m];
    int sum = 0, count = 0;

    for (int qIdx : queryIndices) {
        int q = queries[qIdx];
        // Greedily expand count as long as sum + nums[count] <= q
        while (count < nums.length && sum + nums[count] <= q) {
            sum += nums[count];
            count++;
        }
        ans[qIdx] = count;
    }

    return ans;
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: BS + Prefix** | $O(n \log n + m \log n)$ | $O(n)$ | Clean, modular, intuitive LAST TRUE pattern | Extra array allocation | Standard interview practice |
| **2. In-Place BS** | $O(n \log n + m \log n)$ | $O(1)$ auxiliary | Zero extra space, `low` directly gives size | Overwrites input `nums` | **Most optimal interview code** |
| **3. `Arrays.binarySearch`** | $O(n \log n + m \log n)$ | $O(1)$ auxiliary | 3 lines of code using Java standard library | Requires knowing `-(ins) - 1` formula | Quick CP / LeetCode implementation |
| **4. Offline Two Pointers** | $O(n \log n + m \log m)$ | $O(m)$ | Linear scan after sorting, no BS | Higher overhead for sorting queries | When $m \gg n$ or queries are pre-sorted |

---

# 7. Interview Follow-Up Questions

### Q1: What if elements in `nums` could be negative or zero?
* **Answer:** If elements can be negative, the greedy strategy of sorting breaks down! A negative number *reduces* the sum, allowing you to pick even more elements. The problem transforms into the NP-complete **0/1 Knapsack Problem / Dynamic Programming**.

### Q2: What if $n = 10^5$ and $m = 10^5$?
* Sorting `nums` takes $O(n \log n) \approx 1.7 \times 10^6$ ops.
* Each of the $m$ queries takes $\log_2(n) \approx 17$ ops $\implies 1.7 \times 10^6$ ops.
* Total operations $\approx 3.4 \times 10^6$, which easily executes in $\approx 20$ ms. Binary Search scales exceptionally well!
