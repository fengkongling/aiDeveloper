'use client';

import { useState } from 'react';
import { pipelineApi } from '@/lib/api';
import {
  Workflow, Loader2, Play, FileText, Cpu, Code2,
  ShieldCheck, FlaskConical, Rocket, CheckCircle2, Circle,
} from 'lucide-react';

const PIPELINE_STEPS = [
  { key: 'requirement', label: '需求分析', icon: FileText },
  { key: 'prd', label: 'PRD 生成', icon: FileText },
  { key: 'design', label: '技术设计', icon: Cpu },
  { key: 'code', label: '代码生成', icon: Code2 },
  { key: 'review', label: '代码审查', icon: ShieldCheck },
  { key: 'test', label: '自动测试', icon: FlaskConical },
  { key: 'deploy', label: '部署上线', icon: Rocket },
];

export default function PipelinePage() {
  const [projectId, setProjectId] = useState('');
  const [requirementId, setRequirementId] = useState('');
  const [loading, setLoading] = useState(false);
  const [currentStep, setCurrentStep] = useState(-1);
  const [statusMessage, setStatusMessage] = useState('');

  const handleStart = async () => {
    if (!projectId || !requirementId) return;
    setLoading(true);
    setCurrentStep(0);
    setStatusMessage('流水线启动中...');

    try {
      const res = await pipelineApi.start({
        projectId: Number(projectId),
        requirementId: Number(requirementId),
      });

      for (let i = 1; i <= PIPELINE_STEPS.length; i++) {
        await new Promise((r) => setTimeout(r, 800));
        setCurrentStep(i);
        setStatusMessage(`${PIPELINE_STEPS[Math.min(i, PIPELINE_STEPS.length - 1)].label} 进行中...`);
      }

      setStatusMessage(res.data.data || '流水线执行完成');
      setCurrentStep(PIPELINE_STEPS.length);
    } catch {
      setStatusMessage('流水线执行失败，请重试');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <div className="text-center mb-10">
        <h1 className="text-4xl font-bold mb-3">一键流水线</h1>
        <p className="text-xl text-gray-400">从需求到部署，AI 全链路自动化</p>
      </div>

      {/* Pipeline visualization */}
      <div className="bg-gray-900 border border-gray-800 rounded-xl p-8 mb-8">
        <div className="flex items-center justify-between relative">
          {/* Connection line */}
          <div className="absolute top-6 left-8 right-8 h-0.5 bg-gray-800 z-0" />
          <div
            className="absolute top-6 left-8 h-0.5 bg-blue-500 z-0 transition-all duration-500"
            style={{ width: currentStep >= 0 ? `${Math.min((currentStep / (PIPELINE_STEPS.length - 1)) * 100, 100)}%` : '0%' }}
          />

          {PIPELINE_STEPS.map((step, i) => {
            const Icon = step.icon;
            const done = i < currentStep;
            const active = i === currentStep;
            return (
              <div key={step.key} className="flex flex-col items-center gap-2 relative z-10">
                <div className={`w-12 h-12 rounded-full flex items-center justify-center border-2 transition-all duration-300 ${
                  done
                    ? 'bg-blue-600 border-blue-500'
                    : active
                    ? 'bg-blue-500/20 border-blue-500 animate-pulse'
                    : 'bg-gray-800 border-gray-700'
                }`}>
                  {done ? (
                    <CheckCircle2 size={20} className="text-white" />
                  ) : active ? (
                    <Loader2 size={20} className="text-blue-400 animate-spin" />
                  ) : (
                    <Icon size={18} className="text-gray-500" />
                  )}
                </div>
                <span className={`text-xs font-medium transition-colors ${
                  done ? 'text-blue-400' : active ? 'text-white' : 'text-gray-600'
                }`}>
                  {step.label}
                </span>
              </div>
            );
          })}
        </div>
      </div>

      {/* Form and status */}
      <div className="max-w-xl mx-auto">
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-6">
          <div className="grid grid-cols-2 gap-4 mb-6">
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
              <label className="block text-sm text-gray-400 mb-1">Requirement ID</label>
              <input
                type="number"
                value={requirementId}
                onChange={(e) => setRequirementId(e.target.value)}
                placeholder="需求 ID"
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
              />
            </div>
          </div>

          <button
            onClick={handleStart}
            disabled={loading || !projectId || !requirementId}
            className="w-full flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-semibold py-3 rounded-lg text-lg transition-colors"
          >
            {loading ? (
              <>
                <Loader2 size={22} className="animate-spin" />
                执行中...
              </>
            ) : (
              <>
                <Play size={22} />
                启动流水线
              </>
            )}
          </button>
        </div>

        {/* Status area */}
        {statusMessage && (
          <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 text-center">
            <div className="flex items-center justify-center gap-2 text-gray-300">
              {loading ? (
                <Loader2 size={18} className="animate-spin text-blue-400" />
              ) : currentStep >= PIPELINE_STEPS.length ? (
                <CheckCircle2 size={18} className="text-green-400" />
              ) : (
                <Circle size={18} className="text-gray-500" />
              )}
              <span>{statusMessage}</span>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
