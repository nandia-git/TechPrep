# The K Weakest Rows in a Matrix (LeetCode 1337) — Binary Search + Multi-Key Sorting & Streams

> **Pattern:** `Pattern 07: 2D Matrix Row Boundary Search`  
> **Curriculum Phase:** `Phase 7: Associated Practice`  
> **LeetCode #:** `LC 1337`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `Each row [0, n - 1] (Indices)` |
| **2. Monotonic Predicate** | `mat[r][mid] == 0 (First civilian / First True)` |
| **3. Target Type** | **First True (First 0 in binary row)** |
| **4. Boundary Invariant** | Binary search gives the soldier count per row in O(log n); combine with a Min-Heap / PriorityQueue to extract top k rows in O(m log k). |
| **5. Edge Cases & Hazards** | Row with all 1s, row with all 0s, tie-breaking by smallest row index. |

---

## ChatGPT Pattern Mastery Insight

> Demonstrates multi-dimensional binary search: using 1D binary search as a feature extractor to feed into higher-level data structures.

---


## 1. Problem Statement

You are given an $m \times n$ binary matrix `mat` of `1`'s (representing soldiers) and `0`'s (representing civilians). The `1`'s are positioned to the left of the `0`'s in each row.

A row $i$ is **weaker** than a row $j$ if one of the following is true:
1. The number of soldiers in row $i$ is less than the number of soldiers in row $j$.
2. Both rows have the same number of soldiers and $i < j$ (smaller row index breaks ties).

Return the indices of the $k$ **weakest** rows in the matrix ordered from **weakest to strongest**.

---

### Examples

#### Example 1
```text
Input: mat = 
[[1,1,0,0,0],
 [1,1,1,1,0],
 [1,0,0,0,0],
 [1,1,0,0,0],
 [1,1,1,1,1]], 
k = 3

Output: [2, 0, 3]

Explanation: 
- Row 0: 2 soldiers
- Row 1: 4 soldiers
- Row 2: 1 soldier
- Row 3: 2 soldiers
- Row 4: 5 soldiers

Soldier counts: 
Row 2: 1
Row 0: 2 (tied with Row 3, but 0 < 3)
Row 3: 2
Row 1: 4
Row 4: 5

The rows ordered from weakest to strongest are [2, 0, 3, 1, 4].
The 3 weakest rows are [2, 0, 3].
```

#### Example 2
```text
Input: mat = 
[[1,0,0,0],
 [1,1,1,1],
 [1,0,0,0],
 [1,0,0,0]], 
k = 2

Output: [0, 2]

Explanation: 
- Row 0: 1 soldier
- Row 1: 4 soldiers
- Row 2: 1 soldier
- Row 3: 1 soldier

Rows 0, 2, 3 all have 1 soldier. Breaking ties by row index gives [0, 2, 3, 1].
The 2 weakest rows are [0, 2].
```

---

### Constraints
* $m == \text{mat.length}$
* $n == \text{mat}[i]\text{.length}$
* $2 \le n, m \le 100$
* $1 \le k \le m$
* $\text{mat}[i][j]$ is either `0` or `1`.
* All `1`'s appear before `0`'s in every row.

---

# 2. Core Mental Model

This problem consists of two independent sub-problems:
1. **Count Soldiers in Each Row:** Leverage the fact that each row is sorted (`1`s before `0`s).
2. **Select the Top $k$ Weakest Rows:** Sort or maintain a Heap based on a compound key: `(soldierCount, rowIndex)`.

---

### Part A: Binary Search for Soldier Count

Since each row is non-increasing (all `1`s followed by all `0`s), we can find the soldier count in $O(\log n)$ instead of $O(n)$.

```text
Row:        [1,    1,    1,    0,    0]
Index:       0     1     2     3     4
Predicate:   T     T     T     F     F
                         ▲     ▲
                 Last Soldier  First Civilian
                 (high = 2)    (low = 3)
```

There are two equally valid mental models for this binary search:

#### 1. LAST TRUE Pattern (`nums[mid] == 1`):
* Search range: `low = 0`, `high = n - 1`.
* If `nums[mid] == 1`: this is a soldier; answer could be `mid` or further right $\implies low = mid + 1$.
* If `nums[mid] == 0`: civilian; answer must be to the left $\implies high = mid - 1$.
* At loop termination, `high` is the index of the last soldier.
  * If row is `[1, 1, 1, 0, 0]`: `high = 2` $\implies$ soldier count is `high + 1 = 3`.
  * If row is `[0, 0, 0]`: `high = -1` $\implies$ soldier count is `high + 1 = 0`.

