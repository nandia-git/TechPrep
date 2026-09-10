# Problem 09: Find Right Interval (LeetCode 436)

> **Pattern:** `Pattern 02: Boundary Search (First True / Lower Bound on Custom Key)`  
> **Curriculum Phase:** `Phase 2: Boundary Search & Range Queries (Problem 09 in Roadmap)`  
> **LeetCode #:** `LC 436`  
> **Difficulty:** `Medium`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | Sorted array of interval start points paired with their original indices: `low = 0, high = n` (half-open $[0, n)$). |
| **2. Monotonic Predicate** | $\text{start}_{mid} \ge \text{target}$ where $\text{target} = \text{end}_i$ (`F F F [T] T T`). |
| **3. Target Type** | **First True / Lower Bound** (smallest start index $j$ such that $\text{start}_j \ge \text{end}_i$). |
| **4. Boundary Invariant** | If $\text{start}_{mid} < \text{target}$, candidate is invalid $\implies low = mid + 1$. If $\ge \text{target}$, $mid$ is a valid candidate $\implies high = mid$. Contract until $low == high$. |
| **5. Edge Cases & Hazards** | An interval can be its own right interval if $\text{start}_i == \text{end}_i$; no interval qualifies (returns `-1`); sorting intervals destroys initial indices (must store index pairs). |

---

## ChatGPT Pattern Mastery Insight

> **The Power of Index Decoupling in Boundary Search:**  
> When given an array of multi-attribute objects (like intervals $[start, end]$), you rarely sort the objects directly if you need to retain original query positions.
> 
> Instead, you **decouple the search key from the query key**:
> 1. Extract the sorted search space: pairs of `(start, originalIndex)`.
> 2. For each original interval $i$, query its `end_i` against the sorted search space using **First True (`lower_bound`)**.
> 
> This exact decoupling pattern reappears in harder problems like *Russian Doll Envelopes*, *Queue Reconstruction by Height*, and *Job Scheduling*.

---

## 1. Problem Statement

You are given an array of `intervals`, where $\text{intervals}[i] = [\text{start}_i, \text{end}_i]$ and each $\text{start}_i$ is **unique**.

The **right interval** for an interval $i$ is an interval $j$ such that $\text{start}_j \ge \text{end}_i$ and $\text{start}_j$ is **minimized**. Note that $i$ may equal $j$.

Return an array of **right interval indices** for each interval $i$. If no right interval exists for interval $i$, then put `-1` at index $i$.

### Example 1
```text
Input: intervals = [[1, 2]]
Output: [-1]
Explanation: There is only one interval in the collection, so it cannot have a right interval.
```

### Example 2
```text
Input: intervals = [[3, 4], [2, 3], [1, 2]]
Output: [-1, 0, 1]
Explanation:
- For [3, 4], end = 4. No start >= 4 -> -1.
- For [2, 3], end = 3. Smallest start >= 3 is [3, 4] at index 0 -> 0.
- For [1, 2], end = 2. Smallest start >= 2 is [2, 3] at index 1 -> 1.
```

### Example 3
```text
Input: intervals = [[1, 4], [2, 3], [3, 4]]
Output: [-1, 2, -1]
Explanation:
- For [1, 4], end = 4. No start >= 4 -> -1.
- For [2, 3], end = 3. Smallest start >= 3 is [3, 4] at index 2 -> 2.
- For [3, 4], end = 4. No start >= 4 -> -1.
```

### Constraints
* $1 \le \text{intervals.length} \le 2 \times 10^4$
* $\text{intervals}[i].\text{length} == 2$
* $-10^6 \le \text{start}_i \le \text{end}_i \le 10^6$
* The start point of each interval is **unique**.

---

## 2. Core Mental Model

For interval $i$ with $\text{end} = E$, we need:
$$\min_{j} \{ \text{start}_j \mid \text{start}_j \ge E \}$$

