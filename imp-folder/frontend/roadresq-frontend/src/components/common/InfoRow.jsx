// One "label: value" line, used in detail views.
export default function InfoRow({ label, children }) {
  return (
    <div className="info-row">
      <span className="info-label">{label}</span>
      <span className="info-value">{children ?? '-'}</span>
    </div>
  );
}
