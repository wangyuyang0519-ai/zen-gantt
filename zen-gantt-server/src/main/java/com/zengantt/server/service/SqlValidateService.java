package com.zengantt.server.service;

import com.zengantt.server.dto.response.SqlValidateResultDTO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SQL语法校验服务（基于正则表达式，轻量实现）
 */
@Service
public class SqlValidateService {

    // 支持的SQL关键字（DDL + DML）
    private static final List<String> VALID_KEYWORDS = Arrays.asList(
            "CREATE", "ALTER", "DROP", "TRUNCATE", "RENAME",
            "INSERT", "UPDATE", "DELETE", "REPLACE",
            "GRANT", "REVOKE", "COMMIT", "ROLLBACK"
    );

    // 禁止的关键字（查询类）
    private static final List<String> FORBIDDEN_KEYWORDS = Arrays.asList(
            "SELECT", "EXPLAIN", "DESCRIBE", "SHOW"
    );

    // 基本SQL语句正则
    private static final Pattern STATEMENT_PATTERN = Pattern.compile(
            "(CREATE|ALTER|DROP|TRUNCATE|INSERT|UPDATE|DELETE|REPLACE|GRANT|REVOKE)\\s+.+?;",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    // 检测SELECT语句（排除子查询场景，简单检测）
    private static final Pattern SELECT_PATTERN = Pattern.compile(
            "\\bSELECT\\b",
            Pattern.CASE_INSENSITIVE
    );

    public SqlValidateResultDTO validate(String sql) {
        SqlValidateResultDTO result = new SqlValidateResultDTO();

        if (!StringUtils.hasText(sql)) {
            result.setValid(false);
            result.setMessage("SQL内容为空");
            result.setStatementCount(0);
            return result;
        }

        String trimmed = sql.trim();

        // 1. 检查是否包含禁止的SELECT关键字
        Matcher selectMatcher = SELECT_PATTERN.matcher(trimmed);
        if (selectMatcher.find()) {
            result.setValid(false);
            result.setMessage("不允许包含SELECT查询语句（发布文档中的SQL应为DDL/DML）");
            result.setStatementCount(0);
            return result;
        }

        // 2. 按分号分割语句
        String[] rawStatements = trimmed.split(";");
        int validCount = 0;
        StringBuilder errors = new StringBuilder();

        for (String stmt : rawStatements) {
            String s = stmt.trim();
            if (s.isEmpty()) continue;

            // 检查是否以有效的SQL关键字开头
            boolean hasValidKeyword = false;
            String upperStmt = s.toUpperCase();
            for (String kw : VALID_KEYWORDS) {
                if (upperStmt.startsWith(kw + " ") || upperStmt.startsWith(kw + "\t") || upperStmt.equals(kw)) {
                    hasValidKeyword = true;
                    break;
                }
            }

            if (!hasValidKeyword) {
                // 检查是否以禁止关键字开头
                for (String kw : FORBIDDEN_KEYWORDS) {
                    if (upperStmt.startsWith(kw + " ")) {
                        result.setValid(false);
                        result.setMessage("检测到禁止的SQL关键字: " + kw);
                        result.setStatementCount(0);
                        return result;
                    }
                }
                errors.append("语句不以有效的DDL/DML关键字开头: ").append(s.substring(0, Math.min(50, s.length()))).append("\n");
            } else {
                validCount++;
            }
        }

        if (validCount == 0) {
            result.setValid(false);
            result.setMessage(errors.length() > 0 ? errors.toString() : "未检测到有效的SQL语句");
            result.setStatementCount(0);
            return result;
        }

        if (errors.length() > 0) {
            result.setValid(false);
            result.setMessage("部分语句无效:\n" + errors.toString());
            result.setStatementCount(validCount);
            return result;
        }

        result.setValid(true);
        result.setMessage("SQL语法校验通过，共 " + validCount + " 条有效语句");
        result.setStatementCount(validCount);
        return result;
    }
}
