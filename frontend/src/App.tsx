import { useState } from 'react';

type FiredRule = { ruleId: string; policySection: string; detail: string };
type Decision = {
  outcome: 'STP_ELIGIBLE' | 'NEEDS_APPROVAL' | 'REJECTED';
  firedRules: FiredRule[];
  utilizationAfterPercent: number;
  explanation: string;
};

export default function App() {
  const [form, setForm] = useState({
    facilityId: 'FAC-001', borrowerStatus: 'ACTIVE',
    facilityLimit: 5000000, currentUtilized: 1200000, requestedAmount: 500000,
  });
  const [decision, setDecision] = useState<Decision | null>(null);
  const [error, setError] = useState('');

  async function evaluate() {
    setError('');
    try {
      const res = await fetch('/api/drawdowns/evaluate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      });
      if (!res.ok) throw new Error(`API returned ${res.status}`);
      setDecision(await res.json());
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Request failed');
    }
  }

  const num = (key: keyof typeof form) => ({
    value: form[key] as number,
    onChange: (e: React.ChangeEvent<HTMLInputElement>) =>
      setForm({ ...form, [key]: Number(e.target.value) }),
  });

  return (
    <main style={{ fontFamily: 'system-ui', maxWidth: 760, margin: '2rem auto', padding: '0 1rem' }}>
      <h1>Drawdown Decision Explainer</h1>
      <p>Deterministic rules decide; the explanation cites the synthetic policy.</p>
      <label>Facility <input value={form.facilityId}
        onChange={(e) => setForm({ ...form, facilityId: e.target.value })} /></label><br />
      <label>Borrower status
        <select value={form.borrowerStatus}
          onChange={(e) => setForm({ ...form, borrowerStatus: e.target.value })}>
          <option>ACTIVE</option><option>SUSPENDED</option><option>CLOSED</option>
        </select></label><br />
      <label>Facility limit <input type="number" {...num('facilityLimit')} /></label><br />
      <label>Current utilized <input type="number" {...num('currentUtilized')} /></label><br />
      <label>Requested amount <input type="number" {...num('requestedAmount')} /></label><br />
      <button onClick={evaluate}>Evaluate</button>
      {error && <p role="alert">{error}</p>}
      {decision && (
        <section>
          <h2>{decision.outcome.replace(/_/g, ' ')}</h2>
          <p>Utilization after: {decision.utilizationAfterPercent}%</p>
          <p>{decision.explanation}</p>
          <ul>{decision.firedRules.map((r) => (
            <li key={r.ruleId}>{r.ruleId} (policy {r.policySection}): {r.detail}</li>
          ))}</ul>
        </section>
      )}
    </main>
  );
}
