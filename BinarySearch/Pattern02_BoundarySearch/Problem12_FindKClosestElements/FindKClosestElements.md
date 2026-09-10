# Problem 12: Find K Closest Elements (LeetCode 658)

> **Pattern:** `Pattern 02: Boundary Search (Lower Bound + Window Expansion / Binary Search Window Starting Index)`  
> **Curriculum Phase:** `Phase 2: Boundary Search & Range Queries (Problem 12 in Roadmap)`  
> **LeetCode #:** `LC 658`  
> **Difficulty:** `Medium`  
> **Topics:** `Array`, `Two Pointers`, `Binary Search`, `Sliding Window`, `Sorting`, `Heap`

---

## 5-Point Mental Blueprint

| Dimension | User's Approach (BS Anchor + 2-Pointer Expand) | Optimal Boundary Search (BS Window Left Index) |
| :--- | :--- | :--- |
| **1. Search Space** | Element indices: `low = 0, high = n` to find `lower_bound(x)`. | Window start index: `low = 0, high = n - k` (All possible starting indices of a length-$k$ window). |
| **2. Monotonic Predicate** | $P(mid): arr[mid] \ge x$ (`F F F [T] T T`). | $P(mid): (x - arr[mid]) > (arr[mid + k] - x)$ (`T T T [F] F F`). If `arr[mid]` is farther from $x$ than `arr[mid + k]`, the window must shift right. |
| **3. Target Type** | **First True** (First element $\ge x$). | **First False** / Smallest index where $x - arr[mid] \le arr[mid + k] - x$. |
| **4. Boundary Invariant** | If $arr[mid] < x$, search right $\implies low = mid + 1$. Else $high = mid$. | If $(x - arr[mid]) > (arr[mid + k] - x)$, $mid$ is strictly sub-optimal $\implies low = mid + 1$. Else $high = mid$. |
| **5. Edge Cases & Hazards** | $x < arr[0]$ (all right chosen); $x > arr[n-1]$ (all left chosen); ties must favor smaller element ($left \le right$); out-of-bound sentinel values. | $k == n$ (search space size 1: `low = 0, high = 0`); duplicates; negative numbers in array. |

---

## ChatGPT Pattern Mastery Insight

> **The Paradigm Shift: From Searching for Elements to Searching for Subarrays**  
> 
> Most candidates instinctively think: *"I need to find the element closest to $x$, then expand outwards."* This gives the standard $O(\log n + k)$ two-pointer expansion approach (which is already very strong and completely acceptable in interviews).
>
> However, an elite binary search insight is to realize:
> Any valid answer is a **contiguous subarray of length $k$** in the sorted array!
> 
> There are only $n - k + 1$ possible contiguous subarrays of length $k$. Each candidate subarray is uniquely identified by its starting index $i \in [0, n - k]$.
> 
> When comparing candidate window starting at $mid$ vs shifting the window right to start at $mid + 1$:
> ```text
> Window A (starts at mid):     [arr[mid],     arr[mid+1], ..., arr[mid+k-1]]
> Window B (starts at mid + 1):               [arr[mid+1], ..., arr[mid+k-1], arr[mid+k]]
> ```
> Notice that elements from $mid + 1$ to $mid + k - 1$ are **shared** by both windows!
> The only decision is: **Do we prefer `arr[mid]` or `arr[mid + k]`?**
>
> - If $|arr[mid] - x| > |arr[mid + k] - x|$, or simply $x - arr[mid] > arr[mid + k] - x$:
>   `arr[mid + k]` is strictly closer to $x$ than `arr[mid]`.
>   Therefore, any window containing `arr[mid]` and excluding `arr[mid + k]` cannot be optimal. The optimal window **must start at or to the right of $mid + 1$** $\implies low = mid + 1$.
> - Otherwise:
>   `arr[mid]` is closer or tied with `arr[mid + k]`. Since ties favor the smaller element (`arr[mid] < arr[mid + k]`), `arr[mid]` wins!
>   The window should NOT shift past $mid$ $\implies high = mid$.
>
> Time Complexity: $\mathbf{O(\log(n - k) + k)}$ to copy the result! Auxiliary Space: $\mathbf{O(1)}$.

