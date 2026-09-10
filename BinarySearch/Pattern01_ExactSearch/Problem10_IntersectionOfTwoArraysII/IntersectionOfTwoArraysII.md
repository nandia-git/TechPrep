# Intersection of Two Arrays II — Complete Interview Guide

> **Pattern:** `Pattern 01: Duplicate-Aware Exact Search`  
> **Curriculum Phase:** `Phase 1: Associated Practice`  
> **LeetCode #:** `LC 350`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `Sub-ranges in sorted array / Two Pointers` |
| **2. Monotonic Predicate** | `nums1[i] == nums2[j]` |
| **3. Target Type** | **Exact Match with Frequency Retention** |
| **4. Boundary Invariant** | Sort both arrays; use binary search to locate matches while advancing lower bounds, or use Two Pointers for O(n + m) optimal scan. |
| **5. Edge Cases & Hazards** | Duplicate frequencies must match the minimum frequency in both arrays. |

---

## ChatGPT Pattern Mastery Insight

> Demonstrates how to handle duplicate constraints when transitioning from mathematical sets to multisets.

---


## 1. Problem Description

Given two integer arrays `nums1` and `nums2`, return an array of their **intersection**.

### Important Rules (Difference from Intersection I):
* Each element in the result must appear **as many times as it shows in both arrays** ($\min(\text{count}_1, \text{count}_2)$).
* The result can be returned in **any order**.

### Example 1
```text
nums1 = [1, 2, 2, 1]
nums2 = [2, 2]

Output: [2, 2]
Explanation: '2' appears twice in nums1 and twice in nums2. min(2, 2) = 2.
```

### Example 2
```text
nums1 = [4, 9, 5]
nums2 = [9, 4, 9, 8, 4]

Output: [4, 9] (or [9, 4])
Explanation: 
'4' appears once in nums1, twice in nums2 -> min(1, 2) = 1 time.
'9' appears once in nums1, twice in nums2 -> min(1, 2) = 1 time.
```

---

# 2. Key Differences: Intersection I vs. Intersection II

| Feature | LeetCode 349 (Intersection I) | LeetCode 350 (Intersection II) |
|:---|:---|:---|
| **Duplicates in Result** | Strictly **unique** | Preserves **multiplicity** ($\min(\text{count}_1, \text{count}_2)$) |
| **Example (`[2, 2]` & `[2, 2]`)** | `[2]` | `[2, 2]` |
| **Primary Data Structure** | `HashSet<Integer>` | `HashMap<Integer, Integer>` (Frequency Map) |
| **Binary Search Strategy** | Exact match, skip duplicate queries | Lower bound with **shifting `startIndex = idx + 1`** |
| **Two Pointer Movement** | Match: add once, skip duplicate values | Match: add element, advance **both** `i++` and `j++` |

---

# 3. Approach 1: Frequency Map (HashMap) — $O(m + n)$

This is the **optimal general-purpose solution** when arrays are unsorted.

### Algorithm:
1. Count the frequency of each element in the **smaller array** (to minimize memory).
2. Iterate through the second array:
   - If an element exists in the map with `count > 0`:
     - Add it to the answer.
     - Decrement its count in the map.
     - If count reaches `0`, remove it (or leave at 0).

```java
import java.util.*;

class Solution {
    public int[] intersect(int[] nums1, int[] nums2) {
        // Ensure nums1 is smaller to minimize hash map memory
        if (nums1.length > nums2.length) {
            return intersect(nums2, nums1);
        }

        Map<Integer, Integer> counts = new HashMap<>();
        for (int num : nums1) {
            counts.put(num, counts.getOrDefault(num, 0) + 1);
        }

        List<Integer> ans = new ArrayList<>();
        for (int num : nums2) {
            int count = counts.getOrDefault(num, 0);
            if (count > 0) {
                ans.add(num);
                counts.put(num, count - 1);
            }
        }

        int[] res = new int[ans.size()];
        for (int i = 0; i < ans.size(); i++) res[i] = ans.get(i);
        return res;
    }
}
```

### Complexity:
- **Time:** $O(m + n)$ — Single pass over both arrays.
- **Space:** $O(\min(m, n))$ — HashMap stores the frequencies of the smaller array.

---

# 4. Approach 2: Sorting + Two Pointers — $O(m \log m + n \log n)$ Time, $O(1)$ Space

