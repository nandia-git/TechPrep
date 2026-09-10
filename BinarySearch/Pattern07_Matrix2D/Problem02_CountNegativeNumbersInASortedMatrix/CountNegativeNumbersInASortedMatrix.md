# Count Negative Numbers in a Sorted Matrix (LeetCode 1351) — Binary Search & Staircase Search

> **Pattern:** `Pattern 07: 2D Matrix Boundary Search & Staircase Elimination`  
> **Curriculum Phase:** `Phase 7: Associated Practice`  
> **LeetCode #:** `LC 1351`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `Matrix rows / columns` |
| **2. Monotonic Predicate** | `grid[r][c] < 0 (First negative in non-increasing matrix)` |
| **3. Target Type** | **First True per row vs 2D Saddleback Staircase** |
| **4. Boundary Invariant** | Binary search finds the first negative index c in row r, contributing (n - c) negatives; or optimal Staircase traverses in O(m + n). |
| **5. Edge Cases & Hazards** | Matrix with all negative numbers, all positive numbers, 1x1 matrix. |

---

## ChatGPT Pattern Mastery Insight

> Classic interview comparison between independent 1D binary searches per row O(m log n) versus the globally optimal 2D Staircase Walk O(m + n).

---


## 1. Problem Statement

Given an $m \times n$ matrix `grid` which is sorted in **non-increasing order** both row-wise and column-wise, return the number of **negative numbers** in `grid`.

---

### Examples

#### Example 1
```text
Input: grid = [
  [ 4,  3,  2, -1],
  [ 3,  2,  1, -1],
  [ 1,  1, -1, -2],
  [-1, -1, -2, -3]
]
Output: 8
Explanation: There are 8 negative numbers in the matrix:
Row 0: -1               (1 negative)
Row 1: -1               (1 negative)
Row 2: -1, -2           (2 negatives)
Row 3: -1, -1, -2, -3   (4 negatives)
Total = 1 + 1 + 2 + 4 = 8.
```

#### Example 2
```text
Input: grid = [
  [3, 2],
  [1, 0]
]
Output: 0
Explanation: No negative numbers exist in the matrix.
```

#### Example 3
```text
Input: grid = [
  [ 1, -1],
  [-1, -1]
]
Output: 3
```

---

### Constraints
* $m == \text{grid.length}$
* $n == \text{grid}[i]\text{.length}$
* $1 \le m, n \le 100$
* $-100 \le \text{grid}[i][j] \le 100$

**Follow up:** Could you find an $O(n + m)$ solution?

---

# 2. Core Mental Model

The matrix has dual monotonicity:
1. Every row is sorted in **descending (non-increasing)** order from left to right.
2. Every column is sorted in **descending (non-increasing)** order from top to bottom.

```text
Row Traversal:       4  >=  3  >=  2  >= -1   (Non-increasing)
Column Traversal:    4
                    >=
                     3
                    >=
                     1
                    >=
                    -1   (Non-increasing)
```

Because of this structure, in any given row, all non-negative numbers ($\ge 0$) appear before any negative numbers ($< 0$):

```text
Index:        0     1     2     3
Values:     [ 4,    3,    2,   -1 ]
Category:    >=0   >=0   >=0   < 0
Predicate:    F     F     F     T    (First Negative Index = 3)
```

---

### Pattern A: Row-by-Row Binary Search ($O(m \log n)$)

For each row of length $n$, we can find either:
1. **The index of the last non-negative number** (LAST TRUE for $x \ge 0$, or LAST FALSE for $x < 0$):
   * If the last non-negative element is at index `high`, there are `high + 1` non-negative numbers.
   * Total negative numbers in that row = $n - (\text{high} + 1)$.
2. **The index of the first negative number** (FIRST TRUE for $x < 0$):
   * If the first negative number is at index `firstNeg`, then all remaining elements from `firstNeg` to $n - 1$ are negative.
   * Total negative numbers in that row = $n - \text{firstNeg}$.

---

### Pattern B: Staircase Search / Saddleback Search ($O(m + n)$) — Globally Optimal

We can take advantage of **both row and column sorting simultaneously**!

Imagine starting at the **bottom-left corner** $(r = m - 1, c = 0)$ or the **top-right corner** $(r = 0, c = n - 1)$:

```text
Starting at Bottom-Left: r = m - 1 (row 3), c = 0 (col 0)

[  4,   3,   2,  -1 ]
[  3,   2,   1,  -1 ]
[  1,   1,  -1,  -2 ]
[ -1,  -1,  -2,  -3 ] ◄── Start here (grid[3][0] = -1)
```

