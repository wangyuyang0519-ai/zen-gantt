package com.zengantt.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态枚举
 */
@Getter
@AllArgsConstructor
public enum TaskStatusEnum {

    WAIT("wait", "未开始"),
    DOING("doing", "进行中"),
    DONE("done", "已完成"),
    PAUSE("pause", "已暂停"),
    CANCEL("cancel", "已取消"),
    CLOSED("closed", "已关闭");

    private final String code;
    private final String label;

    public static String getLabel(String code) {
        for (TaskStatusEnum e : values()) {
            if (e.code.equals(code)) {
                return e.label;
            }
        }
        return code;
    }
}
