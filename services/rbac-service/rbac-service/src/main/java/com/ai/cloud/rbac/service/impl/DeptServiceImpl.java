package com.ai.cloud.rbac.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.rbac.dao.entity.Dept;
import com.ai.cloud.rbac.dao.mapper.DeptMapper;
import com.ai.cloud.rbac.service.IDeptService;

import lombok.RequiredArgsConstructor;

/**
 * 部门服务实现类 提供部门CRUD及树形结构等业务逻辑
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 */
@Service
@RequiredArgsConstructor
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements IDeptService {

    private final DeptMapper deptMapper;
}
