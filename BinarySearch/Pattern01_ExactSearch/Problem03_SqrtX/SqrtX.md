# Binary Search — Mental Model & Core Patterns

> **Pattern:** `Pattern 01: Exact Match / Mathematical Floor Search`  
> **Curriculum Phase:** `Phase 1: Reboot — Classic Exact Search (Problem 03)`  
> **LeetCode #:** `LC 69`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 1, high = x (or high = x / 2 for x >= 4)` |
| **2. Monotonic Predicate** | `(long) mid * mid <= x (Last True condition)` |
| **3. Target Type** | **Last True (Maximize mid such that mid^2 <= x)** |
| **4. Boundary Invariant** | If (long) mid * mid <= x, candidate is valid. Save mid and search right: low = mid + 1. Else search left: high = mid - 1. |
| **5. Edge Cases & Hazards** | x = 0, x = 1, catastrophic 32-bit integer overflow on mid * mid requiring 64-bit cast. |

---

## ChatGPT Pattern Mastery Insight

> First exposure to searching over a numerical value range rather than an index array. Essential for mastering overflow hazards in interviews.

---


## 1. The Big Idea

Binary search is not primarily about searching an array. It is about finding a boundary in a monotonic search space.

Whenever possible, convert the problem into a True / False question.

Example:

> **Is `i` a valid answer?**

If validity changes only once as `i` increases, binary search can find that boundary.

The two fundamental boundary problems are:

```text
FIRST TRUE
F F F F F T T T T
          ↑
        answer

LAST TRUE
T T T T T F F F F
        ↑
      answer
```

So instead of memorizing many unrelated templates, always ask:

1. **What exactly am I trying to find?**
2. **Can I express it as a True/False predicate?**
3. **Is that predicate monotonic?**
4. **Am I looking for the FIRST TRUE or LAST TRUE?**
5. **At `mid`, can `mid` still be the answer?**
   - If yes, keep `mid`.
   - If no, eliminate `mid`.

---

# 2. The Most Important Mental Model

At every iteration, look at `mid`.

Ask:

> **"Can `mid` still be the answer?"**

### If YES
- Do not throw `mid` away.
- Move the boundary so that `mid` remains inside the remaining search space.

### If NO
- Throw `mid` away.
- Move the boundary past `mid`.

This single question explains why the updates are different for **FIRST TRUE** and **LAST TRUE**.

---

# 3. Pattern A — FIRST TRUE

Suppose the predicate looks like:

```text
F F F F T T T T
        ↑
    FIRST TRUE
```

We want the smallest index where the predicate becomes true.

### Example: Search Insert Position

**Problem:** Find the first index `i` such that `nums[i] >= target`.

**Define:**

```java
isValid(i) = nums[i] >= target
```

Because the array is sorted:

```text
nums = [1, 3, 5, 6]
target = 4

Predicate:
i:       0   1   2   3
nums:    1   3   5   6
valid:   F   F   T   T

Answer = index 2.
```

### What happens at `mid`?

#### Case 1: `mid` is FALSE (`nums[mid] < target`)
Since the array is sorted, everything to the left is also `< target`.

Therefore:
```text
mid and everything left = impossible
```

So:
```java
low = mid + 1;
```
*(We throw `mid` away.)*

#### Case 2: `mid` is TRUE (`nums[mid] >= target`)
`mid` might actually be the first true.

Therefore we must keep `mid`.

So:
```java
high = mid;
```

> **Notice:** `high = mid;` NOT `high = mid - 1;`, because `mid` could literally be the answer.

### Canonical FIRST TRUE Implementation

```java
int low = 0;
int high = n;       // high is a boundary

while (low < high) {
    int mid = low + (high - low) / 2;

    if (isValid(mid)) {
        high = mid;         // KEEP mid
    } else {
        low = mid + 1;      // THROW mid away
    }
}

return low;
```

### Mental sentence
> **FIRST TRUE:** If `mid` is true, keep it because it may be the first true.

---

# 4. Pattern B — LAST TRUE

Now suppose the predicate looks like:

```text
T T T T F F F F
      ↑
    LAST TRUE
```

We want the largest index where the predicate is true.

### Example: Integer Square Root (LeetCode 69)

**Problem:** Find the largest integer `i` such that:

```text
i * i <= x
```

**Define:**

```java
isValid(i) = (long) i * i <= x
```

For `x = 10`:

