package com.yukong.dronecommon.constant;

/**
 * 支付类型枚举
 */
public enum PayTypeEnum {
    ALIPAY(1, "支付宝"),
    WECHAT_PAY(2, "微信支付"),
    UNION_PAY(3, "银联支付");

    private final Integer code;
    private final String desc;

    PayTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static PayTypeEnum getByCode(Integer code) {
        for (PayTypeEnum payType : values()) {
            if (payType.getCode().equals(code)) {
                return payType;
            }
        }
        return null;
    }
}