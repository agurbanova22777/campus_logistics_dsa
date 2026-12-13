package clede.test;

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
import clede.core.CampusContext;
import clede.ds.LinkedQueue;
import clede.list.VehicleLinkedList;
import clede.model.Building;
import clede.model.Package;
import clede.model.Student;
import clede.model.Vehicle;
import clede.ds.EmergencyHeap;
import clede.model.RoutineRequest;
import clede.tree.AvlStore;
import clede.tree.BstStore;
import clede.tree.BuildingIndex;

/**
 * Test suite for the tree, vehicle-list, and building-index requirements:
 * BstStore / AvlStore (FR-2.1), VehicleLinkedList (FR-2.2), and BuildingIndex (FR-2.3).
 *
 * Kept as a separate class from AllTests. Run with ./test_trees.sh (this class only) or ./test.sh (both).
 */
public class TreeListTests {
    private static int passed = 0;
    private static int failed = 0;

    static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("  PASS  " + name); }
        else { failed++; System.out.println("  FAIL  " + name); }
    }

    static void checkEq(String name, Object expected, Object actual) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        if (!ok) System.out.println("        expected <" + expected + "> but was <" + actual + ">");
        check(name, ok);
    }

    static void section(String title) { System.out.println("\n== " + title); }

    public static void main(String[] args) {
        testBstAndAvl();
        testRoster();
        testBuildingIndex();
        testIntegrationWithCommands();
        System.out.println("\n=====================================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        System.out.println("=====================================");
        if (failed > 0) System.exit(1);
    }

    static void testStoreContract(String label, IdStore<String> store) {
        check(label + ": starts empty", store.size() == 0);
        check(label + ": missing lookup is null", store.get(5) == null);
        check(label + ": missing removal is null", store.remove(5) == null);
        check(label + ": inserts new id", store.put(50, "fifty"));
        check(label + ": rejects duplicate id", !store.put(50, "other"));
        checkEq(label + ": duplicate does not overwrite", "fifty", store.get(50));
        store.put(30, "thirty"); store.put(70, "seventy"); store.put(20, "twenty");
        store.put(40, "forty"); store.put(60, "sixty"); store.put(80, "eighty");
        store.put(35, "thirty-five"); store.put(45, "forty-five");
        checkEq(label + ": size after inserts", 9, store.size());
        checkEq(label + ": finds stored leaf", "eighty", store.get(80));
        checkEq(label + ": removes leaf", "twenty", store.remove(20));
        checkEq(label + ": removes node with one child", "thirty", store.remove(30));
        check("subtree survives one-child removal",
                "thirty-five".equals(store.get(35)) && "forty".equals(store.get(40))
                        && "forty-five".equals(store.get(45)));
        checkEq(label + ": removes node with two children", "seventy", store.remove(70));
        checkEq(label + ": removes root", "fifty", store.remove(50));
        check(label + ": remaining values are reachable",
                store.get(35) != null && store.get(40) != null && store.get(45) != null
                        && store.get(60) != null && store.get(80) != null);
        check(label + ": absent removal returns null", store.remove(999) == null);
        check(label + ": removed id can be reinserted", store.put(50, "again"));
        checkEq(label + ": reinserted value", "again", store.get(50));
    }

    static void testBstAndAvl() {
        section("BstStore and AvlStore (FR-2.1)");
        BstStore<String> bst = new BstStore<String>();
        idStoreContractForBst(bst);
        AvlStore<String> avl = new AvlStore<String>();
        testStoreContract("AVL", avl);
        check("AVL remains balanced after contract test", avl.isValidAvl());

        bst = new BstStore<String>();
        
        int[] values = {8, 3, 10, 1, 6, 14, 4, 7, 13};
        for (int value : values) bst.put(value, "v" + value);
        int[] keys = bst.keys();
        boolean sorted = true;
        for (int i = 1; i < keys.length; i++) if (keys[i - 1] >= keys[i]) sorted = false;
        check("BST keys are in ascending order", sorted);
        check("BST ordering rule is valid", bst.isValidBst());
        checkEq("BST textbook tree height", 4, bst.height());
        bst.remove(3); bst.remove(8); bst.remove(14);
        check("BST remains valid after removals", bst.isValidBst());
        checkEq("BST size after removals", 6, bst.size());

        AvlStore<String> rr = new AvlStore<String>();
        rr.put(10, "a"); rr.put(20, "b"); rr.put(30, "c");
        AvlStore<String> ll = new AvlStore<String>();
        ll.put(30, "a"); ll.put(20, "b"); ll.put(10, "c");
        AvlStore<String> lr = new AvlStore<String>();
        lr.put(30, "a"); lr.put(10, "b"); lr.put(20, "c");
        AvlStore<String> rl = new AvlStore<String>();
        rl.put(10, "a"); rl.put(30, "b"); rl.put(20, "c");
        check("all four AVL rotation cases produce height 2",
                rr.height() == 2 && ll.height() == 2 && lr.height() == 2 && rl.height() == 2);
        check("all four rotation cases remain valid",
                rr.isValidAvl() && ll.isValidAvl() && lr.isValidAvl() && rl.isValidAvl());

        AvlStore<Integer> range = new AvlStore<Integer>();
        for (int i = 1; i <= 15; i++) range.put(i, i);
        Object[] middle = range.valuesInRange(4, 9);
        checkEq("AVL range 4..9 returns six values", 6, middle.length);
        boolean rangeSorted = true;
        for (int i = 0; i < middle.length; i++)
            if (!Integer.valueOf(4 + i).equals(middle[i])) rangeSorted = false;
        check("AVL range result is ascending and exact", rangeSorted);
        checkEq("empty AVL range", 0, range.valuesInRange(100, 200).length);
        checkEq("reversed AVL range", 0, range.valuesInRange(9, 4).length);

        BstStore<Integer> chain = new BstStore<Integer>();
        AvlStore<Integer> balanced = new AvlStore<Integer>();
        for (int i = 1; i <= 1023; i++) { chain.put(i, i); balanced.put(i, i); }
        checkEq("sorted inserts degenerate a plain BST", 1023, chain.height());
        check("AVL remains logarithmic for sorted inserts", balanced.height() <= 14);
        check("AVL is valid after sorted inserts", balanced.isValidAvl());
    }

    static void idStoreContractForBst(BstStore<String> bst) {
        testStoreContract("BST", bst);
    }

    static void testRoster() {
        section("VehicleLinkedList (FR-2.2)");
        VehicleLinkedList roster = new VehicleLinkedList();
        checkEq("new roster is empty", 0, roster.size());
        check("find on empty roster is null", roster.find(1) == null);
        check("remove on empty roster is null", roster.remove(1) == null);
        check("no available van in empty roster", roster.findAvailable(Vehicle.Type.VAN) == null);

        Vehicle v1 = new Vehicle(1, Vehicle.Type.VAN, "Van A");
        Vehicle v2 = new Vehicle(2, Vehicle.Type.VAN, "Van B");
        Vehicle v3 = new Vehicle(3, Vehicle.Type.EMERGENCY, "Ambulance");
        Vehicle v4 = new Vehicle(4, Vehicle.Type.SECURITY, "Patrol");
        check("adds four vehicles", roster.add(v1) && roster.add(v2) && roster.add(v3) && roster.add(v4));
        check("duplicate vehicle id rejected", !roster.add(new Vehicle(2, Vehicle.Type.VAN, "Clone")));
        checkEq("roster size is four", 4, roster.size());
        check("find returns the same object", roster.find(3) == v3);
        check("forward traversal preserves insertion order",
                roster.toArray()[0] == v1 && roster.toArray()[3] == v4);
        check("backward traversal reverses insertion order",
                roster.toArray(true)[0] == v4 && roster.toArray(true)[3] == v1);
        check("oldest available van is selected", roster.findAvailable(Vehicle.Type.VAN) == v1);
        v1.setStatus(Vehicle.Status.BUSY);
        check("busy van is skipped", roster.findAvailable(Vehicle.Type.VAN) == v2);
        v2.setStatus(Vehicle.Status.MAINTENANCE);
        check("maintenance van is skipped", roster.findAvailable(Vehicle.Type.VAN) == null);
        check("other vehicle types remain available",
                roster.findAvailable(Vehicle.Type.EMERGENCY) == v3
                        && roster.findAvailable(Vehicle.Type.SECURITY) == v4);
        checkEq("counts busy vans", 1, roster.count(Vehicle.Type.VAN, Vehicle.Status.BUSY));
        check("middle removal returns vehicle", roster.remove(2) == v2);
        check("list remains linked after middle removal",
                roster.toArray().length == 3 && roster.toArray()[1] == v3);
        check("head removal works", roster.remove(1) == v1);
        check("tail removal works", roster.remove(4) == v4);
        check("last removal empties list", roster.remove(3) == v3 && roster.size() == 0);
        check("roster can be reused", roster.add(v1) && roster.find(1) == v1);
        boolean nullRejected = false;
        try { new VehicleLinkedList().add(null); }
        catch (IllegalArgumentException e) { nullRejected = true; }
        check("null vehicle is rejected", nullRejected);
    }

    static void testBuildingIndex() {
        section("BuildingIndex (FR-2.3)");
        BuildingIndex index = new BuildingIndex();
        checkEq("new index is empty", 0, index.size());
        check("lookup on empty index is null", index.get(1) == null);
        check("nearest on empty index is null", index.nearest(0, 0) == null);
        check("remove on empty index is null", index.remove(1) == null);

        Building library = new Building(10, "Library", 20, 30);
        Building lab = new Building(20, "Science Lab", 80, 25);
        Building gym = new Building(30, "Gym", 50, 90);
        Building dorm = new Building(40, "Dormitory", 10, 70);
        Building cafe = new Building(50, "Cafeteria", 55, 50);
        Building admin = new Building(60, "Administration", 25, 35);
        Building[] buildings = {library, lab, gym, dorm, cafe, admin};
        boolean allAdded = true;
        for (Building building : buildings) if (!index.add(building)) allAdded = false;
        check("six buildings added", allAdded && index.size() == 6);
        check("duplicate id rejected", !index.add(new Building(10, "Copy", 1, 1)));
        check("duplicate position rejected", !index.add(new Building(99, "Same spot", 20, 30)));
        check("lookup by id", index.get(40) == dorm && index.get(99) == null);
        check("lookup by position", index.findAt(55, 50) == cafe && index.findAt(0, 0) == null);

        Building[] idRange = index.rangeById(20, 50);
        check("id range returns buildings in id order",
                idRange.length == 4 && idRange[0] == lab && idRange[1] == gym
                        && idRange[2] == dorm && idRange[3] == cafe);
        checkEq("id range with no match", 0, index.rangeById(61, 100).length);
        checkEq("id range accepts reversed bounds", 4, index.rangeById(50, 20).length);
        Building[] area = index.rangeByArea(0, 0, 60, 60);
        check("area query returns buildings inside rectangle",
                area.length == 3 && area[0] == library && area[1] == cafe && area[2] == admin);
        checkEq("area query accepts reversed corners", 3, index.rangeByArea(60, 60, 0, 0).length);
        checkEq("area query includes borders", 1, index.rangeByArea(20, 30, 20, 30).length);
        check("nearest to (24,33) is Administration", index.nearest(24, 33) == admin);
        check("nearest to (90,20) is Science Lab", index.nearest(90, 20) == lab);
        check("nearest to own coordinates is the same building", index.nearest(50, 90) == gym);
        check("toArray is ascending by id", index.toArray()[0] == library && index.toArray()[5] == admin);
        check("remove deletes from both indexes",
                index.remove(50) == cafe && index.get(50) == null && index.findAt(55, 50) == null);
        check("position can be reused after removal",
                index.add(new Building(51, "New Cafe", 55, 50)) && index.findAt(55, 50) != null);
        check("id tree remains balanced", index.idTreeIsBalanced());
    }

    static CampusContext realContext(boolean useAvl) {
        IdStore<Student> students = useAvl ? new AvlStore<Student>() : new BstStore<Student>();
        IdStore<Package> packages = useAvl ? new AvlStore<Package>() : new BstStore<Package>();
        return new CampusContext(students, packages, new VehicleLinkedList(),
                new LinkedQueue<RoutineRequest>(), new EmergencyHeap());
    }

    static void testIntegrationWithCommands() {
        section("Integration with command / undo / redo layer");
        for (int pass = 0; pass < 2; pass++) {
            boolean useAvl = pass == 1;
            String tag = useAvl ? "AVL" : "BST";
            CampusContext ctx = realContext(useAvl);
            ctx.history.run(new AddStudentCommand(ctx, 101, "Aysel Mammadova"));
            ctx.history.run(new AddStudentCommand(ctx, 102, "Murad Aliyev"));
            check(tag + ": students stored", ctx.students.size() == 2
                    && "Murad Aliyev".equals(ctx.students.get(102).getName()));
            check(tag + ": duplicate student rejected",
                    ctx.history.run(new AddStudentCommand(ctx, 101, "Duplicate")).startsWith("ERROR"));
            ctx.history.undo();
            check(tag + ": undo removes student", ctx.students.get(102) == null);
            ctx.history.redo();
            check(tag + ": redo restores student", ctx.students.get(102) != null);

            ctx.history.run(new AddPackageCommand(ctx, 1, 5, 20, 4));
            ctx.history.run(new AddPackageCommand(ctx, 2, 12, 40, 9));
            ctx.history.run(new RemovePackageCommand(ctx, 1));
            check(tag + ": package removed", ctx.packages.get(1) == null);
            ctx.history.undo();
            check(tag + ": undo restores package", ctx.packages.get(1) != null);

            ctx.history.run(new AddVehicleCommand(ctx, 1, Vehicle.Type.VAN, "Van A"));
            ctx.history.run(new AddVehicleCommand(ctx, 2, Vehicle.Type.VAN, "Van B"));
            ctx.history.run(new AddVehicleCommand(ctx, 3, Vehicle.Type.EMERGENCY, "Ambulance"));
            ctx.history.run(new SubmitRequestCommand(ctx, 1));
            ctx.history.run(new SubmitRequestCommand(ctx, 2));
            ctx.history.run(new ProcessRequestCommand(ctx));
            check(tag + ": process uses oldest free van",
                    ctx.vehicles.find(1).getStatus() == Vehicle.Status.BUSY);
            ctx.history.undo();
            check(tag + ": undo process frees van",
                    ctx.vehicles.find(1).getStatus() == Vehicle.Status.AVAILABLE);
            ctx.history.run(new SetVehicleStatusCommand(ctx, 1, Vehicle.Status.MAINTENANCE));
            ctx.history.run(new ProcessRequestCommand(ctx));
            check(tag + ": maintenance van is skipped",
                    ctx.vehicles.find(2).getStatus() == Vehicle.Status.BUSY);
            ctx.history.run(new RemoveVehicleCommand(ctx, 3));
            check(tag + ": vehicle removed", ctx.vehicles.find(3) == null);
            ctx.history.undo();
            check(tag + ": undo restores vehicle", ctx.vehicles.find(3) != null);

            ctx.history.run(new SubmitEmergencyCommand(ctx, 1, "MEDICAL", 5, 100));
            ctx.history.run(new DispatchEmergencyCommand(ctx));
            check(tag + ": emergency dispatch uses emergency vehicle",
                    ctx.vehicles.find(3).getStatus() == Vehicle.Status.BUSY);
            ctx.history.undo();
            check(tag + ": undo dispatch frees responder",
                    ctx.vehicles.find(3).getStatus() == Vehicle.Status.AVAILABLE);
        }
    }
}
