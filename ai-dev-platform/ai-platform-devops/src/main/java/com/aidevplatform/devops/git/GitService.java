package com.aidevplatform.devops.git;

/**
 * Git 操作服务接口 — 代码提交、分支管理、PR 创建。
 */
public interface GitService {

    void cloneRepository(Long projectId, String repoUrl, String targetPath);

    void createBranch(Long projectId, String branchName);

    String commitCode(Long projectId, String branch, String code, String message);

    String createPullRequest(Long projectId, String branch, String title);

    String getDiff(Long projectId, String fromCommit, String toCommit);

    void mergeBranch(Long projectId, String branch);
}
