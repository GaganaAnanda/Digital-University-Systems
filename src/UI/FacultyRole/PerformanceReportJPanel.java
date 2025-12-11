package UI.FacultyRole;

import Model.*;
import Model.User.UserAccount;
import Model.accesscontrol.ConfigureJTable;
import Model.accesscontrol.GradeCalculator;
import javax.swing.JPanel;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Performance Report Panel - Fixed with proper course matching
 */
public class PerformanceReportJPanel extends javax.swing.JPanel {
    private JPanel workArea;
    private UserAccount userAccount;
    private Faculty faculty;
    private Map<String, List<CoursePerformanceData>> semesterCoursesMap;
    
    private class CoursePerformanceData {
        CourseOffering courseOffering;
        double averageGrade;
        Map<String, Long> gradeDistribution;
        int enrollmentCount;
        
        public CoursePerformanceData(CourseOffering courseOffering) {
            this.courseOffering = courseOffering;
            this.averageGrade = 0.0;
            this.gradeDistribution = new HashMap<>();
            this.enrollmentCount = 0;
        }
    }
    
    public PerformanceReportJPanel(JPanel workArea, UserAccount userAccount) {
        this.workArea = workArea;
        this.userAccount = userAccount;
        this.faculty = (Faculty) userAccount.getProfile();
        initComponents();
        
        // Make fields read-only
        txtAvgGrade.setEditable(false);
        txtGradeDistribution.setEditable(false);
        txtEnrollmentCount.setEditable(false);
        
        loadFacultyData(); 
        populateSemesterDropdown();
        
        cmbSelectSemester.addActionListener(e -> updateCourseDropdown());
        cmbSelectCourse.addActionListener(e -> displayPerformanceReport());
    }
    
    private void loadFacultyData() {
        int facultyUNID = faculty.getPerson().getUNID();
        
        List<CourseOffering> assignedOfferings = ConfigureJTable.courseOfferingList.stream()
            .filter(o -> o.getFaculty() != null && 
                        o.getFaculty().getPerson().getUNID() == facultyUNID)
            .collect(Collectors.toList());
        
        semesterCoursesMap = assignedOfferings.stream()
            .map(offering -> calculatePerformanceMetrics(offering))
            .collect(Collectors.groupingBy(
                perf -> perf.courseOffering.getSemester(),
                Collectors.mapping(perf -> perf, Collectors.toList())
            ));
    }

    private CoursePerformanceData calculatePerformanceMetrics(CourseOffering offering) {
        CoursePerformanceData perfData = new CoursePerformanceData(offering);
        
        String courseID = offering.getCourse().getCourseID();
        String semester = offering.getSemester();
        
        // FIXED: Match by courseID and semester instead of object reference
        List<Enrollment> gradedEnrollments = ConfigureJTable.enrollmentList.stream()
            .filter(e -> e.getCourseOffering().getCourse().getCourseID().equals(courseID) &&
                        e.getCourseOffering().getSemester().equals(semester) &&
                        e.isCompleted() &&
                        e.getGrade() != null && 
                        !e.getGrade().equalsIgnoreCase("N/A"))
            .collect(Collectors.toList());

        perfData.enrollmentCount = gradedEnrollments.size();
        
        if (gradedEnrollments.isEmpty()) {
            perfData.gradeDistribution = new HashMap<>();
            perfData.averageGrade = 0.0;
            return perfData;
        }
        
        double totalQualityPoints = 0.0;
        int totalCredits = 0;
        Map<String, Long> gradeDistribution = new HashMap<>();
        
        for (Enrollment e : gradedEnrollments) {
            String grade = e.getGrade();
            double gpa = GradeCalculator.letterGradeToGPA(grade);
            int credits = e.getCourseOffering().getCourse().getCredits();
            
            if (gpa >= 0) {
                totalQualityPoints += gpa * credits;
                totalCredits += credits;
                gradeDistribution.put(grade, gradeDistribution.getOrDefault(grade, 0L) + 1);
            }
        }
        
        perfData.averageGrade = totalCredits > 0 ? totalQualityPoints / totalCredits : 0.0;
        perfData.gradeDistribution = gradeDistribution;
        
        System.out.println("DEBUG Performance: " + courseID + " (" + semester + ")");
        System.out.println("  - Graded students: " + gradedEnrollments.size());
        System.out.println("  - Avg GPA: " + perfData.averageGrade);
        
        return perfData;
    }

    private void populateSemesterDropdown() {
        cmbSelectSemester.removeAllItems();
        cmbSelectSemester.addItem("-- Select Semester --");
        
        semesterCoursesMap.keySet().stream()
            .sorted()
            .forEach(cmbSelectSemester::addItem);
    }

    private void updateCourseDropdown() {
        cmbSelectCourse.removeAllItems();
        cmbSelectCourse.addItem("-- Select Course --");
        
        String selectedSemester = (String) cmbSelectSemester.getSelectedItem();
        
        if (selectedSemester == null || selectedSemester.equals("-- Select Semester --")) {
            clearReportFields();
            return;
        }
        
        List<CoursePerformanceData> courses = semesterCoursesMap.get(selectedSemester);
        
        if (courses != null) {
            for (CoursePerformanceData perfData : courses) {
                CourseOffering offering = perfData.courseOffering;
                cmbSelectCourse.addItem(offering.getCourseID() + " - " + offering.getCourseName());
            }
        }
        
        clearReportFields();
    }

