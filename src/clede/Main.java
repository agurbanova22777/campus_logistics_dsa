package clede;

import clede.core.CampusContext;
import clede.ds.LinkedQueue;
import clede.list.VehicleLinkedList;
import clede.model.Package;
import clede.model.Student;
import clede.stub.ArrayEmergencyQueue;
import clede.tree.AvlStore;
import clede.ui.Console;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Program entry point (Aydan Gurbanova: "main program connecting everything").
 *
 * INTEGRATION POINT: this is the ONLY place that decides which implementation is used.
 *   students, packages  -> AvlStore (Ikram Hasanli, balanced tree; BstStore is the plain BST alternative)
 *   vehicles            -> VehicleLinkedList (Ikram Hasanli)
 *   routine queue       -> LinkedQueue (Aydan Gurbanova)
 *   emergencies         -> ArrayEmergencyQueue is STILL A STAND-IN. When Nargiz Aliyeva's heap is merged,
 *                          replace that one line with her class (it must implement EmergencyQueue).
 * The building index (Ikram Hasanli) is created inside CampusContext.
 *
 * Usage:  java -cp out clede.Main            interactive
 *         java -cp out clede.Main --echo < demo.txt   run a script and show the commands
 */
public class Main {
    public static void main(String[] args) throws IOException {
        boolean echo = args.length > 0 && args[0].equals("--echo");

        CampusContext ctx = new CampusContext(
                new AvlStore<Student>(),            // Ikram Hasanli: balanced tree of students
                new AvlStore<Package>(),            // Ikram Hasanli: balanced tree of packages
                new VehicleLinkedList(),            // Ikram Hasanli: linked-list vehicle roster
                new LinkedQueue<Package>(),         // Aydan Gurbanova: FIFO queue
                new ArrayEmergencyQueue());         // STAND-IN until Nargiz Aliyeva's heap is merged

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        new Console(ctx, in, System.out, echo).run();
    }
}
