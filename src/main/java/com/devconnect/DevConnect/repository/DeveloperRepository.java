package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    Optional<Developer> findByEmail(String email);
    Optional<Developer> findByPhoneNumber(String phoneNumber);
    Optional<Developer> findByLinkedInURL(String linkedInURL);
    Optional<Developer> findByGithubInURL(String githubInURL);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);
}
