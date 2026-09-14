# Student Information System — Clojure

A command-line Student Information System developed in Clojure.

This project was created as part of COMP 348 and focuses on functional programming, file processing, data manipulation, and modular program design.

## Overview

The application loads student, course, and grade information from text files and provides an interactive menu to query and process the data.

The program is organized into separate modules for application startup, database operations, and user interaction.

## Features

- Display all courses
- Display all students
- Display all grades
- Search and display a student's academic record
- Calculate a student's GPA
- Calculate course averages by semester
- Calculate an overall course average
- Handle missing grades
- Sort academic records by semester and course

## Technologies

- Clojure
- Clojure CLI
- Functional programming
- File I/O
- Data processing with vectors, maps, filtering, grouping and sorting

## Project Structure

```text
A3comp348/
├── app.clj
├── db.clj
├── menu.clj
├── deps.edn
├── students.txt
├── courses.txt
└── grades.txt
