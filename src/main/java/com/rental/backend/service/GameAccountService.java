package com.rental.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.backend.dto.AccountDto;
import com.rental.backend.entity.GameAccount;
import java.util.List;

public interface GameAccountService extends IService<GameAccount> {
    Long publish(AccountDto.PublishRequest request);

    List<AccountDto.AccountResponse> listActive();

    AccountDto.AccountResponse getDetail(Long id);

    List<AccountDto.AccountResponse> search(AccountDto.SearchRequest request);

    void audit(Long id, boolean pass, String rejectReason);

    List<AccountDto.AccountResponse> listMy(Long ownerId);

    void updateAccount(Long id, Long ownerId, AccountDto.UpdateRequest request);

    void offline(Long id, Long ownerId);
}
