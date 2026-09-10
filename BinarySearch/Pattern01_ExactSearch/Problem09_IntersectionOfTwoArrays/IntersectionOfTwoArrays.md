# Intersection of Two Arrays — Complete Interview Understanding

> **Pattern:** `Pattern 01: Binary Search Membership Query`  
> **Curriculum Phase:** `Phase 1: Associated Practice`  
> **LeetCode #:** `LC 349`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = nums2.length - 1 (Sorted second array)` |
| **2. Monotonic Predicate** | `nums2[mid] == target (Exact membership testing)` |
| **3. Target Type** | **Exact Match** |
| **4. Boundary Invariant** | Sort nums2 in O(m log m), then for each unique element in nums1, query nums2 via binary search in O(log m). |
| **5. Edge Cases & Hazards** | Disjoint arrays, one array much larger than the other (n << m), duplicates. |

---

## ChatGPT Pattern Mastery Insight

> Key interview trade-off: when n << m, sorting the large array and binary searching the small array is more memory-efficient than a hash table.

---


## 1. Problem

Given two integer arrays `nums1` and `nums2`, return their **intersection**.

Important:
* Each value should appear **only once** in the answer.
* Order does not matter.
* Duplicates in either input should not create duplicates in the output.

### Example 1

```text
nums1 = [1, 2, 2, 1]
nums2 = [2, 2]

answer = [2]
```

### Example 2

```text
nums1 = [4, 9, 5]
nums2 = [9, 4, 9, 8, 4]

answer = [4, 9] (or [9, 4])
```

---

# 2. First Understand What the Problem Is Really Asking

The core operation is:

> **For every element in one array, determine whether that element exists in the other array.**

So the fundamental operation is **membership testing**.

For example:

```text
nums1 = [4, 9, 5]
nums2 = [9, 4, 9, 8, 4]

Take 9:
    Does 9 exist in nums1? YES -> add 9
Take 4:
    Does 4 exist in nums1? YES -> add 4
Take 9 again:
    Already processed -> skip
Take 8:
    Does 8 exist in nums1? NO  -> ignore
Take 4 again:
    Already processed -> skip
```

So the problem naturally breaks down into:

```text
Membership checking + duplicate elimination
```

This observation helps us choose the appropriate data structure and algorithm.

---

# 3. Main Approaches

There are several ways to solve this problem:

1. **Brute Force** — $O(m \times n)$
2. **HashSet** — $O(m + n)$ average
3. **Sorting + Two Pointers** — $O(m \log m + n \log n)$
4. **Sorting + Binary Search** — $O(m \log m + n \log m)$
5. **Boolean Array / Direct Addressing** — $O(m + n)$ (when values are bounded)

The important interview skill is not just memorizing all five. It is understanding:

> **What operation does the problem require, and which data structure makes that operation cheap?**

---

# 4. Approach 1 — Brute Force

The simplest approach: for every element in `nums1`, search through `nums2`.

```java
for (int x : nums1) {
    for (int y : nums2) {
        if (x == y) {
            // found intersection
        }
    }
}
```

### Problem
We need to handle duplicates. For example:
```text
nums1 = [1, 2, 2, 1]
nums2 = [2, 2]
```
If we simply add every match, `2` would be added 4 times. We would need additional logic or a `HashSet` to ensure unique elements.

### Complexity
Let:
- $m = \text{nums1.length}$
- $n = \text{nums2.length}$
- $k = \text{number of unique intersection elements}$

```text
Time  = O(m × n)
Space = O(k)
```

---

# 5. Approach 2 — HashSet (Best General-Purpose Solution)

This is usually the **best general-purpose solution**.

**Why?** Because our core requirement is: *"Does this value exist in the other array?"*

A `HashSet` provides average:
```text
contains(x) → O(1)
```

### Steps:
1. Put all elements of `nums1` into a `HashSet`.
2. Iterate through `nums2`.
3. Check whether each element exists in the set.
4. Add matching elements to a result set so duplicates naturally disappear.

