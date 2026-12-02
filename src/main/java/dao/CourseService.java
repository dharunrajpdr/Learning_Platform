package dao;

import entity.Course;
import exception.DatabaseOperationException;
import exception.InvalidCourseException;
import exception.RecordNotFoundException;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourseService implements ICourseService {
    @Override
    public Course create(Course course)
            throws DatabaseOperationException, InvalidCourseException {
        validate(course);
        String sql = "INSERT INTO courses (course_name, description, capacity, status) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, course);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DatabaseOperationException(
                            "Course was created but no generated id was returned.");
                }
                course.setCourseId(keys.getInt(1));
            }
            return course;
        } catch (SQLException exception) {
            throw new DatabaseOperationException("Unable to create course.", exception);
        }
    }

    @Override
    public Optional<Course> findById(int courseId) throws DatabaseOperationException {
        String sql = "SELECT course_id, course_name, description, capacity, status "
                + "FROM courses WHERE course_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseOperationException("Unable to retrieve course.", exception);
        }
    }

    @Override
    public List<Course> findAll() throws DatabaseOperationException {
        String sql = "SELECT course_id, course_name, description, capacity, status "
                + "FROM courses ORDER BY course_name";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                courses.add(map(resultSet));
            }
            return courses;
        } catch (SQLException exception) {
            throw new DatabaseOperationException("Unable to retrieve courses.", exception);
        }
    }

    @Override
    public Course update(Course course)
            throws DatabaseOperationException, InvalidCourseException,
            RecordNotFoundException {
        validate(course);
        String sql = "UPDATE courses SET course_name = ?, description = ?, "
                + "capacity = ?, status = ? WHERE course_id = ?";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                lockCourse(connection, course.getCourseId());
                int enrolledCount = countEnrolled(connection, course.getCourseId());
                EnrolmentPolicy.validateCapacity(enrolledCount, course.getCapacity());
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    bind(statement, course);
                    statement.setInt(5, course.getCourseId());
                    statement.executeUpdate();
                }
                connection.commit();
                return course;
            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (RecordNotFoundException | InvalidCourseException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DatabaseOperationException("Unable to update course.", exception);
        }
    }

    @Override
    public boolean delete(int courseId) throws DatabaseOperationException {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to delete course; it may be referenced by enrolments.", exception);
        }
    }

    private void validate(Course course)
            throws InvalidCourseException {
        if (course == null) {
            throw new InvalidCourseException("Course is required.");
        }
        try {
            course.validate();
        } catch (IllegalArgumentException exception) {
            throw new InvalidCourseException(exception.getMessage());
        }
        if (!"ACTIVE".equals(course.getStatus()) && !"INACTIVE".equals(course.getStatus())) {
            throw new InvalidCourseException("Course status must be ACTIVE or INACTIVE.");
        }
    }

    private void bind(PreparedStatement statement, Course course) throws SQLException {
        statement.setString(1, course.getCourseName());
        statement.setString(2, course.getDescription());
        statement.setInt(3, course.getCapacity());
        statement.setString(4, course.getStatus());
    }

    private Course map(ResultSet resultSet) throws SQLException {
        return new Course(
                resultSet.getInt("course_id"),
                resultSet.getString("course_name"),
                resultSet.getString("description"),
                resultSet.getInt("capacity"),
                resultSet.getString("status"));
    }

    private void lockCourse(Connection connection, int courseId)
            throws SQLException, RecordNotFoundException {
        String sql = "SELECT course_id FROM courses WHERE course_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new RecordNotFoundException("Course not found: " + courseId);
                }
            }
        }
    }

    private int countEnrolled(Connection connection, int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrolments "
                + "WHERE course_id = ? AND status = 'ENROLLED'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    private void rollback(Connection connection, Exception original) throws SQLException {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            rollbackFailure.addSuppressed(original);
            throw rollbackFailure;
        }
    }
}
