# CLEDE - Campus Logistics & Emergency Dispatch Engine (CSCI 2304)

Pure Java, no `java.util` collections: every stack, queue, list, tree and heap is hand written.
Requires JDK 11 or newer (tested with JDK 21).

## Quick start
```
./build.sh                  compile everything into ./out
./run.sh                    start the interactive console
./run.sh --echo < demo.txt  replay the demo script (commands are echoed)
./test.sh                   rebuild and run BOTH test classes (exit code 0 = all passed)
./test_trees.sh             only the tree / linked list / building index tests
./run.sh --echo < demo_buildings.txt   replay the building index demo
./make_submission.sh 6      build, test and create Group6-Source.zip
```
(On Windows without a shell: `javac -d out (all .java files under src and test)` then
`java -cp out clede.Main` or `java -cp out clede.test.AllTests`.)

## Project layout
```
src/clede/model   shared classes: Student, Package, Vehicle, Building, EmergencyEvent
src/clede/api     contracts for teammates' modules: IdStore, VehicleRoster, EmergencyQueue
src/clede/tree    Ikram Hasanli: BstStore, AvlStore, BuildingIndex (AVL by id + 2-d tree by position)
src/clede/list    Ikram Hasanli: VehicleLinkedList
src/clede/ds      Aydan Gurbanova's structures: ArrayStack, LinkedQueue, AuditLog (doubly linked list)
src/clede/core    Command interface, CommandHistory (undo/redo), CampusContext
src/clede/cmd     one class per undoable action (Command pattern)
src/clede/ui      Console (command line interface)
src/clede/stub    stand-ins; only ArrayEmergencyQueue is still used (until Nargiz Aliyeva's heap is merged)
src/clede/Main    program entry point - the ONLY place that picks stub or real classes
test/clede/test   AllTests (core + integration) and TreeListTests (trees, list, buildings); no JUnit needed
```

## Console commands
```
student add <id> <name...>      student find <id>
package add <id> <kg> <litres> <priority 1-10>
package find <id>               package remove <id>
vehicle add <id> <VAN|SECURITY|EMERGENCY> <name...>
vehicle find|remove <id>        vehicle list
vehicle status <id> <AVAILABLE|BUSY|MAINTENANCE>
building add <id> <x> <y> <name...>   building find|remove <id>   building list
building at <x> <y>             building near <x> <y>
building range <idFrom> <idTo>  building area <x1> <y1> <x2> <y2>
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

Status: Ikram Hasanli's modules are integrated (`Main.java` and `AllTests.newContext()` use `AvlStore` and `VehicleLinkedList`;
the building index lives in `CampusContext` and has its own `building` console commands).
Still open: Nargiz Aliyeva's heap. When it is merged, change the one marked line in `Main.java` and in
`AllTests.newContext()` / `TreeListTests.realContext()`. Her scheduling, knapsack and Dijkstra modules can be exposed
as extra console commands by adding a `case` in `Console.dispatch()`.

## Assumptions
* ids are whole numbers; weights in kg, volumes in litres, package priority 1-10.
* Emergency score = urgency*1000 - distance (higher first); ties: lower id first.
* Only state-changing commands are undoable; queries (find, list, queue, log...) never touch the stacks.
* Making any new undoable command clears the redo stack.
* A routine request needs an AVAILABLE van; an emergency needs an AVAILABLE EMERGENCY responder (or a SECURITY vehicle as fallback). A vehicle is released with `vehicle status <id> AVAILABLE`.
* The audit log is append-only: undo/redo and rejected commands are recorded as new entries.
