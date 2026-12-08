CREATE OR REPLACE VIEW vw_employee_skill_gap AS
SELECT
    e.employee_id,
    e.first_name,
    e.last_name,
    r.role_id,
    r.role_name,
    s.skill_id,
    s.skill_name,
    rsr.required_level,
    COALESCE(es.current_level, 0) AS current_level,
    GREATEST(rsr.required_level - COALESCE(es.current_level, 0), 0) AS skill_gap,
    CASE
        WHEN es.employee_id IS NULL THEN 'MISSING'
        WHEN es.current_level < rsr.required_level THEN 'BELOW_REQUIRED'
        ELSE 'MEETS_OR_EXCEEDS'
    END AS skill_status,
    SUM(GREATEST(rsr.required_level - COALESCE(es.current_level, 0), 0))
        OVER (PARTITION BY e.employee_id, r.role_id) AS total_gap_score
FROM employees e
CROSS JOIN roles r
JOIN role_skill_requirements rsr ON rsr.role_id = r.role_id
JOIN skills s ON rsr.skill_id = s.skill_id
LEFT JOIN employee_skills es
    ON es.employee_id = e.employee_id
   AND es.skill_id = s.skill_id;

CREATE OR REPLACE VIEW vw_course_completion_report AS
SELECT
    c.course_id,
    c.course_name,
    COUNT(CASE WHEN e.status IN ('ENROLLED', 'COMPLETED')
        THEN e.enrolment_id END) AS eligible_enrolments,
    COUNT(CASE WHEN e.status = 'COMPLETED'
        THEN e.enrolment_id END) AS completed_count,
    COALESCE(ROUND(
        100.0 * COUNT(CASE WHEN e.status = 'COMPLETED'
            THEN e.enrolment_id END)
        / NULLIF(COUNT(CASE WHEN e.status IN ('ENROLLED', 'COMPLETED')
            THEN e.enrolment_id END), 0),
        2
    ), 0) AS completion_rate_percent
FROM courses c
LEFT JOIN enrolments e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name;

CREATE OR REPLACE VIEW vw_most_required_skills AS
SELECT
    s.skill_id,
    s.skill_name,
    COUNT(rsr.skill_id) AS required_frequency
FROM skills s
JOIN role_skill_requirements rsr ON rsr.skill_id = s.skill_id
GROUP BY s.skill_id, s.skill_name;

SET @employee_id = 1;
SET @target_role_id = 2;

SELECT
    employee_id,
    first_name,
    last_name,
    role_name,
    skill_name,
    required_level,
    current_level,
    skill_gap,
    skill_status,
    total_gap_score
FROM vw_employee_skill_gap
WHERE employee_id = @employee_id
  AND role_id = @target_role_id
ORDER BY skill_gap DESC, skill_name;

SELECT
    course_name,
    eligible_enrolments,
    completed_count,
    completion_rate_percent
FROM vw_course_completion_report
ORDER BY completion_rate_percent DESC, course_name ASC;

SELECT
    skill_name,
    required_frequency
FROM vw_most_required_skills
ORDER BY required_frequency DESC, skill_name ASC;
