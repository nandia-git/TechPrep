# Maximum Count of Positive Integer and Negative Integer (LeetCode 2529) — Dual Binary Search & Unified Lower Bound

> **Pattern:** `Pattern 02: Dual Boundary Queries (First True & Last True)`  
> **Curriculum Phase:** `Phase 2: Associated Practice`  
> **LeetCode #:** `LC 2529`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = nums.length - 1` |
| **2. Monotonic Predicate** | `Last Negative: nums[mid] < 0 (T T T [T] F F); First Positive: nums[mid] > 0 (F F F [T] T T)` |
| **3. Target Type** | **Dual Boundary (Last True & First True)** |
| **4. Boundary Invariant** | Find last index < 0 via Last True template; find first index > 0 via First True template. Count is max(negCount, posCount). |
| **5. Edge Cases & Hazards** | All zeroes, all positive, all negative, no zeroes. |

---

## ChatGPT Pattern Mastery Insight

> Mastering how to isolate clusters of duplicate boundary values (like zeros) using two complementary binary search calls.

---


## 1. Problem Statement

Given an array `nums` sorted in **non-decreasing order**, return the maximum between the number of **positive integers** and the number of **negative integers**.

* An integer $x$ is **positive** if $x > 0$.
* An integer $x$ is **negative** if $x < 0$.
* Note that `0` is **neither** positive nor negative.

---

### Examples

#### Example 1
```text
Input: nums = [-2, -1, -1, 1, 2, 3]
Output: 3
Explanation: 
There are 3 positive integers [1, 2, 3] and 3 negative integers [-2, -1, -1].
The maximum count is max(3, 3) = 3.
```

#### Example 2
```text
Input: nums = [-3, -2, -1, 0, 0, 1, 2]
Output: 3
Explanation: 
There are 2 positive integers [1, 2] and 3 negative integers [-3, -2, -1].
The maximum count is max(3, 2) = 3.
```

#### Example 3
```text
Input: nums = [5, 20, 66, 1314]
Output: 4
Explanation: 
There are 4 positive integers and 0 negative integers.
The maximum count is max(0, 4) = 4.
```

#### Example 4
```text
Input: nums = [0, 0, 0]
Output: 0
Explanation: No positive and no negative integers exist.
```

---

### Constraints
* $1 \le \text{nums.length} \le 2000$
* $-2000 \le \text{nums}[i] \le 2000$
* `nums` is sorted in non-decreasing order.

**Follow up:** Can you solve it in $O(\log n)$ time complexity?

---

# 2. Core Mental Model

Since `nums` is sorted, elements naturally divide into three contiguous zones:
$$[\underbrace{< 0}_{\text{Negatives}}, \quad \underbrace{0, \dots, 0}_{\text{Zeros (Neutral)}}, \quad \underbrace{> 0}_{\text{Positives}}]$$

```text
Index:      0     1     2     3     4     5     6
nums:    [ -3,   -2,   -1,    0,    0,    1,    2 ]
           └──────┬─────┘     └──┬──┘     └──┬──┘
              Negatives        Zeros      Positives
              (count = 3)    (ignored)   (count = 2)
```

To find the counts in $O(\log n)$ without scanning:
1. **Count of Negatives:**
   * All negative numbers are strictly $< 0$.
   * In a sorted integer array, negative numbers end right before the **first element $\ge 0$**.
   * Therefore, the index of the first element $\ge 0$ is **identically equal to the count of negative numbers**!
2. **Count of Positives:**
   * All positive numbers are integers $\ge 1$.
   * If we locate the **first element $\ge 1$** (say at index `firstPos`), the number of positive elements is simply:
     $$\text{posCount} = n - \text{firstPos}$$

---

### The "Aha!" Unified Insight: One Single Lower Bound Function

Instead of writing two different binary searches with different boundary rules, **both counts can be solved using one unified `lowerBound` function**:

$$\text{lowerBound}(\text{target}) = \text{first index } i \text{ where } \text{nums}[i] \ge \text{target}$$

1. First index $\ge 0 \implies \mathbf{\text{negCount} = \text{lowerBound}(0)}$
2. First index $\ge 1 \implies \mathbf{\text{posCount} = n - \text{lowerBound}(1)}$

```java
int negCount = lowerBound(nums, 0);
int posCount = nums.length - lowerBound(nums, 1);
return Math.max(negCount, posCount);
```

