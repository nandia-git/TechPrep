# Problem 01: Ninja's Training (Coding Ninjas / AtCoder Vacation / LeetCode 256)

---

## 1. Problem Statement & Rules

A Ninja is planning an N days-long training schedule. Each day, the Ninja can perform **any one of three activities**:
- **Activity 0:** Running
- **Activity 1:** Fighting Practice
- **Activity 2:** Learning New Moves

Each activity on day i gives the Ninja some merit points, represented as an N * 3 two-dimensional array `points[N][3]`.

### The Core Rule / Constraint
> [!CAUTION]
> **No Consecutive Repetition:**  
> The Ninja **cannot perform the same activity on two consecutive days**.  
> If the Ninja performed Activity 0 on day i - 1, they are strictly forbidden from performing Activity 0 on day i.

Given the matrix `points`, return the **maximum merit points** the Ninja can earn after N days.

---

### Constraints
- 1 <= N <= 10^5
- 1 <= points[i][j] <= 100

---

### Visual Example & State Transition Diagram

Consider `points = [[10, 40, 70], [20, 50, 80], [30, 60, 90]]`:

```
Day 0:     [ Act 0: 10 ]        [ Act 1: 40 ]        [ Act 2: 70 ]
               \      /            \      /            \      /
                \    /              \    /              \    /
                 \  /                \  /                \  /
Day 1:     [ Act 0: 20 ]        [ Act 1: 50 ]        [ Act 2: 80 ]
               \      /            \      /            \      /
                \    /              \    /              \    /
                 \  /                \  /                \  /
Day 2:     [ Act 0: 30 ]        [ Act 1: 60 ]        [ Act 2: 90 ]

Optimal Schedule:
  Day 0: Activity 2 (Learning Moves)       -> 70 pts
  Day 1: Activity 1 (Fighting Practice)     -> 50 pts
  Day 2: Activity 2 (Learning Moves)       -> 90 pts
Total Accumulated Merit Points = 70 + 50 + 90 = 210 pts.
```

---

## 2. Core Mental Model & Algorithmic Insights

### 1. Why 1D DP Fails & Why State Tuple (day, activity) is Mandatory
In [House Robber](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem05_HouseRobber/HouseRobber.md), knowing dp[i] (max loot up to house i) was sufficient because the decision was binary: pick or skip.

In Ninja's Training, knowing only "the maximum points earned up to day i" is **lossy**:
- If our best plan on day i - 1 finished with Activity 1, then on day i we **cannot** pick Activity 1.
- What if the second-best plan on day i - 1 finished with Activity 0, and Day i's Activity 1 offers an enormous reward?
- Knowing only the single scalar maximum makes it impossible to check compatibility!

Therefore, the state must preserve the choice made:
```text
State: dp[i][a] = Maximum points earned through days 0 ... i ending with Activity a on day i
```

---

### 2. The Recurrence Relation

For any day i >= 1 and any activity a in {0, 1, 2}:
```text
dp[i][a] = points[i][a] + max_(b != a) ( dp[i - 1][b] )
```

Expanding for each individual activity:
```text
dp[i][0] = points[i][0] + max(dp[i - 1][1], dp[i - 1][2])
```
```text
dp[i][1] = points[i][1] + max(dp[i - 1][0], dp[i - 1][2])
```
```text
dp[i][2] = points[i][2] + max(dp[i - 1][0], dp[i - 1][1])
```

---

### 3. Base Cases & Final Answer

- **Base Cases (day = 0):**
  On the first day, there is no previous day to restrict the choice:
  ```text
  dp[0][0] = points[0][0], dp[0][1] = points[0][1], dp[0][2] = points[0][2]
  ```

- **Final Answer:**
  After N days, the optimal sequence could end on any of the 3 activities:
  ```text
  Max Points = max(dp[N - 1][0], dp[N - 1][1], dp[N - 1][2])
  ```

---

## 3. Deep Walkthrough of User's Solution & 4-Tier Evolution

The user implemented the **complete gold-standard DP mastery progression**:

```
                       Stage 1: Pure Recursion (O(3^N) Time)
                                        │
                                        ▼
                      Stage 2: Top-Down Memoization (O(N) Time, O(N) Space)
                                        │
                                        ▼
                      Stage 3: Bottom-Up Tabulation (O(N) Time, O(N) Space)
                                        │
                                        ▼
             Stage 4: Space-Optimized Rolling Variables (O(N) Time, O(1) Space)
```

### Analysis of User's Stage 4 (Space-Optimized)

