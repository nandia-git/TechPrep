# Find Smallest Letter Greater Than Target (LeetCode 744) — Circular Upper Bound

> **Pattern:** `Pattern 01: Exact Search / Circular Upper Bound`  
> **Curriculum Phase:** `Phase 1: Reboot — Classic Exact Search (Problem 05)`  
> **LeetCode #:** `LC 744`  

---

## 5-Point Mental Blueprint

| Dimension | Specification |
| :--- | :--- |
| **1. Search Space** | `low = 0, high = letters.length - 1 (Indices)` |
| **2. Monotonic Predicate** | `letters[mid] > target (First True condition)` |
| **3. Target Type** | **First True with Modular Wrap-Around** |
| **4. Boundary Invariant** | If letters[mid] <= target, low = mid + 1. Else high = mid - 1. If low == n (target >= all letters), circular wrap-around returns letters[0] (or letters[low % n]). |
| **5. Edge Cases & Hazards** | Duplicate characters, target character greater than or equal to all letters in the array. |

---

## ChatGPT Pattern Mastery Insight

> Teaches circular boundary handling. Shows how modular arithmetic elegantly handles wrap-around boundary specifications in interviews.

---


## 1. Problem Statement

You are given an array of characters `letters` that is sorted in **non-decreasing order**, and a character `target`. There are at least two different characters in `letters`.

Return the smallest character in `letters` that is lexicographically strictly greater than `target`. If such a character does not exist, return the **first character** in `letters` (wrap around).

---

### Examples

#### Example 1
```text
Input: letters = ["c", "f", "j"], target = "a"
Output: "c"
Explanation: The smallest character in letters strictly greater than 'a' is 'c'.
```

#### Example 2
```text
Input: letters = ["c", "f", "j"], target = "c"
Output: "f"
Explanation: The smallest character in letters strictly greater than 'c' is 'f'. Note that 'c' is not greater than 'c'.
```

#### Example 3
```text
Input: letters = ["x", "x", "y", "y"], target = "z"
Output: "x"
Explanation: No character in letters is strictly greater than 'z'. We wrap around to return letters[0], which is 'x'.
```

---

### Constraints
* $2 \le \text{letters.length} \le 10^4$
* `letters[i]` is a lowercase English letter (`'a'` through `'z'`).
* `letters` is sorted in **non-decreasing order**.
* `letters` contains at least two different characters.
* `target` is a lowercase English letter.

---

# 2. Core Mental Model: The FIRST TRUE (Upper Bound) Pattern

This problem is the classic **Upper Bound** (`std::upper_bound` in C++ or `bisect_right` in Python) with a **circular wrap-around**.

### Step 1: Formulate the Monotonic Predicate
We are searching for the first element that is **strictly greater** than `target`:
$$\text{isValid}(mid) \iff \text{letters}[mid] > \text{target}$$

Because `letters` is sorted, this predicate creates a monotonic sequence of boolean evaluations:
```text
letters:  ['c',  'f',  'j']    target = 'c'
Predicate:  F     T     T
            └───┬───┘
                ▲
          First TRUE index = 1 ('f')
```

### Step 2: Determine "Can `mid` be the answer?"
* **If $\text{letters}[mid] \le \text{target}$ (Predicate is FALSE):**
  `letters[mid]` cannot be the answer because it is not strictly greater than `target`. Every element to the left is $\le \text{letters}[mid] \le \text{target}$ and also eliminated.
  $$\implies low = mid + 1$$

* **If $\text{letters}[mid] > \text{target}$ (Predicate is TRUE):**
  `letters[mid]` satisfies the condition and **could be the smallest such element**. We cannot discard `mid`.
  $$\implies high = mid$$

### Step 3: Handling Circular Wrap-Around
If no character in `letters` is greater than `target` (e.g. `letters = ['c', 'f', 'j']`, `target = 'z'`), the predicate is `F F F` everywhere.
The binary search will exhaust the array and converge to index $n = \text{letters.length}$.
Instead of an explicit conditional, we can elegantly wrap around using the modulo operator:
$$\text{result} = \text{letters}[low \pmod n]$$
When $low = n$, $n \pmod n = 0 \implies \text{letters}[0]$.

```text
               Search Space: [0, n]
                         │
                  letters[mid] > target?
                  ┌──────┴──────┐
                FALSE          TRUE
                  │              │
             low = mid + 1   high = mid
                         │
             Converges to index: low == high
                         │
             Return letters[low % n]
```

---

# 3. Deep Walkthrough of User's Solution

```java
class Solution {
    public char nextGreatestLetter(char[] letters, char target) {
        int low = 0;
        int high = letters.length;
        // First True: F F F T T
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (letters[mid] - target <= 0) low = mid + 1;
            else high = mid;
        }

        if (low == letters.length) low = 0;

        return letters[low];
    }
}
```

### Why This Solution is Optimal:
1. **Search Space `[0, letters.length]`:**
   By setting `high = letters.length`, if every element is $\le \text{target}$, `low` safely steps all the way to `letters.length` (representing the "not found" sentinel position).
2. **Loop Invariant `low < high`:**
   Guarantees termination without infinite loops since `mid = low + (high - low) / 2` is strictly $< high$.
3. **The Subtraction Check `letters[mid] - target <= 0`:**
   In Java, subtracting two `char` values promotes them to `int` and checks their ASCII value differences. If $\le 0$, `letters[mid] <= target`, so `low` advances.
4. **Boundary Wrap:**
   The post-processing `if (low == letters.length) low = 0;` handles wrap-around with zero ambiguity.

