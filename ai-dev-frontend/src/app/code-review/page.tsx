'use client';

import { useState } from 'react';
import { codeReviewApi } from '@/lib/api';
import { ShieldCheck, Loader2, AlertTriangle, Bug, Zap, Wrench } from 'lucide-react';

interface ReviewIssue {
  type: 'code' | 'security' | 'performance';
  severity: 'high' | 'medium' | 'low';
  description: string;
  suggestion: string;
}

const SEVERITY_STYLES: Record<string, string> = {
  high: 'bg-red-500/20 text-red-400 border-red-500/30',
  medium: 'bg-yellow-500/20 text-yellow-400 border-yellow-500/30',
  low: 'bg-blue-500/20 text-blue-400 border-blue-500/30',
};

const SEVERITY_LABELS: Record<string, string> = {
  high: '高',
  medium: '中',
  low: '低',
};

const CATEGORY_CONFIG = [
  { key: 'code', label: '代码问题', icon: Bug, color: 'text-red-400' },
  { key: 'security', label: '安全问题', icon: AlertTriangle, color: 'text-yellow-400' },
  { key: 'performance', label: '性能问题', icon: Zap, color: 'text-blue-400' },
] as const;

function parseReviewResult(raw: string): ReviewIssue[] {
  try {
    const parsed = JSON.parse(raw);
    if (Array.isArray(parsed)) return parsed;
  } catch {
    // fallback: wrap raw text as a single issue
  }
  return [{ type: 'code', severity: 'medium', description: raw, suggestion: '请参考 AI 建议进行优化' }];
}

export default function CodeReviewPage() {
  const [projectId, setProjectId] = useState('');
  const [code, setCode] = useState('');
  const [issues, setIssues] = useState<ReviewIssue[]>([]);
  const [rawResult, setRawResult] = useState('');
  const [loading, setLoading] = useState(false);
  const [reviewed, setReviewed] = useState(false);

  const handleReview = async () => {
    if (!projectId || !code) return;
    setLoading(true);
    setReviewed(false);
    try {
      const res = await codeReviewApi.review(Number(projectId), code);
      const data = res.data.data || '';
      setRawResult(data);
      setIssues(parseReviewResult(data));
      setReviewed(true);
    } catch {
      setRawResult('审查失败，请重试');
      setIssues([]);
      setReviewed(true);
    } finally {
      setLoading(false);
    }
  };

  const groupedIssues = CATEGORY_CONFIG.map((cat) => ({
    ...cat,
    items: issues.filter((i) => i.type === cat.key),
  }));

  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <h1 className="text-3xl font-bold mb-2">Code Review</h1>
      <p className="text-gray-400 mb-8">AI 智能代码审查，发现潜在问题与优化建议</p>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Input */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">提交审查</h2>
          <div className="mb-4">
            <label className="block text-sm text-gray-400 mb-1">Project ID</label>
            <input
              type="number"
              value={projectId}
              onChange={(e) => setProjectId(e.target.value)}
              placeholder="项目 ID"
              className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
            />
          </div>
          <div className="mb-4">
            <label className="block text-sm text-gray-400 mb-1">代码内容</label>
            <textarea
              value={code}
              onChange={(e) => setCode(e.target.value)}
              placeholder="粘贴需要审查的代码..."
              rows={14}
              className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors resize-none font-mono text-sm"
            />
          </div>
          <button
            onClick={handleReview}
            disabled={loading || !projectId || !code}
            className="w-full flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium py-2.5 rounded-lg transition-colors"
          >
            {loading ? (
              <>
                <Loader2 size={18} className="animate-spin" />
                审查中...
              </>
            ) : (
              <>
                <ShieldCheck size={18} />
                AI 审查
              </>
            )}
          </button>
        </div>

        {/* Results */}
        <div className="space-y-4">
          {!reviewed && !loading && (
            <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 flex items-center justify-center min-h-[400px] text-gray-600">
              审查结果将在此处显示
            </div>
          )}

          {reviewed && groupedIssues.map((cat) => {
            const Icon = cat.icon;
            return (
              <div key={cat.key} className="bg-gray-900 border border-gray-800 rounded-xl p-6">
                <div className="flex items-center gap-2 mb-4">
                  <Icon size={20} className={cat.color} />
                  <h3 className="text-lg font-semibold">{cat.label}</h3>
                  <span className="ml-auto text-sm text-gray-500">{cat.items.length} 个问题</span>
                </div>
                {cat.items.length === 0 ? (
                  <p className="text-gray-600 text-sm">未发现问题</p>
                ) : (
                  <div className="space-y-3">
                    {cat.items.map((issue, idx) => (
                      <div key={idx} className="bg-gray-800/50 border border-gray-700/50 rounded-lg p-4">
                        <div className="flex items-start gap-3">
                          <span className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-medium border ${SEVERITY_STYLES[issue.severity]}`}>
                            {SEVERITY_LABELS[issue.severity]}
                          </span>
                          <div className="flex-1">
                            <p className="text-sm text-gray-200 mb-2">{issue.description}</p>
                            <p className="text-sm text-gray-400">
                              <span className="text-gray-500">建议：</span>
                              {issue.suggestion}
                            </p>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            );
          })}

          {reviewed && (
            <button className="w-full flex items-center justify-center gap-2 bg-gray-800 hover:bg-gray-700 border border-gray-700 text-white font-medium py-2.5 rounded-lg transition-colors">
              <Wrench size={18} />
              AI 自动修复
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
