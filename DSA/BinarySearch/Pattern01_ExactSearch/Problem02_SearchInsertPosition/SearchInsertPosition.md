# Binary Search — Lower Bound / Search Insert Position

> **Pattern:** `Pattern 01: Exact Search / Transition to Lower Bound`  
> **Curriculum Phase:** `Phase 1: Reboot — Classic Exact Search (Problem 02)`  
> **LeetCode #:** `LC 35`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = nums.length - 1 (Indices)` |
| **2. Monotonic Predicate** | `nums[mid] >= target (First True condition)` |
| **3. Target Type** | **First True / Lower Bound Transition** |
| **4. Boundary Invariant** | When nums[mid] < target, low = mid + 1. When nums[mid] >= target, high = mid - 1. When the loop terminates (low > high), low points exactly to the insertion position. |
| **5. Edge Cases & Hazards** | Target smaller than nums[0] (returns 0), target larger than nums[n-1] (returns n), target already in array. |

---

## ChatGPT Pattern Mastery Insight

> Connects exact match to boundary search. Proves that upon termination of while (low <= high), low points to the first element >= target.

---


## 1. The Core Problem

Given a sorted array and a `target`, find the position where the target should be inserted so that the array remains sorted.

Example:

```text
nums = [1, 3, 5, 6]
target = 4

Answer = 2

[1, 3, 5, 6]
      ↑
      4 should be inserted here
```

The most important observation is:

> **I am NOT necessarily searching for the target itself.**

I am searching for:

> **The first index where `nums[i] >= target`.**

This is called the **lower bound**.

---

# 2. Convert the Problem Into a Condition

The problem becomes:

```text
nums[i] < target      → INVALID
nums[i] >= target     → VALID
```

Because the array is sorted, all invalid elements come before all valid elements.

For example:

```text
nums = [1, 3, 5, 6, 8, 10]
target = 7
```

Think of it as:

```text
value:       1   3   5   6   8   10
condition:   F   F   F   F   T    T
                         ↑
                    first TRUE
```

So the real binary-search problem is:

> **Find the first TRUE.**

This is the most important mental model.

---

# 3. What Should I Do With `mid`?

Suppose:

```text
low = 0
high = 5
mid = 2
```

Now ask:

> **Can `mid` be the answer?**

There are only two possibilities.

---

## Case 1: `nums[mid] < target`

Example:

```text
nums[mid] = 5
target = 7
```

Then `mid` is definitely NOT the answer.

But because the array is sorted:

```text
everything before mid <= nums[mid] < target
```

Therefore everything from `0` through `mid` is impossible.

So eliminate all of it:

```java
low = mid + 1;
```

Mental reasoning:

> `mid` is definitely invalid → throw away `mid` and everything left of it.

---

## Case 2: `nums[mid] >= target`

Example:

```text
nums[mid] = 8
target = 7
```

Now `mid` **could** be the answer.

Maybe:

```text
[1, 3, 5, 6, 8, 10]
             ↑
             first >= 7
```

But maybe there is an earlier valid element:

```text
[1, 3, 5, 7, 8, 10]
          ↑  ↑
        answer mid
```

Therefore:

> I know `mid` is valid, but I don't know whether it is the FIRST valid element.

So I must NOT eliminate `mid`.

Therefore:

```java
high = mid;
```

Mental reasoning:

> `mid` might be the answer → keep `mid` in the search space and search to its left.

---

# 4. The Two Rules

Once the above reasoning is understood, the code almost writes itself:

```java
if (nums[mid] < target)
    low = mid + 1;
else
    high = mid;
```

Or mentally:

```text
mid is definitely NOT answer
        ↓
    low = mid + 1


mid MIGHT be answer
        ↓
     high = mid
```

### Important distinction

Do NOT blindly memorize:

```text
low = mid + 1
high = mid
```

Instead ask:

> **Can I prove that `mid` is NOT the answer?**

If yes:

```java
low = mid + 1;
```

If no:

> **Keep `mid`.**

```java
high = mid;
```

This principle generalizes to many binary-search problems.

---

# 5. Why Is `high = mid`, Not `mid - 1`?

This is one of the most important differences between normal binary search and boundary binary search.

Suppose:

```text
nums = [1, 3, 5, 6, 8]
target = 7
```

and:

```text
mid → 8
```

Since:

```text
8 >= 7
```

`mid` satisfies the condition.

But perhaps `8` is the first valid element.

Therefore:

```text
mid = possible answer
```

If I do:

```java
high = mid - 1;
```

I would throw away the answer!

So I do:

```java
high = mid;
```

I keep `mid`.

### Rule

> **If `mid` can still be the answer, never eliminate `mid`.**

---

# 6. What Does `[low, high]` Mean?

At every point, I am maintaining a search space:

```text
[ low ........ high ]
```

The answer is somewhere inside this range.

Every iteration should make this range smaller.

For example:

```text
[0 1 2 3 4 5 6]
    ↓
[3 4 5 6]
      ↓
[3 4]
      ↓
[4]
```

Eventually there is only one possible answer left.

That is:

```text
low == high
```

---

# 7. Why `while (low < high)`?