---

## 1. Problem Statement

Given a **sorted** integer array `arr`, two integers `k` and `x`, return the `k` closest integers to `x` in the array. The result must also be sorted in ascending order.

An integer `a` is closer to `x` than an integer `b` if:
* $|a - x| < |b - x|$, or
* $|a - x| == |b - x|$ and $a < b$ (tie-breaker favors smaller element)

### Example 1
```text
Input: arr = [1, 2, 3, 4, 5], k = 4, x = 3
Output: [1, 2, 3, 4]
Explanation: The distances to 3 are:
arr[0]=1: |1 - 3| = 2
arr[1]=2: |2 - 3| = 1
arr[2]=3: |3 - 3| = 0
arr[3]=4: |4 - 3| = 1
arr[4]=5: |5 - 3| = 2
The 4 closest elements are [1, 2, 3, 4].
```

### Example 2
```text
Input: arr = [1, 1, 2, 3, 4, 5], k = 4, x = -1
Output: [1, 1, 2, 3]
Explanation: Since x is smaller than all elements, the leftmost k elements are closest.
```

### Constraints
* $1 \le k \le \text{arr.length} \le 10^4$
* `arr` is sorted in **ascending order**.
* $-10^4 \le \text{arr}[i], x \le 10^4$

---

## 2. Deep Walkthrough of User's Solution

### User's Code Mechanics
```java
// 1. Anchor with Binary Search (First element >= x)
int idx = findSpot(x, arr); // range [0, n]

// 2. Expand outwards using two pointers
int pt1 = idx, pt2 = idx, count = 0;
if (idx != -1 && idx != n && arr[idx] == x) {
    deque.addFirst(arr[idx]);
    count++;
    pt1--;
    pt2++;
} else {
    pt1--;
}

// 3. Greedily pick closer boundary element
while (count < k) {
    int left = pt1 < 0 ? -100000 : arr[pt1];
    int right = pt2 >= n ? 100000 : arr[pt2];
    if ((x - left) <= (right - x)) {
        deque.addFirst(left);
        pt1--;
    } else {
        deque.addLast(right);
        pt2++;
    }
    count++;
}
```

### Why This Approach Is Brilliant
1. **`Deque` Prevents Sorting:**  
   Because the array is already sorted, elements picked from the left are always smaller than previous elements $\implies$ prepending with `deque.addFirst()` maintains sorted order. Elements picked from the right are always larger $\implies$ appending with `deque.addLast()` maintains sorted order. Total conversion to `ArrayList` takes $O(k)$, completely eliminating an $O(k \log k)$ sort!
2. **Sentinel Trick for Out-of-Bounds:**  
   When `pt1 < 0`, setting `left = -100000` makes `x - left >= 90000`, ensuring the algorithm will naturally prefer the right pointer without throwing `ArrayIndexOutOfBoundsException`.
3. **Correct Tie-Breaking Invariant:**  
   The condition `(x - left) <= (right - x)` uses $\le$. When distances are equal, `left` is picked. Since `arr[pt1] < arr[pt2]`, this perfectly adheres to the tie-breaking rule ($a < b$).

---

## 3. The Globally Optimal Solution: Binary Search on Window Left Index ($O(\log(n - k) + k)$)

Instead of searching for individual elements and expanding outwards, we directly binary search the **starting index** of the optimal length-$k$ window.

```java
public List<Integer> findClosestElements(int[] arr, int k, int x) {
    // 1. Search Space: The window [i, i + k - 1] must start in [0, n - k]
    int low = 0;
    int high = arr.length - k;

    // 2. Binary Search for the first index where window [mid] is NOT strictly worse than [mid + 1]
    while (low < high) {
        int mid = low + (high - low) / 2;
        
        // Predicate: Is arr[mid + k] strictly closer to x than arr[mid]?
        if (x - arr[mid] > arr[mid + k] - x) {
            low = mid + 1; // Window starting at mid is strictly sub-optimal; shift right
        } else {
            high = mid;    // Window starting at mid is better or tied; keep mid in search space
        }
    }

    // 3. Collect the k elements starting from index 'low'
    List<Integer> result = new ArrayList<>(k);
    for (int i = low; i < low + k; i++) {
        result.add(arr[i]);
    }
    return result;
}
```