#### 2. FIRST FALSE Pattern (`nums[mid] == 0` / First Civilian):
* Search range: `low = 0`, `high = n - 1`.
* If `nums[mid] == 1`: look right $\implies low = mid + 1$.
* If `nums[mid] == 0`: look left $\implies high = mid - 1$.
* At termination, `low` points to the index of the first `0`. **The index of the first `0` is identically the total count of `1`s!**
  * `[1, 1, 1, 0, 0]` $\implies low = 3$ (count = 3).
  * `[0, 0, 0]` $\implies low = 0$ (count = 0).
  * `[1, 1, 1]` $\implies low = 3$ (count = 3).

---

### Part B: Multi-Key Ordering Rule
When ordering two rows $A$ and $B$:
$$\text{Order}(A, B) = \begin{cases} A.\text{soldiers} - B.\text{soldiers}, & \text{if } A.\text{soldiers} \ne B.\text{soldiers} \\ A.\text{rowIndex} - B.\text{rowIndex}, & \text{otherwise} \end{cases}$$

---

# 3. Deep Dive into Java Streams (Comprehensive Guide)

Java Streams process collections of data functionally in a declarative pipeline.

### The Pipeline Structure
Every stream pipeline has three stages:
$$\text{Source} \longrightarrow \text{Intermediate Operations (Lazy)} \longrightarrow \text{Terminal Operation (Eager)}$$

```
ArrayList<Pair>
      │
      ▼  .stream()                [Creates Stream<Pair>]
Stream<Pair>
      │
      ▼  .sorted(...)             [Intermediate: Sorts Stream by (col, row)]
Stream<Pair> (Sorted)
      │
      ▼  .limit(k)                [Intermediate: Keeps first k elements]
Stream<Pair> (k elements)
      │
      ▼  .mapToInt(r -> r.row)    [Intermediate: Unboxes Pair -> primitive int]
IntStream (k primitives)
      │
      ▼  .toArray()               [Terminal: Materializes into int[]]
int[] result
```

---

### Detailed Line-by-Line Breakdown of the Stream Code

```java
return list.stream()
           .sorted((a, b) -> a.col != b.col
                               ? Integer.compare(a.col, b.col)
                               : Integer.compare(a.row, b.row))
           .limit(k)
           .mapToInt(r -> r.row)
           .toArray();
```

#### Step 1: `list.stream()`
* **What it does:** Converts `ArrayList<Pair>` into a sequential `Stream<Pair>`.
* **Note:** Streams do not alter the underlying collection; they produce a view/flow of elements.

#### Step 2: `.sorted((a, b) -> ...)`
* **What it does:** An **intermediate stateful operation** that sorts the stream elements according to the provided `Comparator`.
* **The Comparator Contract:**
  * If return value `< 0`: `a` comes **before** `b`.
  * If return value `> 0`: `a` comes **after** `b`.
  * If return value `== 0`: `a` and `b` are equivalent.
* **Why use `Integer.compare(x, y)` instead of `x - y`?**
  * `x - y` can cause **integer overflow** when subtracting large numbers or negative numbers (e.g. `Integer.MIN_VALUE`).
  * `Integer.compare(x, y)` performs a safe relational check (`x < y ? -1 : (x == y ? 0 : 1)`).
* **Tie-Breaking Logic:**
  ```java
  a.col != b.col ? Integer.compare(a.col, b.col) : Integer.compare(a.row, b.row)
  ```
  * `a.col` = soldiers of row $a$.
  * `b.col` = soldiers of row $b$.
  * If soldier counts differ $\implies$ sort by soldiers ascending (`a.col < b.col`).
  * If soldier counts are equal $\implies$ sort by row index ascending (`a.row < b.row`).

#### Step 3: `.limit(k)`
* **What it does:** A **short-circuiting intermediate operation**. It truncates the stream so that it emits no more than `k` elements downstream.
* If the stream has fewer than `k` elements, it emits all of them.

#### Step 4: `.mapToInt(r -> r.row)`
* **Why this is essential:** 
  * `list.stream()` is a `Stream<Pair>` (a stream of reference objects).
  * If you called `.map(r -> r.row)`, you would get `Stream<Integer>` (boxed objects).
  * Calling `.toArray()` on `Stream<Integer>` produces `Integer[]` or `Object[]`, **not** primitive `int[]`.
  * `.mapToInt(...)` transforms the object stream into an **`IntStream`** (specialized stream of primitive `int` values).
  * This avoids autoboxing/unboxing overhead and allows direct extraction into `int[]`.

