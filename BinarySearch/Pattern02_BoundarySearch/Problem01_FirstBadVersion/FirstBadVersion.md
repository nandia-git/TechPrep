# Binary Search — First Bad Version & Monotonic APIs

> **Pattern:** `Pattern 02: Canonical First True Boundary Search`  
> **Curriculum Phase:** `Phase 2: Boundary Search & Range Queries (Problem 08)`  
> **LeetCode #:** `LC 278`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 1, high = n (Versions)` |
| **2. Monotonic Predicate** | `isBadVersion(mid) (F F F [T] T T)` |
| **3. Target Type** | **First True (Template B: low < high)** |
| **4. Boundary Invariant** | If isBadVersion(mid) is true, mid could be the first bad version: high = mid. Else mid is good, answer is strictly right: low = mid + 1. |
| **5. Edge Cases & Hazards** | First version is bad, last version is bad, integer overflow on (low + high) / 2. |

---

## ChatGPT Pattern Mastery Insight

> The gold standard for the First True template. Master why high = mid preserves candidate answers and prevents premature elimination.

---


## 1. The Core Problem

You are a product manager leading a team to develop a new product. Unfortunately, the latest version fails the quality check. Since each version is developed based on the previous version, all versions after a bad version are also bad.

Suppose you have `n` versions `[1, 2, ..., n]` and you want to find out the first bad one, which causes all the following ones to be bad.

You are given an API `bool isBadVersion(version)` which returns whether `version` is bad.

**Goal:** Implement a function to find the first bad version while **minimizing the number of calls to the API**.

Example:

```text
n = 5, bad = 4

call isBadVersion(3) -> false
call isBadVersion(5) -> true
call isBadVersion(4) -> true

Output: 4
Explanation:
version 1 2 3 4 5
status  G G G B B  (G = Good, B = Bad)
              ↑
          First Bad Version
```

---

# 2. Why This is the Purest FIRST TRUE Problem

This problem is the quintessential definition of **Boundary Binary Search**:

The versions are 1-indexed: `1, 2, 3, ..., n`.

Because every version after a bad version is also bad, the API output across versions is **strictly monotonic**:

```text
version:    1   2   3   4   5   6   7   8
status:     G   G   G   B   B   B   B   B
predicate:  F   F   F   T   T   T   T   T
                        ↑
                   FIRST TRUE
```

Where:
- `isBadVersion(v) == false` $\to$ **FALSE** (Good version)
- `isBadVersion(v) == true`  $\to$ **TRUE**  (Bad version)

The problem reduces entirely to:

> **Find the FIRST index where `isBadVersion(i) == true`.**

---

# 3. What Should I Do With `mid`?

At each step, probe the middle version `mid`.

Ask the universal mental question:

> **"Can `mid` still be the answer?"**

---

## Case 1: `isBadVersion(mid) == false` (Predicate is FALSE)

Example:
```text
mid = 3
isBadVersion(3) == false  (version 3 is Good)
```

If version `mid` is good, then:
- Version `mid` cannot be the bad version.
- Since quality only degrades forward, all versions from `1` through `mid` are also guaranteed to be good.
- The first bad version must lie strictly to the right: in `[mid + 1, high]`.

We throw `mid` away:
```java
low = mid + 1;
```

---

## Case 2: `isBadVersion(mid) == true` (Predicate is TRUE)

Example:
```text
mid = 5
isBadVersion(5) == true  (version 5 is Bad)
```

Version `mid` is definitely bad. But is it the **FIRST** bad version?
- Maybe version 5 is indeed the first bad version.
- Or maybe an earlier version (e.g., version 4) was already bad.

Therefore:
- `mid` **could be the answer**.
- We must **NOT** eliminate `mid`!
- We keep `mid` in our search space and narrow our search to its left.

So:
```java
high = mid;
```

> **Critical Rule:** Never do `high = mid - 1;` here. If `mid` is the first bad version, doing `high = mid - 1` eliminates the answer permanently!

---

# 4. Search Space Boundaries: `low = 1` and `high = n`

Unlike array problems that are 0-indexed:
- Versions are **1-indexed**: `1, 2, ..., n`.
- We are guaranteed that at least one bad version exists in the range `[1, n]` (since "the latest version fails quality check").

Therefore:
```java
int low = 1;
int high = n;
```

The valid answer is guaranteed to be within `[low, high]`.

---

# 5. Why `while (low < high)`?

Because:
1. When `low < high`, the candidate range `[low, high]` has 2 or more candidates. More API probing is required.
2. Every iteration shrinks the range:
   - Either `low` increases (`low = mid + 1`)
   - Or `high` decreases (`high = mid`)
3. The loop terminates the exact moment:
   $$\text{low} == \text{high}$$
4. When `low == high`, exactly **one candidate remains**. That remaining candidate is guaranteed to be the first bad version.

```java
return low; // (or return high, since low == high)
```

---

# 6. Critical Detail: Integer Midpoint Overflow

