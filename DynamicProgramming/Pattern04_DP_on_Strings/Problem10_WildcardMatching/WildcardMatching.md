# Problem 10: Wildcard Matching

* **Problem Links:** [LeetCode 44 - Wildcard Matching](https://leetcode.com/problems/wildcard-matching/)
* **Difficulty:** Hard
* **Pattern:** DP on Strings (2-Sequence Alignment & Pattern Matching)
* **Topic:** Dynamic Programming

---

## 1. Problem Statement & Rules

Given an input string `s` and a pattern `p`, implement wildcard pattern matching with support for `'?'` and `'*'` where:
* `'?'` Matches any **single** character.
* `'*'` Matches **any sequence** of characters (including the **empty sequence**).

The matching must cover the **entire** input string (full string match, not partial).

### Example 1:
```text
Input: s = "aa", p = "a"
Output: false
Explanation: "a" does not match the entire string "aa".
```

### Example 2:
```text
Input: s = "aa", p = "*"
Output: true
Explanation: '*' matches any sequence, including "aa".
```

### Example 3:
```text
Input: s = "cb", p = "?a"
Output: false
Explanation: '?' matches 'c', but the second letter is 'a', which does not match 'b'.
```

### Example 4:
```text
Input: s = "adceb", p = "*a*b"
Output: true
Explanation: 
First '*' matches empty sequence "".
'a' matches 'a'.
Second '*' matches "dce".
'b' matches 'b'.
```

### Constraints:
* `0 <= s.length, p.length <= 2000`
* `s` contains only lowercase English letters.
* `p` contains lowercase English letters, `'?'` or `'*'`.

---

## 2. Core Mental Model: 2-Sequence Alignment with Wildcards

Consider two pointers: `i` traversing source string `s[0...i]` and `j` traversing pattern string `p[0...j]`.

```text
               s:  [  ...  s[i]  ]
               p:  [  ...  p[j]  ]
```

At each step `(i, j)`, we have three distinct scenarios depending on character `p[j]`:

```text
                                  What is p[j]?
                                        |
               +------------------------+------------------------+
               |                        |                        |
        Alphabet / '?'                 '*'                    Mismatch
     (s[i] == p[j] || p[j] == '?')      |                  (s[i] != p[j])
               |                        |                        |
        Direct 1-to-1 match       Two Choices:                 false
               |                        |
          f(i - 1, j - 1)         +-----+-----+
                                  |           |
                              Choice A:   Choice B:
                             Match Empty  Match 1+ chars
                                  |           |
                              f(i, j - 1)  f(i - 1, j)
```

### Case 1: Exact Character Match or Single Wildcard (`s[i] == p[j] || p[j] == '?'`)
* Character `p[j]` matches `s[i]` exactly, or `'?'` takes the place of `s[i]`.
* Both characters are consumed.
* Subproblem reduces to:
  ```text
  f(i, j) = f(i - 1, j - 1)
  ```

### Case 2: Multi-Character Wildcard (`p[j] == '*'`)
The asterisk `*` can represent any sequence of any length (0, 1, 2, ...).
Rather than branching into a loop of length `0` to `i`, we observe a clean DP split into two mutually sufficient choices:

1. **Choice A: `*` matches ZERO characters (Empty Sequence):**
   * The `'*'` is consumed without matching any character from `s`.
   * String pointer `i` stays in place; pattern pointer retreats to `j - 1`.
   * **Subproblem:** `f(i, j - 1)`

2. **Choice B: `*` matches ONE OR MORE characters:**
   * The `'*'` consumes the current character `s[i]`.
   * Because `*` can match multiple characters, the `'*'` is **not** consumed; pointer `j` remains at `*` so it can absorb subsequent characters if needed.
   * String pointer retreats to `i - 1`.
   * **Subproblem:** `f(i - 1, j)`

Combining both choices:
```text
f(i, j) = f(i, j - 1) || f(i - 1, j)
```

### Case 3: Character Mismatch (`s[i] != p[j]`)
* Neither wildcard nor match applies.
* Returns `false`.

---

## 3. Base Case Invariants (The Boundaries)

Let `f(i, j)` be evaluated at 0-indexed string coordinates:
* **Both exhausted (`i < 0 && j < 0`):**
  Empty string matches empty pattern $\to$ **`true`**.
* **Pattern exhausted, source remains (`j < 0 && i >= 0`):**
  A non-empty string cannot match an empty pattern $\to$ **`false`**.
* **Source exhausted, pattern remains (`i < 0 && j >= 0`):**
  An empty string can ONLY match a pattern if **every remaining character in `p[0...j]` is `'*'`**.
  If any character is a letter or `'?'`, it requires at least one character $\to$ **`false`**.

### 1-Indexed Coordinate Shift (Tabulation):
* Table size: `(m + 1) * (n + 1)`
* `dp[0][0] = true`
* `dp[i][0] = false` for all `i >= 1`
* `dp[0][j]`:
  ```text
  dp[0][j] = dp[0][j - 1]   if p[j - 1] == '*'
  dp[0][j] = false          otherwise
  ```

---

## 4. Visual Execution Trace: `s = "adceb"`, `p = "*a*b"`

Let `m = 5` (`"adceb"`), `n = 4` (`"*a*b"`).

```text
       eps    *    a    *    b
 eps:   T     T    .    .    .
  a:    .     T    T    T    .
  d:    .     T    .    T    .
  c:    .     T    .    T    .
  e:    .     T    .    T    .
  b:    .     T    .    T    T
```

### Step-by-Step Cell Walkthrough:
* **Row `eps` (i = 0):**
  `p[0] = '*'` $\to$ `dp[0][1] = true`.
  `p[1] = 'a'` $\to$ breaks, remaining are `false`.
* **Row `a` (i = 1):**
  * `j = 1 ('*')`: `dp[1][0] || dp[0][1] = false || true = true`.
  * `j = 2 ('a')`: `'a' == 'a'` $\to$ diagonal `dp[0][1] = true`.
  * `j = 3 ('*')`: `dp[1][2] || dp[0][3] = true || false = true`.
  * `j = 4 ('b')`: `'a' != 'b'` $\to$ `false`.
* **Row `b` (i = 5):**
  * `j = 4 ('b')`: `'b' == 'b'` $\to$ diagonal `dp[4][3] = true`!

Final answer: `dp[5][4] = true`.

---

## 5. LeetCode 44 (Wildcard) vs LeetCode 10 (Regex): The Key Difference

Many candidates conflate LeetCode 44 (`Wildcard Matching`) and LeetCode 10 (`Regular Expression Matching`).

| Feature | LeetCode 44: Wildcard Matching | LeetCode 10: Regular Expression Matching |
|---|---|---|
| **Syntax** | Standalone `'*'` and `'?'` | `'*'` binds to **preceding** character (`a*`, `.*`) |
| **`*` Meaning** | Matches any arbitrary sequence | Matches 0 or more occurrences of the **preceding element** |
| **Lookahead** | None required; `'*'` acts independently | Requires 1-char lookahead: check if `p[j + 1] == '*'` |
| **State Dependencies** | `dp[i][j - 1] \|\| dp[i - 1][j]` | `dp[i][j - 2] \|\| (match && dp[i - 1][j])` |
| **Greedy Solvability** | **Yes! Solvable in O(1) space** via Star-Backtracking | **No!** Requires backtracking/DP due to lookahead binding |

---

## 6. The SDE-3 Bar Raiser Breakthrough: Greedy Two Pointers with Backtracking (O(1) Auxiliary Space)

In an SDE-3 interview at Google or Meta, after presenting the `O(n)` space DP solution, the interviewer will ask:
> *"Can you solve this without the DP table in O(1) auxiliary space?"*

### The Core Insight:
Because `'*'` can match **any** sequence, we only need to remember the **most recent `'*'` position**. If we hit a mismatch down the road, we don't need to explore all combinations of prior stars—we only need to rewind to the latest `'*'` and let it absorb one more character!

### The Algorithm:
1. Pointers: `sIdx` for `s`, `pIdx` for `p`.
2. State markers:
   * `starIdx`: index of the latest `'*'` in `p` (initially `-1`).
   * `sTmpIdx`: index in `s` where the latest `'*'` started matching.
3. While `sIdx < s.length()`:
   * **Case 1 (Match or `?`):** Increment both `sIdx++`, `pIdx++`.
   * **Case 2 (Found `*`):** Save checkpoint: `starIdx = pIdx`, `sTmpIdx = sIdx`. Advance `pIdx++` (assume `*` matches 0 characters first).
   * **Case 3 (Mismatch, but `starIdx != -1`):** Backtrack! Rewind `pIdx` to `starIdx + 1`. Increment `sTmpIdx++` (force `*` to absorb 1 more character). Set `sIdx = sTmpIdx`.
   * **Case 4 (Mismatch, no `*`):** Immediate `false`.
4. After `s` is exhausted, consume all trailing `'*'` in `p`. Return `pIdx == p.length()`.

```java
public boolean isMatch(String s, String p) {
    int sIdx = 0, pIdx = 0;
    int starIdx = -1, sTmpIdx = -1;
    int m = s.length(), n = p.length();

    while (sIdx < m) {
        if (pIdx < n && (p.charAt(pIdx) == '?' || p.charAt(pIdx) == s.charAt(sIdx))) {
            sIdx++;
            pIdx++;
        } else if (pIdx < n && p.charAt(pIdx) == '*') {
            starIdx = pIdx;
            sTmpIdx = sIdx;
            pIdx++;
        } else if (starIdx != -1) {
            pIdx = starIdx + 1;
            sTmpIdx++;
            sIdx = sTmpIdx;
        } else {
            return false;
        }
    }

    while (pIdx < n && p.charAt(pIdx) == '*') {
        pIdx++;
    }

    return pIdx == n;
}
```

* **Auxiliary Space:** `O(1)` — Absolute minimum possible memory!
* **Average Time:** `O(m + n)` — Linear in practice for almost all realistic strings.

---

## 7. Deep Walkthrough of User's Solution & Refinements

### User's Code Evaluation:
The user cleanly recognized:
1. **Recursion:** Correct base cases, loop checking remaining `'*'`, and branching on `*` (`wildcard(i-1, j) || wildcard(i, j-1)`).
2. **Tabulation:** Clean 1-indexed DP table, proper initialization of `dp[0][j]` up to first non-`*`, and correct state updates.
3. **Space Optimization:** 2-row rolling array (`prev` and `curr`).

### Refinements Curated:
* In addition to the 2-row solution, we curated the **1D Single-Array DP with `prevDiag`** to avoid repeated allocations of `curr`.
* We added the **Greedy Two Pointers with Backtracking** algorithm, elevating the submission to Staff / SDE-3 Bar Raiser status.

---

## 8. All Implementations

### Approach 1: Pure Recursion (Top-Down)
* **Time Complexity:** `O(2^(m + n))`
* **Space Complexity:** `O(m + n)`

```java
public boolean isMatch(String s, String p) {
    return matchRec(s.length() - 1, p.length() - 1, s, p);
}

private boolean matchRec(int i, int j, String s, String p) {
    if (i < 0 && j < 0) return true;
    if (j < 0) return false;
    if (i < 0) {
        for (int k = 0; k <= j; k++) {
            if (p.charAt(k) != '*') return false;
        }
        return true;
    }

    if (s.charAt(i) == p.charAt(j) || p.charAt(j) == '?') {
        return matchRec(i - 1, j - 1, s, p);
    }
    if (p.charAt(j) == '*') {
        return matchRec(i, j - 1, s, p) || matchRec(i - 1, j, s, p);
    }
    return false;
}
```

### Approach 2: Top-Down DP with Memoization
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(m * n) + O(m + n)`

```java
public boolean isMatch(String s, String p) {
    int m = s.length(), n = p.length();
    int[][] memo = new int[m + 1][n + 1]; // 0: unvisited, 1: true, 2: false
    return matchMemo(m, n, s, p, memo);
}

private boolean matchMemo(int i, int j, String s, String p, int[][] memo) {
    if (memo[i][j] != 0) return memo[i][j] == 1;

    boolean res;
    if (i == 0 && j == 0) res = true;
    else if (j == 0) res = false;
    else if (i == 0) {
        res = true;
        for (int k = 1; k <= j; k++) {
            if (p.charAt(k - 1) != '*') { res = false; break; }
        }
    } else {
        char sc = s.charAt(i - 1), pc = p.charAt(j - 1);
        if (sc == pc || pc == '?') res = matchMemo(i - 1, j - 1, s, p, memo);
        else if (pc == '*') res = matchMemo(i, j - 1, s, p, memo) || matchMemo(i - 1, j, s, p, memo);
        else res = false;
    }

    memo[i][j] = res ? 1 : 2;
    return res;
}
```

### Approach 3: Bottom-Up 2D Tabulation
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(m * n)`

```java
public boolean isMatch(String s, String p) {
    int m = s.length(), n = p.length();
    boolean[][] dp = new boolean[m + 1][n + 1];
    dp[0][0] = true;

    for (int j = 1; j <= n; j++) {
        if (p.charAt(j - 1) == '*') dp[0][j] = dp[0][j - 1];
        else break;
    }

    for (int i = 1; i <= m; i++) {
        for (int j = 1; j <= n; j++) {
            char sc = s.charAt(i - 1), pc = p.charAt(j - 1);
            if (sc == pc || pc == '?') dp[i][j] = dp[i - 1][j - 1];
            else if (pc == '*') dp[i][j] = dp[i][j - 1] || dp[i - 1][j];
        }
    }
    return dp[m][n];
}
```

### Approach 4: Space-Optimized DP (2-Row Rolling)
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(n)`

```java
public boolean isMatch(String s, String p) {
    int m = s.length(), n = p.length();
    boolean[] prev = new boolean[n + 1];
    prev[0] = true;

    for (int j = 1; j <= n; j++) {
        if (p.charAt(j - 1) == '*') prev[j] = prev[j - 1];
        else break;
    }

    for (int i = 1; i <= m; i++) {
        boolean[] curr = new boolean[n + 1];
        for (int j = 1; j <= n; j++) {
            char sc = s.charAt(i - 1), pc = p.charAt(j - 1);
            if (sc == pc || pc == '?') curr[j] = prev[j - 1];
            else if (pc == '*') curr[j] = curr[j - 1] || prev[j];
        }
        prev = curr;
    }
    return prev[n];
}
```

### Approach 5: 1D Single Array DP with `prevDiag`
* **Time Complexity:** `O(m * n)`
* **Space Complexity:** `O(n)` (Zero GC overhead)

```java
public boolean isMatch(String s, String p) {
    int m = s.length(), n = p.length();
    boolean[] dp = new boolean[n + 1];
    dp[0] = true;

    for (int j = 1; j <= n; j++) {
        if (p.charAt(j - 1) == '*') dp[j] = dp[j - 1];
        else break;
    }

    for (int i = 1; i <= m; i++) {
        boolean prevDiag = dp[0];
        dp[0] = false;

        for (int j = 1; j <= n; j++) {
            boolean temp = dp[j];
            char sc = s.charAt(i - 1), pc = p.charAt(j - 1);
            if (sc == pc || pc == '?') dp[j] = prevDiag;
            else if (pc == '*') dp[j] = dp[j - 1] || dp[j];
            else dp[j] = false;
            prevDiag = temp;
        }
    }
    return dp[n];
}
```

### Approach 6: Greedy Two Pointers with Backtracking
* **Time Complexity:** `O(m * n)` worst case, `O(m + n)` average case
* **Space Complexity:** `O(1)` [Globally Optimal]

```java
public boolean isMatch(String s, String p) {
    int sIdx = 0, pIdx = 0;
    int starIdx = -1, sTmpIdx = -1;
    int m = s.length(), n = p.length();

    while (sIdx < m) {
        if (pIdx < n && (p.charAt(pIdx) == '?' || p.charAt(pIdx) == s.charAt(sIdx))) {
            sIdx++;
            pIdx++;
        } else if (pIdx < n && p.charAt(pIdx) == '*') {
            starIdx = pIdx;
            sTmpIdx = sIdx;
            pIdx++;
        } else if (starIdx != -1) {
            pIdx = starIdx + 1;
            sTmpIdx++;
            sIdx = sTmpIdx;
        } else {
            return false;
        }
    }

    while (pIdx < n && p.charAt(pIdx) == '*') {
        pIdx++;
    }

    return pIdx == n;
}
```

---

## 9. Comparison Table

| Approach | Time Complexity | Space Complexity | GC Pressure | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|---|
| **1. Pure Recursion** | `O(2^(m + n))` | `O(m + n)` | Minimal | Pure definition of transitions | Severe TLE on LeetCode | Good 2-minute starter |
| **2. Memoization** | `O(m * n)` | `O(m * n) + O(m + n)` | Moderate | Top-down, intuitive pruning | Stack overflow risk for large strings | Solid baseline |
| **3. 2D Tabulation** | `O(m * n)` | `O(m * n)` | High | Iterative; no recursion overhead | Allocates `m * n` matrix | Expected SDE-2 solution |
| **4. 2-Row Rolling DP** | `O(m * n)` | `O(n)` | Low | Drops space dimension | Allocates `curr` array per row | Standard SDE-2/3 solution |
| **5. 1D Array + prevDiag** | `O(m * n)` | `O(n)` | **Zero** | Single array; maximum cache locality | Requires tracking `prevDiag` | Excellent DP implementation |
| **6. Greedy Backtracking** | `O(m + n)` avg, `O(m * n)` worst | **`O(1)`** | **Zero** | **O(1) memory! Blazing fast in practice** | Requires careful loop state management | **SDE-3 Bar Raiser Champion** |

---

## 10. Real-World Applications & SDE-3 System Design Follow-Up

### 1. File System Globbing (`bash`, `.gitignore`, `glob()`)
* **Scenario:** Linux shell globbing like `ls *.log` or git patterns `src/**/*.java`.
* **Application:** Shells and git match file paths using wildcard semantics (`*` matches within a path segment; `**` matches across directory boundaries). The greedy backtracking approach is the foundation for high-performance glob engines.

### 2. Reverse Proxy Routing (Nginx, Envoy, Spring Cloud Gateway)
* **Scenario:** Routing incoming HTTP requests based on URL path templates (e.g. `/api/v1/users/*/orders`).
* **Application:** Gateways compile path route patterns into Radix Trees or Finite Automata using wildcard matching principles to route millions of requests per second with microsecond latency.

### 3. AWS IAM Policy Resource Matching
* **Scenario:** Evaluating resource ARN wildcards like `arn:aws:s3:::my-bucket/logs/*-2026.json`.
* **Application:** IAM policy engines evaluate wildcard patterns on authorization requests using deterministic finite automata (DFA) constructed from wildcard patterns.
