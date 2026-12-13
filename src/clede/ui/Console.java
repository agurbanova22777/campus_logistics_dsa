package clede.ui;

import clede.cmd.AddPackageCommand;
import clede.cmd.AddStudentCommand;
import clede.cmd.RemoveStudentCommand;
import clede.cmd.AddBuildingCommand;
import clede.cmd.AddVehicleCommand;
import clede.cmd.DispatchEmergencyCommand;
import clede.cmd.ProcessRequestCommand;
import clede.cmd.RemoveBuildingCommand;
import clede.cmd.RemovePackageCommand;
import clede.cmd.RemoveVehicleCommand;
import clede.cmd.SetVehicleStatusCommand;
import clede.cmd.SubmitEmergencyCommand;
import clede.cmd.SubmitRequestCommand;
import clede.cmd.SubmitServiceCommand;
import clede.cmd.ConfigureVehicleCommand;
import clede.cmd.LoadVanCommand;
import clede.cmd.ScheduleCommand;
import clede.cmd.RouteCommand;
import clede.cmd.RoadCommand;
import clede.model.ServiceWindow;
import clede.model.Route;
import clede.core.CampusContext;
import clede.core.CommandException;
import clede.ds.AuditEntry;
import clede.ds.AuditLog;
import clede.model.Building;
import clede.model.EmergencyEvent;
import clede.model.Package;
import clede.model.Student;
import clede.model.Vehicle;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Interactive command-line interface (FR-1.1).
 * handle(String) turns one text line into an action and returns the text to show,
 * so the whole interface can be unit tested without a keyboard.
 */
public class Console {
    public static final String HELP =
            "Commands (ids are whole numbers):\n"
          + "  student add <id> <name...>            student find|remove <id>\n"
          + "  package add <id> <kg> <litres> <priority 1-10>\n"
          + "  package find <id>                     package remove <id>\n"
          + "  vehicle add <id> <VAN|SECURITY|EMERGENCY> <name...>\n"
          + "  vehicle find <id>   vehicle remove <id>   vehicle list\n"
          + "  vehicle status <id> <AVAILABLE|BUSY|MAINTENANCE>\n"
          + "  building add <id> <x> <y> <name...>   building find <id>   building remove <id>\n"
          + "  building at <x> <y>                   building near <x> <y>   (closest building)\n"
          + "  building range <idFrom> <idTo>        building area <x1> <y1> <x2> <y2>   building list\n"
          + "  request <packageId>                   put a package in the routine FIFO queue\n"
          + "  process                               serve the front of the routine queue with a van\n"
          + "  queue                                 show the routine queue\n"
          + "  emergency <id> <type> <urgency 1-5> <distance 0-999>\n"
          + "  dispatch                              serve the most urgent emergency (preempts routine work)\n"
          + "  emergencies                           show waiting emergencies\n"
          + "  undo | redo | history\n"
          + "  log [reverse]                         show the audit trail\n"
          + "  service <id> <description...>          queue a maintenance or patrol job\n"
          + "  vehicle location <id> <buildingId>    vehicle capacity <id> <kg 1-200> <L 1-200>\n"
          + "  window <vehicleId> <windowId> <startMinute> <endMinute>\n"
          + "  schedule <vehicleId>                  assign maximum non-overlapping windows\n"
          + "  load <vanId> <packageId...>            optimize pending parcels by weight AND volume\n"
          + "  road set <from> <to> <minutes>         road block|open|remove <from> <to>\n"
          + "  route <from> <to>                     shortest-path query\n"
          + "  route vehicle <vehicleId> <destination>    reroute <vehicleId>\n"
          + "  emergency <id> <type> <urgency> <distance> [buildingId]\n"
          + "  vehicle status <id> AVAILABLE         completes its active job\n"
          + "  help | exit";

    private final CampusContext ctx;
    private final BufferedReader in;
    private final PrintStream out;
    private final boolean echo;
    private boolean running = true;

    public Console(CampusContext ctx, BufferedReader in, PrintStream out, boolean echo) {
        this.ctx = ctx;
        this.in = in;
        this.out = out;
        this.echo = echo;
    }

    /** Main read-eval-print loop. */
    public void run() throws IOException {
        out.println("=== Campus Logistics & Emergency Dispatch Engine (CLEDE) ===");
        out.println("Type 'help' for the list of commands.");
        while (running) {
            out.print("clede> ");
            out.flush();
            String line = in.readLine();
            if (line == null) break;                  // end of input (Ctrl+D or end of a script file)
            if (echo) out.println(line);
            String reply = handle(line);
            if (!reply.isEmpty()) out.println(reply);
        }
        out.println("Goodbye.");
    }

