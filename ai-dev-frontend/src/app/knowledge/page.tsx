'use client';

import { useState, useEffect } from 'react';
import { knowledgeApi } from '@/lib/api';
import { BookOpen, Plus, Search, Loader2, FileText, Tag } from 'lucide-react';

const CATEGORIES = [
  '技术架构规范',
  '编码规范',
  'PRD模板',
  'API设计规范',
  '测试规范',
  'DevOps流程',
];

interface KnowledgeDoc {
  id: number;
  title: string;
  category: string;
  content?: string;
  createdAt?: string;
}

export default function KnowledgePage() {
  const [documents, setDocuments] = useState<KnowledgeDoc[]>([]);
  const [searchResults, setSearchResults] = useState<KnowledgeDoc[]>([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [searching, setSearching] = useState(false);
  const [adding, setAdding] = useState(false);
  const [form, setForm] = useState({ title: '', category: CATEGORIES[0], content: '' });

  const fetchDocuments = async () => {
    try {
      const res = await knowledgeApi.list();
      setDocuments(res.data.data || []);
    } catch {
      // silently fail
    }
  };

  useEffect(() => {
    fetchDocuments();
  }, []);

  const handleAdd = async () => {
    if (!form.title || !form.content) return;
    setAdding(true);
    try {
      await knowledgeApi.add(form);
      setForm({ title: '', category: CATEGORIES[0], content: '' });
      await fetchDocuments();
    } catch {
      // silently fail
    } finally {
      setAdding(false);
    }
  };

  const handleSearch = async () => {
    if (!searchQuery) return;
    setSearching(true);
    try {
      const res = await knowledgeApi.search(searchQuery);
      setSearchResults(res.data.data || []);
    } catch {
      setSearchResults([]);
    } finally {
      setSearching(false);
    }
  };

  const CATEGORY_COLORS: Record<string, string> = {
    '技术架构规范': 'bg-blue-500/20 text-blue-400 border-blue-500/30',
    '编码规范': 'bg-green-500/20 text-green-400 border-green-500/30',
    'PRD模板': 'bg-purple-500/20 text-purple-400 border-purple-500/30',
    'API设计规范': 'bg-yellow-500/20 text-yellow-400 border-yellow-500/30',
    '测试规范': 'bg-red-500/20 text-red-400 border-red-500/30',
    'DevOps流程': 'bg-cyan-500/20 text-cyan-400 border-cyan-500/30',
  };

  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <h1 className="text-3xl font-bold mb-2">知识库</h1>
      <p className="text-gray-400 mb-8">管理团队知识文档，为 AI Agent 提供上下文参考</p>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
        {/* Add document form */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">添加文档</h2>
          <div className="space-y-4">
            <div>
              <label className="block text-sm text-gray-400 mb-1">标题</label>
              <input
                type="text"
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                placeholder="文档标题"
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
              />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">分类</label>
              <select
                value={form.category}
                onChange={(e) => setForm({ ...form, category: e.target.value })}
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white focus:outline-none focus:border-blue-500 transition-colors"
              >
                {CATEGORIES.map((cat) => (
                  <option key={cat} value={cat}>{cat}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">内容</label>
              <textarea
                value={form.content}
                onChange={(e) => setForm({ ...form, content: e.target.value })}
                placeholder="文档内容（支持 Markdown）..."
                rows={8}
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors resize-none font-mono text-sm"
              />
            </div>
            <button
              onClick={handleAdd}
              disabled={adding || !form.title || !form.content}
              className="w-full flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium py-2.5 rounded-lg transition-colors"
            >
              {adding ? <Loader2 size={18} className="animate-spin" /> : <Plus size={18} />}
              添加文档
            </button>
          </div>
        </div>

        {/* Search */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">搜索</h2>
          <div className="flex gap-3 mb-4">
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && handleSearch()}
              placeholder="输入关键词搜索知识库..."
              className="flex-1 bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
            />
            <button
              onClick={handleSearch}
              disabled={searching || !searchQuery}
              className="flex items-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium px-5 py-2 rounded-lg transition-colors"
            >
              {searching ? <Loader2 size={18} className="animate-spin" /> : <Search size={18} />}
              搜索
            </button>
          </div>

          {searchResults.length > 0 ? (
            <div className="space-y-3">
              {searchResults.map((doc, i) => (
                <div key={doc.id || i} className="bg-gray-800/50 border border-gray-700/50 rounded-lg p-4">
                  <div className="flex items-start gap-3">
                    <FileText size={16} className="text-blue-400 mt-0.5 shrink-0" />
                    <div className="flex-1 min-w-0">
                      <h4 className="text-sm font-medium mb-1">{doc.title}</h4>
                      {doc.content && (
                        <p className="text-xs text-gray-500 line-clamp-2">{doc.content}</p>
                      )}
                    </div>
                    {doc.category && (
                      <span className={`text-xs px-2 py-0.5 rounded border shrink-0 ${CATEGORY_COLORS[doc.category] || 'bg-gray-500/20 text-gray-400 border-gray-500/30'}`}>
                        {doc.category}
                      </span>
                    )}
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="flex items-center justify-center min-h-[200px] text-gray-600">
              输入关键词搜索知识库文档
            </div>
          )}
        </div>
      </div>

      {/* Document list */}
      <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
        <h2 className="text-lg font-semibold mb-4">已索引文档</h2>
        {documents.length === 0 ? (
          <div className="flex items-center justify-center min-h-[150px] text-gray-600">
            <div className="text-center">
              <BookOpen size={32} className="mx-auto mb-2 opacity-50" />
              <p>暂无文档，添加文档后将在此处显示</p>
            </div>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {documents.map((doc) => (
              <div key={doc.id} className="bg-gray-800/50 border border-gray-700/50 rounded-lg p-4">
                <div className="flex items-start gap-3 mb-2">
                  <FileText size={16} className="text-blue-400 mt-0.5 shrink-0" />
                  <h4 className="text-sm font-medium flex-1">{doc.title}</h4>
                </div>
                <div className="flex items-center justify-between">
                  <span className={`text-xs px-2 py-0.5 rounded border ${CATEGORY_COLORS[doc.category] || 'bg-gray-500/20 text-gray-400 border-gray-500/30'}`}>
                    {doc.category}
                  </span>
                  {doc.createdAt && (
                    <span className="text-xs text-gray-600">{doc.createdAt}</span>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
