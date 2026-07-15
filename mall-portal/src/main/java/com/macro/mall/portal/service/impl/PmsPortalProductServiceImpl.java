package com.macro.mall.portal.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.macro.mall.mapper.*;
import com.macro.mall.model.*;
import com.macro.mall.portal.dao.PortalProductDao;
import com.macro.mall.portal.domain.PmsPortalProductDetail;
import com.macro.mall.portal.domain.PmsProductCategoryNode;
import com.macro.mall.portal.service.PmsPortalProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 前台订单管理Service实现类
 * Created by macro on 2020/4/6.
 */
@Service
public class PmsPortalProductServiceImpl implements PmsPortalProductService {
    @Autowired
    private PmsProductMapper productMapper;
    @Autowired
    private PmsProductCategoryMapper productCategoryMapper;
    @Autowired
    private PmsBrandMapper brandMapper;
    @Autowired
    private PmsProductAttributeMapper productAttributeMapper;
    @Autowired
    private PmsProductAttributeValueMapper productAttributeValueMapper;
    @Autowired
    private PmsSkuStockMapper skuStockMapper;
    @Autowired
    private PmsProductLadderMapper productLadderMapper;
    @Autowired
    private PmsProductFullReductionMapper productFullReductionMapper;
    @Autowired
    private PortalProductDao portalProductDao;

    @Override
    public List<PmsProduct> search(String keyword, Long brandId, Long productCategoryId, Integer pageNum, Integer pageSize, Integer sort) {
        Page<PmsProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsProduct> wrapper = Wrappers.lambdaQuery(PmsProduct.class);
        wrapper.eq(PmsProduct::getDeleteStatus, 0);
        wrapper.eq(PmsProduct::getPublishStatus, 1);
        if (StrUtil.isNotEmpty(keyword)) {
            wrapper.like(PmsProduct::getName, keyword);
        }
        if (brandId != null) {
            wrapper.eq(PmsProduct::getBrandId, brandId);
        }
        if (productCategoryId != null) {
            // 查询该分类及其所有子分类的ID
            List<PmsProductCategory> allCategories = productCategoryMapper.selectList(Wrappers.lambdaQuery(PmsProductCategory.class));
            List<Long> categoryIds = new java.util.ArrayList<>();
            categoryIds.add(productCategoryId);
            collectChildIds(allCategories, productCategoryId, categoryIds);
            wrapper.in(PmsProduct::getProductCategoryId, categoryIds);
        }
        //1->按新品；2->按销量；3->价格从低到高；4->价格从高到低
        if (sort == 1) {
            wrapper.orderByDesc(PmsProduct::getId);
        } else if (sort == 2) {
            wrapper.orderByDesc(PmsProduct::getSale);
        } else if (sort == 3) {
            wrapper.orderByAsc(PmsProduct::getPrice);
        } else if (sort == 4) {
            wrapper.orderByDesc(PmsProduct::getPrice);
        }
        return productMapper.selectPage(page, wrapper).getRecords();
    }

    @Override
    public List<PmsProductCategoryNode> categoryTreeList() {
        List<PmsProductCategory> allList = productCategoryMapper.selectList(Wrappers.lambdaQuery(PmsProductCategory.class));
        List<PmsProductCategoryNode> result = allList.stream()
                .filter(item -> item.getParentId().equals(0L))
                .map(item -> covert(item, allList))
                .collect(Collectors.toList());
        return result;
    }

    @Override
    public PmsPortalProductDetail detail(Long id) {
        PmsPortalProductDetail result = new PmsPortalProductDetail();
        //获取商品信息
        PmsProduct product = productMapper.selectById(id);
        result.setProduct(product);
        //获取品牌信息
        PmsBrand brand = brandMapper.selectById(product.getBrandId());
        result.setBrand(brand);
        //获取商品属性信息
        LambdaQueryWrapper<PmsProductAttribute> attributeWrapper = Wrappers.lambdaQuery(PmsProductAttribute.class);
        attributeWrapper.eq(PmsProductAttribute::getProductAttributeCategoryId, product.getProductAttributeCategoryId());
        List<PmsProductAttribute> productAttributeList = productAttributeMapper.selectList(attributeWrapper);
        result.setProductAttributeList(productAttributeList);
        //获取商品属性值信息
        if(CollUtil.isNotEmpty(productAttributeList)){
            List<Long> attributeIds = productAttributeList.stream().map(PmsProductAttribute::getId).collect(Collectors.toList());
            LambdaQueryWrapper<PmsProductAttributeValue> attributeValueWrapper = Wrappers.lambdaQuery(PmsProductAttributeValue.class);
            attributeValueWrapper.eq(PmsProductAttributeValue::getProductId, product.getId())
                    .in(PmsProductAttributeValue::getProductAttributeId, attributeIds);
            List<PmsProductAttributeValue> productAttributeValueList = productAttributeValueMapper.selectList(attributeValueWrapper);
            result.setProductAttributeValueList(productAttributeValueList);
        }
        //获取商品SKU库存信息
        LambdaQueryWrapper<PmsSkuStock> skuWrapper = Wrappers.lambdaQuery(PmsSkuStock.class);
        skuWrapper.eq(PmsSkuStock::getProductId, product.getId());
        List<PmsSkuStock> skuStockList = skuStockMapper.selectList(skuWrapper);
        result.setSkuStockList(skuStockList);
        //商品阶梯价格设置
        if(product.getPromotionType()==3){
            LambdaQueryWrapper<PmsProductLadder> ladderWrapper = Wrappers.lambdaQuery(PmsProductLadder.class);
            ladderWrapper.eq(PmsProductLadder::getProductId, product.getId());
            List<PmsProductLadder> productLadderList = productLadderMapper.selectList(ladderWrapper);
            result.setProductLadderList(productLadderList);
        }
        //商品满减价格设置
        if(product.getPromotionType()==4){
            LambdaQueryWrapper<PmsProductFullReduction> fullReductionWrapper = Wrappers.lambdaQuery(PmsProductFullReduction.class);
            fullReductionWrapper.eq(PmsProductFullReduction::getProductId, product.getId());
            List<PmsProductFullReduction> productFullReductionList = productFullReductionMapper.selectList(fullReductionWrapper);
            result.setProductFullReductionList(productFullReductionList);
        }
        return result;
    }


    /**
     * 初始对象转化为节点对象
     */
    private PmsProductCategoryNode covert(PmsProductCategory item, List<PmsProductCategory> allList) {
        PmsProductCategoryNode node = new PmsProductCategoryNode();
        BeanUtils.copyProperties(item, node);
        List<PmsProductCategoryNode> children = allList.stream()
                .filter(subItem -> subItem.getParentId().equals(item.getId()))
                .map(subItem -> covert(subItem, allList)).collect(Collectors.toList());
        node.setChildren(children);
        return node;
    }

    /**
     * 递归收集父分类下所有子分类的ID
     */
    private void collectChildIds(List<PmsProductCategory> allList, Long parentId, List<Long> ids) {
        List<PmsProductCategory> children = allList.stream()
                .filter(item -> item.getParentId().equals(parentId))
                .collect(Collectors.toList());
        for (PmsProductCategory child : children) {
            ids.add(child.getId());
            collectChildIds(allList, child.getId(), ids);
        }
    }
}
