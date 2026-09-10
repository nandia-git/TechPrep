# Special Array With X Elements Greater Than or Equal X (LeetCode 1608) — Binary Search & Counting Sort

> **Pattern:** `Pattern 05: Binary Search on Answer Space`  
> **Curriculum Phase:** `Phase 5: Associated Practice`  
> **LeetCode #:** `LC 1608`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 1, high = nums.length (Numerical answer range [1, n])` |
| **2. Monotonic Predicate** | `count(nums[i] >= mid) == mid` |
| **3. Target Type** | **Answer Space Search** |
| **4. Boundary Invariant** | Binary search candidate answer x; count elements >= mid. If count > mid, x is too small -> low = mid + 1. If count < mid, x is too large -> high = mid - 1. |
| **5. Edge Cases & Hazards** | Array with all zeroes, multiple duplicates, no valid x exists (return -1). |

---

## ChatGPT Pattern Mastery Insight

> A foundational problem for Binary Search on Answer: the array itself is NOT sorted; we search the abstract candidate answer range [1, n].

---


> ### Why is this marked "Easy" on LeetCode when it feels like a Medium?
> * **The Constraints Trap:** $nums.length \le 100$ and $nums[i] \le 1000$.
> * LeetCode often categorizes problems by the **easiest brute-force solution that passes**. Because $n \le 100$, a trivial $O(n^2)$ nested loop checking every integer $x \in [0, n]$ passes in 1ms with 5 lines of code.
> * **However**, designing the **optimal $O(n \log n)$ Binary Search on Indices** (which you solved!) or the **$O(n)$ Suffix Counting Sort** requires subtle boundary reasoning (`mid == 0 || nums[mid-1] < x`) and coordinate transformations between indices and counts. In an actual technical interview, this is treated as a **solid Medium-level question**.

---

## 1. Problem Statement

You are given an array `nums` of non-negative integers. `nums` is considered **special** if there exists a number $x$ such that there are **exactly $x$ numbers** in `nums` that are **greater than or equal to $x$**.

Notice that $x$ **does not** have to be an element in `nums`.

Return $x$ if the array is special, otherwise, return `-1`. It can be proven that if `nums` is special, the value of $x$ is **unique**.

---

### Examples

#### Example 1
```text
Input: nums = [3, 5]
Output: 2
Explanation: There are 2 values (3 and 5) that are greater than or equal to 2.
```

#### Example 2
```text
Input: nums = [0, 0]
Output: -1
Explanation: No numbers fit criteria for x:
- If x = 0: there should be 0 numbers >= 0, but there are 2.
- If x = 1: there should be 1 number >= 1, but there are 0.
- If x = 2: there should be 2 numbers >= 2, but there are 0.
Hence, no such x exists.
```

#### Example 3
```text
Input: nums = [0, 4, 3, 0, 4]
Output: 3
Explanation: There are 3 values (3, 4, 4) that are greater than or equal to 3.
```

#### Example 4
```text
Input: nums = [3, 6, 7, 7, 0]
Output: -1
```

---

### Constraints
* $1 \le \text{nums.length} \le 100$
* $0 \le \text{nums}[i] \le 1000$

---

# 2. Core Mental Model

### Property 1: The Bounded Range of $x$
Since $x$ represents the **count** of elements in `nums` satisfying the condition, $x$ can never be negative and can never exceed the total number of elements $n$:
$$0 < x \le n$$
*(Note: $x = 0$ is impossible because if $x = 0$, there would have to be exactly $0$ numbers $\ge 0$, but all elements in `nums` are non-negative).*

---

### Pattern A: Binary Search on Indices (User's Solution — $O(n \log n)$)

If we sort `nums` in non-decreasing order:
$$\text{nums}[0] \le \text{nums}[1] \le \dots \le \text{nums}[n - 1]$$

Every index `mid` represents a candidate boundary:
* The number of elements from index `mid` to $n - 1$ is:
  $$x = n - mid$$
* For this $x$ to be valid, **exactly** these $x$ elements must be $\ge x$. This implies two conditions:
  1. $\text{nums}[mid] \ge x$ (all elements from `mid` to $n-1$ are $\ge x$).
  2. $\text{nums}[mid - 1] < x$ (no element before `mid` is $\ge x$). If $mid == 0$, all elements are $\ge x$, which is valid.

```text
Sorted nums:   [ 0,    0,    3,    4,    4 ]   (n = 5)
Index:           0     1     2     3     4
                             ▲
                         mid = 2
Candidate x = n - mid = 5 - 2 = 3

Check conditions:
1. nums[mid] = 3 >= 3  (TRUE)
2. nums[mid-1] = 0 < 3 (TRUE)
-> Both match! x = 3 is our answer!
```

