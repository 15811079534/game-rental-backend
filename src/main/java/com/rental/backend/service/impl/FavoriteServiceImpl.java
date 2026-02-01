package com.rental.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.backend.dto.AccountDto;
import com.rental.backend.entity.Favorite;
import com.rental.backend.entity.GameAccount;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.mapper.FavoriteMapper;
import com.rental.backend.service.FavoriteService;
import com.rental.backend.service.GameAccountService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private final GameAccountService accountService;

    public FavoriteServiceImpl(GameAccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public List<AccountDto.AccountResponse> listFavorites(Long userId) {
        List<Favorite> favorites = this.list(new QueryWrapper<Favorite>()
                .eq("user_id", userId)
                .orderByDesc("created_at"));
        if (favorites.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> accountIds = favorites.stream()
                .map(Favorite::getAccountId)
                .distinct()
                .collect(Collectors.toList());

        List<GameAccount> accounts = accountService.listByIds(accountIds);
        Map<Long, GameAccount> accountMap = accounts.stream()
                .collect(Collectors.toMap(GameAccount::getId, account -> account));

        return favorites.stream()
                .map(Favorite::getAccountId)
                .map(accountMap::get)
                .filter(account -> account != null)
                .map(this::toAccountResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addFavorite(Long userId, Long accountId) {
        GameAccount account = accountService.getById(accountId);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        Favorite existing = this.getOne(new QueryWrapper<Favorite>()
                .eq("user_id", userId)
                .eq("account_id", accountId));
        if (existing != null) {
            return;
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setAccountId(accountId);
        favorite.setCreatedAt(LocalDateTime.now());
        this.save(favorite);
    }

    @Override
    @Transactional
    public void removeFavorite(Long userId, Long accountId) {
        this.remove(new QueryWrapper<Favorite>()
                .eq("user_id", userId)
                .eq("account_id", accountId));
    }

    private AccountDto.AccountResponse toAccountResponse(GameAccount account) {
        AccountDto.AccountResponse response = new AccountDto.AccountResponse();
        BeanUtils.copyProperties(account, response);
        return response;
    }
}