### Example:
```text
nums1 = [4, 9, 5]  -> set = {4, 9, 5}
nums2 = [9, 4, 9, 8, 4]

9 -> exists -> add to result
4 -> exists -> add to result
9 -> exists -> already in result set
8 -> doesn't exist -> skip
4 -> already in result set
Result = [9, 4]
```

### Java Code:
```java
class Solution {
    public int[] intersection(int[] nums1, int[] nums2) {
        Set<Integer> set = new HashSet<>();
        for (int num : nums1) {
            set.add(num);
        }

        Set<Integer> result = new HashSet<>();
        for (int num : nums2) {
            if (set.contains(num)) {
                result.add(num);
            }
        }

        return result.stream().mapToInt(Integer::intValue).toArray();
    }
}
```

### Complexity:
- Building set from `nums1`: $O(m)$
- Iterating through `nums2`: $n \times O(1) = O(n)$
- **Time:** $O(m + n)$ average
- **Space:** $O(m + k)$ auxiliary space

### Interview Takeaway:
If the interviewer asks for the optimal general-purpose solution, this is the answer because:
$$\text{Need fast membership} \implies \text{HashSet}$$

---

# 6. Approach 3 — Sorting + Two Pointers

If both arrays are sorted, we can use two pointers with **zero auxiliary hash table memory**.

Example:
```text
nums1 = [4, 9, 5]       -> sorted: [4, 5, 9]
nums2 = [9, 4, 9, 8, 4] -> sorted: [4, 4, 8, 9, 9]
```

Use two pointers: $i$ for `nums1`, $j$ for `nums2`.

```text
4 vs 4 -> Equal! Add 4 to result. Move both pointers.
5 vs 4 -> 5 > 4. Move j forward.
5 vs 8 -> 5 < 8. Move i forward.
9 vs 8 -> 9 > 8. Move j forward.
9 vs 9 -> Equal! Add 9 to result. Move both pointers.
Result = [4, 9]
```

### Why does the two-pointer technique work?
Because sorting imposes a strict linear order:
- If `nums1[i] < nums2[j]`, then `nums1[i]` is smaller than `nums2[j]` and *all elements after $j$*. It can never match anything further right in `nums2`, so we safely increment `i++`.
- If `nums1[i] > nums2[j]`, similarly increment `j++`.
- If `nums1[i] == nums2[j]`, we found a match! Add it (if not already added) and increment both `i++` and `j++`.

> **Fundamental Insight:** Sorted order allows us to eliminate half of the comparisons at every step without backtracking.

### Complexity:
- Sorting: $O(m \log m + n \log n)$
- Two-pointer scan: $O(m + n)$
- **Total Time:** $O(m \log m + n \log n)$
- **Space:** $O(1)$ auxiliary space (excluding the output array).

---

# 7. Approach 4 — Sorting + Binary Search

This is your implemented approach:

1. Choose one array to sort (ideally the smaller one to minimize sorting time).
2. Iterate through the second array.
3. For each unique element in the second array, perform a **Binary Search** on the sorted array.
4. If found, add it to the answer.

### Your Implementation:

```java
class Solution {
    public int[] intersection(int[] nums1, int[] nums2) {
        // Swap so nums1 is the smaller array (optimizes binary search search space)
        if (nums1.length > nums2.length) {
            int[] temp = nums1;
            nums1 = nums2;
            nums2 = temp;
        }

        Arrays.sort(nums1);

        Set<Integer> seen = new HashSet<>();
        ArrayList<Integer> ans = new ArrayList<>();

        for (int num : nums2) {
            if (!seen.contains(num)) {
                seen.add(num);

                if (existInArray(num, nums1)) {
                    ans.add(num);
                }
            }
        }

        return ans.stream().mapToInt(Integer::intValue).toArray();
    }

    private boolean existInArray(int x, int[] nums) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == x) {
                return true;
            } else if (nums[mid] > x) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return false;
    }
}
```

This solution is **correct** and demonstrates how binary search accelerates membership queries on sorted data.

---

# 8. Why Binary Search Works Here

Binary search requires a **monotonic/sorted search space**.

By sorting `nums1`, checking if `target` exists takes $O(\log m)$ instead of $O(m)$ linear scan.

