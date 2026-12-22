package com.example.laba6ip.db.repository;

import com.example.laba6ip.db.repository.projection.TeamProjectProjection;
import com.example.laba6ip.db.table.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TeamRepository extends JpaRepository<Team, UUID>, JpaSpecificationExecutor<Team> {

    @Query("""
            select
                team.name as teamName,
                project.id as projectId,
                project.name as projectName,
                count(task) as taskCount
            from Team team
            join team.tasks task
            join task.project project
            where team.name = :teamName
            group by team.name, project.id, project.name
            order by project.name
            """)
    List<TeamProjectProjection> getProjects(@Param("teamName") String teamName);
}
