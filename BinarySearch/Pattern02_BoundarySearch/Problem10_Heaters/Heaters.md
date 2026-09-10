# Problem 10: Heaters (LeetCode 475)

> **Pattern:** `Pattern 02: Boundary Search (Closest Boundary Elements / Lower Bound)`  
> **Curriculum Phase:** `Phase 2: Boundary Search & Range Queries (Problem 10 in Roadmap)`  
> **LeetCode #:** `LC 475`  
> **Difficulty:** `Medium`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | Sorted array of heater coordinates: `heaters` (range $0$ to $m - 1$). |
| **2. Monotonic Predicate** | **Left Heater (Last $\le$ house):** $heaters[mid] \le house$ (`T T T [T] F F`). <br>**Right Heater (First $\ge$ house):** $heaters[mid] \ge house$ (`F F F [T] T T`). |
| **3. Target Type** | **Closest Boundary Match:** Compare distance to immediate left heater and immediate right heater; take the minimum. |
| **4. Boundary Invariant** | Sort `heaters`. For each `house`: find index $j = \text{lowerBound}(house)$. The closest heaters are candidates at index $j$ and $j - 1$. The required radius for this house is $\min(|house - heaters[j]|, |house - heaters[j - 1]|)$. Overall answer is $\max$ over all houses. |
| **5. Edge Cases & Hazards** | House before all heaters (no left heater $\implies$ distance $\infty$); house after all heaters (no right heater $\implies$ distance $\infty$); house sitting directly on a heater (distance $0$); coordinates up to $10^9$. |

---

## ChatGPT Pattern Mastery Insight

> **The "Closest Element" Reduction to Boundary Search:**  
> A classic interview pitfall is trying to binary search for the "closest" element directly. But "closeness" ($|x - target|$) is **not monotonic**—it decreases as you approach the target, hits zero, and increases as you move away (a V-shaped bitonic curve).
> 
> How do we binary search non-monotonic distance?  
> **By reducing it to boundary search!**
> 1. In a sorted array, any query point $Q$ falls between two adjacent elements: $A \le Q \le B$.
> 2. $A$ is the **Last True $\le Q$** (`floor`).
> 3. $B$ is the **First True $\ge Q$** (`ceiling` / `lower_bound`).
> 4. The closest element to $Q$ is guaranteed to be either $A$ or $B$.
> 
> This powerful reduction solves dozens of closest-point and interval-stabbing interview questions in $O(\log m)$.

---

## 1. Problem Statement

Winter is coming! During the contest, your first job is to design a standard heating radius for your heaters so that all the houses are covered.

You are given an array of integers `houses` and an array of integers `heaters`. Both represent coordinates of houses and heaters on a 1D line.

Return the **minimum radius** $R$ such that **every house is within radius $R$ of at least one heater**.

> Note: All heaters warm simultaneously, and their warm radius covers any house whose distance to the heater is $\le R$.

### Example 1
```text
Input: houses = [1, 2, 3], heaters = [2]
Output: 1
Explanation: Only one heater at position 2. 
If radius is 1, it covers houses at positions [1, 2, 3] (|1 - 2| = 1, |2 - 2| = 0, |3 - 2| = 1).
```

### Example 2
```text
Input: houses = [1, 2, 3, 4], heaters = [1, 4]
Output: 1
Explanation: Heaters at positions 1 and 4.
Radius 1 covers [0..2] and [3..5], which encompasses all houses.
```

### Example 3
```text
Input: houses = [1, 5], heaters = [2]
Output: 3
Explanation: The heater at 2 needs radius 3 to reach house 5 (|5 - 2| = 3).
```

### Constraints
* $1 \le \text{houses.length}, \text{heaters.length} \le 3 \times 10^4$
* $1 \le \text{houses}[i], \text{heaters}[i] \le 10^9$

---

## 2. Core Mental Model: Max of Mins

The mathematical formulation:
$$R = \max_{h \in \text{houses}} \left( \min_{t \in \text{heaters}} |h - t| \right)$$

* **Inner Min:** For a specific house $h$, which heater is closest?
  * After sorting `heaters`, $h$ sits between $heaters[j - 1]$ and $heaters[j]$.
  * Nearest distance is $\min(h - heaters[j - 1], heaters[j] - h)$.
* **Outer Max:** The radius $R$ must be large enough to cover the *most isolated* house in the entire city.

```text
Heaters:      [    10    ]───────────[    30    ]───────────[    70    ]
Houses:                 14       22                          75
Dist to left:            4       12                           5
Dist to right:          16        8                        (none)
Min dist:                4        8                           5

Required Radius R = max(4, 8, 5) = 8
```