This solves the entire problem in $2 \times O(\log n) = O(\log n)$ with just **6 lines of clean code**!

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int maximumCount(int[] nums) {
        int negIndex = lastNeg(nums);
        int posIndex = firstPos(nums);

        int negCount = negIndex == -1 ? 0 : negIndex + 1;
        int posCount = posIndex == -1 ? 0 : nums.length - posIndex;

        return Math.max(negCount, posCount);
    }

    // LAST TRUE: nums[mid] < 0
    public int lastNeg(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < 0) low = mid + 1;
            else high = mid - 1;
        }

        return high;
    }

    // FIRST TRUE: nums[mid] > 0
    public int firstPos(int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] > 0) high = mid;
            else low = mid + 1;
        }
        if (nums[low] <= 0) return -1;
        return low;
    }
}
```

### Execution Mechanics & Invariants:
1. **`lastNeg` (LAST TRUE with `low <= high`):**
   * Predicate: `nums[mid] < 0`.
   * If `nums[mid] < 0`: valid negative; look further right $\implies low = mid + 1$.
   * If `nums[mid] >= 0`: non-negative; look left $\implies high = mid - 1$.
   * At loop termination, `high` points to the index of the last negative number.
   * If no negatives exist, `high` ends at `-1`.
   * Notice: `negIndex + 1` naturally produces $0$ when `negIndex = -1` (`-1 + 1 = 0`), so the ternary `negIndex == -1 ? 0 : negIndex + 1` is completely safe.
2. **`firstPos` (FIRST TRUE with `low < high`):**
   * Predicate: `nums[mid] > 0`.
   * If `nums[mid] > 0`: candidate positive; look left $\implies high = mid$.
   * If `nums[mid] <= 0`: not positive; look right $\implies low = mid + 1$.
   * Loop ends with `low == high`. The guard `if (nums[low] <= 0) return -1;` cleanly checks if any positive element actually existed in the array.

---

# 4. Subtle Pitfalls & Edge Cases

1. **The Neutral Zero (`0`) Trap:**
   * Zeros are neither positive nor negative.
   * Example: `nums = [-2, -1, 0, 0, 0, 1]`.
   * `negCount = 2`, `posCount = 1`, answer = `2`. The 3 zeros must be excluded from both counts.
2. **All Zeros (`[0, 0, 0]`):**
   * `negCount = 0`, `posCount = 0`, answer = `0`.
3. **All Negatives (`[-5, -3, -1]`):**
   * `negCount = 3`, `posCount = 0`, answer = `3`.
4. **All Positives (`[1, 2, 3]`):**
   * `negCount = 0`, `posCount = 3`, answer = `3`.
5. **Single Element Array:**
   * `[0]` $\implies 0$
   * `[-10]` $\implies 1$
   * `[10]` $\implies 1$

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Dual Binary Search (`lastNeg` + `firstPos`)
* **Time Complexity:** $O(\log n)$
* **Space Complexity:** $O(1)$
* Correctly decouples finding the last negative and the first positive.

---

### Approach 2: Unified Lower Bound ($O(\log n)$ Time, $O(1)$ Space — **Globally Optimal**)

A single reusable `lowerBound` helper function handles both boundaries cleanly:

```java
public int maximumCountUnified(int[] nums) {
    // 1. First index where nums[i] >= 0 is the count of negative numbers
    int negCount = lowerBound(nums, 0);

    // 2. First index where nums[i] >= 1 marks the start of positive numbers
    int posIndex = lowerBound(nums, 1);
    int posCount = nums.length - posIndex;

    return Math.max(negCount, posCount);
}

// Standard lower bound: returns first index where nums[i] >= target (in range [0, n])
private int lowerBound(int[] nums, int target) {
    int low = 0, high = nums.length - 1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (nums[mid] >= target) {
            high = mid - 1; // look left
        } else {
            low = mid + 1;  // look right
        }
    }
    return low; // low is in [0, nums.length]
}
```

```text
Trace for nums = [-3, -2, -1, 0, 0, 1, 2] (n = 7):
- lowerBound(0): first index >= 0 is index 3. -> negCount = 3.
- lowerBound(1): first index >= 1 is index 5. -> posCount = 7 - 5 = 2.
- return max(3, 2) = 3. (Fast and zero special case logic!)
```

---

### Approach 3: Linear Scan ($O(n)$ Time, $O(1)$ Space)

Scan the array once and count directly:

```java
public int maximumCountLinear(int[] nums) {
    int neg = 0, pos = 0;
    for (int num : nums) {
        if (num < 0) neg++;
        else if (num > 0) pos++;
    }
    return Math.max(neg, pos);
}
```
* **When to use:** When the array is unsorted, or when $n$ is very small ($n \le 2000$).

---

### Approach 4: Java Built-in `Arrays.binarySearch` ($O(\log n)$)

```java
public int maximumCountBuiltIn(int[] nums) {
    int idx0 = Arrays.binarySearch(nums, 0);
    // If 0 is found, we still need to find first 0; 
    // hence custom binary search (Approach 2) is preferred.
    return maximumCountUnified(nums);
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Unified Lower Bound** | $O(\log n)$ | $O(1)$ | **Single helper function**, no boundary edge cases | Requires understanding lower bound concept | **Best interview answer** |
| **2. User: Dual BS** | $O(\log n)$ | $O(1)$ | Independent logic for negative and positive | Two separate functions and ternary guards | Good practice for both BS patterns |
| **3. Linear Scan** | $O(n)$ | $O(1)$ | 5 lines of code, works on unsorted arrays | Ignores the sorted property ($O(n)$ vs $O(\log n)$) | When input is unsorted |

---

# 7. Interview Follow-Up Questions

### Q1: The problem has follow-up: "Can you solve it in $O(\log n)$ time?"
* **Answer:** Yes, via the **Unified Lower Bound** approach. By finding the lower bound of `0` (which gives the negative count) and the lower bound of `1` (which gives the start of positive numbers), we answer the problem in $2 \times O(\log n) = O(\log n)$ time and $O(1)$ space.

### Q2: What if $n = 10^{12}$ and the array is distributed across servers?
* **Answer:** Binary search requires only $\approx 40$ remote index lookups. You query the remote server for `nums[mid]` to determine the partition boundaries in milliseconds.
