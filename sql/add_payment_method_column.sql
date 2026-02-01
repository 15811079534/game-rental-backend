-- 添加支付方式字段到订单表
-- 执行时间：待定
-- 说明：实体类中已定义 paymentMethod 字段，但数据库表中缺少对应列

ALTER TABLE orders
ADD COLUMN payment_method VARCHAR(50) DEFAULT 'alipay'
COMMENT '支付方式：alipay-支付宝, wechat-微信, balance-余额'
AFTER status;

-- 验证字段是否添加成功
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_DEFAULT, COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'orders' AND COLUMN_NAME = 'payment_method';
