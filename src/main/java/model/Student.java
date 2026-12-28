package model;

public class Student {
    private int id;
    private String name;
    private String email;
    private String password;
    private String role = "student";
    private String education = "";
    private String interests = "";
    private String careerGoals = "";
    private boolean active = true;
    public Student() { }
    public Student(int id, String name, String email, String password) { this.id=id; this.name=name; this.email=email; this.password=password; }
    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public String getName() { return name; } public void setName(String name) { this.name=name; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email=email; }
    public String getPassword() { return password; } public void setPassword(String password) { this.password=password; }
    public String getRole() { return role; } public void setRole(String role) { this.role=role; }
    public String getEducation() { return education; } public void setEducation(String education) { this.education=education; }
    public String getInterests() { return interests; } public void setInterests(String interests) { this.interests=interests; }
    public String getCareerGoals() { return careerGoals; } public void setCareerGoals(String careerGoals) { this.careerGoals=careerGoals; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active=active; }
}
