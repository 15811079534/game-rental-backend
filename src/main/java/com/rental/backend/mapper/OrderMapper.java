package com.rental.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.backend.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
