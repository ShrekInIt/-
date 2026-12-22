package com.example.laba6ip.db.repository;

import com.example.laba6ip.db.table.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID>, JpaSpecificationExecutor<Project> {
    List<Project> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String name,
            String description);
}
