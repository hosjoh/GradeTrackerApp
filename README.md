# Grade Tracker

A comprehensive console-based grade tracking application built in Java with SQLite database integration. This application allows students and educators to manage course grades, calculate weighted averages, and perform "what-if" analysis for academic planning.

## 🚀 Features

### Core Functionality
- **Course Management**: Create and manage multiple courses with unique IDs and names
- **Category System**: Define weighted grade categories (exams, homework, projects, etc.)
- **Assignment Tracking**: Add assignments with points possible and earned grades
- **Grade Calculation**: Automatic calculation of category and overall course grades
- **Letter Grade Mapping**: Configurable grading scales for each course
- **What-If Analysis**: Calculate required scores on future assignments to achieve target grades

### Technical Features
- **Database Persistence**: SQLite database for reliable data storage
- **Automatic Schema Management**: Database tables created automatically on first run
- **Data Integrity**: Foreign key constraints and validation
- **ACID Transactions**: Consistent data operations
- **Cross-Platform**: Runs on Windows, macOS, and Linux

## 📋 Prerequisites

- Java 11 or higher
- SQLite JDBC driver (included in `lib/` directory)

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone [repository-url]
cd grade-tracker
```

### 2. Compile the Application
```bash
# Windows
javac -cp "lib/*;src" -d bin src/*.java src/gradetracker/**/*.java

# macOS/Linux  
javac -cp "lib/*:src" -d bin src/*.java src/gradetracker/**/*.java
```

### 3. Run the Application
```bash
# Windows
java -cp "bin;lib/*" App

# macOS/Linux
java -cp "bin:lib/*" App
```

### 4. Test Database Functionality (Optional)
```bash
# Windows
java -cp "bin;lib/*" DatabaseTest

# macOS/Linux
java -cp "bin:lib/*" DatabaseTest
```

## 📖 Usage Guide

### Main Menu Options
1. **List courses** - View all created courses
2. **Add course** - Create a new course with grading scale
3. **Add category** - Define grade categories for a course
4. **Add assignment** - Create assignments within categories
5. **Update assignment score** - Enter grades for existing assignments
6. **Show course summary** - Display detailed grade breakdown
7. **What-if calculator** - Analyze required future scores

### Example Workflow

#### 1. Create a Course
```
Course ID: CS101
Course name: Introduction to Computer Science
```

#### 2. Add Categories
```
Course ID: CS101
Category name: Exams
Weight (as percent): 40

Category name: Homework  
Weight (as percent): 30

Category name: Projects
Weight (as percent): 30
```

#### 3. Add Assignments
```
Course ID: CS101
Category: Exams
Assignment name: Midterm Exam
Points possible: 100
Points earned: 87
```

#### 4. View Course Summary
```
Introduction to Computer Science (CS101)
  Overall: 87.00% (B)
  
  Exams (40.0% weight): 87.00%
    - Midterm Exam: 87.00/100.00
  
  Homework (30.0% weight): No assignments yet
  Projects (30.0% weight): No assignments yet
```

## 🏗️ Architecture

### Project Structure
```
src/
├── App.java                           # Application entry point
├── DatabaseTest.java                  # Database functionality test
└── gradetracker/
    ├── app/
    │   └── GradeTrackerApp.java      # Main application logic & UI
    ├── data/
    │   └── GradeRepository.java      # Database operations & caching
    ├── model/
    │   ├── Course.java               # Course entity with grading scale
    │   ├── Category.java             # Grade category with weight
    │   └── Assignment.java           # Assignment/graded item
    ├── service/
    │   └── GradeCalculator.java      # Grade calculation algorithms
    └── io/
        └── CsvUtil.java              # CSV utilities (legacy support)
```

### Database Schema
```sql
-- Courses with unique identifiers
CREATE TABLE courses (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL
);

