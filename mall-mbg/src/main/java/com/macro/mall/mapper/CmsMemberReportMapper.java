package com.macro.mall.mapper;

import com.macro.mall.model.CmsMemberReport;
import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface CmsMemberReportMapper extends BaseMapper<CmsMemberReport> {

    int insert(CmsMemberReport row);

    int insertSelective(CmsMemberReport row);
}