package stdmanagement;


public abstract class Person {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String nationalId;

    public Person(int id, String firstName, String lastName, String email, String nationalId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.nationalId = nationalId;
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Abstract method - must be implemented by subclasses
    // Demonstrates abstraction and polymorphism
    public abstract void viewProfile();
}

