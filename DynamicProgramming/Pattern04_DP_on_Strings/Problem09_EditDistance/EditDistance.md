# Problem 09: Edit Distance (Levenshtein Distance)

* **Problem Links:** [LeetCode 72 - Edit Distance](https://leetcode.com/problems/edit-distance/)
* **Difficulty:** Hard
* **Pattern:** DP on Strings (2-Sequence Alignment & Minimum Cost Transformation)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given two strings `word1` and `word2`, return the **minimum number of operations** required to convert `word1` to `word2`.

You have the following three operations permitted on a word:
1. **Insert** a character
2. **Delete** a character
3. **Replace** a character

### Example 1:
```text
Input: word1 = "horse", word2 = "ros"
Output: 3
Explanation: 
horse -> rorse (replace 'h' with 'r')
rorse -> rose  (delete 'r' at index 3)
rose  -> ros   (delete 'e' at index 4)
Total operations = 3
```

### Example 2:
```text
Input: word1 = "intention", word2 = "execution"
Output: 5
Explanation: 
intention -> inention  (delete 't')
inention  -> enention  (replace 'i' with 'e')
enention  -> exention  (replace 'n' with 'x')
exention  -> exection  (replace 'n' with 'c')
exection  -> execution (insert 'u')
Total operations = 5
```

### Constraints:
* `0 <= word1.length, word2.length <= 500`
* `word1` and `word2` consist of lowercase English letters.

---

## 2. Core Mental Model: 2-Sequence Alignment (Levenshtein Metric)

### What does "Converting word1 to word2" mean?
Imagine two pointers, `i` standing at the end of prefix `word1[0...i]` and `j` standing at the end of prefix `word2[0...j]`.

At any step `(i, j)`, our mission is to make `word1[0...i]` identical to `word2[0...j]`.

```text
               word1:  [  ...  c1  ]   (index i)
               word2:  [  ...  c2  ]   (index j)
```

### Case 1: The Characters Already Match (`word1[i] == word2[j]`)
* If the trailing characters are identical, **zero cost** is incurred.
* No operation is required. We safely advance both pointers:
  ```text
  f(i, j) = f(i - 1, j - 1)
  ```

### Case 2: The Characters Mismatch (`word1[i] != word2[j]`)
We must perform one of the three legal operations to repair the mismatch at `word1[i]`. Each operation incurs a cost of `1` and transforms the state into a smaller subproblem:

```text
                                  word1[i] != word2[j]
                                           |
               +---------------------------+---------------------------+
               |                           |                           |
         1. INSERT                   2. DELETE                   3. REPLACE
    Insert word2[j] into        Delete word1[i] from         Replace word1[i]
          word1                       word1                   with word2[j]
               |                           |                           |
    word2[j] is matched;        word1[i] is discarded;       Both positions are
    word1 pointer stays at i    word2 pointer stays at j     now matched
               |                           |                           |
          f(i, j - 1)                 f(i - 1, j)                 f(i - 1, j - 1)
```

#### Detailed Breakdown of the 3 Operations:
1. **Insert `word2[j]` into `word1`:**
   * Hypothetically place character `word2[j]` right after index `i` in `word1`.
   * Now, that inserted character matches `word2[j]`.
   * Therefore, `word2[j]` is fulfilled (advance pointer `j` to `j - 1`).
   * But original prefix `word1[0...i]` is untouched and still needs to match `word2[0...j - 1]`.
   * **Subproblem:** `1 + f(i, j - 1)`

2. **Delete `word1[i]` from `word1`:**
   * Drop character `word1[i]`.
   * The pointer on `word1` retreats to `i - 1`.
   * Pointer `j` on `word2` remains in place because `word2[j]` has not yet found a match.
   * **Subproblem:** `1 + f(i - 1, j)`

3. **Replace `word1[i]` with `word2[j]`:**
   * Overwrite `word1[i]` to become `word2[j]`.
   * Both characters now match and are fulfilled.
   * Both pointers retreat to `i - 1` and `j - 1`.
   * **Subproblem:** `1 + f(i - 1, j - 1)`

To minimize the total edit cost, we take the minimum of all 3 possibilities:
```text
f(i, j) = 1 + min( f(i, j - 1), f(i - 1, j), f(i - 1, j - 1) )
```

---

## 3. Base Case Invariants (The Boundaries)

* **If `i < 0` (`word1` is empty):**
  To convert an empty string `""` into a prefix `word2[0...j]`, we must **insert all `j + 1` characters**.
  ```text
  f(-1, j) = j + 1
  ```
* **If `j < 0` (`word2` is empty):**
  To convert prefix `word1[0...i]` into an empty string `""`, we must **delete all `i + 1` characters**.
  ```text
  f(i, -1) = i + 1
  ```
* **If both `i < 0` and `j < 0`:**
  Both strings are empty; cost is `0`.

---

## 4. Visual Execution Trace: `word1 = "horse"`, `word2 = "ros"`

Let `m = 5` (`"horse"`), `n = 3` (`"ros"`).

### 1-Indexed Coordinate Shift:
* `dp[i][j]` represents the minimum edit distance between `word1[0...i-1]` and `word2[0...j-1]`.
* Row 0 (`word1 = ""`): `dp[0][j] = j` (insertions).
* Column 0 (`word2 = ""`): `dp[i][0] = i` (deletions).

```text
Levenshtein DP Table:
       eps    r    o    s
 eps:   0    1    2    3
  h:    1    1    2    3
  o:    2    2    1    2
  r:    3    2    2    2
  s:    4    3    3    2
  e:    5    4    4    3
```

### Cell-by-Cell Derivation Walkthrough:
* **`dp[1][1]` ('h' vs 'r'):**
  `'h' != 'r'`.
  `insert = dp[1][0] = 1`, `delete = dp[0][1] = 1`, `replace = dp[0][0] = 0`.
  `dp[1][1] = 1 + min(1, 1, 0) = 1` (Replace 'h' with 'r').
* **`dp[2][2]` ('o' vs 'o'):**
  `'o' == 'o'`.
  Match! Take diagonal directly: `dp[2][2] = dp[1][1] = 1`.
* **`dp[3][1]` ('r' vs 'r'):**
  `'r' == 'r'`.
  Match! Take diagonal directly: `dp[3][1] = dp[2][0] = 2`.
* **`dp[5][3]` ('e' vs 's'):**
  `'e' != 's'`.
  `insert = dp[5][2] = 4`, `delete = dp[4][3] = 2`, `replace = dp[4][2] = 3`.
  `dp[5][3] = 1 + min(4, 2, 3) = 1 + 2 = 3`.

Final answer: `dp[5][3] = 3`.

---

## 5. Geometric Interpretation on the Grid

Each cell `(i, j)` receives transitions from exactly 3 neighboring cells:

```text
              (i - 1, j - 1)  ----->  (i - 1, j)
               [REPLACE]              [DELETE]
               cost: 0 or 1           cost: +1
                    \                     |
                     \                    |
                      v                   v
                (i, j - 1)    ----->    (i, j)
               [INSERT]
               cost: +1
```

* **Horizontal movement `(i, j - 1) -> (i, j)`:** Inserting into `word1` (moving forward along `word2`).
* **Vertical movement `(i - 1, j) -> (i, j)`:** Deleting from `word1` (moving forward along `word1` without consuming `word2`).
* **Diagonal movement `(i - 1, j - 1) -> (i, j)`:** Consuming both characters (free match if equal, or substitution if unequal).

---

## 6. Deep Walkthrough of User's Solution & Enhancements

### User's Code Analysis:
The user cleanly recognized and implemented:
1. **Recursion:** Base cases return `index1 + 1` and `index2 + 1`. Recursive branching tests match vs 3 operations.
2. **Memoization:** 2D memo table initialized to `-1`.
3. **Tabulation:** 1-indexed shift with base cases `dp[i][0] = i` and `dp[0][j] = j`.
4. **Space-Optimized (2 Rows):** Rolling array using `prev` and `curr` of size `l2 + 1`.

### SDE-3 Optimizations & Enhancements:

#### Optimization 1: Dimension Minimization `O(min(m, n))`
If `word1.length() < word2.length()`, swapping the inputs `minDistance(word2, word1)` is mathematically valid because edit distance is symmetric:
```text
EditDistance(A, B) == EditDistance(B, A)
```
Proof: Every insertion in `A` corresponds to a deletion in `B`, and every substitution in `A` corresponds to the inverse substitution in `B`.
Thus, we can always choose the shorter string for the DP array size, guaranteeing `O(min(m, n))` memory!

#### Optimization 2: True 1D Array Optimization with `prevDiag`
Instead of reallocating `int[] curr = new int[n + 1]` on every iteration:
Notice what `dp[j]` depends on:
* `dp[j - 1]` (from the **current row**, already updated) -> Insert
* `dp[j]` (from the **previous row**, before being updated) -> Delete
* `dp[i - 1][j - 1]` (the old diagonal value before `dp[j - 1]` was overwritten) -> Replace / Match

If we maintain a single scalar variable `prevDiag` that holds `dp[j - 1]` prior to its update:
```java
int prevDiag = dp[0];
dp[0] = i;

for (int j = 1; j <= n; j++) {
    int temp = dp[j]; // will become prevDiag for column j + 1
    if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
        dp[j] = prevDiag;
    } else {
        dp[j] = 1 + Math.min(dp[j - 1], Math.min(dp[j], prevDiag));
    }
    prevDiag = temp;
}
```
This achieves:
* **Single allocation** of a 1D array of size `min(m, n) + 1`.
* **Zero GC pressure** during execution.
* **Maximum CPU cache locality**.

---

## 7. Subtle Pitfalls & Edge Cases

1. **Empty Strings:**
   * `word1 = ""`, `word2 = "abc"` -> Result is `3` (3 insertions).
   * `word1 = "abc"`, `word2 = ""` -> Result is `3` (3 deletions).
   * `word1 = ""`, `word2 = ""` -> Result is `0`.
   * Handled gracefully by base cases `dp[0][j] = j` and `dp[i][0] = i`.

2. **Identical Strings:**
   * `word1 = "leetcode"`, `word2 = "leetcode"` -> Result is `0`.
   * Diagonals propagate `0` down to `dp[m][n]`.

3. **Disjoint Strings:**
   * `word1 = "abc"`, `word2 = "xyz"` -> Result is `3` (3 replacements).
   * Replace operation costs `1`, so `3` replacements are chosen over `3` deletions + `3` insertions (`6` operations).

4. **Off-By-One Indexing in Tabulation:**
   * When using 1-indexed tables of size `(m + 1) * (n + 1)`, remember that `dp[i][j]` maps to characters `word1.charAt(i - 1)` and `word2.charAt(j - 1)`.

---

## 8. All Implementations

### Approach 1: Pure Recursion (Brute Force)
* **Time Complexity:** `O(3^(m + n))`
* **Space Complexity:** `O(m + n)` (Recursion stack depth)

```java
public int minDistance(String word1, String word2) {
    return editDist(word1.length() - 1, word2.length() - 1, word1, word2);
}

private int editDist(int i, int j, String s1, String s2) {
    if (i < 0) return j + 1;
    if (j < 0) return i + 1;

    if (s1.charAt(i) == s2.charAt(j)) {
        return editDist(i - 1, j - 1, s1, s2);
    }
    int insertOp = editDist(i, j - 1, s1, s2);
    int deleteOp = editDist(i - 1, j, s1, s2);
    int replaceOp = editDist(i - 1, j - 1, s1, s2);

    return 1 + Math.min(insertOp, Math.min(deleteOp, replaceOp));
}
```

### Approach 2: Top-Down DP with Memoization
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(m * n) + O(m + n)`

```java
public int minDistance(String word1, String word2) {
    int m = word1.length(), n = word2.length();
    int[][] dp = new int[m][n];
    for (int[] row : dp) Arrays.fill(row, -1);
    return editDist(m - 1, n - 1, word1, word2, dp);
}

private int editDist(int i, int j, String s1, String s2, int[][] dp) {
    if (i < 0) return j + 1;
    if (j < 0) return i + 1;
    if (dp[i][j] != -1) return dp[i][j];

    if (s1.charAt(i) == s2.charAt(j)) {
        return dp[i][j] = editDist(i - 1, j - 1, s1, s2, dp);
    }
    int insertOp = editDist(i, j - 1, s1, s2, dp);
    int deleteOp = editDist(i - 1, j, s1, s2, dp);
    int replaceOp = editDist(i - 1, j - 1, s1, s2, dp);

    return dp[i][j] = 1 + Math.min(insertOp, Math.min(deleteOp, replaceOp));
}
```

### Approach 3: Bottom-Up 2D Tabulation
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(m * n)`

```java
public int minDistance(String word1, String word2) {
    int m = word1.length(), n = word2.length();
    int[][] dp = new int[m + 1][n + 1];

    for (int j = 0; j <= n; j++) dp[0][j] = j;
    for (int i = 0; i <= m; i++) dp[i][0] = i;

    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                dp[i][j] = dp[i - 1][j - 1];
            } else {
                dp[i][j] = 1 + Math.min(dp[i][j - 1], Math.min(dp[i - 1][j], dp[i - 1][j - 1]));
            }
        }
    }
    return dp[m][n];
}
```

### Approach 4: Space-Optimized DP (2 Rolling Rows)
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(min(m, n))`

```java
public int minDistance(String word1, String word2) {
    if (word1.length() < word2.length()) {
        return minDistance(word2, word1);
    }
    int m = word1.length(), n = word2.length();
    int[] prev = new int[n + 1];
    for (int j = 0; j <= n; j++) prev[j] = j;

    for (int i = 1; i <= m; i++) {
        int[] curr = new int[n + 1];
        curr[0] = i;
        for (int j = 1; j <= n; j++) {
            if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                curr[j] = prev[j - 1];
            } else {
                curr[j] = 1 + Math.min(curr[j - 1], Math.min(prev[j], prev[j - 1]));
            }
        }
        prev = curr;
    }
    return prev[n];
}
```

### Approach 5: Globally Optimal 1D Single Array DP with `prevDiag`
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(min(m, n))` using a single array with zero garbage collection overhead.

