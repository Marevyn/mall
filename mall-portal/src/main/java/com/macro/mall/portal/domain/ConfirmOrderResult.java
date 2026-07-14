package com.macro.mall.portal.domain;

import com.macro.mall.model.UmsMemberReceiveAddress;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 确认单信息封装（已精简，移除优惠券和积分）
 */
@Getter
@Setter
public class ConfirmOrderResult {
    @Schema(title = "用户收货地址列表")
    private List<UmsMemberReceiveAddress> memberReceiveAddressList;
    @Schema(title = "计算的金额")
    private CalcAmount calcAmount;

    @Getter
    @Setter
    public static class CalcAmount{
        @Schema(title = "订单商品总金额")
        private BigDecimal totalAmount;
        @Schema(title = "运费")
        private BigDecimal freightAmount;
        @Schema(title = "应付金额")
        private BigDecimal payAmount;
    }
}
