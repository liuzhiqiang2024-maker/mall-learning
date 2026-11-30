-- 支撑订单按用户分页：where user_id = ? order by id desc
-- 无此索引时：分页走主键反向全索引扫描（约 27ms），count 走全表扫描（约 10ms）
-- 有此索引后：分页 type=ref（约 2ms），count 走覆盖索引（约 1ms）
CREATE INDEX idx_user_id ON orders (user_id);
