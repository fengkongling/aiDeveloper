package com.aidevplatform.domain.repository;

import com.aidevplatform.domain.entity.CodeReviewRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CodeReviewRepository extends BaseMapper<CodeReviewRecord> {
}
