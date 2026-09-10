# Kth Missing Positive Number (LeetCode 1539) — Binary Search, Linear Shifting & Counting

> **Pattern:** `Pattern 02: First True on Monotonic Missing Count`  
> **Curriculum Phase:** `Phase 2: Associated Practice`  
> **LeetCode #:** `LC 1539`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = arr.length - 1` |
| **2. Monotonic Predicate** | `arr[mid] - mid - 1 >= k (F F F [T] T T)` |
| **3. Target Type** | **First True** |
| **4. Boundary Invariant** | If missing count >= k, high = mid. Else low = mid + 1. Mathematical formula gives answer: low + k. |
| **5. Edge Cases & Hazards** | Missing number is before arr[0], missing number is beyond arr[n-1]. |

---

## ChatGPT Pattern Mastery Insight

> Key insight: arr[mid] - (mid + 1) is strictly monotonic. We binary search the missing count function, not the array values directly.

---


## 1. Problem Statement

Given an array `arr` of positive integers sorted in a **strictly increasing order**, and an integer `k`.

Return the $k^{\text{th}}$ **positive integer** that is missing from this array.

---

### Examples

#### Example 1
```text
Input: arr = [2, 3, 4, 7, 11], k = 5
Output: 9
Explanation: 
The complete sequence of positive integers is: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, ...]
The missing positive integers are: [1, 5, 6, 8, 9, 10, 12, 13, ...]
The 1st missing is 1.
The 2nd missing is 5.
The 3rd missing is 6.
The 4th missing is 8.
The 5th missing is 9.
Hence, return 9.
```

#### Example 2
```text
Input: arr = [1, 2, 3, 4], k = 2
Output: 6
Explanation: 
The missing integers are: [5, 6, 7, ...]
The 2nd missing integer is 6.
```

#### Example 3
```text
Input: arr = [5, 6, 7, 8, 9], k = 3
Output: 3
Explanation: 
The missing integers are: [1, 2, 3, 4, 10, 11, ...]
The 3rd missing integer is 3.
```

---

### Constraints
* $1 \le \text{arr.length} \le 1000$
* $1 \le \text{arr}[i] \le 1000$
* $1 \le k \le 1000$
* `arr[i] < arr[j]` for all $1 \le i < j \le \text{arr.length}$ (strictly increasing).

---

# 2. Core Mental Model: Monotonic Missing Count

### Step 1: How Many Numbers Are Missing Up To Index $i$?
In a complete, unbroken sequence of positive integers:
* At index `0`, the value should be `1`.
* At index `1`, the value should be `2`.
* At index `i` (0-indexed), the expected value without any missing numbers is **`i + 1`**.

Since the array actually contains `arr[i]`, the count of missing positive numbers up to index `i` is:
$$\text{missing}(i) = \text{arr}[i] - (i + 1) = \text{arr}[i] - i - 1$$

Let's compute this function for Example 1: `arr = [2, 3, 4, 7, 11]`:

| Index $i$ | Actual Value $\text{arr}[i]$ | Expected Value $(i + 1)$ | Missing Count $\text{arr}[i] - i - 1$ | Missing Numbers so far |
| :---: | :---: | :---: | :---: | :--- |
| `0` | `2` | `1` | $2 - 0 - 1 = \mathbf{1}$ | `{1}` |
| `1` | `3` | `2` | $3 - 1 - 1 = \mathbf{1}$ | `{1}` |
| `2` | `4` | `3` | $4 - 2 - 1 = \mathbf{1}$ | `{1}` |
| `3` | `7` | `4` | $7 - 3 - 1 = \mathbf{3}$ | `{1, 5, 6}` |
| `4` | `11` | `5` | $11 - 4 - 1 = \mathbf{6}$ | `{1, 5, 6, 8, 9, 10}` |

### Step 2: Monotonicity
Notice the sequence of missing counts:
$$[1, \; 1, \; 1, \; 3, \; 6]$$
Because `arr` is strictly increasing ($\text{arr}[i+1] > \text{arr}[i]$), the quantity $\text{arr}[i] - i - 1$ is **monotonically non-decreasing**:
$$\text{missing}(i+1) \ge \text{missing}(i)$$

This monotonic property guarantees that we can **binary search** for the target $k$!

---

### Step 3: The Magical Mathematical Cancellation ($low + k$)

When we binary search using the standard template:
```java
int low = 0, high = arr.length - 1;
while (low <= high) {
    int mid = low + (high - low) / 2;
    if (arr[mid] - mid - 1 < k) {
        low = mid + 1;
    } else {
        high = mid - 1;
    }
}
```