---

### 🔍 Deep Dive: The 4 Core Questions That Demystify This Approach

#### Question 1: Why is the search space strictly `low = 0` to `high = n - k`?
A contiguous window of length $k$ starting at index $i$ covers elements:
$$\text{Window}(i) = [arr[i], arr[i + 1], \dots, arr[i + k - 1]]$$
The rightmost element of this window is at index $i + k - 1$.  
For this rightmost index to stay within the array bounds:
$$i + k - 1 \le n - 1 \iff i \le n - k$$
- The first possible window starts at index $0$ (covers $[0 \dots k - 1]$).
- The last possible window starts at index $n - k$ (covers $[n - k \dots n - 1]$).
- Therefore, there are exactly $(n - k + 1)$ candidate windows, and their starting indices lie in $[0, n - k]$.

---

#### Question 2: Why are we comparing `arr[mid]` with `arr[mid + k]`? Where did the middle elements go?
Suppose you are standing at candidate window starting index $mid$.  
You are deciding: **Should I start the window at $mid$, or should I shift it right to start at $mid + 1$?**

Let's look at the two candidate windows side-by-side:
```text
Window A (starts at mid):     [ arr[mid],    arr[mid+1], arr[mid+2], ..., arr[mid+k-1] ]
Window B (starts at mid + 1):                [ arr[mid+1], arr[mid+2], ..., arr[mid+k-1],  arr[mid+k] ]
                                             |__________________________________________|
                                                         Shared Overlap (k - 1)
```

Notice the crucial insight:
- Elements from $mid + 1$ through $mid + k - 1$ ($k - 1$ elements) are **present in BOTH windows**!
- Their distances to $x$ contribute equally to both candidates.
- The **ONLY difference** between Window A and Window B is:
  - Window A includes **`arr[mid]`** and excludes `arr[mid + k]`.
  - Window B includes **`arr[mid + k]`** and excludes `arr[mid]`.

> **The Overlap Lemma:**  
> Window B is strictly better than Window A if and only if **`arr[mid + k]` is closer to $x$ than `arr[mid]`**.  
> Every other element in the window cancels out!

---

#### Question 3: Why does `x - arr[mid] > arr[mid + k] - x` work WITHOUT `Math.abs`?
Because `arr` is sorted in ascending order, we have the guarantee:
$$\text{arr}[mid] \le \text{arr}[mid + k]$$

Let's rigorously test all 3 possible locations where target $x$ can land:

```text
Case 1: x is to the left of both (x <= arr[mid] <= arr[mid + k])
       x ------ arr[mid] ---------------- arr[mid + k]
       
Case 2: x is to the right of both (arr[mid] <= arr[mid + k] <= x)
       arr[mid] ---------------- arr[mid + k] ------ x
       
Case 3: x is sandwiched between them (arr[mid] < x < arr[mid + k])
       arr[mid] ---------- x ---------------- arr[mid + k]
```

Let's trace each case algebraically:

1. **Case 1: $x \le arr[mid] \le arr[mid + k]$ ($x$ is to the left of both)**
   - Since both elements are $\ge x$, $arr[mid]$ is clearly closer to $x$ than $arr[mid + k]$.
   - Window A is closer than Window B. We should **NOT** shift right.
   - Formula check:
     $$x - arr[mid] \le 0 \quad \text{and} \quad arr[mid + k] - x > 0$$
     $$(\le 0) > (> 0) \implies \mathbf{False!}$$
   - Result: `high = mid` (moves left). **Exact desired behavior.**

