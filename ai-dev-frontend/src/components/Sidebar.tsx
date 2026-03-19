'use client';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import {
  LayoutDashboard, FileText, BookOpen, Cpu, Code2, SearchCheck,
  TestTube, Rocket, Activity, Database, FolderKanban, Workflow
} from 'lucide-react';

const nav = [
  { href: '/', label: 'Dashboard', icon: LayoutDashboard },
  { href: '/projects', label: '项目管理', icon: FolderKanban },
  { href: '/requirements', label: '需求输入', icon: FileText },
  { href: '/prd', label: 'PRD 生成', icon: BookOpen },
  { href: '/tech-design', label: '技术架构', icon: Cpu },
  { href: '/code-generation', label: '自动开发', icon: Code2 },
  { href: '/code-review', label: 'Code Review', icon: SearchCheck },
  { href: '/tests', label: '自动测试', icon: TestTube },
  { href: '/cicd', label: 'CI / CD', icon: Rocket },
  { href: '/monitor', label: 'Agent 监控', icon: Activity },
  { href: '/pipeline', label: '流水线', icon: Workflow },
  { href: '/knowledge', label: '知识库', icon: Database },
];

export default function Sidebar() {
  const pathname = usePathname();
  return (
    <aside className="fixed left-0 top-0 z-40 h-screen w-60 border-r border-gray-800 bg-gray-950 flex flex-col">
      <div className="flex h-16 items-center gap-2 border-b border-gray-800 px-5">
        <div className="h-8 w-8 rounded-lg bg-gradient-to-br from-blue-500 to-purple-600 flex items-center justify-center text-white font-bold text-sm">AI</div>
        <span className="text-lg font-semibold text-white tracking-tight">DevPlatform</span>
      </div>
      <nav className="flex-1 overflow-y-auto py-4 px-3 space-y-1">
        {nav.map(({ href, label, icon: Icon }) => {
          const active = pathname === href;
          return (
            <Link
              key={href}
              href={href}
              className={`flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition-colors
                ${active
                  ? 'bg-blue-600/20 text-blue-400'
                  : 'text-gray-400 hover:bg-gray-800 hover:text-white'}`}
            >
              <Icon size={18} />
              {label}
            </Link>
          );
        })}
      </nav>
      <div className="border-t border-gray-800 p-4 text-xs text-gray-600">AI Software Factory v1.0</div>
    </aside>
  );
}
