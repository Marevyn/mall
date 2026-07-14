package com.macro.mall.portal.dao;

import com.macro.mall.model.PmsBrand;
import com.macro.mall.model.PmsProduct;

import java.util.List;

/**
 * 首页内容DAO（已精简）
 */
public interface HomeDao {
    List<PmsBrand> getRecommendBrandList(int offset, int limit);
    List<PmsProduct> getHotProductList(int offset, int limit);
    List<PmsProduct> getNewProductList(int offset, int limit);
}
