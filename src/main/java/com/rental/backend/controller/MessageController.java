package com.rental.backend.controller;

import com.rental.backend.common.Result;
import com.rental.backend.common.UserContext;
import com.rental.backend.dto.MessageDto;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.service.MessageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/system")
    public Result<List<MessageDto.SystemNotice>> systemNotices() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.success(messageService.listSystemNotices(userId));
    }

    @GetMapping("/renter")
    public Result<List<MessageDto.RenterMessage>> renterMessages() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return Result.success(messageService.listRenterMessages(userId));
    }

    @PostMapping("/{id}/read")
    public Result<String> markRead(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        messageService.markRead(userId, id);
        return Result.success("已标记");
    }

    @PostMapping("/reply")
    public Result<String> reply(@RequestBody MessageDto.ReplyRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        messageService.reply(userId, request.getMessageId(), request.getContent());
        return Result.success("已回复");
    }
}