---

## 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public int findRadius(int[] houses, int[] heaters) {
        Arrays.sort(heaters);
        int maxRadius = 0;
        for (int house : houses) {
            int left = leftHeater(house, heaters);
            int right = rightHeater(house, heaters);

            int leftRadius = left == -1 ? Integer.MAX_VALUE : house - left;
            int rightRadius = right == -1 ? Integer.MAX_VALUE : right - house;

            maxRadius = Math.max(maxRadius, Math.min(leftRadius, rightRadius));
        }   
        return maxRadius;
    }

    public int leftHeater(int house, int[] heaters) {
        int low = 0, high = heaters.length - 1;
        // Last True: heaters[mid] <= house
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (heaters[mid] > house) high = mid - 1;
            else low = mid + 1;
        }
        return high == -1 ? -1 : heaters[high];
    }

    public int rightHeater(int house, int[] heaters) {
        int low = 0, high = heaters.length;
        // First True: heaters[mid] >= house
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (heaters[mid] < house) low = mid + 1;
            else high = mid;
        }
        return high == heaters.length ? -1 : heaters[high];
    }
}
```

### Invariant & Boundary Analysis:
1. **`leftHeater` (Floor / Last True):**
   * Uses closed interval $[0, m - 1]$.
   * When `heaters[mid] <= house`, it advances right (`low = mid + 1`).
   * When the loop ends, `high` lands exactly on the largest heater $\le house$, or `-1` if all heaters are to the right.
2. **`rightHeater` (Ceiling / First True):**
   * Uses half-open interval $[0, m)$.
   * When `heaters[mid] < house`, it advances right (`low = mid + 1`), else contracts `high = mid`.
   * When loop ends, `high` lands on the smallest heater $\ge house$, or $m$ if all heaters are to the left.
3. **Sentinels:**
   * Handled with `Integer.MAX_VALUE` so that `Math.min` picks the valid side.

---

## 4. Key Optimizations & Alternative Approaches

### Approach 1: Single Binary Search Call per House ($2\times$ Speedup)
Notice that if `rightHeater` returns index $j = \text{lowerBound}(house)$, the left heater is **always at index $j - 1$**!
You never need to perform two separate binary searches:

```java
public int findRadiusOptimized(int[] houses, int[] heaters) {
    Arrays.sort(heaters);
    int maxRadius = 0;
    int m = heaters.length;

    for (int house : houses) {
        int low = 0, high = m;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (heaters[mid] < house) low = mid + 1;
            else high = mid;
        }

        // high is first heater >= house (right neighbor)
        int distRight = (high < m) ? heaters[high] - house : Integer.MAX_VALUE;
        // high - 1 is last heater <= house (left neighbor)
        int distLeft = (high > 0) ? house - heaters[high - 1] : Integer.MAX_VALUE;

        maxRadius = Math.max(maxRadius, Math.min(distLeft, distRight));
    }
    return maxRadius;
}
```

---

### Approach 2: Two Pointers ($O((n + m) \log \dots)$ Sort + $O(n + m)$ Scan)

The Two-Pointer approach replaces $n$ individual binary searches with a single, linear **$O(n + m)$ sweep** across the number line.

#### 1. The Core Intuition: "No Looking Back"
In Binary Search, we only sort `heaters`. Because `houses` can be in random order, for every house we must search the entire heaters array from scratch in $O(\log m)$.

**What happens if we sort BOTH `houses` and `heaters`?**

Imagine walking down a street from left to right:
* You are at House $H_1$, and the closest heater to you is Heater $T_k$.
* You now take a step forward to House $H_2$ (where $H_2 \ge H_1$).
* **Can an earlier heater ($T_{k-1}$) ever be closer to $H_2$ than to $H_1$?**
  * **No!** Because you moved to the right, moving back to the left would only increase the distance.
  * Therefore, the closest heater for $H_2$ is **guaranteed to be at index $k$ or further to the right**!

> **The Invariant:** As the house pointer moves to the right, the heater pointer **never needs to move backward**. It only moves forward or stays in place.

```java
public int findRadiusTwoPointers(int[] houses, int[] heaters) {
    Arrays.sort(houses);
    Arrays.sort(heaters);

    int i = 0; // Pointer to the current heater
    int maxRadius = 0;

    for (int house : houses) {
        // While the NEXT heater is closer (or equally close) to this house, advance
        while (i < heaters.length - 1 &&
               Math.abs(heaters[i + 1] - house) <= Math.abs(heaters[i] - house)) {
            i++;
        }
        
        // heaters[i] is now guaranteed to be the closest heater to this house
        int dist = Math.abs(heaters[i] - house);
        maxRadius = Math.max(maxRadius, dist);
    }

    return maxRadius;
}
```

#### 2. Visual Step-by-Step Walkthrough
Trace with `houses = [1, 2, 3, 5, 8]` and `heaters = [2, 7]`:

```text
Number Line:   0   1   2   3   4   5   6   7   8
Houses:            H   H   H       H           H
Heaters:               T                   T
                       (i=0)               (i=1)
