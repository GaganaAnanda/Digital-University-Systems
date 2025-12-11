/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UI.StudentRole;

import Model.Enrollment;
import Model.EnrollmentService;
import Model.Student;
import javax.swing.JOptionPane;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author jayan
 */
public class CourseworkManagementJPanel extends javax.swing.JPanel {
    private Student loggedInStudent;
    
    /**
     * Creates new form CourseworkManagementJPanel
     */
    public CourseworkManagementJPanel(Student student) {
        initComponents();
        this.loggedInStudent = student;
         populateInitialData();
        addTableChangeListener();
        loadCoursesFromEnrollment(loggedInStudent);
    }
    
    
     private void addTableChangeListener() {
        DefaultTableModel model = (DefaultTableModel) AssignmentJTable.getModel();

        model.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                int row = e.getFirstRow();
                int column = e.getColumn();

                // If Assignment Status (column 2) is edited
                if (column == 2 && row >= 0) {
                    String assignmentStatus = (String) model.getValueAt(row, 2);
                    if (assignmentStatus != null && assignmentStatus.equalsIgnoreCase("Submitted")) {
                        model.setValueAt("50%", row, 3);
                    } else {
                        model.setValueAt("", row, 3);
                    }
                    calculateOverallProgress();
                }
            }
        });
    }
     
    
    private void loadCoursesFromEnrollment(Student loggedInStudent) {
        EnrollmentService enrollmentService = new EnrollmentService();
        DefaultTableModel model = (DefaultTableModel) AssignmentJTable.getModel();
        model.setRowCount(0);

        for (Enrollment e : enrollmentService.getEnrollmentsByStudent(loggedInStudent)) {
            if (e.isActive()) {
                String courseId = e.getCourseOffering().getCourse().getCourseID();
                String courseName = e.getCourseOffering().getCourse().getName();
                model.addRow(new Object[]{courseId, courseName, "", ""});
            }
        }

        if (model.getRowCount() == 0) {
            model.addRow(new Object[]{"-", "No enrolled courses found", "", ""});
        }

        lblCompletionMessage.setText("");
        txtTotalProgress.setText("0%");
    }
     private void populateInitialData() {
    DefaultTableModel model = (DefaultTableModel) AssignmentJTable.getModel();
    model.setRowCount(0); 

    if (loggedInStudent == null) {
        JOptionPane.showMessageDialog(this, "Student data not found.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Fetch enrolled courses dynamically
    EnrollmentService enrollmentService = new EnrollmentService();
    java.util.List<Enrollment> enrolledCourses = enrollmentService.getEnrollmentsByStudent(loggedInStudent);

    if (enrolledCourses.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No enrolled courses found for this student.", "Info", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    for (Enrollment e : enrolledCourses) {
        if (e.isActive()) {
            model.addRow(new Object[]{
                e.getCourseOffering().getCourse().getCourseID(),
                e.getCourseOffering().getCourse().getName(),
                "", // Assignment status (editable)
                ""  // Progress status (auto)
            });
        }
    }

    lblCompletionMessage.setText("");
    txtTotalProgress.setText("0%");
}
      /*
       private void addTableChangeListener() {
          DefaultTableModel model = (DefaultTableModel) AssignmentJTable.getModel();

        model.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                int row = e.getFirstRow();
                int column = e.getColumn();

                // Assignment Status column (index 2)
                if (column == 2 && row >= 0) {
                    String assignmentStatus = (String) model.getValueAt(row, 2);

                    if (assignmentStatus != null && assignmentStatus.equalsIgnoreCase("Submitted")) {
                        model.setValueAt("50%", row, 3);
                    } else {
                        model.setValueAt("", row, 3);
                    }

                    calculateOverallProgress();
                }
            }
        });
    }
    */   
       private void calculateOverallProgress() {
       DefaultTableModel model = (DefaultTableModel) AssignmentJTable.getModel();

int submittedCount = 0;
int totalRows = model.getRowCount();

// 🧩 If no rows — clear everything gracefully
if (totalRows == 0) {
    txtTotalProgress.setText("0%");
    lblCompletionMessage.setText("No assignments yet.");
    return;
}

// 🧩 Count submitted assignments safely
for (int i = 0; i < totalRows; i++) {
    Object value = model.getValueAt(i, 2); // column 2 = status
    if (value != null && value.toString().trim().equalsIgnoreCase("Submitted")) {
        submittedCount++;
    }
}

// 🧩 Calculate progress (avoid division errors)
int totalProgress = (int) Math.round(((double) submittedCount / totalRows) * 100);
txtTotalProgress.setText(totalProgress + "%");

// 🧩 Update message with dynamic status
if (totalProgress == 100) {
    lblCompletionMessage.setText("🎉 You have completed all assignments!");
} else if (totalProgress >= 75) {
    lblCompletionMessage.setText("👏 Great work! Almost done.");
} else if (totalProgress > 0) {
    lblCompletionMessage.setText("Keep going! You’ve completed " + submittedCount + " out of " + totalRows + " assignments.");
} else {
    lblCompletionMessage.setText("You haven’t submitted any assignments yet.");
}
       }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        AssignmentJTable = new javax.swing.JTable();
        btnCheckCompletion = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        txtTotalProgress = new javax.swing.JTextField();
        lblCompletionMessage = new javax.swing.JLabel();

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Coursework Management");

        AssignmentJTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Course ID", "Course Name", "Assignment Status", "Progress Status"
            }
        ));
        jScrollPane1.setViewportView(AssignmentJTable);

        btnCheckCompletion.setText("Check completion");
        btnCheckCompletion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCheckCompletionActionPerformed(evt);
            }
        });

        jLabel2.setText("Total Progress");

        txtTotalProgress.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalProgressActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(73, 73, 73)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 388, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(216, 216, 216)
                        .addComponent(btnCheckCompletion))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(172, 172, 172)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtTotalProgress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(lblCompletionMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 531, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(155, 155, 155)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(42, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnCheckCompletion)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTotalProgress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblCompletionMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(208, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCheckCompletionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckCompletionActionPerformed
        // TODO add your handling code here:
        calculateOverallProgress();
        JOptionPane.showMessageDialog(this, "Progress recalculated successfully!");
    }//GEN-LAST:event_btnCheckCompletionActionPerformed

    private void txtTotalProgressActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalProgressActionPerformed
        // TODO add your handling code here:
        txtTotalProgress.setEditable(false);
    }//GEN-LAST:event_txtTotalProgressActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable AssignmentJTable;
    private javax.swing.JButton btnCheckCompletion;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCompletionMessage;
    private javax.swing.JTextField txtTotalProgress;
    // End of variables declaration//GEN-END:variables
}