#### Step 5: `.toArray()`
* **What it does:** The **terminal operation**. Streams are lazy—no computation occurs until a terminal operation is called.
* On an `IntStream`, `.toArray()` collects all primitives directly into a newly allocated `int[]`.

---

### Stream Alternatives & Cleaner Idioms

#### Idiom A: Using `Comparator.comparingInt`
Instead of manual ternary lambda logic, Java's `Comparator` utility methods are self-documenting:
```java
return list.stream()
           .sorted(Comparator.comparingInt((Pair p) -> p.col)
                             .thenComparingInt(p -> p.row))
           .limit(k)
           .mapToInt(p -> p.row)
           .toArray();
```

#### Idiom B: Classical Loop vs. Streams (When to use which?)
| Aspect | Java Stream Pipeline | Traditional Loop / Array |
| :--- | :--- | :--- |
| **Readability** | Declarative, compact, expressive | Procedural, verbose |
| **Memory Overhead** | Creates stream wrappers & lambda instances | Zero object allocation |
| **Speed (LeetCode)** | ~10–15 ms (JVM class loading & boxing) | 1–2 ms (direct CPU cache access) |
| **Interview Value** | Demonstrates modern Java 8+ features | Demonstrates algorithmic mechanical mastery |

---

### Implementing the Comparison and Selection with Traditional Loops (No Streams)

If you do not want to use Java Streams, here is how the exact same logic is achieved using traditional imperative loops:

#### Level 1: `Collections.sort` + Traditional Extraction Loop
Instead of chaining `.limit(k).mapToInt(r -> r.row).toArray()`, sort the list and extract the first $k$ elements using a standard `for` loop:

```java
// 1. Sort using standard comparator
Collections.sort(list, (a, b) -> {
    if (a.col != b.col) {
        return Integer.compare(a.col, b.col); // primary key: soldier count
    }
    return Integer.compare(a.row, b.row);     // secondary key: row index
});

// 2. Traditional loop to extract first k rows (replaces .limit(k).mapToInt(...).toArray())
int[] result = new int[k];
for (int i = 0; i < k; i++) {
    result[i] = list.get(i).row;
}
return result;
```

#### Level 2: Pre-Java 8 Anonymous Class (No Lambdas)
Before lambdas `(a, b) -> ...` were introduced in Java 8, comparators were written as anonymous inner classes:

```java
Collections.sort(list, new Comparator<Pair>() {
    @Override
    public int compare(Pair a, Pair b) {
        // Compare soldiers first
        if (a.col != b.col) {
            return a.col < b.col ? -1 : 1;
        }
        // Tie-breaker: smaller row index wins
        return a.row < b.row ? -1 : 1;
    }
});
```

#### Level 3: Pure Traditional Nested Loops (No `sort()` Library — Partial Selection Sort)
If an interviewer says: *"Do not use `Arrays.sort()`, `Collections.sort()`, or `PriorityQueue`. Find the $k$ weakest rows using only traditional loops"*:

We do **not** need to sort all $m$ elements ($O(m \log m)$)!  
We can use a **Partial Selection Sort**: run the outer loop only $k$ times. Each pass finds the minimum (weakest) element in the remaining unsorted subarray and swaps it to the front.

* **Time Complexity:** $O(k \cdot m)$ — when $k \ll m$, this is faster than $O(m \log m)$!
* **Space Complexity:** $O(1)$ auxiliary space.

```java
// Helper method for comparison
private static boolean isWeaker(Pair a, Pair b) {
    if (a.col != b.col) {
        return a.col < b.col; // fewer soldiers is weaker
    }
    return a.row < b.row;     // smaller row index breaks ties
}

public static int[] kWeakestRowsPartialSelectionSort(ArrayList<Pair> list, int k) {
    int[] result = new int[k];

    // Outer loop runs ONLY k times to find the top k weakest
    for (int i = 0; i < k; i++) {
        int minIdx = i;

        // Inner loop searches for the weakest element in the remaining unsorted subarray
        for (int j = i + 1; j < list.size(); j++) {
            if (isWeaker(list.get(j), list.get(minIdx))) {
                minIdx = j;
            }
        }

        // Swap the weakest found into position i
        Pair temp = list.get(i);
        list.set(i, list.get(minIdx));
        list.set(minIdx, temp);

        // Record the row index
        result[i] = list.get(i).row;
    }

    return result;
}
```

