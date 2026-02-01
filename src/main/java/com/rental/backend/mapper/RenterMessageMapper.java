package com.rental.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.backend.entity.RenterMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RenterMessageMapper extends BaseMapper<RenterMessage> {
}
