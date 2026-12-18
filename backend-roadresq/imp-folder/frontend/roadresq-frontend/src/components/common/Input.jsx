export default function Input({ label, name, error, hint, ...rest }) {
  return (
    <div className="field">
      {label && <label htmlFor={name}>{label}</label>}
      <input id={name} name={name} {...rest} />
      {hint && <small className="hint">{hint}</small>}
      {error && <small className="error-text">{error}</small>}
    </div>
  );
}
