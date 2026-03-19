package com.aidevplatform.domain.repository;

import com.aidevplatform.domain.entity.CodeGeneration;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CodeGenerationRepository extends BaseMapper<CodeGeneration> {
}
