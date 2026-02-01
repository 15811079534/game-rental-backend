package com.rental.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.backend.entity.GameAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GameAccountMapper extends BaseMapper<GameAccount> {
}
