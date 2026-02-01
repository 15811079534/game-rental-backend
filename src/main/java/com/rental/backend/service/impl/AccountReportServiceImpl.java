package com.rental.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.backend.entity.AccountReport;
import com.rental.backend.entity.GameAccount;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.mapper.AccountReportMapper;
import com.rental.backend.service.AccountReportService;
import com.rental.backend.service.GameAccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class AccountReportServiceImpl extends ServiceImpl<AccountReportMapper, AccountReport> implements AccountReportService {

    private final GameAccountService accountService;

    public AccountReportServiceImpl(GameAccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    @Transactional
    public void report(Long reporterId, Long accountId, String reason) {
        GameAccount account = accountService.getById(accountId);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        AccountReport report = new AccountReport();
        report.setAccountId(accountId);
        report.setReporterId(reporterId);
        report.setReason(reason);
        report.setCreatedAt(LocalDateTime.now());
        this.save(report);
    }
}
