# Fair Candy Swap (LeetCode 888)

> **Pattern:** `Pattern 01: Equation-Driven Exact Lookup`  
> **Curriculum Phase:** `Phase 1: Associated Practice`  
> **LeetCode #:** `LC 888`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = bobSizes.length - 1 (Sorted array)` |
| **2. Monotonic Predicate** | `bobSizes[mid] == target, where target = alice + (sumB - sumA) / 2` |
| **3. Target Type** | **Exact Match** |
| **4. Boundary Invariant** | For each candy in aliceSizes, compute required target y = x + delta; binary search sorted bobSizes in O(log m). |
| **5. Edge Cases & Hazards** | Negative delta, odd delta (guaranteed valid by problem constraints). |

---

## ChatGPT Pattern Mastery Insight

> Translating word constraints into an algebraic equation and executing logarithmic binary search lookups.

---


## 1. Problem Statement

Alice and Bob have a different total number of candies. You are given two integer arrays `aliceSizes` and `bobSizes` where:
* `aliceSizes[i]` is the number of candies in the $i$-th box owned by Alice.
* `bobSizes[j]` is the number of candies in the $j$-th box owned by Bob.

Since they are friends, they would like to exchange **exactly one candy box each** so that after the exchange, they both have the **same total amount of candy**.
* The total amount of candy a person has is the sum of the number of candies in each box they own.

Return an integer array `ans` of size 2:
* `ans[0]` is the box of candy Alice must give.
* `ans[1]` is the box of candy Bob must give.

If there are multiple answers, you may return **any one of them**. It is guaranteed that at least one valid answer exists.

---

### Examples

#### Example 1
```text
Input: aliceSizes = [1, 1], bobSizes = [2, 2]
Output: [1, 2]
Explanation: 
  Alice sum = 1 + 1 = 2
  Bob sum   = 2 + 2 = 4
  If Alice gives 1 and Bob gives 2:
    Alice new sum = 2 - 1 + 2 = 3
    Bob new sum   = 4 - 2 + 1 = 3
  Both sums are equal (3 == 3).
```

#### Example 2
```text
Input: aliceSizes = [1, 2], bobSizes = [2, 3]
Output: [1, 2]
Explanation:
  Alice sum = 3, Bob sum = 5
  Target difference: (5 - 3) / 2 = 1
  If Alice gives 1 and Bob gives 2 (where 2 - 1 = 1):
    Alice new sum = 3 - 1 + 2 = 4
    Bob new sum   = 5 - 2 + 1 = 4
```

#### Example 3
```text
Input: aliceSizes = [2], bobSizes = [1, 3]
Output: [2, 3]
Explanation:
  Alice sum = 2, Bob sum = 4
  If Alice gives 2 and Bob gives 3:
    Alice new sum = 2 - 2 + 3 = 3
    Bob new sum   = 4 - 3 + 2 = 3
```

---

### Constraints
* $1 \le \text{aliceSizes.length}, \text{bobSizes.length} \le 10^4$
* $1 \le \text{aliceSizes}[i], \text{bobSizes}[j] \le 10^5$
* Alice and Bob have a different total amount of candy.
* At least one valid answer is guaranteed to exist.

---

# 2. Core Mental Model: The Algebraic Balance Equation

At first glance, this problem appears to involve testing all pairs of candy boxes ($O(n \cdot m)$).
However, with basic algebra, we can eliminate a whole degree of freedom and turn this into a **1D Search Problem**.

### Mathematical Derivation

Let:
* $S_A = \sum \text{aliceSizes}$
* $S_B = \sum \text{bobSizes}$
* $x \in \text{aliceSizes}$ (the box Alice gives to Bob)
* $y \in \text{bobSizes}$ (the box Bob gives to Alice)