```java
public static int ninjaTraining(int n, int points[][]) {
    int prevDayActivity1 = points[0][0];
    int prevDayActivity2 = points[0][1];
    int prevDayActivity3 = points[0][2];

    for (int i = 1; i < points.length; i++) {
        int currDayActivity1 = points[i][0] + Math.max(prevDayActivity2, prevDayActivity3);
        int currDayActivity2 = points[i][1] + Math.max(prevDayActivity1, prevDayActivity3);
        int currDayActivity3 = points[i][2] + Math.max(prevDayActivity1, prevDayActivity2);

        prevDayActivity1 = currDayActivity1;
        prevDayActivity2 = currDayActivity2;
        prevDayActivity3 = currDayActivity3;
    }
    return Math.max(prevDayActivity1, Math.max(prevDayActivity2, prevDayActivity3));
}
```

### Architectural Insights & Correctness:
1. **Space Reduction:** Notice that to compute day i, we strictly require only day i - 1. The entire history prior to day i - 1 has already been optimally condensed.
2. **Rolling Variables:** Maintaining 3 integer variables (`prevDayActivity1`, `prevDayActivity2`, `prevDayActivity3`) completely eliminates the N * 3 matrix allocation, bringing auxiliary memory from O(N) down to **O(1) constant space**.

---

## 4. Visual Step-by-Step Decision Trace

Tracing `points = [[10, 40, 70], [20, 50, 80], [30, 60, 90]]`:

```
========================================================================================
Day | Activity | Points | Previous Alternatives (Exclude same act) | Choice | dp[day][act]
========================================================================================
0   | Act 0    |   10   | Base case                                | -      | dp[0][0] = 10
    | Act 1    |   40   | Base case                                | -      | dp[0][1] = 40
    | Act 2    |   70   | Base case                                | -      | dp[0][2] = 70
----------------------------------------------------------------------------------------
1   | Act 0    |   20   | max(dp[0][1]=40, dp[0][2]=70) = 70       | From 2 | dp[1][0] = 90
    | Act 1    |   50   | max(dp[0][0]=10, dp[0][2]=70) = 70       | From 2 | dp[1][1] = 120
    | Act 2    |   80   | max(dp[0][0]=10, dp[0][1]=40) = 40       | From 1 | dp[1][2] = 120
----------------------------------------------------------------------------------------
2   | Act 0    |   30   | max(dp[1][1]=120, dp[1][2]=120) = 120    | From 1 | dp[2][0] = 150
    | Act 1    |   60   | max(dp[1][0]=90,  dp[1][2]=120) = 120    | From 2 | dp[2][1] = 180
    | Act 2    |   90   | max(dp[1][0]=90,  dp[1][1]=120) = 120    | From 1 | dp[2][2] = 210
========================================================================================
Final Max: max(dp[2][0]=150, dp[2][1]=180, dp[2][2]=210) = 210
```

---

## 5. Critical Traps & Edge Cases

> [!WARNING]
> **Trap 1: The Greedy Trap**  
> Picking the highest activity each day greedily fails:  
> `points = [[10, 100, 10], [90, 80, 90]]`  
> - Greedy picks Day 0 Act 1 (100).  
> - Day 1 is now forbidden from Act 1, so it must pick Act 0 or 2 (90). Total = 100 + 90 = 190.  
> - If instead Day 1 had values `[10, 200, 10]`: greedy Day 0 Act 1 locks out the 200, scoring 100 + 10 = 110, whereas skipping Day 0 gives 10 + 200 = 210!

> [!WARNING]
> **Trap 2: Dominant Single Activity**  
> `points = [[100, 1, 1], [100, 1, 1], [100, 1, 1]]`  
> Even though Activity 0 is worth 100 every single day, the ninja cannot pick it consecutively.  
> The optimal strategy is alternating: Act 0 -> Act 1 -> Act 0 => 100 + 1 + 100 = 201.

---

## 6. Generalization to K Activities (LeetCode 256 / 265 Paint House)

What if the Ninja can perform **K different activities** instead of just 3?

```java
public static int ninjaTrainingKActivities(int n, int[][] points) {
    int k = points[0].length;
    int[] prev = points[0].clone();

    for (int day = 1; day < n; day++) {
        int[] curr = new int[k];
        for (int act = 0; act < k; act++) {
            int maxOther = 0;
            for (int prevAct = 0; prevAct < k; prevAct++) {
                if (prevAct != act) {
                    maxOther = Math.max(maxOther, prev[prevAct]);
                }
            }
            curr[act] = points[day][act] + maxOther;
        }
        prev = curr;
    }

    int maxPoints = 0;
    for (int val : prev) maxPoints = Math.max(maxPoints, val);
    return maxPoints;
}
```

> [!TIP]
> **Optimizing from O(N * K^2) to O(N * K) (Paint House II):**  
> Notice that the inner loop seeks max_(b != a) prev[b].  
> We don't need to loop over all K elements every time! We can precompute the **largest** and **second largest** values in `prev`:
> - If a is the index of the largest value, its best alternative is the **second largest**.
> - For all other indices, their best alternative is the **largest**!
> This drops the time complexity from O(N * K^2) down to **strictly O(N * K)**.

