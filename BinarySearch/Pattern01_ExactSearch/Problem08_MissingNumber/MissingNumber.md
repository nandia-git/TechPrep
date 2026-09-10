# Binary Search — Missing Number & Index-Value Predicates

> **Pattern:** `Pattern 01: Index-Value Mismatch Predicate`  
> **Curriculum Phase:** `Phase 1: Associated Practice`  
> **LeetCode #:** `LC 268`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = n - 1 (After sorting)` |
| **2. Monotonic Predicate** | `nums[mid] > mid (First True: first index where value does not match index)` |
| **3. Target Type** | **First True / Lower Bound** |
| **4. Boundary Invariant** | If nums[mid] > mid, the missing number is at or to the left: high = mid. Else low = mid + 1. |
| **5. Edge Cases & Hazards** | Missing number is 0 (first), missing number is n (last). |

---

## ChatGPT Pattern Mastery Insight

> Contrasts O(n log n) Binary Search with optimal O(n) XOR / Gauss Sum; demonstrates how to convert a missing-element problem into a binary search predicate.

---


## 1. The Core Problem

Given an array `nums` containing `n` distinct numbers in the range `[0, n]`, return the only number in the range that is missing from the array.

Example:

```text
nums = [3, 0, 1]  (length = 3, range [0, 3])
Missing number = 2
```

Another Example:

```text
nums = [0, 1]  (length = 2, range [0, 2])
Missing number = 2
```

---

# 2. Is Binary Search the Most Optimized Solution Here?

### Short Answer:
> **No — for an unsorted array, Binary Search is NOT the most optimal.**

Because the array is initially unsorted, sorting it first takes **$O(n \log n)$** time.

So why do we study it under Binary Search?
1. **The Core Educational Lesson:** It teaches how to construct a monotonic True/False predicate by comparing **values against their indices** (`nums[i] != i`).
2. **If the input is already sorted:** Binary Search runs in **$O(\log n)$**, which is significantly faster than any $O(n)$ scan!
3. **Foundation for Harder Problems:** This exact index-value pattern is required for problems where the array is already sorted, such as *LeetCode 540 (Single Element in a Sorted Array)* and *LeetCode 1539 (Kth Missing Positive Number)*.

---

# 3. All 4 Approaches Compared

For an interview, you should know all four approaches and understand their trade-offs:

| Approach | Time Complexity | Space Complexity | Best Used When |
|:---|:---|:---|:---|
| **1. Sort + Binary Search** | $O(n \log n)$ | $O(1)$ | Array is pre-sorted or stream probes are allowed ($O(\log n)$) |
| **2. Boolean `seen[]` Array** | $O(n)$ | $O(n)$ | Beginner intuitive scan; requires extra memory |
| **3. Bitwise XOR** *(Optimal)* | $O(n)$ | $O(1)$ | **Standard interview optimal solution** (no overflow risk) |
| **4. Gauss Sum Formula** | $O(n)$ | $O(1)$ | Quick math trick; watch out for potential overflow on huge $n$ |

---

# 4. Approach 2: Boolean `seen[]` Array — $O(n)$ Time, $O(n)$ Space

If you want to check whether every number in $[0, n]$ is present, you need a way to remember what you've seen. We allocate a boolean array of size $n + 1$:

```java
public int missingNumberBoolean(int[] nums) {
    int n = nums.length;
    boolean[] seen = new boolean[n + 1];

    // Loop 1: Mark all numbers that appear in nums
    for (int num : nums) {
        seen[num] = true;
    }

    // Loop 2: Find the single index that was never marked
    for (int i = 0; i <= n; i++) {
        if (!seen[i]) {
            return i;
        }
    }

    return -1;
}
```

### Complexity:
- **Time:** $O(n)$ — Two passes over size $n$.
- **Space:** $O(n)$ — Requires an extra boolean array of size $n + 1$.

---

# 5. Approach 3: Bitwise XOR (Optimal) — $O(n)$ Time, $O(1)$ Space

This is the **gold standard interview solution** for the unsorted problem.

