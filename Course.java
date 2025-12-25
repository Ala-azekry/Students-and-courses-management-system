
package stdmanagement;


import java.util.ArrayList;
import java.util.List;

public class Course {
     private int courseId;
    private String name;
    private int credits;
    private Teacher teacher;
    private List<Student> students = new ArrayList<>();

    public Course(int courseId, String name, int credits) {
        this.courseId = courseId;
        this.name = name;
        this.credits = credits;
    }

    public int getCourseId() { return courseId; }
    public String getName() { return name; }
    public int getCredits() { return credits; }
    public Teacher getTeacher() { return teacher; }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public void addStudent(Student student) {
        if (!students.contains(student)) {
            students.add(student);
        }
    }

    public List<Student> getStudents() {
        return students;
    }
}
