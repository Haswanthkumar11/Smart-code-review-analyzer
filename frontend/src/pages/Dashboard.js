import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { repoAPI, analysisAPI, analyticsAPI, reportAPI } from '../services/api';

const StatCard = ({ icon, label, value, colorClass }) => (
  <div className="stat-card">
    <div className={`stat-icon ${colorClass}`}>{icon}</div>
    <div>
      <div className="stat-label">{label}</div>
      <div className="stat-value">{value ?? '—'}</div>
    </div>
  </div>
);

const QualityBadge = ({ status }) => {
  if (!status) return <span className="badge badge-gray">Not Scanned</span>;
  return status === 'OK'
    ? <span className="badge badge-success">✓ Passed</span>
    : <span className="badge badge-danger">✗ Failed</span>;
};

const RiskBadge = ({ score }) => {
  if (score == null) return null;
  const cls = score < 30 ? 'badge-success' : score < 60 ? 'badge-warning' : 'badge-danger';
  return <span className={`badge ${cls}`}>Risk {score.toFixed(0)}</span>;
};

export default function Dashboard() {
  const [repos, setRepos] = useState([]);
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [scanning, setScanning] = useState({});
  const [form, setForm] = useState({ repoName: '', githubUrl: '', branch: 'main', owner: '' });
  const navigate = useNavigate();

  const fetchData = useCallback(async () => {
    try {
      const [repoRes, sumRes] = await Promise.all([repoAPI.getAll(), analyticsAPI.getDashboard()]);
      setRepos(repoRes.data.data || []);
      setSummary(sumRes.data.data || {});
    } catch {
      toast.error('Failed to load data');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchData(); }, [fetchData]);

  const handleAdd = async (e) => {
    e.preventDefault();
    try {
      await repoAPI.add(form);
      toast.success('Repository added!');
      setShowModal(false);
      setForm({ repoName: '', githubUrl: '', branch: 'main', owner: '' });
      fetchData();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to add repository');
    }
  };

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Delete "${name}"? This will remove all its scan history.`)) return;
    try {
      await repoAPI.delete(id);
      toast.success('Repository deleted');
      fetchData();
    } catch {
      toast.error('Failed to delete');
    }
  };

  const handleScan = async (id) => {
    setScanning(s => ({ ...s, [id]: true }));
    try {
      await analysisAPI.trigger(id);
      toast.success('Analysis complete!');
      fetchData();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Analysis failed — check SonarQube connection');
    } finally {
      setScanning(s => ({ ...s, [id]: false }));
    }
  };

  const handleDownloadPdf = async (id, name) => {
    try {
      await reportAPI.downloadPdf(id, name);
      toast.success('PDF downloaded');
    } catch {
      toast.error('No report available yet — run a scan first');
    }
  };

  if (loading) return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh' }}>
      <span className="spinner" style={{ width: 32, height: 32, borderWidth: 3, color: 'var(--primary)' }} />
    </div>
  );

  return (
    <div>
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Manage and monitor your repositories</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          + Add Repository
        </button>
      </div>

      {/* Summary Stats */}
      {summary && (
        <div className="stat-grid">
          <StatCard icon="📦" label="Repositories" value={summary.totalRepos} colorClass="purple" />
          <StatCard icon="🔍" label="Total Scans" value={summary.totalScans} colorClass="blue" />
          <StatCard icon="🛡️" label="Avg Coverage" value={summary.avgCoverage != null ? `${summary.avgCoverage.toFixed(1)}%` : '—'} colorClass="green" />
          <StatCard icon="🐛" label="Total Bugs" value={summary.totalBugs} colorClass="red" />
          <StatCard icon="⚠️" label="Vulnerabilities" value={summary.totalVulnerabilities} colorClass="orange" />
          <StatCard icon="✅" label="Gates Passed" value={summary.passedQualityGate} colorClass="green" />
        </div>
      )}

      {/* Repo Table */}
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Repositories ({repos.length})</h2>
        </div>
        {repos.length === 0 ? (
          <div className="empty-state">
            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
                d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z" />
            </svg>
            <p style={{ fontWeight: 600, marginBottom: '0.5rem' }}>No repositories yet</p>
            <p style={{ fontSize: '0.85rem' }}>Click "Add Repository" to get started</p>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Repository</th>
                  <th>Branch</th>
                  <th>Quality Gate</th>
                  <th>Coverage</th>
                  <th>Bugs</th>
                  <th>Risk</th>
                  <th>Last Scanned</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {repos.map(repo => (
                  <tr key={repo.id}>
                    <td>
                      <div style={{ fontWeight: 600, cursor: 'pointer', color: 'var(--primary)' }}
                        onClick={() => navigate(`/repository/${repo.id}`)}>
                        {repo.repoName}
                      </div>
                      <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>{repo.owner}</div>
                    </td>
                    <td><span className="badge badge-info">{repo.branch}</span></td>
                    <td><QualityBadge status={repo.qualityGateStatus} /></td>
                    <td>{repo.latestCoverage != null ? `${repo.latestCoverage.toFixed(1)}%` : '—'}</td>
                    <td>{repo.latestBugs ?? '—'}</td>
                    <td><RiskBadge score={repo.riskScore} /></td>
                    <td style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                      {repo.lastAnalyzed ? new Date(repo.lastAnalyzed).toLocaleDateString() : 'Never'}
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => handleScan(repo.id)}
                          disabled={scanning[repo.id]}>
                          {scanning[repo.id] ? <span className="spinner" /> : '▶ Scan'}
                        </button>
                        <button className="btn btn-secondary btn-sm"
                          onClick={() => handleDownloadPdf(repo.id, repo.repoName)}>
                          ⬇ PDF
                        </button>
                        <button className="btn btn-secondary btn-sm"
                          onClick={() => navigate(`/repository/${repo.id}`)}>
                          Details
                        </button>
                        <button className="btn btn-danger btn-sm"
                          onClick={() => handleDelete(repo.id, repo.repoName)}>
                          Delete
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Add Repository Modal */}
      {showModal && (
        <div className="modal-overlay" onClick={e => e.target === e.currentTarget && setShowModal(false)}>
          <div className="modal">
            <h3 className="modal-title">Add GitHub Repository</h3>
            <form onSubmit={handleAdd}>
              <div className="form-group">
                <label className="form-label">GitHub Owner / Username</label>
                <input className="form-input" placeholder="e.g. octocat"
                  value={form.owner}
                  onChange={e => setForm({ ...form, owner: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Repository Name</label>
                <input className="form-input" placeholder="e.g. my-project"
                  value={form.repoName}
                  onChange={e => setForm({ ...form, repoName: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">GitHub URL</label>
                <input className="form-input" placeholder="https://github.com/owner/repo"
                  value={form.githubUrl}
                  onChange={e => setForm({ ...form, githubUrl: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Branch</label>
                <input className="form-input" placeholder="main"
                  value={form.branch}
                  onChange={e => setForm({ ...form, branch: e.target.value })} />
              </div>
              <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '1.25rem' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Add Repository</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
