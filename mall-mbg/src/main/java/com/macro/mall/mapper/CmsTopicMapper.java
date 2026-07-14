package com.macro.mall.mapper;

import com.macro.mall.model.CmsTopic;
import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface CmsTopicMapper extends BaseMapper<CmsTopic> {

    int deleteByPrimaryKey(Long id);

    int insert(CmsTopic row);

    int insertSelective(CmsTopic row);

    CmsTopic selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(CmsTopic row);

    int updateByPrimaryKeyWithBLOBs(CmsTopic row);

    int updateByPrimaryKey(CmsTopic row);
}