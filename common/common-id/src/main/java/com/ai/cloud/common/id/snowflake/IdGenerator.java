package com.ai.cloud.common.id.snowflake;

/**
 * ID 生成器统一入口 提供全局唯一的 ID 生成服务
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-10
 */
public final class IdGenerator {

    private static SnowflakeIdGenerator snowflakeIdGenerator;

    private IdGenerator() {}

    public static void init(long workerId, long datacenterId) {
        snowflakeIdGenerator = new SnowflakeIdGenerator(workerId, datacenterId);
    }

    /**
     * 生成雪花 ID
     *
     * @return 唯一 ID
     */
    public static long nextId() {
        checkInitialized();
        return snowflakeIdGenerator.nextId();
    }

    /**
     * 生成雪花 ID (字符串形式)
     *
     * @return 唯一 ID 字符串
     */
    public static String nextIdStr() {
        checkInitialized();
        return snowflakeIdGenerator.nextIdStr();
    }

    /**
     * 生成业务序号 格式：前缀 + 时间戳 + 随机数
     *
     * @param prefix 业务前缀
     * @return 业务序号
     */
    public static String nextBusinessNo(String prefix) {
        String timestamp =
                new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return prefix + timestamp + random;
    }

    /**
     * 生成带日期的业务序号 格式：前缀 + yyyyMMdd + 6 位序号
     *
     * @param prefix 业务前缀
     * @param sequence 当日序号
     * @return 业务序号
     */
    public static String nextBusinessNo(String prefix, long sequence) {
        String date = new java.text.SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        return prefix + date + String.format("%06d", sequence);
    }

    private static void checkInitialized() {
        if (snowflakeIdGenerator == null) {
            throw new IllegalStateException(
                    "IdGenerator not initialized, please call init() first");
        }
    }
}
