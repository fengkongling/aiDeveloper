package com.aidevplatform.domain.repository;

import com.aidevplatform.domain.entity.Requirement;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RequirementRepository extends BaseMapper<Requirement> {
}
