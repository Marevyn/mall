package com.macro.mall.portal.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.macro.mall.common.api.CommonPage;
import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.*;
import com.macro.mall.model.*;
import com.macro.mall.portal.component.CancelOrderSender;
import com.macro.mall.portal.dao.PortalOrderDao;
import com.macro.mall.portal.dao.PortalOrderItemDao;
import com.macro.mall.portal.domain.*;
import com.macro.mall.portal.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 前台订单管理Service（已精简：移除优惠券/积分/促销）
 */
@Service
public class OmsPortalOrderServiceImpl implements OmsPortalOrderService {
    @Autowired
    private UmsMemberService memberService;
    @Autowired
    private OmsCartItemService cartItemService;
    @Autowired
    private UmsMemberReceiveAddressService memberReceiveAddressService;
    @Autowired
    private PmsSkuStockMapper skuStockMapper;
    @Autowired
    private OmsOrderMapper orderMapper;
    @Autowired
    private OmsOrderItemMapper orderItemMapper;
    @Autowired
    private PortalOrderItemDao orderItemDao;
    @Autowired
    private OmsOrderSettingMapper orderSettingMapper;
    @Autowired
    private CancelOrderSender cancelOrderSender;
    @Autowired
    private PortalOrderDao portalOrderDao;

    @Override
    public ConfirmOrderResult generateConfirmOrder(List<Long> cartIds) {
        ConfirmOrderResult result = new ConfirmOrderResult();
        List<UmsMemberReceiveAddress> addressList = memberReceiveAddressService.list();
        result.setMemberReceiveAddressList(addressList);
        UmsMember currentMember = memberService.getCurrentMember();
        List<OmsCartItem> cartItemList = cartItemService.list(currentMember.getId());
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OmsCartItem item : cartItemList) {
            BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
            int qty = item.getQuantity() != null ? item.getQuantity() : 1;
            totalAmount = totalAmount.add(price.multiply(new BigDecimal(qty)));
        }
        ConfirmOrderResult.CalcAmount calcAmount = new ConfirmOrderResult.CalcAmount();
        calcAmount.setTotalAmount(totalAmount);
        calcAmount.setPayAmount(totalAmount);
        result.setCalcAmount(calcAmount);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> generateOrder(OrderParam orderParam) {
        UmsMember currentMember = memberService.getCurrentMember();
        List<OmsCartItem> cartItemList = cartItemService.list(currentMember.getId());
        if (cartItemList.isEmpty()) { throw new RuntimeException("购物车为空"); }

        // 生成订单编号
        String orderSn = "ORD" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));

        OmsOrder order = new OmsOrder();
        order.setOrderSn(orderSn);
        order.setMemberId(currentMember.getId());
        order.setMemberUsername(currentMember.getUsername());
        order.setStatus(0); // 待付款
        order.setSourceType(0);
        order.setOrderType(0);
        order.setConfirmStatus(0);
        order.setDeleteStatus(0);
        order.setCreateTime(new Date());
        order.setPayType(orderParam.getPayType() != null ? orderParam.getPayType() : 0);

        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OmsCartItem item : cartItemList) {
            BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
            int qty = item.getQuantity() != null ? item.getQuantity() : 1;
            totalAmount = totalAmount.add(price.multiply(new BigDecimal(qty)));
        }
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);

        // 默认字段值
        order.setReceiverName(currentMember.getNickname() != null ? currentMember.getNickname() : currentMember.getUsername());
        order.setReceiverPhone(currentMember.getPhone() != null ? currentMember.getPhone() : "");
        order.setReceiverProvince("");
        order.setReceiverCity("");
        order.setReceiverRegion("");
        order.setReceiverDetailAddress("");
        order.setReceiverPostCode("");
        order.setNote("");
        order.setBillType(0);
        order.setBillHeader("");
        order.setBillContent("");
        order.setBillReceiverPhone("");
        order.setBillReceiverEmail("");
        order.setDeliveryCompany("");
        order.setDeliverySn("");
        order.setAutoConfirmDay(7);
        order.setIntegration(0);
        order.setGrowth(0);
        order.setPromotionInfo("");
        order.setPromotionAmount(BigDecimal.ZERO);
        order.setCouponAmount(BigDecimal.ZERO);
        order.setIntegrationAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);

        orderMapper.insert(order);

        // 创建订单项
        for (OmsCartItem item : cartItemList) {
            OmsOrderItem orderItem = new OmsOrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderSn(orderSn);
            orderItem.setProductId(item.getProductId());
            orderItem.setProductName(item.getProductName());
            orderItem.setProductPic(item.getProductPic());
            orderItem.setProductPrice(item.getPrice());
            orderItem.setProductQuantity(item.getQuantity());
            orderItemMapper.insert(orderItem);
        }

        // 清空购物车
        for (OmsCartItem item : cartItemList) {
            cartItemService.delete(currentMember.getId(), Collections.singletonList(item.getId()));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("orderSn", orderSn);
        result.put("orderId", order.getId());
        result.put("totalAmount", totalAmount);
        return result;
    }

    @Override
    @Transactional
    public Integer paySuccess(Long orderId, Integer payType) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order != null) {
            order.setStatus(1);
            order.setPaymentTime(new Date());
            orderMapper.updateById(order);
        }
        return 1;
    }

    @Override
    @Transactional
    public Integer cancelTimeOutOrder() {
        OmsOrderSetting setting = orderSettingMapper.selectList(null).stream().findFirst().orElse(null);
        int count = 0;
        if (setting != null && setting.getNormalOrderOvertime() != null) {
            long timeout = setting.getNormalOrderOvertime() * 60 * 1000L;
            long deadline = System.currentTimeMillis() - timeout;
            List<OmsOrder> orders = orderMapper.selectList(
                Wrappers.lambdaQuery(OmsOrder.class)
                    .eq(OmsOrder::getStatus, 0)
                    .lt(OmsOrder::getCreateTime, new Date(deadline)));
            for (OmsOrder order : orders) {
                order.setStatus(4);
                orderMapper.updateById(order);
                count++;
            }
        }
        return count;
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order != null) {
            order.setStatus(4);
            orderMapper.updateById(order);
        }
    }

    @Override
    public void sendDelayMessageCancelOrder(Long orderId) {
        cancelOrderSender.sendMessage(orderId, 60 * 1000L);
    }

    @Override
    public void confirmReceiveOrder(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order != null) {
            order.setStatus(3);
            orderMapper.updateById(order);
        }
    }

    @Override
    public CommonPage<OmsOrderDetail> list(Integer status, Integer pageNum, Integer pageSize) {
        UmsMember currentMember = memberService.getCurrentMember();
        Page<OmsOrder> page = new Page<>(pageNum, pageSize);
        orderMapper.selectPage(page,
            Wrappers.lambdaQuery(OmsOrder.class)
                .eq(OmsOrder::getMemberId, currentMember.getId())
                .eq(status != null, OmsOrder::getStatus, status)
                .orderByDesc(OmsOrder::getCreateTime));
        // Convert OmsOrder to OmsOrderDetail
        List<OmsOrderDetail> detailList = new ArrayList<>();
        for (OmsOrder order : page.getRecords()) {
            OmsOrderDetail detail = new OmsOrderDetail();
            detail.setId(order.getId());
            detail.setOrderSn(order.getOrderSn());
            detail.setStatus(order.getStatus());
            detail.setTotalAmount(order.getTotalAmount());
            detail.setPayAmount(order.getPayAmount());
            detail.setCreateTime(order.getCreateTime());
            detailList.add(detail);
        }
        CommonPage<OmsOrderDetail> result = new CommonPage<>();
        result.setPageNum((int) page.getCurrent());
        result.setPageSize((int) page.getSize());
        result.setTotal(page.getTotal());
        result.setTotalPage((int) page.getPages());
        result.setList(detailList);
        return result;
    }

    @Override
    public OmsOrderDetail detail(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) return null;
        OmsOrderDetail detail = new OmsOrderDetail();
        detail.setId(order.getId());
        detail.setOrderSn(order.getOrderSn());
        detail.setStatus(order.getStatus());
        detail.setTotalAmount(order.getTotalAmount());
        detail.setPayAmount(order.getPayAmount());
        detail.setCreateTime(order.getCreateTime());
        return detail;
    }

    @Override
    public void deleteOrder(Long orderId) {
        OmsOrder order = new OmsOrder();
        order.setId(orderId);
        order.setDeleteStatus(1);
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void paySuccessByOrderSn(String orderSn, Integer payType) {
        OmsOrder order = orderMapper.selectList(
            Wrappers.lambdaQuery(OmsOrder.class)
                .eq(OmsOrder::getOrderSn, orderSn))
            .stream().findFirst().orElse(null);
        if (order != null) {
            order.setStatus(1);
            order.setPaymentTime(new Date());
            orderMapper.updateById(order);
        }
    }
}
