'use client';

import { useState } from 'react';
import { codeGenApi } from '@/lib/api';
import { Code2, GitPullRequest, FileText, ArrowRight, Loader2, Copy, Check } from 'lucide-react';

const PIPELINE_STEPS = [
  { label: '需求', icon: FileText },
  { label: '代码生成', icon: Code2 },
  { label: '生成PR', icon: GitPullRequest },
];

export default function CodeGenerationPage() {
  const [projectId, setProjectId] = useState('');
  const [requirementId, setRequirementId] = useState('');
  const [techDesignContent, setTechDesignContent] = useState('');
  const [generatedCode, setGeneratedCode] = useState('');
  const [loading, setLoading] = useState(false);
  const [currentStep, setCurrentStep] = useState(-1);
  const [copied, setCopied] = useState(false);

  const handleGenerate = async () => {
    if (!projectId || !requirementId || !techDesignContent) return;
    setLoading(true);
    setCurrentStep(0);
    try {
      setCurrentStep(1);
      const res = await codeGenApi.generate(
        Number(projectId),
        Number(requirementId),
        techDesignContent
      );
      setGeneratedCode(res.data.data || '');
      setCurrentStep(2);
    } catch {
      setGeneratedCode('// 代码生成失败，请检查输入后重试');
    } finally {
      setLoading(false);
    }
  };

  const handleCopy = () => {
    navigator.clipboard.writeText(generatedCode);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <h1 className="text-3xl font-bold mb-2">AI 自动开发</h1>
      <p className="text-gray-400 mb-8">基于技术设计文档，AI 自动生成高质量代码</p>

      {/* Pipeline visualization */}
      <div className="flex items-center gap-2 mb-8 bg-gray-900 border border-gray-800 rounded-xl p-6">
        {PIPELINE_STEPS.map((step, i) => {
          const Icon = step.icon;
          const active = i <= currentStep;
          return (
            <div key={step.label} className="flex items-center gap-2">
              <div className={`flex items-center gap-2 px-4 py-2 rounded-lg transition-colors ${active ? 'bg-blue-600 text-white' : 'bg-gray-800 text-gray-500'}`}>
                <Icon size={18} />
                <span className="text-sm font-medium">{step.label}</span>
              </div>
              {i < PIPELINE_STEPS.length - 1 && (
                <ArrowRight size={18} className={active ? 'text-blue-400' : 'text-gray-700'} />
              )}
            </div>
          );
        })}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Input form */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">输入参数</h2>
          <div className="grid grid-cols-2 gap-4 mb-4">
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
          <div className="mb-4">
            <label className="block text-sm text-gray-400 mb-1">技术设计内容</label>
            <textarea
              value={techDesignContent}
              onChange={(e) => setTechDesignContent(e.target.value)}
              placeholder="粘贴技术设计文档内容..."
              rows={10}
              className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors resize-none font-mono text-sm"
            />
          </div>
          <button
            onClick={handleGenerate}
            disabled={loading || !projectId || !requirementId || !techDesignContent}
            className="w-full flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium py-2.5 rounded-lg transition-colors"
          >
            {loading ? (
              <>
                <Loader2 size={18} className="animate-spin" />
                代码生成中...
              </>
            ) : (
              <>
                <Code2 size={18} />
                生成代码
              </>
            )}
          </button>
        </div>

        {/* Generated code */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 flex flex-col">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-lg font-semibold">生成结果</h2>
            {generatedCode && (
              <button
                onClick={handleCopy}
                className="flex items-center gap-1 text-sm text-gray-400 hover:text-white transition-colors"
              >
                {copied ? <Check size={14} /> : <Copy size={14} />}
                {copied ? '已复制' : '复制'}
              </button>
            )}
          </div>
          <div className="flex-1 bg-gray-950 border border-gray-800 rounded-lg overflow-auto">
            {generatedCode ? (
              <pre className="p-4 text-sm font-mono text-green-400 whitespace-pre-wrap break-words">
                <code>{generatedCode}</code>
              </pre>
            ) : (
              <div className="flex items-center justify-center h-full min-h-[300px] text-gray-600">
                生成的代码将在此处显示
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Code diff area */}
      <div className="mt-6 bg-gray-900 border border-gray-800 rounded-xl p-6">
        <h2 className="text-lg font-semibold mb-4">Code Diff</h2>
        <div className="bg-gray-950 border border-gray-800 rounded-lg min-h-[200px] flex items-center justify-center text-gray-600 font-mono text-sm">
          代码变更对比将在此处显示
        </div>
      </div>
    </div>
  );
}
