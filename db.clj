(ns db
  (:require [clojure.string :as str])
  (:require [clojure.java.io :as io]))

; Check whether a file exists
(defn fileExists
  [filename]
  (.exists (io/file filename)))

; Split a line using |
(defn splitLine
  [line]
  (str/split line #"\|" -1))

; Convert empty string to nil
(defn emptyToNil
  [value]
  (if (= value "")
    nil
    value))

; Load a general data file into memory as vector of vectors
(defn loadData
  [filename]
  (if (fileExists filename)
    (vec (map splitLine (str/split-lines (slurp filename))))
    []))

; Normalize grade row because grade may be missing
(defn normalizeGradeRow
  [row]
  [(nth row 0)
   (nth row 1)
   (nth row 2)
   (emptyToNil (nth row 3))])

; Load grades file
(defn loadGrades
  [filename]
  (if (fileExists filename)
    (vec (map normalizeGradeRow
              (map splitLine (str/split-lines (slurp filename)))))
    []))

; Display the rows of a table
(defn displayData
  [table]
  (run! println table))

; Find one student by id
(defn getStudentById
  [students studid]
  (first (filter #(= (nth % 0) studid) students)))

; Find one course by id
(defn getCourseById
  [courses courseid]
  (first (filter #(= (nth % 0) courseid) courses)))

; Find one course by course name and number
(defn getCourseByNameAndNo
  [courses cname cno]
  (first (filter #(and (= (nth % 1) cname)
                       (= (nth % 2) cno))
                 courses)))

; Define semester ordering
(defn semesterOrder
  [semester]
  (let [parts (str/split semester #"-")
        year (read-string (nth parts 0))
        term (nth parts 1)
        termValue (cond
                    (= term "W") 1
                    (= term "S") 2
                    (= term "SU") 2
                    (= term "F") 3
                    :else 9)]
    [year termValue]))

; Grade conversion map
(def gradeMap
  {"A+" 4.3, "A" 4.0, "A-" 3.7
   "B+" 3.3, "B" 3.0, "B-" 2.7
   "C+" 2.3, "C" 2.0, "C-" 1.7
   "D+" 1.3, "D" 1.0, "D-" 0.7
   "F" 0.0})

; Get number of credits for a course
(defn getCredits
  [courses courseid]
  (read-string (nth (getCourseById courses courseid) 3)))

; Compute average of numbers
(defn average
  [nums]
  (if (= (count nums) 0)
    nil
    (/ (reduce + nums) (count nums))))

; Format number with 2 decimals
(defn format2
  [n]
  (if (nil? n)
    "nil"
    (format "%.2f" (double n))))

; Build one row of the student record
(defn buildStudentRecordRow
  [courses gradeRow]
  (let [courseRow (getCourseById courses (nth gradeRow 1))]
    [(nth courseRow 1)
     (nth courseRow 2)
     (nth courseRow 4)
     (nth gradeRow 2)
     (nth gradeRow 3)]))

; Get full student record
(defn getStudentRecord
  [students courses grades studid]
  (let [studentRow (getStudentById students studid)]
    (if (nil? studentRow)
      nil
      (let [studentName (str (nth studentRow 1) " " (nth studentRow 2))
            studentGrades (filter #(= (nth % 0) studid) grades)
            recordRows (map #(buildStudentRecordRow courses %) studentGrades)
            sortedRows (sort-by (fn [row]
                                  [(semesterOrder (nth row 3))
                                   (nth row 0)
                                   (read-string (nth row 1))])
                                recordRows)]
        {:studentInfo [(nth studentRow 0) studentName]
         :records sortedRows}))))

; Calculate GPA for a student
(defn calculateGPA
  [courses grades studid]
  (let [studentGrades (filter #(and (= (nth % 0) studid)
                                    (not (nil? (nth % 3))))
                              grades)
        weightedPoints (map (fn [row]
                              (* (get gradeMap (nth row 3))
                                 (getCredits courses (nth row 1))))
                            studentGrades)
        creditsList (map #(getCredits courses (nth % 1)) studentGrades)
        totalPoints (reduce + 0 weightedPoints)
        totalCredits (reduce + 0 creditsList)]
    (if (= totalCredits 0)
      nil
      (/ totalPoints totalCredits))))

; Get course averages by semester and grand average
(defn getCourseAverages
  [courses grades cname cno]
  (let [courseRow (getCourseByNameAndNo courses cname cno)]
    (if (nil? courseRow)
      nil
      (let [courseid (nth courseRow 0)
            courseLabel (str cname " " cno)
            courseGrades (filter #(= (nth % 1) courseid) grades)
            groupedGrades (group-by #(nth % 2) courseGrades)
            semesters (sort-by semesterOrder (keys groupedGrades))
            resultRows
            (map (fn [semester]
                   (let [rows (get groupedGrades semester)
                         numericGrades (map #(get gradeMap (nth % 3))
                                            (filter #(not (nil? (nth % 3))) rows))
                         avg (average numericGrades)]
                     [courseLabel semester avg]))
                 semesters)
            validAverages (filter #(not (nil? %)) (map #(nth % 2) resultRows))
            grandAvg (average validAverages)]
        {:rows resultRows
         :grandAvg grandAvg}))))