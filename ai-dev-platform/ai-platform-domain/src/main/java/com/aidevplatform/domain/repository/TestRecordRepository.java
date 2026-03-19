package com.aidevplatform.domain.repository;

import com.aidevplatform.domain.entity.TestRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TestRecordRepository extends BaseMapper<TestRecord> {
}
