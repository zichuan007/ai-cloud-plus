package com.ai.cloud.rbac.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;

import com.ai.cloud.rbac.dao.entity.Dept;

/**
 * 部门服务接口
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
public interface IDeptService extends IService<Dept> {

    /**
     * 获取当前用户可见的部门树
     *
     * @return 部门树形结构
     * @author libin
     * @date 2026-04-17 00:00
     */
    List<Dept> getDeptTreeByCurrentUser();
}