In this problem, $n$ can be up to $2^{31} - 1$ (`Integer.MAX_VALUE = 2147483647`).

If you calculate `mid` using the naive formula:
```java
int mid = (low + high) / 2; // BUG!
```

When `low` and `high` are both large (e.g., `low = 2000000000`, `high = 2147483647`):
- `low + high` equals `4147483647`.
- This exceeds $2^{31} - 1$, overflowing into a **negative number** (`-147483649`).
- `mid` becomes negative, triggering unexpected behavior or infinite loops.

### The Overflow-Safe Formula:
```java
int mid = low + (high - low) / 2;
```
Because `high >= low`, `high - low` is always $\ge 0$ and never exceeds `Integer.MAX_VALUE`.

---

# 7. Step-by-Step Trace Examples

### Example 1: `n = 5`, `firstBad = 4`

```text
Initial search space: [low = 1, high = 5]
```

- **Iteration 1:**
  - `mid = 1 + (5 - 1) / 2 = 3`
  - `isBadVersion(3) -> false` (Version 3 is Good)
  - `low = mid + 1 = 4`
  - Search space: `[4, 5]`

- **Iteration 2:**
  - `mid = 4 + (5 - 4) / 2 = 4`
  - `isBadVersion(4) -> true` (Version 4 is Bad)
  - `high = mid = 4`
  - Search space: `[4, 4]`

- **Loop Ends:** `low == high == 4`
- **Result:** `4` (Takes only 2 API calls instead of 4 linear scans).

---

### Example 2: `n = 1`, `firstBad = 1`

```text
Initial search space: [low = 1, high = 1]
```

- Loop condition `low < high` (`1 < 1`) is immediately `false`.
- Loop does not even run!
- **Result:** `low = 1` (0 API calls needed, mathematically guaranteed).

---

### Example 3: `n = 6`, `firstBad = 1` (First version is bad)

```text
Initial: [low = 1, high = 6]
Step 1: mid = 3 -> isBad(3) = true  -> high = 3  [1, 3]
Step 2: mid = 2 -> isBad(2) = true  -> high = 2  [1, 2]
Step 3: mid = 1 -> isBad(1) = true  -> high = 1  [1, 1]
Loop ends: returns 1
```

---

### Example 4: `n = 6`, `firstBad = 6` (Last version is bad)

```text
Initial: [low = 1, high = 6]
Step 1: mid = 3 -> isBad(3) = false -> low = 4   [4, 6]
Step 2: mid = 5 -> isBad(5) = false -> low = 6   [6, 6]
Loop ends: returns 6
```

---

# 8. Canonical Implementation

```java
/* The isBadVersion API is defined in the parent class VersionControl.
      boolean isBadVersion(int version); */

public class Solution extends VersionControl {
    public int firstBadVersion(int n) {
        int low = 1;
        int high = n;

        // FIRST TRUE pattern
        while (low < high) {
            // Prevent 32-bit integer overflow
            int mid = low + (high - low) / 2;

            if (isBadVersion(mid)) {
                // mid is bad, might be the first bad version -> KEEP mid
                high = mid;
            } else {
                // mid is good, first bad version must be strictly after mid
                low = mid + 1;
            }
        }

        // Loop converges to low == high (the first bad version)
        return low;
    }
}
```

---

# 9. Complexity & API Call Minimization

| Metric | Linear Scan | Binary Search |
|:---|:---|:---|
| **Time Complexity** | $O(n)$ | **$O(\log n)$** |
| **Space Complexity** | $O(1)$ | **$O(1)$** |
| **API Calls for $n = 2^{31} - 1$** | Up to **$2,147,483,647$** calls (Time Limit Exceeded) | At most **$31$** calls |

Because the problem explicitly demands *"minimize the number of calls to the API"*, Binary Search is the **only acceptable solution**.

---

# 10. Summary Across the 4 Problems So Far

Look at how identical all First True problems are:

| Problem | Predicate (`isValid(mid)`) | Search Range | Update on TRUE | Update on FALSE |
|:---|:---|:---|:---|:---|
| **1. Search Insert Position** | `nums[mid] >= target` | `[0, n]` | `high = mid;` | `low = mid + 1;` |
| **2. Sqrt(x)** *(Last True)* | `(long)mid * mid <= x` | `[0, x]` | `low = mid + 1;` | `high = mid - 1;` |
| **3. Missing Number** | `nums[mid] != mid` | `[0, n]` | `high = mid;` | `low = mid + 1;` |
| **4. First Bad Version** | `isBadVersion(mid)` | `[1, n]` | `high = mid;` | `low = mid + 1;` |

> **Whenever the shape is `F F F F T T T T`:**
> - `isValid(mid)` is TRUE $\implies$ **Keep `mid`** (`high = mid`)
> - `isValid(mid)` is FALSE $\implies$ **Throw away `mid`** (`low = mid + 1`)
> - Terminate at `low == high`, return `low`.
