package com.aidevplatform.common.model;

import lombok.Data;

@Data
public class PageRequest {
    private int page = 1;
    private int size = 20;
    private String sortBy;
    private String sortOrder = "desc";
}
