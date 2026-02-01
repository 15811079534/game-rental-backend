package com.rental.backend.migration;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rental.backend.entity.GameAccount;
import com.rental.backend.entity.RenterMessage;
import com.rental.backend.entity.SystemNotice;
import com.rental.backend.entity.User;
import com.rental.backend.mapper.RenterMessageMapper;
import com.rental.backend.mapper.SystemNoticeMapper;
import com.rental.backend.service.GameAccountService;
import com.rental.backend.service.UserService;
import com.rental.backend.utils.CredentialCipher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "migration.enabled", havingValue = "true")
public class DataMigrationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataMigrationRunner.class);
    private static final int BATCH_SIZE = 200;

    private final UserService userService;
    private final GameAccountService gameAccountService;
    private final PasswordEncoder passwordEncoder;
    private final CredentialCipher credentialCipher;
    private final SystemNoticeMapper systemNoticeMapper;
    private final RenterMessageMapper renterMessageMapper;
    private final boolean confirm;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DataMigrationRunner(UserService userService, GameAccountService gameAccountService,
            PasswordEncoder passwordEncoder, CredentialCipher credentialCipher,
            SystemNoticeMapper systemNoticeMapper, RenterMessageMapper renterMessageMapper,
            @Value("${migration.confirm:false}") boolean confirm) {
        this.userService = userService;
        this.gameAccountService = gameAccountService;
        this.passwordEncoder = passwordEncoder;
        this.credentialCipher = credentialCipher;
        this.systemNoticeMapper = systemNoticeMapper;
        this.renterMessageMapper = renterMessageMapper;
        this.confirm = confirm;
    }

    @Override
    public void run(String... args) {
        if (!confirm) {
            log.warn("检测到 migration.enabled=true 但 migration.confirm!=true，跳过迁移");
            return;
        }
        migrateUserPasswords();
        migrateAccountCredentials();
        seedSystemNotices();
        seedRenterMessages();
    }

    private void migrateUserPasswords() {
        long lastId = 0;
        int updated = 0;
        int skipped = 0;

        while (true) {
            List<User> batch = userService.list(new QueryWrapper<User>()
                    .gt("id", lastId)
                    .orderByAsc("id")
                    .last("limit " + BATCH_SIZE));
            if (batch.isEmpty()) {
                break;
            }

            for (User user : batch) {
                lastId = user.getId();
                String password = user.getPassword();
                if (!StringUtils.hasText(password) || isBcryptHash(password)) {
                    skipped++;
                    continue;
                }
                user.setPassword(passwordEncoder.encode(password));
                user.setUpdatedAt(LocalDateTime.now());
                userService.updateById(user);
                updated++;
            }
        }

        log.info("用户密码迁移完成: updated={}, skipped={}", updated, skipped);
    }

    private void migrateAccountCredentials() {
        long lastId = 0;
        int updated = 0;
        int skipped = 0;
        int failed = 0;

        while (true) {
            List<GameAccount> batch = gameAccountService.list(new QueryWrapper<GameAccount>()
                    .gt("id", lastId)
                    .orderByAsc("id")
                    .last("limit " + BATCH_SIZE));
            if (batch.isEmpty()) {
                break;
            }

            for (GameAccount account : batch) {
                lastId = account.getId();
                String credentials = account.getCredentials();
                if (!StringUtils.hasText(credentials)) {
                    skipped++;
                    continue;
                }

                String trimmed = credentials.trim();
                if (trimmed.startsWith("{")) {
                    if (encryptCredentials(account, trimmed)) {
                        updated++;
                    } else {
                        failed++;
                    }
                    continue;
                }

                try {
                    credentialCipher.decrypt(trimmed);
                    skipped++;
                } catch (IllegalStateException e) {
                    if (encryptCredentials(account, trimmed)) {
                        updated++;
                    } else {
                        failed++;
                    }
                }
            }
        }

        log.info("账号凭证迁移完成: updated={}, skipped={}, failed={}", updated, skipped, failed);
    }

    private boolean encryptCredentials(GameAccount account, String plainJson) {
        try {
            objectMapper.readValue(plainJson, new TypeReference<Map<String, String>>() {});
            account.setCredentials(credentialCipher.encrypt(plainJson));
            account.setUpdatedAt(LocalDateTime.now());
            gameAccountService.updateById(account);
            return true;
        } catch (Exception e) {
            log.warn("账号凭证迁移失败: accountId={}", account.getId());
            return false;
        }
    }

    private boolean isBcryptHash(String password) {
        return password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$");
    }

    private void seedSystemNotices() {
        Long count = systemNoticeMapper.selectCount(new QueryWrapper<>());
        if (count != null && count > 0) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        SystemNotice notice1 = new SystemNotice();
        notice1.setTitle("订单状态更新");
        notice1.setContent("您的订单已创建，请在 30 分钟内完成支付。");
        notice1.setLevel("info");
        notice1.setAction("查看订单");
        notice1.setCreatedAt(now.minusMinutes(10));
        systemNoticeMapper.insert(notice1);

        SystemNotice notice2 = new SystemNotice();
        notice2.setTitle("违规警告提醒");
        notice2.setContent("检测到异常操作记录，请遵守租赁规则避免处罚。");
        notice2.setLevel("warning");
        notice2.setAction("查看规则");
        notice2.setCreatedAt(now.minusHours(2));
        systemNoticeMapper.insert(notice2);

        SystemNotice notice3 = new SystemNotice();
        notice3.setTitle("押金退还通知");
        notice3.setContent("订单已完成，押金将在 1-3 日内退回。");
        notice3.setLevel("success");
        notice3.setAction("查看详情");
        notice3.setCreatedAt(now.minusDays(1));
        systemNoticeMapper.insert(notice3);

        log.info("系统通知种子数据已写入");
    }

    private void seedRenterMessages() {
        Long count = renterMessageMapper.selectCount(new QueryWrapper<>());
        if (count != null && count > 0) {
            return;
        }

        User owner = userService.getOne(new QueryWrapper<User>()
                .in("type", "OWNER", "BOTH")
                .orderByAsc("id")
                .last("limit 1"));
        if (owner == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        RenterMessage msg1 = new RenterMessage();
        msg1.setOwnerId(owner.getId());
        msg1.setRenterName("夜幕玩家");
        msg1.setContent("这个号有满改 M4 吗？需要看一下截图。");
        msg1.setIsRead(0);
        msg1.setCreatedAt(now.minusMinutes(30));
        renterMessageMapper.insert(msg1);

        RenterMessage msg2 = new RenterMessage();
        msg2.setOwnerId(owner.getId());
        msg2.setRenterName("阿卡丽");
        msg2.setContent("今晚能包夜吗？押金比例是多少？");
        msg2.setIsRead(0);
        msg2.setCreatedAt(now.minusHours(3));
        renterMessageMapper.insert(msg2);

        log.info("租客留言种子数据已写入");
    }
}
