package com.zengantt.server.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 需求查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StoryQueryRequest extends PageRequest {

    private Integer productId;
    private Integer projectId;
    private String status;
    private String stage;
    private Integer pri;
    private String assignedTo;
    private String keyword;
    private String startDate;
    private String endDate;
}