2. **Case 2: $arr[mid] \le arr[mid + k] \le x$ ($x$ is to the right of both)**
   - Since both elements are $\le x$, $arr[mid + k]$ is closer to $x$ than $arr[mid]$.
   - Window B is strictly closer than Window A. We **MUST** shift right!
   - Formula check:
     $$x - arr[mid] = (x - arr[mid + k]) + (arr[mid + k] - arr[mid])$$
     Since $arr[mid + k] \ge arr[mid]$, $x - arr[mid] > arr[mid + k] - x$ holds true whenever $x > arr[mid + k]$.
     Even if $x = arr[mid + k]$, $x - arr[mid] > 0$ while $arr[mid + k] - x = 0 \implies (> 0) > 0 \implies \mathbf{True!}$
   - Result: `low = mid + 1` (shifts right). **Exact desired behavior.**

3. **Case 3: $arr[mid] < x < arr[mid + k]$ ($x$ is sandwiched in between)**
   - The absolute distance from $x$ to $arr[mid]$ is literally:
     $$|arr[mid] - x| = x - arr[mid]$$
   - The absolute distance from $x$ to $arr[mid + k]$ is literally:
     $$|arr[mid + k] - x| = arr[mid + k] - x$$
   - Therefore, the expression:
     $$(x - arr[mid]) > (arr[mid + k] - x)$$
     is **100% equivalent to** $|arr[mid] - x| > |arr[mid + k] - x|$!
   - If distance to $arr[mid]$ is greater, `arr[mid + k]` is closer $\implies \mathbf{True} \implies low = mid + 1$.
   - If distance to $arr[mid]$ is smaller or equal, `arr[mid]` is closer/tied $\implies \mathbf{False} \implies high = mid$.

> **Summary:** The single expression `x - arr[mid] > arr[mid + k] - x` correctly computes relative proximity across all real number configurations without needing branching or `Math.abs()`.

---

#### Question 4: Why strict `>` and not `>=`? (The Tie-Breaking Lemma)
LeetCode 658 specifies:
> If $|a - x| == |b - x|$, the smaller value is preferred ($a < b$).

Suppose the distances are identical:
$$|arr[mid] - x| == |arr[mid + k] - x| \iff x - arr[mid] == arr[mid + k] - x$$
Because $arr[mid] < arr[mid + k]$, the tie-breaking rule dictates that **we must prefer $arr[mid]$ over $arr[mid + k]$**!
- If we used `>=`:
  Equal distances would evaluate to `True`, executing `low = mid + 1`. This would discard $arr[mid]$ and pick the larger $arr[mid + k]$, **violating the tie-breaking rule**!
- By using strict `>`:
  Equal distances evaluate to `False`, executing `high = mid`. This preserves $arr[mid]$ inside the candidate window, **perfectly honoring the tie-breaking contract**!

---

### 📈 Proof of Monotonicity (Why Binary Search is Valid)

Let us define the evaluation function $f(mid)$:
$$f(mid) = (x - arr[mid]) - (arr[mid + k] - x)$$

As $mid$ increases from $0$ to $n - k$:
- $arr[mid]$ is non-decreasing $\implies (x - arr[mid])$ is **non-increasing** ($\searrow$).
- $arr[mid + k]$ is non-decreasing $\implies -(arr[mid + k] - x)$ is **non-increasing** ($\searrow$).
- Therefore, their sum $f(mid)$ is a **monotonically non-increasing function**!

The condition `f(mid) > 0` produces a monotonic boolean pattern across all candidate indices:
```text
mid:         0      1      2     ...    i-1      i     i+1   ...   n-k
f(mid) > 0:  T      T      T     ...     T      [F]     F    ...    F
                                                 ↑
                                   First False is the Optimal Window Start!
```

Because `low < high` with `low = mid + 1` (on `True`) and `high = mid` (on `False`), binary search reliably converges on index `i`—the **First False**—which is the optimal window starting index.

---

### 🎬 Concrete Step-by-Step Execution Trace

Let $arr = [1, 2, 3, 4, 5]$, $k = 4$, $x = 3$.  
Search space for window start: `low = 0`, `high = arr.length - k = 5 - 4 = 1`.

