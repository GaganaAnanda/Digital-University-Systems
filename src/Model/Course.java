/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author jayan
 */
public class Course {
    private String courseID;
    private String name;
    private int credits;
    private String description; // The description field is present

    // *** FIX 1: Updated Constructor to initialize description ***
    public Course(String courseID, String name, int credits, String description) {
        this.courseID = courseID;
        this.name = name;
        this.credits = credits;
        this.description = description; // Initialize description
    }
    
    // Original Constructor (Kept for compatibility, but initializes description to null)
    public Course(String courseID, String name, int credits) {
        this.courseID = courseID;
        this.name = name;
        this.credits = credits;
        this.description = ""; // Initialize description to empty string or null
    }


    // Getters (All are correct)
    public String getCourseID() {
        return courseID;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    public String getDescription() {
        return description;
    }

    // *** FIX 2: Correctly implement setName() (for Title) ***
    public void setName(String newTitle) {
        this.name = newTitle;
    }

    // *** FIX 3: Add setter for Description ***
    public void setDescription(String description) {
        this.description = description;
    }

    public void setCourseID(String courseID) {
        this.courseID = courseID;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }
}
