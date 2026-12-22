package com.example.laba6ip.db.repository.projection;

import java.util.UUID;

public interface ProjectTaskStatisticProjection {
    UUID getProjectId();

    long getTaskCount();
}