This becomes obvious if I think about what the search range means.

If:

```text
low < high
```

there are multiple possible positions.

Example:

```text
low = 2
high = 5

[2, 3, 4, 5]
```

There is still work to do.

But if:

```text
low == high
```

then:

```text
low = 3
high = 3
```

There is exactly ONE candidate left.

So there is nothing left to search.

Therefore:

```java
while (low < high)
```

means:

> **Keep searching while there is more than one possible answer.**

When:

```text
low == high
```

the search has converged to the answer.

---

# 8. Why Can This Loop Not Use `low <= high`?

You can use `low <= high` for a different style of binary search, usually when you're looking for an exact element.

For example:

```java
while (low <= high) {

    int mid = ...;

    if (nums[mid] == target)
        return mid;

    if (nums[mid] < target)
        low = mid + 1;
    else
        high = mid - 1;
}
```

Here, when `mid` is not the target, I eliminate `mid`.

Eventually I either:

1. find the target, or
2. the search space becomes empty.

---

But in lower-bound binary search, `mid` can remain a candidate.

When:

```java
nums[mid] >= target
```

I do:

```java
high = mid;
```

not:

```java
high = mid - 1;
```

So the search intentionally converges to:

```text
low == high
```

rather than becoming:

```text
low > high
```

Therefore:

```java
while (low < high)
```

is natural for this formulation.

---

# 9. Why Do I Return `low`?

When the loop ends:

```text
low == high
```

So technically, both work:

```java
return low;
```

and:

```java
return high;
```

because:

```text
low == high
```

The reason we conventionally return `low` is that we are looking for the **leftmost/first valid position**.

Think:

```text
INVALID INVALID INVALID VALID VALID
                      ↑
                    low/high
```

When the search converges, the remaining position is the first valid position.

So:

```java
return low;
```

---

# 10. The Stronger Mental Invariant

A very useful way to reason about the algorithm is:

> **Everything before `low` is definitely invalid.**

Meaning:

```text
i < low
→ nums[i] < target
```

And:

> **`high` is the left boundary of the remaining possible answer region.**

So conceptually:

```text
        definitely      possible answers
          invalid
             ↓
[ X X X X | ? ? ? ? ]
           ↑       ↑
          low     high
```

Every iteration moves the boundary.

### If `nums[mid] < target`

We discover:

```text
mid is invalid
```

and because everything before `mid` is also invalid:

```java
low = mid + 1;
```

### If `nums[mid] >= target`

We discover:

```text
mid is valid
```

and it might be the FIRST valid position:

```java
high = mid;
```

Eventually:

```text
[ X X X X | ? ]
             ↑
          low == high
```

That `?` is the answer.

---

# 11. Why `high = nums.length`?

This is the subtle but powerful improvement.

The answer is a **position**, not necessarily an existing array index.

Consider:

```text
nums = [1, 3, 5, 6]
target = 10
```

The answer is:

```text
4
```

But:

```text
nums[4]
```

does not exist.

Why is the answer 4?

Because 4 represents:

```text
[1, 3, 5, 6, 10]
          ↑
        insert
```

So there are actually `n + 1` possible insertion positions.

For an array of length 4:

```text
positions:

  0   1   2   3   4
  ↓   ↓   ↓   ↓   ↓
 [1] [3] [5] [6]
```

Possible insertion positions are:

```text
0, 1, 2, 3, 4
```

Therefore the answer can legitimately be:

```text
nums.length
```

---

# 12. This Eliminates Boundary Checks

My original solution had:

```java
if (nums[0] > target)
    return 0;

if (nums[nums.length - 1] < target)
    return nums.length;
```

Why?

Because I was restricting:

```text
high = nums.length - 1
```

to actual array indices.

But the answer can be:

```text
nums.length
```

So I had to handle that separately.

Instead, I can make the search space include that position from the beginning:

```java
high = nums.length;
```

Now my search space represents **possible answer positions**, not just existing elements.

---

# 13. The Canonical Lower-Bound Code

```java
class Solution {
    public int searchInsert(int[] nums, int target) {

        int low = 0;
        int high = nums.length;

        while (low < high) {

            int mid = low + (high - low) / 2;

            if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return low;
    }
}
```

---

# 14. Why Is `nums[mid]` Safe When `high = nums.length`?

This initially looks scary:

```java
high = nums.length;
```

because:

```text
nums.length
```

is not a valid index.

But we NEVER access:

```java
nums[high]
```

We only access:

```java
nums[mid]
```

And because:

```text
low < high
```

we know:

```text
mid < high
```

Therefore:

```text
mid < nums.length
```

So:

```java
nums[mid]
```

is always a valid array access.

The value `nums.length` is being used as a **boundary/position**, not as an array index.

---

# 15. Example: Target Smaller Than Everything

```text
nums = [1, 3, 5, 6]
target = 0
```

Initial:

```text
low = 0
high = 4
```

Eventually:

```text
low = 0
high = 0
```

Return:

```text
0
```

Meaning:

```text
[0, 1, 3, 5, 6]
 ↑
insert here
```

---

# 16. Example: Target Exists

```text
nums = [1, 3, 5, 6]
target = 5
```

