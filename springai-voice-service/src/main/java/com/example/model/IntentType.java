package com.example.model;

/**
 * 客服意图类型枚举
 */
public enum IntentType {

    /** 订单查询 */
    ORDER_QUERY("订单查询", "您好，我来帮您查询订单信息。"),

    /** 退款退货 */
    REFUND("退款退货", "我理解您的需求，我来为您处理退款退货事宜。"),

    /** 产品咨询 */
    PRODUCT_INQUIRY("产品咨询", "感谢您对我们产品的关注，我来为您详细介绍。"),

    /** 投诉建议 */
    COMPLAINT("投诉建议", "非常抱歉给您带来了不好的体验，我们会认真处理您的反馈。"),

    /** 物流配送 */
    LOGISTICS("物流配送", "我来帮您查询物流配送信息。"),

    /** 账户问题 */
    ACCOUNT("账户问题", "我来帮您处理账户相关问题。"),

    /** 优惠活动 */
    PROMOTION("优惠活动", "我来为您介绍最新的优惠活动信息。"),

    /** 技术支持 */
    TECH_SUPPORT("技术支持", "我来为您提供技术支持，帮您解决问题。"),

    /** 人工转接 */
    TRANSFER_HUMAN("转接人工", "好的，我将为您转接人工客服，请稍候。"),

    /** 一般问候 */
    GREETING("问候", "您好，很高兴为您服务！"),

    /** 其他问题 */
    OTHER("其他问题", "我来为您解答这个问题。");

    private final String displayName;
    private final String defaultReply;

    IntentType(String displayName, String defaultReply) {
        this.displayName = displayName;
        this.defaultReply = defaultReply;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDefaultReply() {
        return defaultReply;
    }

    /**
     * 根据关键字解析意图（从 AI 响应中提取 [INTENT:xxx]）
     */
    public static IntentType fromTag(String tag) {
        if (tag == null) return OTHER;
        String normalized = tag.trim().toUpperCase();
        for (IntentType type : values()) {
            if (type.name().equals(normalized)) {
                return type;
            }
        }
        return OTHER;
    }
}