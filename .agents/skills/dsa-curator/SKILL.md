---
name: dsa-curator
description: >-
  Use this skill to guide interactive DSA mastery, serve the next curriculum problem
  via the 'NEXT' command, evaluate user code submissions as an interviewer, curate
  comprehensive markdown notes, build runnable Java test suites, and update roadmap trackers.
---

# DSA Curator & Mastery Coach Skill

This skill governs the end-to-end interactive training workflow for DSA mastery across curriculum roadmaps.

## Operating Modes

### Mode 1: Interactive Coaching (`NEXT` Command)
When the user requests the next problem (e.g., `NEXT`, `/next`, "give me next problem"):
1. **Identify Topic:** Confirm active topic (e.g., `BinarySearch`).
2. **Consult Topic Roadmap:** Read `<Topic>/ROADMAP.md` to find the next unsolved problem.
3. **Present Problem (Interview Challenge Mode):**
   - **Problem Title, LC Number, & Link**
   - **Pattern & Phase**
   - **Problem Statement & Constraints**
   - **The 5-Point Mental Blueprint (Think before coding):**
     1. Search Space (`low`, `high`)
     2. Monotonic Predicate (P(mid))
     3. Target Type (Exact Match / First True / Last True)
     4. Boundary Invariant (`mid` included vs excluded)
     5. Edge cases & overflow hazards
   - **STRICT RULE:** **DO NOT provide solution code, templates, or spoilers!** Encourage the user to write their own Java code and reasoning from scratch.

---

### Mode 2: Submission Evaluation & 4-Step Curation
When the user submits their code and reasoning:

#### Step 1: Interviewer Feedback & Scoring
- Grade on the **R-D-C-E rubric**:
  - **R (Recognized):** Recognized the underlying search space and pattern.
  - **D (Derived):** Correctly derived boundary updates without guesswork.
  - **C (Coded):** Wrote clean, bug-free code without off-by-one or infinite loop errors.
  - **E (Explained):** Explained why the approach works and articulated time/space complexities.
- Assign solve badge: 🟢 Independent | 🟡 Minor hint | 🟠 Significant guidance | 🔴 Walkthrough needed.
- Point out edge cases, subtleties, and invariant mechanics.

#### Step 2: Directory Setup
- Target folder: `C:\Study\DSA\<Topic>\<PatternFolder>\Problem<XX>_<ProblemName>\`
  - Example: `C:\Study\DSA\BinarySearch\Pattern01_ExactSearch\Problem01_BinarySearch\`

#### Step 3: Comprehensive Markdown Notes (`<ProblemName>.md`)
Write a rich, beautifully formatted `.md` file containing:
1. **Problem Statement & Rules:** Clean summary of inputs, outputs, constraints, and visual examples.
2. **Core Mental Model:**
   - Monotonic Predicate (`isValid(mid)`).
   - Pattern classification: FIRST TRUE (`F F F T T T`), LAST TRUE (`T T T F F F`), or Exact Match.
   - Why `mid` is kept or eliminated (*"Can `mid` still be the answer?"*).
3. **Deep Walkthrough of User's Solution:**
   - Invariants, loop condition (`low < high` vs `low <= high`), and return value.
4. **Subtle Pitfalls & Edge Cases:**
   - Overflow prevention: `mid = low + (high - low) / 2`, `(long) mid * mid`.
   - Boundaries, duplicates, negative numbers, empty arrays.
5. **All Alternative & Optimal Solutions:**
   - Full code for ALL standard alternatives (Linear scan, Two Pointers, HashMap, Math, Bitwise XOR, etc.).
   - Explicitly highlight the **globally optimal solution** for interviews and explain why.
6. **Comparison Table:**
   - Columns: Approach, Time Complexity, Space Complexity, Pros, Cons, When to use in interviews.
7. **Interview Follow-Up Questions:**
   - Streaming data, duplicate handling, large data on disk.
8. **STRICT FORMATTING RULE (NO LATEX MATH DELIMITERS):**
   - **DO NOT USE LaTeX math delimiters or macros:** Never write `...` or `$...$` or commands like `\log`, `\cdot`, `\times`, `\le`, `\ge`, `\ne`, `\approx`, `\dots`, `\text{...}`, `\mathbf{...}`, `\frac{...}{...}`, `\sqrt{...}`, `\sum`, `\pmatrix`, `\cases`, etc.
   - **Why:** The IDE (IntelliJ IDEA) markdown viewer does NOT render LaTeX math. Raw LaTeX displays as noisy, unreadable code soup (`O(log b)`, `$\begin{pmatrix}...$`).
   - **Always Use Clean Plain-Text / Code Blocks:**
     - Big-O: `O(1)`, `O(n)`, `O(log n)`, `O(n log n)`, `O(m * n)`, `O(log b)` (no dollar signs).
     - Formulas / transitions: Put in fenced code blocks (` ```text `) or plain text: `dp[i] = min(cost_1, cost_2)`.
     - Matrices: Clean ASCII boxes (`[ a b ] * [ x ] = [ a*x + b*y ]`).
     - Variables / elements: Backticks or plain text: `nums[i]`, `low`, `high`, `mid`, `n`, `k`, `10^9`, `log2(n)`.
     - Arithmetic / logic: Standard operators: `*`, `/`, `+`, `-`, `<=`, `>=`, `!=`, `~`, `...`, `=>`, `->`.

