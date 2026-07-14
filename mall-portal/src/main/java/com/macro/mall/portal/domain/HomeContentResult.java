package com.macro.mall.portal.domain;
import java.util.List;
public class HomeContentResult {
    private List<?> brandList;
    private List<?> newProductList;
    private List<?> hotProductList;
    public List<?> getBrandList() { return brandList; }
    public void setBrandList(List<?> brandList) { this.brandList = brandList; }
    public List<?> getNewProductList() { return newProductList; }
    public void setNewProductList(List<?> newProductList) { this.newProductList = newProductList; }
    public List<?> getHotProductList() { return hotProductList; }
    public void setHotProductList(List<?> hotProductList) { this.hotProductList = hotProductList; }
}
