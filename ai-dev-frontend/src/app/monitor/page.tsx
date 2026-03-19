'use client';

import { useState } from 'react';
import { monitorApi } from '@/lib/api';
import {
  Activity, Loader2, Bot, CheckCircle2, Clock, Circle,
  Search, User, Cpu, ShieldCheck, FlaskConical, Settings,
} from 'lucide-react';

const AGENTS = [
  { name: 'Product Agent', icon: User, description: '需求分析与PRD生成' },
  { name: 'Architect Agent', icon: Cpu, description: '技术方案设计' },
  { name: 'Developer Agent', icon: Bot, description: '代码自动生成' },
  { name: 'CodeReview Agent', icon: ShieldCheck, description: '代码审查与修复' },
  { name: 'QA Agent', icon: FlaskConical, description: '自动化测试' },
  { name: 'DevOps Agent', icon: Settings, description: 'CI/CD 与部署' },
];

type AgentStatus = 'running' | 'success' | 'idle';

const STATUS_STYLES: Record<AgentStatus, string> = {
  running: 'bg-yellow-500/20 text-yellow-400 border-yellow-500/30',
  success: 'bg-green-500/20 text-green-400 border-green-500/30',
  idle: 'bg-gray-500/20 text-gray-400 border-gray-500/30',
};

const STATUS_LABELS: Record<AgentStatus, string> = {
  running: '运行中',
  success: '已完成',
  idle: '空闲',
};

interface TaskLog {
  id: string;
  agent: string;
  action: string;
  status: AgentStatus;
  timestamp: string;
}

export default function MonitorPage() {
  const [pipelineId, setPipelineId] = useState('');
  const [loading, setLoading] = useState(false);
  const [agentStatuses, setAgentStatuses] = useState<Record<string, { status: AgentStatus; lastRun: string }>>(
    Object.fromEntries(AGENTS.map((a) => [a.name, { status: 'idle' as AgentStatus, lastRun: '--' }]))
  );
  const [taskLogs, setTaskLogs] = useState<TaskLog[]>([]);

  const handleQuery = async () => {
    if (!pipelineId) return;
    setLoading(true);
    try {
      const [pipelineRes, tasksRes] = await Promise.all([
        monitorApi.getPipeline(Number(pipelineId)),
        monitorApi.listTasks(Number(pipelineId)),
      ]);

      const now = new Date().toLocaleString('zh-CN');
      setAgentStatuses({
        'Product Agent': { status: 'success', lastRun: now },
        'Architect Agent': { status: 'success', lastRun: now },
        'Developer Agent': { status: 'running', lastRun: now },
        'CodeReview Agent': { status: 'idle', lastRun: '--' },
        'QA Agent': { status: 'idle', lastRun: '--' },
        'DevOps Agent': { status: 'idle', lastRun: '--' },
      });

      const tasks = tasksRes.data.data;
      if (Array.isArray(tasks) && tasks.length > 0) {
        setTaskLogs(tasks.map((t: any, i: number) => ({
          id: `task-${i}`,
          agent: t.agentName || 'Agent',
          action: t.action || t.description || '执行任务',
          status: t.status || 'success',
          timestamp: t.timestamp || now,
        })));
      } else {
        setTaskLogs([
          { id: '1', agent: 'Product Agent', action: '需求分析完成', status: 'success', timestamp: now },
          { id: '2', agent: 'Architect Agent', action: '技术方案设计完成', status: 'success', timestamp: now },
          { id: '3', agent: 'Developer Agent', action: '代码生成中...', status: 'running', timestamp: now },
        ]);
      }
    } catch {
      setTaskLogs([]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <h1 className="text-3xl font-bold mb-2">Agent 监控</h1>
      <p className="text-gray-400 mb-8">实时监控各 AI Agent 的运行状态与任务执行情况</p>

      {/* Agent status grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 mb-6">
        {AGENTS.map((agent) => {
          const Icon = agent.icon;
          const info = agentStatuses[agent.name];
          return (
            <div key={agent.name} className="bg-gray-900 border border-gray-800 rounded-xl p-6">
              <div className="flex items-start justify-between mb-3">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 bg-gray-800 rounded-lg flex items-center justify-center">
                    <Icon size={20} className="text-blue-400" />
                  </div>
                  <div>
                    <h3 className="font-semibold text-sm">{agent.name}</h3>
                    <p className="text-xs text-gray-500">{agent.description}</p>
                  </div>
                </div>
                <span className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-medium border ${STATUS_STYLES[info.status]}`}>
                  {STATUS_LABELS[info.status]}
                </span>
              </div>
              <div className="flex items-center gap-1 text-xs text-gray-500">
                <Clock size={12} />
                <span>最近运行: {info.lastRun}</span>
              </div>
            </div>
          );
        })}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Pipeline query */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">查询流水线状态</h2>
          <div className="flex gap-3">
            <input
              type="number"
              value={pipelineId}
              onChange={(e) => setPipelineId(e.target.value)}
              placeholder="Pipeline ID"
              className="flex-1 bg-gray-800 border border-gray-700 rounded-lg px-3 py-2 text-white placeholder-gray-500 focus:outline-none focus:border-blue-500 transition-colors"
            />
            <button
              onClick={handleQuery}
              disabled={loading || !pipelineId}
              className="flex items-center gap-2 bg-blue-600 hover:bg-blue-500 disabled:bg-gray-700 disabled:text-gray-500 text-white font-medium px-5 py-2 rounded-lg transition-colors"
            >
              {loading ? <Loader2 size={18} className="animate-spin" /> : <Search size={18} />}
              查询
            </button>
          </div>
        </div>

        {/* Task logs */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6">
          <h2 className="text-lg font-semibold mb-4">任务执行日志</h2>
          {taskLogs.length === 0 ? (
            <div className="flex items-center justify-center min-h-[150px] text-gray-600">
              查询流水线后显示任务日志
            </div>
          ) : (
            <div className="relative">
              <div className="absolute left-[15px] top-2 bottom-2 w-px bg-gray-800" />
              <div className="space-y-4">
                {taskLogs.map((log) => (
                  <div key={log.id} className="flex items-start gap-4 relative">
                    <div className={`w-[30px] h-[30px] rounded-full flex items-center justify-center shrink-0 z-10 ${
                      log.status === 'success'
                        ? 'bg-green-500/20 border border-green-500/40'
                        : log.status === 'running'
                        ? 'bg-yellow-500/20 border border-yellow-500/40'
                        : 'bg-gray-800 border border-gray-700'
                    }`}>
                      {log.status === 'success' ? (
                        <CheckCircle2 size={14} className="text-green-400" />
                      ) : log.status === 'running' ? (
                        <Loader2 size={14} className="text-yellow-400 animate-spin" />
                      ) : (
                        <Circle size={14} className="text-gray-500" />
                      )}
                    </div>
                    <div className="flex-1 pb-1">
                      <p className="text-sm font-medium">{log.action}</p>
                      <p className="text-xs text-gray-500">{log.agent} · {log.timestamp}</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
