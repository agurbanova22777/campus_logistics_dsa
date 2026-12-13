package clede.test;

import clede.core.CampusContext;
import clede.ds.ArrayStack;
import clede.ds.AuditEntry;
import clede.ds.AuditLog;
import clede.ds.EmptyStructureException;
import clede.ds.LinkedQueue;
import clede.model.EmergencyEvent;
import clede.model.Package;
import clede.model.Student;
import clede.model.Vehicle;
import clede.ds.EmergencyHeap;
import clede.model.RoutineRequest;
import clede.ui.Console;

import java.io.BufferedReader;
import java.io.StringReader;

import clede.api.IdStore;
import clede.cmd.AddPackageCommand;
import clede.cmd.AddStudentCommand;
import clede.cmd.AddVehicleCommand;
import clede.cmd.DispatchEmergencyCommand;
import clede.cmd.ProcessRequestCommand;
import clede.cmd.RemovePackageCommand;
import clede.cmd.RemoveVehicleCommand;
import clede.cmd.SetVehicleStatusCommand;
import clede.cmd.SubmitEmergencyCommand;
import clede.cmd.SubmitRequestCommand;
import clede.list.VehicleLinkedList;
import clede.model.Building;
import clede.tree.AvlStore;
import clede.tree.BstStore;
import clede.tree.BuildingIndex;

/**
 * Self-contained test suite for Aydan Gurbanova's module and the integration layer.
 * No JUnit needed: compile and run with ./test.sh (exit code 0 = all passed).
 */
public class AllTests {
    private static int passed = 0;
    private static int failed = 0;

