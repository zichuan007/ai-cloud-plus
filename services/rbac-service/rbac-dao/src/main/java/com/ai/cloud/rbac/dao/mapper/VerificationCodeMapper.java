package com.ai.cloud.rbac.dao.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.ai.cloud.rbac.dao.entity.VerificationCode;

/**
 * 验证码Mapper接口 对应数据库表 tb_verification_code
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Mapper
public interface VerificationCodeMapper extends BaseMapper<VerificationCode> {
    /** 根据邮箱和类型查找未使用的验证码 */
    List<VerificationCode> selectUnusedByEmailAndType(
            @Param("email") String email, @Param("type") String type);

    /** 根据邮箱、类型和验证码查找未使用的验证码 */
    VerificationCode selectUnusedByEmailTypeAndCode(
            @Param("email") String email, @Param("type") String type, @Param("code") String code);

    /** 删除过期的验证码 */
    int deleteExpiredCodes(@Param("expireTime") LocalDateTime expireTime);
}
