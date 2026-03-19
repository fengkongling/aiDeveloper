package com.aidevplatform.domain.repository;

import com.aidevplatform.domain.entity.Pipeline;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PipelineRepository extends BaseMapper<Pipeline> {
}
