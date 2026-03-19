'use client';

import { useState, useEffect, useCallback } from 'react';
import { requirementApi } from '@/lib/api';
import { FileText, Plus, Loader2, CheckCircle2, XCircle, Clock } from 'lucide-react';

interface Requirement {
  id: number;
  businessBackground: string;
  userType: string;
  functionDescription: string;
  priority: string;
  status: string;
  createdAt: string;
}

const priorityColors: Record<string, string> = {
  P0: 'bg-red-500/10 text-red-400 border-red-500/20',
  P1: 'bg-orange-500/10 text-orange-400 border-orange-500/20',
  P2: 'bg-yellow-500/10 text-yellow-400 border-yellow-500/20',
  P3: 'bg-green-500/10 text-green-400 border-green-500/20',
};

export default function RequirementsPage() {
  const [projectId, setProjectId] = useState(1);
  const [businessBackground, setBusinessBackground] = useState('');
  const [userType, setUserType] = useState('');
  const [functionDescription, setFunctionDescription] = useState('');
  const [priority, setPriority] = useState('P1');
  const [loading, setLoading] = useState(false);
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const [requirements, setRequirements] = useState<Requirement[]>([]);
  const [listLoading, setListLoading] = useState(false);

  const fetchRequirements = useCallback(async () => {
    setListLoading(true);
    try {
      const res = await requirementApi.listByProject(projectId);
      setRequirements(res.data.data || []);
    } catch {
      setRequirements([]);
    } finally {
      setListLoading(false);
    }
  }, [projectId]);

  useEffect(() => {
    fetchRequirements();
  }, [fetchRequirements]);

  useEffect(() => {
    if (!toast) return;
    const timer = setTimeout(() => setToast(null), 3000);
    return () => clearTimeout(timer);
  }, [toast]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!businessBackground.trim() || !functionDescription.trim()) {
      setToast({ type: 'error', message: '请填写业务背景和功能描述' });
      return;
    }
    setLoading(true);
    try {
      await requirementApi.create({
        projectId,
        businessBackground,
        userType,
        functionDescription,
        priority,
      });
      setToast({ type: 'success', message: '需求创建成功' });
      setBusinessBackground('');
      setUserType('');
      setFunctionDescription('');
      fetchRequirements();
    } catch {
      setToast({ type: 'error', message: '创建失败，请检查后端服务' });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-950">
      <h1 className="text-2xl font-bold text-white mb-1">需求输入</h1>
      <p className="text-gray-400 mb-8">描述你的业务需求，AI 将自动生成 PRD 和技术方案</p>

      {/* Toast */}
      {toast && (
        <div
          className={`fixed top-6 right-6 z-50 flex items-center gap-2 rounded-lg border px-4 py-3 text-sm font-medium shadow-lg transition-all ${
            toast.type === 'success'
              ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-400'
              : 'border-red-500/30 bg-red-500/10 text-red-400'
          }`}
        >
          {toast.type === 'success' ? <CheckCircle2 size={16} /> : <XCircle size={16} />}
          {toast.message}
        </div>
      )}

      {/* Form */}
      <form onSubmit={handleSubmit} className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-10">
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
          <div>
            <label className="block text-sm font-medium text-gray-300 mb-2">项目 ID</label>
            <input
              type="number"
              min={1}
              value={projectId}
              onChange={(e) => setProjectId(Number(e.target.value))}
              className="w-full rounded-lg border border-gray-700 bg-gray-800 px-4 py-2.5 text-white text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-300 mb-2">优先级</label>
            <select
              value={priority}
              onChange={(e) => setPriority(e.target.value)}
              className="w-full rounded-lg border border-gray-700 bg-gray-800 px-4 py-2.5 text-white text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
            >
              <option value="P0">P0 - 紧急</option>
              <option value="P1">P1 - 高</option>
              <option value="P2">P2 - 中</option>
              <option value="P3">P3 - 低</option>
            </select>
          </div>
        </div>

        <div className="space-y-6 mb-6">
          <div>
            <label className="block text-sm font-medium text-gray-300 mb-2">业务背景</label>
            <textarea
              rows={3}
              value={businessBackground}
              onChange={(e) => setBusinessBackground(e.target.value)}
              placeholder="描述项目的业务背景和目标..."
              className="w-full rounded-lg border border-gray-700 bg-gray-800 px-4 py-3 text-white text-sm placeholder-gray-500 focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500 resize-none"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-300 mb-2">用户类型</label>
            <textarea
              rows={2}
              value={userType}
              onChange={(e) => setUserType(e.target.value)}
              placeholder="目标用户群体，例如：后台管理员、C端消费者..."
              className="w-full rounded-lg border border-gray-700 bg-gray-800 px-4 py-3 text-white text-sm placeholder-gray-500 focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500 resize-none"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-300 mb-2">功能描述</label>
            <textarea
              rows={5}
              value={functionDescription}
              onChange={(e) => setFunctionDescription(e.target.value)}
              placeholder="详细描述需要实现的功能点..."
              className="w-full rounded-lg border border-gray-700 bg-gray-800 px-4 py-3 text-white text-sm placeholder-gray-500 focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500 resize-none"
            />
          </div>
        </div>

        <button
          type="submit"
          disabled={loading}
          className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-6 py-2.5 text-sm font-medium text-white transition-colors hover:bg-blue-500 disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {loading ? <Loader2 size={16} className="animate-spin" /> : <Plus size={16} />}
          创建需求
        </button>
      </form>

      {/* Requirements List */}
      <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-lg font-semibold text-white">需求列表</h2>
          <span className="text-sm text-gray-400">项目 #{projectId}</span>
        </div>

        {listLoading ? (
          <div className="flex items-center justify-center py-12">
            <Loader2 size={24} className="animate-spin text-blue-400" />
          </div>
        ) : requirements.length === 0 ? (
          <div className="flex flex-col items-center justify-center py-12 text-gray-500">
            <FileText size={40} className="mb-3 opacity-50" />
            <p className="text-sm">暂无需求，请创建第一个需求</p>
          </div>
        ) : (
          <div className="space-y-4">
            {requirements.map((req) => (
              <div
                key={req.id}
                className="rounded-lg border border-gray-800 bg-gray-800/50 p-4 transition-colors hover:border-gray-700"
              >
                <div className="flex items-center justify-between mb-2">
                  <div className="flex items-center gap-3">
                    <span className="text-sm font-medium text-white">#{req.id}</span>
                    <span className={`inline-flex rounded-md border px-2 py-0.5 text-xs font-medium ${priorityColors[req.priority] || 'bg-gray-500/10 text-gray-400 border-gray-500/20'}`}>
                      {req.priority}
                    </span>
                  </div>
                  <div className="flex items-center gap-1 text-xs text-gray-500">
                    <Clock size={12} />
                    {req.createdAt ? new Date(req.createdAt).toLocaleDateString('zh-CN') : '-'}
                  </div>
                </div>
                <p className="text-sm text-gray-300 line-clamp-2">{req.functionDescription}</p>
                {req.businessBackground && (
                  <p className="text-xs text-gray-500 mt-1 line-clamp-1">{req.businessBackground}</p>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
