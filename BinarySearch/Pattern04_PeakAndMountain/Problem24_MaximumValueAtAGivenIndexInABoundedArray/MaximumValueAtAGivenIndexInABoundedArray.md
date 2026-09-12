# Problem 24: Maximum Value at a Given Index in a Bounded Array (LeetCode 1802 - Medium)

---

## 1. Problem Statement & Rules

You are given three positive integers: `n`, `index`, and `maxSum`. You want to construct an array `nums` (0-indexed) of length `n` satisfying:
1. `nums.length == n`
2. `nums[i]` is a **positive integer** for all 0 <= i < n (nums[i] >= 1).
3. |nums[i] - nums[i + 1]| <= 1 for all 0 <= i < n - 1 (adjacent elements differ by at most 1).
4. sum (from i=0 to n-1) nums[i] <= maxSum.
5. nums[index] is **maximized**.

Return the maximum possible value of `nums[index]`.

### Constraints
- 1 <= n <= maxSum <= 10^9
- 0 <= index < n

---

## 2. Core Mental Model: Binary Search on Answer Space + Greedy Mountain

```
           nums[index] = peakVal
                 /\
                /  \
               /    \
     Slope: -1/      \-1 Slope
             /        \
Floor = 1   ----      ----- Floor = 1
         [0 ... index ... n-1]
```

### Why Binary Search on Answer Space?
We want to maximize X = nums[index].
- If we fix nums[index] = X, what is the **minimal possible total sum** of the array?
- To minimize the total sum while adhering to |nums[i] - nums[i+1]| <= 1 and nums[i] >= 1:
  - From index, we must decrease values by 1 at each step to the left and to the right as fast as possible.
  - Once an element drops to 1, it cannot drop any lower (since nums[i] >= 1), so it must remain flat at 1 all the way to the array boundary.
- **Monotonicity:** As the peak value X increases, the minimal required sum minSum(X) strictly increases!
  ```text
  minSum(X_1) < minSum(X_2) for X_1 < X_2
  ```
- Therefore, the feasibility predicate P(X) = (minSum(X) <= maxSum) is monotonically decreasing:
  ```text
  [T, T, T, ..., T, T_max, F, F, ..., F]
  ```
- This is a textbook **Last True** binary search!

---

## 3. Arithmetic Progression Formulas for the Slope Sum

To compute the sum of count elements to one side of peakVal:
The ideal sequence starting immediately adjacent to the peak is:
```text
peakVal - 1, peakVal - 2, peakVal - 3, ...
```

There are two mutually exclusive cases:

### Case A: The Slope Reaches 1 Before Running Out of Elements (count >= peakVal - 1)
The sequence drops all the way from peakVal - 1 down to 1, and the remaining elements are all padded with 1:
- **Triangle sum (from 1 up to peakVal - 1):**
  ```text
  sum (over triangle) = ((peakVal - 1) * peakVal) / (2)
  ```
- **Padding sum (the flat floor of 1s):**
  ```text
  remaining = count - (peakVal - 1)
  ```
  ```text
  sum (over padding) = remaining * 1 = count - peakVal + 1
  ```
- **Total Side Sum:**
  ```text
  sideSum = ((peakVal - 1) * peakVal) / (2) + (count - peakVal + 1)
  ```

### Case B: The Slope Never Reaches 1 (count < peakVal - 1)
The sequence only drops count times and stops at a value strictly greater than 1.
The smallest value at the boundary is smallest = peakVal - count.
The elements are: smallest, smallest + 1, ..., peakVal - 1.
This is a trapezoid:
```text
sideSum = ((smallest + (peakVal - 1)) * count) / (2) = ((2 * peakVal - count - 1) * count) / (2)
```

---

## 4. Deep Walkthrough of User's Solution

The user correctly derived the arithmetic formulas and structured the Last True binary search:

```java
// Binary Search on Answer Space: [1, maxSum]
int low = 1, high = maxSum;
while (low <= high) {
    int mid = low + (high - low) / 2;
    if (!canBePeak(mid, n, index, maxSum)) {
        high = mid - 1; // Too large: minSum > maxSum
    } else {
        low = mid + 1;  // Feasible: try larger peak
    }
}
return high; // Last True: points to largest feasible peak
```

### Strengths of User's Solution
1. **Search Space:** `low = 1` and `high = maxSum` precisely capture the possible bounds.
2. **Invariant Handling:** `while (low <= high)` correctly terminates with `high` as the maximum valid answer.
3. **Overflow Defense:** Multiplications are cast to `(long)` to prevent 32-bit integer overflow when calculating products up to 10^9 * 10^9 = 10^18.

### Refinement: DRY (Don't Repeat Yourself)
Notice that the logic for `sumOfLeftElements` and `sumOfRightElements` is identical—the only difference is the element count (`elementsOnLeft = index` vs `elementsOnRight = n - index - 1`). 
Extracting a single helper `calculateSideSum(long count, long peakVal)` eliminates code duplication and reduces cognitive load during interviews.

---

## 5. Subtle Pitfalls & Edge Cases

1. **64-bit Integer Overflow:**
   - n <= 10^9 and maxSum <= 10^9.
   - A single slope sum can exceed 10^18 / 2, which overflows a standard 32-bit signed integer (`int` max is ~ 2 * 10^9).
   - **All slope sums and intermediate products must be calculated using `long`!**

2. **n = 1 Edge Case:**
   - If n = 1, index = 0. Left elements = 0, right elements = 0.
   - The formula must handle count = 0 gracefully without division by zero or negative bounds.
   - Result is simply maxSum.

3. **maxSum == n Edge Case:**
   - Every element must be >= 1. Since there are n elements and maxSum = n, the only valid array is [1, 1, ..., 1].
   - Peak value must be 1.

4. **Index at Boundaries:**
   - index = 0: Left count is 0, right count is n - 1.
   - index = n - 1: Left count is n - 1, right count is 0.

---

## 6. Comparison of Approaches

| Approach | Time Complexity | Space Complexity | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|
| **Linear Increment (O(maxSum))** | O(maxSum) | O(1) | Intuitive simulation | Times out (10^9 operations) | ❌ Unacceptable |
| **Direct Mathematical Closed Form** | O(1) | O(1) | Fastest possible | Extremely complex piecewise algebra (4+ quadratic cases) | ⚠️ Error-prone in interviews |
| **Binary Search on Answer Space (Optimal)** | O(log(maxSum)) | O(1) | Clean, robust, impossible to get wrong formulas, ~ 31 iterations | None | 🟢 **Globally Optimal & Standard** |

---

## 7. Interview Follow-Up Questions

1. **What if elements could be non-positive (nums[i] >= 0 or no lower bound)?**
   - If elements can be 0 or negative, there is no flat floor at 1. The slope continues descending into negative territory indefinitely, simplifying the formula into a pure symmetric triangle:
     ```text
     sideSum = ((peakVal - 1 + peakVal - count) * count) / (2)
     ```
2. **What if the step difference could be at most k instead of 1 (|nums[i] - nums[i+1]| <= k)?**
   - The slope drops by k each step: peakVal - k, peakVal - 2k, ... until hitting 1.
   - The number of steps to hit 1 becomes ceil( (peakVal - 1) / k ), and arithmetic progressions use common difference k.
3. **Can this be solved without binary search in O(1) time?**
   - Yes! By analyzing the total sum as a piecewise quadratic function of peakVal based on whether the slopes reach 1 or not, we can invert the quadratic equation using the quadratic formula \frac{-b +/- sqrt(b^2 - 4ac)}{2a}. However, this requires handling 4 distinct geometric regimes, making it rarely expected in interviews.
