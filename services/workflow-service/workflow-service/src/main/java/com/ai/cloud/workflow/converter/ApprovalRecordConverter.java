package com.ai.cloud.workflow.converter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ai.cloud.workflow.api.vo.ApprovedRecordVO;
import com.ai.cloud.workflow.dao.entity.WfProcessApprovalRecords;

/**
 * 审批记录转换器 负责 ApprovedRecordVO 与 WfProcessApprovalRecords 实体之间的转换。
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-18
 */
@Component
public class ApprovalRecordConverter {

    /**
     * 将 ApprovedRecordVO 转换为 WfProcessApprovalRecords 实体
     *
     * @param vo 已审批记录值对象
     * @return WfProcessApprovalRecords 审批记录实体
     */
    public WfProcessApprovalRecords toEntity(ApprovedRecordVO vo) {
        if (vo == null) {
            return null;
        }

        WfProcessApprovalRecords record = new WfProcessApprovalRecords();
        record.setProcessInstanceId(vo.getProcessInstanceId());
        record.setNodeName(vo.getNodeName());
        record.setApprovalAction(vo.getApprovalAction());
        record.setApprovalTime(vo.getApprovalTime());
        return record;
    }

    /**
     * 将 ApprovedRecordVO 列表转换为 WfProcessApprovalRecords 实体列表
     *
     * @param voList 已审批记录值对象列表
     * @return WfProcessApprovalRecords 审批记录实体列表
     */
    public List<WfProcessApprovalRecords> toEntityList(List<ApprovedRecordVO> voList) {
        if (voList == null || voList.isEmpty()) {
            return Collections.emptyList();
        }

        return voList.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}