-- Grade categories with weights
CREATE TABLE categories (
    course_id TEXT NOT NULL,
    name TEXT NOT NULL,
    weight REAL NOT NULL CHECK(weight >= 0 AND weight <= 1),
    PRIMARY KEY (course_id, name),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

-- Individual assignments and grades  
CREATE TABLE assignments (
    course_id TEXT NOT NULL,
    category_name TEXT NOT NULL,
    name TEXT NOT NULL,
    points_possible REAL NOT NULL CHECK(points_possible > 0),
    points_earned REAL CHECK(points_earned >= 0 AND points_earned <= points_possible),
    PRIMARY KEY (course_id, category_name, name),
    FOREIGN KEY (course_id, category_name) REFERENCES categories(course_id, name) ON DELETE CASCADE
);

-- Letter grade scales per course
CREATE TABLE grading_scales (
    course_id TEXT NOT NULL,
    min_percent REAL NOT NULL,
    letter_grade TEXT NOT NULL,
    PRIMARY KEY (course_id, min_percent),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);
```

## 🧪 Testing

The project includes comprehensive testing through the `DatabaseTest` class:

- Database connection and initialization
- CRUD operations for all entities
- Grade calculation accuracy
- Data integrity validation
- Error handling verification

Run tests with:
```bash
java -cp "bin:lib/*" DatabaseTest
```

## 🎯 Design Patterns

- **Repository Pattern**: Centralized data access through `GradeRepository`
- **Service Layer**: Business logic separation in `GradeCalculator`
- **Entity Model**: Clean separation of domain objects
- **Single Responsibility**: Each class has a focused purpose
- **Dependency Injection**: Constructor-based dependency management

## 🔮 Future Enhancements

- Web-based user interface
- Import/export functionality (CSV, Excel)
- Grade trend analysis and visualization
- Multi-user support with authentication
- Email notifications for grade updates
- Mobile application companion

## 📄 License

This project is available for educational and portfolio purposes.

---

## 📊 Project Summary

### Overview
This Grade Tracker application represents a complete evolution from a simple console program to a robust, database-backed academic management system. The project demonstrates proficiency in Java programming, database design, software architecture, and professional development practices.

### What Went Well
- **Clean Architecture**: Successfully implemented a layered architecture with clear separation of concerns
- **Database Integration**: Smooth transition from CSV storage to SQLite with maintained functionality
- **Error Handling**: Comprehensive input validation and graceful error recovery
- **Code Quality**: Consistent naming conventions, proper encapsulation, and maintainable code structure
- **Testing**: Thorough test coverage ensuring reliability and correctness

### Technical Challenges Overcome
- **Data Migration**: Successfully migrated from file-based to database storage while preserving all functionality
- **Grade Calculation Logic**: Implemented complex weighted grade calculations with precision
- **Database Schema Design**: Created normalized schema with proper relationships and constraints
- **Cross-Platform Compatibility**: Ensured application works across different operating systems

### Requirements Satisfaction

#### Core Requirements Met:
✅ **Object-Oriented Design**: Proper use of classes, inheritance, and encapsulation  
✅ **Data Persistence**: Robust SQLite database implementation  
✅ **User Interface**: Intuitive console-based menu system  
✅ **Error Handling**: Comprehensive validation and exception management  
✅ **Documentation**: Complete JavaDoc and README documentation  
✅ **Testing**: Automated test suite for verification  
✅ **Professional Quality**: Production-ready code suitable for portfolio presentation  

#### Advanced Features Implemented:
✅ **Database Transactions**: ACID compliance for data integrity  
✅ **Flexible Grading Scales**: Customizable per-course letter grade mappings  
✅ **What-If Analysis**: Predictive grade calculation for academic planning  
✅ **Weighted Categories**: Complex grade calculation supporting multiple category weights  
✅ **Data Validation**: Multi-level validation ensuring data consistency  

### Design Element Mapping

| **Design Element** | **Implementation** | **Purpose** |
|-------------------|-------------------|-------------|
| **Entity Models** | `Course`, `Category`, `Assignment` classes | Represent core domain objects with validation |
| **Repository Layer** | `GradeRepository` class | Abstract database operations and provide caching |
| **Service Layer** | `GradeCalculator` class | Encapsulate business logic for grade calculations |
| **Application Layer** | `GradeTrackerApp` class | Handle user interaction and workflow orchestration |
| **Data Access** | JDBC with SQLite | Provide reliable, ACID-compliant data persistence |
| **Utility Classes** | `CsvUtil` class | Support legacy operations and future import/export |
| **Testing Framework** | `DatabaseTest` class | Ensure functionality and catch regressions |

This project successfully demonstrates the ability to design, implement, and test a complete software application using industry-standard practices and technologies. The codebase is structured for maintainability, extensibility, and professional presentation to potential employers.
