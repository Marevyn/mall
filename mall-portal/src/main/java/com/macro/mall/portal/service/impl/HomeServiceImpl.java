package com.macro.mall.portal.service.impl;
import com.macro.mall.portal.domain.HomeContentResult;
import com.macro.mall.portal.service.HomeService;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
@Service
public class HomeServiceImpl implements HomeService {
    @Override
    public HomeContentResult content() {
        HomeContentResult result = new HomeContentResult();
        result.setBrandList(new ArrayList<>());
        result.setNewProductList(new ArrayList<>());
        result.setHotProductList(new ArrayList<>());
        return result;
    }
}