---

## 7. Day-by-Day Schedule Reconstruction

In an interview, the interviewer may ask: *"Don't just return the maximum score — print the actual schedule of activities the Ninja should follow."*

```java
public static TrainingPlanResult ninjaTrainingWithReconstruction(int n, int[][] points) {
    int[][] dp = new int[n][3];
    dp[0] = points[0].clone();

    for (int i = 1; i < n; i++) {
        dp[i][0] = points[i][0] + Math.max(dp[i - 1][1], dp[i - 1][2]);
        dp[i][1] = points[i][1] + Math.max(dp[i - 1][0], dp[i - 1][2]);
        dp[i][2] = points[i][2] + Math.max(dp[i - 1][0], dp[i - 1][1]);
    }

    // Find best final day activity
    int bestAct = 0;
    if (dp[n - 1][1] > dp[n - 1][bestAct]) bestAct = 1;
    if (dp[n - 1][2] > dp[n - 1][bestAct]) bestAct = 2;

    List<ScheduledDay> schedule = new ArrayList<>();
    int currAct = bestAct;

    for (int day = n - 1; day >= 0; day--) {
        schedule.add(new ScheduledDay(day, currAct, ACTIVITY_NAMES[currAct], points[day][currAct]));
        if (day > 0) {
            int neededPrev = dp[day][currAct] - points[day][currAct];
            for (int prevAct = 0; prevAct < 3; prevAct++) {
                if (prevAct != currAct && dp[day - 1][prevAct] == neededPrev) {
                    currAct = prevAct;
                    break;
                }
            }
        }
    }

    Collections.reverse(schedule);
    return new TrainingPlanResult(dp[n - 1][bestAct], schedule);
}
```

---

## 8. Comprehensive Complexity & Trade-off Comparison

| Approach | Time Complexity | Space Complexity | Auxiliary State | Pros | Cons | Interview Recommendation |
|---|---|---|---|---|---|---|
| **1. Recursion** | O(3^N) | O(N) stack | Call stack | Directly expresses state DAG. | Exponential TLE; duplicates. | Whiteboard intuition only. |
| **2. Memoization** | O(N * 3) | O(N * 4) table + O(N) stack | 2D Array | Caches subproblems; easy to translate from recursion. | Stack overhead; auxiliary memory. | Great bridge. |
| **3. Tabulation** | O(N * 3) | O(N * 3) table | 2D Array | Iterative; straightforward path reconstruction. | Uses O(N) array memory. | Very clean and standard. |
| **4. Space-Optimized** | O(N * 3) | O(1) (3 variables) | 3 ints | **Globally optimal space**; minimal allocations. | Cannot reconstruct path without recomputing. | 🏆 **Gold Standard for Interviews.** |
| **5. Generalized K choices** | O(N * K) | O(K) (1 array) | Size K array | Scales to any number of actions (LeetCode 256/265). | Requires tracking top 2 when K is large. | Excellent follow-up defense. |

---

## 9. High-Yield Interview Follow-Up Questions

### Follow-Up 1: What if the Training Days Form a Circular Schedule?
- **Twist:** Day N - 1 is also adjacent to Day 0 (the last day cannot have the same activity as the first day).
- **Solution:** Apply the [House Robber II](file:///c:/Study/DSA/DynamicProgramming/Pattern01_1D_DP/Problem06_HouseRobberII/HouseRobberII.md) reduction!
  Fix the activity on Day 0 to each of the 3 choices in turn:
  - Fix Day 0 = Act 0: Run DP from Day 1 ... N - 1, and on Day N - 1 only consider final activities in {1, 2}.
  - Fix Day 0 = Act 1: Run DP, on Day N - 1 only consider {0, 2}.
  - Fix Day 0 = Act 2: Run DP, on Day N - 1 only consider {0, 1}.
  Return the maximum across all 3 fixed runs in 3 * O(N) = O(N) time and O(1) space!

### Follow-Up 2: What if the Ninja Cannot Repeat an Activity Within the Last M Days?
- The state tuple expands to the last M - 1 activities chosen: (day, act_(day-1), act_(day-2), ..., act_(day-M+1)).
- State space becomes N * 3^(M-1). For small M (e.g. M <= 3), this is solvable via bitmask / tuple DP.

---

## 10. Runnable Verification Test Suite
The full executable Java class with all implementations, schedule reconstruction, step-by-step visual tracer, and 11 unit tests is available at:
👉 [`NinjasTraining.java`](file:///c:/Study/DSA/DynamicProgramming/Pattern02_2D_Grid_DP/Problem01_NinjasTraining/NinjasTraining.java)