```text
nums1 = [1, 2, 4, 5, 9], target = 5

low = 0, high = 4 -> mid = 2 (nums1[2] = 4)
4 < 5 -> low = mid + 1 = 3

low = 3, high = 4 -> mid = 3 (nums1[3] = 5)
5 == 5 -> FOUND! Return true.
```

---

# 9. Exact Match Binary Search Mental Model

Unlike lower-bound/boundary search (`First True` / `Last True`), here we are looking for an **exact match**:

```java
while (low <= high) {
    int mid = low + (high - low) / 2;

    if (nums[mid] == x) {
        return true;      // Exact match found!
    } else if (nums[mid] > x) {
        high = mid - 1;   // x must be in the left half
    } else {
        low = mid + 1;    // x must be in the right half
    }
}
return false;             // Search space exhausted, element does not exist
```

---

# 10. Duplicate Handling in Binary Search

Suppose `nums2 = [2, 2, 2, 4, 4, 5]`. We only want `[2, 4]` in the output.

There are two clean ways to avoid redundant binary searches:

### Option A: Using a `HashSet<Integer> seen` (Your Current Code)
- Filter `nums2` elements using `seen.contains(num)` before running binary search.
- Clean and works even if `nums2` is not sorted.

### Option B: Sorting Both Arrays & Skipping Adjacent Duplicates
If `nums2` is also sorted, all duplicates are grouped together:
```java
Arrays.sort(nums1);
Arrays.sort(nums2);

for (int i = 0; i < nums2.length; i++) {
    // Skip duplicate elements in nums2
    if (i > 0 && nums2[i] == nums2[i - 1]) {
        continue;
    }

    if (existInArray(nums2[i], nums1)) {
        ans.add(nums2[i]);
    }
}
```
*(Notice: Avoid using a sentinel like `int prevNum = -1;` because `-1` might be a legitimate number in the input array!)*

---

# 11. Analysis of Array Swapping: Should We Binary Search on the Smaller or Larger Array?

In your code:
```java
if (nums1.length > nums2.length) {
    int[] temp = nums1;
    nums1 = nums2;
    nums2 = temp;
}
```
Let $m = \text{smaller length}$ (e.g., $10$) and $n = \text{larger length}$ (e.g., $1,000,000$).

An intuitive and sharp observation is:
* Searching $n$ elements $m$ times: $10 \times \log_2(10^6) \approx 10 \times 20 = \mathbf{200}$ search operations.
* Searching $m$ elements $n$ times: $10^6 \times \log_2(10) \approx 10^6 \times 3.32 = \mathbf{3,320,000}$ search operations.

Looking **only at the binary search phase**, $200 \ll 3,320,000$.
So shouldn't we binary search on the **larger** array?

### The Decisive Factor: The Cost of Sorting!

Binary search **requires** the array to be sorted. If neither array is pre-sorted, we must include the sorting cost in the total runtime:

#### Strategy A (Your Code: Sort Smaller, Search Smaller)
1. **Sort `nums1` (size $m$):** $m \log_2 m = 10 \log_2 10 \approx \mathbf{33}$ operations.
2. **Search $n$ times into `nums1`:** $n \log_2 m = 10^6 \log_2 10 \approx \mathbf{3,320,000}$ operations.
$$\text{Total}_A = m \log_2 m + n \log_2 m \approx 33 + 3,320,000 = \mathbf{3,320,033 \text{ operations}}$$

#### Strategy B (Sort Larger, Search Larger)
1. **Sort `nums2` (size $n$):** $n \log_2 n = 10^6 \log_2 (10^6) = 10^6 \times 20 \approx \mathbf{20,000,000}$ operations!
2. **Search $m$ times into `nums2`:** $m \log_2 n = 10 \log_2 (10^6) = 10 \times 20 = \mathbf{200}$ operations.
$$\text{Total}_B = n \log_2 n + m \log_2 n \approx 20,000,000 + 200 = \mathbf{20,000,200 \text{ operations}}$$

### The Verdict:
$$\text{Total}_A (3.3\text{M operations}) \ll \text{Total}_B (20\text{M operations})$$

