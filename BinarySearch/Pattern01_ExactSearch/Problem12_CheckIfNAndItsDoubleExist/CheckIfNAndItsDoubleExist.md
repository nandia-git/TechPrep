# Check If N and Its Double Exist (LeetCode 1346) — Binary Search, Hash Table & Two Pointers

> **Pattern:** `Pattern 01: Exact Lookup with Index Collision Avoidance`  
> **Curriculum Phase:** `Phase 1: Associated Practice`  
> **LeetCode #:** `LC 1346`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = arr.length - 1 (Sorted array)` |
| **2. Monotonic Predicate** | `arr[mid] == 2 * target with mid != original_index` |
| **3. Target Type** | **Exact Match** |
| **4. Boundary Invariant** | Sort array; binary search for 2x and ensure the returned index is not equal to i. |
| **5. Edge Cases & Hazards** | Zeroes (0 * 2 = 0, must not match the same index), negative numbers. |

---

## ChatGPT Pattern Mastery Insight

> Classic interview trap: self-matching when testing relationships like 2 * val = val.

---


## 1. Problem Statement

Given an array `arr` of integers, check if there exist two indices `i` and `j` such that:
* `i != j`
* `0 <= i, j < arr.length`
* `arr[i] == 2 * arr[j]`

Return `true` if such indices exist, otherwise return `false`.

---

### Examples

#### Example 1
```text
Input: arr = [10, 2, 5, 3]
Output: true
Explanation: For i = 0 and j = 2, arr[i] == 10 and arr[j] == 5, so arr[0] == 2 * arr[2] (10 == 2 * 5).
```

#### Example 2
```text
Input: arr = [3, 1, 7, 11]
Output: false
Explanation: There is no i and j that satisfy the conditions.
```

#### Example 3
```text
Input: arr = [0, 0]
Output: true
Explanation: For i = 0 and j = 1, arr[i] == 0 and arr[j] == 0, and arr[0] == 2 * arr[1] (0 == 2 * 0) with i != j.
```

#### Example 4
```text
Input: arr = [-2, 0, 10, -19, 4, 6, -8]
Output: false
Explanation: 
- 2 * (-2) = -4 (not in array)
- 2 * 0 = 0 (only one 0 exists, cannot match self)
- 2 * 10 = 20 (not in array)
- 2 * (-19) = -38 (not in array)
- 2 * 4 = 8 (not in array)
- 2 * 6 = 12 (not in array)
- 2 * (-8) = -16 (not in array)
No valid pair exists.
```

---

### Constraints
* $2 \le \text{arr.length} \le 500$
* $-10^3 \le \text{arr}[i] \le 10^3$

---

# 2. Core Mental Model

The task requires finding a pair $(x, y)$ such that $x = 2y$ where $x$ and $y$ come from **different indices** ($i \ne j$).

For any given number $a = arr[i]$, we want to know if target $T = 2a$ exists elsewhere in the array:

```text
       Element arr[i] = a
               │
      Search for Target:
           T = 2 * a
               │
    ┌──────────┴──────────┐
  Found at j != i?      Not Found?
    │                     │
  return true        Continue searching
```

### Why Sorting Enables Binary Search
Sorting the array takes $O(n \log n)$. Once sorted in non-decreasing order:
$$\text{arr}[0] \le \text{arr}[1] \le \dots \le \text{arr}[n - 1]$$
Any query for target $T = 2 \times arr[i]$ can be answered in $O(\log n)$ using standard binary search.

```text
Sorted arr:   [-8,  -4,  -2,   0,   3,   5,  10]
Query for 5:  2 * 5 = 10
Binary Search locates 10 at index 6 -> return true!
```