```

* **House at pos 1:**
  * Dist to `heaters[0] = 2`: $|2 - 1| = 1$
  * Dist to `heaters[1] = 7`: $|7 - 1| = 6$
  * Is next heater closer? Is $6 \le 1$? **False.** $\implies$ Stay at `i = 0`. Best dist = **1**.
* **House at pos 2:**
  * Dist to `heaters[0] = 2`: $|2 - 2| = 0$
  * Dist to `heaters[1] = 7`: $|7 - 2| = 5$
  * Is next heater closer? Is $5 \le 0$? **False.** $\implies$ Stay at `i = 0`. Best dist = **0**.
* **House at pos 3:**
  * Dist to `heaters[0] = 2`: $|2 - 3| = 1$
  * Dist to `heaters[1] = 7`: $|7 - 3| = 4$
  * Is next heater closer? Is $4 \le 1$? **False.** $\implies$ Stay at `i = 0`. Best dist = **1**.
* **House at pos 5:**
  * Dist to `heaters[0] = 2`: $|2 - 5| = 3$
  * Dist to `heaters[1] = 7`: $|7 - 5| = 2$
  * Is next heater closer? Is $2 \le 3$? **True!** $\implies$ Advance `i++` to `i = 1`. Best dist = **2**.
* **House at pos 8:**
  * `i = 1` (last heater). Dist to `heaters[1] = 7`: $|7 - 8| = 1$. Best dist = **1**.

$$\text{maxRadius} = \max(1, 0, 1, 2, 1) = \mathbf{2}$$

#### 3. Why is the Scan Phase $O(n + m)$ and NOT $O(n \times m)$?
* The `for (house : houses)` loop runs $n$ times.
* The inner `while` loop only increments `i++`.
* Crucially, **`i` is never reset to 0**. It only advances from `0` to `m - 1`.
* Thus, across all $n$ houses combined, `i++` executes **at most $m - 1$ times total**.
* The amortized time complexity of the entire scan is strictly **$O(n + m)$**.

---

### Approach 3: Binary Search on Answer Space (Pattern 05)
Instead of searching heaters for each house, we can binary search the **radius itself** over $[0, 10^9]$:
* `canCover(radius)`: Place heaters and verify greedily whether all houses fall within $\pm R$.
* Time: $O((n + m) \log(\text{maxRadius}))$.
* Proves the deep interconnectedness between Boundary Search (Pattern 02) and Answer Space Search (Pattern 05).

---

## 5. Comparison Table

| Approach | Time Complexity | Space Complexity | Pros | Cons | Best Use Case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. User: Dual Binary Search** | $O((m + n) \log m)$ | $O(1)$ auxiliary | Clear separation of Left and Right concepts | Does 2 binary searches per house | **Great for learning invariants** |
| **2. Single Binary Search** | $O((m + n) \log m)$ | $O(1)$ auxiliary | $2\times$ faster search, no need to sort houses | Must handle index $j - 1$ bounds | **Top interview standard** |
| **3. Two Pointers** | $O(n \log n + m \log m)$ | $O(1)$ auxiliary | $O(n + m)$ linear scan after sorting | Must sort houses too | Great when houses are pre-sorted |
| **4. Binary Search on Answer** | $O((n + m) \log R)$ | $O(1)$ auxiliary | Demonstrates answer-space paradigm | More verbose feasibility check | Systems / range queries |

---

## 6. Interview Follow-Up Questions

### Q1: What if `houses` is already sorted when received?
* **Answer:** Use the Two-Pointer approach! Sorting only takes $O(m \log m)$ for heaters, and the entire search finishes in $O(n + m)$ without any per-house binary search overhead.

### Q2: What if heaters can have different individual heating powers $R_j$?
* **Answer:** Each heater now has its own interval $[heaters[j] - R_j, heaters[j] + R_j]$. We merge these intervals into disjoint segments in $O(m \log m)$, then binary search whether each house falls inside a valid interval.
