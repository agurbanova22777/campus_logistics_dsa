# CLEDE - Campus Logistics & Emergency Dispatch Engine

CSCI 2304 - Group 2

| Team member | Student ID | Responsibility |
|---|---|---|
| Aydan Gurbanova | 22777 | Console, undo/redo, routine FIFO, audit log, integration and testing |
| Ikram Hasanli | 15235 | Student/package BST and AVL, vehicle linked list, building index |
| Nargiz Aliyeva | 15748 | Emergency heap, interval scheduling, knapsack, graph/Dijkstra and demo |

## Run on Windows

Install a JDK (Java 11 or newer). The project was verified with Java 17.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\test.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1
Get-Content demo.txt | java -cp out clede.Main --echo
powershell -NoProfile -ExecutionPolicy Bypass -File .\make_submission.ps1 -Group 2
```

The execution-policy option applies only to that PowerShell process. It does not change the machine's policy.
If PowerShell is not on PATH, launch Windows PowerShell from the Start menu and run the scripts there.

## Run on Linux, macOS or Git Bash

```sh
sh test.sh
sh run.sh
java -cp out clede.Main --echo < demo.txt
sh make_submission.sh 2
```

Both test runners rebuild and run all three suites. The application uses only the JDK.

## Commands

Type `help` for the full syntax. IDs are integers; names can contain spaces.

| Action | Example |
|---|---|
| Student records | `student add 101 Aysel`, `student find 101`, `student remove 101` |
| Package records | `package add 1 4 4 7`, `package find 1`, `package remove 1` |
| Vehicle roster | `vehicle add 1 VAN Campus Van`, `vehicle list`, `vehicle remove 1` |
| Vehicle setup | `vehicle capacity 1 5 5`, `vehicle location 1 10` |
| Finish a job | `vehicle status 1 AVAILABLE` |
| Buildings | `building add 10 0 0 Depot`, `building at 0 0`, `building near 1 1` |
| Building ranges | `building range 10 30`, `building area 0 0 50 50` |
| Routine parcel | `request 1`, then `process` |
| Maintenance/patrol | `service 20 Inspect fire doors`, then `process` |
| Emergencies | `emergency 8 FIRE 5 30 30`, then `dispatch` |
| Scheduling | `window 1 11 480 540`, then `schedule 1` |
| Batch loading | `load 1 1 2 3` |
| Roads | `road set 10 20 4`, `road block 10 20`, `road open 10 20` |
| Route query | `route 10 30` |
| Override destination | `route vehicle 1 30` |
| Refresh active route | `reroute 1` |
| Administrative controls | `undo`, `redo`, `history`, `log`, `log reverse` |

Emergency syntax is `emergency <id> <type> <urgency 1-5> <distance 0-999> [buildingId]`.
The optional building enables Dijkstra routing. Without it, the basic priority-dispatch demonstration still works.

## Design and assumptions

- All containers are custom. There are no Java Collections, built-in sorting calls, streams or external Java dependencies.
- Object arrays hold records and primitive arrays hold graph/DP values. Linked nodes implement queues, rosters and trees.
- The simulation is command-driven and in-memory. Restarting clears records. It does not simulate a continuous clock or physically moving vehicles.
- Packages have positive integer kilograms/litres and priorities 1..10. Vans default to 100 kg / 100 L; configurable limits are 1..200.
- A student profile and a package are independent indexed records. Ownership/delivery addresses are outside this exercise.
- Normal parcel and service requests share one FIFO queue. Parcels use vans; campus security staff handle maintenance coordination and patrols.
- Waiting emergencies prevent new routine dispatches and batch loads. Dispatch first tries available emergency vehicles, then available security, then interrupts a security service job. Interrupted jobs return to the FIFO front. Existing medical emergencies are never interrupted.
- Emergency score is urgency * 1000 - entered distance. Smaller IDs break equal-score ties, not arrival time. The entered estimate is fixed for that call; road travel times independently determine routes and the closest eligible responder within each preference class.
- Dijkstra uses positive integer road travel times, undirected roads, long total distances, and at most 100 distinct road endpoint IDs per session. A closed road retains its weight for reopening.
- Road edits are undoable. Active routes refresh on demand with `reroute`; a road-change message reminds the operator. An unreachable reroute clears the path but retains its destination. Completion verifies current reachability.
- Setting a vehicle AVAILABLE completes its active job, marks its parcels DELIVERED and moves it to its route destination when one is set. This is a simulated completion, not a live GPS update.
- One fixed driver belongs to each vehicle. Scheduling selects the maximum number of compatible candidate windows for that vehicle/driver, within one day (0..1440 minutes). Touching endpoints are allowed. It is an offline plan; dispatch is not clock-gated.
- Knapsack uses at most 100 explicitly listed PENDING packages. It optimizes both capacity dimensions. Queued packages stay in FIFO and cannot also be batch-loaded.
- Every state-changing console action uses a command with undo. Queries do not change history. A successful new action clears redo; errors preserve history. The audit log only appends.
- Buildings in use by roads, vehicle locations/destinations or waiting emergencies cannot be removed.

## Code map

- [src/clede/ds](src/clede/ds): stack, FIFO, emergency heap and append-only audit list
- [src/clede/tree](src/clede/tree): BST, AVL and building AVL/KD index
- [src/clede/list](src/clede/list): vehicle doubly linked list
- [src/clede/algorithm](src/clede/algorithm): scheduling, knapsack and Dijkstra
- [src/clede/cmd](src/clede/cmd): undoable operations
- [src/clede/ui/Console.java](src/clede/ui/Console.java): command parsing
- [test/clede/test](test/clede/test): core, tree/list and algorithm test suites

## Complexity

| Operation | Time | Notes |
|---|---|---|
| Stack push/pop | Amortized O(1) / O(1) | Push may resize its array |
| Routine enqueue/dequeue | O(1) | Head and tail pointers |
| Audit append | O(1) | Immutable entries, doubly linked nodes |
| AVL insert/find/remove | O(log n) | Student, package and building-ID stores |
| Vehicle add/remove by ID | O(n) | Search/duplicate check is linear; pointer changes are O(1) |
| Building ID range | O(log n + k) traversal | Current output buffer allocates O(n) |
| KD spatial query | O(n) worst case | KD tree is not balanced; area output uses insertion sort |
| Emergency peek/poll | O(1) / O(log n) | Max-heap |
| Emergency add/remove by ID | O(n) overall | Duplicate/ID scan plus O(log n) repair |
| Interval scheduling | O(n^2) | Simple insertion sort, then linear greedy scan |
| Knapsack | O(nWV) time and memory | Three-dimensional table supports reconstruction |
| Dijkstra | O(V^2) time | Matrix uses O(V^2) space; no extra priority queue |

## Verification and source archive

[test-output.txt](test-output.txt) records all three test suites.
Algorithm tests include exhaustive subset comparisons for knapsack and scheduling, an independent shortest-path oracle,
blocked/unreachable routes, equal priorities, undo/redo, mixed FIFO and emergency interruption.

The repository contains the runnable source, tests and command demonstrations. The source archive is generated only when needed:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\make_submission.ps1 -Group 2
```

The archive contains only the Java source, tests, scripts, README, demos and test output. Generated reports, slides, videos, previews and Python media tools are intentionally kept outside the code repository.