### The Zero Trap ($0 \times 2 = 0$)
The critical edge case is `0`:
* $2 \times 0 = 0$.
* If the array only contains a **single zero** (e.g. `[4, -2, 0, 7]`), searching for $2 \times 0$ will find the exact same zero at index $i$.
* We **must not** match an element with itself ($i \ne j$).
* To be valid, there must be **at least two zeros** in the array.

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public boolean checkIfExist(int[] arr) {
        Arrays.sort(arr);
        for (int i = 0; i < arr.length; i++) {
            int a = arr[i];
            int val = doubleExist(2 * a, arr);
            if (val != -1 && val != i) return true;
        }
        return false;
    }

    public int doubleExist(int x, int[] arr) {
        int low = 0;
        int high = arr.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] == x) return mid;
            else if (arr[mid] > x) high = mid - 1;
            else low = mid + 1;
        }
        return -1;
    }
}
```

### Execution Mechanics & Invariants:
1. **`Arrays.sort(arr)`:** Reorders elements in non-decreasing order in $O(n \log n)$ time.
2. **The Search Loop:** For each index `i`:
   * Calculate target `2 * a`.
   * Call `doubleExist(2 * a, arr)` which returns the index of the target if found, or `-1` if absent.
3. **The Disjoint Index Check (`val != -1 && val != i`):**
   * If `val != -1`: the value $2a$ exists in the array.
   * If `val != i`: the matched element is at a distinct index ($j \ne i$).
4. **How it solves the Double-Zero case:**
   * Suppose `arr = [0, 0]`. After sorting, `arr[0] = 0, arr[1] = 0`.
   * When `i = 0`: `doubleExist(0, arr)` binary searches and might return index `0`. The check `val != i` ($0 \ne 0$) fails.
   * When `i = 1`: `doubleExist(0, arr)` binary searches and returns index `0`. Now `val = 0` and `i = 1`. The condition `val != -1 && val != i` ($0 \ne 1$) **succeeds** and returns `true`!

---

# 4. Subtle Pitfalls & Edge Cases

1. **Negative Numbers Ordering:**
   * When negative numbers are doubled, their absolute magnitude increases, making them **smaller**:
     $$-4 \times 2 = -8 \quad (-8 < -4)$$
   * Because `Arrays.sort()` places smaller numbers to the left (e.g. `[-8, -4, 0, 2]`), binary search naturally works in both directions without any special branches.
2. **Integer Overflow:**
   * In this problem, $|arr[i]| \le 10^3$, so $2 \times a \in [-2000, 2000]$, which comfortably fits in standard 32-bit signed integer (`int`).
   * In a generalized interview setting where $arr[i] \approx 2 \times 10^9$, `2 * a` will overflow 32-bit integers. One should either cast to `(long) 2 * a` or search for $a / 2$ when $a$ is even.
3. **Searching for $2a$ vs $a / 2$:**
   * If searching for $2a$, target is always an integer.
   * If searching for $a / 2$, $a$ **must be even** (`a % 2 == 0`). For odd numbers (e.g., $7$), $7 / 2 = 3$ via integer division, but $3 \times 2 = 6 \ne 7$.

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Binary Search ($O(n \log n)$ Time, $O(1)$ Auxiliary Space)
* Sort array: $O(n \log n)$.
* $n$ binary searches of cost $O(\log n)$: $O(n \log n)$.
* Total Time: $O(n \log n)$.
* Space: $O(1)$ auxiliary (or $O(\log n)$ recursion stack for QuickSort).

---

### Approach 2: Single-Pass Hash Set ($O(n)$ Time, $O(n)$ Space) — **Globally Optimal**

Instead of sorting, maintain a `HashSet` of elements seen so far. For each number `x`, check if either of the following was already seen:
1. $2x$ (we previously saw double of $x$)
2. $x / 2$ (if $x$ is even, we previously saw half of $x$)

```java
public boolean checkIfExistHashSet(int[] arr) {
    Set<Integer> seen = new HashSet<>();
    for (int num : arr) {
        if (seen.contains(2 * num) || (num % 2 == 0 && seen.contains(num / 2))) {
            return true;
        }
        seen.add(num);
    }
    return false;
}
```
* **Why this is optimal:**
  * Runs in a single pass of $O(n)$ time.
  * Solves the zero trap naturally: if `num = 0`, it checks if `0` is already in `seen`. If there's only one `0`, it hasn't been added yet, so it won't match self. If a second `0` arrives, `seen.contains(0)` returns `true`!

---

### Approach 3: Direct Array / Frequency Table ($O(n)$ Time, $O(1)$ Space)

Since $-1000 \le arr[i] \le 1000$, the range of values is small (2001 possible values). We can map values directly into a fixed-size frequency array using an offset of $+1000$:

```java
public boolean checkIfExistFrequencyArray(int[] arr) {
    int[] count = new int[2001]; // offset +1000 to map [-1000, 1000] to [0, 2000]

    for (int x : arr) {
        count[x + 1000]++;
    }

    for (int x : arr) {
        if (x == 0) {
            if (count[1000] >= 2) return true; // at least two zeros
        } else if (x >= -500 && x <= 500) {
            int target = 2 * x;
            if (count[target + 1000] > 0) return true;
        }
    }
    return false;
}
```
* **Performance:** $0$ ms runtime on LeetCode. Zero hashing overhead.

---

### Approach 4: Two Pointers on Sorted Array ($O(n \log n)$ Time, $O(1)$ Space)

After sorting, we can use two pointers instead of binary search. Because negatives behave in reverse ($2x < x$ for $x < 0$, but $2x > x$ for $x > 0$), we can handle positive and negative parts, or simply run two pointers:

```java
public boolean checkIfExistTwoPointers(int[] arr) {
    Arrays.sort(arr);

    for (int i = 0; i < arr.length; i++) {
        int target = 2 * arr[i];
        int left = 0, right = arr.length - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (arr[mid] == target && mid != i) return true;
            if (arr[mid] < target) left = mid + 1;
            else right = mid - 1;
        }
    }
    return false;
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: BS + Sort** | $O(n \log n)$ | $O(1)$ | Simple, clean, uses binary search | Slower than $O(n)$ | When array must remain sorted or $O(1)$ memory is required |
| **2. Single-Pass HashSet** | $O(n)$ | $O(n)$ | **Globally optimal time**, elegant zero handling | $O(n)$ memory overhead | **Standard best interview solution** |
| **3. Frequency Array** | $O(n)$ | $O(1)$ (2001 ints) | Fastest possible (0ms), cache-friendly | Only works when range of values is bounded | Competitive programming with small value constraints |
| **4. Brute Force $O(n^2)$** | $O(n^2)$ | $O(1)$ | Trivial to write | Inefficient on large inputs | Quick baseline verification |

