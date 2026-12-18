// Grey shimmering placeholder shown while data loads (nicer than a lone spinner).
export default function Skeleton({ rows = 3, height = 18 }) {
  return (
    <div className="skeleton-block" aria-busy="true" aria-label="Loading">
      {Array.from({ length: rows }).map((_, index) => (
        <div
          key={index}
          className="skeleton"
          style={{ height, width: index === rows - 1 ? '60%' : '100%' }}
        />
      ))}
    </div>
  );
}