#### The Staircase Invariant (Bottom-Left: $r = m - 1, c = 0$):
* If `grid[r][c] < 0`:
  * Since the column is sorted descending from top to bottom, every element below `r` in this column would be even more negative.
  * But more importantly, since the row is sorted descending from left to right, **every element to the right of $c$ in this row (`grid[r][c ... n-1]`) must also be negative**!
  * Number of negatives in this row from index $c$ to $n - 1$ is:
    $$\text{count} += (n - c)$$
  * Having counted all negatives in row $r$, move **up** to the previous row:
    $$r = r - 1$$
* If `grid[r][c] >= 0`:
  * `grid[r][c]` is non-negative, and since all elements above it in this column are $\ge \text{grid}[r][c] \ge 0$, no element at or above $(r, c)$ in this column can be negative.
  * Move **right** to look for where negatives begin:
    $$c = c + 1$$

Each step either moves $r$ up (decrements by 1) or moves $c$ right (increments by 1).  
Total steps cannot exceed $m + n$, giving a strictly **$O(m + n)$ runtime** with **$O(1)$ space**!

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int countNegatives(int[][] grid) {
        int ans = 0;
        int n = grid[0].length;
        for (int[] arr : grid) {
            ans += n - positives(arr);
        }
        return ans;
    }

    public int positives(int[] arr) {
        int low = 0;
        int high = arr.length - 1;

        // last F (where condition is arr[mid] < 0)
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] < 0) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return high + 1;
    }
}
```

### Execution Mechanics & Invariants:
1. **Loop over each row:** Processes each row independently.
2. **`positives(arr)`:** Finds the total number of non-negative elements ($\ge 0$).
   * Invariant: `arr[0 ... high]` are candidate non-negative numbers.
   * If `arr[mid] < 0`: `mid` is negative, so everything to its right is also negative. The last non-negative must be to the left $\implies high = mid - 1$.
   * If `arr[mid] >= 0`: `mid` is non-negative, so the last non-negative could be `mid` or further right $\implies low = mid + 1$.
   * Upon loop termination (`low > high`):
     * `high` points to the **last non-negative number** in the array.
     * `high + 1` is the exact count of non-negative numbers.
     * *(Notice also that `low == high + 1`, so returning `low` is identical!)*
3. **Calculation:** $n - \text{positives}(arr)$ yields the count of negative numbers in the row.

---

# 4. Subtle Pitfalls & Edge Cases

1. **Handling Zeros (`0`):**
   * The problem asks for **strictly negative** numbers ($< 0$).
   * `0` is non-negative and must **not** be counted as negative.
   * User's check `if (arr[mid] < 0)` places `0` in the `else` branch (treated as non-negative), which is 100% correct.
2. **All Negative Numbers in a Row (`[-1, -2, -3]`):**
   * First check: `arr[mid] < 0` is true $\implies high = mid - 1$.
   * Loop ends with $low = 0, high = -1$.
   * `positives` returns $high + 1 = -1 + 1 = 0$.
   * Negatives = $3 - 0 = 3$. Correct!
3. **All Non-Negative Numbers in a Row (`[4, 3, 0]`):**
   * `arr[mid] < 0` is never true $\implies low = mid + 1$.
   * Loop ends with $low = 3, high = 2$.
   * `positives` returns $high + 1 = 2 + 1 = 3$.
   * Negatives = $3 - 3 = 0$. Correct!
4. **$1 \times 1$ Matrix:**
   * `[[0]]` $\implies 0$
   * `[[-5]]` $\implies 1$
5. **Non-Square Matrices ($m \ll n$ or $m \gg n$):**
   * Staircase search handles arbitrary rectangular matrices without modification.

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Row-by-Row Binary Search ($O(m \log n)$ Time, $O(1)$ Space)
* Binary search each of the $m$ rows independently.
* Time: $m \times O(\log n) = O(m \log n)$.
* Space: $O(1)$.

---

### Approach 2: Staircase Search from Bottom-Left ($O(m + n)$ Time, $O(1)$ Space) — **Globally Optimal**

Start at the bottom-left corner $(m - 1, 0)$. If the current element is negative, every element to its right in the current row is also negative!

```java
public int countNegativesStaircase(int[][] grid) {
    int m = grid.length;
    int n = grid[0].length;
    int count = 0;

    int r = m - 1; // start at bottom row
    int c = 0;     // start at leftmost column

    while (r >= 0 && c < n) {
        if (grid[r][c] < 0) {
            // All elements from column c to n-1 in row r are negative
            count += (n - c);
            r--; // move up to previous row
        } else {
            c++; // non-negative, move right
        }
    }

    return count;
}
```

```text
Visualizing Staircase Search on 4x4 Grid:
  [  4,   3,   2,  -1 ]
  [  3,   2,   1,  -1 ]
  [  1,   1,  -1,  -2 ]
  [ -1,  -1,  -2,  -3 ]