    // ------------------------------------------------------------ tiny assertion helpers
    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
        }
    }

    static void checkEq(String name, Object expected, Object actual) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        if (!ok) System.out.println("        expected <" + expected + "> but was <" + actual + ">");
        check(name, ok);
    }

    static void checkThrows(String name, Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
            check(name + " (no exception thrown)", false);
        } catch (Throwable t) {
            check(name, type.isInstance(t));
        }
    }

    static void section(String title) { System.out.println("\n== " + title); }

    static CampusContext newContext() {
        return new CampusContext(new AvlStore<Student>(), new AvlStore<Package>(),
                new VehicleLinkedList(), new LinkedQueue<RoutineRequest>(), new EmergencyHeap());
    }

    static Console newConsole(CampusContext ctx) {
        return new Console(ctx, new BufferedReader(new StringReader("")), System.out, false);
    }

    // ------------------------------------------------------------ main
    public static void main(String[] args) {
        testStack();
        testQueue();
        testAuditLog();
        testHistoryEdgeCases();
        testRecordCommands();
        testRoutineQueueCommands();
        testEmergencyCommands();
        testConsole();
        testBuildingCommands();
        testIntegrationScenario();

        System.out.println("\n=====================================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        System.out.println("=====================================");
        if (failed > 0) System.exit(1);
    }

    // ------------------------------------------------------------ FR-1.2 / 1.3: ArrayStack
    static void testStack() {
        section("ArrayStack (FR-1.2, FR-1.3)");
        ArrayStack<Integer> s = new ArrayStack<Integer>();
        check("new stack is empty", s.isEmpty());
        checkThrows("pop on empty stack throws", EmptyStructureException.class, () -> new ArrayStack<String>().pop());
        checkThrows("peek on empty stack throws", EmptyStructureException.class, () -> new ArrayStack<String>().peek());

        s.push(1); s.push(2); s.push(3);
        checkEq("peek returns last pushed", 3, s.peek());
        checkEq("size after 3 pushes", 3, s.size());
        checkEq("pop order 1 (LIFO)", 3, s.pop());
        checkEq("pop order 2 (LIFO)", 2, s.pop());
        checkEq("pop order 3 (LIFO)", 1, s.pop());
        check("empty again after popping everything", s.isEmpty());

        ArrayStack<Integer> big = new ArrayStack<Integer>();     // initial capacity is 4, so this forces many resizes
        for (int i = 0; i < 1000; i++) big.push(i);
        checkEq("size after 1000 pushes (array growth)", 1000, big.size());
        boolean orderOk = true;
        for (int i = 999; i >= 0; i--) if (big.pop() != i) orderOk = false;
        check("1000 items come back in reverse order", orderOk);

        big.push(5); big.push(6);
        big.clear();
        check("clear empties the stack", big.isEmpty());
        big.push(9);
        checkEq("stack is usable after clear", 9, big.peek());
    }

    // ------------------------------------------------------------ FR-3.1: LinkedQueue
    static void testQueue() {
        section("LinkedQueue (FR-3.1)");
        LinkedQueue<String> q = new LinkedQueue<String>();
        check("new queue is empty", q.isEmpty());
        checkThrows("dequeue on empty queue throws", EmptyStructureException.class, () -> new LinkedQueue<String>().dequeue());
        checkThrows("peek on empty queue throws", EmptyStructureException.class, () -> new LinkedQueue<String>().peek());
        checkThrows("removeLast on empty queue throws", EmptyStructureException.class, () -> new LinkedQueue<String>().removeLast());

        q.enqueue("a"); q.enqueue("b"); q.enqueue("c");
        checkEq("peek shows the front", "a", q.peek());
        checkEq("FIFO 1", "a", q.dequeue());
        checkEq("FIFO 2", "b", q.dequeue());
        checkEq("FIFO 3", "c", q.dequeue());
        check("empty after serving all", q.isEmpty());

        q.enqueue("x");                                     // reuse after becoming empty (tail must have been reset)
        q.enqueue("y");
        checkEq("queue reusable after emptying", "x", q.dequeue());
        checkEq("second element after reuse", "y", q.dequeue());

        q.enqueue("m"); q.enqueue("n");
        q.addFirst("front");
        checkEq("addFirst puts item at the front", "front", q.peek());
        checkEq("get(1) is the old front", "m", q.get(1));
        checkEq("removeLast returns the back item", "n", q.removeLast());
        checkEq("size after removeLast", 2, q.size());

        LinkedQueue<String> one = new LinkedQueue<String>();
        one.enqueue("only");
        checkEq("removeLast on single element", "only", one.removeLast());
        check("single-element queue empty after removeLast", one.isEmpty());
        one.enqueue("again");
        checkEq("enqueue works after removeLast emptied the queue", "again", one.peek());

        LinkedQueue<String> empty = new LinkedQueue<String>();
        empty.addFirst("z");
        checkEq("addFirst on empty queue", "z", empty.dequeue());
        checkThrows("get out of range throws", IndexOutOfBoundsException.class, () -> new LinkedQueue<String>().get(0));
    }

    // ------------------------------------------------------------ FR-5.1: AuditLog
    static void testAuditLog() {
        section("AuditLog - doubly linked list (FR-5.1)");
        AuditLog log = new AuditLog();
        checkEq("new log has size 0", 0, log.size());
        check("first() of empty log is null", log.first() == null);
        check("last() of empty log is null", log.last() == null);
        checkEq("toArray of empty log has length 0", 0, log.toArray(false).length);

        log.append(AuditLog.Type.ADMIN, "one");
        log.append(AuditLog.Type.DISPATCH, "two");
        log.append(AuditLog.Type.ERROR, "three");
        log.append(AuditLog.Type.ROUTING, "four");
        log.append(AuditLog.Type.ERROR, "five");

        checkEq("size is 5", 5, log.size());
        checkEq("sequence numbers start at 1", 1, log.first().getSequence());
        checkEq("last entry message", "five", log.last().getMessage());

        AuditEntry[] fwd = log.toArray(false);
        AuditEntry[] back = log.toArray(true);
        boolean chronological = true, mirrored = true;
        for (int i = 0; i < 5; i++) {
            if (fwd[i].getSequence() != i + 1) chronological = false;
            if (back[i] != fwd[4 - i]) mirrored = false;
        }
        check("forward walk is chronological", chronological);
        check("backward walk is the exact reverse", mirrored);

        checkEq("get(0) (from head side)", "one", log.get(0).getMessage());
        checkEq("get(1) (from head side)", "two", log.get(1).getMessage());
        checkEq("get(3) (from tail side)", "four", log.get(3).getMessage());
        checkEq("get(4) (from tail side)", "five", log.get(4).getMessage());
        checkThrows("get(-1) throws", IndexOutOfBoundsException.class, () -> new AuditLog().get(-1));
        checkThrows("get(size) throws", IndexOutOfBoundsException.class, () -> new AuditLog().get(0));

        checkEq("count ERROR entries", 2, log.count(AuditLog.Type.ERROR));
        checkEq("count DISPATCH entries", 1, log.count(AuditLog.Type.DISPATCH));

        fwd[0] = null;                                       // changing the snapshot must not change the log
        check("toArray returns a copy (log unaffected)", log.first() != null);
    }

    // ------------------------------------------------------------ FR-1.2 / 1.3: CommandHistory edge cases
    static void testHistoryEdgeCases() {
        section("CommandHistory: undo / redo edge cases");
        CampusContext ctx = newContext();
        Console c = newConsole(ctx);

        String r = c.handle("undo");
        check("undo on empty stack reports an error", r.startsWith("ERROR"));
        checkEq("undo on empty stack logs one ERROR entry", 1, ctx.log.count(AuditLog.Type.ERROR));
        check("redo on empty stack reports an error", c.handle("redo").startsWith("ERROR"));
        checkEq("redo on empty stack logs a second ERROR entry", 2, ctx.log.count(AuditLog.Type.ERROR));

        c.handle("student add 1 Aysel");
        c.handle("student add 2 Murad");
        c.handle("student add 3 Leyla");
        checkEq("3 students stored", 3, ctx.students.size());
        c.handle("undo");
        c.handle("undo");
        checkEq("two undos leave 1 student", 1, ctx.students.size());
        check("undone student 3 is really gone", ctx.students.get(3) == null);
        checkEq("undo stack has 1 entry", 1, ctx.history.undoSize());
        checkEq("redo stack has 2 entries", 2, ctx.history.redoSize());

        c.handle("redo");
        checkEq("redo brings back student 2", "Murad", ctx.students.get(2).getName());
        check("student 3 is still undone", ctx.students.get(3) == null);

        c.handle("student add 4 Kamran");                    // a brand-new action
        checkEq("a new command clears the redo stack", 0, ctx.history.redoSize());
        check("redo after a new command is an error", c.handle("redo").startsWith("ERROR"));
        check("student 3 can no longer be redone", ctx.students.get(3) == null);

        // undo everything then check the system is back to empty
        c.handle("undo"); c.handle("undo"); c.handle("undo");
        checkEq("undoing everything empties the student store", 0, ctx.students.size());
        check("undo beyond the beginning is an error", c.handle("undo").startsWith("ERROR"));

        int before = ctx.log.size();
        c.handle("undo");
        checkEq("log only ever grows (undo does not delete entries)", before + 1, ctx.log.size());
    }

    // ------------------------------------------------------------ record commands
    static void testRecordCommands() {
        section("Record commands (students, packages, vehicles)");
        CampusContext ctx = newContext();
        Console c = newConsole(ctx);

        c.handle("student add 7 Aydan Gurbanova");
        checkEq("student names with spaces are kept", "Aydan Gurbanova", ctx.students.get(7).getName());
        check("duplicate student id is rejected", c.handle("student add 7 Someone Else").startsWith("ERROR"));
        checkEq("duplicate did not overwrite the original", "Aydan Gurbanova", ctx.students.get(7).getName());
        checkEq("duplicate did not enter the undo stack", 1, ctx.history.undoSize());
        checkEq("duplicate was logged as an ERROR", 1, ctx.log.count(AuditLog.Type.ERROR));

        c.handle("package add 10 5 20 8");
        check("package stored as PENDING", ctx.packages.get(10).getStatus() == Package.Status.PENDING);
        check("package with priority 11 is rejected", c.handle("package add 11 5 20 11").startsWith("ERROR"));
        check("package with weight 0 is rejected", c.handle("package add 12 0 20 5").startsWith("ERROR"));
        check("package with a text weight is rejected", c.handle("package add 13 heavy 20 5").startsWith("ERROR"));
        check("rejected packages were not stored", ctx.packages.get(11) == null && ctx.packages.get(12) == null);

        c.handle("package remove 10");
        check("package removed", ctx.packages.get(10) == null);
        c.handle("undo");
        check("undo of remove restores the same package", ctx.packages.get(10) != null);
        check("removing an unknown package is an error", c.handle("package remove 999").startsWith("ERROR"));

        c.handle("vehicle add 1 VAN Van A");
        c.handle("vehicle add 2 EMERGENCY Ambulance");
        check("duplicate vehicle id rejected", c.handle("vehicle add 1 VAN Another").startsWith("ERROR"));
        check("bad vehicle type rejected", c.handle("vehicle add 3 BOAT Ferry").startsWith("ERROR"));
        checkEq("2 vehicles registered", 2, ctx.vehicles.size());

        c.handle("vehicle status 1 MAINTENANCE");
        check("status changed", ctx.vehicles.find(1).getStatus() == Vehicle.Status.MAINTENANCE);
        c.handle("undo");
        check("undo restores AVAILABLE", ctx.vehicles.find(1).getStatus() == Vehicle.Status.AVAILABLE);
        check("setting the same status is an error", c.handle("vehicle status 1 AVAILABLE").startsWith("ERROR"));
        check("status of unknown vehicle is an error", c.handle("vehicle status 42 BUSY").startsWith("ERROR"));
        check("bad status word is an error", c.handle("vehicle status 1 FLYING").startsWith("ERROR"));

        c.handle("vehicle status 1 BUSY");
        check("busy vehicle cannot be removed", c.handle("vehicle remove 1").startsWith("ERROR"));
        c.handle("vehicle remove 2");
        check("available vehicle removed", ctx.vehicles.find(2) == null);
        c.handle("undo");
        check("undo of vehicle remove re-adds it", ctx.vehicles.find(2) != null);
    }

    // ------------------------------------------------------------ FR-3.1 routine queue
    static void testRoutineQueueCommands() {
        section("Routine requests (FIFO) with undo/redo");
        CampusContext ctx = newContext();
        Console c = newConsole(ctx);
        c.handle("package add 1 5 10 3");
        c.handle("package add 2 5 10 9");
        c.handle("package add 3 5 10 5");

        check("request for unknown package is an error", c.handle("request 99").startsWith("ERROR"));
        check("process on empty queue is an error", c.handle("process").startsWith("ERROR"));

        c.handle("request 1"); c.handle("request 2"); c.handle("request 3");
        checkEq("3 packages queued", 3, ctx.routineQueue.size());
        check("same package cannot be queued twice", c.handle("request 1").startsWith("ERROR"));
        checkEq("queue still has 3 after the rejected duplicate", 3, ctx.routineQueue.size());
        check("queued package cannot be removed", c.handle("package remove 1").startsWith("ERROR"));

        check("process with no van is an error", c.handle("process").startsWith("ERROR"));
        checkEq("failed process left the queue unchanged", 3, ctx.routineQueue.size());
        check("failed process left the front package QUEUED", ctx.packages.get(1).getStatus() == Package.Status.QUEUED);

        c.handle("vehicle add 1 VAN Van A");
        c.handle("vehicle add 2 VAN Van B");
        c.handle("process");
        checkEq("FIFO: package 1 is served first even though 2 has higher priority", Package.Status.IN_TRANSIT, ctx.packages.get(1).getStatus());
        check("a van is now BUSY", ctx.vehicles.find(1).getStatus() == Vehicle.Status.BUSY
                || ctx.vehicles.find(2).getStatus() == Vehicle.Status.BUSY);
        checkEq("2 waiting after one process", 2, ctx.routineQueue.size());

        c.handle("undo");
        checkEq("undo process: package back at the FRONT", 1, ctx.routineQueue.peek().getId());
        checkEq("undo process: queue size restored", 3, ctx.routineQueue.size());
        check("undo process: package QUEUED again", ctx.packages.get(1).getStatus() == Package.Status.QUEUED);
        check("undo process: both vans AVAILABLE again", ctx.vehicles.find(1).getStatus() == Vehicle.Status.AVAILABLE
                && ctx.vehicles.find(2).getStatus() == Vehicle.Status.AVAILABLE);

        c.handle("redo");
        checkEq("redo process serves the same package again", Package.Status.IN_TRANSIT, ctx.packages.get(1).getStatus());

        c.handle("process");
        checkEq("second process serves package 2", Package.Status.IN_TRANSIT, ctx.packages.get(2).getStatus());
        check("no van left for the third package", c.handle("process").startsWith("ERROR"));
        c.handle("vehicle status 1 AVAILABLE");
        c.handle("process");
        checkEq("after a van is freed package 3 is served", Package.Status.IN_TRANSIT, ctx.packages.get(3).getStatus());
        check("queue is empty at the end", ctx.routineQueue.isEmpty());

        // undo a submitted request (must remove from the BACK)
        c.handle("package add 4 1 1 1");
        c.handle("package add 5 1 1 1");
        c.handle("request 4"); c.handle("request 5");
        c.handle("undo");
        checkEq("undo request removes the most recent one", 1, ctx.routineQueue.size());
        checkEq("the earlier request is still there", 4, ctx.routineQueue.peek().getId());
        check("package 5 is PENDING again", ctx.packages.get(5).getStatus() == Package.Status.PENDING);
        c.handle("redo");
        checkEq("redo request re-queues package 5 at the back", 5, ctx.routineQueue.get(1).getId());
    }

    // ------------------------------------------------------------ FR-3.2 emergency preemption
    static void testEmergencyCommands() {
        section("Emergency commands: priority preemption");
        CampusContext ctx = newContext();
        Console c = newConsole(ctx);

        check("dispatch with no emergencies is an error", c.handle("dispatch").startsWith("ERROR"));
        check("urgency 6 is rejected", c.handle("emergency 1 FIRE 6 10").startsWith("ERROR"));
        check("negative distance is rejected", c.handle("emergency 1 FIRE 3 -5").startsWith("ERROR"));
        check("rejected emergency not stored", ctx.emergencies.isEmpty());

        c.handle("emergency 1 MEDICAL 2 50");
        c.handle("emergency 2 FIRE 5 400");
        c.handle("emergency 3 MEDICAL 5 100");
        c.handle("emergency 4 SECURITY 3 10");
        check("duplicate emergency id rejected", c.handle("emergency 3 FIRE 1 1").startsWith("ERROR"));
        checkEq("4 emergencies waiting", 4, ctx.emergencies.size());
        checkEq("a later, more urgent call becomes the root (preemption)", 3, ctx.emergencies.peek().getId());

        check("dispatch with no responders is an error", c.handle("dispatch").startsWith("ERROR"));
        checkEq("failed dispatch left all 4 events waiting", 4, ctx.emergencies.size());

        c.handle("vehicle add 10 EMERGENCY Ambulance");
        c.handle("vehicle add 11 EMERGENCY Fire Truck");
        c.handle("dispatch");
        checkEq("1st dispatch leaves 3 events", 3, ctx.emergencies.size());
        check("event 3 was the one removed", !containsEvent(ctx, 3) && containsEvent(ctx, 2));
        c.handle("dispatch");
        check("2nd dispatch: urgency 5 but farther (id 2)", !containsEvent(ctx, 2));
        check("no responder left for the third", c.handle("dispatch").startsWith("ERROR"));

        c.handle("undo");   // failed dispatch is not on the stack, so this undoes dispatch #2
        check("undo dispatch puts event 2 back in the heap", containsEvent(ctx, 2));
        checkEq("undo dispatch frees the responder", 1, countAvailable(ctx, Vehicle.Type.EMERGENCY));
        checkEq("event 2 is the root again", 2, ctx.emergencies.peek().getId());
        c.handle("redo");
        check("redo dispatch removes it again", !containsEvent(ctx, 2));

        // security fallback
        c.handle("vehicle add 12 SECURITY Patrol");
        c.handle("dispatch");
        check("fallback to a SECURITY vehicle when no EMERGENCY responder is free",
                ctx.vehicles.find(12).getStatus() == Vehicle.Status.BUSY);

        // tie-breaks
        CampusContext t = newContext();
        Console tc = newConsole(t);
        tc.handle("vehicle add 1 EMERGENCY E1");
        tc.handle("emergency 8 FIRE 4 100");
        tc.handle("emergency 7 FIRE 4 100");
        tc.handle("dispatch");
        check("identical score: lower id (deterministic tie-break) first", !containsEvent(t, 7) && containsEvent(t, 8));

        // submit then undo submit
        CampusContext u = newContext();
        Console uc = newConsole(u);
        uc.handle("emergency 1 FIRE 3 10");
        uc.handle("undo");
        check("undo emergency submit removes it from the heap", u.emergencies.isEmpty());
        uc.handle("redo");
        checkEq("redo emergency submit adds it back", 1, u.emergencies.size());

        // emergencies do not touch the routine queue
        CampusContext p = newContext();
        Console pc = newConsole(p);
        pc.handle("package add 1 5 5 5");
        pc.handle("request 1");
        pc.handle("vehicle add 1 EMERGENCY Amb");
        pc.handle("emergency 1 MEDICAL 5 5");
        pc.handle("dispatch");
        checkEq("routine queue is untouched by an emergency dispatch", 1, p.routineQueue.size());
    }

    static boolean containsEvent(CampusContext ctx, int id) {
        EmergencyEvent[] all = ctx.emergencies.toArray();
        for (int i = 0; i < all.length; i++) if (all[i].getId() == id) return true;
        return false;
    }

    static int countAvailable(CampusContext ctx, Vehicle.Type type) {
        int n = 0;
        Vehicle[] all = ctx.vehicles.toArray();
        for (int i = 0; i < all.length; i++) {
            if (all[i].getType() == type && all[i].getStatus() == Vehicle.Status.AVAILABLE) n++;
        }
        return n;
    }

    // ------------------------------------------------------------ console behaviour
    static void testConsole() {
        section("Console (FR-1.1)");
        CampusContext ctx = newContext();
        Console c = newConsole(ctx);

        checkEq("blank line gives no output", "", c.handle("   "));
        check("unknown command gives an error", c.handle("fly").startsWith("ERROR"));
        check("missing arguments give a usage message", c.handle("student add").contains("Usage"));
        check("non-numeric id is explained", c.handle("student add abc Bob").contains("whole number"));
        check("commands are case-insensitive", c.handle("STUDENT ADD 1 Bob").startsWith("Added"));
        check("extra spaces are tolerated", c.handle("   student    find   1  ").contains("Bob"));
        check("find of a missing student is not an error", c.handle("student find 99").startsWith("No student"));
        check("help lists commands", c.handle("help").contains("undo"));
        check("queue on empty queue", c.handle("queue").contains("empty"));
        check("emergencies on empty heap", c.handle("emergencies").contains("No emergencies"));
        check("vehicle list on empty roster", c.handle("vehicle list").contains("No vehicles"));
        check("history shows stacks", c.handle("history").contains("Undo stack: 1"));
        check("log shows entries", c.handle("log").contains("Audit log"));
        check("log reverse shows newest first", c.handle("log reverse").contains("newest"));
        check("running before exit", c.isRunning());
        c.handle("exit");
        check("exit stops the loop", !c.isRunning());
        check("read-only commands never change the undo stack", ctx.history.undoSize() == 1);
        check("every rejected input is in the audit log as ERROR", ctx.log.count(AuditLog.Type.ERROR) >= 3);
    }

    // ------------------------------------------------------------ FR-2.3 building commands via the console
    static void testBuildingCommands() {
        section("Building commands (FR-2.3) through the console");
        CampusContext ctx = newContext();
        Console c = newConsole(ctx);

        check("near on an empty index", c.handle("building near 5 5").contains("No buildings"));
        check("at on an empty index", c.handle("building at 5 5").startsWith("No building at"));
        check("list on an empty index", c.handle("building list").contains("none found"));

        check("add building 1", c.handle("building add 1 20 30 Library").startsWith("Added"));
        c.handle("building add 2 80 25 Science Lab");
        c.handle("building add 3 50 90 Gym");
        c.handle("building add 4 55 50 Canteen");
        checkEq("4 buildings stored", 4, ctx.buildings.size());
        check("names with spaces are kept", c.handle("building find 2").contains("Science Lab"));

        check("at finds the exact position", c.handle("building at 55 50").contains("Canteen"));
        check("at on an empty position", c.handle("building at 56 50").startsWith("No building at"));
        check("duplicate id rejected", c.handle("building add 1 1 1 Other").startsWith("ERROR"));
        check("occupied position rejected", c.handle("building add 9 20 30 Same Spot").startsWith("ERROR"));
        checkEq("rejected buildings were not stored", 4, ctx.buildings.size());
        checkEq("rejected adds did not enter the undo stack", 4, ctx.history.undoSize());
        check("negative coordinates are accepted", c.handle("building add 5 -5 -7 Old Gate").startsWith("Added"));
        check("non-numeric coordinate rejected", c.handle("building add 6 abc 3 Bad").contains("whole number"));
        check("missing arguments give usage", c.handle("building add 6 1 2").contains("Usage"));
        check("unknown sub-command rejected", c.handle("building fly").startsWith("ERROR"));

        check("near returns the closest building", c.handle("building near 85 20").contains("Science Lab"));
        String range = c.handle("building range 2 3");
        check("range by id includes both ends", range.contains("Science Lab") && range.contains("Gym"));
        check("range by id excludes others", !range.contains("Library") && !range.contains("Canteen"));
        check("range with reversed ends gives the same result", c.handle("building range 3 2").contains("(2)"));
        String area = c.handle("building area 0 0 60 60");
        check("area search finds buildings inside", area.contains("Library") && area.contains("Canteen"));
        check("area search excludes buildings outside", !area.contains("Gym") && !area.contains("Science Lab"));
        check("area with swapped corners gives the same result", c.handle("building area 60 60 0 0").contains("(2)"));
        check("area with nothing inside", c.handle("building area 200 200 300 300").contains("none found"));

        c.handle("building remove 4");
        check("removed building is gone from the position index", c.handle("building at 55 50").startsWith("No building at"));
        check("removing an unknown building is an error", c.handle("building remove 99").startsWith("ERROR"));
        c.handle("undo");
        check("undo of remove brings the building back (id and position)",
                c.handle("building at 55 50").contains("Canteen") && ctx.buildings.get(4) != null);
        c.handle("redo");
        check("redo removes it again", ctx.buildings.get(4) == null);

        c.handle("building add 7 70 70 Dorm");
        c.handle("undo");
        check("undo of add frees the position", c.handle("building add 8 70 70 Admin").startsWith("Added"));
        check("id tree stays balanced", ctx.buildings.idTreeIsBalanced());
    }

    // ------------------------------------------------------------ whole-system scenario
    static void testIntegrationScenario() {
        section("End-to-end scenario through run()");
        String script = "vehicle add 1 VAN Van A\n"
                + "vehicle add 2 EMERGENCY Ambulance\n"
                + "package add 1 5 10 4\n"
                + "request 1\n"
                + "emergency 1 MEDICAL 5 20\n"
                + "dispatch\n"
                + "process\n"
                + "undo\n"
                + "undo\n"
                + "redo\n"
                + "log\n"
                + "exit\n";
        CampusContext ctx = newContext();
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        java.io.PrintStream ps = new java.io.PrintStream(buffer);
        try {
            new Console(ctx, new BufferedReader(new StringReader(script)), ps, true).run();
        } catch (java.io.IOException e) {
            check("run() must not throw", false);
        }
        String output = buffer.toString();
        check("banner printed", output.contains("CLEDE"));
        check("script commands were echoed", output.contains("vehicle add 1 VAN Van A"));
        check("dispatch output present", output.contains("dispatched with Ambulance"));
        check("loop ended with Goodbye", output.contains("Goodbye."));
        check("log contains DISPATCH entries", ctx.log.count(AuditLog.Type.DISPATCH) == 2);
        check("log contains UNDO and REDO entries", output.contains("UNDO process") && output.contains("REDO dispatch"));

        // end of input without 'exit' must also stop cleanly
        CampusContext ctx2 = newContext();
        java.io.ByteArrayOutputStream b2 = new java.io.ByteArrayOutputStream();
        try {
            new Console(ctx2, new BufferedReader(new StringReader("help\n")), new java.io.PrintStream(b2), false).run();
            check("end of input (no exit command) stops cleanly", b2.toString().contains("Goodbye."));
        } catch (java.io.IOException e) {
            check("run() must not throw at end of input", false);
        }
    }
}
