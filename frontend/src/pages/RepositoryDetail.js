import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, BarChart, Bar, Legend } from 'recharts';
import toast from 'react-hot-toast';
import { repoAPI, analysisAPI, reportAPI } from '../services/api';

const MetricCard = ({ label, value, unit = '', color = 'var(--text)' }) => (
  <div className="card" style={{ textAlign: 'center' }}>
    <div style={{ fontSize: '1.8rem', fontWeight: 700, color }}>{value ?? '—'}{value != null ? unit : ''}</div>
    <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>{label}</div>
  </div>
);

const GradeCircle = ({ grade }) => {
  const colors = { A: '#10b981', B: '#3b82f6', C: '#f59e0b', D: '#f97316', F: '#ef4444', 'N/A': '#94a3b8' };
  return (
    <div style={{
      width: 64, height: 64, borderRadius: '50%', display: 'flex', alignItems: 'center',
      justifyContent: 'center', fontSize: '1.5rem', fontWeight: 800, color: 'white',
      background: colors[grade] || '#94a3b8', margin: '0 auto 0.5rem'
    }}>{grade}</div>
  );
};

export default function RepositoryDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [repo, setRepo] = useState(null);
  const [reports, setReports] = useState([]);
  const [health, setHealth] = useState(null);
  const [prs, setPrs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [scanning, setScanning] = useState(false);
  const [tab, setTab] = useState('overview');

  const fetchAll = useCallback(async () => {
    try {
      const [repoRes, reportsRes, healthRes] = await Promise.all([
        repoAPI.getById(id),
        analysisAPI.getReports(id),
        analysisAPI.getHealthScore(id),
      ]);
      const repoData = repoRes.data.data;
      setRepo(repoData);
      setReports(reportsRes.data.data || []);
      setHealth(healthRes.data.data);

      // Fetch PRs if owner/repoName available
      if (repoData?.owner && repoData?.repoName) {
        try {
          const prRes = await analysisAPI.getPullRequests(repoData.owner, repoData.repoName);
          setPrs(prRes.data.data || []);
        } catch { /* PR fetch optional */ }
      }
    } catch {
      toast.error('Failed to load repository data');
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => { fetchAll(); }, [fetchAll]);

  const handleScan = async () => {
    setScanning(true);
    try {
      await analysisAPI.trigger(id);
      toast.success('Analysis complete!');
      fetchAll();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Analysis failed');
    } finally {
      setScanning(false);
    }
  };

  const latest = reports[0];
  const chartData = [...reports].reverse().map((r, i) => ({
    scan: `#${i + 1}`,
    coverage: r.coverage?.toFixed(1),
    bugs: r.bugs,
    vulnerabilities: r.vulnerabilities,
    riskScore: r.riskScore?.toFixed(1),
    date: new Date(r.scannedAt).toLocaleDateString(),
  }));

  const riskColor = (score) => score < 30 ? '#10b981' : score < 60 ? '#f59e0b' : '#ef4444';

  if (loading) return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh' }}>
      <span className="spinner" style={{ width: 32, height: 32, borderWidth: 3, color: 'var(--primary)' }} />
    </div>
  );

  if (!repo) return <div className="empty-state"><p>Repository not found.</p></div>;

  return (
    <div>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', marginBottom: '1.5rem' }}>
        <div>
          <button className="btn btn-secondary btn-sm" onClick={() => navigate('/dashboard')}
            style={{ marginBottom: '0.75rem' }}>← Back</button>
          <h1 className="page-title">{repo.repoName}</h1>
          <p className="page-subtitle">
            {repo.owner} · {repo.branch}
            {repo.githubUrl && (
              <a href={repo.githubUrl} target="_blank" rel="noreferrer"
                style={{ color: 'var(--primary)', marginLeft: '0.75rem' }}>↗ GitHub</a>
            )}
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.5rem' }}>
          <button className="btn btn-primary" onClick={handleScan} disabled={scanning}>
            {scanning ? <><span className="spinner" /> Scanning…</> : '▶ Run Analysis'}
          </button>
          <button className="btn btn-secondary"
            onClick={() => reportAPI.downloadPdf(id, repo.repoName).catch(() => toast.error('No report yet'))}>
            ⬇ PDF Report
          </button>
        </div>
      </div>

      {/* Tabs */}
      <div style={{ display: 'flex', gap: '0.25rem', marginBottom: '1.5rem', borderBottom: '2px solid var(--border)', paddingBottom: '0' }}>
        {['overview', 'history', 'pull-requests'].map(t => (
          <button key={t} onClick={() => setTab(t)}
            className="btn btn-sm"
            style={{
              borderRadius: '8px 8px 0 0', border: 'none',
              background: tab === t ? 'var(--primary)' : 'transparent',
              color: tab === t ? 'white' : 'var(--text-muted)',
              fontWeight: tab === t ? 600 : 400,
              paddingBottom: '0.6rem',
            }}>
            {t === 'pull-requests' ? 'Pull Requests' : t.charAt(0).toUpperCase() + t.slice(1)}
          </button>
        ))}
      </div>

      {/* Overview Tab */}
      {tab === 'overview' && (
        <div>
          {!latest ? (
            <div className="card empty-state">
              <p style={{ fontWeight: 600 }}>No analysis yet</p>
              <p style={{ fontSize: '0.85rem', marginTop: '0.5rem' }}>Click "Run Analysis" to get your first report</p>
            </div>
          ) : (
            <>
              {/* Health Score */}
              {health && (
                <div className="card" style={{ marginBottom: '1rem' }}>
                  <div className="card-header">
                    <h3 className="card-title">Repository Health Score</h3>
                    <span className="badge badge-info">{health.trend}</span>
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '2rem', flexWrap: 'wrap' }}>
                    <div style={{ textAlign: 'center' }}>
                      <GradeCircle grade={health.grade} />
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Overall Grade</div>
                    </div>
                    <div>
                      <div style={{ fontSize: '2.5rem', fontWeight: 800, color: 'var(--primary)' }}>
                        {health.overallScore?.toFixed(1)}
                      </div>
                      <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Health Score / 100</div>
                    </div>
                    <div style={{ flex: 1 }}>
                      <div style={{ fontWeight: 600, marginBottom: '0.5rem', fontSize: '0.9rem' }}>Recommendations</div>
                      {health.recommendations?.length === 0
                        ? <p style={{ color: 'var(--success)', fontSize: '0.875rem' }}>✓ No issues found — great work!</p>
                        : health.recommendations?.map((rec, i) => (
                          <div key={i} style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '0.25rem' }}>
                            • {rec}
                          </div>
                        ))}
                    </div>
                  </div>
                </div>
              )}

              {/* Metrics Grid */}
              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: '0.75rem', marginBottom: '1rem' }}>
                <MetricCard label="Test Coverage" value={latest.coverage?.toFixed(1)} unit="%" color={latest.coverage >= 80 ? '#10b981' : '#f59e0b'} />
                <MetricCard label="Bugs" value={latest.bugs} color={latest.bugs === 0 ? '#10b981' : '#ef4444'} />
                <MetricCard label="Vulnerabilities" value={latest.vulnerabilities} color={latest.vulnerabilities === 0 ? '#10b981' : '#ef4444'} />
                <MetricCard label="Code Smells" value={latest.codeSmells} color="#f59e0b" />
                <MetricCard label="Duplication" value={latest.duplicatedLinesDensity?.toFixed(1)} unit="%" color="#64748b" />
                <MetricCard label="Lines of Code" value={latest.linesOfCode?.toLocaleString()} color="var(--primary)" />
                <MetricCard label="Maintainability" value={latest.maintainabilityScore} color="#10b981" />
                <MetricCard label="Risk Score" value={latest.riskScore?.toFixed(0)} unit="/100"
                  color={riskColor(latest.riskScore)} />
              </div>

              {/* Ratings Row */}
              <div className="card" style={{ marginBottom: '1rem' }}>
                <div className="card-header"><h3 className="card-title">SonarQube Ratings</h3>
                  <span className={`badge ${latest.qualityGateStatus === 'OK' ? 'badge-success' : 'badge-danger'}`}>
                    Quality Gate: {latest.qualityGateStatus || 'N/A'}
                  </span>
                </div>
                <div style={{ display: 'flex', gap: '2rem', flexWrap: 'wrap' }}>
                  {[['Reliability', latest.reliabilityRating], ['Security', latest.securityRating], ['Maintainability', latest.maintainabilityScore]].map(([label, grade]) => (
                    <div key={label} style={{ textAlign: 'center' }}>
                      <GradeCircle grade={grade || 'N/A'} />
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{label}</div>
                    </div>
                  ))}
                </div>
              </div>

              {/* Trend Chart */}
              {chartData.length > 1 && (
                <div className="card">
                  <div className="card-header"><h3 className="card-title">Coverage & Risk Trend</h3></div>
                  <ResponsiveContainer width="100%" height={240}>
                    <LineChart data={chartData}>
                      <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                      <XAxis dataKey="scan" tick={{ fontSize: 12 }} />
                      <YAxis tick={{ fontSize: 12 }} />
                      <Tooltip />
                      <Legend />
                      <Line type="monotone" dataKey="coverage" stroke="#10b981" strokeWidth={2} dot={false} name="Coverage %" />
                      <Line type="monotone" dataKey="riskScore" stroke="#ef4444" strokeWidth={2} dot={false} name="Risk Score" />
                    </LineChart>
                  </ResponsiveContainer>
                </div>
              )}
            </>
          )}
        </div>
      )}

      {/* History Tab */}
      {tab === 'history' && (
        <div className="card">
          <div className="card-header"><h3 className="card-title">Scan History ({reports.length})</h3></div>
          {reports.length === 0 ? (
            <div className="empty-state"><p>No scans yet</p></div>
          ) : (
            <>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Scanned At</th>
                      <th>Quality Gate</th>
                      <th>Coverage</th>
                      <th>Bugs</th>
                      <th>Vulns</th>
                      <th>Code Smells</th>
                      <th>Risk Score</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reports.map(r => (
                      <tr key={r.id}>
                        <td style={{ fontSize: '0.85rem' }}>{new Date(r.scannedAt).toLocaleString()}</td>
                        <td>
                          <span className={`badge ${r.qualityGateStatus === 'OK' ? 'badge-success' : r.qualityGateStatus ? 'badge-danger' : 'badge-gray'}`}>
                            {r.qualityGateStatus || 'N/A'}
                          </span>
                        </td>
                        <td>{r.coverage?.toFixed(1) ?? '—'}%</td>
                        <td>{r.bugs ?? '—'}</td>
                        <td>{r.vulnerabilities ?? '—'}</td>
                        <td>{r.codeSmells ?? '—'}</td>
                        <td>
                          <span style={{ fontWeight: 600, color: riskColor(r.riskScore) }}>
                            {r.riskScore?.toFixed(0) ?? '—'}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              {chartData.length > 1 && (
                <div style={{ marginTop: '1.5rem' }}>
                  <div style={{ fontWeight: 600, marginBottom: '0.75rem' }}>Bugs & Vulnerabilities Over Time</div>
                  <ResponsiveContainer width="100%" height={220}>
                    <BarChart data={chartData}>
                      <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                      <XAxis dataKey="scan" tick={{ fontSize: 12 }} />
                      <YAxis tick={{ fontSize: 12 }} />
                      <Tooltip />
                      <Legend />
                      <Bar dataKey="bugs" fill="#ef4444" name="Bugs" />
                      <Bar dataKey="vulnerabilities" fill="#f97316" name="Vulnerabilities" />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              )}
            </>
          )}
        </div>
      )}

      {/* Pull Requests Tab */}
      {tab === 'pull-requests' && (
        <div className="card">
          <div className="card-header"><h3 className="card-title">Open Pull Requests — Risk Analysis</h3></div>
          {prs.length === 0 ? (
            <div className="empty-state"><p>No open pull requests found</p></div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Title</th>
                    <th>Author</th>
                    <th>Changed Files</th>
                    <th>+/- Lines</th>
                    <th>Risk Score</th>
                    <th>Link</th>
                  </tr>
                </thead>
                <tbody>
                  {prs.map(pr => (
                    <tr key={pr.id || pr.number}>
                      <td>#{pr.number}</td>
                      <td style={{ maxWidth: 240 }}><div style={{ fontWeight: 500, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{pr.title}</div></td>
                      <td style={{ fontSize: '0.85rem' }}>{pr.user?.login}</td>
                      <td>{pr.changed_files ?? '—'}</td>
                      <td style={{ fontSize: '0.85rem' }}>
                        <span style={{ color: '#10b981' }}>+{pr.additions ?? 0}</span>
                        {' / '}
                        <span style={{ color: '#ef4444' }}>-{pr.deletions ?? 0}</span>
                      </td>
                      <td>
                        {pr.riskScore != null ? (
                          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                            <div style={{ flex: 1, background: '#f1f5f9', borderRadius: 999, height: 6, maxWidth: 80 }}>
                              <div style={{ width: `${pr.riskScore}%`, background: riskColor(pr.riskScore), borderRadius: 999, height: '100%' }} />
                            </div>
                            <span style={{ fontWeight: 600, color: riskColor(pr.riskScore), fontSize: '0.85rem' }}>
                              {pr.riskScore.toFixed(0)}
                            </span>
                          </div>
                        ) : '—'}
                      </td>
                      <td>
                        <a href={pr.html_url} target="_blank" rel="noreferrer"
                          className="btn btn-secondary btn-sm">↗ Open</a>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
