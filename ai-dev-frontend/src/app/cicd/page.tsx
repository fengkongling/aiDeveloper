'use client';

import { useState } from 'react';
import { cicdApi } from '@/lib/api';
import { Rocket, Loader2, Play, Upload, CheckCircle2, Clock, Circle, ArrowRight } from 'lucide-react';

const PIPELINE_STAGES = [
  { key: 'build', label: 'Build' },
  { key: 'test', label: 'Test' },
  { key: 'deploy', label: 'Deploy' },
];

const ENV_TABS = ['dev', 'test', 'prod'] as const;
type EnvType = (typeof ENV_TABS)[number];

const ENV_LABELS: Record<EnvType, string> = {
  dev: '开发环境',
  test: '测试环境',
  prod: '生产环境',
};

interface Deployment {
  id: string;
  environment: string;
  branch: string;
  status: string;
  timestamp: string;
}

export default function CicdPage() {
  const [projectId, setProjectId] = useState('');
  const [branch, setBranch] = useState('main');
  const [activeEnv, setActiveEnv] = useState<EnvType>('dev');
  const [loading, setLoading] = useState(false);
  const [deploying, setDeploying] = useState(false);
  const [pipelineStatus, setPipelineStatus] = useState<Record<string, 'pending' | 'running' | 'success'>>({
    build: 'pending',
    test: 'pending',
    deploy: 'pending',
  });
  const [deployments, setDeployments] = useState<Deployment[]>([]);

  const handleTrigger = async () => {
    if (!projectId) return;
    setLoading(true);
    setPipelineStatus({ build: 'running', test: 'pending', deploy: 'pending' });
    try {
      await cicdApi.trigger({
        projectId: Number(projectId),
        environment: activeEnv,
        branch,
      });
      setPipelineStatus({ build: 'success', test: 'success', deploy: 'pending' });
    } catch {
      setPipelineStatus({ build: 'success', test: 'pending', deploy: 'pending' });
    } finally {
      setLoading(false);
    }
  };

  const handleDeploy = async () => {
    if (!projectId) return;
    setDeploying(true);
    setPipelineStatus((prev) => ({ ...prev, deploy: 'running' }));
    try {
      await cicdApi.deploy({
        projectId: Number(projectId),
        environment: activeEnv,
        branch,
      });
      setPipelineStatus((prev) => ({ ...prev, deploy: 'success' }));
      setDeployments((prev) => [
        {
          id: `deploy-${Date.now()}`,
          environment: activeEnv,
          branch,
          status: 'success',
          timestamp: new Date().toLocaleString('zh-CN'),
        },
        ...prev,
      ]);
    } catch {
      setPipelineStatus((prev) => ({ ...prev, deploy: 'pending' }));
    } finally {
      setDeploying(false);
    }
  };

  const statusIcon = (status: string) => {
    if (status === 'success') return <CheckCircle2 size={20} className="text-green-400" />;
    if (status === 'running') return <Loader2 size={20} className="text-yellow-400 animate-spin" />;
    return <Circle size={20} className="text-gray-600" />;
  };

  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <h1 className="text-3xl font-bold mb-2">CI / CD</h1>
      <p className="text-gray-400 mb-8">持续集成与持续部署，自动化构建、测试和发布</p>

      {/* Pipeline visualization */}
      <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-6">
        <h2 className="text-lg font-semibold mb-4">Pipeline 状态</h2>
        <div className="flex items-center justify-center gap-4">
          {PIPELINE_STAGES.map((stage, i) => (
            <div key={stage.key} className="flex items-center gap-4">
              <div className="flex flex-col items-center gap-2">
                <div className={`w-14 h-14 rounded-full flex items-center justify-center border-2 transition-colors ${
                  pipelineStatus[stage.key] === 'success'
                    ? 'border-green-500 bg-green-500/10'
                    : pipelineStatus[stage.key] === 'running'
                    ? 'border-yellow-500 bg-yellow-500/10'
                    : 'border-gray-700 bg-gray-800'
                }`}>
                  {statusIcon(pipelineStatus[stage.key])}
                </div>
                <span className="text-sm font-medium text-gray-300">{stage.label}</span>
              </div>
              {i < PIPELINE_STAGES.length - 1 && (
                <ArrowRight size={20} className={pipelineStatus[stage.key] === 'success' ? 'text-green-400' : 'text-gray-700'} />
              )}
            </div>
          ))}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Trigger form */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">触发流水线</h2>

          {/* Environment tabs */}
          <div className="flex items-center gap-1 mb-4 bg-gray-800 rounded-lg p-1">
            {ENV_TABS.map((env) => (
              <button
                key={env}
                onClick={() => setActiveEnv(env)}
                className={`flex-1 text-sm font-medium py-2 rounded-md transition-colors ${
                  activeEnv === env ? 'bg-blue-600 text-white' : 'text-gray-400 hover:text-white'
                }`}
              >
                {ENV_LABELS[env]}
              </button>
            ))}
          </div>

          <div className="space-y-4 mb-4">
            <div>
              <label className="block text-sm text-gray-400 mb-1">Project ID</label>
              <input
                type="number"
                value={projectId}
                onChange={(e) => setProjectId(e.target.value)}
                placeholder="项目 ID"
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
              />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Branch</label>
              <input
                type="text"
                value={branch}
                onChange={(e) => setBranch(e.target.value)}
                placeholder="分支名称"
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
              />
            </div>
          </div>

          <div className="flex gap-3">
            <button
              onClick={handleTrigger}
              disabled={loading || !projectId}
              className="flex-1 flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium py-2.5 rounded-lg transition-colors"
            >
              {loading ? <Loader2 size={18} className="animate-spin" /> : <Play size={18} />}
              触发流水线
            </button>
            <button
              onClick={handleDeploy}
              disabled={deploying || !projectId}
              className="flex-1 flex items-center justify-center gap-2 bg-green-600 hover:bg-green-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium py-2.5 rounded-lg transition-colors"
            >
              {deploying ? <Loader2 size={18} className="animate-spin" /> : <Upload size={18} />}
              部署
            </button>
          </div>
        </div>

        {/* Deployment history */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">部署历史</h2>
          {deployments.length === 0 ? (
            <div className="flex items-center justify-center min-h-[200px] text-gray-600">
              暂无部署记录
            </div>
          ) : (
            <div className="space-y-3">
              {deployments.map((d) => (
                <div key={d.id} className="flex items-center gap-4 bg-gray-800/50 border border-gray-700/50 rounded-lg p-4">
                  <CheckCircle2 size={18} className="text-green-400 shrink-0" />
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium truncate">
                      {ENV_LABELS[d.environment as EnvType] || d.environment} / {d.branch}
                    </p>
                    <p className="text-xs text-gray-500">{d.timestamp}</p>
                  </div>
                  <span className="text-xs px-2 py-0.5 rounded bg-green-500/20 text-green-400 border border-green-500/30">
                    {d.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
