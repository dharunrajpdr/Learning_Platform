package main;

import dao.IRoleService;
import dao.IRoleSkillRequirementService;
import dao.ISkillService;
import entity.Role;
import entity.RoleSkillRequirement;
import entity.Skill;
import exception.ProjectException;

import java.io.PrintStream;

public class ReferenceDataConsole {
    private final ConsoleInput input;
    private final PrintStream output;
    private final IRoleService roles;
    private final ISkillService skills;
    private final IRoleSkillRequirementService requirements;

    public ReferenceDataConsole(
            ConsoleInput input, PrintStream output, IRoleService roles,
            ISkillService skills, IRoleSkillRequirementService requirements) {
        this.input = input;
        this.output = output;
        this.roles = roles;
        this.skills = skills;
        this.requirements = requirements;
    }

    public void runRoles() throws ProjectException {
        boolean running = true;
        while (running) {
            output.println("\nRole Management");
            output.println("1. Create role");
            output.println("2. List roles");
            output.println("3. Update role");
            output.println("4. Delete role");
            output.println("5. Manage required skills");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> createRole();
                case 2 -> listRoles();
                case 3 -> updateRole();
                case 4 -> deleteRole();
                case 5 -> manageRequirements();
                case 0 -> running = false;
                default -> output.println("Invalid role menu option.");
            }
        }
    }

    public void runSkills() throws ProjectException {
        boolean running = true;
        while (running) {
            output.println("\nSkill Management");
            output.println("1. Create skill");
            output.println("2. List skills");
            output.println("3. Update skill");
            output.println("4. Delete skill");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> createSkill();
                case 2 -> listSkills();
                case 3 -> updateSkill();
                case 4 -> deleteSkill();
                case 0 -> running = false;
                default -> output.println("Invalid skill menu option.");
            }
        }
    }

    private void createRole() throws ProjectException {
        Role role = readRole(0);
        output.println("Created role #" + roles.create(role).getRoleId());
    }

    private void listRoles() throws ProjectException {
        for (Role role : roles.findAll()) {
            output.printf("#%d %s | %s%n", role.getRoleId(),
                    role.getRoleName(), role.getDescription());
        }
    }

    private void updateRole() throws ProjectException {
        int id = input.readPositiveInt("Role id: ");
        Role current = roles.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found."));
        output.println("Updated role #" + roles.update(readRole(current.getRoleId())).getRoleId());
    }

    private void deleteRole() throws ProjectException {
        int id = input.readPositiveInt("Role id: ");
        output.println(roles.delete(id) ? "Role deleted." : "Role not found.");
    }

    private void createSkill() throws ProjectException {
        output.println("Created skill #" + skills.create(readSkill(0)).getSkillId());
    }

    private void listSkills() throws ProjectException {
        for (Skill skill : skills.findAll()) {
            output.printf("#%d %s (%s) | %s%n", skill.getSkillId(),
                    skill.getSkillName(), skill.getCategory(), skill.getDescription());
        }
    }

    private void updateSkill() throws ProjectException {
        int id = input.readPositiveInt("Skill id: ");
        skills.findById(id).orElseThrow(() -> new IllegalArgumentException("Skill not found."));
        output.println("Updated skill #" + skills.update(readSkill(id)).getSkillId());
    }

    private void deleteSkill() throws ProjectException {
        int id = input.readPositiveInt("Skill id: ");
        output.println(skills.delete(id) ? "Skill deleted." : "Skill not found.");
    }

    private void manageRequirements() throws ProjectException {
        int roleId = input.readPositiveInt("Role id: ");
        boolean running = true;
        while (running) {
            output.println("1. List requirements");
            output.println("2. Add or update requirement");
            output.println("3. Remove requirement");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> listRequirements(roleId);
                case 2 -> upsertRequirement(roleId);
                case 3 -> removeRequirement(roleId);
                case 0 -> running = false;
                default -> output.println("Invalid requirement menu option.");
            }
        }
    }

    private void listRequirements(int roleId) throws ProjectException {
        for (RoleSkillRequirement requirement : requirements.findByRoleId(roleId)) {
            output.printf("Skill %d | required level %d%n",
                    requirement.getSkillId(), requirement.getRequiredLevel());
        }
    }

    private void upsertRequirement(int roleId) throws ProjectException {
        int skillId = input.readPositiveInt("Skill id: ");
        int level = input.readSkillLevel("Required skill level (1-5): ");
        RoleSkillRequirement requirement =
                new RoleSkillRequirement(roleId, skillId, level);
        boolean exists = requirements.findByRoleId(roleId).stream()
                .anyMatch(item -> item.getSkillId() == skillId);
        if (exists) {
            requirements.update(requirement);
            output.println("Requirement updated.");
        } else {
            requirements.create(requirement);
            output.println("Requirement added.");
        }
    }

    private void removeRequirement(int roleId) throws ProjectException {
        int skillId = input.readPositiveInt("Skill id: ");
        output.println(requirements.delete(roleId, skillId)
                ? "Requirement removed." : "Requirement not found.");
    }

    private Role readRole(int id) {
        String name = input.readRequiredText("Role name: ");
        String description = input.readOptionalText("Description (optional): ");
        return new Role(id, name, description);
    }

    private Skill readSkill(int id) {
        String name = input.readRequiredText("Skill name: ");
        String category = input.readRequiredText("Category: ");
        String description = input.readOptionalText("Description (optional): ");
        return new Skill(id, name, category, description);
    }
}