If the arrays are already sorted (or if sorting in-place is permitted with $O(1)$ extra memory), Two Pointers is the cleanest approach.

### Algorithm:
1. Sort both arrays.
2. Initialize pointers $i = 0$ (for `nums1`) and $j = 0$ (for `nums2`).
3. While $i < \text{nums1.length}$ and $j < \text{nums2.length}$:
   - If `nums1[i] == nums2[j]`:
     - Match found! Add `nums1[i]` to answer.
     - Advance **both** pointers: `i++`, `j++` (consumes one pair).
   - If `nums1[i] < nums2[j]`: advance `i++`.
   - If `nums1[i] > nums2[j]`: advance `j++`.

```java
import java.util.*;

class Solution {
    public int[] intersect(int[] nums1, int[] nums2) {
        Arrays.sort(nums1);
        Arrays.sort(nums2);

        List<Integer> ans = new ArrayList<>();
        int i = 0, j = 0;

        while (i < nums1.length && j < nums2.length) {
            if (nums1[i] == nums2[j]) {
                ans.add(nums1[i]);
                i++;
                j++;
            } else if (nums1[i] < nums2[j]) {
                i++;
            } else {
                j++;
            }
        }

        int[] res = new int[ans.size()];
        for (int k = 0; k < ans.size(); k++) res[k] = ans.get(k);
        return res;
    }
}
```

### Complexity:
- **Time:** $O(m \log m + n \log n)$ for sorting; $O(m + n)$ for the scan.
- **Space:** $O(1)$ auxiliary space (ignoring output).

---

# 5. Approach 3: Binary Search with Shifting `startIndex` (Your Solution)

This is your implemented solution.

### The Core Idea:
How do we preserve duplicates using Binary Search without matching the same index twice?
* When we find a match at index `idx`, we must **consume** it.
* We advance our search boundary: `startIndex = idx + 1`.
* All future binary searches will only search in the remaining range `[startIndex, length - 1]`.

Because both arrays are sorted:
* When we iterate through the first array, elements are non-decreasing ($x_1 \le x_2 \le x_3 \dots$).
* Therefore, the matching position in the second array **never moves backward**.
* `startIndex` **strictly moves forward**!

### Your Implementation:

```java
import java.util.*;

class Solution {
    public int[] intersect(int[] nums1, int[] nums2) {
        // Swap so nums1 is the larger array and nums2 is the smaller array
        if (nums1.length < nums2.length) {
            int[] numsTemp = nums2;
            nums2 = nums1;
            nums1 = numsTemp;
        }

        Arrays.sort(nums1);
        Arrays.sort(nums2);

        ArrayList<Integer> list = new ArrayList<>();
        int startIndex = 0;

        for (int i = 0; i < nums1.length; i++) {
            int num = nums1[i];
            int idx = existInArray(num, nums2, startIndex);
            if (idx != -1) {
                list.add(num);
                startIndex = idx + 1; // Consume match; next search starts to the right
            }
        }

        return list.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Binary Search: Lower Bound (First True) starting from 'start'
     */
    public int existInArray(int x, int[] nums, int start) {
        if (start >= nums.length) return -1; // Boundary safety

        int low = start;
        int high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= x) {
                high = mid;      // mid might be the first occurrence -> keep mid
            } else {
                low = mid + 1;   // eliminate left
            }
        }

        if (low < nums.length && nums[low] == x) {
            return low;
        }
        return -1;
    }
}
```

---

# 6. Step-by-Step Binary Search Walkthrough

```text
nums1 = [1, 1, 2, 2] (larger, size 4)
nums2 = [2, 2]       (smaller, size 2)
startIndex = 0
```

* **`i = 0`, `num = 1`:**
  - `existInArray(1, nums2, 0)`:
  - Range `[0, 1]`, `nums2 = [2, 2]`.
  - `nums2[mid] = 2 >= 1` $\to high = 0$.
  - `low = 0`, but `nums2[0] = 2 != 1` $\to$ returns `-1`.
  - Not found. `startIndex` remains `0`.

* **`i = 1`, `num = 1`:**
  - `existInArray(1, nums2, 0)` $\to$ returns `-1`.
  - Not found. `startIndex` remains `0`.

