package com.expense.tracker.model;

import lombok.Getter;

/**
 * 消费类型枚举
 * 覆盖日常消费场景的8种类别
 */
@Getter
public enum ExpenseType {
    
    FOOD("餐饮", "🍜", "#FECACA"),
    TRANSPORT("交通", "🚗", "#BFDBFE"),
    SHOPPING("购物", "🛍️", "#DDD6FE"),
    ENTERTAINMENT("娱乐", "🎮", "#FDE68A"),
    HOUSING("居住", "🏠", "#BBF7D0"),
    MEDICAL("医疗", "💊", "#FBCFE8"),
    EDUCATION("教育", "📚", "#A5F3FC"),
    OTHER("其他", "📌", "#E5E5E5");

    private final String displayName;
    private final String icon;
    private final String color;

    ExpenseType(String displayName, String icon, String color) {
        this.displayName = displayName;
        this.icon = icon;
        this.color = color;
    }
}
