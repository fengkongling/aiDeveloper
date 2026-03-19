package com.aidevplatform.devops.git;

import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.revwalk.RevCommit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Git 服务实现 — 基于 JGit 实现本地 Git 操作。
 * 生产环境可扩展为调用 GitHub/GitLab API。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GitServiceImpl implements GitService {

    @Value("${devops.git.workspace:/tmp/ai-dev-repos}")
    private String workspacePath;

    private final ConcurrentHashMap<Long, Git> gitCache = new ConcurrentHashMap<>();

    @Override
    public void cloneRepository(Long projectId, String repoUrl, String targetPath) {
        try {
            Git git = Git.cloneRepository()
                    .setURI(repoUrl)
                    .setDirectory(new File(targetPath))
                    .call();
            gitCache.put(projectId, git);
            log.info("仓库克隆成功: projectId={}, url={}", projectId, repoUrl);
        } catch (GitAPIException e) {
            throw new BizException(ErrorCode.GIT_ERROR, "克隆仓库失败: " + e.getMessage());
        }
    }

    @Override
    public void createBranch(Long projectId, String branchName) {
        try {
            Git git = getGit(projectId);
            git.checkout()
                    .setCreateBranch(true)
                    .setName(branchName)
                    .call();
            log.info("分支已创建: projectId={}, branch={}", projectId, branchName);
        } catch (GitAPIException e) {
            throw new BizException(ErrorCode.GIT_ERROR, "创建分支失败: " + e.getMessage());
        }
    }

    @Override
    public String commitCode(Long projectId, String branch, String code, String message) {
        try {
            Git git = getGit(projectId);
            Path repoPath = git.getRepository().getWorkTree().toPath();
            Path codePath = repoPath.resolve("generated-code.java");
            Files.writeString(codePath, code);

            git.add().addFilepattern(".").call();
            RevCommit commit = git.commit().setMessage(message).call();

            String hash = commit.getName();
            log.info("代码已提交: projectId={}, commit={}", projectId, hash);
            return hash;
        } catch (GitAPIException | IOException e) {
            throw new BizException(ErrorCode.GIT_ERROR, "提交代码失败: " + e.getMessage());
        }
    }

    @Override
    public String createPullRequest(Long projectId, String branch, String title) {
        // TODO: 集成 GitHub/GitLab API 创建真实 PR
        log.info("创建PR: projectId={}, branch={}, title={}", projectId, branch, title);
        return String.format("https://github.com/project/%d/pull/new/%s", projectId, branch);
    }

    @Override
    public String getDiff(Long projectId, String fromCommit, String toCommit) {
        log.info("获取Diff: projectId={}, from={}, to={}", projectId, fromCommit, toCommit);
        return "diff content";
    }

    @Override
    public void mergeBranch(Long projectId, String branch) {
        try {
            Git git = getGit(projectId);
            git.checkout().setName("main").call();
            git.merge()
                    .include(git.getRepository().resolve(branch))
                    .call();
            log.info("分支已合并: projectId={}, branch={}", projectId, branch);
        } catch (GitAPIException | IOException e) {
            throw new BizException(ErrorCode.GIT_ERROR, "合并分支失败: " + e.getMessage());
        }
    }

    private Git getGit(Long projectId) {
        return gitCache.computeIfAbsent(projectId, id -> {
            try {
                Path repoDir = Path.of(workspacePath, String.valueOf(id));
                if (!Files.exists(repoDir)) {
                    Files.createDirectories(repoDir);
                    return Git.init().setDirectory(repoDir.toFile()).call();
                }
                return Git.open(repoDir.toFile());
            } catch (Exception e) {
                throw new BizException(ErrorCode.GIT_ERROR, "打开Git仓库失败");
            }
        });
    }
}