Because each interval's $\text{start}$ is unique, if we sort all start times:
```text
Sorted Starts:   [ 1,   2,   3 ]
Original Index:  [ 2,   1,   0 ]
```
For any query $E$, the condition $\text{start} \ge E$ is **monotonically increasing**:
```text
Query E = 2:
Starts:       1     2     3
Condition:    F     T     T
                    ↑
               First True (Start = 2, Original Index = 1)
```

This is the standard **First True (Lower Bound)** template!

---

## 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int[] findRightInterval(int[][] intervals) {
        int[] ans = new int[intervals.length];
        int[][] index = new int[intervals.length][2];
        for (int i = 0; i < intervals.length; i++) {
            index[i][0] = intervals[i][0];
            index[i][1] = i;
        }
        Arrays.sort(index, (a, b) -> Integer.compare(a[0], b[0]));
        for (int i = 0; i < intervals.length; i++) {
            int target = intervals[i][1];
            int low = 0;
            int high = index.length;
            // First value >= target: F F F [T] T
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (index[mid][0] < target) low = mid + 1;
                else high = mid;
            }
            ans[i] = high == index.length ? -1 : index[high][1];
        }
        return ans;
    }
}
```

### Mechanics & Invariants:
1. **Preserving Original Indices:**
   * `index[i][0] = intervals[i][0]` (start time)
   * `index[i][1] = i` (original position)
   * Sorting takes $O(n \log n)$ time and maintains index linkage.
2. **Half-Open Interval $[0, n)$:**
   * `high = index.length`
   * When `low == high`, if no element met the condition, `high` equals `index.length`, mapping directly to `-1`.
   * Otherwise, `index[high][1]` holds the original index of the optimal interval.

---

## 4. All Alternative & Optimal Implementations

### Approach 1: User's Binary Search on 2D Array
* **Time:** $O(n \log n)$ (Sorting: $O(n \log n)$, $n$ binary searches: $n \times O(\log n)$)
* **Space:** $O(n)$ for index array and answer array.
* **Verdict:** Standard, intuitive, and optimal in time.

---

### Approach 2: Java `TreeMap.ceilingEntry()` (Idiomatic Java)

In Java, a `TreeMap` (Red-Black Tree) provides logarithmic boundary lookups that map directly to binary search templates:

```java
public int[] findRightIntervalTreeMap(int[][] intervals) {
    int n = intervals.length;
    TreeMap<Integer, Integer> map = new TreeMap<>();
    for (int i = 0; i < n; i++) {
        map.put(intervals[i][0], i); // start -> originalIndex
    }

    int[] ans = new int[n];
    for (int i = 0; i < n; i++) {
        Map.Entry<Integer, Integer> entry = map.ceilingEntry(intervals[i][1]);
        ans[i] = (entry == null) ? -1 : entry.getValue();
    }
    return ans;
}
```

#### 🧭 The Java `TreeMap` $\iff$ Binary Search Rosetta Stone

| Java Method | Mathematical Meaning | Binary Search Pattern | Boolean Transition | C++ STL Equivalent |
| :--- | :--- | :--- | :--- | :--- |
| **`ceilingKey(k)`** | Smallest element **$\ge k$** | **First True** on $x \ge k$ | `F F F [T] T T` | `std::lower_bound(k)` |
| **`higherKey(k)`** | Smallest element **$> k$** | **First True** on $x > k$ | `F F F [T] T T` | `std::upper_bound(k)` |
| **`floorKey(k)`** | Largest element **$\le k$** | **Last True** on $x \le k$ | `T T T [T] F F` | `std::upper_bound(k) - 1` |
| **`lowerKey(k)`** | Largest element **$< k$** | **Last True** on $x < k$ | `T T T [T] F F` | `std::lower_bound(k) - 1` |

#### Visualizing on Sorted Array `[10, 20, 20, 30, 40]` with $k = 20$:
```text
Array:              10      20      20      30      40
Index:               0       1       2       3       4
──────────────────────────────────────────────────────────
lowerKey(20):       10                              (Last index < 20   -> Last True on x < 20)
floorKey(20):                       20              (Last index <= 20  -> Last True on x <= 20)
ceilingKey(20):             20                      (First index >= 20 -> First True on x >= 20)
higherKey(20):                              30      (First index > 20  -> First True on x > 20)
```

#### When to Use Which in Interviews?
* **Use Array + Custom Binary Search:**
  * When the input array is **static** (given once upfront).
  * Why: Flat arrays have zero memory overhead, no node allocations, and cache-friendly contiguous memory ($O(1)$ space).
* **Use `TreeMap` / `TreeSet`:**
  * When the data is **dynamic** or **streaming** (items are continuously inserted or removed while querying boundaries).
  * Why: Binary search on an array would require $O(n)$ shifting on every insert, whereas `TreeMap` handles both insertions and boundary lookups in **$O(\log n)$** via self-balancing Red-Black trees.

---

### Approach 3: Two Pointers with Dual Sorting ($O(n \log n)$ Time)
Sort both starts and ends independently while keeping track of their original indices:
```java
public int[] findRightIntervalTwoPointers(int[][] intervals) {
    int n = intervals.length;
    int[][] starts = new int[n][2];
    int[][] ends = new int[n][2];

    for (int i = 0; i < n; i++) {
        starts[i][0] = intervals[i][0];
        starts[i][1] = i;
        ends[i][0] = intervals[i][1];
        ends[i][1] = i;
    }

    Arrays.sort(starts, (a, b) -> Integer.compare(a[0], b[0]));
    Arrays.sort(ends, (a, b) -> Integer.compare(a[0], b[0]));

    int[] ans = new int[n];
    int startIdx = 0;

    for (int i = 0; i < n; i++) {
        int endVal = ends[i][0];
        int originalIdx = ends[i][1];

        // Advance start pointer until starts[startIdx] >= endVal
        while (startIdx < n && starts[startIdx][0] < endVal) {
            startIdx++;
        }

        ans[originalIdx] = (startIdx == n) ? -1 : starts[startIdx][1];
    }

    return ans;
}
```
* **Why this works:** Because both arrays are sorted, as `endVal` increases, the required `start` can only move **forward**! The search pointer `startIdx` never resets, leading to an amortized $O(n)$ scan after sorting.

---

### Approach 4: Brute Force Baseline ($O(n^2)$ Time)
```java
public int[] findRightIntervalBruteForce(int[][] intervals) {
    int n = intervals.length;
    int[] ans = new int[n];
    for (int i = 0; i < n; i++) {
        int minStart = Integer.MAX_VALUE;
        int minIdx = -1;
        for (int j = 0; j < n; j++) {
            if (intervals[j][0] >= intervals[i][1] && intervals[j][0] < minStart) {
                minStart = intervals[j][0];
                minIdx = j;
            }
        }
        ans[i] = minIdx;
    }
    return ans;
}
```

---

## 5. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: Binary Search** | $O(n \log n)$ | $O(n)$ | Fast, intuitive, low constant factor | Requires index pairing array | **Top interview standard** |
| **2. Java `TreeMap`** | $O(n \log n)$ | $O(n)$ | 10 lines, clean standard library code | Higher memory overhead | Quick production code |
| **3. Two Pointers** | $O(n \log n)$ | $O(n)$ | Amortized linear scan after sort | Requires sorting two arrays | Follow-up optimization |
| **4. Brute Force** | $O(n^2)$ | $O(1)$ auxiliary | Simple to code | TLE on $n = 2 \times 10^4$ ($4 \times 10^8$ ops) | Only small inputs |

---

## 6. Interview Follow-Up Questions

### Q1: What if start points were NOT unique?
* **Answer:** If multiple intervals shared the same start point, we would need to tie-break by index or handle duplicates. In this problem, LeetCode guarantees unique start points.

### Q2: What if intervals are streamed continuously?
* **Answer:** A static array sort won't work efficiently for dynamic insertions. We would maintain a self-balancing binary search tree (`TreeMap` / Red-Black tree), supporting both $O(\log n)$ insertions and $O(\log n)$ `ceilingEntry()` queries.
