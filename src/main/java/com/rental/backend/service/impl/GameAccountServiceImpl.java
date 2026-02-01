package com.rental.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rental.backend.dto.AccountDto;
import com.rental.backend.entity.GameAccount;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.mapper.GameAccountMapper;
import com.rental.backend.service.GameAccountService;
import com.rental.backend.utils.CredentialCipher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 游戏账号服务实现
 */
@Service
@Primary
@Transactional(readOnly = true)
public class GameAccountServiceImpl extends ServiceImpl<GameAccountMapper, GameAccount> implements GameAccountService {

    private static final Logger log = LoggerFactory.getLogger(GameAccountServiceImpl.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CredentialCipher credentialCipher;

    public GameAccountServiceImpl(CredentialCipher credentialCipher) {
        this.credentialCipher = credentialCipher;
    }

    @Override
    @Transactional
    public Long publish(AccountDto.PublishRequest request) {
        log.debug("发布新账号: title={}, ownerId={}", request.getTitle(), request.getOwnerId());

        GameAccount account = new GameAccount();
        BeanUtils.copyProperties(request, account);

        account.setStatus("ACTIVE"); // For demo purpose only, should be AUDITING
        if (account.getDepositRatio() == null) {
            account.setDepositRatio(0);
        }
        if (account.getRating() == null) {
            account.setRating(0.0);
        }
        if (account.getOwnerCreditScore() == null) {
            account.setOwnerCreditScore(0.0);
        }
        if (account.getRentCount() == null) {
            account.setRentCount(0);
        }
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());

        Map<String, String> creds = new HashMap<>();
        creds.put("account", request.getAccount());
        creds.put("password", request.getPassword());

        try {
            String json = objectMapper.writeValueAsString(creds);
            account.setCredentials(credentialCipher.encrypt(json));
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败", e);
            throw new BusinessException("系统错误：账号凭证处理失败");
        } catch (IllegalStateException e) {
            log.error("凭证加密失败", e);
            throw new BusinessException("系统错误：账号凭证处理失败");
        }

        this.save(account);
        log.info("账号发布成功: id={}", account.getId());
        return account.getId();
    }

    @Override
    public List<AccountDto.AccountResponse> listActive() {
        // 只查询 ACTIVE 状态的账号
        List<GameAccount> list = this.list(new QueryWrapper<GameAccount>()
                .eq("status", "ACTIVE")
                .orderByDesc("created_at"));

        return list.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public List<AccountDto.AccountResponse> search(AccountDto.SearchRequest request) {
        QueryWrapper<GameAccount> query = new QueryWrapper<>();
        query.eq("status", "ACTIVE");

        if (StringUtils.hasText(request.getKeyword())) {
            query.and(wrapper -> wrapper
                    .like("title", request.getKeyword())
                    .or()
                    .like("game_name", request.getKeyword()));
        }

        if (StringUtils.hasText(request.getGameName())) {
            query.eq("game_name", request.getGameName());
        }

        if (StringUtils.hasText(request.getAccountType())) {
            query.eq("account_type", request.getAccountType());
        }

        if (StringUtils.hasText(request.getAssetValue())) {
            query.eq("asset_value", request.getAssetValue());
        }

        if (StringUtils.hasText(request.getEscapePermission())) {
            query.eq("escape_permission", request.getEscapePermission());
        }

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            for (String tag : request.getTags()) {
                if (StringUtils.hasText(tag)) {
                    query.apply("JSON_CONTAINS(tags, JSON_QUOTE({0}))", tag);
                }
            }
        }

        if (request.getMinPrice() != null) {
            query.ge("hourly_price", request.getMinPrice());
        }

        if (request.getMaxPrice() != null) {
            query.le("hourly_price", request.getMaxPrice());
        }

        if (StringUtils.hasText(request.getSortBy())) {
            String sortBy = request.getSortBy();
            boolean asc = "asc".equalsIgnoreCase(request.getSortOrder());
            if ("price".equalsIgnoreCase(sortBy)) {
                query.orderBy(true, asc, "hourly_price");
            } else if ("rating".equalsIgnoreCase(sortBy)) {
                query.orderBy(true, asc, "rating");
            } else if ("latest".equalsIgnoreCase(sortBy)) {
                query.orderBy(true, asc, "created_at");
            } else {
                query.orderByDesc("created_at");
            }
        } else {
            query.orderByDesc("created_at");
        }

        List<GameAccount> list = this.list(query);
        return list.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public AccountDto.AccountResponse getDetail(Long id) {
        GameAccount account = this.getById(id);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }
        return convert(account);
    }

    private AccountDto.AccountResponse convert(GameAccount account) {
        AccountDto.AccountResponse resp = new AccountDto.AccountResponse();
        BeanUtils.copyProperties(account, resp);
        return resp;
    }

    @Override
    @Transactional
    public void audit(Long id, boolean pass, String rejectReason) {
        GameAccount account = this.getById(id);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }

        if (pass) {
            account.setStatus("ACTIVE");
            log.info("账号审核通过: id={}", id);
        } else {
            account.setStatus("REJECTED");
            log.info("账号审核驳回: id={}, reason={}", id, rejectReason);
        }
        account.setUpdatedAt(LocalDateTime.now());
        this.updateById(account);
    }

    @Override
    public List<AccountDto.AccountResponse> listMy(Long ownerId) {
        List<GameAccount> list = this.list(new QueryWrapper<GameAccount>()
                .eq("owner_id", ownerId)
                .orderByDesc("created_at"));
        return list.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateAccount(Long id, Long ownerId, AccountDto.UpdateRequest request) {
        GameAccount account = this.getById(id);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }
        if (!account.getOwnerId().equals(ownerId)) {
            throw new BusinessException(403, "无权操作此账号");
        }

        if (StringUtils.hasText(request.getGameName())) {
            account.setGameName(request.getGameName());
        }
        if (StringUtils.hasText(request.getTitle())) {
            account.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            account.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getLevel())) {
            account.setLevel(request.getLevel());
        }
        if (request.getHourlyPrice() != null) {
            account.setHourlyPrice(request.getHourlyPrice());
        }
        if (request.getDeposit() != null) {
            account.setDeposit(request.getDeposit());
        }
        if (request.getDepositRatio() != null) {
            account.setDepositRatio(request.getDepositRatio());
        }
        if (request.getImages() != null) {
            account.setImages(request.getImages());
        }
        if (request.getRentalRules() != null) {
            account.setRentalRules(request.getRentalRules());
        }
        if (request.getTags() != null) {
            account.setTags(request.getTags());
        }
        if (StringUtils.hasText(request.getAccountType())) {
            account.setAccountType(request.getAccountType());
        }
        if (StringUtils.hasText(request.getAssetValue())) {
            account.setAssetValue(request.getAssetValue());
        }
        if (StringUtils.hasText(request.getEscapePermission())) {
            account.setEscapePermission(request.getEscapePermission());
        }

        account.setUpdatedAt(LocalDateTime.now());
        this.updateById(account);
    }

    @Override
    @Transactional
    public void offline(Long id, Long ownerId) {
        GameAccount account = this.getById(id);
        if (account == null) {
            throw new BusinessException(404, "账号不存在");
        }
        if (!account.getOwnerId().equals(ownerId)) {
            throw new BusinessException(403, "无权操作此账号");
        }
        if ("RENTED".equals(account.getStatus())) {
            throw new BusinessException(400, "账号租用中，无法下架");
        }
        account.setStatus("OFFLINE");
        account.setUpdatedAt(LocalDateTime.now());
        this.updateById(account);
    }
}