---

# 7. Interview Follow-Up Questions

### Q1: What if the array is read-only and no extra space is allowed ($O(1)$ auxiliary space)?
* **Answer:** Since we cannot modify/sort the array in-place and cannot allocate a HashSet, we must use the Brute Force nested loops ($O(n^2)$ time, $O(1)$ space):
  ```java
  for (int i = 0; i < arr.length; i++) {
      for (int j = 0; j < arr.length; j++) {
          if (i != j && arr[i] == 2 * arr[j]) return true;
      }
  }
  ```

### Q2: What if elements can be as large as $10^{18}$ (64-bit numbers)?
* **Answer:** `2 * arr[i]` can overflow even `long`. In that case:
  1. Check for multiplication overflow: `if (arr[i] > Long.MAX_VALUE / 2 || arr[i] < Long.MIN_VALUE / 2)` skip searching for $2x$.
  2. Or search for $y = x / 2$ whenever $x$ is even (`x % 2 == 0`), which **never overflows**.

### Q3: What if data is arriving as an infinite data stream?
* **Answer:** Approach 2 (Single-pass HashSet) naturally supports streaming. For every arriving integer, check if `seen.contains(2 * num)` or `(num % 2 == 0 && seen.contains(num / 2))`. If yes, emit match; otherwise add to set.
