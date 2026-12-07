package dao;

import entity.CourseCompletionSummary;
import entity.SkillDemandSummary;
import exception.ProjectException;

import java.util.List;

public interface IReportingService {
    List<CourseCompletionSummary> findCourseCompletionReport() throws ProjectException;
    List<SkillDemandSummary> findMostRequiredSkillsReport() throws ProjectException;
}