```text
Visualizing Partial Selection Sort for k = 2 on rows: [Row 0 (2 sol), Row 1 (4 sol), Row 2 (1 sol), Row 3 (2 sol)]

Pass i = 0:
  Compare all against minIdx = 0.
  Row 2 has 1 soldier < 2 soldiers -> minIdx = 2.
  Swap Row 0 with Row 2:
  Array: [Row 2 (1 sol) | Row 1 (4 sol), Row 0 (2 sol), Row 3 (2 sol)]
  result[0] = 2

Pass i = 1:
  Compare remaining indices {1, 2, 3}.
  Row 0 and Row 3 both have 2 soldiers. Row 0 has smaller index (0 < 3) -> minIdx = 2 (Row 0).
  Swap Row 1 with Row 0:
  Array: [Row 2 (1 sol), Row 0 (2 sol) | Row 1 (4 sol), Row 3 (2 sol)]
  result[1] = 0

Loop terminates after k = 2 passes!
Result: [2, 0] (Total comparisons: (m - 1) + (m - 2) = O(k * m))
```

---

# 4. Deep Walkthrough of User's Solution

```java
class Solution {
    class Pair {
        int row; // holds row index i
        int col; // holds last soldier index (getLastSol)
        public Pair(int r, int c) {
            this.row = r;
            this.col = c;
        }
    }

    public int[] kWeakestRows(int[][] mat, int k) {
        ArrayList<Pair> list = new ArrayList<>();

        for (int i = 0; i < mat.length; i++) {
            int idx = getLastSol(i, mat[i]);
            list.add(new Pair(i, idx));
        }

        return list.stream()
                    .sorted((a, b) -> a.col != b.col
                                        ? Integer.compare(a.col, b.col)
                                        : Integer.compare(a.row, b.row))
                    .limit(k)
                    .mapToInt(r -> r.row)
                    .toArray();
    }

    public int getLastSol(int index, int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == 0) high = mid - 1;
            else low = mid + 1;
        }

        return high; // -1 if no soldiers, otherwise index of last 1
    }
}
```

### Execution Mechanics:
1. **Loop over rows:** For each row $i$, binary search locates `high`.
   * For `[1, 1, 0]`, `high = 1` (2 soldiers).
   * For `[0, 0, 0]`, `high = -1` (0 soldiers).
   * Notice that $-1 < 0 < 1 < 2$, so sorting by `high` produces the identical relative ordering as sorting by actual count!
2. **Comparator correctness:**
   * Primary sort on `a.col` (soldier indicator).
   * Secondary sort on `a.row` (original row index).
3. **Extraction:**
   * `.limit(k)` takes the first $k$.
   * `.mapToInt(r -> r.row)` maps each `Pair` back to its original row index `i`.
   * `.toArray()` returns `int[]`.

---

# 5. Subtle Pitfalls & Edge Cases

1. **Row with Zero Soldiers (`[0, 0, 0]`):**
   * Binary search never hits `else low = mid + 1`.
   * `high` ends at `-1`.
   * Storing `-1` as `col` works fine with `Integer.compare`, but returning `low` directly gives `0` (cleaner and avoids negative values).
2. **Row with All Soldiers (`[1, 1, 1]`):**
   * Binary search never hits `high = mid - 1`.
   * `low` ends at `3` (`nums.length`), `high` ends at `2`.
3. **Ties in Soldier Counts:**
   * If rows 0, 2, and 3 all have 1 soldier, secondary tie-breaker ensures order `0 -> 2 -> 3`.
4. **$k == m$:**
   * Returns all row indices sorted from weakest to strongest.
5. **$k == 1$:**
   * Returns a single-element array containing the absolute weakest row.

---

# 6. All Alternative & Optimal Solutions

### Approach 1: User's Binary Search + Stream Sort
* **Time Complexity:** $O(m \log n + m \log m)$
* **Space Complexity:** $O(m)$
* Clean and concise, standard streaming solution.

---

### Approach 2: Binary Search + Max-Heap of Size $k$ ($O(m \log n + m \log k)$ — Optimal for $k \ll m$)

When $m$ is large (e.g. $10^6$) and $k$ is small (e.g. $k = 5$), sorting all $m$ elements ($O(m \log m)$) is wasteful.
A **Max-Heap of size $k$** keeps the $k$ weakest rows seen so far. The top of the heap is the *strongest* among the $k$ weakest. Whenever the heap exceeds $k$, we evict the strongest.