### Why It Works:
The XOR operator ($\oplus$) has two magical properties:
1. $a \oplus a = 0$ (any number XORed with itself cancels out to $0$)
2. $a \oplus 0 = a$ (any number XORed with $0$ remains unchanged)
3. XOR is associative and commutative (order of operations does not matter).

If we XOR:
- All indices and $n$: $0 \oplus 1 \oplus 2 \oplus \dots \oplus n$
- With all elements in `nums`: $\text{nums}[0] \oplus \text{nums}[1] \oplus \dots \oplus \text{nums}[n-1]$

Every number that is present appears **twice** (once as an index/value from $[0, n]$ and once inside `nums`), so it cancels itself out to $0$.

The only number that appears **once** is the missing number!

```java
public int missingNumberXOR(int[] nums) {
    int n = nums.length;
    int xor = n; // start with n since loop indices go from 0 to n - 1

    for (int i = 0; i < n; i++) {
        xor ^= i ^ nums[i];
    }

    return xor;
}
```

### Trace Walkthrough:
```text
nums = [3, 0, 1]  (n = 3, missing = 2)

Initial: xor = 3

i = 0: xor = 3 ^ 0 ^ nums[0] = 3 ^ 0 ^ 3 = 0
i = 1: xor = 0 ^ 1 ^ nums[1] = 0 ^ 1 ^ 0 = 1
i = 2: xor = 1 ^ 2 ^ nums[2] = 1 ^ 2 ^ 1 = 2

Final answer: xor = 2 (Correct!)
```

### Advantages of XOR:
- **No integer overflow risk** (unlike arithmetic sum, XOR operates bitwise and can never overflow 32 bits).
- **$O(n)$ Time, $O(1)$ Auxiliary Space.**

---

# 6. Approach 4: Gauss Sum Formula — $O(n)$ Time, $O(1)$ Space

The sum of numbers from $0$ to $n$ is given by Gauss's formula:
$$\text{Expected Sum} = \frac{n(n + 1)}{2}$$

The missing number is simply:
$$\text{Missing} = \text{Expected Sum} - \sum \text{nums}$$

```java
public int missingNumberSum(int[] nums) {
    int n = nums.length;
    int expectedSum = n * (n + 1) / 2;
    int actualSum = 0;

    for (int num : nums) {
        actualSum += num;
    }

    return expectedSum - actualSum;
}
```

> **Note on Overflow:** In languages with fixed-width integers, $n \times (n + 1)$ could overflow if $n$ is very large (e.g. $n > 65535$ for 32-bit signed ints if not careful). XOR is generally preferred by interviewers because it has zero overflow risk.

---

# 7. Approach 1: The Binary Search Mental Model (Detailed Derivation)

Now, let's master why this problem is framed as a **Binary Search** problem and how to think about it.

### Why Sorting Enables Binary Search
When the array is unsorted, there is no order to eliminate search space:
```text
nums = [3, 0, 1]  -> No monotonic property
```

Once we sort `nums`:
```text
nums = [0, 1, 3]
```

Notice the relationship between each **index** and its **value**:
- In an ideal array with no missing numbers: `nums[i] == i` for every index $i$.
- If a number $M$ is missing:
  - For every index before $M$: `nums[i] == i`
  - At $M$ and every index after $M$: all numbers are shifted right by 1, so `nums[i] > i` (specifically `nums[i] == i + 1`).

---

# 8. Convert Into a Monotonic Predicate

We ask for each index $i$:

> **"Has the missing number already occurred at or before index `i`?"**

Equivalently:

> **"Is `nums[i] != i`?"** (or `nums[i] > i`)

Let's test this predicate on `nums = [0, 1, 3, 4, 5]` (missing `2`):

```text
index (i):       0   1   2   3   4
value (nums[i]): 0   1   3   4   5
nums[i] != i:    F   F   T   T   T
                         ↑
                    FIRST TRUE
```

Look at the shape:

```text
F F T T T
    ↑
FIRST TRUE
```

The binary search goal:

> **Find the FIRST index where `nums[i] != i`.**

That index is **itself** the missing number!

---

# 9. What Should I Do With `mid`?

At every iteration, examine `mid`. Ask:

> **"Can `mid` still be the answer?"**

