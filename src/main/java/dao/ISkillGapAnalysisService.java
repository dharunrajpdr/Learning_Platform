package dao;

import entity.SkillGapReport;
import exception.ProjectException;

public interface ISkillGapAnalysisService {
    SkillGapReport analyze(int employeeId, int targetRoleId) throws ProjectException;
}