**Strategy A is ~6 times faster overall!** Even though the search phase is smaller in Strategy B, **sorting 1 million elements is devastatingly expensive** ($20$ million operations).

---

### Mathematical Proof: Why Sorting the Smaller Array is Always Better

Let's subtract the two total costs:
$$\text{Total}_B - \text{Total}_A = (n \log n + m \log n) - (m \log m + n \log m)$$
Group by terms:
$$= n(\log n - \log m) - m(\log n - \log m)$$
Factor out $(\log n - \log m)$:
$$\mathbf{\text{Total}_B - \text{Total}_A = (n - m)(\log n - \log m)}$$

Since $n \ge m$, both $(n - m) \ge 0$ and $(\log n - \log m) \ge 0$.
Their product is **strictly non-negative**:
$$(n - m)(\log n - \log m) \ge 0 \implies \mathbf{\text{Total}_B \ge \text{Total}_A}$$

It is a mathematical certainty: **when neither array is sorted, sorting the smaller array is always faster or equal.**

---

### The Famous Interview Exception: What if the Larger Array is ALREADY Sorted?

This is a classic Google / Meta interview follow-up:

> *"What if `nums2` (size $10^6$) was ALREADY sorted?"*

Now the sorting cost for `nums2` is **$0$**!
* Strategy B: $\text{Sort}(0) + m \log_2 n = 0 + 10 \times 20 = \mathbf{200 \text{ operations!}}$
* Strategy A: $\text{Sort}(10) + n \log_2 m = 33 + 3,320,000 = \mathbf{3,320,033 \text{ operations.}}$

In this scenario, **Strategy B completely crushes Strategy A** ($200$ vs $3.3$ million operations).
Whenever the larger array is pre-sorted, **always binary search into the larger array.**

---

# 12. Why Sort + Two Pointers vs. Sort + Binary Search?

Both approaches require sorting:

| Step | Sort + Two Pointers | Sort + Binary Search |
|:---|:---|:---|
| **Sort Step** | Sort both: $O(m \log m + n \log n)$ | Sort `nums1`: $O(m \log m)$ |
| **Scan/Search Step** | Single pass: $O(m + n)$ | $n$ binary searches: $O(n \log m)$ |

- If **both arrays are roughly equal in size** ($m \approx n$): Two Pointers is faster ($O(n)$ scan vs. $O(n \log n)$ search).
- If **one array is already sorted** or **one array is vastly smaller** ($m \ll n$): Binary Search is very competitive.

---

# 13. Clean Two-Pointer Implementation

```java
import java.util.*;

class Solution {
    public int[] intersection(int[] nums1, int[] nums2) {
        Arrays.sort(nums1);
        Arrays.sort(nums2);

        List<Integer> ans = new ArrayList<>();
        int i = 0;
        int j = 0;

        while (i < nums1.length && j < nums2.length) {
            if (nums1[i] == nums2[j]) {
                // Add only if not already in result to prevent duplicates
                if (ans.isEmpty() || ans.get(ans.size() - 1) != nums1[i]) {
                    ans.add(nums1[i]);
                }
                i++;
                j++;
            } else if (nums1[i] < nums2[j]) {
                i++;
            } else {
                j++;
            }
        }

        return ans.stream().mapToInt(Integer::intValue).toArray();
    }
}
```

---

# 14. Approach 5 — Boolean Array / Direct Addressing

If the input numbers are known to fall within a small range (for example, $0 \le \text{nums}[i] \le 1000$):

```java
public int[] intersection(int[] nums1, int[] nums2) {
    boolean[] present = new boolean[1001];
    for (int num : nums1) {
        present[num] = true;
    }

    List<Integer> ans = new ArrayList<>();
    for (int num : nums2) {
        if (present[num]) {
            ans.add(num);
            present[num] = false; // Reset to false to prevent duplicate additions!
        }
    }

    return ans.stream().mapToInt(Integer::intValue).toArray();
}
```

- **Time:** $O(m + n)$
- **Space:** $O(U)$ where $U$ is the value range.
- **Ultra-fast** in competitive programming when $U \le 10^6$.

