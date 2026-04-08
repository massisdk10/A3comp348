(ns app
  (:require [db])
  (:require [menu]))

(def coursesDB (db/loadData "courses.txt"))
(def studentsDB (db/loadData "students.txt"))
(def gradesDB (db/loadGrades "grades.txt"))

(menu/menu studentsDB coursesDB gradesDB)