The answer should be:

```text
2
```

The algorithm finds the first position where:

```text
nums[i] >= 5
```

which is:

```text
index 2
```

Notice something important:

> **It doesn't actually need a special `nums[mid] == target` condition.**

Why?

Because equality is already covered by:

```java
nums[mid] >= target
```

So equality means:

```java
high = mid;
```

and the algorithm keeps searching LEFT to make sure there isn't an earlier occurrence.

---

# 17. Example: Target Is Between Two Values

```text
nums = [1, 3, 5, 6]
target = 4
```

Condition:

```text
1 < 4  → F
3 < 4  → F
5 >=4  → T
6 >=4  → T
```

Therefore:

```text
F F T T
    ↑
answer = 2
```

Return:

```text
2
```

---

# 18. Example: Target Is Greater Than Everything

```text
nums = [1, 3, 5, 6]
target = 10
```

Condition:

```text
F F F F
```

There is no existing valid element.

But there is still a valid **insertion position**:

```text
0  1  2  3  4
↓  ↓  ↓  ↓  ↓
1  3  5  6
            ↑
          answer
```

So answer:

```text
4 = nums.length
```

This is why using:

```java
high = nums.length;
```

is elegant.

---

# 19. Why the Algorithm Is Guaranteed to Terminate

At every iteration, the search space shrinks.

### Case 1

```java
low = mid + 1;
```

Since:

```text
mid >= low
```

new `low` is strictly greater than old `low`.

So the range shrinks.

### Case 2

```java
high = mid;
```

Because:

```text
mid < high
```

new `high` is strictly smaller than old `high`.

So the range shrinks.

Eventually:

```text
low == high
```

and the loop stops.

---

# 20. The Most Important Difference: `mid + 1` vs `mid`

Remember this question:

> **Can `mid` still be the answer?**

### No

```java
low = mid + 1;
```

Because I can safely eliminate `mid`.

### Yes

```java
high = mid;
```

Because I must retain `mid`.

This single question is often enough to derive the binary-search boundaries instead of memorizing them.

---

# 21. General Pattern: "Find First Valid"

This problem is one instance of a much bigger pattern.

Whenever a sorted array gives you something like:

```text
FALSE FALSE FALSE FALSE TRUE TRUE TRUE
```

and asks:

> **Find the first TRUE**

you can use:

```java
int low = 0;
int high = n;

while (low < high) {

    int mid = low + (high - low) / 2;

    if (condition(mid) == false) {
        low = mid + 1;
    } else {
        high = mid;
    }
}

return low;
```

For Search Insert Position:

```java
condition(i) = nums[i] >= target
```

So:

```java
if (nums[mid] < target)
    low = mid + 1;
else
    high = mid;
```

---

# 22. Mental Process to Reconstruct the Code From Scratch

Three months from now, don't try to remember the code.

Instead, ask these questions:

### Q1. What exactly am I looking for?

```text
First index where nums[i] >= target
```

### Q2. Can I convert this into TRUE/FALSE?

```text
nums[i] < target  → FALSE
nums[i] >= target → TRUE
```

So:

```text
FALSE FALSE FALSE TRUE TRUE
```

I need the **first TRUE**.

### Q3. What if `mid` is FALSE?

```text
mid cannot be answer
everything left also cannot be answer
```

Therefore:

```java
low = mid + 1;
```

### Q4. What if `mid` is TRUE?

```text
mid might be the first TRUE
```

Therefore:

```java
high = mid;
```

### Q5. When am I done?

When only one candidate remains:

```text
low == high
```

Therefore:

```java
while (low < high)
```

### Q6. What do I return?

The remaining candidate:

```java
return low;
```

### Q7. Could the answer be after the last array element?

Yes.

Therefore allow:

```java
high = nums.length;
```

instead of:

```java
high = nums.length - 1;
```

---

# 23. One-Line Memory Trick

For **first valid / lower bound**:

> **If `mid` is invalid, jump over it. If `mid` is valid, keep it. Keep shrinking until only one position remains.**

Code:

```java
if (invalid(mid))
    low = mid + 1;
else
    high = mid;
```

Then:

```java
return low;
```

---

# 24. Final Template to Remember

```java
int low = 0;
int high = nums.length;

while (low < high) {

    int mid = low + (high - low) / 2;

    if (nums[mid] < target) {
        low = mid + 1;     // mid definitely cannot be answer
    } else {
        high = mid;        // mid might be answer, so keep it
    }
}

return low;                // first index where nums[i] >= target
```

## Complexity

```text
Time:  O(log n)
Space: O(1)
```

---

# 25. The Deeper Lesson

The important thing isn't memorizing this code.

The real skill is learning to derive binary search from **what you can eliminate**.

When you reach a `mid`, ask:

> **"What have I proved about `mid`?"**

If you've proved:

> `mid` cannot possibly be the answer

then remove it:

```java
mid + 1
```

If you've proved:

> `mid` satisfies the condition, but it might be the answer

then keep it:

```java
high = mid
```

And if your goal is a boundary:

> **Stop when the search space contains exactly one possible position.**

That is the intuition behind **lower-bound binary search**.
