package clede.model;

/** A student profile (FR-2.1). Shared class: agreed by all three team members. */
public class Student {
    private final int id;
    private final String name;

    public Student(int id, String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name must not be empty");
        }
        this.id = id;
        this.name = name.trim();
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() { return "Student[id=" + id + ", name=" + name + "]"; }
}
