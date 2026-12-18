export default function Stepper({ steps, current }) {
  return (
    <ol className="stepper">
      {steps.map((label, index) => (
        <li key={label} className={index === current ? 'active' : index < current ? 'done' : ''}>
          <span className="step-number">{index < current ? '✓' : index + 1}</span>
          <span className="step-label">{label}</span>
        </li>
      ))}
    </ol>
  );
}
