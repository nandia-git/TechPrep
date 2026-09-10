# Find the Distance Value Between Two Arrays (LeetCode 1385) — Binary Search, Two Pointers & Prefix Sums

> **Pattern:** `Pattern 02: Range Boundary Search`  
> **Curriculum Phase:** `Phase 2: Associated Practice`  
> **LeetCode #:** `LC 1385`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `Sorted arr2 (Indices 0 to arr2.length - 1)` |
| **2. Monotonic Predicate** | `Does any element exist in range [val - d, val + d]?` |
| **3. Target Type** | **Boundary Search / Range Containment** |
| **4. Boundary Invariant** | Binary search for the closest element or lower bound of val - d, check if it falls within val + d. |
| **5. Edge Cases & Hazards** | All elements outside distance threshold, negative values, duplicate elements in arr2. |

---

## ChatGPT Pattern Mastery Insight

> Using binary search to perform O(log m) range membership queries.

---


## 1. Problem Statement

Given two integer arrays `arr1` and `arr2`, and the integer `d`, return the **distance value** between the two arrays.

The **distance value** is defined as the number of elements `arr1[i]` such that there is **not** any element `arr2[j]` where:
$$|arr1[i] - arr2[j]| \le d$$

Equivalently: For each element $a \in arr1$, check whether **any** element in $arr2$ falls inside the closed interval:
$$[a - d, a + d]$$
* If **no** element of $arr2$ falls in this range, $a$ is **valid** and adds $+1$ to the distance value.
* If **at least one** element of $arr2$ falls in this range, $a$ is **invalid** (disqualified).

---

### Examples

#### Example 1
```text
Input: arr1 = [4, 5, 8], arr2 = [10, 9, 1, 8], d = 2
Output: 2
Explanation: 
- For arr1[0] = 4:
  |4 - 10| = 6 > 2
  |4 - 9|  = 5 > 2
  |4 - 1|  = 3 > 2
  |4 - 8|  = 4 > 2
  No element in arr2 has distance <= 2. Valid (+1)!

- For arr1[1] = 5:
  |5 - 8|  = 3 > 2
  |5 - 1|  = 4 > 2
  |5 - 9|  = 4 > 2
  |5 - 10| = 5 > 2
  No element in arr2 has distance <= 2. Valid (+1)!

- For arr1[2] = 8:
  |8 - 8|  = 0 <= 2 (arr2[3] = 8 is within distance d = 2). Invalid (0)!

Total distance value = 2.
```

#### Example 2
```text
Input: arr1 = [1, 4, 2, 3], arr2 = [-4, -3, 6, 10, 20, 30], d = 3
Output: 2
Explanation:
- arr1[0] = 1: |1 - (-3)| = 4 > 3, |1 - 6| = 5 > 3 -> Valid (+1)
- arr1[1] = 4: |4 - 6| = 2 <= 3 -> Invalid
- arr1[2] = 2: |2 - (-3)| = 5 > 3, |2 - 6| = 4 > 3 -> Valid (+1)
- arr1[3] = 3: |3 - 6| = 3 <= 3 -> Invalid
Total = 2.
```

#### Example 3
```text
Input: arr1 = [2, 1, 100, 3], arr2 = [-5, -2, 10, -3, 7], d = 6
Output: 1
Explanation: Only arr1[2] = 100 is valid.
```

---

### Constraints
* $1 \le arr1.length, arr2.length \le 500$
* $-1000 \le arr1[i], arr2[j] \le 1000$
* $0 \le d \le 100$

---

# 2. Core Mental Model

### Algebraic Reformulation: Interval Membership
The condition $|a - b| \le d$ means:
$$-d \le b - a \le d \iff a - d \le b \le a + d$$

Thus, for each $a \in arr1$, we define a **forbidden zone**:
$$\text{Forbidden Zone}(a) = [a - d, \;\; a + d]$$