    private void displayPerformanceReport() {
        String selectedSemester = (String) cmbSelectSemester.getSelectedItem();
        int courseIndex = cmbSelectCourse.getSelectedIndex();
        
        if (selectedSemester == null || selectedSemester.equals("-- Select Semester --") ||
            courseIndex <= 0) {
            clearReportFields();
            return;
        }
        
        List<CoursePerformanceData> courses = semesterCoursesMap.get(selectedSemester);
        
        if (courses != null && courseIndex - 1 < courses.size()) {
            CoursePerformanceData perfData = courses.get(courseIndex - 1);
            
            // Check if there are graded students
            if (perfData.enrollmentCount == 0) {
                txtAvgGrade.setText("No graded students");
                txtGradeDistribution.setText("N/A");
                txtEnrollmentCount.setText("0");
                return;
            }
            
            // Display average grade as GPA
            txtAvgGrade.setText(String.format("%.2f (GPA)", perfData.averageGrade));
            
            // Display grade distribution
            StringBuilder distribution = new StringBuilder();
            List<String> gradeOrder = Arrays.asList("A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F");
            
            for (String grade : gradeOrder) {
                if (perfData.gradeDistribution.containsKey(grade)) {
                    long count = perfData.gradeDistribution.get(grade);
                    if (distribution.length() > 0) distribution.append(", ");
                    distribution.append(grade).append(": ").append(count);
                }
            }
            
            txtGradeDistribution.setText(distribution.length() > 0 ? distribution.toString() : "N/A");
            txtEnrollmentCount.setText(String.valueOf(perfData.enrollmentCount));
        }
    }

    private void clearReportFields() {
        txtAvgGrade.setText("");
        txtGradeDistribution.setText("");
        txtEnrollmentCount.setText("");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblSelectSemester = new javax.swing.JLabel();
        cmbSelectSemester = new javax.swing.JComboBox<>();
        lblSelectCourse = new javax.swing.JLabel();
        cmbSelectCourse = new javax.swing.JComboBox<>();
        lblAvgGrade = new javax.swing.JLabel();
        lblGradeDistribution = new javax.swing.JLabel();
        lblEnrollmentCount = new javax.swing.JLabel();
        txtAvgGrade = new javax.swing.JTextField();
        txtGradeDistribution = new javax.swing.JTextField();
        txtEnrollmentCount = new javax.swing.JTextField();

        setBackground(new java.awt.Color(204, 255, 204));
        setMaximumSize(new java.awt.Dimension(600, 465));
        setMinimumSize(new java.awt.Dimension(600, 465));
        setPreferredSize(new java.awt.Dimension(600, 465));

        lblSelectSemester.setText("Select Semester");

        lblSelectCourse.setText("Select Course ");

        lblAvgGrade.setText("Average Grade");

        lblGradeDistribution.setText("Grade Distribution");

        lblEnrollmentCount.setText("Enrollment Count");

        txtAvgGrade.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAvgGradeActionPerformed(evt);
            }
        });

        txtGradeDistribution.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGradeDistributionActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(lblSelectCourse, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblSelectSemester, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(31, 31, 31)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbSelectSemester, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbSelectCourse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(147, 147, 147)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblAvgGrade)
                            .addComponent(lblGradeDistribution)
                            .addComponent(lblEnrollmentCount))
                        .addGap(56, 56, 56)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtEnrollmentCount, javax.swing.GroupLayout.DEFAULT_SIZE, 101, Short.MAX_VALUE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txtAvgGrade, javax.swing.GroupLayout.DEFAULT_SIZE, 101, Short.MAX_VALUE)
                                .addComponent(txtGradeDistribution)))))
                .addContainerGap(199, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSelectSemester)
                    .addComponent(cmbSelectSemester, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSelectCourse)
                    .addComponent(cmbSelectCourse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(107, 107, 107)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAvgGrade)
                    .addComponent(txtAvgGrade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblGradeDistribution)
                    .addComponent(txtGradeDistribution, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblEnrollmentCount)
                    .addComponent(txtEnrollmentCount, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(188, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtAvgGradeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAvgGradeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAvgGradeActionPerformed

    private void txtGradeDistributionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGradeDistributionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGradeDistributionActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cmbSelectCourse;
    private javax.swing.JComboBox<String> cmbSelectSemester;
    private javax.swing.JLabel lblAvgGrade;
    private javax.swing.JLabel lblEnrollmentCount;
    private javax.swing.JLabel lblGradeDistribution;
    private javax.swing.JLabel lblSelectCourse;
    private javax.swing.JLabel lblSelectSemester;
    private javax.swing.JTextField txtAvgGrade;
    private javax.swing.JTextField txtEnrollmentCount;
    private javax.swing.JTextField txtGradeDistribution;
    // End of variables declaration//GEN-END:variables
}
