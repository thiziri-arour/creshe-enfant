export function Erreur({ message }: { message: string | null }) {
  if (!message) return null;
  return (
    <p className="erreur" role="alert">
      {message}
    </p>
  );
}