### Case 1: `nums[mid] == mid` (Predicate is FALSE)
Example:
```text
mid = 1, nums[mid] = 1
```
Here `nums[mid] == mid`.
This proves that every number up to `mid` is in its rightful place.
The missing number **cannot** be $\le mid$.
- Eliminate `mid` and everything left:
```java
low = mid + 1;
```

### Case 2: `nums[mid] != mid` (Predicate is TRUE)
Example:
```text
mid = 2, nums[mid] = 3
```
Here `nums[mid] != mid` ($3 \ne 2$).
A number was skipped!
- `mid` could be the first mismatch (the answer).
- Or the first mismatch could be further left.
- **Keep `mid`:**
```java
high = mid;
```

---

# 10. Why `high = nums.length`?

Notice the boundary initialization:
```java
int low = 0;
int high = nums.length;
```

Consider:
```text
nums = [0, 1, 2]  (length = 3, missing = 3)
```

Every existing index is FALSE (`nums[i] == i`):
```text
index:       0   1   2
nums:        0   1   2
predicate:   F   F   F
```

The missing number is **`3`**, which equals `nums.length`!

By setting:
```java
high = nums.length;
```
Our search space includes all possible missing values: $[0, n]$.
If every existing index is FALSE, the search naturally converges to `low == nums.length`.

### Is `nums[mid]` Safe?
Yes! Because `low < high`, division rounds down so:
$$\text{mid} < \text{high} \le \text{nums.length}$$
Therefore `mid < nums.length`, and `nums[mid]` is **always within array bounds**.

---

# 11. Step-by-Step Binary Search Trace Examples

### Example 1: Missing Number in the Middle
```text
nums = [0, 1, 3, 4]  (missing = 2)
low = 0, high = 4

Step 1: mid = 2 | nums[2] = 3 != 2 (TRUE)  -> keep mid -> high = 2
Step 2: mid = 1 | nums[1] = 1 == 1 (FALSE) -> eliminate left -> low = 2

Loop terminates (low == high == 2).
Result = 2 (Correct!)
```

### Example 2: Missing Number at the Very Start (`0` is missing)
```text
nums = [1, 2, 3]  (missing = 0)
low = 0, high = 3

Step 1: mid = 1 | nums[1] = 2 != 1 (TRUE) -> high = 1
Step 2: mid = 0 | nums[0] = 1 != 0 (TRUE) -> high = 0

Loop terminates (low == high == 0).
Result = 0 (Correct!)
```

### Example 3: Missing Number at the Very End (`n` is missing)
```text
nums = [0, 1, 2]  (missing = 3)
low = 0, high = 3

Step 1: mid = 1 | nums[1] = 1 == 1 (FALSE) -> low = 2
Step 2: mid = 2 | nums[2] = 2 == 2 (FALSE) -> low = 3

Loop terminates (low == high == 3).
Result = 3 (Correct!)
```

---

# 12. Canonical Binary Search Code

```java
import java.util.Arrays;

class Solution {
    public int missingNumber(int[] nums) {
        Arrays.sort(nums);
        int low = 0;
        int high = nums.length;

        // FIRST TRUE boundary search
        while (low < high) {
            int mid = low + (high - low) / 2;

            if (isMissingPosition(nums[mid], mid)) {
                high = mid;      // mid might be the first mismatch -> KEEP mid
            } else {
                low = mid + 1;   // nums[mid] == mid -> missing number is to the right
            }
        }

        return low; // low == high
    }

    public boolean isMissingPosition(int num, int index) {
        return num != index;
    }
}
```

---

# 13. Summary for Interviews

When asked this question in an interview:

1. **First give the optimal $O(n)$ Time, $O(1)$ Space solution (XOR):**
   - Explain $a \oplus a = 0$ and $a \oplus 0 = a$.
   - Highlight that it avoids integer overflow compared to Gauss's sum.
2. **If the interviewer asks:** *"What if the array was already sorted?"*
   - Immediately explain: *"Then we do not need $O(n)$! We can use Binary Search to find the FIRST TRUE index where `nums[i] != i` in **$O(\log n)$** time and **$O(1)$** space."*
   - This demonstrates complete mastery of both linear techniques and boundary binary search!
