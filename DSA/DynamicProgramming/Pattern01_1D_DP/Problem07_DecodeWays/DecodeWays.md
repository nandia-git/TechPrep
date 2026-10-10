# Problem 07: Decode Ways (LeetCode 91 - Medium)

---

## 1. Problem Statement & Rules

A message containing letters from `A-Z` can be encoded into numbers using the following mapping:
```text
'A' -> "1"
'B' -> "2"
...
'Z' -> "26"
```

To decode an encoded message, all the digits must be grouped and then mapped back into letters using the reverse of the mapping above. There may be multiple ways to decode a given string.

For example, `"11106"` can be mapped into:
- `"AAJF"` with the grouping `(1, 1, 10, 6)`
- `"KJF"` with the grouping `(11, 10, 6)`

Note that the grouping `(1, 11, 06)` is **invalid** because `"06"` cannot be mapped into `'F'` since `'6'` is different from `"06"` (no leading zeros allowed in any token).

Given a string `s` containing only digits, return the **number of ways** to decode it.

---

### Constraints
- `1 <= s.length <= 100`
- `s` consists of only digits (`'0'` through `'9'`).

---

### Examples

| Example | Input `s` | Output | Explanation |
|---|---|:---:|---|
| **Ex 1** | `"12"` | **`2`** | `"12"` can be decoded as `"AB"` `(1, 2)` or `"L"` `(12)`. |
| **Ex 2** | `"226"` | **`3`** | Can be decoded as `"BZ"` `(2, 26)`, `"VF"` `(22, 6)`, or `"BBF"` `(2, 2, 6)`. |
| **Ex 3** | `"06"` | **`0`** | `"0"` cannot be mapped to anything, and `"06"` has a leading zero, which is invalid. |
| **Ex 4** | `"10"` | **`1`** | Can only be grouped as `(10)` -> `"J"`. `"0"` by itself is invalid. |
| **Ex 5** | `"2101"` | **`1`** | Only valid grouping is `(2, 10, 1)` -> `"UJA"`. |

---

## 2. Core Mental Model: Climbing Stairs with Conditional Gates

If every digit between 1 and 9 could pair freely with its neighbor up to 99, this problem would be **identical** to [Problem 01: Climbing Stairs](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem01_ClimbingStairs):
- Take 1 step: single digit.
- Take 2 steps: double digit.
- `dp[i] = dp[i - 1] + dp[i - 2]` (Fibonacci numbers).

However, in **Decode Ways**, each step has **strict validity gates**:

```text
Decision at index i:
┌─────────────────────────────────────────────────────────────────────────────┐
│ 1-Step Jump (Single Digit s[i-1]):                                          │
│   Is s[i-1] != '0'?                                                         │
│   ├── YES (1 to 9): Valid! Contributes dp[i - 1] ways.                     │
│   └── NO  ('0'):    Invalid! Single '0' maps to nothing. Contributes 0.     │
│                                                                             │
│ 2-Step Jump (Two Digits s[i-2...i-1]):                                      │
│   Is the two-digit number between 10 and 26 inclusive?                      │
│   ├── YES (10 to 26): Valid! Contributes dp[i - 2] ways.                   │
│   └── NO  (< 10 or > 26): Invalid! (e.g., '06', '27', '30'). Contributes 0.│
└─────────────────────────────────────────────────────────────────────────────┘
```

### Recurrence Relation

Let `dp[i]` be the number of ways to decode the prefix `s[0...i-1]` of length `i`:

```text
dp[i] = (valid_single(s[i-1]) ? dp[i - 1] : 0)
      + (valid_pair(s[i-2...i-1]) ? dp[i - 2] : 0)
```

Base cases:
- `dp[0] = 1`: An empty prefix has exactly 1 valid way (the empty string). This is required so that when the first two characters form a valid token (e.g. `"12"` taking the 2-step jump), `dp[2]` gets `dp[0] = 1` way.
- For `i = 1`: only the single digit check applies.