```text
Iteration 1:
- low = 0, high = 1
- mid = 0 + (1 - 0) / 2 = 0
- arr[mid] = arr[0] = 1
- arr[mid + k] = arr[0 + 4] = arr[4] = 5
- Compare:
  distLeft  = x - arr[mid]     = 3 - 1 = 2
  distRight = arr[mid + k] - x = 5 - 3 = 2
- Condition: distLeft > distRight => 2 > 2 is FALSE! (Tie favors left element 1)
- Action: high = mid = 0

Loop terminates (low == high == 0).
Optimal window starts at index 0.
Window elements [0 ... 0 + 4 - 1] = arr[0 ... 3] = [1, 2, 3, 4]. (Matches expected output!)
```

---

## 4. Subtle Pitfalls & Edge Cases

1. **Integer Overflow During Distance Difference:**  
   Constraints state $-10^4 \le arr[i], x \le 10^4$. The maximum difference is $10^4 - (-10^4) = 2 \cdot 10^4$, safely fitting in a standard 32-bit signed integer. If values were up to $10^9$, `(long) x - arr[mid]` would be required.
2. **Tie-Breaking Strict Inequality:**  
   In the condition `if (x - arr[mid] > arr[mid + k] - x)`, strict `>` is essential!  
   If distances are equal, `x - arr[mid] == arr[mid + k] - x`. Since `arr[mid] < arr[mid + k]`, we must keep `arr[mid]`, meaning we should NOT advance `low`. Hence, strict `>` ensures ties fall into `high = mid`.
3. **$k == n$ Boundary:**  
   When $k == n$, `high = n - k = 0`. The loop `while (low < high)` does not execute at all, immediately returning the entire array $[0 \dots n - 1]$.
4. **$x$ Out of Array Bounds:**  
   - $x < arr[0]$: Binary search terminates with $low = 0$, taking first $k$ elements.
   - $x > arr[n - 1]$: Binary search terminates with $low = n - k$, taking last $k$ elements.

---

## 5. Comparison Table of All Approaches

| Approach | Time Complexity | Auxiliary Space | Pros | Cons | Interview Recommendation |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Custom Sort** | $O(n \log n)$ | $O(n)$ | Easiest 2-line implementation. | Violates sorted array property; too slow for large $n$. | Baseline only. |
| **2. Max Heap of size $k$** | $O(n \log k)$ | $O(k)$ | Good for unsorted / streaming data. | Ignores pre-sorted array order. | Good follow-up for streaming. |
| **3. Shrink Two Pointers** | $O(n - k)$ | $O(1)$ | Simple pointer movement from array ends inwards. | Slower than $O(\log n)$ when $n - k$ is large. | Clean intuitive alternative. |
| **4. BS Anchor + 2-Pointer Expand (User)** | $\mathbf{O(\log n + k)}$ | $O(k)$ | Intuitive, handles $k \ll n$ exceptionally well; `Deque` preserves sorting. | Extra deque allocation and sentinel handling. | ⭐ **Excellent interview solution.** |
| **5. BS Window Left Index (Optimal)** | $\mathbf{O(\log(n - k) + k)}$ | $\mathbf{O(1)}$ | Optimal time complexity; no sentinels; zero pointer bookkeeping. | Requires the $mid$ vs $mid + k$ subarray deduction. | 🏆 **Globally Optimal Interviewer Favorite.** |

---

## 6. Interview Follow-Up Questions

### Follow-Up 1: What if the data is a continuous stream rather than a static array?
- **Answer:** If numbers arrive via an unbounded stream and we must continuously maintain the $k$ closest elements to $x$:
  - Maintain a **Max-Heap** of size $k$ ordered by $(|val - x|, val)$ descending.
  - For each new element, if it is closer than the heap's top element, pop top and push new element.
  - Time per streaming item: $O(\log k)$.

### Follow-Up 2: What if the array is massive ($10^{12}$ elements) stored across distributed shards on disk?
- **Answer:** We cannot perform random-access two-pointer expansion easily across network shards.  
  However, with **Binary Search on the Window Left Index**, we only perform $O(\log(n - k)) \approx 40$ random chunk accesses to locate the exact starting shard and offset, followed by a single sequential streaming read of $k$ elements!
