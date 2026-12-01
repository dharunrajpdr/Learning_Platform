package dao;

import entity.CourseSkill;
import exception.DatabaseOperationException;
import exception.InvalidCourseException;
import exception.InvalidSkillLevelException;
import exception.RecordNotFoundException;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseSkillService implements ICourseSkillService {
    @Override
    public CourseSkill add(CourseSkill courseSkill)
            throws DatabaseOperationException, InvalidCourseException,
            InvalidSkillLevelException {
        validate(courseSkill);
        String sql = "INSERT INTO course_skills (course_id, skill_id, skill_level_gain) "
                + "VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, courseSkill);
            statement.executeUpdate();
            return courseSkill;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to map skill to course; verify course and skill ids.", exception);
        }
    }

    @Override
    public List<CourseSkill> findByCourseId(int courseId)
            throws DatabaseOperationException {
        String sql = "SELECT course_id, skill_id, skill_level_gain "
                + "FROM course_skills WHERE course_id = ? ORDER BY skill_id";
        List<CourseSkill> mappings = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    mappings.add(map(resultSet));
                }
            }
            return mappings;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to retrieve course-skill mappings.", exception);
        }
    }

    @Override
    public CourseSkill update(CourseSkill courseSkill)
            throws DatabaseOperationException, InvalidCourseException,
            InvalidSkillLevelException, RecordNotFoundException {
        validate(courseSkill);
        String sql = "UPDATE course_skills SET skill_level_gain = ? "
                + "WHERE course_id = ? AND skill_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseSkill.getSkillLevelGain());
            statement.setInt(2, courseSkill.getCourseId());
            statement.setInt(3, courseSkill.getSkillId());
            if (statement.executeUpdate() == 0) {
                throw new RecordNotFoundException("Course-skill mapping not found.");
            }
            return courseSkill;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to update course-skill mapping.", exception);
        }
    }

    @Override
    public boolean remove(int courseId, int skillId) throws DatabaseOperationException {
        String sql = "DELETE FROM course_skills WHERE course_id = ? AND skill_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            statement.setInt(2, skillId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to remove course-skill mapping.", exception);
        }
    }

    private void validate(CourseSkill courseSkill)
            throws InvalidCourseException, InvalidSkillLevelException {
        if (courseSkill == null) {
            throw new InvalidCourseException("Course-skill mapping is required.");
        }
        try {
            courseSkill.validate();
        } catch (IllegalArgumentException exception) {
            String message = exception.getMessage();
            if (message != null && message.contains("gain")) {
                throw new InvalidSkillLevelException(message);
            }
            throw new InvalidCourseException(message);
        }
    }

    private void bind(PreparedStatement statement, CourseSkill courseSkill)
            throws SQLException {
        statement.setInt(1, courseSkill.getCourseId());
        statement.setInt(2, courseSkill.getSkillId());
        statement.setInt(3, courseSkill.getSkillLevelGain());
    }

    private CourseSkill map(ResultSet resultSet) throws SQLException {
        return new CourseSkill(
                resultSet.getInt("course_id"),
                resultSet.getInt("skill_id"),
                resultSet.getInt("skill_level_gain"));
    }
}