#### Direction of Binary Search:
* **If $\text{nums}[mid] \ge x$ and $\text{nums}[mid - 1] \ge x$:**
  * Too many elements are $\ge x$ (at least $x + 1$ elements).
  * We need fewer elements $\ge x$, meaning we need a larger $x$ or a higher starting value $\implies$ search left (smaller `mid` means larger $x$) $\implies high = mid - 1$.
* **If $\text{nums}[mid] < x$:**
  * Even `nums[mid]` is not large enough to reach $x$.
  * We need a smaller $x$ (larger `mid`) $\implies low = mid + 1$.

---

### Pattern B: Binary Search on the Answer $x \in [1, n]$ ($O(n \log n)$)

Instead of searching on indices, binary search directly on the possible values of $x \in [1, n]$:
* Let $mid$ be our candidate value for $x$.
* Count how many elements in `nums` are $\ge mid$:
  * If $\text{count} == mid \implies$ return $mid$!
  * If $\text{count} > mid \implies$ $mid$ is too small, we need a larger $x \implies low = mid + 1$.
  * If $\text{count} < mid \implies$ $mid$ is too large, we need a smaller $x \implies high = mid - 1$.

---

### Pattern C: Suffix Sum Counting Sort ($O(n)$ Time, $O(n)$ Space) — Globally Optimal

Since $x \le n$, any value in `nums` greater than $n$ is equivalent to $n$ (because it will be $\ge x$ for all possible valid $x$).
1. Build a bucket array `count` of size $n + 1$, where values $> n$ are capped at $n$.
2. Traverse from $n$ down to $1$, maintaining a running `suffixSum` (how many elements are $\ge i$).
3. If `suffixSum == i`, return $i$!

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int specialArray(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        Arrays.sort(nums);

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int x = nums.length - mid;

            if (nums[mid] >= x && (mid == 0 || nums[mid - 1] < x)) {
                return x;
            } else if (nums[mid] >= x) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return -1;
    }
}
```

### Execution Mechanics & Invariants:
1. **`Arrays.sort(nums)`:** Puts elements in non-decreasing order.
2. **`int x = nums.length - mid`:** Maps index `mid` to the exact count of elements in `nums[mid ... n-1]`.
3. **The Exact Boundary Match Check:**
   * `nums[mid] >= x`: Ensures all elements in `[mid ... n-1]` qualify.
   * `mid == 0 || nums[mid - 1] < x`: Ensures no elements outside `[mid ... n-1]` qualify.
   * If both hold, `x` is the unique special answer!
4. **Binary Search Direction:**
   * `else if (nums[mid] >= x)`: Since the previous `if` failed, this means `nums[mid - 1] >= x` as well. That means at least $x + 1$ elements are $\ge x$. To find an exact match, we need a larger $x$ (which corresponds to a smaller `mid`) $\implies high = mid - 1$.
   * `else` (`nums[mid] < x`): Not even $x$ elements are $\ge x$. We need a smaller $x$ (larger `mid`) $\implies low = mid + 1$.

---

# 4. Subtle Pitfalls & Edge Cases

1. **All Zeros (`[0, 0, 0]`):**
   * $x = 0$ is impossible because all numbers are non-negative, so count of numbers $\ge 0$ is $3 \ne 0$.
   * For $x \in [1, 3]$, count is $0$. Returns `-1`.
2. **$x = n$ (All Elements Qualify):**
   * Example: `[3, 5]`, $n = 2$.
   * `mid = 0`, $x = 2$.
   * `nums[0] = 3 >= 2` and `mid == 0` evaluates to true $\implies$ returns $2$.
3. **Duplicate Values at Boundary:**
   * Example: `nums = [3, 6, 7, 7, 0]`.
   * Sorted: `[0, 3, 6, 7, 7]`.
   * If candidate $x = 3$, `nums[mid] = nums[2] = 6 >= 3`, but `nums[mid-1] = nums[1] = 3 >= 3`.
   * The check `nums[mid - 1] < x` correctly prevents false positive matches when duplicates cross the boundary.
4. **Single Element Array:**
   * `nums = [0]` $\implies -1$.
   * `nums = [5]` $\implies 1$ (since $5 \ge 1$).

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Binary Search on Indices ($O(n \log n)$ Time, $O(1)$ Space)
* Sort: $O(n \log n)$.
* Binary search across indices: $O(\log n)$.
* Total Time: $O(n \log n)$.

---

### Approach 2: Binary Search on Answer $x \in [1, n]$ ($O(n \log n)$ Time, $O(1)$ Space)

```java
public int specialArrayBSOnAnswer(int[] nums) {
    Arrays.sort(nums);
    int n = nums.length;
    int low = 1, high = n;

    while (low <= high) {
        int mid = low + (high - low) / 2; // candidate x
        
        // Count how many elements are >= mid using binary search
        int count = countGreaterOrEqual(nums, mid);

        if (count == mid) {
            return mid;
        } else if (count > mid) {
            low = mid + 1; // need a larger x
        } else {
            high = mid - 1; // need a smaller x
        }
    }
    return -1;
}