---

# 15. Complete Comparison Table

Let:
- $m = \text{nums1.length}, n = \text{nums2.length}$
- $k = \text{unique intersection count} \le \min(m, n)$
- $U = \text{range of numbers}$

| Approach | Time Complexity | Extra Space | Pros | Cons |
|:---|:---|:---|:---|:---|
| **1. Brute Force** | $O(m \times n)$ | $O(k)$ | No prerequisites | Inefficient for large inputs |
| **2. HashSet** | $O(m + n)$ average | $O(m + k)$ | **Fastest general solution**, simple code | Uses heap memory for HashSets |
| **3. Sort + Two Pointers** | $O(m \log m + n \log n)$ | $O(1)$ | **Optimal if no extra space allowed** | Modifies/sorts input arrays |
| **4. Sort + Binary Search** | $O(m \log m + n \log m)$ | $O(1)$ / $O(k)$ | Great when $m \ll n$ or one array pre-sorted | Slower scan than two pointers if $m \approx n$ |
| **5. Boolean Array** | $O(m + n)$ | $O(U)$ | Zero hash overhead, fastest in practice | Fails if numbers are negative or $U$ is large |

---

# 16. Which One to Use in an Interview?

```text
               What does the interviewer prioritize?
                                 |
       +-------------------------+-------------------------+
       |                         |                         |
Standard / General         No Extra Space              Specific Constraint
       |                         |                         |
    HashSet             Sort + Two Pointers                |
  O(m + n) time            O(n log n) time                 |
  O(m + n) space            O(1) space                     |
                                         +-----------------+-----------------+
                                         |                                   |
                             "Use Binary Search"                  "Values in range 0..1000"
                                         |                                   |
                               Sort + Binary Search                    Boolean Array
                                O(m log m + n log m)                     O(m + n) time
```

---

# 17. Important Distinction: Intersection I vs. Intersection II

| Feature | LeetCode 349 (Intersection I) | LeetCode 350 (Intersection II) |
|:---|:---|:---|
| **Duplicate Rule** | Elements in result must be **unique** | Element count matches **minimum occurrence** in both |
| **Example** | `[1,2,2,1]` $\cap$ `[2,2]` $\to$ `[2]` | `[1,2,2,1]` $\cap$ `[2,2]` $\to$ `[2, 2]` |
| **Primary Tool** | `Set<Integer>` | `Map<Integer, Integer>` (Frequency Map) |
| **Two Pointer Match** | Add once, skip duplicate values | Add on every match, increment both pointers |

---

# 18. Final Mental Model

When you encounter an array intersection problem:

1. Ask: **"What is the repeated operation?"**
   $\to$ Checking whether element $x$ exists in array $B$ (Membership testing).
2. Choose the best tool for membership testing based on constraints:
   - Need $O(1)$ lookup? $\to$ **`HashSet`**
   - Need $O(1)$ auxiliary space? $\to$ **Sort + Two Pointers**
   - One array already sorted or much smaller? $\to$ **Sort + Binary Search**
   - Small bounded integer range? $\to$ **Direct Addressing (Boolean array)**

---

# 19. Deep Dive: Java Streams & `mapToInt(Integer::intValue).toArray()`

You will see this line throughout Java solutions on LeetCode:

```java
return ans.stream()
          .mapToInt(Integer::intValue)
          .toArray();
```

Here is a complete, crystal-clear breakdown to master this pattern.

---

## 1. The Core Java Problem: `int` vs `Integer`

Java divides numeric types into two separate worlds:

| Category | Type | Memory Location | Can be used in `List` / `Set`? |
|:---|:---|:---|:---|
| **Primitive** | `int` | Stack / contiguous inline array | **NO** (`List<int>` is invalid syntax) |
| **Object Wrapper** | `Integer` | Heap object containing a pointer | **YES** (`List<Integer>`, `Set<Integer>`) |