* **`i = 2`, `num = 2`:**
  - `existInArray(2, nums2, 0)`:
  - Range `[0, 1]`.
  - `mid = 0`, `nums2[0] = 2 >= 2` $\to high = 0$.
  - `low = 0`, `nums2[0] == 2` $\to$ **returns index 0**!
  - Add `2` to `list` $\to [2]$.
  - Update `startIndex = 0 + 1 = 1`.

* **`i = 3`, `num = 2`:**
  - `existInArray(2, nums2, 1)`:
  - Range `[1, 1]`.
  - Loop ends immediately (`low == high == 1`).
  - `nums2[1] == 2` $\to$ **returns index 1**!
  - Add `2` to `list` $\to [2, 2]$.
  - Update `startIndex = 1 + 1 = 2`.

* **Loop ends:**
  - Output: `[2, 2]` (Exact match!).

---

# 7. Which Array Should You Binary Search In? (Optimization Analysis)

Notice the two options for the binary search loop:

| Option | What We Iterate | What We Binary Search | Search Operations |
|:---|:---|:---|:---|
| **Option A (Your Code)** | Iterate **larger** ($n$ elements) | Binary search **smaller** ($m$ elements) | $n \times \log_2(m)$ |
| **Option B** | Iterate **smaller** ($m$ elements) | Binary search **larger** ($n$ elements) | $m \times \log_2(n)$ |

### Example: $m = 10$, $n = 1,000,000$
* **Option A:** $10^6 \times \log_2(10) \approx 10^6 \times 3.32 = \mathbf{3,320,000 \text{ operations}}$.
* **Option B:** $10 \times \log_2(10^6) \approx 10 \times 20 = \mathbf{200 \text{ operations}}$.

> **Key Takeaway:** If you binary search, **iterating through the smaller array and binary searching into the larger array (Option B)** is vastly faster during the search phase ($200$ vs $3.32$ million operations)!

---

# 8. Complete Comparison Table

Let:
- $m = \text{nums1.length}$, $n = \text{nums2.length}$

| Approach | Time Complexity | Auxiliary Space | Best Used When |
|:---|:---|:---|:---|
| **HashMap (Frequency Map)** | **$O(m + n)$** | $O(\min(m, n))$ | **Optimal default** for unsorted inputs |
| **Two Pointers** | $O(m \log m + n \log n)$ | **$O(1)$** | **Optimal** when arrays are already sorted or no extra space is permitted |
| **Binary Search (Option B: search in larger)** | $O(m \log m + n \log n)$ *(or $O(m \log n)$ if sorted)* | **$O(1)$** | One array is huge ($m \ll n$) and already sorted |
| **Counting Array** | $O(m + n)$ | $O(U)$ where $U \le 1001$ | Value range is strictly bounded ($0 \dots 1000$) |

---

# 9. The 3 Famous LeetCode Follow-Up Questions (Interview Gold!)

LeetCode 350 has three official follow-up questions that interviewers ask constantly:

### Follow-up 1: *"What if the given arrays are already sorted? How would you optimize your algorithm?"*
* **Answer:**
  * If already sorted, sorting cost is $0$.
  * **Two Pointers** runs in **$O(m + n)$ time and $O(1)$ space**.
  * No extra hash map overhead!

### Follow-up 2: *"What if `nums1`'s size is small compared to `nums2`'s size ($m \ll n$)?"*
* **Answer:**
  * If arrays are sorted and $m \ll n$ (e.g., $m = 10, n = 10^7$):
  * Two Pointers scans $10^7$ elements $\to 10,000,000$ operations.
  * **Binary Search** iterates through `nums1` and searches into `nums2`:
    $$m \times \log_2(n) = 10 \times \log_2(10^7) \approx 10 \times 24 = \mathbf{240 \text{ operations!}}$$
  * Binary Search is **40,000 times faster** than Two Pointers!

### Follow-up 3: *"What if elements of `nums2` are stored on disk, and memory is limited such that you cannot load all elements into memory at once?"*
* **Answer:**
  * Since `nums1` is small, fit `nums1` entirely into memory (build a HashMap or keep `nums1` sorted in RAM).
  * Read `nums2` from disk sequentially in chunks (e.g., 64KB blocks).
  * For each number streamed from disk, look it up in memory (`nums1`), decrement the count, and append matches to an output file.
  * Memory footprint remains $O(\min(m, n))$, independent of the size of the disk file!
