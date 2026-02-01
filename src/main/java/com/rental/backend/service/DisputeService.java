package com.rental.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.backend.entity.Dispute;

public interface DisputeService extends IService<Dispute> {
    void create(Long orderId, Long userId, String reason, java.util.List<String> evidenceImgs);

    void resolve(Long id, String resolution, boolean refund);
}