---

## 3. Deep Walkthrough of User's Solution

You built the complete 4-tier DP progression from scratch:

```text
Tier 1: Recursion (Right-to-Left / Prefix)
  └── Tier 2: Memoization (dp[index] cache)
        └── Tier 3: Bottom-Up Tabulation (dp[0...n] array)
              └── Tier 4: Space-Optimized O(1) (prev1, prev2)
```

### 1. The Recursive Formulation (Right-to-Left)
Your function `decodeWays(index, s)` finds the number of ways to decode the prefix ending at `index`:
- If `index < 0`, all characters have been successfully decoded, so return `1`.
- If `s[index]` is between `'1'` and `'9'`, we take a single digit and recurse on `index - 1`.
- If `index >= 1` and `s[index-1...index]` is between `10` and `26`, we take a two-digit pair and recurse on `index - 2`.
- Total ways = `singlePick + doublePick`.

### 2. Tabulation State Invariant
In bottom-up tabulation:
- `dp[0] = 1` (empty string)
- Iterate `i` from `1` to `n`:
  - `singlePick = (s[i-1] != '0') ? dp[i - 1] : 0`
  - `doublePick = (i >= 2 && 10 <= val <= 26) ? dp[i - 2] : 0`
  - `dp[i] = singlePick + doublePick`
- Result is `dp[n]`.

### 3. Rolling Variable Optimization (`O(1)` Space)
Because `dp[i]` only ever queries `dp[i - 1]` and `dp[i - 2]`, we only need two rolling integers:
- `prev1` tracks `dp[i - 1]` (initialized to `1` for `dp[0]`).
- `prev2` tracks `dp[i - 2]` (initialized to `0`).
- At each step:
  ```java
  int curr = singlePick + doublePick;
  prev2 = prev1;
  prev1 = curr;
  ```
- Return `prev1`.

---

## 4. Subtle Pitfalls & The Zero Trap Matrix

The number `'0'` is the source of 95% of all failed submissions on LeetCode 91.

### The Zero Classification Matrix

| Situation | Substring Pattern | Valid? | Action | Example |
|---|---|:---:|---|---|
| **Leading Zero** | `s` starts with `'0'` | ❌ NO | Can never be decoded. Return 0 immediately. | `"06"`, `"0"` |
| **Isolated Zero** | `30`, `40`, `50`, ..., `90` | ❌ NO | Single `'0'` invalid, and two-digit > 26. `dp[i] = 0`. | `"1302"` -> 0 |
| **Double Zero** | `00` | ❌ NO | Neither single nor double can be formed. Total ways drops to 0. | `"100"` -> 0 |
| **Valid Bound Zero** | `10` or `20` | ✅ YES | Single `'0'` invalid, but pair `10` ('J') or `20` ('T') is valid. | `"10"` -> 1, `"20"` -> 1 |
| **Leading Zero in Pair** | `01`, `02`, ..., `09` | ❌ NO | Two-digit value must be `>= 10`. | `"201"` -> (2, 10, 1) |

### Micro-Optimization: Eliminating String Allocations
In an interview, using `Integer.parseInt(s.substring(i - 2, i))` works, but creates unnecessary `String` objects on the heap during every loop iteration.
An interviewer will look favorably on zero-allocation char arithmetic:

```java
// Allocates String + parses:
int doubleIndexVal = Integer.parseInt(s.substring(i - 2, i));

// Zero-allocation char arithmetic (Preferred in High-Performance / Interviews):
char c1 = s.charAt(i - 2);
char c2 = s.charAt(i - 1);
boolean validPair = (c1 == '1') || (c1 == '2' && c2 <= '6');
```

---

## 5. Visual Step-by-Step Execution Trace

### Trace 1: `s = "226"`

