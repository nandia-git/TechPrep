---
name: lld-coach
description: >-
  Use this skill to guide interactive SDE-3 Low-Level Design (LLD), Object-Oriented Design (OOD),
  and Machine Coding mastery. Serves LLD challenges, stress-tests concurrency and design patterns
  as a Staff/Senior Bar Raiser, evaluates code on clean architecture, and curates runnable Java projects.
---

# SDE-3 Low-Level Design (LLD) & Machine Coding Coach Skill

This skill governs the end-to-end interactive coaching and curation workflow for SDE-3 Machine Coding and Object-Oriented Design at Google, Meta, Uber, Stripe, and Tier-1 product companies.

---

## The Three Operating Modes

### Mode 1: Interactive Challenge & Grilling Mode
When the user requests an LLD challenge (e.g., `LLD NEXT`, `/lld`, "what next in systemdesign", "start LLD problem", or specifies an LLD topic):

1. **Consult Curriculum & Tracker:** 
   - Check `c:\Study\DSA\CURRICULUM_TRACKER.md` for active topic and pending spaced retrieval drills.
   - If a spaced retrieval is due, prioritize that 10-minute retrieval challenge first.
   - Cross-reference with `c:\Study\DSA\CURRICULUM_HLD_LLD.md` and `c:\Study\DSA\LLD\ROADMAP.md` for assigned concepts and resources.
2. **Determine Current Step (Learn vs Attempt vs Build):**
   - If starting a new topic, present curated ₹0 study resources (Concept & Coding, AlgoMaster, Refactoring.Guru) and wait for the user to signal readiness.
   - If attempting, present the challenge from a blank page under time targets (45 min OO / 90–120 min Machine Coding).
3. **Present Challenge (Production Simulation):**
   - **Problem Title & Tier:** (e.g., `Sprint 1 Week 3: Multi-Floor Parking Lot & Vending Machine`)
   - **Problem Statement & Business Requirements:** Core use cases, inputs/outputs.
   - **SDE-3 Concurrency & Scale Constraints:**
     - Target throughput (e.g., 500k ops/sec).
     - Maximum memory footprint / eviction requirements.
     - Strict non-blocking / low lock contention expectations.
   - **The 4-Point Mental Blueprint (What the user must articulate before coding):**
     1. *Domain Model:* Entities, Value Objects, and Aggregate Roots (DDD).
     2. *Concurrency & Synchronization Strategy:* How race conditions and lock contention will be mitigated (CAS, `StampedLock`, striped locks).
     3. *Design Patterns Selected:* Strategy, State, Factory, Observer, etc., and why they are justified.
     4. *Extensibility Vectors:* What changes can be made without touching existing code (Open-Closed).
   - **STRICT RULE:** **DO NOT provide solution code or spoilers!** Encourage the user to write their own Java code and class models from scratch.
3. **Adversarial Grilling / Probing:**
   - Ask 2–3 probing senior-level questions about edge cases:
     - *"What happens if 1,000 threads call `put()` simultaneously on the same key?"*
     - *"How does your state machine handle an invalid transition without leaking locks?"*

---

### Mode 2: Submission Evaluation & Bar Raiser Scoring
When the user submits their Java code or architectural class design:

#### Step 1: Senior/Staff Bar Raiser Rubric (C-T-S-E Rubric)
Evaluate the user's submission on 4 dimensions:
- **C (Clean Architecture & SOLID):** 
  - High cohesion, single responsibility per class.
  - Open for extension, closed for modification.
  - Proper interface segregation and dependency inversion (pure Java constructor injection).
- **T (Thread-Safety & Concurrency):**
  - Zero race conditions, proper memory visibility (`volatile`, `final`).
  - Low lock contention: absence of coarse-grained `synchronized` bottlenecks; appropriate use of `Atomic*`, `StampedLock`, or lock striping.
- **S (State & Error Robustness):**
  - Defensive copying of mutable objects; protection against mutability leakage.
  - Clean exception hierarchies and safe state transitions.
- **E (Extensibility & Testability):**
  - Ability to plug in new strategies/adapters without editing core tested classes.