    public boolean isRunning() { return running; }

    /** Executes one line and returns the text to print. Never throws for bad user input. */
    public String handle(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) return "";
        String[] t = trimmed.split("\\s+");
        try {
            return dispatch(t);
        } catch (CommandException e) {
            ctx.log.append(AuditLog.Type.ERROR, "Rejected input '" + trimmed + "': " + e.getMessage());
            return "ERROR: " + e.getMessage();
        } catch (IllegalArgumentException e) {      // thrown by model constructors, e.g. priority out of range
            ctx.log.append(AuditLog.Type.ERROR, "Rejected input '" + trimmed + "': " + e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }

    // ------------------------------------------------------------------ dispatching

    private String dispatch(String[] t) throws CommandException {
        String cmd = t[0].toLowerCase();
        switch (cmd) {
            case "help":        return HELP;
            case "exit":
            case "quit":        running = false; return "Shutting down.";
            case "student":     return student(t);
            case "package":     return pkg(t);
            case "vehicle":     return vehicle(t);
            case "building":    return building(t);
            case "request":
                need(t, 2, "request <packageId>");
                return ctx.history.run(new SubmitRequestCommand(ctx, num(t[1], "packageId")));
            case "service":
                need(t, 3, "service <id> <description...>");
                return ctx.history.run(new SubmitServiceCommand(ctx, num(t[1], "id"), join(t, 2)));
            case "window":
                need(t, 5, "window <vehicleId> <windowId> <start> <end>");
                return ctx.history.run(new ScheduleCommand(ctx, num(t[1], "vehicleId"),
                        new ServiceWindow(num(t[2], "windowId"), num(t[3], "start"), num(t[4], "end"))));
            case "schedule":
                need(t, 2, "schedule <vehicleId>");
                return ctx.history.run(new ScheduleCommand(ctx, num(t[1], "vehicleId"), null));
            case "load":
                need(t, 3, "load <vanId> <packageId...>");
                int[] ids = new int[t.length - 2];
                for (int i = 2; i < t.length; i++) ids[i - 2] = num(t[i], "packageId");
                return ctx.history.run(new LoadVanCommand(ctx, num(t[1], "vanId"), ids));
            case "road":
                need(t, 4, "road set|block|open|remove <from> <to> [minutes]");
                String action = t[1].toLowerCase();
                if (action.equals("set")) need(t, 5, "road set <from> <to> <minutes>");
                return ctx.history.run(new RoadCommand(ctx, action, num(t[2], "from"), num(t[3], "to"),
                        action.equals("set") ? num(t[4], "minutes") : 0));
            case "route":
                need(t, 3, "route <from> <to> | route vehicle <vehicleId> <destination>");
                if (t[1].equalsIgnoreCase("vehicle")) {
                    need(t, 4, "route vehicle <vehicleId> <destination>");
                    return ctx.history.run(new RouteCommand(ctx, num(t[2], "vehicleId"), num(t[3], "destination")));
                }
                Route route = ctx.graph.shortest(ctx.buildings.toArray(), num(t[1], "from"), num(t[2], "to"));
                return route == null ? "UNREACHABLE: no open route" : route.toString();
            case "reroute":
                need(t, 2, "reroute <vehicleId>");
                return ctx.history.run(new RouteCommand(ctx, num(t[1], "vehicleId"), null));
            case "process":     return ctx.history.run(new ProcessRequestCommand(ctx));
            case "queue":       return showQueue();
            case "emergency":
                need(t, 5, "emergency <id> <type> <urgency 1-5> <distance 0-999>");
                return ctx.history.run(new SubmitEmergencyCommand(ctx, num(t[1], "id"), t[2],
                        num(t[3], "urgency"), num(t[4], "distance"), t.length > 5 ? num(t[5], "buildingId") : null));
            case "dispatch":    return ctx.history.run(new DispatchEmergencyCommand(ctx));
            case "emergencies": return showEmergencies();
            case "undo":        return ctx.history.undo();
            case "redo":        return ctx.history.redo();
            case "history":     return showHistory();
            case "log":         return showLog(t.length > 1 && t[1].equalsIgnoreCase("reverse"));
            default:
                throw new CommandException("Unknown command '" + t[0] + "'. Type 'help'.");
        }
    }

    private String student(String[] t) throws CommandException {
        need(t, 2, "student add <id> <name...> | student find <id>");
        switch (t[1].toLowerCase()) {
            case "remove":
                need(t, 3, "student remove <id>");
                return ctx.history.run(new RemoveStudentCommand(ctx, num(t[2], "id")));
            case "add":
                need(t, 4, "student add <id> <name...>");
                return ctx.history.run(new AddStudentCommand(ctx, num(t[2], "id"), join(t, 3)));
            case "find":
                need(t, 3, "student find <id>");
                int id = num(t[2], "id");
                Student s = ctx.students.get(id);
                return s == null ? "No student with id " + id : s.toString();
            default:
                throw new CommandException("Unknown student sub-command '" + t[1] + "'");
        }
    }

    private String pkg(String[] t) throws CommandException {
        need(t, 2, "package add|find|remove ...");
        switch (t[1].toLowerCase()) {
            case "add":
                need(t, 6, "package add <id> <kg> <litres> <priority 1-10>");
                return ctx.history.run(new AddPackageCommand(ctx, num(t[2], "id"), num(t[3], "weight"),
                        num(t[4], "volume"), num(t[5], "priority")));
            case "find":
                need(t, 3, "package find <id>");
                int id = num(t[2], "id");
                Package p = ctx.packages.get(id);
                return p == null ? "No package with id " + id : p.toString();
            case "remove":
                need(t, 3, "package remove <id>");
                return ctx.history.run(new RemovePackageCommand(ctx, num(t[2], "id")));
            default:
                throw new CommandException("Unknown package sub-command '" + t[1] + "'");
        }
    }

    private String vehicle(String[] t) throws CommandException {
        need(t, 2, "vehicle add|find|remove|status|list ...");
        switch (t[1].toLowerCase()) {
            case "location":
                need(t, 4, "vehicle location <id> <buildingId>");
                return ctx.history.run(new ConfigureVehicleCommand(ctx, num(t[2], "id"), num(t[3], "buildingId"), 0, true));
            case "capacity":
                need(t, 5, "vehicle capacity <id> <kg> <litres>");
                return ctx.history.run(new ConfigureVehicleCommand(ctx, num(t[2], "id"), num(t[3], "weight"), num(t[4], "volume"), false));
            case "add":
                need(t, 5, "vehicle add <id> <VAN|SECURITY|EMERGENCY> <name...>");
                Vehicle.Type type;
                try {
                    type = Vehicle.Type.valueOf(t[3].toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new CommandException("Vehicle type must be VAN, SECURITY or EMERGENCY, got '" + t[3] + "'");
                }
                return ctx.history.run(new AddVehicleCommand(ctx, num(t[2], "id"), type, join(t, 4)));
            case "remove":
                need(t, 3, "vehicle remove <id>");
                return ctx.history.run(new RemoveVehicleCommand(ctx, num(t[2], "id")));
            case "status":
                need(t, 4, "vehicle status <id> <AVAILABLE|BUSY|MAINTENANCE>");
                Vehicle.Status st;
                try {
                    st = Vehicle.Status.valueOf(t[3].toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new CommandException("Status must be AVAILABLE, BUSY or MAINTENANCE, got '" + t[3] + "'");
                }
                return ctx.history.run(new SetVehicleStatusCommand(ctx, num(t[2], "id"), st));
            case "find":
                need(t, 3, "vehicle find <id>");
                int id = num(t[2], "id");
                Vehicle v = ctx.vehicles.find(id);
                return v == null ? "No vehicle with id " + id : v.toString();
            case "list":
                return showVehicles();
            default:
                throw new CommandException("Unknown vehicle sub-command '" + t[1] + "'");
        }
    }

    private String building(String[] t) throws CommandException {
        need(t, 2, "building add|find|remove|at|near|range|area|list ...");
        switch (t[1].toLowerCase()) {
            case "add":
                need(t, 6, "building add <id> <x> <y> <name...>");
                return ctx.history.run(new AddBuildingCommand(ctx, num(t[2], "id"), num(t[3], "x"),
                        num(t[4], "y"), join(t, 5)));
            case "remove":
                need(t, 3, "building remove <id>");
                return ctx.history.run(new RemoveBuildingCommand(ctx, num(t[2], "id")));
            case "find": {
                need(t, 3, "building find <id>");
                int id = num(t[2], "id");
                Building b = ctx.buildings.get(id);
                return b == null ? "No building with id " + id : b.toString();
            }
            case "at": {
                need(t, 4, "building at <x> <y>");
                int x = num(t[2], "x"), y = num(t[3], "y");
                Building b = ctx.buildings.findAt(x, y);
                return b == null ? "No building at (" + x + "," + y + ")" : b.toString();
            }
            case "near": {
                need(t, 4, "building near <x> <y>");
                Building b = ctx.buildings.nearest(num(t[2], "x"), num(t[3], "y"));
                return b == null ? "No buildings registered." : "Nearest: " + b;
            }
            case "range":
                need(t, 4, "building range <idFrom> <idTo>");
                int from = num(t[2], "idFrom"), to = num(t[3], "idTo");
                return showBuildings("Buildings with ID " + Math.min(from, to) + ".." + Math.max(from, to),
                        ctx.buildings.rangeById(from, to));
            case "area":
                need(t, 6, "building area <x1> <y1> <x2> <y2>");
                int x1 = num(t[2], "x1"), y1 = num(t[3], "y1"), x2 = num(t[4], "x2"), y2 = num(t[5], "y2");
                return showBuildings("Buildings inside (" + Math.min(x1, x2) + "," + Math.min(y1, y2) + ")-("
                        + Math.max(x1, x2) + "," + Math.max(y1, y2) + ")", ctx.buildings.rangeByArea(x1, y1, x2, y2));
            case "list":
                return showBuildings("All buildings", ctx.buildings.toArray());
            default:
                throw new CommandException("Unknown building sub-command '" + t[1] + "'");
        }
    }

    private String showBuildings(String title, Building[] found) {
        if (found.length == 0) {
            return title + ": none found.";
        }
        StringBuilder sb = new StringBuilder(title + " (" + found.length + "):");
        for (int i = 0; i < found.length; i++) {
            sb.append("\n  ").append(found[i]);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ displays

    private String showQueue() {
        if (ctx.routineQueue.isEmpty()) return "Routine queue is empty.";
        StringBuilder sb = new StringBuilder("Routine queue (front first), " + ctx.routineQueue.size() + " waiting:");
        for (int i = 0; i < ctx.routineQueue.size(); i++) {
            sb.append("\n  ").append(i + 1).append(". ").append(ctx.routineQueue.get(i));
        }
        return sb.toString();
    }

    private String showEmergencies() {
        if (ctx.emergencies.isEmpty()) return "No emergencies waiting.";
        StringBuilder sb = new StringBuilder(ctx.emergencies.size() + " emergencies waiting. Next to serve: "
                + ctx.emergencies.peek());
        EmergencyEvent[] all = ctx.emergencies.toArray();
        for (int i = 0; i < all.length; i++) sb.append("\n  ").append(all[i]);
        return sb.toString();
    }

    private String showVehicles() {
        Vehicle[] all = ctx.vehicles.toArray();
        if (all.length == 0) return "No vehicles registered.";
        StringBuilder sb = new StringBuilder(all.length + " vehicles:");
        for (int i = 0; i < all.length; i++) sb.append("\n  ").append(all[i]);
        return sb.toString();
    }

    private String showHistory() {
        String u = ctx.history.nextUndoDescription();
        String r = ctx.history.nextRedoDescription();
        return "Undo stack: " + ctx.history.undoSize() + " (next undo: " + (u == null ? "-" : u) + ")\n"
             + "Redo stack: " + ctx.history.redoSize() + " (next redo: " + (r == null ? "-" : r) + ")";
    }

    private String showLog(boolean newestFirst) {
        AuditEntry[] entries = ctx.log.toArray(newestFirst);
        if (entries.length == 0) return "Audit log is empty.";
        StringBuilder sb = new StringBuilder("Audit log (" + (newestFirst ? "newest" : "oldest") + " first), "
                + entries.length + " entries:");
        for (int i = 0; i < entries.length; i++) sb.append("\n  ").append(entries[i]);
        return sb.toString();
    }

    // ------------------------------------------------------------------ helpers

    private static void need(String[] t, int count, String usage) throws CommandException {
        if (t.length < count) throw new CommandException("Usage: " + usage);
    }

    private static int num(String text, String field) throws CommandException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new CommandException(field + " must be a whole number, got '" + text + "'");
        }
    }

    /** Joins t[from..] with single spaces (for names that contain spaces). */
    private static String join(String[] t, int from) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < t.length; i++) {
            if (i > from) sb.append(' ');
            sb.append(t[i]);
        }
        return sb.toString();
    }
}
