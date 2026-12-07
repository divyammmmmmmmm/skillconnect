export default function Alert({ type = 'error', message }) {
  if (!message) return null;
  return (
    <div className={`alert ${type === 'success' ? 'alert-success' : 'alert-error'}`} role="alert">
      {message}
    </div>
  );
}
