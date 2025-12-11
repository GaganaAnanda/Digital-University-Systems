**University Management System (UMS)**

1. Project Overview
Purpose

The University Management System is a complete Java Swing based application developed to automate academic and administrative operations within a university context. It supports course management, student enrollment, grading processes, tuition payment handling, financial reporting, and institutional analytics.

Objectives

• Provide secure authentication and role based access for Admin, Faculty, Student, and Registrar users
• Automate course registration and academic record tracking
• Enable grade computation and transcript generation
• Process tuition charges, payments, and refunds
• Generate enrollment, academic, and financial reports for decision making

Key Features

• Authentication and Authorization with secure role based access
• Admin functions including user management, person registration, and analytics dashboard
• Faculty functions including course management, grading, and performance reporting
• Student functions including course registration, transcript review, academic audit, and payments
• Registrar operations for course offerings, enrollment oversight, and financial reconciliation
• Automated GPA calculation and academic standing evaluation
• Payment system with transaction history and refund handling

2. Installation and Setup
Prerequisites

• Java Development Kit (JDK) 8 or higher
• NetBeans IDE 12 or later
• Windows, macOS, or Linux
• Swing libraries (built in)

Setup Steps

Clone the repository

Open the project in NetBeans

Right click project → Clean and Build

Run MainJFrame.java to launch the login window

Default Credentials

Role | Username | Password
Admin | admin | pass
Faculty | faculty | pass
Student | student | pass
Registrar | registrar | pass

3. Authentication and Access Control
Authentication

• Validates user credentials via UserAccountDirectory
• Redirects to corresponding dashboard on successful login
• Displays error message on invalid login

Authorization Model

Every user account maps to a specific profile which controls feature access.

| Feature                  | Admin | Faculty | Student | Registrar |
| ------------------------ | :---: | :-----: | :-----: | :-------: |
| User Account Management  |   ✓   |    ✗    |    ✗    |     ✗     |
| Course Management        |   ✗   |    ✓    |    ✗    |     ✓     |
| Student Grading          |   ✗   |    ✓    |    ✗    |     ✗     |
| Course Registration      |   ✗   |    ✗    |    ✓    |     ✓     |
| Transcript View          |   ✗   |    ✓    |    ✓*   |     ✓     |
| Tuition Payment          |   ✗   |    ✗    |    ✓    |     ✗     |
| Financial Reconciliation |   ✓   |    ✗    |    ✗    |     ✓     |
| Analytics Dashboard      |   ✓   |    ✗    |         |           |


*Students can only view the transcript if their tuition balance is zero.

4. Features Implemented
Admin Module

• Create, edit, deactivate, and manage user accounts
• Register individuals including students, faculty, and staff
• Dashboard with department wise enrollment and financial analytics
• Access to system level reporting

Faculty Module

• Manage courses including titles, descriptions, capacities, schedules
• Maintain class rosters and enter assignment, midterm, and final grades
• Automatic final grade computation using weighted formula
• Performance reporting including class average GPA and grade distribution
• View tuition insights for enrolled students

Student Module

• Search and register for courses using multiple search filters
• Enroll or drop courses with real time tuition update
• View transcript including term GPA, overall GPA, and academic standing
• Graduation audit with progress toward required credits
• Tuition payment system with transaction history
• Automatic refund logic when courses are dropped

Registrar Module

• Create and manage course offerings
• Assign faculty and configure course schedules
• Monitor and process student registrations
• Financial reconciliation including tuition tracking
• Generate institutional and departmental reports

5. Usage Workflows
Admin

Login

Create new users and assign roles

Review analytics and financial reports

Faculty

Login

Select course

Enter grades and calculate final scores

Generate course reports

Student

Login

Register for courses

Pay outstanding tuition

Access transcript and graduation audit

Registrar

Login

Create course offerings

Manage enrollments

View financial summaries and reports

6. Testing Guide
Test Case Examples

• Authentication validation
• Enrollment credit limit enforcement
• GPA and academic standing calculation
• Graduation eligibility check
• Tuition refund calculation
• Role based feature access restrictions
• End to end flow: course offering → enrollment → grading → transcript

All major workflows tested for data consistency and correctness.

7. Challenges and Solutions
Data Consistency Across Panels

Implemented in memory directories and mock datasets to maintain shared state.

Credit Hour Constraints

Designed semester specific credit validation ensuring students do not exceed 8 credits.

GPA and Grade Calculation

Created dedicated helper utilities for GPA computation and academic standing logic.

Transcript Access Restrictions

Added tuition balance validation before accessing academic history.

Multi Filter Course Search

Implemented a switch based search handler supporting multiple search categories.

Automated Refunds

Designed unified drop operation updating enrollment, capacity, and financial records.

8. Future Enhancements
Short Term

• Database integration with DAO pattern
• Email notifications
• PDF and Excel export functionality
• Advanced search and filtering

Long Term

• Online payment gateway integration
• Course prerequisite system
• Waitlist management
• Mobile application
• Predictive analytics
• Calendar integration
• Document management
• Accessibility improvements

