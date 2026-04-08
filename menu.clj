(ns menu
  (:require [clojure.string :as str])
  (:require [clojure.java.io :as io])
  (:require [db]))
  ; this is where you would also include/require the compress module

; Display the menu and ask the user for the option
(defn showMenu
  []
  (println "\n\n*** SIS Menu ***")
  (println "----------------\n")
  (println "1. Display Courses")
  (println "2. Display Students")
  (println "3. Display Grades")
  (println "4. Display Student Record")
  (println "5. Calculate GPA")
  (println "6. Course Average")
  (println "7. Exit")
  (do
    (print "\nEnter an option? ")
    (flush)
    (read-line)))

; Replace the println expression your own code (i.e. calling another function(s))
(defn option1
  [coursesDB] ;parm(s) can be provided here, if needed
  (db/displayData coursesDB))


; Replace the println expression your own code
(defn option2
  [studentsDB] ;parm(s) can be provided here, if needed
  (db/displayData studentsDB))

; Replace the println expression your own code
(defn option3
  [gradesDB] ;parm(s) can be provided here, if needed
  (db/displayData gradesDB))

(defn option4
  [studentsDB coursesDB gradesDB] ;parm(s) can be provided here, if needed
  (print "\nPlease enter student id => ")
  (flush)
  (let [studid (read-line)
        result (db/getStudentRecord studentsDB coursesDB gradesDB studid)]
    (if (nil? result)
      (println "Student not found")
      (do
        (println (:studentInfo result))
        (run! println (:records result))))))

(defn option5
  [coursesDB gradesDB] ;parm(s) can be provided here, if needed
  (print "\nPlease enter student id => ")
  (flush)
  (let [studid (read-line)
        gpa (db/calculateGPA coursesDB gradesDB studid)]
    (if (nil? gpa)
      (println "GPA: nil")
      (println "GPA:" (db/format2 gpa)))))

(defn option6
  [coursesDB gradesDB] ;parm(s) can be provided here, if needed
  (print "\nPlease enter course name => ")
  (flush)
  (let [cname (str/trim (read-line))]
    (print "Please enter course number => ")
    (flush)
    (let [cno (str/trim (read-line))
          result (db/getCourseAverages coursesDB gradesDB cname cno)]
      (if (nil? result)
        (println "Course not found")
        (do
          (run! (fn [row]
                  (println [(nth row 0)
                            (nth row 1)
                            (if (nil? (nth row 2))
                              nil
                              (db/format2 (nth row 2)))]))
                (:rows result))
          (println "Grand Avg:" (db/format2 (:grandAvg result))))))))

; If the menu selection is valid, call the relevant function to 
; process the selection
(defn processOption
  [option studentsDB coursesDB gradesDB] ; other parm(s) can be provided here, if needed
  (if (= option "1")
    (option1 coursesDB)
    (if (= option "2")
      (option2 studentsDB)
      (if (= option "3")
        (option3 gradesDB)  ; other args(s) can be passed here, if needed
        (if (= option "4")
          (option4 studentsDB coursesDB gradesDB)   ; other args(s) can be passed here, if needed
          (if (= option "5")
            (option5 coursesDB gradesDB)
            (if (= option "6")
              (option6 coursesDB gradesDB)
              (println "Invalid Option, please try again"))))))))

; Display the menu and get a menu item selection. Process the
; selection and then loop again to get the next menu selection
(defn menu
  [studentsDB coursesDB gradesDB] ; parm(s) can be provided here, if needed
  (let [option (str/trim (showMenu))]
    (if (= option "7")
      (println "\nGood Bye\n")
      (do
        (processOption option studentsDB coursesDB gradesDB)
        (recur studentsDB coursesDB gradesDB)))))   ; other args(s) can be passed here, if needed

; ------------------------------
; Run the program. You might want to prepare the data required for the mapping operations
; before you display the menu. You don't have to do this but it might make some things easier

; Database files (i.e. students.txt, etc.) will be provided in the *current directory*, during grading
; In general you need to read, process, and display the file contents 
; You may use Java's File class to check for existence. 

