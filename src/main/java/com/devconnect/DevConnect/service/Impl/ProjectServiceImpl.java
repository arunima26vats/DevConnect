package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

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
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return projectRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }

        return projectRepository.findByDeveloperId(id)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        if (dto.getOwnerId() == null) {
            throw new IllegalArgumentException("ownerId is required");
        }

        Developer owner = developerRepository.findById(dto.getOwnerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Developer", "id", dto.getOwnerId()));

        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(dto.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(resolveSkills(dto.getTechStack()));

        return toDTO(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project project = projectRepository.findById(id).orElse(null);

        if (project == null) {
            return null;
        }

        if (dto.getOwnerId() == null) {
            throw new IllegalArgumentException("ownerId is required");
        }

        Developer owner = developerRepository.findById(dto.getOwnerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Developer", "id", dto.getOwnerId()));

        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(dto.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(resolveSkills(dto.getTechStack()));

        return toDTO(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project project = projectRepository.findById(id).orElse(null);

        if (project == null) {
            return null;
        }

        if (dto.getProjectTitle() != null) {
            project.setProjectTitle(dto.getProjectTitle());
        }

        if (dto.getDescription() != null) {
            project.setDescription(dto.getDescription());
        }

        if (dto.getGithubUrl() != null) {
            project.setGithubUrl(dto.getGithubUrl());
        }

        if (dto.getOwnerId() != null) {
            Developer owner = developerRepository.findById(dto.getOwnerId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Developer", "id", dto.getOwnerId()));

            project.setOwner(owner);
        }

        if (dto.getTechStack() != null) {
            project.setTechStack(resolveSkills(dto.getTechStack()));
        }

        return toDTO(projectRepository.save(project));
    }

    private List<Skill> resolveSkills(List<String> names) {
        List<Skill> skills = new ArrayList<>();

        if (names == null) {
            return skills;
        }

        for (String name : names) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Skill", "name", name));

            if (!skills.contains(skill)) {
                skills.add(skill);
            }
        }

        return skills;
    }

    private ProjectResponseDTO toDTO(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();

        dto.setProjectId(project.getProjectId());
        dto.setProjectTitle(project.getProjectTitle());
        dto.setDescription(project.getDescription());
        dto.setGithubUrl(project.getGithubUrl());
        dto.setOwnerId(project.getOwner() == null
                ? null : project.getOwner().getDeveloperId());
        dto.setTechStack(project.getTechStack() == null
                ? new ArrayList<>()
                : project.getTechStack().stream()
                    .map(Skill::getName)
                    .toList());
        dto.setCreatedAt(project.getCreatedAt());

        return dto;
    }
}