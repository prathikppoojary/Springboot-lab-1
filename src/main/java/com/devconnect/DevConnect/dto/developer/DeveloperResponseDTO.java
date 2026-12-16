package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

public class DeveloperResponseDTO {
    private Long developerId;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private List<String> skills;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {}


    public void setDeveloperId(Long developerId) { this.developerId = developerId; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setBio(String bio) { this.bio = bio; }
    public void setCity(String city) { this.city = city; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public void setLinkedInURL(String linkedInURL) { this.linkedInURL = linkedInURL; }
    public void setGithubInURL(String githubInURL) { this.githubInURL = githubInURL; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Long getDeveloperId() { return developerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getBio() { return bio; }
    public String getCity() { return city; }
    public List<String> getSkills() { return skills; }
    public String getLinkedInURL() { return linkedInURL; }
    public String getGithubInURL() { return githubInURL; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
