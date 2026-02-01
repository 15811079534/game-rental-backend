package com.rental.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.backend.dto.MessageDto;
import com.rental.backend.entity.RenterMessage;
import java.util.List;

public interface MessageService extends IService<RenterMessage> {
    List<MessageDto.SystemNotice> listSystemNotices(Long userId);

    List<MessageDto.RenterMessage> listRenterMessages(Long ownerId);

    void markRead(Long ownerId, Long messageId);

    void reply(Long ownerId, Long messageId, String content);
}
