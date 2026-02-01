package com.rental.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.backend.dto.AccountDto;
import com.rental.backend.entity.Favorite;

import java.util.List;

public interface FavoriteService extends IService<Favorite> {
    List<AccountDto.AccountResponse> listFavorites(Long userId);

    void addFavorite(Long userId, Long accountId);

    void removeFavorite(Long userId, Long accountId);
}