```text
              Forbidden Zone for a: [a - d, a + d]
                      ┌─────────────────┐
  ────────────────────┼─────────▲───────┼────────────────────►
                    a - d       a     a + d
  
  If ANY b in arr2 is in [a - d, a + d]  ->  a is DISQUALIFIED
  If NO  b in arr2 is in [a - d, a + d]  ->  a is VALID (+1)
```

---

### Pattern A: User's Dual Binary Search (Closest Left & Closest Right)

If $arr2$ is sorted, we only need to check the **two elements closest to $a$**:
1. **Largest element $< a$ (`findLower`):**
   * Predicate: $arr2[mid] < a$ (Pattern: `T T T F F`, LAST TRUE).
   * Result: `high` points to the closest element strictly smaller than $a$.
   * If this element satisfies $a - \text{lower} \le d$, it falls into the forbidden zone!
2. **Smallest element $\ge a$ (`findHigher`):**
   * Predicate: $arr2[mid] \ge a$ (Pattern: `F F F T T`, FIRST TRUE).
   * Result: `low` points to the closest element greater than or equal to $a$.
   * If this element satisfies $\text{higher} - a \le d$, it falls into the forbidden zone!

If **neither** neighbor falls in the forbidden zone, then no other element in $arr2$ can possibly fall in it either (because all other elements are even further away).

---

### Pattern B: Single Binary Search (Direct Range Query)

Instead of two binary searches, a single binary search finding the insertion point of $a - d$ in $arr2$ is sufficient:
* Find the first element $arr2[mid] \ge a - d$.
* If that element exists and is $\le a + d$, then it lies in $[a - d, a + d]$ $\implies$ Disqualified!
* Otherwise, no element lies in the range $\implies$ Valid!

---

### Pattern C: Frequency / Prefix Sum Array ($O(m + n)$, 0ms)

Since values are bounded ($-1000 \le x \le 1000$), we can mark presence of $arr2$ elements in an array and compute a prefix sum. Checking if any element exists in $[a - d, a + d]$ becomes an **$O(1)$ Range Sum Query**!

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int findTheDistanceValue(int[] arr1, int[] arr2, int d) {
        Arrays.sort(arr2);

        int count = 0;

        for (int a : arr1) {
            int lower = findLower(a, arr2);

            // If there is an element < a within distance d
            if (lower != Integer.MIN_VALUE && a - lower <= d) {
                continue;
            }

            int higher = findHigher(a, arr2);

            // If there is an element >= a within distance d
            if (higher != Integer.MAX_VALUE && higher - a <= d) {
                continue;
            }

            count++;
        }

        return count;
    }

    // Largest element < a (LAST TRUE)
    public int findLower(int a, int[] arr) {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] < a) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        if (high < 0) {
            return Integer.MIN_VALUE; // Sentinel: no element < a
        }

        return arr[high];
    }

    // Smallest element >= a (FIRST TRUE)
    public int findHigher(int a, int[] arr) {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] >= a) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        if (low == arr.length) {
            return Integer.MAX_VALUE; // Sentinel: no element >= a
        }

        return arr[low];
    }
}
```

### Invariants and Mechanics:
1. **`findLower` (LAST TRUE):**
   * Predicate: `arr[mid] < a`.
   * When `arr[mid] < a`: `mid` is a valid candidate; we check right $\implies low = mid + 1$.
   * When `arr[mid] >= a`: `mid` is too large; we check left $\implies high = mid - 1$.
   * At loop termination, `high` is at the last index where `arr[high] < a`. If `high < 0`, no such element exists, and sentinel `Integer.MIN_VALUE` avoids false disqualification.
2. **`findHigher` (FIRST TRUE):**
   * Predicate: `arr[mid] >= a`.
   * When `arr[mid] >= a`: `mid` is a valid candidate; we check left $\implies high = mid - 1$.
   * When `arr[mid] < a`: `mid` is too small; we check right $\implies low = mid + 1$.
   * At loop termination, `low` points to the first index where `arr[low] >= a`. If `low == arr.length`, no such element exists, and sentinel `Integer.MAX_VALUE` avoids false disqualification.

---

# 4. Subtle Pitfalls & Edge Cases

1. **Sentinels vs False Triggers:**
   * If `findLower` returns `Integer.MIN_VALUE` and we did not check `lower != Integer.MIN_VALUE`, `a - lower` would overflow to a negative number or trigger arithmetic bugs. The guard condition is strictly necessary.
2. **Exact Equality ($a == b$):**
   * If $a$ exists in $arr2$, $|a - b| = 0 \le d$ for any $d \ge 0$.
   * `findHigher` will return $a$ (since $arr[mid] \ge a$), giving `higher - a = 0 <= d`, correctly disqualifying $a$.
3. **$d = 0$:**
   * Only exact matches disqualify $a$. Both `findLower` and `findHigher` handle $d = 0$ flawlessly.
4. **All Elements of $arr2$ are on one side of $a$:**
   * If all elements in $arr2$ are $> a$: `findLower` returns `MIN_VALUE`, and only `findHigher` is evaluated.
   * If all elements in $arr2$ are $< a$: `findHigher` returns `MAX_VALUE`, and only `findLower` is evaluated.

---

# 5. All Alternative & Optimal Solutions

### Approach 1: User's Dual Binary Search
* **Time Complexity:** $O(m \log m + n \log m)$
* **Space Complexity:** $O(1)$ auxiliary
* Clean separation of left and right neighbors.

---

### Approach 2: Single Binary Search per Element ($O(m \log m + n \log m)$ — Cleanest)

Instead of two binary searches, search for whether any element falls into $[a - d, a + d]$ directly:

```java
public int findTheDistanceValueSingleBS(int[] arr1, int[] arr2, int d) {
    Arrays.sort(arr2);
    int count = 0;

    for (int a : arr1) {
        if (!hasElementInRange(arr2, a - d, a + d)) {
            count++;
        }
    }

    return count;
}

