package com.zengantt.server.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TaskQueryRequest extends PageRequest {

    private Integer projectId;
    private Integer storyId;
    private String status;
    private String type;
    private Integer pri;
    private String assignedTo;
    private String keyword;
    private String deadlineStart;
    private String deadlineEnd;
}
