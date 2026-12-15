/**
 * Un chemin de petites empreintes qui traverse une colline vers la maison de la crèche.
 * Les empreintes apparaissent une à une au chargement (sauf si l'animation est réduite).
 */
export function Chemin() {
  const pas = [
    [40, 300, -20], [70, 282, 25], [105, 262, -15], [138, 238, 30], [178, 222, -10],
    [210, 198, 35], [250, 186, -5], [282, 162, 38], [322, 152, 0], [352, 128, 40],
  ];
  return (
    <svg className="chemin" viewBox="0 0 460 360" role="img" aria-label="Un chemin de petits pas qui mène à la crèche">
      <path d="M0 330 C 120 250, 260 300, 460 200 L 460 360 L 0 360 Z" className="colline" />
      <circle cx="380" cy="70" r="34" className="soleil" />
      <g className="maison" transform="translate(360 112)">
        <rect x="0" y="34" width="76" height="58" rx="6" />
        <path d="M-8 38 L38 0 L84 38 Z" className="toit" />
        <rect x="28" y="58" width="20" height="34" rx="10" className="porte" />
        <circle cx="16" cy="52" r="7" className="fenetre" />
        <circle cx="60" cy="52" r="7" className="fenetre" />
      </g>
      {pas.map(([x, y, r], i) => (
        <g key={i} transform={`translate(${x} ${y}) rotate(${r})`} className="pas" style={{ animationDelay: `${0.15 * i}s` }}>
          <ellipse cx="0" cy="0" rx="6" ry="9" />
          <circle cx="-4.5" cy="-12" r="1.8" />
          <circle cx="-0.5" cy="-14" r="1.8" />
          <circle cx="3.8" cy="-12.5" r="1.7" />
        </g>
      ))}
    </svg>
  );
}