When solving LeetCode problems:
1. You store dynamic results in `List<Integer>` or `Set<Integer>` because the final size is unknown upfront.
2. But LeetCode's return signature requires a primitive array: `public int[] intersection(...)`.
3. In Java, **`Integer[]` cannot be cast to `int[]`**:
   ```java
   // COMPILE ERROR: Cannot cast Integer[] to int[]
   return (int[]) ans.toArray(); 
   ```

Because `Integer` is an object and `int` is a primitive, each element must be **unboxed** from an Object to a raw 32-bit integer.

---

## 2. Step-by-Step Pipeline Breakdown

```text
List<Integer>          [ Integer(4), Integer(9) ]   (Collection of Objects on Heap)
      │
      ▼ .stream()
Stream<Integer>        Sequential pipeline of Object references
      │
      ▼ .mapToInt(Integer::intValue)
IntStream              [ 4, 9 ] (Specialized primitive stream)
      │
      ▼ .toArray()
int[]                  new int[]{4, 9} (Raw contiguous primitive array)
```

### Step 1: `ans.stream()`
- Converts your `Collection` (`List<Integer>` or `Set<Integer>`) into a `Stream<Integer>`.
- At this point, the stream elements are still **boxed `Integer` objects**.

### Step 2: `.mapToInt(...)`
- A normal `Stream<T>` produces objects.
- Calling `.mapToInt()` transitions the stream from `Stream<Integer>` into an **`IntStream`**.
- An `IntStream` is a specialized stream that handles raw 32-bit primitive `int` values directly without object overhead.

### Step 3: `Integer::intValue`
- This is a **method reference**. It is shorthand for the lambda expression:
  ```java
  .mapToInt(num -> num.intValue())
  ```
  *(or even `.mapToInt(num -> num)` via auto-unboxing).*
- Every `Integer` object has a built-in method `.intValue()` that extracts and returns its raw primitive `int`.
- This step physically performs the **unboxing**.

### Step 4: `.toArray()`
- On a generic `Stream<T>`, calling `.toArray()` returns an `Object[]`.
- But on an **`IntStream`**, `.toArray()` is specifically designed to collect primitive integers directly into a **`int[]`**.

---

## 3. The Classic `for`-Loop Alternative

In competitive programming and coding interviews, writing the explicit loop is often preferred because it avoids stream creation overhead:

```java
// Alternative without Streams:
int[] result = new int[ans.size()];
for (int i = 0; i < ans.size(); i++) {
    result[i] = ans.get(i); // Java automatically auto-unboxes Integer to int
}
return result;
```

### Stream vs. `for`-Loop Comparison

| Feature | `stream().mapToInt(...).toArray()` | Traditional `for`-loop |
|:---|:---|:---|
| **Code Length** | 1 concise line | 4 lines |
| **Performance** | Slight overhead (~2-5x slower due to lambda dispatch & stream pipeline creation) | **Faster / Zero overhead** |
| **Interview Perception** | Modern Java 8+ proficiency | Shows fundamental understanding of memory & performance |

> **Pro Tip:** In an interview, writing the stream one-liner is great. If the interviewer asks *"Can we optimize runtime?"*, mention: *"Replacing the stream with a pre-allocated primitive array and a direct index loop eliminates stream pipeline overhead."*

---

## 4. Cheat Sheet: 5 Essential Stream Patterns for DSA

Mastering these 5 conversions will give you complete confidence with Java Streams in coding interviews:

### 1. `List<Integer>` $\longrightarrow$ `int[]`
```java
int[] arr = list.stream().mapToInt(Integer::intValue).toArray();
```

### 2. `Set<Integer>` $\longrightarrow$ `int[]`
```java
int[] arr = set.stream().mapToInt(Integer::intValue).toArray();
```

### 3. `int[]` $\longrightarrow$ `List<Integer>`
```java
List<Integer> list = Arrays.stream(arr)
                           .boxed() // converts primitive int -> Integer object
                           .collect(Collectors.toList());
```

### 4. Sum of an array (`int[]` $\longrightarrow$ `int`)
```java
int sum = Arrays.stream(nums).sum();
```

### 5. Filter and collect
```java
// Keep only positive numbers
int[] positives = Arrays.stream(nums)
                        .filter(x -> x > 0)
                        .toArray();
```

