package com.macro.mall.mapper;

import com.macro.mall.model.PmsProductCategory;
import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface PmsProductCategoryMapper extends BaseMapper<PmsProductCategory> {

    int deleteByPrimaryKey(Long id);

    int insert(PmsProductCategory row);

    int insertSelective(PmsProductCategory row);

    PmsProductCategory selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(PmsProductCategory row);

    int updateByPrimaryKeyWithBLOBs(PmsProductCategory row);

    int updateByPrimaryKey(PmsProductCategory row);
}