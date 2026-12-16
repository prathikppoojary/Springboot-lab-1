package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponseDTO {
    private Long projectId;
    private String title;
    private String description;
    private String status;
    private Long ownerDeveloperId;
    private String ownerName;
    private List<Long> memberDeveloperIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {}


    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(String status) { this.status = status; }
    public void setOwnerDeveloperId(Long ownerDeveloperId) { this.ownerDeveloperId = ownerDeveloperId; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public void setMemberDeveloperIds(List<Long> memberDeveloperIds) { this.memberDeveloperIds = memberDeveloperIds; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Long getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public Long getOwnerDeveloperId() { return ownerDeveloperId; }
    public String getOwnerName() { return ownerName; }
    public List<Long> getMemberDeveloperIds() { return memberDeveloperIds; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