After the swap:
$$\text{Alice's New Sum} = S_A - x + y$$
$$\text{Bob's New Sum} = S_B - y + x$$

For the exchange to be fair:
$$S_A - x + y = S_B - y + x$$

Rearranging the terms:
$$2y - 2x = S_B - S_A$$
$$2(y - x) = S_B - S_A$$
$$y - x = \frac{S_B - S_A}{2}$$

$$\boxed{y = x + \frac{S_B - S_A}{2}}$$

Let $\Delta = \frac{S_B - S_A}{2}$.
Then for every candidate box $x$ that Alice could give, Bob **must** give a box of size:
$$y = x + \Delta$$

```text
    ┌──────────────────────────────────────────────────────────┐
    │               Alice gives x, Bob gives y                 │
    │                                                          │
    │     Bob must supply exactly:   y = x + (S_B - S_A) / 2   │
    └─────────────────────────────┬────────────────────────────┘
                                  │
                  For each x in aliceSizes:
                                  │
               Does y exist in Bob's candy boxes?
               ┌──────────────────┴──────────────────┐
               ▼                                     ▼
        Binary Search                         HashSet Lookup
       (Sort Bob's array)                      O(1) average
         O(log m) time
```

### Key Algebraic Observations:
1. **$(S_B - S_A)$ is always even:** Because $2(y - x) = S_B - S_A$, the difference between their initial totals must be divisible by 2.
2. **$\Delta$ can be negative:** If Alice has more candies than Bob ($S_A > S_B$), then $\Delta < 0$. This means $y = x - |\Delta|$, so Bob gives a smaller box than Alice gives. The equation works symmetrically for both positive and negative $\Delta$.
3. **Reduction to 2-Sum / Exact Search:** The problem is now equivalent to: *"For each $x$, does Bob have the complement $y = x + \Delta$?"*

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int[] fairCandySwap(int[] aliceSizes, int[] bobSizes) {
        long aSum = 0;
        long bSum = 0;

        for (int aNum : aliceSizes) aSum += aNum;
        for (int bNum : bobSizes)   bSum += bNum;

        int diff = (int)(bSum - aSum);
        Arrays.sort(bobSizes);

        for (int aNum : aliceSizes) {
            int toFind = aNum + diff / 2;
            int bNum = numExist(toFind, bobSizes);
            if (bNum != -1) return new int[]{aNum, bNum};
        }
        return null;
    }

    public int numExist(int x, int[] bobSizes) {
        int low = 0;
        int high = bobSizes.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (bobSizes[mid] == x) return bobSizes[mid];
            else if (bobSizes[mid] > x) high = mid - 1;
            else low = mid + 1;
        }

        return -1;
    }
}
```

### Engineering Highlights & Analysis:
1. **64-bit Summation (`long`):**
   - Maximum elements = $10^4$, maximum box size = $10^5$.
   - Max total sum = $10^4 \times 10^5 = 10^9$.
   - Although $10^9$ fits inside signed 32-bit `int` ($2.14 \times 10^9$), using `long` guarantees immunity against integer overflow.
2. **Sorting the Right Target Array:**
   - Sorting `bobSizes` costs $O(m \log m)$.
   - Each lookup in `bobSizes` takes $O(\log m)$.
   - For $n$ elements in `aliceSizes`, the search phase takes $O(n \log m)$.
   - Total time: $O(m \log m + n \log m) = O((n + m) \log m)$.
3. **Clean Exact-Match Binary Search:**
   - Standard 3-branch binary search with `low <= high` and `low + (high - low) / 2` to prevent pointer midpoint overflow.

---

# 4. All Alternative & Optimal Implementations

---

### Approach 1: Binary Search (User's Solution)
* Sort Bob's array, then binary search for $y = x + \Delta$ for each $x \in \text{aliceSizes}$.
* **Time Complexity:** $O((n + m) \log m)$
* **Space Complexity:** $O(1)$ auxiliary (or $O(\log m)$ for the internal sort stack).

```java
public int[] fairCandySwapBinarySearch(int[] aliceSizes, int[] bobSizes) {
    long aSum = 0, bSum = 0;
    for (int a : aliceSizes) aSum += a;
    for (int b : bobSizes) bSum += b;

    int delta = (int) ((bSum - aSum) / 2);
    Arrays.sort(bobSizes);

    for (int x : aliceSizes) {
        int targetY = x + delta;
        int low = 0, high = bobSizes.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (bobSizes[mid] == targetY) return new int[]{x, targetY};
            else if (bobSizes[mid] < targetY) low = mid + 1;
            else high = mid - 1;
        }
    }
    return new int[0];
}
```

---

### Approach 2: HashSet / Hash Table (Globally Optimal $O(n + m)$)
Instead of binary searching in $O(\log m)$, insert all elements of `bobSizes` into a hash set for $O(1)$ average lookups:

```java
public int[] fairCandySwapHashSet(int[] aliceSizes, int[] bobSizes) {
    long aSum = 0, bSum = 0;
    for (int a : aliceSizes) aSum += a;
    for (int b : bobSizes) bSum += b;

    int delta = (int) ((bSum - aSum) / 2);

    Set<Integer> bobSet = new HashSet<>();
    for (int b : bobSizes) {
        bobSet.add(b);
    }

    for (int x : aliceSizes) {
        if (bobSet.contains(x + delta)) {
            return new int[]{x, x + delta};
        }
    }

    return new int[0];
}
```
* **Time Complexity:** $O(n + m)$ average
* **Space Complexity:** $O(m)$ auxiliary space

---

### Approach 3: Boolean Array / Direct Address Table (Fastest in Practice)
From the problem constraints, every box has size $1 \le \text{bobSizes}[j] \le 100,000$.
Instead of object allocation and hash collisions in `HashSet<Integer>`, use a primitive `boolean[] present = new boolean[100001]`:

```java
public int[] fairCandySwapBooleanArray(int[] aliceSizes, int[] bobSizes) {
    long aSum = 0, bSum = 0;
    for (int a : aliceSizes) aSum += a;
    for (int b : bobSizes) bSum += b;

    int delta = (int) ((bSum - aSum) / 2);

    boolean[] presentInBob = new boolean[100001];
    for (int b : bobSizes) {
        presentInBob[b] = true;
    }

    for (int x : aliceSizes) {
        int targetY = x + delta;
        if (targetY >= 1 && targetY <= 100000 && presentInBob[targetY]) {
            return new int[]{x, targetY};
        }
    }

    return new int[0];
}
```
* **Time Complexity:** $O(n + m)$ strictly (no hash collisions, CPU cache-friendly)
* **Space Complexity:** $O(M)$ where $M = 100,001$ bytes ($\approx 100\text{ KB}$), negligible in memory.

---

### Approach 4: Two Pointers (After Sorting Both Arrays)
Sort both arrays, then use two pointers to find the matching pair:

```java
public int[] fairCandySwapTwoPointers(int[] aliceSizes, int[] bobSizes) {
    long aSum = 0, bSum = 0;
    for (int a : aliceSizes) aSum += a;
    for (int b : bobSizes) bSum += b;

    int delta = (int) ((bSum - aSum) / 2);

    Arrays.sort(aliceSizes);
    Arrays.sort(bobSizes);

    int i = 0, j = 0;
    while (i < aliceSizes.length && j < bobSizes.length) {
        int diff = bobSizes[j] - aliceSizes[i];
        if (diff == delta) {
            return new int[]{aliceSizes[i], bobSizes[j]};
        } else if (diff < delta) {
            j++; // need larger bobSize
        } else {
            i++; // need larger aliceSize
        }
    }

    return new int[0];
}
```
* **Time Complexity:** $O(n \log n + m \log m)$ for sorting + $O(n + m)$ for two-pointer traversal.
* **Space Complexity:** $O(1)$ auxiliary.

---

# 5. Comparison Table

| Approach | Time Complexity | Auxiliary Space | Cache Friendliness | Pros | Cons |
|:---|:---|:---|:---|:---|:---|
| **Binary Search** *(User)* | **$O((n + m) \log m)$** | **$O(1)$** | High | Low memory footprint, no hash overhead | Slower than $O(n + m)$ |
| **HashSet** | **$O(n + m)$** avg | $O(m)$ | Moderate | Optimal asymptotic time complexity | Boxing (`Integer`), hash collisions |
| **Boolean Array** | **$O(n + m)$** strict | $O(\max(B))$ | **Highest** | **Fastest in practice**, 0 collisions | Requires bounded box sizes ($\le 10^5$) |
| **Two Pointers** | $O(n \log n + m \log m)$ | $O(1)$ | High | No extra memory, clean monotonic logic | Slower due to sorting both arrays |
| **Brute Force** | $O(n \cdot m)$ | $O(1)$ | High | Trivial to write | TLE on $10^4 \times 10^4 = 10^8$ ops |

---

# 6. Subtle Pitfalls & Edge Cases

1. **Negative $\Delta$ ($S_A > S_B$):**
   - If Alice has more candy than Bob, $\Delta = (S_B - S_A) / 2 < 0$.
   - Example: Alice has `[3, 5]` (sum = 8), Bob has `[2]` (sum = 2). $\Delta = (2 - 8) / 2 = -3$.
   - Target $y = x - 3$. If Alice gives 5, Bob gives $5 - 3 = 2$.
   - New sums: Alice: $8 - 5 + 2 = 5$; Bob: $2 - 2 + 5 = 5$.
   - Ensure target bounds checking doesn't reject valid negative deltas.
2. **Asymmetric Array Sizes ($m \ll n$ or $n \ll m$):**
   - In Binary Search, always sort the **smaller** array and iterate over the larger array.
   - If $|\text{Bob}| \ll |\text{Alice}|$, sort Bob ($m \log m + n \log m$).
   - If $|\text{Alice}| \ll |\text{Bob}|$, sort Alice and search for $x = y - \Delta$ ($n \log n + m \log n$).
3. **Integer Arithmetic with Even/Odd:**
   - Difference $S_B - S_A$ is always guaranteed to be an even number because $2(y - x) = S_B - S_A$.
   - If it were odd, no single box swap could ever equalize their sums.
4. **Duplicate Box Sizes:**
   - Both `aliceSizes` and `bobSizes` may contain duplicate values (e.g., `[1, 1]`, `[2, 2]`).
   - The problem guarantees that returning *any* valid pair is acceptable. Duplicate values in `bobSizes` do not break binary search or hash set lookups.

---

# 7. Classic Interview Follow-Up Questions

### Follow-up 1: *"What if the maximum candy box size is $10^9$ instead of $10^5$?"*
* The Boolean Array approach would require $10^9$ booleans ($\approx 1\text{ GB}$ memory), causing an `OutOfMemoryError`.
* **Solution:** Switch to **HashSet** ($O(m)$ memory) or **Binary Search** ($O(1)$ memory).

### Follow-up 2: *"What if Bob's candy boxes are stored in an external read-only sorted file or database?"*
* **Binary Search** is ideal because Bob's collection is already sorted and cannot be loaded into memory or mutated. We can perform $O(\log m)$ disk seeks per Alice box without constructing a hash table.

### Follow-up 3: *"What if Alice and Bob are allowed to swap $k$ boxes instead of just 1 box?"*
* For $k = 2$, this reduces to a variation of 4-Sum or subset-sum partition (NP-Complete for general $k$, solvable with Dynamic Programming / Knapsack if sum bounds are modest).