```java
public int minDistance(String word1, String word2) {
    if (word1.length() < word2.length()) {
        return minDistance(word2, word1);
    }
    int m = word1.length(), n = word2.length();
    int[] dp = new int[n + 1];
    for (int j = 0; j <= n; j++) dp[j] = j;

    for (int i = 1; i <= m; i++) {
        int prevDiag = dp[0];
        dp[0] = i;

        for (int j = 1; j <= n; j++) {
            int temp = dp[j];
            if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                dp[j] = prevDiag;
            } else {
                dp[j] = 1 + Math.min(dp[j - 1], Math.min(dp[j], prevDiag));
            }
            prevDiag = temp;
        }
    }
    return dp[n];
}
```

---

## 9. Comparison Table

| Approach | Time Complexity | Space Complexity | GC Overhead | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|---|
| **1. Pure Recursion** | `O(3^(m + n))` | `O(m + n)` | Minimal | Intuitive mental model; directly mirrors choices | Exponential TLE; massive call stack | Only as a 2-minute starting thought |
| **2. Memoization** | `O(m * n)` | `O(m * n) + O(m + n)` | Moderate | Only computes reachable states | Call stack recursion limit; table overhead | Excellent for explaining state DAG |
| **3. 2D Tabulation** | `O(m * n)` | `O(m * n)` | High | Iterative; easy to reconstruct optimal edits | Allocates full matrix in memory | Standard baseline solution |
| **4. 2-Row Rolling** | `O(m * n)` | `O(min(m, n))` | Moderate | Drops 2D table down to 2 rows | Allocates new `curr[]` on each row | Strong SDE-2 solution |
| **5. 1D Array + prevDiag** | `O(m * n)` | `O(min(m, n))` | **Zero** | Single 1D array; maximum cache locality | Requires tracking scalar `prevDiag` | **SDE-3 Bar Raiser Champion** |