At loop termination (`low = high + 1`):
* `high` is the index of the **largest element with strictly fewer than $k$ missing numbers**.
* At `arr[high]`, the total number of missing elements is $\text{missing}(high) = \text{arr}[high] - high - 1$.
* To reach the $k^{\text{th}}$ missing number, how many more missing numbers do we need beyond $\text{arr}[high]$?
  $$\text{moreNeeded} = k - (\text{arr}[high] - high - 1)$$
* Therefore, the $k^{\text{th}}$ missing number is:
  $$\text{Answer} = \text{arr}[high] + \text{moreNeeded}$$
  $$\text{Answer} = \text{arr}[high] + k - (\text{arr}[high] - high - 1)$$
  $$\text{Answer} = \text{arr}[high] + k - \text{arr}[high] + high + 1$$
  $$\mathbf{\text{Answer} = high + 1 + k = low + k}$$

> [!TIP]
> **The Cancellation Insight:** $\text{arr}[high]$ **completely cancels out**!  
> The $k^{\text{th}}$ missing number is simply **`low + k`** (or `high + 1 + k`).  
> This single formula works seamlessly for **all cases**, even if the $k^{\text{th}}$ missing number lies before `arr[0]` or after `arr[n - 1]`.

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int findKthPositive(int[] arr, int k) {
        int low = 0;
        int high = arr.length - 1;

        // first true F F F T T (arr[mid] - mid - 1 >= k)
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] - mid - 1 >= k) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }

        int numberOfMissingAtHigh = arr[low] - low - 1;
        int diff = numberOfMissingAtHigh - k;
        if (numberOfMissingAtHigh < k) return arr[low] - diff;
        return arr[low] - diff - 1;
    }
}
```

### Analysis of User's Solution Mechanics:
1. **Loop Condition (`low < high`):**
   * Uses the **FIRST TRUE** template searching for the first index where $\text{missing} \ge k$.
   * When loop ends with `low == high`:
     * If even the last element has $\text{missing}(n-1) < k$, `low` will stop at $n - 1$, but `numberOfMissingAtHigh < k`.
2. **The `diff` Branching:**
   * User defines: `diff = numberOfMissingAtHigh - k = (arr[low] - low - 1) - k`.
   * **Case A: `numberOfMissingAtHigh < k`** (Target $k$ is beyond `arr[low]`):
     $$\text{return } arr[low] - diff = arr[low] - (arr[low] - low - 1 - k) = \mathbf{low + 1 + k}$$
     *(Note: since $low = n - 1$, this equals $n + k$, which is correct!)*
   * **Case B: `numberOfMissingAtHigh >= k`** (Target $k$ is at or before `arr[low]`):
     $$\text{return } arr[low] - diff - 1 = arr[low] - (arr[low] - low - 1 - k) - 1 = \mathbf{low + k}$$
3. **Verdict on User's Code:**
   * Mathematically sound! It accurately recovers the missing offset.
   * However, switching to the standard closed-interval `low <= high` eliminates the post-processing branching entirely, simplifying the return to just **`low + k`**.

---

# 4. Subtle Pitfalls & Edge Cases

1. **$k^{\text{th}}$ Missing is BEFORE `arr[0]` ($k < arr[0]$):**
   * Example: `arr = [5, 6, 7]`, `k = 2`.
   * The missing numbers are `[1, 2, 3, 4]`. The 2nd missing is `2`.
   * With `low <= high`: `arr[0] - 0 - 1 = 4 >= 2` $\implies high = -1$.
   * Loop ends with `low = 0`.
   * Result: `low + k = 0 + 2 = 2`. Correct!
2. **$k^{\text{th}}$ Missing is AFTER `arr[n - 1]`:**
   * Example: `arr = [1, 2, 3]`, `k = 2`.
   * Missing numbers are `[4, 5, 6, ...]`. The 2nd missing is `5`.
   * For all indices, `arr[mid] - mid - 1 = 0 < 2` $\implies low = 3$.
   * Result: `low + k = 3 + 2 = 5`. Correct!
3. **Consecutive Array with No Gaps (`arr = [1, 2, 3, 4, 5]`):**
   * Missing count is `0` everywhere. `low` ends at `n = 5`.
   * Result: `5 + k`. Correct!
4. **$k = 1$ (Find First Missing):**
   * If `arr[0] > 1`, returns `1`.
   * If `arr[0] == 1`, finds the first gap or returns `n + 1`.

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Binary Search (`low < high` + Difference Offset)
* **Time Complexity:** $O(\log n)$
* **Space Complexity:** $O(1)$
* First-true binary search template with conditional post-processing.

---

### Approach 2: Clean Standard Binary Search ($O(\log n)$ — **Globally Optimal**)

The cleanest and most elegant formulation using the $low + k$ cancellation:

```java
public int findKthPositiveOptimalBS(int[] arr, int k) {
    int low = 0;
    int high = arr.length - 1;

    // Search for the last index where missing(mid) < k
    while (low <= high) {
        int mid = low + (high - low) / 2;
        int missing = arr[mid] - mid - 1;

        if (missing < k) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }

    // At termination, high is the partition point:
    // ans = arr[high] + (k - missing(high)) = high + 1 + k = low + k
    return low + k;
}
```

---

### Approach 3: Linear Shifting Scan ($O(n)$ Time, $O(1)$ Space — Brilliant Interview Trick!)

Suppose there were **no** numbers in `arr`. Then the $k^{\text{th}}$ missing number would simply be **$k$**.  
Now, as we scan `arr`:
* If we see a number $a \le k$, that number takes up one of the slots that was previously missing.
* This **pushes** the $k^{\text{th}}$ missing number to the right by $1$ ($k = k + 1$)!
* As soon as we see a number $a > k$, it cannot push $k$ anymore, so we stop and return $k$.

```java
public int findKthPositiveLinear(int[] arr, int k) {
    for (int a : arr) {
        if (a <= k) {
            k++; // The presence of 'a' pushes the k-th missing number by 1
        } else {
            break; // No further element can affect k
        }
    }
    return k;
}
```

```text
Trace for arr = [2, 3, 4, 7, 11], k = 5:
- Start: k = 5
- a = 2: 2 <= 5 -> k becomes 6
- a = 3: 3 <= 6 -> k becomes 7
- a = 4: 4 <= 7 -> k becomes 8
- a = 7: 7 <= 8 -> k becomes 9
- a = 11: 11 > 9 -> break!
Result: 9. (Exact answer in 5 comparisons!)
```

---

### Approach 4: User's Commented Frequency Array ($O(n + \max(arr) + k)$ Time, $O(\max(arr))$ Space)

Mark seen numbers in a boolean/frequency array up to size 2001, then count missing numbers:

```java
public int findKthPositiveFrequencyArray(int[] arr, int k) {
    boolean[] present = new boolean[2005]; // max constraint arr[i] <= 1000, k <= 1000
    for (int a : arr) {
        if (a < present.length) {
            present[a] = true;
        }
    }

    int missingCount = 0;
    for (int i = 1; i < present.length; i++) {
        if (!present[i]) {
            missingCount++;
            if (missingCount == k) {
                return i;
            }
        }
    }

    return present.length + (k - missingCount) - 1;
}
```

---

### Approach 5: Hash Set ($O(n + k)$ Time, $O(n)$ Space)

Insert all elements into a `HashSet`, then count from $1, 2, 3, \dots$ until $k$ missing numbers are found:

```java
public int findKthPositiveHashSet(int[] arr, int k) {
    Set<Integer> set = new HashSet<>();
    for (int a : arr) set.add(a);

    int curr = 1;
    while (k > 0) {
        if (!set.contains(curr)) {
            k--;
            if (k == 0) return curr;
        }
        curr++;
    }
    return -1;
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Clean Binary Search** | $O(\log n)$ | $O(1)$ | **Globally optimal**, elegant $low + k$ formula | Requires understanding monotonic cancellation | **Top interview solution** |
| **2. User's BS (`low < high`)** | $O(\log n)$ | $O(1)$ | Logarithmic time, first-true pattern | Post-processing `if` checks needed | Valid BS alternative |
| **3. Linear Shifting Scan** | $O(n)$ | $O(1)$ | 4 lines of code, incredibly intuitive | Linear scan rather than logarithmic | Quick and clever code |
| **4. Frequency Array** | $O(n + M)$ | $O(M)$ | Straightforward simulation | Requires bound on array values | Small value constraints |
| **5. Hash Set** | $O(n + k)$ | $O(n)$ | Simple to write | Extra heap allocation | Quick prototyping |

---

# 7. Interview Follow-Up Questions

### Q1: What if $n = 10^9$ and the array is stored on disk or cannot be scanned sequentially?
* **Answer:** Binary search takes only $\log_2(10^9) \approx 30$ disk block reads. Since the formula depends only on index access `arr[mid]`, it works seamlessly on random-access storage.

### Q2: What if $k = 10^{14}$ (a massive 64-bit integer)?
* **Answer:** The linear scan $O(n)$ would take billions of iterations or fail. The binary search approach still takes $O(\log n)$ using `long` arithmetic: `(long) arr[mid] - mid - 1 < k` and returns `(long) low + k`.
