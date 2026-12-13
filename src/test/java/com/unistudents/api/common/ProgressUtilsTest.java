package com.unistudents.api.common;

import gr.unistudents.services.student.models.Course;
import gr.unistudents.services.student.models.ExamGrade;
import gr.unistudents.services.student.models.Progress;
import gr.unistudents.services.student.models.Semester;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class ProgressUtilsTest {

    @Test
    public void failedRetakeKeepsCoursePassed() {
        ExamGrade retake = exam(3.0, false);
        Course course = course(retake, exam(5.0, true));

        Progress progress = populate(course);

        assertEquals(1, progress.passedCourses.intValue());
        assertEquals(0, progress.failedCourses.intValue());
        assertEquals(5.0, progress.averageGrade, 0.001);
        assertEquals(1, progress.semesters.get(0).passedCourses.intValue());
        assertEquals(0, progress.semesters.get(0).failedCourses.intValue());
        // The latest attempt is still returned as it is
        assertSame(retake, course.latestExamGrade);
    }

    @Test
    public void failedRetakeCountsBestPassedGrade() {
        Progress progress = populate(course(exam(2.0, false), exam(6.0, true), exam(7.0, true), exam(5.0, true)));

        assertEquals(7.0, progress.averageGrade, 0.001);
    }

    @Test
    public void courseThatWasNeverPassedIsFailed() {
        Progress progress = populate(course(exam(3.0, false), exam(4.0, false)));

        assertEquals(0, progress.passedCourses.intValue());
        assertEquals(1, progress.failedCourses.intValue());
        assertNull(progress.averageGrade);
    }

    @Test
    public void passedLatestGradeIsCountedAsBefore() {
        Progress progress = populate(course(exam(6.0, true), exam(3.0, false), exam(5.0, true)));

        assertEquals(1, progress.passedCourses.intValue());
        assertEquals(6.0, progress.averageGrade, 0.001);
    }

    @Test
    public void failedCourseWithoutHistoryIsFailed() {
        Course course = course(exam(3.0, false));
        course.examGradeHistory = null;

        assertEquals(1, populate(course).failedCourses.intValue());
    }

    private static Progress populate(Course course) {
        Semester semester = new Semester();
        semester.courses = new ArrayList<>(Arrays.asList(course));

        Progress progress = new Progress();
        progress.semesters = new ArrayList<>(Arrays.asList(semester));
        return ProgressUtils.populate(progress);
    }

    private static Course course(ExamGrade latest, ExamGrade... history) {
        Course course = new Course();
        course.latestExamGrade = latest;
        course.examGradeHistory = new ArrayList<>(Arrays.asList(history));
        return course;
    }

    private static ExamGrade exam(Double grade, boolean isPassed) {
        ExamGrade examGrade = new ExamGrade();
        examGrade.grade = grade;
        examGrade.isPassed = isPassed;
        return examGrade;
    }
}
