package com.aidevplatform.domain.repository;

import com.aidevplatform.domain.entity.KnowledgeDocument;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface KnowledgeDocumentRepository extends BaseMapper<KnowledgeDocument> {
}
