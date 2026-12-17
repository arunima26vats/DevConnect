
package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Project getProjectById(Long id) {
        return projectRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }
        return projectRepository.findByDeveloperId(id);
    }

    @Override
    public Project createProject(Project project) {
        if (project.getOwner() == null || project.getOwner().getDeveloperId() == null) {
            throw new IllegalArgumentException("owner.developerId is required");
        }

        Long ownerId = project.getOwner().getDeveloperId();

        Developer owner = developerRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Developer", "id", ownerId));

        project.setOwner(owner);
        project.setProjectId(null);

        if (project.getTechStack() != null) {
            List<Skill> skills = resolveSkills(project.getTechStack());
            project.getTechStack().clear();
            project.setTechStack(skills);
        }

        return projectRepository.save(project);
    }

    @Override
    public Project replaceProject(Long id, Project input) {
        Project existing = projectRepository.findById(id).orElse(null);
        if (existing == null) return null;

        existing.setProjectTitle(input.getProjectTitle());
        existing.setDescription(input.getDescription());
        existing.setGithubUrl(input.getGithubUrl());

        if (input.getOwner() != null && input.getOwner().getDeveloperId() != null) {
            Long ownerId = input.getOwner().getDeveloperId();

            Developer owner = developerRepository.findById(ownerId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Developer", "id", ownerId));

            existing.setOwner(owner);
        }

        if (input.getTechStack() != null) {
            List<Skill> skills = resolveSkills(input.getTechStack());
            existing.getTechStack().clear();
            existing.setTechStack(skills);
        }

        return projectRepository.save(existing);
    }

    @Override
    public Project updateProject(Long id, Map<String, Object> values) {
        Project project = projectRepository.findById(id).orElse(null);
        if (project == null) return null;

        if (values.containsKey("projectTitle") && values.get("projectTitle") != null) {
            project.setProjectTitle((String) values.get("projectTitle"));
        }

        if (values.containsKey("description") && values.get("description") != null) {
            project.setDescription((String) values.get("description"));
        }

        if (values.containsKey("githubUrl") && values.get("githubUrl") != null) {
            project.setGithubUrl((String) values.get("githubUrl"));
        }

        if (values.containsKey("ownerId") && values.get("ownerId") != null) {
            Long ownerId = ((Number) values.get("ownerId")).longValue();

            Developer owner = developerRepository.findById(ownerId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Developer", "id", ownerId));

            project.setOwner(owner);
        }

        if (values.get("techStack") instanceof List<?> names) {
            List<Skill> skills = new ArrayList<>();

            for (Object name : names) {
                if (!(name instanceof String)) {
                    throw new IllegalArgumentException(
                            "techStack must contain skill names");
                }

                String skillName = (String) name;

                Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Skill", "name", skillName));

                if (!skills.contains(skill)) {
                    skills.add(skill);
                }
            }

            project.getTechStack().clear();
            project.setTechStack(skills);
        }

        return projectRepository.save(project);
    }

    private List<Skill> resolveSkills(List<Skill> requestedSkills) {
        List<Skill> result = new ArrayList<>();

        for (Skill requested : requestedSkills) {
            if (requested.getName() == null) {
                throw new IllegalArgumentException(
                        "Each techStack item must contain a skill name");
            }

            String skillName = requested.getName();

            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Skill", "name", skillName));

            if (!result.contains(skill)) {
                result.add(skill);
            }
        }

        return result;
    }
}
