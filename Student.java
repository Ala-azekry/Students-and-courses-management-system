
package stdmanagement;

import java.util.ArrayList;
import java.util.List;

public class Student extends Person {

    private int level;
    private List<Course> enrolledCourses = new ArrayList<>();

    public Student(int id, String firstName, String lastName,
                   String email, String nationalId, int level) {
        super(id, firstName, lastName, email, nationalId);
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void registerInCourse(Course course) {
        if (!enrolledCourses.contains(course)) {
            enrolledCourses.add(course);
            course.addStudent(this);
        }
    }

    public List<Course> getEnrolledCourses() {
        return enrolledCourses;
    }

    @Override
    public void viewProfile() {
        System.out.println("Student: " + getFullName()
                + " (ID: " + getId()
                + ", Level: " + level + ")");
    }
}
