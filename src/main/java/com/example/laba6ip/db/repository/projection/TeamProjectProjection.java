package com.example.laba6ip.db.repository.projection;

import java.util.UUID;

public interface TeamProjectProjection {

    String getTeamName();

    UUID getProjectId();

    String getProjectName();

    long getTaskCount();
}
