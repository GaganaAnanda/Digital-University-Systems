/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UI.FacultyRole;

import Model.*;
import Model.User.UserAccount;
import Model.accesscontrol.ConfigureJTable;
import javax.swing.JPanel;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Tuition Insights Panel - Shows actual enrollment and tuition data
 * Calculates from ConfigureJTable enrollment and financial records
 */
public class TutionInsightsJPanel extends javax.swing.JPanel {
    private JPanel workArea;
    private UserAccount userAccount;
    private Faculty faculty;
    private Map<String, TuitionData> courseTuitionMap; 
    private static final double TUITION_PER_CREDIT = 1500.0;
    
    // Inner class to hold calculated tuition data
    private class TuitionData {
        CourseOffering courseOffering;
        int totalStudents;
        double totalTuitionCollected;
        
        public TuitionData(CourseOffering courseOffering) {
            this.courseOffering = courseOffering;
            calculateActualData();
        }
        
        /**
         * Calculate actual enrolled students and collected tuition from ConfigureJTable
         */
        private void calculateActualData() {
            String courseID = courseOffering.getCourse().getCourseID();
            String semester = courseOffering.getSemester();
            int credits = courseOffering.getCourse().getCredits();
            
            // Count ACTUAL enrolled students from ConfigureJTable.enrollmentList
            this.totalStudents = (int) ConfigureJTable.enrollmentList.stream()
                .filter(e -> e.getCourseOffering().getCourse().getCourseID().equals(courseID) &&
                           e.getCourseOffering().getSemester().equals(semester) &&
                           e.isActive())
                .count();
            
            // Calculate tuition: BILLED amount (what students owe for THIS course)
            // Each enrolled student owes: credits × $1500
            this.totalTuitionCollected = totalStudents * credits * TUITION_PER_CREDIT;
            
            System.out.println("DEBUG TuitionInsights: " + courseID + " (" + semester + ")");
            System.out.println("  - Course Credits: " + credits);
            System.out.println("  - Total Students Enrolled: " + totalStudents);
            System.out.println("  - Tuition per student: $" + (credits * TUITION_PER_CREDIT));
            System.out.println("  - Total Tuition Billed: $" + totalTuitionCollected);
        }
    }
    
    public TutionInsightsJPanel(JPanel workArea, UserAccount userAccount) {
        this.workArea = workArea;
        this.userAccount = userAccount;
        this.faculty = (Faculty) userAccount.getProfile();
        initComponents();
        
        // Make text fields read-only
        txtTotalStudents.setEditable(false);
        txtTotalFee.setEditable(false);
        
        initializeLiveData();
        populateCourseDropdown();
        
        // Add listener
        cmbSelectCourse.addActionListener(e -> displayTuitionInsights());
    }
    
    /**
     * Initializes tuition insights by pulling live data from ConfigureJTable
     */
    private void initializeLiveData() {
        courseTuitionMap = new HashMap<>();
        int facultyUNID = faculty.getPerson().getUNID();
        
        System.out.println("DEBUG: Loading tuition data for faculty UNID: " + facultyUNID);
        
        // Filter courses assigned to this faculty
        List<CourseOffering> facultyCourses = ConfigureJTable.courseOfferingList.stream()
            .filter(o -> o.getFaculty() != null && 
                        o.getFaculty().getPerson().getUNID() == facultyUNID)
            .collect(Collectors.toList());
        
        System.out.println("DEBUG: Found " + facultyCourses.size() + " courses for this faculty");
        
        for (CourseOffering offering : facultyCourses) {
            TuitionData tuitionData = new TuitionData(offering);
            String courseKey = offering.getCourseID() + " - " + offering.getCourseName();
            courseTuitionMap.put(courseKey, tuitionData);
        }
    }

    /**
     * Populate course dropdown
     */
    private void populateCourseDropdown() {
        cmbSelectCourse.removeAllItems();
        cmbSelectCourse.addItem("-- Select Course --");
        
        if (courseTuitionMap.isEmpty()) {
            System.out.println("WARNING: No courses found for this faculty!");
            cmbSelectCourse.addItem("No courses assigned");
            return;
        }
        
        // Populate dropdown with faculty's courses
        for (String courseName : courseTuitionMap.keySet()) {
            cmbSelectCourse.addItem(courseName);
            System.out.println("DEBUG: Added course to dropdown: " + courseName);
        }
    }

    /**
     * Display tuition insights for selected course
     */
    private void displayTuitionInsights() {
        String selectedCourse = (String) cmbSelectCourse.getSelectedItem();
        
        if (selectedCourse == null || selectedCourse.equals("-- Select Course --") || 
            selectedCourse.equals("No courses assigned")) {
            clearFields();
            return;
        }
        
        TuitionData tuitionData = courseTuitionMap.get(selectedCourse);
        
        if (tuitionData != null) {
            System.out.println("DEBUG: Displaying data for: " + selectedCourse);
            System.out.println("  Students: " + tuitionData.totalStudents);
            System.out.println("  Tuition: $" + tuitionData.totalTuitionCollected);
            
            // Display total number of students
            txtTotalStudents.setText(String.valueOf(tuitionData.totalStudents));
            
            // Display total tuition fee collected
            txtTotalFee.setText(String.format("$%,.2f", tuitionData.totalTuitionCollected));
        } else {
            System.out.println("ERROR: No data found for course: " + selectedCourse);
            clearFields();
        }
    }

    /**
     * Clear all fields
     */
    private void clearFields() {
        txtTotalStudents.setText("");
        txtTotalFee.setText("");
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtTotalFee = new javax.swing.JTextField();
        cmbSelectCourse = new javax.swing.JComboBox<>();
        lblInsights = new javax.swing.JLabel();
        txtTotalStudents = new javax.swing.JTextField();
        lblSelectCourse = new javax.swing.JLabel();
        lblTotalStudents = new javax.swing.JLabel();
        lblTotalFee = new javax.swing.JLabel();

        setBackground(new java.awt.Color(204, 255, 204));

        lblInsights.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblInsights.setText("Tution/Enrollment Insights");

        txtTotalStudents.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalStudentsActionPerformed(evt);
            }
        });

        lblSelectCourse.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSelectCourse.setText("Select Course :");

        lblTotalStudents.setText("Total Number of Students");

        lblTotalFee.setText("Total Tuition Fee Collected");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(153, 153, 153)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblInsights)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblSelectCourse)
                            .addGap(41, 41, 41)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txtTotalStudents)
                                .addComponent(cmbSelectCourse, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtTotalFee))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblTotalStudents)
                            .addComponent(lblTotalFee))
                        .addGap(113, 113, 113)))
                .addContainerGap(195, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(lblInsights)
                .addGap(45, 45, 45)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSelectCourse)
                    .addComponent(cmbSelectCourse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalStudents)
                    .addComponent(txtTotalStudents, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalFee)
                    .addComponent(txtTotalFee, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(240, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtTotalStudentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalStudentsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalStudentsActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cmbSelectCourse;
    private javax.swing.JLabel lblInsights;
    private javax.swing.JLabel lblSelectCourse;
    private javax.swing.JLabel lblTotalFee;
    private javax.swing.JLabel lblTotalStudents;
    private javax.swing.JTextField txtTotalFee;
    private javax.swing.JTextField txtTotalStudents;
    // End of variables declaration//GEN-END:variables
}