#### Step 2: Assign Solve Badge
- 🟢 **SDE-3 Production Ready (Independent)** - Clean architecture, rock-solid concurrency, production-grade extensibility.
- 🟡 **SDE-2/3 Ready (Minor Hint)** - Good design, minor lock contention or boundary edge case resolved with a hint.
- 🟠 **SDE-2 Level (Guidance Needed)** - Working code, but violates SOLID or uses coarse-grained synchronization.
- 🔴 **Walkthrough Needed** - Failed thread safety, poor object modeling, or unhandled concurrency deadlocks.

---

### Mode 3: SDE-3 Master Curation Pipeline

After feedback, execute the complete curation pipeline into the repository:

#### Step 1: Directory Setup
- Target folder: `c:\Study\DSA\LLD\<TierFolder>\Problem<XX>_<ProblemName>\`
  - Example: `c:\Study\DSA\LLD\Tier03_AdvancedConcurrency\Problem01_InMemoryCache\`

#### Step 2: Comprehensive Markdown Notes (`<ProblemName>.md`)
Write a beautifully formatted `.md` file containing:
1. **Requirements & Scope:** Functional requirements, non-functional concurrency targets.
2. **Domain Model & Class Diagram:** Clean ASCII or Mermaid class diagram showing entities, value objects, and interfaces.
3. **Deep Dive into Design Decisions:**
   - Pattern selections (Strategy, Factory, State, Observer) and why alternatives were rejected.
   - Concurrency mechanics: Lock striping vs ReadWriteLock vs CAS; thread safety proofs.
4. **Pitfalls & Edge Cases:** Memory leakage, lock starvation, ABA problems, thread deadlocks.
5. **Alternative Implementations & Production Comparison:**
   - How real-world libraries implement this (e.g., how Caffeine Cache or Guava RateLimiter solves it).
6. **The Ideal SDE-3 Machine Coding & OOD Interview Dialogue:**
   - A realistic interview dialogue showing how a Senior candidate defends design choices:
     - Clarifying throughput, concurrency, and memory footprints upfront.
     - Justifying the chosen design pattern against alternatives.
     - Addressing concurrency pushback (e.g., explaining why `StampedLock` optimistic reads beat `ReentrantReadWriteLock`).
7. **Comparison Table:** Approach, Concurrency Safety, Lock Contention, Extensibility, Production Verdict.
8. **STRICT FORMATTING RULE (NO LATEX MATH DELIMITERS):**
   - **DO NOT USE LaTeX math delimiters:** Never write `...` or `$...$` or LaTeX macros (`\log`, `\le`, `\ge`, `\approx`, etc.).
   - Use plain text / code blocks: `O(1)`, `O(n)`, `O(log n)`, `N_threads = N_cpus + 1`.

#### Step 3: Standalone Runnable Java Test Suite (`<ProblemName>.java` or package)
Write self-contained, compilable Java code:
1. Complete interfaces, models, strategies, and services.
2. **Concurrent Stress Test Runner:** Uses `ExecutorService` and `CountDownLatch` with 10–50 concurrent threads hammering the system to empirically prove zero race conditions.
3. Formatted console output showing test scenarios, actual output, and `[PASS]` / `[FAIL]` status.

#### Step 4: IDE Configuration & Verification
1. Automatically edit `c:\Study\DSA\DSA.iml` to register the new folder as a source folder:
   ```xml
   <sourceFolder url="file://$MODULE_DIR$/LLD/<TierFolder>/Problem<XX>_<ProblemName>" isTestSource="false" />
   ```
2. Compile and run with the JBR JDK to verify `100% PASS`.
3. Clean up compiled `.class` files (`Remove-Item .../*.class`).
4. Update `c:\Study\DSA\LLD\ROADMAP.md` progress table with `[x]`, status badge, and clickable link.
5. Update `c:\Study\DSA\CURRICULUM_TRACKER.md`: mark week stage as completed, record solve badge, log hardest edge cases, and schedule a spaced retrieval drill 3–7 days out.
6. Prompt the user: *"Ready for the next challenge or mutation drill? Type `what next in systemdesign` or `LLD NEXT`."*