```java
public int[] kWeakestRowsMaxHeap(int[][] mat, int k) {
    int m = mat.length;
    // Max-Heap: strongest element at the top
    PriorityQueue<int[]> maxHeap = new PriorityQueue<>((a, b) -> {
        if (a[0] != b[0]) return Integer.compare(b[0], a[0]); // higher soldiers first
        return Integer.compare(b[1], a[1]);                  // higher index first
    });

    for (int i = 0; i < m; i++) {
        int soldiers = countSoldiers(mat[i]);
        maxHeap.offer(new int[]{soldiers, i});
        if (maxHeap.size() > k) {
            maxHeap.poll(); // evict the strongest
        }
    }

    int[] result = new int[k];
    // Polling from max-heap yields strongest to weakest, so fill array backwards
    for (int i = k - 1; i >= 0; i--) {
        result[i] = maxHeap.poll()[1];
    }
    return result;
}
```

---

### Approach 3: Bit/Integer Packing ($O(m \log n + m \log m)$ — Ultra-Fast 1ms)

Since $m \le 100$, row index $i < 1000$.
We can encode `(soldiers, rowIndex)` into a single integer:
$$\text{encoded} = \text{soldiers} \times 1000 + i$$
Because `soldiers` is multiplied by $1000$, standard integer comparison automatically sorts by `soldiers` first, and uses `i` as the natural tie-breaker!
To retrieve the row index:
$$i = \text{encoded} \pmod{1000}$$

```java
public int[] kWeakestRowsEncoded(int[][] mat, int k) {
    int m = mat.length;
    int[] encoded = new int[m];

    for (int i = 0; i < m; i++) {
        int soldiers = countSoldiers(mat[i]);
        encoded[i] = soldiers * 1000 + i;
    }

    Arrays.sort(encoded);

    int[] result = new int[k];
    for (int i = 0; i < k; i++) {
        result[i] = encoded[i] % 1000;
    }
    return result;
}
```

---

### Approach 4: Vertical Scan (No Sorting, $O(m \times n)$)

Traverse column by column from $c = 0$ to $n - 1$.
The first time we see `mat[r][c] == 0` and row $r$ hasn't been added, row $r$ has exactly $c$ soldiers.
Because we scan rows $0$ through $m - 1$ within each column, ties are automatically ordered by row index!

```java
public int[] kWeakestRowsVerticalScan(int[][] mat, int k) {
    int m = mat.length, n = mat[0].length;
    int[] result = new int[k];
    boolean[] visited = new boolean[m];
    int count = 0;

    // Scan column by column
    for (int c = 0; c < n && count < k; c++) {
        for (int r = 0; r < m && count < k; r++) {
            if (!visited[r] && mat[r][c] == 0) {
                result[count++] = r;
                visited[r] = true;
            }
        }
    }

    // Add rows that have only 1s
    for (int r = 0; r < m && count < k; r++) {
        if (!visited[r]) {
            result[count++] = r;
            visited[r] = true;
        }
    }

    return result;
}
```

---

# 7. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | When to use in Interviews |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: BS + Stream** | $O(m \log n + m \log m)$ | $O(m)$ | Clean, modern Java functional style | Higher constant factor / stream overhead | When asked to demonstrate modern Java 8 idioms |
| **2. BS + Max-Heap** | $O(m \log n + m \log k)$ | $O(k)$ | **Optimal when $k \ll m$**; avoids full sort | Slightly more verbose | **Best standard interview answer** |
| **3. BS + Value Encoding** | $O(m \log n + m \log m)$ | $O(m)$ | Fastest runtime (0–1ms), primitive arrays | Relies on constraint bounds ($m \le 100$) | Great trick to impress interviewer with bit/math packing |
| **4. Vertical Scan** | $O(m \times n)$ | $O(m)$ | No sorting, simple logic | $O(m \times n)$ can be slower than $O(m \log n)$ when $n$ is large | When matrix is small or rows cannot be binary searched |

---

# 8. Interview Follow-Up Questions

### Q1: What if $m = 10^7$ (10 million rows) and $k = 10$?
* **Answer:** Sorting all $m$ elements requires $O(m \log m)$ time and $\approx 10^7 \times 8$ bytes $\approx 80$ MB of memory.
* Using a **Max-Heap of size $k = 10$**, we only store 10 elements in memory. Processing takes $O(m \log n + m \log 10) \approx O(m \log n)$ time.

### Q2: What if the matrix is too large to fit in RAM and is streamed row-by-row from disk?
* **Answer:** Maintain a streaming Max-Heap of size $k$. Read one row from disk, binary search its soldier count in $O(\log n)$, push to heap, and prune to size $k$. Memory footprint remains strictly $O(k)$.

### Q3: What if the rows are NOT sorted?
* **Answer:** If `1`s and `0`s are scattered arbitrarily, binary search is impossible. You must sum or count `1`s in $O(n)$ per row (or using `Integer.bitCount` if bit-packed), giving $O(m \times n)$ total time.
