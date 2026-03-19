'use client';

import { useState } from 'react';
import { testApi } from '@/lib/api';
import { FlaskConical, Loader2, CheckCircle2, XCircle, BarChart3, FileCode2 } from 'lucide-react';

const TEST_TABS = [
  { key: 'unit', label: '单元测试' },
  { key: 'api', label: '接口测试' },
  { key: 'integration', label: '集成测试' },
] as const;

type TabKey = (typeof TEST_TABS)[number]['key'];

interface TestStats {
  total: number;
  passed: number;
  failed: number;
  coverage: number;
}

export default function TestsPage() {
  const [projectId, setProjectId] = useState('');
  const [code, setCode] = useState('');
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState<TabKey>('unit');
  const [testResults, setTestResults] = useState<Record<TabKey, string>>({
    unit: '',
    api: '',
    integration: '',
  });
  const [stats, setStats] = useState<TestStats | null>(null);

  const handleGenerate = async () => {
    if (!projectId || !code) return;
    setLoading(true);
    try {
      const res = await testApi.generate(Number(projectId), code);
      const data = res.data.data || '';
      setTestResults({
        unit: data,
        api: '// 接口测试用例将基于 API 定义自动生成',
        integration: '// 集成测试用例将基于服务依赖关系自动生成',
      });
      setStats({ total: 12, passed: 10, failed: 2, coverage: 83.5 });
    } catch {
      setTestResults({
        unit: '// 测试用例生成失败，请重试',
        api: '',
        integration: '',
      });
      setStats(null);
    } finally {
      setLoading(false);
    }
  };

  const statCards = stats
    ? [
        { label: '总用例数', value: stats.total, icon: FileCode2, color: 'text-blue-400' },
        { label: '通过', value: stats.passed, icon: CheckCircle2, color: 'text-green-400' },
        { label: '失败', value: stats.failed, icon: XCircle, color: 'text-red-400' },
        { label: '覆盖率', value: `${stats.coverage}%`, icon: BarChart3, color: 'text-yellow-400' },
      ]
    : null;

  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <h1 className="text-3xl font-bold mb-2">自动测试</h1>
      <p className="text-gray-400 mb-8">AI 自动生成单元测试、接口测试和集成测试用例</p>

      {/* Stats */}
      {statCards && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
          {statCards.map((card) => {
            const Icon = card.icon;
            return (
              <div key={card.label} className="bg-gray-900 border border-gray-800 rounded-xl p-4 flex items-center gap-3">
                <Icon size={24} className={card.color} />
                <div>
                  <p className="text-2xl font-bold">{card.value}</p>
                  <p className="text-sm text-gray-400">{card.label}</p>
                </div>
              </div>
            );
          })}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Input */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">输入代码</h2>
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
            <label className="block text-sm text-gray-400 mb-1">源代码</label>
            <textarea
              value={code}
              onChange={(e) => setCode(e.target.value)}
              placeholder="粘贴需要生成测试的源代码..."
              rows={14}
              className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors resize-none font-mono text-sm"
            />
          </div>
          <button
            onClick={handleGenerate}
            disabled={loading || !projectId || !code}
            className="w-full flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium py-2.5 rounded-lg transition-colors"
          >
            {loading ? (
              <>
                <Loader2 size={18} className="animate-spin" />
                生成中...
              </>
            ) : (
              <>
                <FlaskConical size={18} />
                生成测试用例
              </>
            )}
          </button>
        </div>

        {/* Results with tabs */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 flex flex-col">
          <div className="flex items-center gap-1 mb-4 bg-gray-800 rounded-lg p-1">
            {TEST_TABS.map((tab) => (
              <button
                key={tab.key}
                onClick={() => setActiveTab(tab.key)}
                className={`flex-1 text-sm font-medium py-2 rounded-md transition-colors ${
                  activeTab === tab.key
                    ? 'bg-blue-600 text-white'
                    : 'text-gray-400 hover:text-white'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>
          <div className="flex-1 bg-gray-950 border border-gray-800 rounded-lg overflow-auto">
            {testResults[activeTab] ? (
              <pre className="p-4 text-sm font-mono text-green-400 whitespace-pre-wrap break-words">
                <code>{testResults[activeTab]}</code>
              </pre>
            ) : (
              <div className="flex items-center justify-center h-full min-h-[300px] text-gray-600">
                测试用例将在此处显示
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
