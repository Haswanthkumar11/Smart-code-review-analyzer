import React, { useState, useEffect } from 'react';
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  AreaChart, Area, BarChart, Bar, Legend, PieChart, Pie, Cell
} from 'recharts';
import toast from 'react-hot-toast';
import { analyticsAPI } from '../services/api';

const COLORS = ['#4f46e5', '#10b981', '#f59e0b', '#ef4444', '#3b82f6', '#8b5cf6'];

export default function Analytics() {
  const [summary, setSummary] = useState(null);
  const [trend, setTrend] = useState([]);
  const [productivity, setProductivity] = useState(null);
  const [weeks, setWeeks] = useState(8);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchAnalytics = async () => {
      setLoading(true);
      try {
        const [sumRes, trendRes, prodRes] = await Promise.all([
          analyticsAPI.getDashboard(),
          analyticsAPI.getTrend(weeks),
          analyticsAPI.getProductivity(),
        ]);
        setSummary(sumRes.data.data);
        setTrend(trendRes.data.data || []);
        setProductivity(prodRes.data.data);
      } catch {
        toast.error('Failed to load analytics');
      } finally {
        setLoading(false);
      }
    };
    fetchAnalytics();
  }, [weeks]);

  const pieData = summary ? [
    { name: 'Bugs', value: summary.totalBugs || 0 },
    { name: 'Vulnerabilities', value: summary.totalVulnerabilities || 0 },
  ].filter(d => d.value > 0) : [];

  if (loading) return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh' }}>
      <span className="spinner" style={{ width: 32, height: 32, borderWidth: 3, color: 'var(--primary)' }} />
    </div>
  );

  return (
    <div>
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h1 className="page-title">Analytics</h1>
          <p className="page-subtitle">Code quality trends and team productivity</p>
        </div>
        <select className="form-input" style={{ width: 'auto' }}
          value={weeks} onChange={e => setWeeks(Number(e.target.value))}>
          <option value={4}>Last 4 weeks</option>
          <option value={8}>Last 8 weeks</option>
          <option value={12}>Last 12 weeks</option>
        </select>
      </div>

      {/* Summary Metrics */}
      {summary && (
        <div className="stat-grid" style={{ marginBottom: '1.5rem' }}>
          {[
            { label: 'Repositories', value: summary.totalRepos, icon: '📦', cls: 'purple' },
            { label: 'Total Scans', value: summary.totalScans, icon: '🔍', cls: 'blue' },
            { label: 'Avg Coverage', value: summary.avgCoverage != null ? `${summary.avgCoverage.toFixed(1)}%` : '—', icon: '🛡️', cls: 'green' },
            { label: 'Total Bugs', value: summary.totalBugs, icon: '🐛', cls: 'red' },
            { label: 'Vulnerabilities', value: summary.totalVulnerabilities, icon: '⚠️', cls: 'orange' },
            { label: 'Avg Risk Score', value: summary.avgRiskScore != null ? summary.avgRiskScore.toFixed(1) : '—', icon: '📊', cls: 'purple' },
          ].map(s => (
            <div key={s.label} className="stat-card">
              <div className={`stat-icon ${s.cls}`}>{s.icon}</div>
              <div>
                <div className="stat-label">{s.label}</div>
                <div className="stat-value">{s.value ?? '—'}</div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Charts Row 1 */}
      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '1rem', marginBottom: '1rem' }}>
        {/* Coverage Trend */}
        <div className="card">
          <div className="card-header"><h3 className="card-title">Average Coverage Trend</h3></div>
          {trend.length === 0 ? (
            <div className="empty-state"><p>No trend data yet</p></div>
          ) : (
            <ResponsiveContainer width="100%" height={240}>
              <AreaChart data={trend}>
                <defs>
                  <linearGradient id="covGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#4f46e5" stopOpacity={0.15} />
                    <stop offset="95%" stopColor="#4f46e5" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="week" tick={{ fontSize: 11 }} tickFormatter={v => v.split(' ')[0]} />
                <YAxis tick={{ fontSize: 11 }} domain={[0, 100]} />
                <Tooltip formatter={(v) => `${Number(v).toFixed(1)}%`} />
                <Area type="monotone" dataKey="avgCoverage" stroke="#4f46e5" fill="url(#covGrad)"
                  strokeWidth={2} name="Coverage %" />
              </AreaChart>
            </ResponsiveContainer>
          )}
        </div>

        {/* Issue Distribution Pie */}
        <div className="card">
          <div className="card-header"><h3 className="card-title">Issue Distribution</h3></div>
          {pieData.length === 0 ? (
            <div className="empty-state" style={{ padding: '2rem' }}>
              <p style={{ fontSize: '0.85rem' }}>No issues found 🎉</p>
            </div>
          ) : (
            <ResponsiveContainer width="100%" height={240}>
              <PieChart>
                <Pie data={pieData} cx="50%" cy="50%" innerRadius={55} outerRadius={85}
                  dataKey="value" label={({ name, value }) => `${name}: ${value}`} labelLine={false}>
                  {pieData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      {/* Charts Row 2 */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', marginBottom: '1rem' }}>
        {/* Bugs & Vulns over time */}
        <div className="card">
          <div className="card-header"><h3 className="card-title">Bugs & Vulnerabilities Trend</h3></div>
          {trend.length === 0 ? (
            <div className="empty-state"><p>No data yet</p></div>
          ) : (
            <ResponsiveContainer width="100%" height={220}>
              <BarChart data={trend}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="week" tick={{ fontSize: 11 }} tickFormatter={v => v.split(' ')[0]} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Legend />
                <Bar dataKey="totalBugs" fill="#ef4444" name="Bugs" radius={[4, 4, 0, 0]} />
                <Bar dataKey="totalVulnerabilities" fill="#f97316" name="Vulnerabilities" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          )}
        </div>

        {/* Risk Score Trend */}
        <div className="card">
          <div className="card-header"><h3 className="card-title">Average Risk Score Trend</h3></div>
          {trend.length === 0 ? (
            <div className="empty-state"><p>No data yet</p></div>
          ) : (
            <ResponsiveContainer width="100%" height={220}>
              <LineChart data={trend}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="week" tick={{ fontSize: 11 }} tickFormatter={v => v.split(' ')[0]} />
                <YAxis tick={{ fontSize: 11 }} domain={[0, 100]} />
                <Tooltip />
                <Line type="monotone" dataKey="avgRiskScore" stroke="#ef4444" strokeWidth={2}
                  dot={{ r: 3 }} name="Avg Risk Score" />
              </LineChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      {/* Scans per week */}
      <div className="card" style={{ marginBottom: '1rem' }}>
        <div className="card-header"><h3 className="card-title">Scan Activity</h3></div>
        {trend.length === 0 ? (
          <div className="empty-state"><p>No scan activity yet</p></div>
        ) : (
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={trend}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
              <XAxis dataKey="week" tick={{ fontSize: 11 }} tickFormatter={v => v.split(' ')[0]} />
              <YAxis tick={{ fontSize: 11 }} />
              <Tooltip />
              <Bar dataKey="totalScans" fill="#4f46e5" name="Scans" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        )}
      </div>

      {/* Productivity Panel */}
      {productivity && (
        <div className="card">
          <div className="card-header"><h3 className="card-title">Team Productivity — {productivity.period}</h3></div>
          <div style={{ display: 'flex', gap: '2rem', flexWrap: 'wrap' }}>
            <div>
              <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--primary)' }}>
                {productivity.scansLast30Days}
              </div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Scans in last 30 days</div>
            </div>
            <div>
              <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--success)' }}>
                {Number(productivity.avgScansPerWeek).toFixed(1)}
              </div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Average scans / week</div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
