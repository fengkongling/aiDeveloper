package com.aidevplatform.domain.repository;

import com.aidevplatform.domain.entity.DeploymentRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeploymentRepository extends BaseMapper<DeploymentRecord> {
}
