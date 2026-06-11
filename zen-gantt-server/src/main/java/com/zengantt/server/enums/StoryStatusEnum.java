package com.zengantt.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 需求状态枚举
 */
@Getter
@AllArgsConstructor
public enum StoryStatusEnum {

    DRAFT("draft", "草稿"),
    ACTIVE("active", "激活"),
    CLOSED("closed", "已关闭"),
    CHANGED("changed", "已变更");

    private final String code;
    private final String label;

    public static String getLabel(String code) {
        for (StoryStatusEnum e : values()) {
            if (e.code.equals(code)) {
                return e.label;
            }
        }
        return code;
    }
}
