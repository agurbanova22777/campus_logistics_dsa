# CLEDE - Campus Logistics & Emergency Dispatch Engine (CSCI 2304)

Pure Java, no `java.util` collections: every stack, queue, list, tree and heap is hand written.
Requires JDK 11 or newer (tested with JDK 21).

## Quick start
```
./build.sh                  compile everything into ./out
./run.sh                    start the interactive console
./run.sh --echo < demo.txt  replay the demo script (commands are echoed)
./test.sh                   run the full test suite (exit code 0 = all passed)
./make_submission.sh 6      build, test and create Group6-Source.zip
```
(On Windows without a shell: `javac -d out (all .java files under src and test)` then
`java -cp out clede.Main` or `java -cp out clede.test.AllTests`.)

## Project layout
```
src/clede/model   shared classes: Student, Package, Vehicle, Building, EmergencyEvent
src/clede/api     contracts for teammates' modules: IdStore, VehicleRoster, EmergencyQueue
src/clede/ds      Aydan Gurbanova's structures: ArrayStack, LinkedQueue, AuditLog (doubly linked list)
src/clede/core    Command interface, CommandHistory (undo/redo), CampusContext
src/clede/cmd     one class per undoable action (Command pattern)
src/clede/ui      Console (command line interface)
src/clede/stub    TEMPORARY stand-ins for Ikram Hasanli / Nargiz Aliyeva modules
src/clede/Main    program entry point - the ONLY place that picks stub or real classes
test/clede/test   AllTests (self-contained test suite, no JUnit needed)
```

## Console commands
```
student add <id> <name...>      student find <id>
package add <id> <kg> <litres> <priority 1-10>
package find <id>               package remove <id>
vehicle add <id> <VAN|SECURITY|EMERGENCY> <name...>
vehicle find|remove <id>        vehicle list
vehicle status <id> <AVAILABLE|BUSY|MAINTENANCE>
request <packageId>             process            queue
emergency <id> <type> <urgency 1-5> <distance 0-999>
dispatch                        emergencies
undo   redo   history           log [reverse]      help   exit
```

## Integration contract (agree this with Ikram Hasanli and Nargiz Aliyeva in days 1-2)
| Teammate | Must provide | Implements |
|---|---|---|
| Ikram Hasanli | BST/AVL of students and packages | `IdStore<Student>`, `IdStore<Package>` |
| Ikram Hasanli | linked-list vehicle roster | `VehicleRoster` |
| Nargiz Aliyeva | min/max heap of emergencies | `EmergencyQueue` (must order with `EmergencyEvent.moreUrgentThan`) |

Integration = change the three marked lines in `Main.java` (and in `AllTests.newContext()`), nothing else.
Ikram Hasanli's building index (FR-2.3), Nargiz Aliyeva's scheduling, knapsack and Dijkstra are separate modules
that can be exposed as extra console commands by adding a `case` in `Console.dispatch()`.

## Assumptions
* ids are whole numbers; weights in kg, volumes in litres, package priority 1-10.
* Emergency score = urgency*1000 - distance (higher first); ties: lower id first.
* Only state-changing commands are undoable; queries (find, list, queue, log...) never touch the stacks.
* Making any new undoable command clears the redo stack.
* A routine request needs an AVAILABLE van; an emergency needs an AVAILABLE EMERGENCY responder (or a SECURITY vehicle as fallback). A vehicle is released with `vehicle status <id> AVAILABLE`.
* The audit log is append-only: undo/redo and rejected commands are recorded as new entries.
