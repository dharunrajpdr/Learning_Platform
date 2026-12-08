package dao;

import entity.CourseCompletionSummary;
import entity.SkillDemandSummary;
import exception.DatabaseOperationException;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportingService implements IReportingService {
    @Override
    public List<CourseCompletionSummary> findCourseCompletionReport()
            throws DatabaseOperationException {
        String sql = "SELECT c.course_id, c.course_name, "
                + "COUNT(CASE WHEN e.status IN ('ENROLLED', 'COMPLETED') THEN 1 END) "
                + "AS eligible_enrolments, "
                + "COUNT(CASE WHEN e.status = 'COMPLETED' THEN 1 END) "
                + "AS completed_enrolments, "
                + "COALESCE(ROUND(100.0 * "
                + "COUNT(CASE WHEN e.status = 'COMPLETED' THEN 1 END) / "
                + "NULLIF(COUNT(CASE WHEN e.status IN ('ENROLLED', 'COMPLETED') "
                + "THEN 1 END), 0), 2), 0) AS completion_rate_percent "
                + "FROM courses c LEFT JOIN enrolments e ON e.course_id = c.course_id "
                + "GROUP BY c.course_id, c.course_name ORDER BY c.course_name";
        List<CourseCompletionSummary> results = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                results.add(new CourseCompletionSummary(
                        resultSet.getInt("course_id"),
                        resultSet.getString("course_name"),
                        resultSet.getInt("eligible_enrolments"),
                        resultSet.getInt("completed_enrolments"),
                        resultSet.getDouble("completion_rate_percent")));
            }
            return results;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to retrieve course completion report.", exception);
        }
    }

    @Override
    public List<SkillDemandSummary> findMostRequiredSkillsReport()
            throws DatabaseOperationException {
        String sql = "SELECT s.skill_id, s.skill_name, "
                + "COUNT(rsr.skill_id) AS required_frequency "
                + "FROM skills s JOIN role_skill_requirements rsr "
                + "ON rsr.skill_id = s.skill_id "
                + "GROUP BY s.skill_id, s.skill_name "
                + "ORDER BY required_frequency DESC, s.skill_name";
        List<SkillDemandSummary> results = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                results.add(new SkillDemandSummary(
                        resultSet.getInt("skill_id"),
                        resultSet.getString("skill_name"),
                        resultSet.getInt("required_frequency")));
            }
            return results;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to retrieve most-required-skills report.", exception);
        }
    }
}
