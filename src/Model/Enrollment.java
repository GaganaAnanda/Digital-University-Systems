package Model;

import Model.accesscontrol.ConfigureJTable;

/**
 * Updated Enrollment class with individual score tracking
 */
public class Enrollment {
    private Student student;
    private CourseOffering courseOffering;
    private String grade;
    private boolean isActive;
    private boolean isCompleted;
    
    // NEW: Store individual scores for persistent grade tracking
    private double assignmentScore;
    private double midtermScore;
    private double finalExamScore;

    public Enrollment(Student student, CourseOffering courseOffering) {
        this.student = student;
        this.courseOffering = courseOffering;
        this.isActive = true;
        this.grade = "N/A";
        this.isCompleted = false;
        this.assignmentScore = 0.0;
        this.midtermScore = 0.0;
        this.finalExamScore = 0.0;
    }

    // Getters
    public Student getStudent() { return student; }
    public CourseOffering getCourseOffering() { return courseOffering; }
    public boolean isActive() { return isActive; }
    public String getGrade() { return grade; }
    public boolean isCompleted() { return isCompleted; }
    public double getAssignmentScore() { return assignmentScore; }
    public double getMidtermScore() { return midtermScore; }
    public double getFinalExamScore() { return finalExamScore; }
    
    // Setters
    public void setActive(boolean active) { this.isActive = active; }
    public void setCompleted(boolean completed) { this.isCompleted = completed; }
    
    public void setGrade(String grade) { 
        this.grade = grade;
        if (grade != null && !grade.equals("N/A")) {
            this.isCompleted = true;
        }
    }
    
    // NEW: Setters for individual scores
    public void setAssignmentScore(double score) { this.assignmentScore = score; }
    public void setMidtermScore(double score) { this.midtermScore = score; }
    public void setFinalExamScore(double score) { this.finalExamScore = score; }
    
    // Convenience method to set all scores at once
    public void setScores(double assignment, double midterm, double finalExam) {
        this.assignmentScore = assignment;
        this.midtermScore = midterm;
        this.finalExamScore = finalExam;
    }
    
    public String getEnrollmentStatus() { 
        return isActive ? "Enrolled" : "Dropped"; 
    }

    public double getCurrentActiveCredits(Student student, String semester) {
        if (student == null) return 0.0;

        return ConfigureJTable.enrollmentList.stream()
                .filter(e -> e.getStudent().getPerson().getUNID() == student.getPerson().getUNID())
                .filter(Enrollment::isActive)
                .filter(e -> e.getCourseOffering().getSemester().equals(semester))
                .mapToDouble(e -> e.getCourseOffering().getCourse().getCredits())
                .sum();
    }

    public boolean dropStudent(Enrollment enrollment) {
        if (enrollment == null || !enrollment.isActive()) return false;

        CourseOffering offering = enrollment.getCourseOffering();
        Student student = enrollment.getStudent();

        enrollment.setActive(false);
        offering.decrementEnrolledCount();

        double courseCredits = offering.getCourse().getCredits();
        student.setCreditsCompleted(student.getCreditsCompleted() - courseCredits);

        return true;
    }
}