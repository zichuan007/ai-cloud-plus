package com.ai.cloud.rbac.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.common.core.exception.BusinessException;
import com.ai.cloud.rbac.dao.entity.VerificationCode;

/**
 * 验证码服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
public interface IVerificationCodeService extends IService<VerificationCode> {

    /**
     * 生成验证码
     *
     * @param email 邮箱地址
     * @param type 验证码类型
     * @param expireMinutes 过期时间（分钟）
     * @return 生成的验证码
     * @author libin
     * @date 2026-04-17 00:00
     */
    String generateCode(String email, String type, int expireMinutes);

    /**
     * 验证验证码
     *
     * @param email 邮箱地址
     * @param type 验证码类型
     * @param code 验证码
     * @return 验证码实体
     * @throws BusinessException 验证失败时抛出异常
     * @author libin
     * @date 2026-04-17 00:00
     */
    VerificationCode validateCode(String email, String type, String code) throws BusinessException;

    /**
     * 标记验证码为已使用
     *
     * @param codeId 验证码ID
     * @return 是否标记成功
     * @author libin
     * @date 2026-04-17 00:00
     */
    boolean markAsUsed(Long codeId);

    /**
     * 清理过期的验证码
     *
     * @author libin
     * @date 2026-04-17 00:00
     */
    void cleanupExpiredCodes();
}