// Binary search to check if any element in arr exists in [from, to]
private boolean hasElementInRange(int[] arr, int from, int to) {
    int low = 0, high = arr.length - 1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (arr[mid] >= from && arr[mid] <= to) {
            return true; // Found an element in the forbidden zone
        } else if (arr[mid] < from) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }
    return false;
}
```

---

### Approach 3: Two Pointers with Both Arrays Sorted ($O(n \log n + m \log m)$ Time, $O(1)$ Space)

Sort both arrays. Since both are ascending, maintain pointer $j$ in $arr2$:
Advance $j$ while $arr2[j] < a - d$. If $arr2[j] \le a + d$, $a$ is disqualified.

```java
public int findTheDistanceValueTwoPointers(int[] arr1, int[] arr2, int d) {
    Arrays.sort(arr1);
    Arrays.sort(arr2);

    int count = 0;
    int j = 0;

    for (int a : arr1) {
        // Advance j while arr2[j] is to the left of the forbidden zone
        while (j < arr2.length && arr2[j] < a - d) {
            j++;
        }
        // If j reached the end or arr2[j] is beyond the forbidden zone, a is valid
        if (j == arr2.length || arr2[j] > a + d) {
            count++;
        }
    }

    return count;
}
```

---

---

### Approach 4: Prefix Sum / Direct Array ($O(m + n)$ Time, $O(R)$ Space — 0ms Fastest)

#### The Core Intuition: Why Prefix Sums?
For every element $a \in arr1$, we want to answer one simple question:
> *"Does $arr2$ contain **any** numbers between $L = a - d$ and $R = a + d$?"*

In other words:
$$\text{Count how many numbers in } arr2 \text{ satisfy } (a - d) \le x \le (a + d)$$
* If $\text{count} > 0 \implies$ At least one element is within distance $d$ $\implies a$ is **invalid**.
* If $\text{count} == 0 \implies$ No element is within distance $d$ $\implies a$ is **valid (+1)**.

Normally, checking how many numbers fall in a range requires a loop. But with a **Prefix Sum Array**, **any range count query can be answered in $O(1)$ instantaneous time!**

---

#### Step 1: The Frequency (Bucket) Array & The Negative Offset Problem
Since the problem constraints state that $-1000 \le arr[i] \le 1000$, the numbers can be negative.
In Java, array indices cannot be negative (e.g. `count[-5]` throws `ArrayIndexOutOfBoundsException`).

To fix this, we shift every value by **$+1000$** (`OFFSET = 1000`):
$$\text{Index} = \text{Value} + 1000$$

| Original Value | Mapped Array Index |
| :---: | :---: |
| `-1000` (Minimum) | `-1000 + 1000 = 0` |
| `-5` | `-5 + 1000 = 995` |
| `0` | `0 + 1000 = 1000` |
| `+5` | `5 + 1000 = 1005` |
| `+1000` (Maximum) | `1000 + 1000 = 2000` |

Total indices needed: from $0$ to $2000$ $\implies$ Array size `MAX = 2001`.

We populate `count[x + OFFSET]++` for every element in $arr2$.

---

#### Step 2: What is the Prefix Sum Array?
Suppose we have a frequency array `count`.  
A **Prefix Sum array** `prefix` stores the cumulative count of elements from the beginning up to index $i$:
$$\text{prefix}[k] = \sum_{j = 0}^{k - 1} \text{count}[j] = \text{total elements with mapped index } < k$$

With this array:
$$\text{Total elements in range } [\text{left}, \text{right}] = \text{prefix}[\text{right} + 1] - \text{prefix}[\text{left}]$$

This gives the exact count in **one subtraction ($O(1)$)**!

---

#### Step 3: Concrete Step-by-Step Walkthrough with Small Numbers

Suppose for illustration that values are between $-2$ and $+3$, with `OFFSET = 2`:
* Let $arr2 = [-1, 2, 2]$
* Let query $a = 1, d = 1 \implies$ Forbidden zone is $[a - d, a + d] = [1 - 1, 1 + 1] = [0, 2]$.

**1. Build the Frequency Array (`count`):**
```text
Original Values:    -2    -1     0     1     2     3
Mapped Indices:      0     1     2     3     4     5
count[]:           [ 0,    1,    0,    0,    2,    0 ]
                           ▲                 ▲
                       one (-1)          two (2)s
