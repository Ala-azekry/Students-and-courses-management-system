
package stdmanagement;



import java.util.ArrayList;
import java.util.List;

public class Teacher extends Person {

    private String specialization;
    private List<Course> taughtCourses = new ArrayList<>();

    public Teacher(int id, String firstName, String lastName,
                   String email, String nationalId, String specialization) {
        super(id, firstName, lastName, email, nationalId);
        this.specialization = specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void assignToCourse(Course course) {
        course.setTeacher(this);
        if (!taughtCourses.contains(course)) {
            taughtCourses.add(course);
        }
    }

    @Override
    public void viewProfile() {
        System.out.println("Teacher: " + getFullName()
                + " (ID: " + getId()
                + ", Specialization: " + specialization + ")");
    }
}
