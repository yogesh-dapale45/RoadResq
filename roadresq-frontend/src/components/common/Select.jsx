// options: ['CAR', 'BIKE']  or  [{ value: 'CAR', label: 'Car' }]
export default function Select({ label, name, options, error, placeholder, ...rest }) {
  return (
    <div className="field">
      {label && <label htmlFor={name}>{label}</label>}
      <select id={name} name={name} {...rest}>
        {placeholder && <option value="">{placeholder}</option>}
        {options.map((option) => {
          const value = typeof option === 'string' ? option : option.value;
          const text = typeof option === 'string' ? option : option.label;
          return (
            <option key={value} value={value}>
              {text}
            </option>
          );
        })}
      </select>
      {error && <small className="error-text">{error}</small>}
    </div>
  );
}