```

**2. Build the Prefix Sum Array (`prefix` of size 7):**
```text
Index k:          0    1    2    3    4    5    6
prefix[k]:      [ 0,   0,   1,   1,   1,   3,   3 ]
                       │    │    │    │    │    └── Total 3 elements
                       │    │    │    │    └────── count up to index 4 (0+1+0+0+2 = 3)
                       │    │    │    └─────────── count up to index 3 (0+1+0+0 = 1)
                       │    │    └──────────────── count up to index 2 (0+1+0 = 1)
                       │    └───────────────────── count up to index 1 (0+1 = 1)
                       └────────────────────────── count up to index 0 (0)
```

**3. Query the Forbidden Range $[0, 2]$:**
* Mapped range: 
  * $\text{left} = 0 + 2 = 2$
  * $\text{right} = 2 + 2 = 4$
* Query formula:
  $$\text{Elements in } [2, 4] = \text{prefix}[4 + 1] - \text{prefix}[2] = \text{prefix}[5] - \text{prefix}[2] = 3 - 1 = 2$$
* Result: There are **2 elements** of $arr2$ in $[0, 2]$ (namely the two `2`s).
* Since $2 > 0$, $a = 1$ is **disqualified**!

---

#### Step 4: Why `Math.max` and `Math.min` Clamping?
If $a = -1000$ and $d = 50$, then $a - d = -1050$.
Mapped to index: $-1050 + 1000 = -50$ (negative index!).
Since the problem constraints guarantee that no numbers in $arr2$ are smaller than $-1000$, any value below $-1000$ has $0$ elements.
Therefore, we safely clamp the range:
```java
int left = Math.max(0, a - d + OFFSET);
int right = Math.min(MAX - 1, a + d + OFFSET);
```

---

#### Full Prefix Sum Implementation

```java
public int findTheDistanceValuePrefixSum(int[] arr1, int[] arr2, int d) {
    final int OFFSET = 1000;
    final int MAX = 2001; // covers [-1000, 1000]
    int[] count = new int[MAX];

    // 1. Record frequencies of all numbers in arr2
    for (int num : arr2) {
        count[num + OFFSET]++;
    }

    // 2. Build cumulative prefix sum array
    // prefix[i] stores total count of elements with index < i
    int[] prefix = new int[MAX + 1];
    for (int i = 0; i < MAX; i++) {
        prefix[i + 1] = prefix[i] + count[i];
    }

    // 3. For each element in arr1, check if [a - d, a + d] contains 0 elements
    int validCount = 0;
    for (int a : arr1) {
        int left = Math.max(0, a - d + OFFSET);
        int right = Math.min(MAX - 1, a + d + OFFSET);

        // Range sum query: how many elements in [left, right]?
        int elementsInRange = prefix[right + 1] - prefix[left];
        if (elementsInRange == 0) {
            validCount++; // No element from arr2 is within distance d
        }
    }

    return validCount;
}
```

#### Complexity Analysis:
* **Time Complexity:**
  * Building `count`: $O(m)$
  * Building `prefix`: $O(R)$ where $R = 2001$
  * Answering $n$ queries: $n \times O(1) = O(n)$
  * **Total Time:** $O(m + n + R) \approx O(m + n)$ (Runs in **0ms** on LeetCode!)
* **Space Complexity:** $O(R) = O(2001) = O(1)$ constant auxiliary space.

---

### Approach 5: Brute Force ($O(n \times m)$ Time, $O(1)$ Space)

Nested loops checking $|arr1[i] - arr2[j]| \le d$.

```java
public int findTheDistanceValueBruteForce(int[] arr1, int[] arr2, int d) {
    int count = 0;
    for (int a : arr1) {
        boolean valid = true;
        for (int b : arr2) {
            if (Math.abs(a - b) <= d) {
                valid = false;
                break;
            }
        }
        if (valid) count++;
    }
    return count;
}
```

---

# 6. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: Dual BS** | $O(m \log m + n \log m)$ | $O(1)$ auxiliary | Clear bounding neighbor logic | Two binary searches per query | Great conceptual demonstration |
| **2. Single BS** | $O(m \log m + n \log m)$ | $O(1)$ auxiliary | **Halves the number of binary searches** | None | **Standard best interview solution** |
| **3. Two Pointers** | $O(n \log n + m \log m)$ | $O(1)$ auxiliary | Linear scan after sorting, no binary search | Requires sorting both arrays | When both arrays are already sorted |
| **4. Prefix Sum Array** | $O(m + n + R)$ | $O(R)$ | **0ms runtime**, $O(1)$ per query | Requires bounded integers | Competitive programming with small ranges |
| **5. Brute Force** | $O(n \times m)$ | $O(1)$ | Simplest to code | Slower for large arrays | Baseline verification |

---

# 7. Interview Follow-Up Questions

### Q1: What if $arr2$ is static and queries ($arr1$) arrive continuously in an infinite stream?
* **Answer:** Sort $arr2$ once upfront in $O(m \log m)$. Each arriving query $a$ is verified via single binary search in $O(\log m)$. Or build a Fenwick Tree / Prefix Sum array if numbers are bounded.

### Q2: What if elements can be arbitrary 64-bit integers (`long`) where values exceed $10^{18}$?
* **Answer:** Prefix sum / bucket array cannot be allocated. Sort $arr2$ and use Single Binary Search with `(long)` arithmetic to prevent overflow when computing `a - d` and `a + d`.

### Q3: What if $n \ll m$ vs $m \ll n$?
* If $arr1$ has 5 elements and $arr2$ has $10^6$ elements:
  * Single Binary Search on $arr2$: $O(m \log m + n \log m) \approx 10^6 \times 20 + 5 \times 20$.
* If $arr1$ has $10^6$ elements and $arr2$ has 5 elements:
  * Brute force or Binary search takes $5 \times 10^6$ comparisons.
