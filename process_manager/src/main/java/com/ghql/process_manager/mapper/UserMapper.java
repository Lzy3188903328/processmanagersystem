package com.ghql.process_manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ghql.process_manager.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