```text
Initial State: prev1 = 1 (dp[0]), prev2 = 0

i = 1, char = '2':
  Single digit '2': VALID -> singlePick = prev1 = 1
  Two digits: None (i < 2) -> doublePick = 0
  curr = 1 + 0 = 1
  prev2 = 1, prev1 = 1

i = 2, char = '2':
  Single digit '2': VALID -> singlePick = prev1 = 1
  Two digits "22": VALID (10 <= 22 <= 26) -> doublePick = prev2 = 1
  curr = 1 + 1 = 2
  prev2 = 1, prev1 = 2

i = 3, char = '6':
  Single digit '6': VALID -> singlePick = prev1 = 2
  Two digits "26": VALID (10 <= 26 <= 26) -> doublePick = prev2 = 1
  curr = 2 + 1 = 3
  prev2 = 2, prev1 = 3

Final Result = 3 (decodings: "BZ", "VF", "BBF")
```

---

### Trace 2: `s = "11106"`

```text
Initial State: prev1 = 1 (dp[0]), prev2 = 0

i = 1 ('1'): single = 1, double = 0 => dp[1] = 1, prev2 = 1, prev1 = 1
i = 2 ('1'): single = 1, double = 1 ("11") => dp[2] = 2, prev2 = 1, prev1 = 2
i = 3 ('1'): single = 2, double = 1 ("11") => dp[3] = 3, prev2 = 2, prev1 = 3
i = 4 ('0'): single = 0 (char is '0'!), double = 2 ("10" valid) => dp[4] = 2, prev2 = 3, prev1 = 2
i = 5 ('6'): single = 2, double = 0 ("06" has leading zero!) => dp[5] = 2, prev2 = 2, prev1 = 2

Final Result = 2 (decodings: "AAJF", "KJF")
```

---

## 6. Complete Java Implementations

```java
public class DecodeWays {

    // Approach 1: User's Space-Optimized O(n) Time, O(1) Space
    public static int numDecodingsSpaceOptimized(String s) {
        if (s == null || s.isEmpty()) return 0;
        int n = s.length();
        int prev1 = 1; // dp[0]
        int prev2 = 0; // dp[-1]

        for (int i = 1; i <= n; i++) {
            int singlePick = 0;
            int doublePick = 0;

            int currIndexVal = s.charAt(i - 1) - '0';
            if (currIndexVal >= 1 && currIndexVal <= 9) {
                singlePick = prev1;
            }

            if (i - 2 >= 0) {
                int doubleIndexVal = Integer.parseInt(s.substring(i - 2, i));
                if (doubleIndexVal >= 10 && doubleIndexVal <= 26) {
                    doublePick = prev2;
                }
            }

            int curr = singlePick + doublePick;
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    // Approach 2: Char-Math Micro-Optimized (Zero Heap Allocations)
    public static int numDecodingsCharMath(String s) {
        if (s == null || s.isEmpty() || s.charAt(0) == '0') return 0;
        int n = s.length();
        int prev2 = 1; // dp[0] = 1
        int prev1 = 1; // dp[1] = 1

        for (int i = 2; i <= n; i++) {
            char c1 = s.charAt(i - 2);
            char c2 = s.charAt(i - 1);
            int curr = 0;

            if (c2 != '0') {
                curr += prev1;
            }

            if (c1 == '1' || (c1 == '2' && c2 <= '6')) {
                curr += prev2;
            }

            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    // Approach 3: Bottom-Up Tabulation
    public static int numDecodingsTabulation(String s) {
        if (s == null || s.isEmpty()) return 0;
        int n = s.length();
        int[] dp = new int[n + 1];
        dp[0] = 1;

        for (int i = 1; i <= n; i++) {
            int singlePick = 0;
            int doublePick = 0;

            int currIndexVal = s.charAt(i - 1) - '0';
            if (currIndexVal >= 1 && currIndexVal <= 9) {
                singlePick = dp[i - 1];
            }

            if (i - 2 >= 0) {
                int doubleIndexVal = Integer.parseInt(s.substring(i - 2, i));
                if (doubleIndexVal >= 10 && doubleIndexVal <= 26) {
                    doublePick = dp[i - 2];
                }
            }

            dp[i] = singlePick + doublePick;
        }

        return dp[n];
    }
}
```