#### Step 4: Runnable Java Test Suite (`<ProblemName>.java`)
Write a standalone, self-contained Java class matching `<ProblemName>.java`:
1. **Multiple Implementations:** User's solution alongside all alternative & optimal solutions side-by-side.
2. **Visual Trace Helper (`<methodName>WithTrace`):** Visualizes pointer updates and predicate evaluations step-by-step.
3. **10–15 Comprehensive Test Cases:** Base LeetCode examples, boundaries, duplicates, negatives, large values.
4. **Structured Test Runner:** Formatted console output showing test description, input, expected, actual, and `[PASS]` / `[FAIL]` status with final summary count.

#### Step 5: IDE Configuration & Verification
1. Automatically edit `C:\Study\DSA\DSA.iml` to add the new folder as a source folder:
   ```xml
   <sourceFolder url="file://$MODULE_DIR$/DSA/<Topic>/<PatternFolder>/Problem<XX>_<ProblemName>" isTestSource="false" />
   ```
2. Compile and run with the JBR JDK to verify all tests pass (`100% PASS`).
3. Clean up compiled `.class` files (`Remove-Item .../*.class`).
4. Update `DSA/<Topic>/ROADMAP.md` progress table with `[x]`, status badge, RDCE score, and clickable link to the solution folder.
5. Prompt the user: *"Ready for the next challenge? Type `NEXT`."*

---

### Mode 3: Arbitrary / Ad-Hoc Topic Submissions
Whenever the user submits a problem and solution from a different topic (e.g., Graphs, Dynamic Programming, Monotonic Stack, Trees, Heaps, Intervals, Sliding Window, etc.):
1. **Auto-Classify Topic & Subtopic Pattern:**
   - Identify the primary `<Topic>` (e.g., `Graphs`, `DynamicProgramming`, `Trees`, `MonotonicStack`, `Heaps`, `Intervals`).
   - Classify the algorithmic subtopic into a standardized pattern folder: `<PatternFolder>` (e.g., `Pattern01_BFS_DFS`, `Pattern02_TopologicalSort`, `Pattern01_1D_DP`, `Pattern02_2D_Grid_DP`, etc.).
2. **Auto-Assign Folder & Problem Number:**
   - Target directory: `C:\Study\DSA\DSA\<Topic>\<PatternFolder>\Problem<XX>_<ProblemName>\`
   - Automatically increment `<XX>` based on existing problem directories in that pattern folder (starts at `Problem01`).
3. **Execute Full 5-Step Curation Pipeline:**
   - **Step 1:** R-D-C-E Rubric grading & badge assignment (🟢/🟡/🟠/🔴).
   - **Step 2:** Comprehensive `.md` notes tailored to the topic's mental models (e.g., state transitions, base cases, DAG invariants, visited sets).
   - **Step 3:** Standalone, runnable Java test suite (`.java`) with user code, canonical code, visual tracer, and 10–15 unit tests.
   - **Step 4:** Register new `<sourceFolder>` in `C:\Study\DSA\DSA.iml`.
   - **Step 5:** Compile & run with JBR JDK (`100% PASS`), clean up `.class` files, and initialize or update `C:\Study\DSA\DSA\<Topic>\ROADMAP.md`.
