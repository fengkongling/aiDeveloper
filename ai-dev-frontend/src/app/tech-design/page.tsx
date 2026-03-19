'use client';

import { useState } from 'react';
import Link from 'next/link';
import { techDesignApi } from '@/lib/api';
import {
  Cpu, Loader2, Sparkles, Network, Database,
  Server, Wrench, ChevronRight,
} from 'lucide-react';

const sectionConfig = [
  { key: '系统架构', icon: Network, color: 'from-blue-500 to-blue-600' },
  { key: '数据库设计', icon: Database, color: 'from-emerald-500 to-emerald-600' },
  { key: 'API接口', icon: Server, color: 'from-purple-500 to-purple-600' },
  { key: '技术选型', icon: Wrench, color: 'from-amber-500 to-amber-600' },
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

export default function TechDesignPage() {
  const [prdId, setPrdId] = useState('');
  const [loading, setLoading] = useState(false);
  const [content, setContent] = useState('');
  const [error, setError] = useState('');

  const handleGenerate = async () => {
    const id = Number(prdId);
    if (!id || id <= 0) {
      setError('请输入有效的 PRD ID');
      return;
    }
    setError('');
    setContent('');
    setLoading(true);
    try {
      const res = await techDesignApi.generate(id);
      const data = res.data.data || res.data.message || '';
      setContent(typeof data === 'string' ? data : JSON.stringify(data, null, 2));
    } catch {
      setError('技术方案生成失败，请确认 PRD ID 是否正确');
    } finally {
      setLoading(false);
    }
  };

  const allSections = content ? parseSections(content) : [];
  const structuredSections = sectionConfig.map((cfg) => {
    const found = allSections.find((s) => s.title.includes(cfg.key));
    return { ...cfg, body: found?.body?.trim() || '', title: found?.title || cfg.key };
  });
  const hasStructured = structuredSections.some((s) => s.body);

  return (
    <div className="min-h-screen bg-gray-950">
      <h1 className="text-2xl font-bold text-white mb-1">技术架构设计</h1>
      <p className="text-gray-400 mb-8">基于 PRD 自动生成系统技术架构方案</p>

      {/* Input */}
      <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-10">
        <label className="block text-sm font-medium text-gray-300 mb-2">PRD ID</label>
        <div className="flex items-center gap-4">
          <input
            type="number"
            min={1}
            value={prdId}
            onChange={(e) => setPrdId(e.target.value)}
            placeholder="输入 PRD ID"
            className="w-48 rounded-lg border border-gray-700 bg-gray-800 px-4 py-2.5 text-white text-sm focus:border-blue-500 focus:outline-none focus:ring-1 focus:ring-blue-500"
          />
          <button
            onClick={handleGenerate}
            disabled={loading}
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-6 py-2.5 text-sm font-medium text-white transition-colors hover:bg-blue-500 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {loading ? <Loader2 size={16} className="animate-spin" /> : <Sparkles size={16} />}
            生成技术方案
          </button>
        </div>
        {error && <p className="mt-3 text-sm text-red-400">{error}</p>}
      </div>

      {/* Loading */}
      {loading && (
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-12 mb-10 flex flex-col items-center justify-center">
          <Loader2 size={36} className="animate-spin text-blue-400 mb-4" />
          <p className="text-gray-400 text-sm">AI 正在设计技术架构，请稍候...</p>
          <p className="text-gray-600 text-xs mt-1">通常需要 30-90 秒</p>
        </div>
      )}

      {/* Design Content */}
      {content && !loading && (
        <>
          {hasStructured ? (
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-10">
              {structuredSections.map(({ key, icon: Icon, color, body, title }) => (
                <div
                  key={key}
                  className="bg-gray-900 border border-gray-800 rounded-xl p-6"
                >
                  <div className="flex items-center gap-3 mb-4">
                    <div className={`h-9 w-9 rounded-lg bg-gradient-to-br ${color} flex items-center justify-center`}>
                      <Icon size={18} className="text-white" />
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
              <div className="flex items-center gap-2 mb-4">
                <Cpu size={20} className="text-blue-400" />
                <h2 className="text-lg font-semibold text-white">技术方案</h2>
              </div>
              <pre className="whitespace-pre-wrap text-sm text-gray-300 leading-relaxed font-sans">
                {content}
              </pre>
            </div>
          )}

          {/* Next Step */}
          <div className="flex justify-end">
            <Link
              href="/code-generation"
              className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-6 py-2.5 text-sm font-medium text-white transition-colors hover:bg-blue-500"
            >
              开始代码生成
              <ChevronRight size={16} />
            </Link>
          </div>
        </>
      )}
    </div>
  );
}
