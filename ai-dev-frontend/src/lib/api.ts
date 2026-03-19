import axios from 'axios';

const api = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080',
  timeout: 120000,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    console.error('API Error:', err.response?.data || err.message);
    return Promise.reject(err);
  }
);

export interface ApiResult<T> {
  code: number;
  message: string;
  data: T;
  timestamp: number;
}

// --- Projects ---
export const projectApi = {
  list: () => api.get<ApiResult<any[]>>('/api/v1/projects'),
  create: (data: { name: string; description?: string; gitRepoUrl?: string; techStack?: string }) =>
    api.post<ApiResult<any>>('/api/v1/projects', data),
  indexRepo: (projectId: number, repoPath: string) =>
    api.post<ApiResult<string>>(`/api/v1/projects/${projectId}/index?repoPath=${repoPath}`),
};

// --- Requirements ---
export const requirementApi = {
  create: (data: { projectId: number; businessBackground: string; userType: string; functionDescription: string; priority?: string }) =>
    api.post<ApiResult<any>>('/api/v1/requirements', data),
  listByProject: (projectId: number) =>
    api.get<ApiResult<any[]>>(`/api/v1/requirements/project/${projectId}`),
  getById: (id: number) =>
    api.get<ApiResult<any>>(`/api/v1/requirements/${id}`),
};

// --- PRD ---
export const prdApi = {
  generate: (requirementId: number) =>
    api.post<ApiResult<string>>(`/api/v1/prd/generate/${requirementId}`),
  getById: (id: number) =>
    api.get<ApiResult<any>>(`/api/v1/prd/${id}`),
  getByRequirement: (requirementId: number) =>
    api.get<ApiResult<any>>(`/api/v1/prd/requirement/${requirementId}`),
};

// --- Tech Design ---
export const techDesignApi = {
  generate: (prdId: number) =>
    api.post<ApiResult<string>>(`/api/v1/tech-design/generate/${prdId}`),
};

// --- Code Generation ---
export const codeGenApi = {
  generate: (projectId: number, requirementId: number, techDesignContent: string) =>
    api.post<ApiResult<string>>(`/api/v1/code-generation/generate?projectId=${projectId}&requirementId=${requirementId}&techDesignContent=${encodeURIComponent(techDesignContent)}`),
  listByProject: (projectId: number) =>
    api.get<ApiResult<any[]>>(`/api/v1/code-generation/project/${projectId}`),
};

// --- Code Review ---
export const codeReviewApi = {
  review: (projectId: number, code: string) =>
    api.post<ApiResult<string>>(`/api/v1/code-review/review?projectId=${projectId}&code=${encodeURIComponent(code)}`),
  listByProject: (projectId: number) =>
    api.get<ApiResult<any[]>>(`/api/v1/code-review/project/${projectId}`),
};

// --- Tests ---
export const testApi = {
  generate: (projectId: number, code: string) =>
    api.post<ApiResult<string>>(`/api/v1/tests/generate?projectId=${projectId}&code=${encodeURIComponent(code)}`),
  listByProject: (projectId: number) =>
    api.get<ApiResult<any[]>>(`/api/v1/tests/project/${projectId}`),
};

// --- CI/CD ---
export const cicdApi = {
  trigger: (data: { projectId: number; environment: string; branch: string; imageTag?: string }) =>
    api.post<ApiResult<string>>('/api/v1/cicd/trigger', data),
  deploy: (data: { projectId: number; environment: string; branch: string; imageTag?: string }) =>
    api.post<ApiResult<string>>('/api/v1/cicd/deploy', data),
  getStatus: (pipelineId: string) =>
    api.get<ApiResult<any>>(`/api/v1/cicd/status/${pipelineId}`),
  listDeployments: (projectId: number) =>
    api.get<ApiResult<any[]>>(`/api/v1/cicd/deployments/${projectId}`),
};

// --- Monitor ---
export const monitorApi = {
  getPipeline: (pipelineId: number) =>
    api.get<ApiResult<any>>(`/api/v1/monitor/pipeline/${pipelineId}`),
  listPipelines: (projectId: number) =>
    api.get<ApiResult<any[]>>(`/api/v1/monitor/pipelines/${projectId}`),
  listTasks: (pipelineId: number) =>
    api.get<ApiResult<any[]>>(`/api/v1/monitor/tasks/${pipelineId}`),
};

// --- Pipeline ---
export const pipelineApi = {
  start: (data: { projectId: number; requirementId: number; fromPhase?: string }) =>
    api.post<ApiResult<string>>('/api/v1/pipeline/start', data),
};

// --- Knowledge ---
export const knowledgeApi = {
  add: (data: { title: string; content: string; category: string }) =>
    api.post<ApiResult<any>>('/api/v1/knowledge', data),
  search: (query: string, topK?: number) =>
    api.get<ApiResult<any[]>>(`/api/v1/knowledge/search?query=${query}&topK=${topK || 5}`),
  list: () => api.get<ApiResult<any[]>>('/api/v1/knowledge'),
};

export default api;
