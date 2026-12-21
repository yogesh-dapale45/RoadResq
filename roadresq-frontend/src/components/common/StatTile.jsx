// A small number card:  <StatTile icon={Clock} label="Arrives in" value="6 min" tone="blue" />
// tone: 'blue' | 'green' | 'orange' | 'purple'
export default function StatTile({ icon: Icon, label, value, tone = 'blue' }) {
  return (
    <div className="stat-tile">
      <div className={`stat-icon tone-${tone}`}>
        <Icon size={20} />
      </div>
      <div>
        <div className="stat-value">{value}</div>
        <div className="stat-label">{label}</div>
      </div>
    </div>
  );
}