private int countGreaterOrEqual(int[] nums, int target) {
    int low = 0, high = nums.length - 1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] >= target) {
            high = mid - 1;
        } else {
            low = mid + 1;
        }
    }
    return nums.length - low;
}
```

#### Time Complexity Breakdown:
* **Sorting Phase:** $O(n \log n)$
* **Search Phase (Nested Binary Searches):**
  * Outer binary search over range $x \in [1, n]$: $O(\log n)$ iterations.
  * Inner binary search `countGreaterOrEqual`: $O(\log n)$ per check.
  * Search phase total: $O(\log n) \times O(\log n) = O(\log^2 n)$.
* **Total Time:**
  $$\text{Total Time} = \underbrace{O(n \log n)}_{\text{Sorting}} + \underbrace{O(\log^2 n)}_{\text{Nested BS}} = \mathbf{O(n \log n)}$$
  Since $n \log n$ dominates $\log^2 n$ (dividing both by $\log n$ yields $n \gg \log n$), the lower-order term $\log^2 n$ is dropped in Big-$O$ notation.

> [!NOTE]
> **Can we avoid sorting?**  
> Yes! If we skip sorting `nums`, the outer binary search still takes $O(\log n)$ steps, and we can count elements $\ge mid$ with a simple linear loop of $O(n)$.  
> Total time without sorting: $O(\log n) \times O(n) = \mathbf{O(n \log n)}$!

---

### Approach 3: Suffix Counting Sort ($O(n)$ Time, $O(n)$ Space — **Globally Optimal 0ms**)

#### Why Can We Solve This Without Any Sorting?
In competitive programming, whenever we need to compare elements against a threshold $x$, but the possible range of $x$ is small ($1 \le x \le n$), we can use **Bucket / Counting Sort with a Suffix Sum**.

---

#### Key Insight 1: Why Clamp All Numbers to $n$? (`Math.min(num, n)`)
* $x$ represents the **count** of elements in `nums`.
* Since there are only $n$ elements in the array, **$x$ can never be larger than $n$**.
  $$\text{Possible values of } x \in [1, n]$$
* Now consider a huge number, say `num = 1000` when $n = 5$:
  * Since any valid candidate $x$ is at most $5$, `1000 >= x` will **always be true** for all candidates $x \in [1, 5]$.
  * Similarly, if `num = 5`, `5 >= x` is also true for all $x \in [1, 5]$.
* **Conclusion:** To determine if a number is $\ge x$, **any number $> n$ behaves identically to $n$!**
* Therefore, we only need an array of size $n + 1$ (indices $0$ to $n$), and any value $> n$ is simply stored in bucket $n$:
  ```java
  count[Math.min(num, n)]++;
  ```

---

#### Key Insight 2: What is a Suffix Sum and Why Iterate Backwards?
* The problem asks: **"How many elements in `nums` are $\ge x$?"**
* Let's look at what the buckets store:
  * `count[5]` = how many numbers are $\ge 5$
  * `count[4]` = how many numbers are exactly equal to $4$
  * `count[3]` = how many numbers are exactly equal to $3$
* If we want to know how many numbers are $\ge 3$:
  $$\text{Count}(\ge 3) = \text{count}[3] + \text{count}[4] + \text{count}[5]$$
* Notice that:
  $$\text{Count}(\ge 3) = \text{count}[3] + \text{Count}(\ge 4)$$
* By iterating **backwards** from $n$ down to $1$, a single running accumulator `suffixSum += count[i]` automatically maintains the exact count of numbers $\ge i$!
* If at any step **`suffixSum == i`**, we have found our answer $x = i$!

---

#### Detailed Walkthrough 1: `nums = [0, 4, 3, 0, 4]` ($n = 5$)

**Step A: Fill the `count` array of size $n + 1 = 6$:**
* `0` $\to count[0]++$ (two times)
* `4` $\to count[4]++$ (two times)
* `3` $\to count[3]++$ (one time)

```text
Index:      0    1    2    3    4    5
count[]:  [ 2,   0,   0,   1,   2,   0 ]
```

**Step B: Suffix accumulation from $i = 5$ down to $1$:**

| Candidate $i$ | `count[i]` | `suffixSum += count[i]` (elements $\ge i$) | Does `suffixSum == i`? | Action |
| :---: | :---: | :---: | :---: | :---: |
| **$5$** | $0$ | $0 + 0 = \mathbf{0}$ | $0 == 5$ (False) | Continue downwards |
| **$4$** | $2$ | $0 + 2 = \mathbf{2}$ | $2 == 4$ (False) | Continue downwards |
| **$3$** | $1$ | $2 + 1 = \mathbf{3}$ | $3 == 3$ (**TRUE!**) | **MATCH! Return $x = 3$** |

Result: Exactly $3$ numbers are $\ge 3$. We found it in $O(n)$ time!

---

#### Detailed Walkthrough 2 (No Solution): `nums = [3, 6, 7, 7, 0]` ($n = 5$)

**Step A: Fill `count[]` (clamp values $> 5$ to $5$):**
* `3` $\to count[3]++$
* `6` $\to count[\min(6, 5)] = count[5]++$
* `7` $\to count[\min(7, 5)] = count[5]++$
* `7` $\to count[\min(7, 5)] = count[5]++$
* `0` $\to count[0]++$

```text
Index:      0    1    2    3    4    5
count[]:  [ 1,   0,   0,   1,   0,   3 ]
```

**Step B: Suffix accumulation from $i = 5$ down to $1$:**

| Candidate $i$ | `count[i]` | `suffixSum += count[i]` | Does `suffixSum == i`? | Status |
| :---: | :---: | :---: | :---: | :---: |
| **$5$** | $3$ | $0 + 3 = \mathbf{3}$ | $3 == 5$ (False) | Not match |
| **$4$** | $0$ | $3 + 0 = \mathbf{3}$ | $3 == 4$ (False) | Not match |
| **$3$** | $1$ | $3 + 1 = \mathbf{4}$ | $4 == 3$ (False) | Not match |
| **$2$** | $0$ | $4 + 0 = \mathbf{4}$ | $4 == 2$ (False) | Not match |
| **$1$** | $0$ | $4 + 0 = \mathbf{4}$ | $4 == 1$ (False) | Not match |

Loop ends. No candidate satisfied `suffixSum == i`. Return **`-1`**!

---

#### The Full Code

```java
public int specialArrayCountingSort(int[] nums) {
    int n = nums.length;
    int[] count = new int[n + 1];

    // 1. Bucket counting with clamping at n
    for (int num : nums) {
        count[Math.min(num, n)]++;
    }

    // 2. Accumulate suffix sums from n down to 1
    int suffixSum = 0;
    for (int i = n; i >= 1; i--) {
        suffixSum += count[i];
        if (suffixSum == i) {
            return i;
        }
    }

    return -1;
}
```

#### Why This is Globally Optimal:
* **Time Complexity:** 
  * 1 pass to fill buckets: $O(n)$
  * 1 pass from $n$ to $1$: $O(n)$
  * Total Time: **$O(n)$ strictly linear** (Zero sorting, zero logarithmic terms, 0ms runtime).
* **Space Complexity:** $O(n)$ for the bucket array of size $n + 1$.

---

### Approach 4: Brute Force ($O(n^2)$ Time, $O(1)$ Space)

Check every candidate $x$ from $1$ to $n$:
```java
public int specialArrayBruteForce(int[] nums) {
    int n = nums.length;
    for (int x = 1; x <= n; x++) {
        int count = 0;
        for (int num : nums) {
            if (num >= x) count++;
        }
        if (count == x) return x;
    }
    return -1;
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: BS on Indices** | $O(n \log n)$ | $O(1)$ auxiliary | Fast, elegant partition reasoning | Requires careful boundary check (`mid == 0`) | When array is pre-sorted or space is $O(1)$ |
| **2. Suffix Counting Sort** | $O(n)$ | $O(n)$ | **Globally optimal (0ms)**, no comparison sorting | Allocates $O(n)$ bucket array | **Best interview answer for top performance** |
| **3. BS on Answer** | $O(n \log n)$ | $O(1)$ | Intuitive monotonic predicate | Slightly more code | Good demonstration of BS on value space |
| **4. Brute Force** | $O(n^2)$ | $O(1)$ | Simplest possible code | Inefficient for large $n$ | Why LeetCode tagged it Easy |

---

# 7. Interview Follow-Up Questions

### Q1: What if $nums$ is an infinite stream and we need to evaluate whether it is special dynamically?
* **Answer:** Maintain a Fenwick Tree (Binary Indexed Tree) or balanced BST of elements. Queries on the count of elements $\ge x$ take $O(\log n)$, allowing binary search on $x$ in $O(\log^2 n)$.

### Q2: Why is $x$ guaranteed to be unique if it exists?
* **Answer:** Let $f(x)$ be the number of elements in `nums` that are $\ge x$.
  * As $x$ increases, $f(x)$ is **strictly non-increasing** (fewer or equal numbers qualify).
  * Meanwhile, $g(x) = x$ is **strictly increasing**.
  * A non-increasing function and a strictly increasing function can intersect at **at most one point**. Hence, $x$ is strictly unique.
