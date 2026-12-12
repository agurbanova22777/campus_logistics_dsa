package clede;

import clede.core.CampusContext;
import clede.ds.LinkedQueue;
import clede.model.Package;
import clede.model.Student;
import clede.stub.ArrayEmergencyQueue;
import clede.stub.ArrayIdStore;
import clede.stub.ListVehicleRoster;
import clede.ui.Console;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import clede.list.VehicleLinkedList;
import clede.tree.AvlStore;

/**
 * Program entry point (Aydan Gurbanova: "main program connecting everything").
 *
 * INTEGRATION POINT: this is the ONLY place that decides which implementation is used.
 * Week 2: replace the three stub lines below with the teammates' real classes, e.g.
 *     new BstStore<Student>()          instead of  new ArrayIdStore<Student>()
 *     new VehicleLinkedList()          instead of  new ListVehicleRoster()
 *     new EmergencyHeap()              instead of  new ArrayEmergencyQueue()
 *
 * Usage:  java -cp out clede.Main            interactive
 *         java -cp out clede.Main --echo < demo.txt   run a script and show the commands
 */
public class Main {
    public static void main(String[] args) throws IOException {
        boolean echo = args.length > 0 && args[0].equals("--echo");

        CampusContext ctx = new CampusContext(
                new AvlStore<Student>(),        // Ikram Hasanli: BST / AVL of students
                new AvlStore<Package>(),        // Ikram Hasanli: BST / AVL of packages
                new VehicleLinkedList(),            // Ikram Hasanli: linked-list vehicle roster
                new LinkedQueue<Package>(),         // Aydan Gurbanova: FIFO queue (this module)
                new ArrayEmergencyQueue());         // Nargiz Aliyeva: heap priority queue

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        new Console(ctx, in, System.out, echo).run();
    }
}
