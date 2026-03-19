'use client';

import { useState, useEffect } from 'react';
import { projectApi } from '@/lib/api';
import { FolderGit2, Plus, Loader2, Database, ExternalLink } from 'lucide-react';

interface Project {
  id: number;
  name: string;
  description?: string;
  gitRepoUrl?: string;
  techStack?: string;
  status?: string;
}

export default function ProjectsPage() {
  const [projects, setProjects] = useState<Project[]>([]);
  const [loading, setLoading] = useState(false);
  const [creating, setCreating] = useState(false);
  const [indexingId, setIndexingId] = useState<number | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ name: '', description: '', gitRepoUrl: '', techStack: '' });

  const fetchProjects = async () => {
    try {
      const res = await projectApi.list();
      setProjects(res.data.data || []);
    } catch {
      // silently fail
    }
  };

  useEffect(() => {
    fetchProjects();
  }, []);

  const handleCreate = async () => {
    if (!form.name) return;
    setCreating(true);
    try {
      await projectApi.create(form);
      setForm({ name: '', description: '', gitRepoUrl: '', techStack: '' });
      setShowForm(false);
      await fetchProjects();
    } catch {
      // silently fail
    } finally {
      setCreating(false);
    }
  };

  const handleIndex = async (project: Project) => {
    if (!project.gitRepoUrl) return;
    setIndexingId(project.id);
    try {
      await projectApi.indexRepo(project.id, project.gitRepoUrl);
    } catch {
      // silently fail
    } finally {
      setIndexingId(null);
    }
  };

  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold mb-2">项目管理</h1>
          <p className="text-gray-400">管理项目配置、仓库索引与技术栈</p>
        </div>
        <button
          onClick={() => setShowForm(!showForm)}
          className="flex items-center gap-2 bg-blue-600 hover:bg-blue-500 text-white font-medium px-4 py-2.5 rounded-lg transition-colors"
        >
          <Plus size={18} />
          创建项目
        </button>
      </div>

      {/* Create form */}
      {showForm && (
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-6">
          <h2 className="text-lg font-semibold mb-4">新建项目</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
            <div>
              <label className="block text-sm text-gray-400 mb-1">项目名称 *</label>
              <input
                type="text"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="输入项目名称"
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
              />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">技术栈</label>
              <input
                type="text"
                value={form.techStack}
                onChange={(e) => setForm({ ...form, techStack: e.target.value })}
                placeholder="如: Java, Spring Boot, React"
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
              />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">Git 仓库地址</label>
              <input
                type="text"
                value={form.gitRepoUrl}
                onChange={(e) => setForm({ ...form, gitRepoUrl: e.target.value })}
                placeholder="https://github.com/org/repo.git"
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
              />
            </div>
            <div>
              <label className="block text-sm text-gray-400 mb-1">项目描述</label>
              <input
                type="text"
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
                placeholder="简要描述项目功能"
                className="w-full bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
              />
            </div>
          </div>
          <div className="flex gap-3">
            <button
              onClick={handleCreate}
              disabled={creating || !form.name}
              className="flex items-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium px-5 py-2 rounded-lg transition-colors"
            >
              {creating ? <Loader2 size={16} className="animate-spin" /> : <Plus size={16} />}
              创建
            </button>
            <button
              onClick={() => setShowForm(false)}
              className="px-5 py-2 text-gray-400 hover:text-white transition-colors"
            >
              取消
            </button>
          </div>
        </div>
      )}

      {/* Project cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {projects.length === 0 && (
          <div className="col-span-full bg-gray-900 border border-gray-800 rounded-xl p-12 text-center text-gray-600">
            <FolderGit2 size={40} className="mx-auto mb-3 opacity-50" />
            <p>暂无项目，点击「创建项目」开始</p>
          </div>
        )}
        {projects.map((project) => (
          <div key={project.id} className="bg-gray-900 border border-gray-800 rounded-xl p-6 flex flex-col">
            <div className="flex items-start justify-between mb-3">
              <h3 className="text-lg font-semibold">{project.name}</h3>
              <span className="text-xs px-2 py-0.5 rounded bg-green-500/20 text-green-400 border border-green-500/30">
                {project.status || 'active'}
              </span>
            </div>
            {project.description && (
              <p className="text-sm text-gray-400 mb-3 line-clamp-2">{project.description}</p>
            )}
            {project.techStack && (
              <div className="flex flex-wrap gap-1.5 mb-4">
                {project.techStack.split(',').map((tech) => (
                  <span key={tech} className="text-xs px-2 py-0.5 rounded bg-gray-800 text-gray-300 border border-gray-700">
                    {tech.trim()}
                  </span>
                ))}
              </div>
            )}
            {project.gitRepoUrl && (
              <p className="text-xs text-gray-500 mb-4 truncate flex items-center gap-1">
                <ExternalLink size={12} />
                {project.gitRepoUrl}
              </p>
            )}
            <div className="mt-auto">
              <button
                onClick={() => handleIndex(project)}
                disabled={indexingId === project.id || !project.gitRepoUrl}
                className="flex items-center gap-2 text-sm bg-gray-800 hover:bg-gray-700 disabled:opacity-50 text-gray-300 px-3 py-1.5 rounded-lg transition-colors"
              >
                {indexingId === project.id ? (
                  <Loader2 size={14} className="animate-spin" />
                ) : (
                  <Database size={14} />
                )}
                索引仓库
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
