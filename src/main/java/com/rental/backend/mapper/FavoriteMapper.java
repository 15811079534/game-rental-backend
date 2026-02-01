package com.rental.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.backend.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
