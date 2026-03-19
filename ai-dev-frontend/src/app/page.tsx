'use client';

import Link from 'next/link';
import {
  FolderKanban, FileText, Workflow, Bot,
  ChevronRight, Zap, BookOpen, Cpu, Code2,
  SearchCheck, TestTube, Rocket,
} from 'lucide-react';

const stats = [
  { label: '项目数', value: 12, icon: FolderKanban, color: 'from-blue-500 to-blue-600' },
  { label: '需求数', value: 48, icon: FileText, color: 'from-emerald-500 to-emerald-600' },
  { label: '流水线数', value: 36, icon: Workflow, color: 'from-purple-500 to-purple-600' },
  { label: 'Agent 任务数', value: 156, icon: Bot, color: 'from-amber-500 to-amber-600' },
];

const pipelineSteps = [
  { label: '需求', icon: FileText, href: '/requirements' },
  { label: 'PRD', icon: BookOpen, href: '/prd' },
  { label: '技术方案', icon: Cpu, href: '/tech-design' },
  { label: '代码生成', icon: Code2, href: '/code-generation' },
  { label: 'CR', icon: SearchCheck, href: '/code-review' },
  { label: '测试', icon: TestTube, href: '/tests' },
  { label: '部署', icon: Rocket, href: '/cicd' },
];

export default function DashboardPage() {
  return (
    <div className="min-h-screen bg-gray-950">
      <h1 className="text-2xl font-bold text-white mb-1">Dashboard</h1>
      <p className="text-gray-400 mb-8">AI 自动化研发平台总览</p>

      {/* Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-10">
        {stats.map(({ label, value, icon: Icon, color }) => (
          <div
            key={label}
            className="bg-gray-900 border border-gray-800 rounded-xl p-6 flex items-center gap-4"
          >
            <div className={`h-12 w-12 rounded-lg bg-gradient-to-br ${color} flex items-center justify-center shrink-0`}>
              <Icon size={22} className="text-white" />
            </div>
            <div>
              <p className="text-gray-400 text-sm">{label}</p>
              <p className="text-2xl font-bold text-white">{value}</p>
            </div>
          </div>
        ))}
      </div>

      {/* Pipeline Flow */}
      <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-10">
        <h2 className="text-lg font-semibold text-white mb-6">研发流水线全流程</h2>
        <div className="flex items-center gap-2 overflow-x-auto pb-2">
          {pipelineSteps.map((step, idx) => {
            const Icon = step.icon;
            return (
              <div key={step.label} className="flex items-center gap-2 shrink-0">
                <Link
                  href={step.href}
                  className="group flex flex-col items-center gap-2 rounded-xl border border-gray-800 bg-gray-800/50 px-6 py-5 transition-all hover:border-blue-500/50 hover:bg-gray-800"
                >
                  <div className="h-10 w-10 rounded-lg bg-blue-500/10 flex items-center justify-center group-hover:bg-blue-500/20 transition-colors">
                    <Icon size={20} className="text-blue-400" />
                  </div>
                  <span className="text-sm font-medium text-gray-300 group-hover:text-white transition-colors">
                    {step.label}
                  </span>
                </Link>
                {idx < pipelineSteps.length - 1 && (
                  <ChevronRight size={18} className="text-gray-600" />
                )}
              </div>
            );
          })}
        </div>
      </div>

      {/* Quick Start */}
      <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
        <div className="flex items-center gap-3 mb-3">
          <div className="h-10 w-10 rounded-lg bg-gradient-to-br from-blue-500 to-purple-600 flex items-center justify-center">
            <Zap size={20} className="text-white" />
          </div>
          <div>
            <h2 className="text-lg font-semibold text-white">快速启动</h2>
            <p className="text-sm text-gray-400">从需求出发，一键驱动 AI 研发全流程</p>
          </div>
        </div>
        <Link
          href="/requirements"
          className="mt-4 inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-medium text-white transition-colors hover:bg-blue-500"
        >
          开始创建需求
          <ChevronRight size={16} />
        </Link>
      </div>
    </div>
  );
}