---

# 4. All Alternative Implementations

---

### Approach 1: First True Binary Search with Modulo (User's Optimized)
Using `[0, n]` search space and `low % n` return:

```java
public char nextGreatestLetterFirstTrue(char[] letters, char target) {
    int low = 0;
    int high = letters.length;

    // FIRST TRUE: letters[mid] > target
    while (low < high) {
        int mid = low + (high - low) / 2;
        if (letters[mid] <= target) {
            low = mid + 1;
        } else {
            high = mid;
        }
    }

    return letters[low % letters.length];
}
```
* **Time Complexity:** $O(\log n)$
* **Space Complexity:** $O(1)$

---

### Approach 2: Classic Closed-Interval Upper Bound (`low <= high`)
Using standard interval `[0, n - 1]`:

```java
public char nextGreatestLetterUpperBound(char[] letters, char target) {
    int low = 0;
    int high = letters.length - 1;

    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (letters[mid] <= target) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }

    // When loop ends, low points to the first element > target,
    // or low == letters.length if no such element exists.
    return letters[low % letters.length];
}
```
* **Time Complexity:** $O(\log n)$
* **Space Complexity:** $O(1)$
* **Key Insight:** Notice how when `letters[mid] > target`, we set `high = mid - 1`. `low` will eventually converge to the exact same insertion index!

---

### Approach 3: Linear Scan
Since the array is already sorted, we can scan sequentially:

```java
public char nextGreatestLetterLinear(char[] letters, char target) {
    for (char c : letters) {
        if (c > target) return c;
    }
    return letters[0];
}
```
* **Time Complexity:** $O(n)$
* **Space Complexity:** $O(1)$
* **When to use:** Only acceptable if $n$ is very small ($n \le 20$).

---

### Approach 4: Alphabet Frequency Array / Seen Table
Because the problem specifies lowercase English letters, there are only 26 distinct characters:

```java
public char nextGreatestLetterAlphabetSeen(char[] letters, char target) {
    boolean[] seen = new boolean[26];
    for (char c : letters) {
        seen[c - 'a'] = true;
    }

    while (true) {
        target++;
        if (target > 'z') target = 'a'; // circular increment
        if (seen[target - 'a']) return target;
    }
}
```
* **Time Complexity:** $O(n + |\Sigma|) = O(n + 26)$
* **Space Complexity:** $O(|\Sigma|) = O(26) = O(1)$
* **Note:** While an interesting thought exercise, Binary Search ($O(\log n)$) is strictly superior when $n$ is large.

---

# 5. Comparison Table

| Approach | Time Complexity | Auxiliary Space | Comparisons | Pros | Cons | When to Use in Interviews |
|:---|:---|:---|:---|:---|:---|:---|
| **First True Binary Search** *(User)* | **$O(\log n)$** | **$O(1)$** | **$\approx \log_2 n$** | Directly matches `[0, n]` First True template | None | **Default choice (Optimal)** |
| **Upper Bound (`low <= high`)** | **$O(\log n)$** | **$O(1)$** | **$\approx \log_2 n$** | Classic `bisect_right` template | Inverts `high = mid - 1` | Equally optimal |
| **Linear Scan** | $O(n)$ | $O(1)$ | $1$ to $n$ | Extremely simple code | Slow on large $n = 10^4$ | Good for sanity check |
| **Alphabet Seen Array** | $O(n + 26)$ | $O(26)$ | At most 26 | Shows domain-specific insight ($|\Sigma| = 26$) | Slower than $O(\log n)$ | Follow-up discussion |

---

# 6. Subtle Pitfalls & Edge Cases

1. **Strict Inequality vs Non-Strict:**
   - The question specifies **strictly greater than** `target`.
   - If `letters[mid] == target`, it does **NOT** qualify. You must advance `low = mid + 1`.
2. **Duplicate Elements:**
   - `letters = ['c', 'c', 'c', 'f', 'f']`, `target = 'c'`.
   - When encountering duplicate `'c'`, `letters[mid] <= target` correctly skips all instances of `'c'` to land on the first `'f'`.
3. **Wrap-Around at End of Array:**
   - `letters = ['c', 'f', 'j']`, `target = 'j'`: No letter is $> 'j'$, so must return `'c'`.
   - `letters = ['c', 'f', 'j']`, `target = 'z'`: Target is larger than all elements, returns `'c'`.
4. **Target Smaller Than Array Minimum:**
   - `letters = ['c', 'f', 'j']`, `target = 'a'`: Binary search immediately finds index $0$ (`'c'`).
5. **Two-Element Minimum Array:**
   - Constraints guarantee $n \ge 2$ with at least two unique characters. No need for null/empty checks.

---

# 7. Interview Follow-Up Questions

### Follow-up 1: *"What if the query is repeated millions of times with different targets on the same fixed array?"*
* If $Q$ queries are performed:
  - Binary Search: $O(Q \log n)$.
  - Precomputed Table: Build a 26-element lookup array `char[26] ans` where `ans[target - 'a']` stores the answer directly in $O(1)$ per query! Total precomputation time: $O(26 \log n)$ or $O(n)$, then $O(1)$ per query.

### Follow-up 2: *"What if the array elements are arbitrary 32-bit Unicode characters instead of 26 lowercase English letters?"*
* The Alphabet Seen Array ($O(26)$) would no longer be feasible, but the **First True Binary Search** approach continues to work with $O(\log n)$ time and $O(1)$ space without any modification!
