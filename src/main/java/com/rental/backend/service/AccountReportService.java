package com.rental.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.backend.entity.AccountReport;

public interface AccountReportService extends IService<AccountReport> {
    void report(Long reporterId, Long accountId, String reason);
}