```text
i:       0  1  2  3  4
i²:      0  1  4  9 16
valid:   T  T  T  T  F

Answer = 3.
```

So this is a **LAST TRUE** problem.

### What happens at `mid`?

#### Case 1: `mid` is FALSE (`mid * mid > x`)
Since larger numbers have even larger squares:
```text
mid and everything to the right = impossible
```
So:
```java
high = mid - 1;
```
*(We throw `mid` away.)*

#### Case 2: `mid` is TRUE (`mid * mid <= x`)
`mid` is valid. But we are looking for the **LAST** valid value. There may be a larger valid value to the right.

Therefore:
```java
low = mid + 1;
```

This means:
> *"I have processed `mid`; now search for something better to the right."*

This does not mean that `mid` was invalid. It means:
> `mid` is valid, but it cannot be the final answer if a larger valid value exists.

---

# 5. Why Don't We Need to Store the Valid `mid`?

This is one of the most important ideas.

Suppose:
```text
T T T F F F
0 1 2 3 4 5
```

Suppose `mid = 2` and index 2 is valid.

We do:
```java
low = mid + 1;
```
So:
```text
low = 3
high = 5
```

We have not forgotten that index 2 was valid.

**Why?** Because `high` still represents the rightmost candidate that could be the answer.

Suppose eventually index 3 is false:
```text
low = 3
high = 3
```

The loop runs one more time with `mid = 3`.

If index 3 is false:
```java
high = mid - 1;
```
Therefore:
```text
high = 2
```

And now:
```text
low = 3
high = 2
```

The loop stops (`low > high`).

We return:
```java
return high;
```
which gives:
```text
2
```

The previously valid `mid` naturally becomes the answer.

### The Key Idea
> **The boundaries themselves carry the information. You don't always need a separate answer variable.**

---

# 6. Canonical LAST TRUE Implementation

For now, use this implementation style for **LAST TRUE**:

```java
int low = 0;
int high = n - 1;

while (low <= high) {
    int mid = low + (high - low) / 2;

    if (isValid(mid)) {
        low = mid + 1;       // search for a better/larger valid value
    } else {
        high = mid - 1;      // mid is impossible
    }
}

return high;
```

### Mental sentence
> **LAST TRUE:** If `mid` is true, search right for a better answer; if false, eliminate `mid` and everything right.

---

# 7. The Symmetry Between FIRST TRUE and LAST TRUE

This is the part to remember.

| Feature | FIRST TRUE | LAST TRUE |
|:---|:---|:---|
| **Shape** | `F F F T T T` | `T T T F F F` |
| **Goal** | Smallest valid | Largest valid |
| **`mid` valid** | Could be answer | Could be answer |
| **If valid** | Keep searching left | Search right |
| **If invalid** | Search right | Search left |
| **Update if valid** | `high = mid;` | `low = mid + 1;` |
| **Update if invalid** | `low = mid + 1;` | `high = mid - 1;` |
| **Loop Condition** | `while (low < high)` | `while (low <= high)` |
| **Return** | `low` or `high` | `high` |

The important part is not the table. The important reasoning is:

### FIRST TRUE
If `mid` is valid:
- `mid` could be the FIRST valid.
- Therefore: `high = mid;` (Keep `mid`).

### LAST TRUE
If `mid` is valid:
- `mid` could be the LAST valid, but there might be something better to the right.
- Therefore: `low = mid + 1;` (Search right).

---

# 8. Why `high = mid - 1` Is Wrong for FIRST TRUE

Suppose:
```text
F F T T T
0 1 2 3 4
```
and `mid = 2`.

`mid` is TRUE. And index 2 is actually the answer.

If we do:
```java
high = mid - 1;
```
we get:
```text
high = 1
```

We have permanently deleted index 2. That is wrong.

Therefore:
```java
high = mid;
```

---

# 9. Why `low = mid` Is Dangerous for LAST TRUE

Suppose:
```text
T T T F
0 1 2 3
```
and:
```text
low = 2
high = 3
```

With the ordinary midpoint:
```java
mid = low + (high - low) / 2;
```
we get:
```text
mid = 2
```

If we do:
```java
low = mid;
```
then:
```text
low = 2
high = 3
```

Nothing changed! Next iteration gives the exact same `mid = 2`.

This causes an **infinite loop**.

That is why our current LAST TRUE implementation uses:
```java
low = mid + 1;
```
with:
```java
while (low <= high)
```

