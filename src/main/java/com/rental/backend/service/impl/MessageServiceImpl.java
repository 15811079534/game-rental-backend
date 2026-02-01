package com.rental.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.backend.dto.MessageDto;
import com.rental.backend.entity.RenterMessage;
import com.rental.backend.entity.RenterMessageReply;
import com.rental.backend.entity.SystemNotice;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.mapper.RenterMessageMapper;
import com.rental.backend.mapper.RenterMessageReplyMapper;
import com.rental.backend.mapper.SystemNoticeMapper;
import com.rental.backend.service.MessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MessageServiceImpl extends ServiceImpl<RenterMessageMapper, RenterMessage> implements MessageService {

    private final SystemNoticeMapper systemNoticeMapper;
    private final RenterMessageReplyMapper replyMapper;

    public MessageServiceImpl(SystemNoticeMapper systemNoticeMapper, RenterMessageReplyMapper replyMapper) {
        this.systemNoticeMapper = systemNoticeMapper;
        this.replyMapper = replyMapper;
    }

    @Override
    public List<MessageDto.SystemNotice> listSystemNotices(Long userId) {
        List<SystemNotice> notices = systemNoticeMapper.selectList(new QueryWrapper<SystemNotice>()
                .orderByDesc("created_at")
                .last("limit 50"));

        return notices.stream().map(notice -> {
            MessageDto.SystemNotice dto = new MessageDto.SystemNotice();
            dto.setId(notice.getId());
            dto.setTitle(notice.getTitle());
            dto.setContent(notice.getContent());
            dto.setLevel(StringUtils.hasText(notice.getLevel()) ? notice.getLevel() : "info");
            dto.setAction(notice.getAction() != null ? notice.getAction() : "查看");
            dto.setTime(formatRelativeTime(notice.getCreatedAt()));
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<MessageDto.RenterMessage> listRenterMessages(Long ownerId) {
        List<RenterMessage> messages = this.list(new QueryWrapper<RenterMessage>()
                .eq("owner_id", ownerId)
                .orderByDesc("created_at")
                .last("limit 50"));

        return messages.stream().map(message -> {
            MessageDto.RenterMessage dto = new MessageDto.RenterMessage();
            dto.setId(message.getId());
            dto.setName(message.getRenterName());
            dto.setContent(message.getContent());
            dto.setTime(formatRelativeTime(message.getCreatedAt()));
            dto.setUnread(message.getIsRead() == null || message.getIsRead() == 0);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markRead(Long ownerId, Long messageId) {
        RenterMessage message = this.getById(messageId);
        if (message == null) {
            throw new BusinessException(404, "消息不存在");
        }
        if (!ownerId.equals(message.getOwnerId())) {
            throw new BusinessException(403, "无权操作此消息");
        }
        if (message.getIsRead() != null && message.getIsRead() == 1) {
            return;
        }
        message.setIsRead(1);
        this.updateById(message);
    }

    @Override
    @Transactional
    public void reply(Long ownerId, Long messageId, String content) {
        if (!StringUtils.hasText(content)) {
            throw new BusinessException(400, "回复内容不能为空");
        }
        RenterMessage message = this.getById(messageId);
        if (message == null) {
            throw new BusinessException(404, "消息不存在");
        }
        if (!ownerId.equals(message.getOwnerId())) {
            throw new BusinessException(403, "无权操作此消息");
        }

        RenterMessageReply reply = new RenterMessageReply();
        reply.setMessageId(messageId);
        reply.setOwnerId(ownerId);
        reply.setContent(content);
        reply.setCreatedAt(LocalDateTime.now());
        replyMapper.insert(reply);

        message.setIsRead(1);
        this.updateById(message);
    }

    private String formatRelativeTime(LocalDateTime time) {
        if (time == null) {
            return "";
        }
        Duration duration = Duration.between(time, LocalDateTime.now());
        long seconds = duration.getSeconds();
        if (seconds < 60) {
            return "刚刚";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + " 分钟前";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + " 小时前";
        }
        long days = hours / 24;
        if (days < 7) {
            return days + " 天前";
        }
        return time.toLocalDate().toString();
    }
}
