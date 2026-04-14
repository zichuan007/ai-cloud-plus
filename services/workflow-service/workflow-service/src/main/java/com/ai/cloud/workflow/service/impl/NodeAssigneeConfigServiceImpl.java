package com.ai.cloud.workflow.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.ai.cloud.workflow.dao.entity.WfNodeAssigneeConfig;
import com.ai.cloud.workflow.dao.mapper.WfNodeAssigneeConfigMapper;
import com.ai.cloud.workflow.service.NodeAssigneeConfigService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 节点审批人配置服务实现
 *
 * @author libin
 * @version V2.0.0
 * @since 2026-04-14
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NodeAssigneeConfigServiceImpl
        extends ServiceImpl<WfNodeAssigneeConfigMapper, WfNodeAssigneeConfig>
        implements NodeAssigneeConfigService {

    private final WfNodeAssigneeConfigMapper configMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WfNodeAssigneeConfig create(WfNodeAssigneeConfig config) {
        config.setDeleteFlag(0);
        config.setValidStatus(1);
        save(config);
        log.info(
                "创建节点配置: processDefKey={}, nodeId={}",
                config.getProcessDefKey(),
                config.getNodeId());
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WfNodeAssigneeConfig update(WfNodeAssigneeConfig config) {
        updateById(config);
        log.info("更新节点配置: id={}", config.getId());
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WfNodeAssigneeConfig config = getById(id);
        if (config != null) {
            config.setDeleteFlag(1);
            updateById(config);
            log.info("删除节点配置: id={}", id);
        }
    }

    @Override
    public WfNodeAssigneeConfig getById(Long id) {
        return configMapper.selectById(id);
    }

    @Override
    public WfNodeAssigneeConfig getByProcessNode(String processDefKey, String nodeId) {
        return configMapper.selectByProcessNode(processDefKey, nodeId);
    }

    @Override
    public List<WfNodeAssigneeConfig> listByProcessDefKey(String processDefKey) {
        return configMapper.selectByProcessDefKey(processDefKey);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSave(String processDefKey, List<WfNodeAssigneeConfig> configs) {
        // 先删除旧配置
        LambdaQueryWrapper<WfNodeAssigneeConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfNodeAssigneeConfig::getProcessDefKey, processDefKey)
                .eq(WfNodeAssigneeConfig::getDeleteFlag, 0);
        List<WfNodeAssigneeConfig> oldConfigs = list(wrapper);
        for (WfNodeAssigneeConfig old : oldConfigs) {
            old.setDeleteFlag(1);
            updateById(old);
        }

        // 保存新配置
        for (WfNodeAssigneeConfig config : configs) {
            config.setProcessDefKey(processDefKey);
            config.setDeleteFlag(0);
            config.setValidStatus(1);
            save(config);
        }
        log.info("批量保存节点配置: processDefKey={}, 数量={}", processDefKey, configs.size());
    }
}
