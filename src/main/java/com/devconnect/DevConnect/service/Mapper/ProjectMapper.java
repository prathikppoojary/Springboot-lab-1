package com.devconnect.DevConnect.service.Mapper;

import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;

public class ProjectMapper {
    public static ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setProjectId(project.getProjectId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus().name());
        response.setOwnerDeveloperId(project.getOwner().getDeveloperId());
        response.setOwnerName(project.getOwner().getName());
        response.setMemberDeveloperIds(project.getMembers().stream()
                .map(ProjectMember::getDeveloper)
                .map(developer -> developer.getDeveloperId())
                .distinct()
                .sorted()
                .toList());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        return response;
    }
}
