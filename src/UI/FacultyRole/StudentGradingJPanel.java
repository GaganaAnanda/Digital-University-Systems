package UI.FacultyRole;

import Model.*;
import Model.User.UserAccount;
import Model.accesscontrol.ConfigureJTable;
import Model.accesscontrol.GradeCalculator;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Student Grading Panel - WITH PERSISTENT GRADE SAVING
 */
public class StudentGradingJPanel extends javax.swing.JPanel {
    private JPanel workArea;
    private UserAccount userAccount;
    private Faculty faculty;
    private List<CourseOffering> facultyCourses;
    private Map<String, List<StudentGradeData>> courseStudentsMap;
    private CourseOffering selectedCourseOffering;
    
    private class StudentGradeData {
        Student student;
        Enrollment enrollment;
        double assignmentScore;
        double midtermScore;
        double finalScore;
        double totalPercentage;
        String letterGrade;
        
        public StudentGradeData(Student student, Enrollment enrollment) {
            this.student = student;
            this.enrollment = enrollment;
            
            // LOAD SAVED SCORES from enrollment if they exist
            this.assignmentScore = enrollment.getAssignmentScore();
            this.midtermScore = enrollment.getMidtermScore();
            this.finalScore = enrollment.getFinalExamScore();
            this.letterGrade = enrollment.getGrade();
            
            // Recalculate total percentage if scores exist
            if (assignmentScore > 0 || midtermScore > 0 || finalScore > 0) {
                this.totalPercentage = GradeCalculator.calculateWeightedTotal(
                    assignmentScore, midtermScore, finalScore);
            } else {
                this.totalPercentage = 0.0;
            }
        }
    }    
    
    public StudentGradingJPanel(JPanel workArea, UserAccount userAccount) {
        this.workArea = workArea;
        this.userAccount = userAccount;
        this.faculty = (Faculty) userAccount.getProfile();
        initComponents();
        
        txtClassAvgGPA.setEditable(false);
        txtTopPerformer.setEditable(false);
        
        loadFacultyData();
        populateCourseDropdown();
        
        cmbSelectCourse.addActionListener(e -> loadStudentsForSelectedCourse());
        btnComputeGrade.addActionListener(e -> computeFinalGrades());
        btnRankStudents.addActionListener(e -> rankStudents());
        btnViewTranscriptSummary.addActionListener(e -> viewTranscriptSummary());
        btnSaveGrade.addActionListener(e -> saveGradesToConfigureJTable());
    }
    
    private void loadFacultyData() {
        int facultyUNID = faculty.getPerson().getUNID();
        
        facultyCourses = ConfigureJTable.courseOfferingList.stream()
            .filter(o -> o.getFaculty() != null && 
                        o.getFaculty().getPerson().getUNID() == facultyUNID)
            .collect(Collectors.toList());
        
        courseStudentsMap = new HashMap<>();

        for (CourseOffering offering : facultyCourses) {
            String courseID = offering.getCourseID();
            String semester = offering.getSemester();
            
            List<StudentGradeData> enrolledStudents = ConfigureJTable.enrollmentList.stream()
                .filter(e -> e.getCourseOffering().getCourse().getCourseID().equals(courseID) &&
                           e.getCourseOffering().getSemester().equals(semester) &&
                           e.isActive())
                .map(e -> new StudentGradeData(e.getStudent(), e))
                .collect(Collectors.toList());
            
            courseStudentsMap.put(courseID, enrolledStudents);
        }
    }

    private void populateCourseDropdown() {
        cmbSelectCourse.removeAllItems();
        cmbSelectCourse.addItem("-- Select Course --");
        
        for (CourseOffering offering : facultyCourses) {
            cmbSelectCourse.addItem(offering.getCourseID() + " - " + offering.getCourseName());
        }
    }

