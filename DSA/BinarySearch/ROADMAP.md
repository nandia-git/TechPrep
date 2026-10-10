# Binary Search Mastery Curriculum & Progress Tracker

> **Core Philosophy:** Mastery is not solving 100 random LeetCode problems blindly. Mastery is recognizing the underlying pattern within 5 minutes on an unseen problem:
> **What is the search space? What is the monotonic predicate? Is it Exact Match, First True, or Last True? Which boundary invariant must be maintained?**

---

## The 3 Universal Binary Search Templates

### Template A: Exact Search (`low <= high`)
Used when searching for a distinct value in a strictly sorted array.
```java
int low = 0, high = nums.length - 1;
while (low <= high) {
    int mid = low + (high - low) / 2;
    if (nums[mid] == target) {
        return mid;
    } else if (nums[mid] < target) {
        low = mid + 1;
    } else {
        high = mid - 1;
    }
}
return -1; // Not found
```

### Template B: First True (`F F F [T] T T`) — Minimize X
Finds the smallest / leftmost index satisfying the predicate `isValid(mid)`.
```java
int low = minVal, high = maxVal;
while (low < high) {
    int mid = low + (high - low) / 2; // Biased to left
    if (isValid(mid)) {
        high = mid;      // mid could still be the answer!
    } else {
        low = mid + 1;   // mid is False, answer is strictly to the right
    }
}
return low; // or check if isValid(low)
```

### Template C: Last True (`T T T [T] F F`) — Maximize X
Finds the largest / rightmost index satisfying the predicate `isValid(mid)`.
```java
int low = minVal, high = maxVal;
while (low < high) {
    int mid = low + (high - low + 1) / 2; // +1 biases to right to prevent infinite loop
    if (isValid(mid)) {
        low = mid;       // mid could still be the answer!
    } else {
        high = mid - 1;  // mid is False, answer is strictly to the left
    }
}
return low;
```

---

## The 5-Point Mental Blueprint (Fill BEFORE coding!)
For every single problem, articulate these 5 points:
1. **Search Space:** What are `low` and `high`? (Indices or answer values?)
2. **Monotonic Predicate:** What condition P(mid) switches from F -> T or T -> F?
3. **Target Type:** Is it **Exact Match**, **First True** (Minimize), or **Last True** (Maximize)?
4. **Boundary Invariant:** When `P(mid)` holds, can `mid` still be the answer (`high = mid` / `low = mid`) or is it eliminated?
5. **Edge Cases:** Integer overflow on `mid * mid`? Zero elements? Off-by-one at boundaries?

---

## Evaluation Badges & Mastery Metrics
Each problem is scored on two dimensions:
* **Solve Independence:**
  * 🟢 Solved completely independently
  * 🟡 Solved with a minor hint
  * 🟠 Needed significant guidance/hint
  * 🔴 Could not solve / needed full walkthrough
* **R-D-C-E Rubric:**
  * **R (Recognized):** Recognized the search space and monotonicity immediately.
  * **D (Derived):** Correctly derived boundary updates without guessing.
  * **C (Coded):** Wrote bug-free code on the first attempt without infinite loops.
  * **E (Explained):** Explained why the approach works and articulated time/space complexities.

---

## Master Problem Curriculum (60 Problems + 10 Unseen)

### Phase 1: Reboot — Classic Exact Search (Problems 1–6)
*Target: Code exact search and boundary elimination without hesitation in ~15 minutes.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 01 | 704 | Binary Search | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_BinarySearch](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem01_BinarySearch) |
| 02 | 35 | Search Insert Position | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem02_SearchInsertPosition](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem02_SearchInsertPosition) |
| 03 | 69 | Sqrt(x) | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem03_SqrtX](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem03_SqrtX) |
| 04 | 367 | Valid Perfect Square | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem04_ValidPerfectSquare](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem04_ValidPerfectSquare) |
| 05 | 744 | Find Smallest Letter Greater Than Target | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem05_FindSmallestLetterGreaterThanTarget](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem05_FindSmallestLetterGreaterThanTarget) |
| 06 | 441 | Arranging Coins | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem06_ArrangingCoins](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem06_ArrangingCoins) |

