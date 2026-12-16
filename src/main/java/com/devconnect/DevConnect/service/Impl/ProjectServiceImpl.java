package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.Mapper.ProjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        checkRequiredFields(requestDTO.getTitle(), requestDTO.getDescription());
        if (requestDTO.getOwnerDeveloperId() == null) {
            throw new IllegalArgumentException("ownerDeveloperId is required");
        }
        Developer owner = developerRepository.findById(requestDTO.getOwnerDeveloperId()).orElse(null);
        if (owner == null) return null;

        Project project = new Project();
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setOwner(owner);
        project.setStatus(requestDTO.getStatus() == null ? ProjectStatus.OPEN : requestDTO.getStatus());
        addOwnerMembership(project, owner);

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectMapper::toResponse).toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectRepository.findById(projectId).map(ProjectMapper::toResponse).orElse(null);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project == null) return null;
        checkRequiredFields(requestDTO.getTitle(), requestDTO.getDescription());
        if (requestDTO.getOwnerDeveloperId() == null) {
            throw new IllegalArgumentException("ownerDeveloperId is required");
        }
        Developer owner = developerRepository.findById(requestDTO.getOwnerDeveloperId()).orElse(null);
        if (owner == null) return null;

        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus() == null ? ProjectStatus.OPEN : requestDTO.getStatus());
        changeOwner(project, owner);

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project project = projectRepository.findById(projectId).orElse(null);
        if (project == null) return null;

        if (requestDTO.getTitle() != null) {
            if (requestDTO.getTitle().isBlank()) throw new IllegalArgumentException("title cannot be blank");
            project.setTitle(requestDTO.getTitle());
        }
        if (requestDTO.getDescription() != null) {
            if (requestDTO.getDescription().isBlank()) throw new IllegalArgumentException("description cannot be blank");
            project.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.getStatus() != null) project.setStatus(requestDTO.getStatus());
        if (requestDTO.getOwnerDeveloperId() != null) {
            Developer owner = developerRepository.findById(requestDTO.getOwnerDeveloperId()).orElse(null);
            if (owner == null) return null;
            changeOwner(project, owner);
        }

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill).stream().map(ProjectMapper::toResponse).toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) return null;
        return projectRepository.findProjectsByDeveloperId(developerId).stream().map(ProjectMapper::toResponse).toList();
    }

    private void addOwnerMembership(Project project, Developer owner) {
        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setDeveloper(owner);
        member.setMemberRole(MemberRole.OWNER);
        project.getMembers().add(member);
    }

    private void changeOwner(Project project, Developer newOwner) {
        boolean newOwnerIsMember = false;
        for (ProjectMember member : project.getMembers()) {
            if (member.getDeveloper().getDeveloperId().equals(newOwner.getDeveloperId())) {
                member.setMemberRole(MemberRole.OWNER);
                newOwnerIsMember = true;
            } else if (member.getMemberRole() == MemberRole.OWNER) {
                member.setMemberRole(MemberRole.CONTRIBUTOR);
            }
        }
        if (!newOwnerIsMember) addOwnerMembership(project, newOwner);
        project.setOwner(newOwner);
    }

    private void checkRequiredFields(String title, String description) {
        if (title == null || title.isBlank() || description == null || description.isBlank()) {
            throw new IllegalArgumentException("title and description are required");
        }
    }
}
