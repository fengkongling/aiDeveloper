package com.aidevplatform.domain.repository;

import com.aidevplatform.domain.entity.AgentTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AgentTaskRepository extends BaseMapper<AgentTask> {
}
