'use client';

import { useState } from 'react';
import Link from 'next/link';
import { prdApi } from '@/lib/api';
import {
  BookOpen, Loader2, Sparkles, Users, List,
  Layout, Server, Database, ChevronRight,
} from 'lucide-react';

const sectionConfig = [
  { key: '产品背景', icon: BookOpen },
  { key: '用户故事', icon: Users },
  { key: '功能列表', icon: List },
  { key: '页面原型', icon: Layout },
  { key: 'API设计', icon: Server },
  { key: '数据结构', icon: Database },
];

function parseSections(content: string) {
  const sections: { title: string; body: string }[] = [];
  const lines = content.split('\n');
  let current: { title: string; body: string } | null = null;

  for (const line of lines) {
    const headerMatch = line.match(/^#{1,3}\s+(.+)/);
    if (headerMatch) {
      if (current) sections.push(current);
      current = { title: headerMatch[1].trim(), body: '' };
    } else if (current) {
      current.body += line + '\n';
    } else {
      if (!sections.length) {
        current = { title: '概述', body: line + '\n' };
      }
    }
  }
  if (current) sections.push(current);
  return sections;
}

export default function PrdPage() {
  const [requirementId, setRequirementId] = useState('');
  const [loading, setLoading] = useState(false);
  const [prdContent, setPrdContent] = useState('');
  const [error, setError] = useState('');

  const handleGenerate = async () => {
    const id = Number(requirementId);
    if (!id || id <= 0) {
      setError('请输入有效的需求 ID');
      return;
    }
    setError('');
    setPrdContent('');
    setLoading(true);
    try {
      const res = await prdApi.generate(id);
      const content = res.data.data || res.data.message || '';
      setPrdContent(typeof content === 'string' ? content : JSON.stringify(content, null, 2));
    } catch {
      setError('PRD 生成失败，请确认需求 ID 是否正确');
    } finally {
      setLoading(false);
    }
  };

  const sections = prdContent ? parseSections(prdContent) : [];
  const knownSections = sectionConfig.map((cfg) => {
    const found = sections.find((s) => s.title.includes(cfg.key));
    return { ...cfg, body: found?.body?.trim() || '', title: found?.title || cfg.key };
  });
  const hasStructured = knownSections.some((s) => s.body);

  return (
    <div className="min-h-screen bg-gray-950">
      <h1 className="text-2xl font-bold text-white mb-1">PRD 生成</h1>
      <p className="text-gray-400 mb-8">基于需求自动生成产品需求文档</p>

      {/* Input */}
      <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-10">
        <label className="block text-sm font-medium text-gray-300 mb-2">需求 ID</label>
        <div className="flex items-center gap-4">
          <input
            type="number"
            min={1}
            value={requirementId}
            onChange={(e) => setRequirementId(e.target.value)}
            placeholder="输入需求 ID"
            className="w-48 rounded-lg border border-gray-700 bg-gray-800 px-4 py-2.5 text-white text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
          />
          <button
            onClick={handleGenerate}
            disabled={loading}
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-6 py-2.5 text-sm font-medium text-white transition-colors hover:bg-blue-500 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {loading ? <Loader2 size={16} className="animate-spin" /> : <Sparkles size={16} />}
            生成 PRD
          </button>
        </div>
        {error && <p className="mt-3 text-sm text-red-400">{error}</p>}
      </div>

      {/* Loading */}
      {loading && (
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-12 mb-10 flex flex-col items-center justify-center">
          <Loader2 size={36} className="animate-spin text-blue-400 mb-4" />
          <p className="text-gray-400 text-sm">AI 正在生成 PRD，请稍候...</p>
          <p className="text-gray-600 text-xs mt-1">通常需要 30-60 秒</p>
        </div>
      )}

      {/* PRD Content */}
      {prdContent && !loading && (
        <>
          {hasStructured ? (
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-10">
              {knownSections.map(({ key, icon: Icon, body, title }) => (
                <div
                  key={key}
                  className="bg-gray-900 border border-gray-800 rounded-xl p-6"
                >
                  <div className="flex items-center gap-2 mb-4">
                    <div className="h-8 w-8 rounded-lg bg-blue-500/10 flex items-center justify-center">
                      <Icon size={16} className="text-blue-400" />
                    </div>
                    <h3 className="text-base font-semibold text-white">{title}</h3>
                  </div>
                  <pre className="whitespace-pre-wrap text-sm text-gray-300 leading-relaxed font-sans">
                    {body || '（暂无内容）'}
                  </pre>
                </div>
              ))}
            </div>
          ) : (
            <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-10">
              <h2 className="text-lg font-semibold text-white mb-4">PRD 内容</h2>
              <pre className="whitespace-pre-wrap text-sm text-gray-300 leading-relaxed font-sans">
                {prdContent}
              </pre>
            </div>
          )}

          {/* Next Step */}
          <div className="flex justify-end">
            <Link
              href="/tech-design"
              className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-6 py-2.5 text-sm font-medium text-white transition-colors hover:bg-blue-500"
            >
              生成技术方案
              <ChevronRight size={16} />
            </Link>
          </div>
        </>
      )}
    </div>
  );
}