This always eliminates `mid` after processing it.

---

# 10. Why the Loop Conditions Are Different

### FIRST TRUE
We use:
```java
while (low < high)
```
because we keep the possible answer inside `[low, high]`.

When `low == high`, only one possible answer remains. Stop.

Return:
```java
return low;
```

### LAST TRUE
We use:
```java
while (low <= high)
```
because `mid` itself is processed and then removed:
```java
low = mid + 1;
// or:
high = mid - 1;
```

Eventually:
```text
low > high
```
At that point, `high` is the last valid position.

Return:
```java
return high;
```

---

# 11. Square Root — Complete Derivation

**Problem:** `sqrt(x)` — find largest integer `i` such that $i^2 \le x$.

### Step 1 — Define the predicate
```java
isValid(i) = (long) i * i <= x
```

### Step 2 — Check monotonicity
If $i^2 \le x$, then every smaller non-negative integer is also valid.
```text
T T T T F F F F
```

### Step 3 — Identify the boundary
We want: **LAST TRUE**.

### Step 4 — Decide what to do at `mid`
- If $mid^2 \le x$: `mid` is valid. Search right: `low = mid + 1;`
- If $mid^2 > x$: `mid` and everything right are invalid. Search left: `high = mid - 1;`

### Step 5 — Code

```java
class Solution {
    public int mySqrt(int x) {
        int low = 0;
        int high = x;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if ((long) mid * mid <= x) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return high;
    }
}
```

---

# 12. Integer Overflow — Very Important

For `x = 2147483647` (`Integer.MAX_VALUE`), this is dangerous:
```java
mid * mid
```
because `int` multiplication can overflow into negative numbers.

Use:
```java
(long) mid * mid
```

The cast happens **before** multiplication.

- **Correct:** `(long) mid * mid` (promotes `mid` to 64-bit `long` before squaring)
- **Wrong:** `(long) (mid * mid)` (multiplies as 32-bit `int` first, overflows, then casts the corrupted result)

---

# 13. Midpoint Overflow

Use:
```java
int mid = low + (high - low) / 2;
```
instead of:
```java
int mid = (low + high) / 2;
```
because `low + high` can overflow beyond `Integer.MAX_VALUE`.

For the current LAST TRUE implementation, we deliberately avoid `(high - low + 1)` because that can also overflow when `high == Integer.MAX_VALUE`.

So our robust formula is:
```java
low + (high - low) / 2
```

---

# 14. Why `high = x` Is Fine for Square Root

You could use:
```java
high = x;
```
because $\sqrt{x} \le x$ for every non-negative integer $x$.

For example:
- $\sqrt{10} \approx 3$
- $\sqrt{100} = 10$
- $\sqrt{1000} \approx 31$

So $x$ is always a valid upper bound for the answer.

### Trace for `x = 0`:
```text
low = 0, high = 0
mid = 0
0² <= 0 (TRUE) -> low = 1
Now low = 1 > high = 0 -> loop terminates
Return high = 0 (Correct!)
```

---

# 15. Exact Search Is Slightly Different

Sometimes the problem asks:

> **Does this exact value exist?**

Example: Find target in sorted array.

Now we don't care about FIRST TRUE or LAST TRUE. We care about:
```java
nums[mid] == target
```

The normal approach is:
```java
while (low <= high) {
    int mid = low + (high - low) / 2;

    if (nums[mid] == target) {
        return mid;
    } else if (nums[mid] < target) {
        low = mid + 1;
    } else {
        high = mid - 1;
    }
}
return -1;
```

**Mental model:** If `mid` is exactly the answer, return it. Otherwise eliminate the half that cannot contain the target.

---

# 16. Three Questions That Prevent Most Binary Search Mistakes

When you see a binary-search problem, don't immediately write code.

Ask:

### Question 1: What exactly am I searching for?
Examples:
- Exact target
- First position $\ge$ target
- Last position $\le$ target
- Minimum possible answer
- Maximum possible answer

### Question 2: Can I define a monotonic True/False predicate?
Examples:
- `nums[i] >= target`
- $i^2 \le x$
- Can we ship all packages within $D$ days?

### Question 3: Am I finding FIRST TRUE or LAST TRUE?
Draw it:
```text
F F F T T T
      ↑
  FIRST TRUE
```
or:
```text
T T T F F F
    ↑
 LAST TRUE
```

Once you know this, the boundary movement becomes much easier to derive.

---

