package com.macro.mall.portal.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.macro.mall.mapper.OmsCartItemMapper;
import com.macro.mall.model.OmsCartItem;
import com.macro.mall.portal.dao.PortalProductDao;
import com.macro.mall.portal.domain.CartProduct;
import com.macro.mall.portal.domain.CartPromotionItem;
import com.macro.mall.model.UmsMember;
import com.macro.mall.portal.service.OmsCartItemService;
import com.macro.mall.portal.service.OmsPromotionService;
import com.macro.mall.portal.service.UmsMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车管理Service实现类（已精简）
 */
@Service
public class OmsCartItemServiceImpl implements OmsCartItemService {
    @Autowired
    private OmsCartItemMapper cartItemMapper;
    @Autowired
    private OmsPromotionService promotionService;
    @Autowired
    private PortalProductDao productDao;
    @Autowired
    private UmsMemberService memberService;

    @Override
    public int add(OmsCartItem cartItem) {
        UmsMember currentMember = memberService.getCurrentMember();
        cartItem.setMemberId(currentMember.getId());
        cartItem.setMemberNickname(currentMember.getNickname());
        cartItem.setCreateDate(new Date());
        cartItem.setDeleteStatus(0);
        return cartItemMapper.insert(cartItem);
    }

    @Override
    public List<OmsCartItem> list(Long memberId) {
        return cartItemMapper.selectList(
            Wrappers.lambdaQuery(OmsCartItem.class)
                .eq(OmsCartItem::getDeleteStatus, 0)
                .eq(OmsCartItem::getMemberId, memberId));
    }

    @Override
    public List<CartPromotionItem> listPromotion(Long memberId, List<Long> cartIds) {
        List<OmsCartItem> cartItemList = list(memberId);
        if(CollUtil.isNotEmpty(cartIds)){
            cartItemList = cartItemList.stream().filter(item->cartIds.contains(item.getId())).collect(Collectors.toList());
        }
        List<CartPromotionItem> cartPromotionItemList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(cartItemList)){
            promotionService.calcCartPromotion(cartItemList);
        }
        return cartPromotionItemList;
    }

    @Override
    public int updateQuantity(Long id, Long memberId, Integer quantity) {
        OmsCartItem cartItem = new OmsCartItem();
        cartItem.setQuantity(quantity);
        LambdaUpdateWrapper<OmsCartItem> wrapper = Wrappers.lambdaUpdate(OmsCartItem.class)
                .eq(OmsCartItem::getDeleteStatus, 0)
                .eq(OmsCartItem::getId, id)
                .eq(OmsCartItem::getMemberId, memberId);
        return cartItemMapper.update(cartItem, wrapper);
    }

    @Override
    public int delete(Long memberId, List<Long> ids) {
        OmsCartItem record = new OmsCartItem();
        record.setDeleteStatus(1);
        LambdaUpdateWrapper<OmsCartItem> wrapper = Wrappers.lambdaUpdate(OmsCartItem.class)
                .in(OmsCartItem::getId, ids)
                .eq(OmsCartItem::getMemberId, memberId);
        return cartItemMapper.update(record, wrapper);
    }

    @Override
    public CartProduct getCartProduct(Long productId) {
        return new CartProduct();
    }

    @Override
    public int updateAttr(OmsCartItem cartItem) {
        OmsCartItem updateCart = new OmsCartItem();
        updateCart.setId(cartItem.getId());
        updateCart.setModifyDate(new Date());
        updateCart.setDeleteStatus(1);
        cartItemMapper.updateById(updateCart);
        cartItem.setId(null);
        add(cartItem);
        return 1;
    }

    @Override
    public int clear(Long memberId) {
        OmsCartItem record = new OmsCartItem();
        record.setDeleteStatus(1);
        LambdaUpdateWrapper<OmsCartItem> wrapper = Wrappers.lambdaUpdate(OmsCartItem.class)
                .eq(OmsCartItem::getMemberId, memberId);
        return cartItemMapper.update(record, wrapper);
    }
}
