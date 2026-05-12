package com.ghql.process_manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ghql.process_manager.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