# 17. The Most Important Rule: Don't Memorize `mid - 1` / `mid` / `mid + 1`

Don't memorize:
- `first true → high = mid`
- `last true → low = mid + 1`

as isolated formulas. Instead, **derive them**.

Example: Ask:
> **"Is `mid` still capable of being the answer?"**
- **If yes:** Keep it.
- **If no:** Eliminate it.

The exact boundary update follows from that decision.

---

# 18. A General Reconstruction Process

If you forget binary search six months from now, reconstruct it using this process:

- **Step 1:** Write the answer in plain English.
  *(e.g., "I need the largest integer whose square is $\le x$")*
- **Step 2:** Turn it into a predicate.
  *(e.g., `valid(i) = (long) i * i <= x`)*
- **Step 3:** Draw the predicate.
  *(e.g., `T T T T F F F F`)*
- **Step 4:** Identify the boundary.
  *(e.g., `LAST TRUE`)*
- **Step 5:** Look at `mid`. Ask: Can `mid` be the answer?
  - If valid: search right for better → `low = mid + 1;`
  - If invalid: eliminate `mid` and right → `high = mid - 1;`
- **Step 6:** Choose a loop that guarantees progress.
  - FIRST TRUE $\to$ `while (low < high)`
  - LAST TRUE  $\to$ `while (low <= high)`
- **Step 7:** Ask what remains when the loop stops.
  - For FIRST TRUE: `low == high` $\to$ return `low`
  - For LAST TRUE: `low > high` $\to$ return `high`

---

# 19. Cheat Sheet

```text
                BINARY SEARCH
                     |
          +----------+----------+
          |                     |
      Exact Search        Boundary Search
                                |
                    +-----------+-----------+
                    |                       |
                FIRST TRUE              LAST TRUE
                    |                       |
             F F F T T T               T T T F F F
                    |                       |
             smallest valid             largest valid
                    |                       |
             valid → keep mid          valid → search right
             invalid → right           invalid → left
                    |                       |
             high = mid                low = mid + 1
             low = mid + 1             high = mid - 1
                    |                       |
             return low                return high
```

---

# 20. Current Code Conventions to Use

For interview preparation, don't learn every possible binary-search implementation. Use these two conventions first:

### FIRST TRUE
```java
int low = 0;
int high = n;

while (low < high) {
    int mid = low + (high - low) / 2;

    if (isValid(mid)) {
        high = mid;
    } else {
        low = mid + 1;
    }
}

return low;
```

### LAST TRUE
```java
int low = 0;
int high = n - 1;

while (low <= high) {
    int mid = low + (high - low) / 2;

    if (isValid(mid)) {
        low = mid + 1;
    } else {
        high = mid - 1;
    }
}

return high;
```

These are coding conventions, not the mental model. The mental model is:
> **Find the boundary of a monotonic predicate. At `mid`, decide whether `mid` can still be the answer. Keep it if it can; eliminate it if it cannot.**

---

# 21. Interview Checklist

Before coding:
- [ ] What exactly is the answer?
- [ ] Can I define `isValid(i)`?
- [ ] Is the predicate monotonic?
- [ ] Draw `F F F T T T` or `T T T F F F`.
- [ ] FIRST TRUE or LAST TRUE?
- [ ] If `mid` is valid, can `mid` itself be the answer?
- [ ] If yes, am I accidentally throwing it away?
- [ ] If no, am I actually eliminating it?
- [ ] Does every iteration shrink the search space?
- [ ] What should I return when the loop ends?
- [ ] Could arithmetic overflow?

---

# 22. Final Mental Model

You do not need a separate mental model for:
- Search Insert Position
- First Occurrence
- Lower Bound
- Upper Bound
- Integer Square Root
- Minimum Speed
- Minimum Capacity
- Maximum Feasible Value

Many of these reduce to the same idea:

```text
          MONOTONIC PREDICATE
                  |
          -------------------
          |                 |
      FIRST TRUE         LAST TRUE
          |                 |
   find boundary       find boundary
          |                 |
      keep mid if       keep searching
      it can answer     right if valid
```

The code may vary slightly depending on the invariant, but the reasoning stays the same:

> **Binary search = repeatedly eliminate half of the search space while preserving the possibility of the correct boundary.**

And the single question to remember is:

> **"Can `mid` still be the answer?"**
> - **Yes** $\to$ keep it.
> - **No** $\to$ eliminate it.
