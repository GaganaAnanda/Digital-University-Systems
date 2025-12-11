package Model.accesscontrol;

import Model.*;
import Model.User.UserAccount;
import Model.User.UserAccountDirectory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ConfigureJTable - Central Data Store for University Management System
 * Single source of truth for all application data
 */
public class ConfigureJTable {

    // --- CENTRAL REPOSITORIES (Public Static Fields) ---
    public static UserAccountDirectory directory; 
    public static List<Course> courseList = new ArrayList<>();
    public static List<CourseOffering> courseOfferingList = new ArrayList<>();
    public static List<Enrollment> enrollmentList = new ArrayList<>();
    public static List<FinancialRecord> financialRecordList = new ArrayList<>();
    
    /**
     * Initializes all required model data and populates the UserAccountDirectory.
     */
    public static void initializeData(UserAccountDirectory userDirectory) {
        
        ConfigureJTable.directory = userDirectory;
        courseList.clear();
        courseOfferingList.clear();
        enrollmentList.clear();
        financialRecordList.clear();
        
        System.out.println("=== Initializing ConfigureJTable Data ===");
        
        // --- 1. Required Departments (from Model.Department enum) ---
        Department deptIS = Department.IS;
        Department deptCS = Department.CS;
        Department deptAI = Department.AI;
        Department deptDS = Department.DS;

        // --- 2. Create Admin and Registrar Accounts ---
        Person pAdmin = new Person("Chris Evans", "c.evans@uni.edu", "800-1111");
        Person pRegistrar = new Person("Jennifer Lee", "j.lee@uni.edu", "800-2222");

        directory.newUserAccount("admin", "pass", "admin", "pass", ProfileEnum.ADMIN, null, pAdmin.getEmail());
        directory.newUserAccount("registrar", "pass", "registrar", "pass", ProfileEnum.REGISTRAR, null, pRegistrar.getEmail());
        
        System.out.println("Created Admin and Registrar accounts");
        
        // --- 3. Create Faculty Accounts (10 minimum required) ---
        Person pF1 = new Person("Dr. A. Smith", "smith@uni.edu", "111-1001");
        Person pF2 = new Person("Dr. B. Jones", "jones@uni.edu", "111-1002");
        Person pF3 = new Person("Dr. C. Garcia", "garcia@uni.edu", "111-1003");
        Person pF4 = new Person("Dr. D. Wang", "wang@uni.edu", "111-1004");
        Person pF5 = new Person("Dr. E. Khan", "khan@uni.edu", "111-1005");
        Person pF6 = new Person("Dr. F. Chen", "fchen@uni.edu", "111-1006");
        Person pF7 = new Person("Dr. G. Patel", "gpatel@uni.edu", "111-1007");
        Person pF8 = new Person("Dr. H. Lopez", "hlopez@uni.edu", "111-1008");
        Person pF9 = new Person("Dr. I. Rossi", "irossi@uni.edu", "111-1009");
        Person pF10 = new Person("Dr. J. Kim", "jkim@uni.edu", "111-1010");

        Faculty f1 = (Faculty) directory.newUserAccount("asmith", "pass", "asmith", "pass", ProfileEnum.FACULTY, deptIS, pF1.getEmail()).getProfile();
        Faculty f2 = (Faculty) directory.newUserAccount("bjones", "pass", "bjones", "pass", ProfileEnum.FACULTY, deptCS, pF2.getEmail()).getProfile();
        Faculty f3 = (Faculty) directory.newUserAccount("cgarcia", "pass", "cgarcia", "pass", ProfileEnum.FACULTY, deptAI, pF3.getEmail()).getProfile();
        directory.newUserAccount("dwang", "pass", "dwang", "pass", ProfileEnum.FACULTY, deptDS, pF4.getEmail());
        directory.newUserAccount("ekhan", "pass", "ekhan", "pass", ProfileEnum.FACULTY, deptIS, pF5.getEmail());
        directory.newUserAccount("fchen", "pass", "fchen", "pass", ProfileEnum.FACULTY, deptCS, pF6.getEmail());
        directory.newUserAccount("gpatel", "pass", "gpatel", "pass", ProfileEnum.FACULTY, deptAI, pF7.getEmail());
        directory.newUserAccount("hlopez", "pass", "hlopez", "pass", ProfileEnum.FACULTY, deptDS, pF8.getEmail());
        directory.newUserAccount("irossi", "pass", "irossi", "pass", ProfileEnum.FACULTY, deptIS, pF9.getEmail());
        directory.newUserAccount("jkim", "pass", "jkim", "pass", ProfileEnum.FACULTY, deptCS, pF10.getEmail());
        
        System.out.println("Created 10 Faculty accounts");
        
        // --- 4. Create Student Accounts (18 students) ---
        Person pS1 = new Person("Amelia Rivas", "arivas@uni.edu", "222-1001");
        Person pS2 = new Person("Ben Carter", "bcarte@uni.edu", "222-1002");
        Person pS3 = new Person("David Wilson", "dwilso@uni.edu", "222-1003");
        Person pS4 = new Person("Eve Li", "eli@uni.edu", "222-1004");
        Person pS5 = new Person("Frank Brown", "fbrown@uni.edu", "222-1005");
        Person pS6 = new Person("Grace Hall", "ghall@uni.edu", "222-1006");
        Person pS7 = new Person("Henry King", "hking@uni.edu", "222-1007");
        Person pS8 = new Person("Ivy Chen", "ichen@uni.edu", "222-1008");
        Person pS9 = new Person("Jake Evans", "jevans@uni.edu", "222-1009");
        Person pS10 = new Person("Kelly White", "kwhite@uni.edu", "222-1010");
        Person pS11 = new Person("Leo Miller", "lmiller@uni.edu", "222-1011");
        Person pS12 = new Person("Mia Perez", "mperez@uni.edu", "222-1012");
        Person pS13 = new Person("Nate Reed", "nreed@uni.edu", "222-1013");
        Person pS14 = new Person("Omar Cruz", "ocruz@uni.edu", "222-1014");
        Person pS15 = new Person("Pamela G", "pg@uni.edu", "222-1015");
        Person pS16 = new Person("Quentin Z", "qz@uni.edu", "222-1016");
        Person pS17 = new Person("Renee Y.", "ry@uni.edu", "222-1017");
        Person pS18 = new Person("Sam F.", "sf@uni.edu", "222-1018");

        Student s1 = (Student) directory.newUserAccount("amelia", "pass", "amelia", "pass", ProfileEnum.STUDENT, deptIS, pS1.getEmail()).getProfile();
        Student s2 = (Student) directory.newUserAccount("ben", "pass", "ben", "pass", ProfileEnum.STUDENT, deptCS, pS2.getEmail()).getProfile();
        Student s3 = (Student) directory.newUserAccount("david", "pass", "david", "pass", ProfileEnum.STUDENT, deptAI, pS3.getEmail()).getProfile();
        Student s4 = (Student) directory.newUserAccount("eve", "pass", "eve", "pass", ProfileEnum.STUDENT, deptIS, pS4.getEmail()).getProfile();
        Student s5 = (Student) directory.newUserAccount("frank", "pass", "frank", "pass", ProfileEnum.STUDENT, deptCS, pS5.getEmail()).getProfile();
        Student s6 = (Student) directory.newUserAccount("grace", "pass", "grace", "pass", ProfileEnum.STUDENT, deptDS, pS6.getEmail()).getProfile();
        Student s7 = (Student) directory.newUserAccount("henry", "pass", "henry", "pass", ProfileEnum.STUDENT, deptAI, pS7.getEmail()).getProfile();
        Student s8 = (Student) directory.newUserAccount("ivy", "pass", "ivy", "pass", ProfileEnum.STUDENT, deptCS, pS8.getEmail()).getProfile();
        Student s9 = (Student) directory.newUserAccount("jake", "pass", "jake", "pass", ProfileEnum.STUDENT, deptIS, pS9.getEmail()).getProfile();
        Student s10 = (Student) directory.newUserAccount("kelly", "pass", "kelly", "pass", ProfileEnum.STUDENT, deptDS, pS10.getEmail()).getProfile();
        Student s11 = (Student) directory.newUserAccount("leo", "pass", "leo", "pass", ProfileEnum.STUDENT, deptAI, pS11.getEmail()).getProfile();
        Student s12 = (Student) directory.newUserAccount("mia", "pass", "mia", "pass", ProfileEnum.STUDENT, deptCS, pS12.getEmail()).getProfile();
        directory.newUserAccount("nate", "pass", "nate", "pass", ProfileEnum.STUDENT, deptIS, pS13.getEmail());
        directory.newUserAccount("omar", "pass", "omar", "pass", ProfileEnum.STUDENT, deptDS, pS14.getEmail());
        directory.newUserAccount("pamela", "pass", "pamela", "pass", ProfileEnum.STUDENT, deptAI, pS15.getEmail());
        directory.newUserAccount("quentin", "pass", "quentin", "pass", ProfileEnum.STUDENT, deptCS, pS16.getEmail());
        directory.newUserAccount("renee", "pass", "renee", "pass", ProfileEnum.STUDENT, deptIS, pS17.getEmail());
        directory.newUserAccount("sam", "pass", "sam", "pass", ProfileEnum.STUDENT, deptAI, pS18.getEmail());

        System.out.println("Created 18 Student accounts");
        
        // --- 5. Create Courses and Course Offerings ---
        Course c1 = new Course("INFO 5100", "Application Engineering", 4); 
        Course c2 = new Course("CS 5010", "Advanced Algorithms", 4);       
        Course c3 = new Course("AI 6100", "Machine Learning", 4);         
        Course c4 = new Course("INFO 6205", "Data Mining", 3);            
        Course c5 = new Course("CS 6500", "Network Security", 4);         
        Collections.addAll(courseList, c1, c2, c3, c4, c5);
        
        System.out.println("Created 5 base courses");
        
        // Course Offerings for Fall 2025
        CourseOffering o1 = new CourseOffering(c1, "Fall 2025", f1, 40, "MW 2:00 PM");
        CourseOffering o2 = new CourseOffering(c2, "Fall 2025", f2, 30, "TTh 10:00 AM");
        CourseOffering o3 = new CourseOffering(c3, "Fall 2025", f3, 20, "WF 4:00 PM");
        
        // Course Offerings for Spring 2026
        CourseOffering o4 = new CourseOffering(c4, "Spring 2026", f1, 35, "TTh 2:00 PM");
        CourseOffering o5 = new CourseOffering(c5, "Spring 2026", f2, 25, "MW 6:00 PM");
        
        Collections.addAll(courseOfferingList, o1, o2, o3, o4, o5);
        
        System.out.println("Created 5 course offerings (3 Fall 2025, 2 Spring 2026)");
        
        // --- 6. Create Active Enrollments (NO PRE-SET GRADES) ---
        
        // Amelia (s1): Enrolled in INFO 5100 and CS 5010 (8 credits total)
        Enrollment e1_s1_o1 = new Enrollment(s1, o1);
        o1.incrementEnrolledCount();
        
        Enrollment e2_s1_o2 = new Enrollment(s1, o2);
        o2.incrementEnrolledCount();
        
        // Ben (s2): Enrolled in INFO 5100 only (4 credits)
        Enrollment e3_s2_o1 = new Enrollment(s2, o1);
        o1.incrementEnrolledCount();
        
        // Eve (s4): Enrolled in AI 6100 (4 credits)
        Enrollment e4_s4_o3 = new Enrollment(s4, o3);
        o3.incrementEnrolledCount();
        
        // Frank (s5): Enrolled in CS 5010 (4 credits)
        Enrollment e5_s5_o2 = new Enrollment(s5, o2);
        o2.incrementEnrolledCount();
        
        // David (s3): Was enrolled in CS 5010 but DROPPED (Inactive)
        Enrollment e6_s3_o2 = new Enrollment(s3, o2);
        e6_s3_o2.setActive(false);
        
        // Add all enrollments to the list
        Collections.addAll(enrollmentList, 
            e1_s1_o1, e2_s1_o2, e3_s2_o1, e4_s4_o3, e5_s5_o2, e6_s3_o2);
        
        System.out.println("Created 6 enrollments (5 active, 1 dropped)");
        
        // --- 7. Create Financial Records ---
        
        // Amelia (s1): Billed for 8 credits (2 courses × 4 credits × $1500 = $12,000)
        financialRecordList.add(new FinancialRecord("TRX-1001", s1, 12000.00, "BILLED", "Fall 2025", "2025-08-01"));
        // Partial payment
        financialRecordList.add(new FinancialRecord("TRX-1002", s1, 6000.00, "PAID", "Fall 2025", "2025-08-15"));
        s1.setTuitionBalance(6000.00); // $6,000 remaining balance
        
        // Ben (s2): Billed for 4 credits (1 course × 4 credits × $1500 = $6,000), Fully Paid
        financialRecordList.add(new FinancialRecord("TRX-1003", s2, 6000.00, "BILLED", "Fall 2025", "2025-08-01"));
        financialRecordList.add(new FinancialRecord("TRX-1004", s2, 6000.00, "PAID", "Fall 2025", "2025-08-20"));
        s2.setTuitionBalance(0.00); // Fully paid
        
        // Eve (s4): Billed for 4 credits (1 course × 4 credits × $1500 = $6,000), Not Paid
        financialRecordList.add(new FinancialRecord("TRX-1005", s4, 6000.00, "BILLED", "Fall 2025", "2025-08-01"));
        s4.setTuitionBalance(6000.00); // Unpaid
        
        // Frank (s5): Billed for 4 credits, Partially Paid
        financialRecordList.add(new FinancialRecord("TRX-1006", s5, 6000.00, "BILLED", "Fall 2025", "2025-08-01"));
        financialRecordList.add(new FinancialRecord("TRX-1007", s5, 3000.00, "PAID", "Fall 2025", "2025-09-01"));
        s5.setTuitionBalance(3000.00); // $3,000 remaining
        
        System.out.println("Created financial records for 4 students");
        
        // --- 8. Summary Output ---
        System.out.println("\n=== ConfigureJTable Initialization Complete ===");
        System.out.println("User Accounts: " + directory.getUserAccountList().size());
        System.out.println("  - Admin: 1");
        System.out.println("  - Registrar: 1");
        System.out.println("  - Faculty: 10");
        System.out.println("  - Students: 18");
        System.out.println("Courses: " + courseList.size());
        System.out.println("Course Offerings: " + courseOfferingList.size());
        System.out.println("Enrollments: " + enrollmentList.size());
        System.out.println("  - Active: " + enrollmentList.stream().filter(Enrollment::isActive).count());
        System.out.println("  - Dropped: " + enrollmentList.stream().filter(e -> !e.isActive()).count());
        System.out.println("  - Graded: " + enrollmentList.stream().filter(Enrollment::isCompleted).count());
        System.out.println("Financial Records: " + financialRecordList.size());
        System.out.println("==============================================\n");
    }
}