1. (r=3, c=0): grid[3][0] = -1 < 0 -> count += (4 - 0) = 4, r = 2
2. (r=2, c=0): grid[2][0] =  1 >= 0 -> c = 1
3. (r=2, c=1): grid[2][1] =  1 >= 0 -> c = 2
4. (r=2, c=2): grid[2][2] = -1 < 0 -> count += (4 - 2) = 2, r = 1  (total = 6)
5. (r=1, c=2): grid[1][2] =  1 >= 0 -> c = 3
6. (r=1, c=3): grid[1][3] = -1 < 0 -> count += (4 - 3) = 1, r = 0  (total = 7)
7. (r=0, c=3): grid[0][3] = -1 < 0 -> count += (4 - 3) = 1, r = -1 (total = 8)
Loop terminates: Total = 8 negatives in only 7 comparisons!
```

---

### Approach 3: Binary Search with Narrowing Bounds ($O(m \log n)$)

In the row-by-row binary search, notice that the index of the first negative in row $r + 1$ can **never be greater** than the index of the first negative in row $r$ (because columns are also sorted descending).  
We can set `high = prevFirstNeg` for each subsequent row to prune the search space!

```java
public int countNegativesPrunedBS(int[][] grid) {
    int m = grid.length, n = grid[0].length;
    int count = 0;
    int high = n - 1; // upper bound narrows across rows

    for (int[] row : grid) {
        int low = 0;
        int firstNeg = n;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (row[mid] < 0) {
                firstNeg = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        count += (n - firstNeg);
        high = Math.min(firstNeg, n - 1); // next row's negative must start at or before index firstNeg
    }

    return count;
}
```

---

### Approach 4: Brute Force Traversal ($O(m \times n)$ Time, $O(1)$ Space)

Scan every cell in the matrix. Useful for verification and when the matrix is tiny.

```java
public int countNegativesBruteForce(int[][] grid) {
    int count = 0;
    for (int[] row : grid) {
        for (int val : row) {
            if (val < 0) count++;
        }
    }
    return count;
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: BS per Row** | $O(m \log n)$ | $O(1)$ | Simple, intuitive, leverages binary search | Ignores vertical column sorting | Good initial implementation |
| **2. Staircase Search** | $O(m + n)$ | $O(1)$ | **Globally optimal**, single-pass, leverages both dimensions | Requires knowing the staircase trick | **Target interview solution (Follow-up)** |
| **3. Pruned BS** | $O(m \log n)$ | $O(1)$ | Faster than standard BS, bounds narrow naturally | Slightly more complex pointer state | When rows are wide ($n \gg m$) |
| **4. Brute Force** | $O(m \times n)$ | $O(1)$ | Trivial to write | Slowest | Small matrices or sanity checks |

---

# 7. Interview Follow-Up Questions

### Q1: The problem asks: "Could you find an $O(n + m)$ solution?"
* **Answer:** Yes, via the **Staircase Search** starting at bottom-left $(m - 1, 0)$ or top-right $(0, n - 1)$. Because every comparison eliminates an entire row or an entire column, the total number of operations is bounded by $m + n$.

### Q2: What if $n \gg m$ (e.g., $m = 2$ rows, $n = 10^7$ columns)?
* Staircase search takes $O(m + n) \approx 10^7$ operations.
* Binary search per row takes $m \times O(\log n) = 2 \times \log_2(10^7) \approx 2 \times 24 = 48$ operations!
* **Key Interview Insight:** When $n \gg m$, **Binary Search ($O(m \log n)$) is exponentially faster than Staircase Search ($O(m + n)$)**!
* Always analyze the ratio of $m$ to $n$ to pick the truly optimal algorithm.

### Q3: What if $m \gg n$ (e.g., $m = 10^7$ rows, $n = 2$ columns)?
* Binary search column-wise takes $n \times O(\log m) = 2 \times 24 = 48$ operations, outperforming Staircase Search.