---

## 10. Real-World Applications & SDE-3 Interview Follow-Up Questions

### 1. Fuzzy Search & Search Engine Query Autocorrect
* **Scenario:** When a user types `"gogle"`, Google suggests `"google"`.
* **Application:** Lucene and Elasticsearch use **Levenshtein Automata** compiled into Finite State Transducers (FST). Instead of computing `O(m * n)` DP for millions of dictionary words, the target string is compiled into a DFA that accepts any word within edit distance `k <= 2` in `O(length)` time!

### 2. Bioinformatics & DNA / Protein Sequence Alignment
* **Scenario:** Aligning two DNA sequences (`"AGCTGAC"` vs `"AGTGAC"`).
* **Application:** The **Needleman-Wunsch algorithm** for global sequence alignment is an exact generalized formulation of Levenshtein distance, where matches, mismatches, and insertions/deletions (indels) have domain-specific biological scoring matrices (PAM, BLOSUM).

### 3. Git Diff (Myers Diff Algorithm vs Levenshtein)
* **Question:** *"Why does `git diff` not use Levenshtein distance?"*
* **Answer:** `git diff` cares about **insertions and deletions** of whole lines, not character substitutions. It uses **Myers' Diff Algorithm**, which models diffing as finding the shortest edit path on an edit graph with only horizontal (delete) and vertical (insert) edges, solved in `O((N + M) * D)` where `D` is the edit distance!

### 4. Damerau-Levenshtein Distance (Transpositions)
* **Question:** *"In human typing errors, adjacent letter swaps (e.g., 'teh' -> 'the') are frequent. How do we support transposition?"*
* **Answer:** **Damerau-Levenshtein distance** introduces a 4th operation: **transposition of two adjacent characters**.
  ```text
  If word1[i-1] == word2[j-2] and word1[i-2] == word2[j-1]:
      dp[i][j] = min(dp[i][j], 1 + dp[i - 2][j - 2])
  ```
