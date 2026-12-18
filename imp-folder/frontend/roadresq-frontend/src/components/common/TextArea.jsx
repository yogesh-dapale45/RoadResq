export default function TextArea({ label, name, error, hint, ...rest }) {
  return (
    <div className="field">
      {label && <label htmlFor={name}>{label}</label>}
      <textarea id={name} name={name} rows={3} {...rest} />
      {hint && <small className="hint">{hint}</small>}
      {error && <small className="error-text">{error}</small>}
    </div>
  );
}