    private void loadStudentsForSelectedCourse() {
        int selectedIndex = cmbSelectCourse.getSelectedIndex();
        if (selectedIndex <= 0) {
            DefaultTableModel model = (DefaultTableModel) tblStudent.getModel();
            model.setRowCount(0);
            txtClassAvgGPA.setText("");
            txtTopPerformer.setText("");
            return;
        }
        
        selectedCourseOffering = facultyCourses.get(selectedIndex - 1);
        String courseID = selectedCourseOffering.getCourseID();
        List<StudentGradeData> students = courseStudentsMap.get(courseID);
        
        DefaultTableModel model = (DefaultTableModel) tblStudent.getModel();
        model.setRowCount(0);
        
        if (students != null) {
            for (StudentGradeData data : students) {
                model.addRow(new Object[]{
                    data.student.getPerson().getUNID(),
                    data.student.getPerson().getName(),
                    data.assignmentScore,
                    data.midtermScore,
                    data.finalScore,
                    String.format("%.2f", data.totalPercentage),
                    data.letterGrade
                });
            }
        }
        
        txtClassAvgGPA.setText("");
        txtTopPerformer.setText("");
    }

    private void computeFinalGrades() {
        if (selectedCourseOffering == null) {
            JOptionPane.showMessageDialog(this, "Please select a course first.", 
                "No Course Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (tblStudent.isEditing()) {
            tblStudent.getCellEditor().stopCellEditing();
        }

        DefaultTableModel model = (DefaultTableModel) tblStudent.getModel();
        String courseID = selectedCourseOffering.getCourseID();
        List<StudentGradeData> students = courseStudentsMap.get(courseID);

        if (students == null || students.isEmpty()) return;

        try {
            for (int i = 0; i < model.getRowCount(); i++) {
                int unid = Integer.parseInt(model.getValueAt(i, 0).toString());
                StudentGradeData data = students.stream()
                    .filter(s -> s.student.getPerson().getUNID() == unid)
                    .findFirst().orElse(null);

                if (data == null) continue;

                double assignScore = Double.parseDouble(model.getValueAt(i, 2).toString());
                double midtermScore = Double.parseDouble(model.getValueAt(i, 3).toString());
                double finalScore = Double.parseDouble(model.getValueAt(i, 4).toString());

                if (!isValidScore(assignScore) || !isValidScore(midtermScore) || !isValidScore(finalScore)) {
                    JOptionPane.showMessageDialog(this,
                        "All scores must be between 0 and 100 for student: " + 
                        data.student.getPerson().getName(),
                        "Invalid Score", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                data.assignmentScore = assignScore;
                data.midtermScore = midtermScore;
                data.finalScore = finalScore;
                data.totalPercentage = GradeCalculator.calculateWeightedTotal(
                    assignScore, midtermScore, finalScore);
                data.letterGrade = GradeCalculator.calculateLetterGrade(data.totalPercentage);

                model.setValueAt(String.format("%.2f", data.totalPercentage), i, 5);
                model.setValueAt(data.letterGrade, i, 6);
            }

            JOptionPane.showMessageDialog(this, "Final grades computed successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric scores.", 
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveGradesToConfigureJTable() {
        if (selectedCourseOffering == null) {
            JOptionPane.showMessageDialog(this, "Please select a course first.", 
                "No Course Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String courseID = selectedCourseOffering.getCourseID();
        List<StudentGradeData> students = courseStudentsMap.get(courseID);
        
        if (students == null || students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students to save grades for.", 
                "No Students", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        boolean gradesComputed = students.stream()
            .anyMatch(data -> !data.letterGrade.equals("N/A"));
        
        if (!gradesComputed) {
            JOptionPane.showMessageDialog(this, 
                "Please compute final grades before saving.", 
                "Grades Not Computed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int savedCount = 0;
        
        for (StudentGradeData data : students) {
            if (data.enrollment != null) {
                // SAVE ALL SCORES AND GRADE
                data.enrollment.setAssignmentScore(data.assignmentScore);
                data.enrollment.setMidtermScore(data.midtermScore);
                data.enrollment.setFinalExamScore(data.finalScore);
                data.enrollment.setGrade(data.letterGrade);
                data.enrollment.setCompleted(true);
                savedCount++;
                
                System.out.println("DEBUG: Saved scores and grade " + data.letterGrade + 
                                 " for student " + data.student.getPerson().getName());
            }
        }
        
        JOptionPane.showMessageDialog(this, 
            "Grades saved successfully!\n\n" +
            "Course: " + selectedCourseOffering.getCourseID() + " - " + 
            selectedCourseOffering.getCourseName() + "\n" +
            "Updated " + savedCount + " student records.\n\n" +
            "Grades are now visible in student transcripts.", 
            "Grades Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean isValidScore(double score) {
        return score >= 0 && score <= 100;
    }

    private void rankStudents() {
        if (selectedCourseOffering == null) {
            JOptionPane.showMessageDialog(this, "Please select a course first.", 
                "No Course Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String courseID = selectedCourseOffering.getCourseID();
        List<StudentGradeData> students = courseStudentsMap.get(courseID);
        
        if (students == null || students.isEmpty()) return;
        
        boolean gradesComputed = students.stream().anyMatch(data -> data.totalPercentage > 0);
        
        if (!gradesComputed) {
            JOptionPane.showMessageDialog(this, "Please compute final grades first.", 
                "Grades Not Computed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        List<StudentGradeData> rankedStudents = new ArrayList<>(students);
        rankedStudents.sort((s1, s2) -> Double.compare(s2.totalPercentage, s1.totalPercentage));
        
        double totalQualityPoints = 0.0;
        int totalCredits = 0;
        
        for (StudentGradeData data : rankedStudents) {
            if (!data.letterGrade.equals("N/A")) {
                double gpa = GradeCalculator.letterGradeToGPA(data.letterGrade);
                int credits = selectedCourseOffering.getCourse().getCredits();
                totalQualityPoints += gpa * credits;
                totalCredits += credits;
            }
        }
        
        double avgGPA = totalCredits > 0 ? totalQualityPoints / totalCredits : 0.0;
        txtClassAvgGPA.setText(String.format("%.2f", avgGPA));
        
        if (!rankedStudents.isEmpty()) {
            StudentGradeData topStudent = rankedStudents.get(0);
            txtTopPerformer.setText(topStudent.student.getPerson().getName() + 
                " (" + String.format("%.2f", topStudent.totalPercentage) + "%)");
        }
        
        DefaultTableModel model = (DefaultTableModel) tblStudent.getModel();
        model.setRowCount(0);
        
        for (StudentGradeData data : rankedStudents) {
            model.addRow(new Object[]{
                data.student.getPerson().getUNID(),
                data.student.getPerson().getName(),
                String.format("%.2f", data.assignmentScore),
                String.format("%.2f", data.midtermScore),
                String.format("%.2f", data.finalScore),
                String.format("%.2f", data.totalPercentage),
                data.letterGrade
            });
        }
    }

    private void viewTranscriptSummary() {
        int selectedRow = tblStudent.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table.", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String courseID = selectedCourseOffering.getCourseID();
        List<StudentGradeData> students = courseStudentsMap.get(courseID);
        StudentGradeData selectedStudent = students.get(selectedRow);
        
        StringBuilder transcript = new StringBuilder();
        transcript.append("=== PROGRESS/TRANSCRIPT SUMMARY ===\n\n");
        transcript.append("Student: ").append(selectedStudent.student.getPerson().getName()).append("\n");
        transcript.append("ID: ").append(selectedStudent.student.getPerson().getUNID()).append("\n");
        transcript.append("Department: ").append(selectedStudent.student.getDepartment()).append("\n\n");
        transcript.append("--- Current Course Performance ---\n");
        transcript.append("Course: ").append(selectedCourseOffering.getCourseID())
                  .append(" - ").append(selectedCourseOffering.getCourseName()).append("\n");
        transcript.append("Assignment Score: ").append(String.format("%.2f", selectedStudent.assignmentScore)).append("\n");
        transcript.append("Midterm Score: ").append(String.format("%.2f", selectedStudent.midtermScore)).append("\n");
        transcript.append("Final Exam Score: ").append(String.format("%.2f", selectedStudent.finalScore)).append("\n");
        transcript.append("Total Percentage: ").append(String.format("%.2f", selectedStudent.totalPercentage)).append("%\n");
        transcript.append("Letter Grade: ").append(selectedStudent.letterGrade).append("\n\n");
        transcript.append("--- Overall Academic Record ---\n");
        transcript.append("Overall GPA: ").append(String.format("%.2f", selectedStudent.student.getOverallGPA())).append("\n");
        transcript.append("Credits Completed: ").append(String.format("%.0f", selectedStudent.student.getCreditsCompleted())).append("\n");
        transcript.append("Academic Standing: ").append(selectedStudent.student.getAcademicStanding()).append("\n");
        
        JOptionPane.showMessageDialog(this, transcript.toString(), 
            "Transcript Summary", JOptionPane.INFORMATION_MESSAGE);
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cmbSelectCourse = new javax.swing.JComboBox<>();
        lblSelectCourse = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblStudent = new javax.swing.JTable();
        btnComputeGrade = new javax.swing.JButton();
        btnSaveGrade = new javax.swing.JButton();
        btnViewTranscriptSummary = new javax.swing.JButton();
        btnRankStudents = new javax.swing.JButton();
        lblClassAvgGPA = new javax.swing.JLabel();
        lblTopPerformer = new javax.swing.JLabel();
        txtClassAvgGPA = new javax.swing.JTextField();
        txtTopPerformer = new javax.swing.JTextField();

        setBackground(new java.awt.Color(204, 255, 204));
        setMaximumSize(new java.awt.Dimension(600, 465));
        setMinimumSize(new java.awt.Dimension(600, 465));
        setPreferredSize(new java.awt.Dimension(600, 465));

        lblSelectCourse.setText("Select Course :");

        tblStudent.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Student ID", "Name", "Assign Score", "Midterm", "Final", "Total", "Grade"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, true, true, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblStudent);

        btnComputeGrade.setText("Compute Final Grade");
        btnComputeGrade.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnComputeGradeActionPerformed(evt);
            }
        });

        btnSaveGrade.setText("Save Grades");
        btnSaveGrade.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveGradeActionPerformed(evt);
            }
        });

        btnViewTranscriptSummary.setText("View Transcript Summary");

        btnRankStudents.setText("Rank Students");

        lblClassAvgGPA.setText("Class Avg GPA : ");

        lblTopPerformer.setText("Top Performer : ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblSelectCourse)
                        .addGap(33, 33, 33)
                        .addComponent(cmbSelectCourse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btnViewTranscriptSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnRankStudents, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnSaveGrade, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnComputeGrade, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(225, 225, 225)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblClassAvgGPA)
                            .addComponent(lblTopPerformer))
                        .addGap(34, 34, 34)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtClassAvgGPA, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                            .addComponent(txtTopPerformer))))
                .addContainerGap(54, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSelectCourse)
                    .addComponent(cmbSelectCourse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(btnComputeGrade)
                .addGap(18, 18, 18)
                .addComponent(btnSaveGrade)
                .addGap(18, 18, 18)
                .addComponent(btnViewTranscriptSummary)
                .addGap(18, 18, 18)
                .addComponent(btnRankStudents)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblClassAvgGPA)
                    .addComponent(txtClassAvgGPA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTopPerformer)
                    .addComponent(txtTopPerformer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(34, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSaveGradeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveGradeActionPerformed
        // TODO add your handling code here:
               
    }//GEN-LAST:event_btnSaveGradeActionPerformed

    private void btnComputeGradeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComputeGradeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnComputeGradeActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnComputeGrade;
    private javax.swing.JButton btnRankStudents;
    private javax.swing.JButton btnSaveGrade;
    private javax.swing.JButton btnViewTranscriptSummary;
    private javax.swing.JComboBox<String> cmbSelectCourse;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblClassAvgGPA;
    private javax.swing.JLabel lblSelectCourse;
    private javax.swing.JLabel lblTopPerformer;
    private javax.swing.JTable tblStudent;
    private javax.swing.JTextField txtClassAvgGPA;
    private javax.swing.JTextField txtTopPerformer;
    // End of variables declaration//GEN-END:variables
}
