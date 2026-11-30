package dao;

import entity.SkillGapItem;
import entity.SkillGapReport;
import exception.DatabaseOperationException;
import exception.RecordNotFoundException;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SkillGapAnalysisService implements ISkillGapAnalysisService {
    @Override
    public SkillGapReport analyze(int employeeId, int targetRoleId)
            throws DatabaseOperationException, RecordNotFoundException {
        String identitySql = "SELECT e.first_name, e.last_name, r.role_name "
                + "FROM employees e CROSS JOIN roles r "
                + "WHERE e.employee_id = ? AND r.role_id = ?";
        String gapsSql = "SELECT s.skill_id, s.skill_name, "
                + "COALESCE(es.current_level, 0) AS current_level, "
                + "rsr.required_level "
                + "FROM role_skill_requirements rsr "
                + "JOIN skills s ON s.skill_id = rsr.skill_id "
                + "LEFT JOIN employee_skills es "
                + "ON es.employee_id = ? AND es.skill_id = rsr.skill_id "
                + "WHERE rsr.role_id = ? ORDER BY s.skill_name";
        try (Connection connection = DBConnection.getConnection()) {
            String employeeName;
            String roleName;
            try (PreparedStatement identityStatement =
                         connection.prepareStatement(identitySql)) {
                identityStatement.setInt(1, employeeId);
                identityStatement.setInt(2, targetRoleId);
                try (ResultSet identity = identityStatement.executeQuery()) {
                    if (!identity.next()) {
                        throw new RecordNotFoundException(
                                "Employee or target role was not found.");
                    }
                    employeeName = identity.getString("first_name") + " "
                            + identity.getString("last_name");
                    roleName = identity.getString("role_name");
                }
            }

            List<SkillGapItem> skillGaps = new ArrayList<>();
            try (PreparedStatement gapsStatement = connection.prepareStatement(gapsSql)) {
                gapsStatement.setInt(1, employeeId);
                gapsStatement.setInt(2, targetRoleId);
                try (ResultSet resultSet = gapsStatement.executeQuery()) {
                    while (resultSet.next()) {
                        skillGaps.add(new SkillGapItem(
                                resultSet.getInt("skill_id"),
                                resultSet.getString("skill_name"),
                                resultSet.getInt("current_level"),
                                resultSet.getInt("required_level")));
                    }
                }
            }
            return new SkillGapReport(
                    employeeId, employeeName, targetRoleId, roleName, skillGaps);
        } catch (SQLException exception) {
            throw new DatabaseOperationException(
                    "Unable to calculate employee skill gaps.", exception);
        }
    }
}
