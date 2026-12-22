package com.example.laba6ip.db.repository.projection;

import com.example.laba6ip.api.enums.TaskStatus;

public interface TaskStatusStatisticProjection {
    TaskStatus getStatus();

    long getTaskCount();
}
