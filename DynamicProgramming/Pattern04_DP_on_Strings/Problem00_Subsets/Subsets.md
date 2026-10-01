# Problem 00: Subsets & Subsequence Generation (String DP Prerequisite)

* **LeetCode Number:** 78
* **LeetCode Link:** [Subsets - LeetCode](https://leetcode.com/problems/subsets/)
* **Difficulty:** Medium
* **Pattern:** DP on Strings (Prerequisite: Subsequence Generation & The Pick/Non-Pick Recursion Tree)
* **Topic:** Dynamic Programming & Recursion

---

## 1. Problem Statement & Rules

Given an integer array `nums` of **unique** elements, return all possible subsets (the power set).

The solution set **must not contain duplicate subsets**. Return the solution in **any order**.

### Example 1:
```text
Input: nums = [1, 2, 3]
Output: [[], [1], [2], [1, 2], [3], [1, 3], [2, 3], [1, 2, 3]]
```

### Example 2:
```text
Input: nums = [0]
Output: [[], [0]]
```

### Constraints:
* `1 <= nums.length <= 10`
* `-10 <= nums[i] <= 10`
* All numbers in `nums` are **unique**.

---

## 2. Why is "Subsets" the Holy Grail Prerequisite for DP on Strings?

Before diving into string DP problems such as:
* **Longest Common Subsequence (LCS)** (LC 1143)
* **Print LCS / Longest Common Substring**
* **Shortest Common Supersequence** (LC 1092)
* **Distinct Subsequences** (LC 115)
* **Edit Distance** (LC 72)
* **Wildcard & Regex Matching** (LC 44, LC 10)

You must understand what a **subsequence** fundamentally is:
> A **subsequence** of a string is a new string generated from the original string with some characters (can be none) deleted without changing the relative order of the remaining characters.
> E.g., for `"abc"`, the subsequences are `""`, `"a"`, `"b"`, `"c"`, `"ab"`, `"ac"`, `"bc"`, `"abc"`.

Generating all subsequences of a string of length `n` is **isomorphic** to generating all subsets of an array of length `n`!

### The Combinatorial Explosion & Why We Need DP:
* A string of length `n` has exactly `2^n` possible subsequences (each character has 2 choices: Pick or Don't Pick).
* If we want to find the Longest Common Subsequence between string `s1` (length `m`) and string `s2` (length `n`):
  * A brute-force approach generates all `2^m` subsequences of `s1` and checks if they exist in `s2`.
  * For `m = 50`, `2^50 = 1.125 * 10^15` operations, which takes months to compute!
* **Dynamic Programming** collapses this exponential `O(2^m)` tree down to polynomial `O(m * n)` by caching the optimal answers to overlapping subproblems!

Mastering the recursion tree of subsets is what allows you to visualize string DP subproblems effortlessly.

---

## 3. The Core Mental Model: Binary Decision Tree (Pick vs. Don't Pick)

At every index `i`, we have exactly **two mutually exclusive decisions**:
1. **PICK `nums[i]`:** Include `nums[i]` in our current path, and advance to `index + 1`.
2. **DON'T PICK `nums[i]`:** Leave `nums[i]` out of our current path, and advance to `index + 1`.

### Visualizing the Recursion Tree for `nums = [1, 2, 3]`:

```text
                             []  (index = 0)
                           /    \
                 PICK 1   /      \  DONT PICK 1
                         /        \
                      [1]          []  (index = 1)
                     /   \        /   \
            PICK 2  /     \      /     \  DONT PICK 2
                   /       \    /       \
               [1,2]       [1] [2]      []  (index = 2)
               /   \      /  \ / \     /  \
             [1,2,3][1,2][1,3][1][2,3][2][3][] (index = 3, Base Case)
```

### Tree Properties:
* **Height of Tree:** `n` levels (from `index = 0` to `index = n`).
* **Total Leaf Nodes:** `2^n` leaves, where each leaf represents a unique subset.
* **Work per Leaf:** Copying the current list into the answer takes `O(n)` time.
* **Total Time Complexity:** `O(n * 2^n)`.
* **Total Auxiliary Stack Space:** `O(n)` maximum depth of the call tree.

---

## 4. Deep Walkthrough of User's Solution

```java
class Solution {
    public List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> finalList = new ArrayList<>();
        List<Integer> list = new ArrayList<>();
        subsetHelper(0, list, finalList, nums);
        return finalList;
    }

    public void subsetHelper(int index, List<Integer> list, List<List<Integer>> finalList, int[] nums) {
        if (index == nums.length) {
            finalList.add(new ArrayList<>(list)); // Crucial: Deep copy!
            return;
        }

        // Choice 1: PICK nums[index]
        list.add(nums[index]);
        subsetHelper(index + 1, list, finalList, nums);

        // Backtrack: Undo Choice 1 to restore invariant
        list.remove(list.size() - 1);

        // Choice 2: DON'T PICK nums[index]
        subsetHelper(index + 1, list, finalList, nums);
    }
}
```

### Critical Backtracking Invariants:
1. **The Deep Copy Trap:**
   * Why `finalList.add(new ArrayList<>(list))` instead of `finalList.add(list)`?
   * If you write `finalList.add(list)`, Java adds the **reference** of the single shared mutable `list`. At the end of recursion, `list` is emptied back to `[]`, resulting in `finalList` containing `2^n` empty lists `[[], [], ...]`.
   * `new ArrayList<>(list)` creates a snapshot of the current state.
2. **Backtracking Invariant:**
   * `list.add(nums[index])` modifies the shared accumulator.
   * Before exploring the branch where `nums[index]` is excluded, we must call `list.remove(list.size() - 1)` to return the list to its pristine prior state.

---

## 5. All Alternative & Optimal Implementations

### Approach 1: Binary Pick / Don't Pick Recursion (User's Solution)
* Matches the exact mental model used in 0/1 Knapsack and String DP transitions.
* **Time:** `O(n * 2^n)` | **Space:** `O(n)` call stack.

### Approach 2: Loop-Based Backtracking (Combinatorial DFS)
Instead of binary branching, iterate through all remaining valid elements:
```java
private void backtrack(int start, int[] nums, List<Integer> current, List<List<Integer>> result) {
    result.add(new ArrayList<>(current)); // Every prefix is a valid subset!

    for (int i = start; i < nums.length; i++) {
        current.add(nums[i]);
        backtrack(i + 1, nums, current, result);
        current.remove(current.size() - 1); // backtrack
    }
}
```
* **Pros:** Generates subsets ordered by length/prefix. Very convenient for problems with constraints (like `Combination Sum` or `Subsets II` with duplicates).

### Approach 3: Cascading (Iterative Generation)
Start with an empty set `[[]]`. For each number `num`, duplicate all existing subsets and append `num` to each copy:
```java
public List<List<Integer>> subsetsCascading(int[] nums) {
    List<List<Integer>> output = new ArrayList<>();
    output.add(new ArrayList<>()); // Base empty set

    for (int num : nums) {
        int currentSize = output.size();
        for (int i = 0; i < currentSize; i++) {
            List<Integer> newSubset = new ArrayList<>(output.get(i));
            newSubset.add(num);
            output.add(newSubset);
        }
    }
    return output;
}
```
* Step 0: `[[]]`
* Process 1: `[[], [1]]`
* Process 2: `[[], [1], [2], [1, 2]]`
* Process 3: `[[], [1], [2], [1, 2], [3], [1, 3], [2, 3], [1, 2, 3]]`
* **Pros:** Completely iterative; zero recursion stack overhead.

### Approach 4: Bit Manipulation / Bitmasking
Since each element is either included (`1`) or excluded (`0`), every subset maps to an integer from `0` to `(2^n) - 1`:
```java
public List<List<Integer>> subsetsBitmask(int[] nums) {
    int n = nums.length;
    int totalSubsets = 1 << n; // 2^n
    List<List<Integer>> result = new ArrayList<>();

    for (int mask = 0; mask < totalSubsets; mask++) {
        List<Integer> current = new ArrayList<>();
        for (int j = 0; j < n; j++) {
            if ((mask & (1 << j)) != 0) {
                current.add(nums[j]);
            }
        }
        result.add(current);
    }
    return result;
}
```
* **Pros:** Non-recursive, deterministic, and excellent for bitmask DP.

---

## 6. The Direct String Translation: Generating All Subsequences of a String

Here is how the user's subset recursion translates word-for-word into generating all string subsequences:

```java
public List<String> generateSubsequences(String s) {
    List<String> result = new ArrayList<>();
    subseqHelper(0, new StringBuilder(), s, result);
    return result;
}

private void subseqHelper(int index, StringBuilder current, String s, List<String> result) {
    if (index == s.length()) {
        result.add(current.toString());
        return;
    }

    // Pick character at index:
    current.append(s.charAt(index));
    subseqHelper(index + 1, current, s, result);

    // Backtrack:
    current.deleteCharAt(current.length() - 1);

    // Don't pick character at index:
    subseqHelper(index + 1, current, s, result);
}
```

For `s = "abc"`:
```text
["abc", "ab", "ac", "a", "bc", "b", "c", ""]
```

---

## 7. Comparison Table

| Approach | Time Complexity | Auxiliary Space | Technique | Best Use Case |
|---|---|---|---|---|
| **1. Pick / Don't Pick Recursion** | `O(n * 2^n)` | `O(n)` | Binary Decision Backtracking | ⭐ **Direct foundation for String DP** |
| **2. Loop Combinatorial DFS** | `O(n * 2^n)` | `O(n)` | Backtracking with `start` pointer | Great for Subsets II (handling duplicates) |
| **3. Cascading Iterative** | `O(n * 2^n)` | `O(1)` (excluding output) | BFS-style doubling | Cleanest iterative formulation |
| **4. Bit Manipulation** | `O(n * 2^n)` | `O(1)` (excluding output) | Bitmask `0..2^n - 1` | Best for Bitmask DP & hardware alignment |

---

## 8. Summary Checklist Before Moving to String DP

Before starting Longest Common Subsequence (LCS):
1. [x] Understand that a string of length `n` has `2^n` subsequences.
2. [x] Can construct the binary decision tree (Pick vs Don't Pick) without hesitating.
3. [x] Understand that DP on Strings compares decisions between two strings `s1[i]` and `s2[j]`:
   * If `s1[i] == s2[j]`: both characters match $\rightarrow$ take 1 and advance both `(i+1, j+1)`.
   * If `s1[i] != s2[j]`: mismatch $\rightarrow$ explore skipping in `s1` vs skipping in `s2` $\rightarrow$ `max(f(i+1, j), f(i, j+1))`.
