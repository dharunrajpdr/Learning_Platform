package dao;

import entity.Enrolment;
import entity.UserType;
import exception.CourseFullException;
import exception.DatabaseOperationException;
import exception.DuplicateEnrolmentException;
import exception.InvalidEnrolmentException;
import exception.InvalidCourseException;
import exception.RecordNotFoundException;
import exception.UnauthorizedOperationException;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class EnrolmentService implements IEnrolmentService {
    @Override
    public Enrolment enrol(int employeeId, int courseId)
            throws DatabaseOperationException, DuplicateEnrolmentException,
            InvalidEnrolmentException, InvalidCourseException, RecordNotFoundException {
        validateIds(employeeId, courseId);
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                CourseDetails course = lockCourse(connection, courseId);
                if (!"ACTIVE".equals(course.status())) {
                    throw new InvalidCourseException("Course is not active.");
                }
                ensureEmployeeExists(connection, employeeId);
                if (enrolmentExists(connection, employeeId, courseId)) {
                    throw new DuplicateEnrolmentException(
                            "Employee is already registered for this course.");
                }

                int occupiedSeats = countEnrolled(connection, courseId);
                String status = EnrolmentPolicy.initialStatus(
                        occupiedSeats, course.capacity());
                Integer waitlistPosition = "WAITLISTED".equals(status)
                        ? EnrolmentPolicy.nextWaitlistPosition(
                                maximumWaitlistPosition(connection, courseId))
                        : null;
                Enrolment enrolment = insert(connection, employeeId, courseId,
                        status, waitlistPosition);
                connection.commit();
                return enrolment;
            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (DuplicateEnrolmentException | InvalidEnrolmentException
                 | InvalidCourseException | RecordNotFoundException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DatabaseOperationException("Unable to enrol employee.", exception);
        }
    }

    @Override
    public Enrolment updateStatus(int enrolmentId, String status)
            throws DatabaseOperationException, RecordNotFoundException,
            CourseFullException, InvalidEnrolmentException, InvalidCourseException {
        if (enrolmentId <= 0) {
            throw new InvalidEnrolmentException("Enrolment id must be greater than zero.");
        }
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int courseId = findCourseId(connection, enrolmentId);
                CourseDetails course = lockCourse(connection, courseId);
                Enrolment existing = findByIdForUpdate(connection, enrolmentId);
                EnrolmentPolicy.validateTransition(existing.getStatus(), status);
                if ("ENROLLED".equals(status) && !"ACTIVE".equals(course.status())) {
                    throw new InvalidCourseException("Course is not active.");
                }
                if ("ENROLLED".equals(status)
                        && countEnrolled(connection, existing.getCourseId()) >= course.capacity()) {
                    throw new CourseFullException(
                            "Course is full; waitlisted enrolment cannot be promoted.");
                }
                updateStatus(connection, enrolmentId, status);
                Enrolment updated = findById(connection, enrolmentId);
                connection.commit();
                return updated;
            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (RecordNotFoundException | CourseFullException
                 | InvalidEnrolmentException | InvalidCourseException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to update enrolment status.", exception);
        }
    }

    @Override
    public Enrolment markCompleted(int enrolmentId, UserType actorType)
            throws DatabaseOperationException, RecordNotFoundException,
            InvalidEnrolmentException, UnauthorizedOperationException {
        CourseCompletionPolicy.validateAuthority(actorType);
        if (enrolmentId <= 0) {
            throw new InvalidEnrolmentException("Enrolment id must be greater than zero.");
        }
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Enrolment enrolment = findByIdForUpdate(connection, enrolmentId);
                CourseCompletionPolicy.validateEligibility(enrolment.getStatus());
                updateRelatedEmployeeSkills(connection, enrolment);
                markCompleted(connection, enrolmentId);
                Enrolment completed = findById(connection, enrolmentId);
                connection.commit();
                return completed;
            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (RecordNotFoundException | InvalidEnrolmentException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to complete enrolment and update employee skills.", exception);
        }
    }

    @Override
    public List<Enrolment> findByEmployeeId(int employeeId)
            throws DatabaseOperationException {
        return findMany("WHERE employee_id = ? ORDER BY enrolled_at, enrolment_id",
                employeeId);
    }

    @Override
    public List<Enrolment> findByCourseId(int courseId)
            throws DatabaseOperationException {
        return findMany("WHERE course_id = ? ORDER BY enrolled_at, enrolment_id",
                courseId);
    }

    @Override
    public List<Enrolment> findWaitlistByCourseId(int courseId)
            throws DatabaseOperationException {
        return findMany("WHERE course_id = ? AND status = 'WAITLISTED' "
                + "ORDER BY waitlist_position, enrolled_at, enrolment_id", courseId);
    }

    private CourseDetails lockCourse(Connection connection, int courseId)
            throws SQLException, RecordNotFoundException {
        String sql = "SELECT capacity, status FROM courses WHERE course_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new RecordNotFoundException("Course not found: " + courseId);
                }
                return new CourseDetails(
                        resultSet.getInt("capacity"),
                        resultSet.getString("status"));
            }
        }
    }

    private void ensureEmployeeExists(Connection connection, int employeeId)
            throws SQLException, RecordNotFoundException {
        String sql = "SELECT employee_id FROM employees WHERE employee_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new RecordNotFoundException("Employee not found: " + employeeId);
                }
            }
        }
    }

    private boolean enrolmentExists(Connection connection, int employeeId, int courseId)
            throws SQLException {
        String sql = "SELECT enrolment_id FROM enrolments "
                + "WHERE employee_id = ? AND course_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            statement.setInt(2, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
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

    private int maximumWaitlistPosition(Connection connection, int courseId)
            throws SQLException {
        String sql = "SELECT COALESCE(MAX(waitlist_position), 0) FROM enrolments "
                + "WHERE course_id = ? AND status = 'WAITLISTED'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    private Enrolment insert(Connection connection, int employeeId, int courseId,
                             String status, Integer waitlistPosition)
            throws SQLException, DatabaseOperationException, RecordNotFoundException {
        String sql = "INSERT INTO enrolments "
                + "(employee_id, course_id, status, waitlist_position) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, employeeId);
            statement.setInt(2, courseId);
            statement.setString(3, status);
            if (waitlistPosition == null) {
                statement.setNull(4, java.sql.Types.INTEGER);
            } else {
                statement.setInt(4, waitlistPosition);
            }
            statement.executeUpdate();
            int enrolmentId;
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DatabaseOperationException(
                            "Enrolment created but no generated id was returned.");
                }
                enrolmentId = keys.getInt(1);
            }
            return findById(connection, enrolmentId);
        }
    }

    private Enrolment findById(Connection connection, int enrolmentId)
            throws SQLException, RecordNotFoundException {
        String sql = "SELECT enrolment_id, employee_id, course_id, status, "
                + "waitlist_position, enrolled_at, completed_at "
                + "FROM enrolments WHERE enrolment_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrolmentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new RecordNotFoundException(
                            "Enrolment not found: " + enrolmentId);
                }
                return map(resultSet);
            }
        }
    }

    private int findCourseId(Connection connection, int enrolmentId)
            throws SQLException, RecordNotFoundException {
        String sql = "SELECT course_id FROM enrolments WHERE enrolment_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrolmentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new RecordNotFoundException(
                            "Enrolment not found: " + enrolmentId);
                }
                return resultSet.getInt("course_id");
            }
        }
    }

    private Enrolment findByIdForUpdate(Connection connection, int enrolmentId)
            throws SQLException, RecordNotFoundException {
        String sql = "SELECT enrolment_id, employee_id, course_id, status, "
                + "waitlist_position, enrolled_at, completed_at "
                + "FROM enrolments WHERE enrolment_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrolmentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new RecordNotFoundException(
                            "Enrolment not found: " + enrolmentId);
                }
                return map(resultSet);
            }
        }
    }

    private void updateStatus(Connection connection, int enrolmentId, String status)
            throws SQLException {
        String sql = "UPDATE enrolments SET status = ?, waitlist_position = NULL "
                + "WHERE enrolment_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, enrolmentId);
            statement.executeUpdate();
        }
    }

    private void updateRelatedEmployeeSkills(Connection connection, Enrolment enrolment)
            throws SQLException {
        String sql = "INSERT INTO employee_skills "
                + "(employee_id, skill_id, current_level) "
                + "SELECT ?, course_skill.skill_id, ? FROM course_skills course_skill "
                + "WHERE course_skill.course_id = ? "
                + "ON DUPLICATE KEY UPDATE current_level = "
                + "LEAST(current_level + ?, 5)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrolment.getEmployeeId());
            statement.setInt(2, CourseCompletionPolicy.SKILL_LEVEL_GAIN);
            statement.setInt(3, enrolment.getCourseId());
            statement.setInt(4, CourseCompletionPolicy.SKILL_LEVEL_GAIN);
            statement.executeUpdate();
        }
    }

    private void markCompleted(Connection connection, int enrolmentId)
            throws SQLException, InvalidEnrolmentException {
        String sql = "UPDATE enrolments SET status = 'COMPLETED', "
                + "completed_at = CURRENT_TIMESTAMP, waitlist_position = NULL "
                + "WHERE enrolment_id = ? AND status = 'ENROLLED'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrolmentId);
            if (statement.executeUpdate() != 1) {
                throw new InvalidEnrolmentException(
                        "Only an enrolled employee can complete a course.");
            }
        }
    }

    private List<Enrolment> findMany(String filter, int id)
            throws DatabaseOperationException {
        String sql = "SELECT enrolment_id, employee_id, course_id, status, "
                + "waitlist_position, enrolled_at, completed_at "
                + "FROM enrolments " + filter;
        List<Enrolment> enrolments = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    enrolments.add(map(resultSet));
                }
            }
            return enrolments;
        } catch (SQLException exception) {
            throw new DatabaseOperationException("Unable to retrieve enrolments.", exception);
        }
    }

    private Enrolment map(ResultSet resultSet) throws SQLException {
        Timestamp enrolledAt = resultSet.getTimestamp("enrolled_at");
        Timestamp completedAt = resultSet.getTimestamp("completed_at");
        int position = resultSet.getInt("waitlist_position");
        Integer waitlistPosition = resultSet.wasNull() ? null : position;
        return new Enrolment(
                resultSet.getInt("enrolment_id"),
                resultSet.getInt("employee_id"),
                resultSet.getInt("course_id"),
                resultSet.getString("status"),
                waitlistPosition,
                enrolledAt == null ? null : enrolledAt.toLocalDateTime(),
                completedAt == null ? null : completedAt.toLocalDateTime());
    }

    private void validateIds(int employeeId, int courseId)
            throws InvalidEnrolmentException {
        if (employeeId <= 0 || courseId <= 0) {
            throw new InvalidEnrolmentException(
                    "Employee and course ids must be greater than zero.");
        }
    }

    private void rollback(Connection connection, Exception original)
            throws SQLException {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            rollbackFailure.addSuppressed(original);
            throw rollbackFailure;
        }
    }

    private record CourseDetails(int capacity, String status) {
    }
}
