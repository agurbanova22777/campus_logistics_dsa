package clede.test;

import clede.algorithm.*;
import clede.core.*;
import clede.ds.*;
import clede.model.*;
import clede.model.Package;
import clede.ui.Console;

/** Algorithm edge cases and operational integration checks. No test framework needed. */
public class AlgorithmTests {
    private static int passed;
    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        passed++; System.out.println("  PASS  " + name);
    }
    private static String ok(Console c, String command) {
        String result = c.handle(command);
        check(command, !result.startsWith("ERROR"));
        return result;
    }
    public static void main(String[] args) {
        heap(); scheduling(); knapsack(); graph(); operations(); history(); buildingLimits();
        System.out.println("Passed: " + passed + "   Failed: 0");
    }
    private static void heap() {
        EmergencyHeap h = new EmergencyHeap();
        check("empty heap", h.peek() == null && h.poll() == null && !h.remove(9));
        for (int i = 0; i < 80; i++) h.add(new EmergencyEvent(i, "TEST", i % 5 + 1, i * 7));
        check("heap grows", h.size() == 80);
        check("duplicate rejected", !h.add(new EmergencyEvent(2, "TEST", 5, 0)));
        for (int i = 1; i < 80; i += 3) check("arbitrary heap removal " + i, h.remove(i));
        EmergencyEvent previous = h.poll();
        while (!h.isEmpty()) {
            EmergencyEvent next = h.poll();
            check("heap poll order", !next.moreUrgentThan(previous));
            previous = next;
        }
        h.add(new EmergencyEvent(9, "FIRE", 5, 10));
        h.add(new EmergencyEvent(2, "FIRE", 5, 10));
        check("lower ID breaks equal scores", h.poll().getId() == 2);
        EmergencyEvent[] copy = h.toArray(); copy[0] = null;
        check("heap snapshot isolated", h.peek() != null);
        h.remove(9); check("remove last root", h.isEmpty());
    }
    private static void scheduling() {
        ServiceWindow[] a = { new ServiceWindow(1, 0, 9), new ServiceWindow(2, 0, 3),
                new ServiceWindow(3, 3, 5), new ServiceWindow(4, 5, 7), new ServiceWindow(5, 1, 4) };
        ServiceWindow[] result = IntervalScheduler.select(a);
        check("earliest finish beats long interval", result.length == 3 && result[0].id == 2 && result[2].id == 4);
        check("input order preserved", a[0].id == 1);
        check("empty schedule", IntervalScheduler.select(new ServiceWindow[0]).length == 0);
        // Exhaustive subset oracle for several small interval sets.
        for (int seed = 0; seed < 20; seed++) {
            ServiceWindow[] windows = new ServiceWindow[7];
            for (int i = 0; i < 7; i++) {
                int start = (seed * 3 + i * 5) % 15;
                windows[i] = new ServiceWindow(i, start, start + 1 + (seed + i) % 6);
            }
            int optimum = 0;
            for (int mask = 0; mask < 128; mask++) {
                boolean valid = true; int count = 0;
                for (int i = 0; i < 7; i++) if ((mask & (1 << i)) != 0) {
                    count++;
                    for (int j = 0; j < i; j++) if ((mask & (1 << j)) != 0 &&
                            windows[i].start < windows[j].end && windows[j].start < windows[i].end) valid = false;
                }
                if (valid && count > optimum) optimum = count;
            }
            check("schedule matches exhaustive optimum " + seed, IntervalScheduler.select(windows).length == optimum);
        }
    }
    private static void knapsack() {
        Package[] packages = {new Package(1, 4, 4, 7), new Package(2, 3, 2, 6), new Package(3, 2, 3, 5)};
        Package[] result = Knapsack.select(packages, 5, 5);
        check("combined value beats highest individual", result.length == 2 && result[0].getId() == 2 && result[1].getId() == 3);
        check("zero capacity", Knapsack.select(packages, 0, 5).length == 0);
        check("volume excludes overweight-by-volume item", Knapsack.select(new Package[]{new Package(9, 1, 6, 10)}, 10, 5).length == 0);
        check("each parcel used at most once", Knapsack.select(new Package[]{new Package(9, 1, 1, 10)}, 10, 10).length == 1);
        for (int seed = 0; seed < 30; seed++) {
            Package[] a = new Package[7];
            for (int i = 0; i < a.length; i++) a[i] = new Package(i, 1 + (seed + i * 3) % 7, 1 + (seed * 2 + i) % 6, 1 + (seed + i * 7) % 10);
            int optimum = 0;
            for (int mask = 0; mask < 128; mask++) {
                int w = 0, v = 0, value = 0;
                for (int i = 0; i < 7; i++) if ((mask & (1 << i)) != 0) {
                    w += a[i].getWeight(); v += a[i].getVolume(); value += a[i].getPriority();
                }
                if (w <= 10 && v <= 9 && value > optimum) optimum = value;
            }
            int actual = 0, weight = 0, volume = 0;
            for (Package p : Knapsack.select(a, 10, 9)) { actual += p.getPriority(); weight += p.getWeight(); volume += p.getVolume(); }
            check("knapsack matches exhaustive optimum " + seed, actual == optimum && weight <= 10 && volume <= 9);
        }
    }
    private static void graph() {
        Building[] b = {new Building(10, "A", 0, 0), new Building(20, "B", 1, 0),
                new Building(30, "C", 2, 0), new Building(40, "D", 3, 0)};
        CampusGraph g = new CampusGraph();
        g.set(10, 20, 2, false); g.set(20, 30, 3, false); g.set(10, 30, 9, false);
        check("shortest indirect route", g.shortest(b, 10, 30).minutes == 5);
        check("undirected route", g.shortest(b, 30, 10).minutes == 5);
        g.set(20, 30, 3, true); check("blockade detour", g.shortest(b, 10, 30).minutes == 9);
        g.set(10, 30, 9, true); check("unreachable destination", g.shortest(b, 10, 30) == null);
        g.set(20, 30, 3, false); check("reopened road", g.shortest(b, 10, 30).minutes == 5);
        g.set(10, 30, 1, false); check("dynamic weight improvement", g.shortest(b, 10, 30).minutes == 1);
        check("isolated vertex to itself", g.shortest(b, 40, 40).minutes == 0);
        g.set(10, 20, Integer.MAX_VALUE, false); g.set(20, 30, Integer.MAX_VALUE, false); g.set(10, 30, 0, false);
        check("large travel times use long", g.shortest(b, 10, 30).minutes == 4294967294L);
        // Floyd-Warshall is an independent shortest-path oracle used only in tests.
        for (int seed = 0; seed < 10; seed++) {
            CampusGraph map = new CampusGraph();
            long[][] d = new long[4][4];
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) d[i][j] = i == j ? 0 : 1000000;
            for (int i = 0; i < 4; i++) for (int j = i + 1; j < 4; j++) {
                if ((seed + i + j) % 3 == 0) continue;
                int time = (seed + i * 7 + j * 3) % 12 + 1;
                map.set(b[i].getId(), b[j].getId(), time, false); d[i][j] = d[j][i] = time;
            }
            for (int k = 0; k < 4; k++) for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++)
                if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) {
                Route r = map.shortest(b, b[i].getId(), b[j].getId());
                check("Dijkstra matches oracle " + seed + "/" + i + "/" + j, d[i][j] == 1000000 ? r == null : r != null && r.minutes == d[i][j]);
            }
        }
    }
    private static void operations() {
        CampusContext ctx = AllTests.newContext(); Console c = AllTests.newConsole(ctx);
        ok(c, "building add 1 0 0 Depot"); ok(c, "building add 2 1 0 Library"); ok(c, "building add 3 2 0 Clinic");
        ok(c, "road set 1 2 2"); ok(c, "road set 2 3 3"); ok(c, "road set 1 3 9");
        ok(c, "vehicle add 1 SECURITY Patrol"); ok(c, "vehicle location 1 1");
        ok(c, "service 1 Inspect fire doors"); ok(c, "process");
        RoutineRequest original = ctx.vehicles.find(1).activeRoutine;
        ok(c, "emergency 10 FIRE 5 1 3");
        check("routine work blocked while emergencies wait", c.handle("process").startsWith("ERROR"));
        ok(c, "dispatch");
        check("active security service preempted", ctx.vehicles.find(1).activeEmergency != null && ctx.routineQueue.peek() == original);
        check("emergency receives shortest route", ctx.vehicles.find(1).route.minutes == 5);
        ok(c, "undo");
        check("undo restores interrupted job and event", ctx.vehicles.find(1).activeRoutine == original && ctx.routineQueue.isEmpty() && ctx.emergencies.size() == 1);
        ok(c, "redo"); ok(c, "road block 2 3"); ok(c, "reroute 1");
        check("active reroute avoids blockade", ctx.vehicles.find(1).route.minutes == 9);
        ok(c, "undo"); check("undo restores previous route", ctx.vehicles.find(1).route.minutes == 5);
        ok(c, "redo"); ok(c, "road block 1 3"); ok(c, "reroute 1");
        check("unreachable reroute clears old path", ctx.vehicles.find(1).route == null);
        check("cannot complete unreachable journey", c.handle("vehicle status 1 AVAILABLE").startsWith("ERROR"));
        ok(c, "road open 1 3"); ok(c, "reroute 1"); ok(c, "vehicle status 1 AVAILABLE");
        check("completion updates location", ctx.vehicles.find(1).getLocation() == 3);
        ok(c, "process"); check("interrupted service resumes", ctx.vehicles.find(1).activeRoutine == original);
        check("cannot remove occupied building", c.handle("building remove 3").startsWith("ERROR"));
        ok(c, "vehicle add 2 VAN Delivery"); ok(c, "vehicle capacity 2 5 5");
        ok(c, "package add 1 4 4 7"); ok(c, "package add 2 3 2 6"); ok(c, "package add 3 2 3 5");
        check("duplicate load candidate rejected", c.handle("load 2 1 1").startsWith("ERROR"));
        ok(c, "load 2 1 2 3");
        check("loaded optimal pair", ctx.vehicles.find(2).payload.length == 2 && ctx.packages.get(1).getStatus() == Package.Status.PENDING);
        ok(c, "undo"); check("load undo restores packages", ctx.packages.get(2).getStatus() == Package.Status.PENDING);
        ok(c, "redo"); ok(c, "vehicle status 2 AVAILABLE");
        check("completion delivers payload", ctx.packages.get(2).getStatus() == Package.Status.DELIVERED);
        ok(c, "undo"); check("undo completion restores payload", ctx.packages.get(2).getStatus() == Package.Status.IN_TRANSIT);
        ok(c, "redo");
        ok(c, "window 2 1 0 10"); ok(c, "window 2 2 0 3"); ok(c, "window 2 3 3 6");
        ok(c, "schedule 2"); check("schedule assigned", ctx.vehicles.find(2).schedule.length == 2);
        ok(c, "undo"); check("schedule undo", ctx.vehicles.find(2).schedule.length == 0); ok(c, "redo");
        check("invalid window rejected", c.handle("window 2 4 10 10").startsWith("ERROR"));
        check("negative road rejected", c.handle("road set 1 2 -1").startsWith("ERROR"));
        check("route unknown building rejected", c.handle("route 1 99").startsWith("ERROR"));
        check("routing actions audited", ctx.log.count(AuditLog.Type.ROUTING) > 0);
        // Mixed FIFO retains order, even when a later request could use another vehicle.
        CampusContext mixed = AllTests.newContext(); Console m = AllTests.newConsole(mixed);
        ok(m, "package add 1 1 1 1"); ok(m, "request 1"); ok(m, "service 1 Repair light");
        ok(m, "vehicle add 1 SECURITY Guard");
        check("mixed FIFO does not skip unserviceable front", m.handle("process").startsWith("ERROR"));
        ok(m, "vehicle add 2 VAN Van"); ok(m, "process"); ok(m, "process");
        check("mixed FIFO emptied in order", mixed.routineQueue.isEmpty());
        ok(m, "student add 9 Student Nine"); ok(m, "student remove 9");
        check("student delete exposed through console", mixed.students.get(9) == null);
        ok(m, "undo"); check("undo student delete", mixed.students.get(9) != null);
        ok(m, "vehicle add 3 VAN Third"); ok(m, "vehicle add 4 VAN Fourth");
        ok(m, "vehicle remove 3"); ok(m, "undo");
        check("undo restores roster order", mixed.vehicles.toArray()[2].getId() == 3);
    }
    private static void history() {
        AuditLog log = new AuditLog(); CommandHistory history = new CommandHistory(log);
        final boolean[] fail = {false};
        Command command = new Command() {
            public String execute() throws CommandException { if (fail[0]) throw new CommandException("test failure"); return "ok"; }
            public void undo() { }
            public String describe() { return "failure test"; }
            public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
        };
        history.run(command); history.undo(); fail[0] = true;
        check("failed redo reports error", history.redo().startsWith("ERROR"));
        check("failed redo preserves redo entry", history.redoSize() == 1);
        fail[0] = false; check("redo can be retried", !history.redo().startsWith("ERROR"));
    }
    private static void buildingLimits() {
        clede.tree.BuildingIndex index = new clede.tree.BuildingIndex();
        Building a = new Building(1, "Far", Integer.MIN_VALUE, Integer.MIN_VALUE);
        Building b = new Building(2, "Near", Integer.MAX_VALUE, Integer.MAX_VALUE);
        index.add(a); index.add(b);
        check("nearest handles extreme coordinates", index.nearest(Integer.MAX_VALUE, Integer.MAX_VALUE) == b);
    }
}