---

## 7. Complexity & Trade-Off Comparison

| Approach | Time Complexity | Space Complexity | Auxiliary Heap Allocs | Pros | Cons | When to Use |
|---|:---:|:---:|:---:|---|---|---|
| **Space-Optimized (User)** | `O(n)` | `O(1)` | `O(n)` (substrings) | Intuitive, clean, minimal state tracking | Substring allocations in inner loop | Standard interview response |
| **Char-Math Optimized** | `O(n)` | `O(1)` | `0` (Zero Allocations) | Fastest runtime, zero GC pressure | Extra boolean check logic | **Globally Optimal for Production & Bar-Raiser Interviews** |
| **Bottom-Up Tabulation** | `O(n)` | `O(n)` | `O(n)` | Full historical table available for inspection | Uses `O(n)` extra array | Great stepping stone during explanation |
| **Top-Down Memoization** | `O(n)` | `O(n)` | `O(n)` | Direct translation from recursive decision tree | Call stack overhead (`O(n)`) | If starting from recursion in interview |
| **Pure Recursion** | `O(2^n)` | `O(n)` | `O(2^n)` | Conceptual simplicity | Exponential TLE | Initial mental exploration only |

---

## 8. Interview Follow-Ups & Extensions

### Follow-Up 1: LeetCode 639 - Decode Ways II (Wildcard `'*'`)
**Question:** What if the string can also contain `'*'`, where `'*'` represents any digit from `'1'` to `'9'`?
**Solution Strategy:**
The same 1D DP structure applies, but transition multipliers are expanded:
- As single digit: `'*'` can be any digit from 1 to 9, so it contributes `9 * dp[i - 1]`.
- As two digits:
  - `"1*"` can form `11` through `19` -> `9 * dp[i - 2]`.
  - `"2*"` can form `21` through `26` -> `6 * dp[i - 2]`.
  - `"*1"` to `"*6"`: `'*'` can be `1` or `2` -> `2 * dp[i - 2]`.
  - `"*7"` to `"*9"`: `'*'` can only be `1` -> `1 * dp[i - 2]`.
  - `"**"`: can form `11..19` (9) and `21..26` (6) -> `15 * dp[i - 2]`.
All additions are modulo `10^9 + 7`.

### Follow-Up 2: Reconstruct All Decoded Strings
**Question:** Instead of just counting the total ways, return all possible decoded string representations.
**Solution Strategy:**
Use **Backtracking with Memoization** or reconstruct from the DP table:
```java
public static void backtrack(String s, int index, StringBuilder current, List<String> result) {
    if (index == s.length()) {
        result.add(current.toString());
        return;
    }
    if (s.charAt(index) == '0') return;

    // Option 1: 1 digit
    int len = current.length();
    int digit1 = s.charAt(index) - '0';
    current.append((char) ('A' + digit1 - 1));
    backtrack(s, index + 1, current, result);
    current.setLength(len);

    // Option 2: 2 digits
    if (index + 1 < s.length()) {
        int digit2 = (s.charAt(index) - '0') * 10 + (s.charAt(index + 1) - '0');
        if (digit2 >= 10 && digit2 <= 26) {
            current.append((char) ('A' + digit2 - 1));
            backtrack(s, index + 2, current, result);
            current.setLength(len);
        }
    }
}
```

### Follow-Up 3: Streaming Input (Infinite Digit Stream)
**Question:** What if digits arrive one by one in a continuous real-time stream?
**Solution Strategy:**
Because our space-optimized solution only requires `prev1` and `prev2` along with the previous character `c1`, we can maintain an **online streaming decoder state** with `O(1)` memory. Each arriving character updates `(prev2, prev1, prevChar)` in `O(1)` time!