#### Associated Pattern 01 Practice Completed (Exact Search)
| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| P1-A | 374 | Guess Number Higher or Lower | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem07_GuessNumberHigherOrLower](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem07_GuessNumberHigherOrLower) |
| P1-B | 268 | Missing Number | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem08_MissingNumber](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem08_MissingNumber) |
| P1-C | 349 | Intersection of Two Arrays | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem09_IntersectionOfTwoArrays](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem09_IntersectionOfTwoArrays) |
| P1-D | 350 | Intersection of Two Arrays II | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem10_IntersectionOfTwoArraysII](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem10_IntersectionOfTwoArraysII) |
| P1-E | 888 | Fair Candy Swap | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem11_FairCandySwap](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem11_FairCandySwap) |
| P1-F | 1346 | Check If N and Its Double Exist | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem12_CheckIfNAndItsDoubleExist](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem12_CheckIfNAndItsDoubleExist) |
| P1-G | 2540 | Minimum Common Value | `Pattern01_ExactSearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem13_MinimumCommonValue](file:///c:/Study/DSA/BinarySearch/Pattern01_ExactSearch/Problem13_MinimumCommonValue) |

---

### Phase 2: Boundary Search & Range Queries (Problems 7–14)
*Target: Master `lower_bound` (first >= x), `upper_bound` (first > x), and counting occurrences.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 07 | 34 | Find First and Last Position of Element in Sorted Array | `Pattern02_BoundarySearch` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem08_FindFirstAndLastPositionOfElement](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem08_FindFirstAndLastPositionOfElement) |
| 08 | 278 | First Bad Version | `Pattern02_BoundarySearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_FirstBadVersion](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem01_FirstBadVersion) |
| 09 | 436 | Find Right Interval | `Pattern02_BoundarySearch` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem09_FindRightInterval](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem09_FindRightInterval) |
| 10 | 475 | Heaters | `Pattern02_BoundarySearch` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem10_Heaters](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem10_Heaters) |
| 11 | 275 | H-Index II | `Pattern02_BoundarySearch` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem11_HIndexII](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem11_HIndexII) |
| 12 | 658 | Find K Closest Elements | `Pattern02_BoundarySearch` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem12_FindKClosestElements](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem12_FindKClosestElements) |
| 13 | 167 | Two Sum II - Input Array Is Sorted | `Pattern02_BoundarySearch` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem13_TwoSumIIInputArrayIsSorted](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem13_TwoSumIIInputArrayIsSorted) |
| 14 | 2824 | Count Pairs Whose Sum is Less than Target | `Pattern02_BoundarySearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem07_CountPairsWhoseSumIsLessThanTarget](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem07_CountPairsWhoseSumIsLessThanTarget) |

#### Associated Pattern 02 Practice Completed (Boundary & Range Search)
| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| P2-A | 1385 | Find the Distance Value Between Two Arrays | `Pattern02_BoundarySearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem02_FindTheDistanceValueBetweenTwoArrays](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem02_FindTheDistanceValueBetweenTwoArrays) |
| P2-B | 1539 | Kth Missing Positive Number | `Pattern02_BoundarySearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem03_KthMissingPositiveNumber](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem03_KthMissingPositiveNumber) |
| P2-C | 2089 | Find Target Indices After Sorting Array | `Pattern02_BoundarySearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem04_FindTargetIndicesAfterSortingArray](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem04_FindTargetIndicesAfterSortingArray) |
| P2-D | 2389 | Longest Subsequence With Limited Sum | `Pattern02_BoundarySearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem05_LongestSubsequenceWithLimitedSum](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem05_LongestSubsequenceWithLimitedSum) |
| P2-E | 2529 | Maximum Count of Positive Integer and Negative Integer | `Pattern02_BoundarySearch` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem06_MaximumCountOfPositiveIntegerAndNegativeInteger](file:///c:/Study/DSA/BinarySearch/Pattern02_BoundarySearch/Problem06_MaximumCountOfPositiveIntegerAndNegativeInteger) |

---

### Phase 3: Rotated Sorted Arrays (Problems 15–20)
*Target: Identify the sorted half invariant (`[left..mid]` or `[mid..right]`) without memorization.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 15 | 33 | Search in Rotated Sorted Array | `Pattern03_RotatedSortedArray` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem15_SearchInRotatedSortedArray](file:///c:/Study/DSA/BinarySearch/Pattern03_RotatedSortedArray/Problem15_SearchInRotatedSortedArray) |
| 16 | 153 | Find Minimum in Rotated Sorted Array | `Pattern03_RotatedSortedArray` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem16_FindMinimumInRotatedSortedArray](file:///c:/Study/DSA/BinarySearch/Pattern03_RotatedSortedArray/Problem16_FindMinimumInRotatedSortedArray) |
| 17 | 81 | Search in Rotated Sorted Array II (Duplicates) | `Pattern03_RotatedSortedArray` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem17_SearchInRotatedSortedArrayII](file:///c:/Study/DSA/BinarySearch/Pattern03_RotatedSortedArray/Problem17_SearchInRotatedSortedArrayII) |
| 18 | 154 | Find Minimum in Rotated Sorted Array II (Duplicates) | `Pattern03_RotatedSortedArray` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem18_FindMinimumInRotatedSortedArrayII](file:///c:/Study/DSA/BinarySearch/Pattern03_RotatedSortedArray/Problem18_FindMinimumInRotatedSortedArrayII) |
| 19 | 540 | Single Element in a Sorted Array | `Pattern03_RotatedSortedArray` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem19_SingleElementInASortedArray](file:///c:/Study/DSA/BinarySearch/Pattern03_RotatedSortedArray/Problem19_SingleElementInASortedArray) |
| 20 | — | Find Rotation Count in Rotated Sorted Array | `Pattern03_RotatedSortedArray` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem20_FindRotationCountInRotatedSortedArray](file:///c:/Study/DSA/BinarySearch/Pattern03_RotatedSortedArray/Problem20_FindRotationCountInRotatedSortedArray) |

---

### Phase 4: Peak, Mountain & Bitonic Structures (Problems 21–24)
*Target: Binary search on local slopes (`nums[mid] < nums[mid+1]`) to discard half the space.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 21 | 162 | Find Peak Element | `Pattern04_PeakAndMountain` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem21_FindPeakElement](file:///c:/Study/DSA/BinarySearch/Pattern04_PeakAndMountain/Problem21_FindPeakElement) |
| 22 | 852 | Peak Index in a Mountain Array | `Pattern04_PeakAndMountain` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem22_PeakIndexInAMountainArray](file:///c:/Study/DSA/BinarySearch/Pattern04_PeakAndMountain/Problem22_PeakIndexInAMountainArray) |
| 23 | 1095 | Find in Mountain Array | `Pattern04_PeakAndMountain` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem23_FindInMountainArray](file:///c:/Study/DSA/BinarySearch/Pattern04_PeakAndMountain/Problem23_FindInMountainArray) |
| 24 | 1802 | Maximum Value at a Given Index in a Bounded Array | `Pattern04_PeakAndMountain` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem24_MaximumValueAtAGivenIndexInABoundedArray](file:///c:/Study/DSA/BinarySearch/Pattern04_PeakAndMountain/Problem24_MaximumValueAtAGivenIndexInABoundedArray) |

---

### Phase 5: Binary Search on Answer Space (Problems 25–34)
*Target: Frame optimization problems as monotonic decision predicates over the numerical answer range.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 25 | 875 | Koko Eating Bananas | `Pattern05_AnswerSpace` | Medium | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem25_KokoEatingBananas](file:///c:/Study/DSA/BinarySearch/Pattern05_AnswerSpace/Problem25_KokoEatingBananas) |
| 26 | 1011 | Capacity To Ship Packages Within D Days | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |
| 27 | 1482 | Minimum Number of Days to Make m Bouquets | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |
| 28 | 1283 | Find the Smallest Divisor Given a Threshold | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |
| 29 | 1760 | Minimum Limit of Balls in a Bag | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |
| 30 | 1552 | Magnetic Force Between Two Balls | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |
| 31 | 2226 | Maximum Candies Allocated to K Children | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |
| 32 | 2517 | Maximum Tastiness of Candy Basket | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |
| 33 | 2560 | House Robber IV | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |
| 34 | 2616 | Minimize the Maximum Difference of Pairs | `Pattern05_AnswerSpace` | Medium | ⬜ | `----` | |

#### Associated Pattern 05 Practice Completed (Answer Space Search)
| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| P5-A | 1608 | Special Array With X Elements Greater Than or Equal X | `Pattern05_AnswerSpace` | Easy/Med | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_SpecialArrayWithXElementsGreaterThanOrEqualX](file:///c:/Study/DSA/BinarySearch/Pattern05_AnswerSpace/Problem01_SpecialArrayWithXElementsGreaterThanOrEqualX) |

---

### Phase 6: Binary Search + Greedy Feasibility (Problems 35–40)
*Target: Combine monotonic search space with an O(n) greedy check.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 35 | — | Aggressive Cows | `Pattern06_GreedyFeasibility` | Medium | ⬜ | `----` | |
| 36 | — | Allocate Minimum Number of Pages (Allocate Books) | `Pattern06_GreedyFeasibility` | Medium | ⬜ | `----` | |
| 37 | — | Painter's Partition Problem | `Pattern06_GreedyFeasibility` | Medium | ⬜ | `----` | |
| 38 | 410 | Split Array Largest Sum | `Pattern06_GreedyFeasibility` | Hard | ⬜ | `----` | |
| 39 | 774 | Minimize Max Distance to Gas Station | `Pattern06_GreedyFeasibility` | Hard | ⬜ | `----` | |
| 40 | 2305 | Fair Distribution of Cookies | `Pattern06_GreedyFeasibility` | Medium | ⬜ | `----` | |

---

### Phase 7: Matrix & 2D Binary Search (Problems 41–45)
*Target: Contrast flattened array mapping vs row-column staircase elimination.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 41 | 74 | Search a 2D Matrix | `Pattern07_Matrix2D` | Medium | ⬜ | `----` | |
| 42 | 240 | Search a 2D Matrix II | `Pattern07_Matrix2D` | Medium | ⬜ | `----` | |
| 43 | 378 | Kth Smallest Element in a Sorted Matrix | `Pattern07_Matrix2D` | Medium | ⬜ | `----` | |
| 44 | 1901 | Find a Peak Element II | `Pattern07_Matrix2D` | Medium | ⬜ | `----` | |
| 45 | — | Median in a Row-Wise Sorted Matrix | `Pattern07_Matrix2D` | Hard | ⬜ | `----` | |

#### Associated Pattern 07 Practice Completed (Matrix 2D Search)
| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| P7-A | 1337 | The K Weakest Rows in a Matrix | `Pattern07_Matrix2D` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_TheKWeakestRowsInAMatrix](file:///c:/Study/DSA/BinarySearch/Pattern07_Matrix2D/Problem01_TheKWeakestRowsInAMatrix) |
| P7-B | 1351 | Count Negative Numbers in a Sorted Matrix | `Pattern07_Matrix2D` | Easy | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem02_CountNegativeNumbersInASortedMatrix](file:///c:/Study/DSA/BinarySearch/Pattern07_Matrix2D/Problem02_CountNegativeNumbersInASortedMatrix) |

---

### Phase 8: Binary Search + Counting / Rank (Problems 46–50)
*Target: Binary search the value space and use counting functions to find k-th ranks.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 46 | 668 | Kth Smallest Number in Multiplication Table | `Pattern08_CountingAndKth` | Hard | ⬜ | `----` | |
| 47 | 719 | Find K-th Smallest Pair Distance | `Pattern08_CountingAndKth` | Hard | ⬜ | `----` | |
| 48 | 786 | K-th Smallest Prime Fraction | `Pattern08_CountingAndKth` | Medium | ⬜ | `----` | |
| 49 | 2040 | Kth Smallest Product of Two Sorted Arrays | `Pattern08_CountingAndKth` | Hard | ⬜ | `----` | |
| 50 | 1201 | Ugly Number III | `Pattern08_CountingAndKth` | Medium | ⬜ | `----` | |

---

### Phase 9: Advanced & Interview-Level Variants (Problems 51–60)
*Target: Multi-array partitions, complex system constraints, and extreme interview problems.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 51 | 4 | Median of Two Sorted Arrays | `Pattern09_HardVariants` | Hard | ⬜ | `----` | |
| 52 | — | K-th Element of Two Sorted Arrays | `Pattern09_HardVariants` | Medium | ⬜ | `----` | |
| 53 | 2594 | Minimum Time to Repair Cars | `Pattern09_HardVariants` | Medium | ⬜ | `----` | |
| 54 | 2141 | Maximum Running Time of N Computers | `Pattern09_HardVariants` | Hard | ⬜ | `----` | |
| 55 | 3296 | Minimum Number of Seconds to Make Mountain Height Zero | `Pattern09_HardVariants` | Medium | ⬜ | `----` | |
| 56 | 1146 | Snapshot Array | `Pattern09_HardVariants` | Medium | ⬜ | `----` | |
| 57 | 981 | Time Based Key-Value Store | `Pattern09_HardVariants` | Medium | ⬜ | `----` | |
| 58 | 1898 | Maximum Number of Removable Characters | `Pattern09_HardVariants` | Medium | ⬜ | `----` | |
| 59 | 1818 | Minimum Absolute Sum Difference | `Pattern09_HardVariants` | Medium | ⬜ | `----` | |
| 60 | 1235 | Maximum Profit in Job Scheduling (BS + DP) | `Pattern09_HardVariants` | Hard | ⬜ | `----` | |

#### Associated Pattern 09 Practice Completed (Meet in the Middle / Hard Variants)
| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| P9-A | 2035 | Partition Array Into Two Arrays to Minimize Sum Difference | `Pattern09_HardVariants` | Hard | 🟢 Solved | `R✅ D✅ C✅ E✅` | [Problem01_PartitionArrayIntoTwoArraysToMinimizeSumDifference](file:///c:/Study/DSA/BinarySearch/Pattern09_HardVariants/Problem01_PartitionArrayIntoTwoArraysToMinimizeSumDifference) |

---

### Phase 10: The Unseen Interview Gauntlet (10 Unseen Problems)
*Target: Given unseen problems with no pattern tags, derive search space, predicate, and code in 25 minutes.*

| # | LC # | Problem Name | Pattern Folder | Difficulty | Status | RDCE | Solution Link |
|---|---|---|---|---|---|---|---|
| 61 | — | Unseen Challenge 01 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 62 | — | Unseen Challenge 02 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 63 | — | Unseen Challenge 03 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 64 | — | Unseen Challenge 04 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 65 | — | Unseen Challenge 05 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 66 | — | Unseen Challenge 06 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 67 | — | Unseen Challenge 07 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 68 | — | Unseen Challenge 08 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 69 | — | Unseen Challenge 09 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |
| 70 | — | Unseen Challenge 10 | `Pattern10_UnseenChallenges` | Unknown | ⬜ | `----` | |

---

## Pattern Mastery Checkpoints

| Pattern | Phase | Mastery Condition | Verified Date |
|---|---|---|---|
| **Exact Search** | Phase 1 | Can write `low <= high` with correct `mid +- 1` without hesitation. | 🟢 Completed (6/6 Core + 7 Practice) |
| **Boundary Search** | Phase 2 | Can code `first >= x`, `first > x`, `last <= x`, `last < x` without trial and error. | 🟢 Completed (8/8 Core + 5 Practice) |
| **Rotated Arrays** | Phase 3 | Can derive which half is sorted and whether target lies in it without memorizing. | 🟢 Completed (6/6 Core) |
| **Peak / Mountain** | Phase 4 | Can explain slope direction and why one half is discarded. | 🟢 Completed (4/4 Core) |
| **Answer Space** | Phase 5 | Can instantly formulate P(x) and recognize First True vs Last True. | ⬜ |
| **Greedy Feasibility** | Phase 6 | Can design an O(n) greedy validity check given fixed candidate X. | ⬜ |
| **Matrix 2D** | Phase 7 | Understands flattened 1D mapping vs row/col staircase elimination. | ⬜ |
| **Counting / Rank** | Phase 8 | Understands monotonic count function for finding k-th element. | ⬜ |
| **Hard / Partitions** | Phase 9 | Can derive two-array partition invariants and BS + DP combination. | ⬜ |
| **Unseen Gauntlet** | Phase 10 | 10/10 unseen problems solved in under 25 minutes each. | ⬜ |
