package com.zengantt.server.dto.response;

import lombok.Data;

/**
 * SQL校验结果 DTO
 */
@Data
public class SqlValidateResultDTO {

    private Boolean valid;
    private String message;
    private Integer statementCount;
}
