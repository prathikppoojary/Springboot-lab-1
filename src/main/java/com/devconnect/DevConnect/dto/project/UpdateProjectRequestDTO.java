package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

public class UpdateProjectRequestDTO {
    private String title;
    private String description;
    private Long ownerDeveloperId;
    private ProjectStatus status;

    public UpdateProjectRequestDTO() {}
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getOwnerDeveloperId() { return ownerDeveloperId; }
    public void setOwnerDeveloperId(Long ownerDeveloperId) { this.ownerDeveloperId = ownerDeveloperId; }
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
}
