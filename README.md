# Student Management System

A Java and frontend-based Student Management System built for CodSoft Task 3.

## Features

- Add new student records
- Edit existing student information
- Remove students by roll number
- Search students by roll number, name, course, grade, email, or phone
- Display all saved students
- Validate required fields, email format, and 10-digit phone numbers
- Store Java console records in `students.txt`
- Store frontend records in browser local storage

## Project Files

- `Student.java` - student model class
- `StudentManagementSystem.java` - Java console application and file handling
- `index.html` - frontend user interface
- `style.css` - frontend styling
- `script.js` - frontend logic and local storage handling

## Run the Java Console App

```bash
javac --release 8 Student.java StudentManagementSystem.java
java StudentManagementSystem
```

## Run the Frontend App

Open `index.html` in any modern browser.

You can also host it locally:

```bash
python -m http.server 5500
```

Then visit:

```text
http://localhost:5500/index.html
```
