interface NodeProps {
  cx: number
  cy: number
  title: string
  subtitle: string
}

function Node({ cx, cy, title, subtitle }: NodeProps) {
  return (
    <g>
      <rect className="diagram__node" x={cx - 62} y={cy - 28} width="124" height="56" rx="12" />
      <text className="diagram__title" x={cx} y={cy - 2} textAnchor="middle">
        {title}
      </text>
      <text className="diagram__sub" x={cx} y={cy + 16} textAnchor="middle">
        {subtitle}
      </text>
    </g>
  )
}

export function NetworkDiagram() {
  return (
    <figure className="diagram">
      <svg
        viewBox="0 0 420 380"
        role="img"
        aria-label="UniConnect sits in the middle and connects students, lecturers, alumni and employers"
      >
        <g className="diagram__lines">
          <line x1="72" y1="66" x2="210" y2="190" />
          <line x1="348" y1="66" x2="210" y2="190" />
          <line x1="72" y1="314" x2="210" y2="190" />
          <line x1="348" y1="314" x2="210" y2="190" />
        </g>

        <circle className="diagram__hub" cx="210" cy="190" r="48" />
        <text className="diagram__hub-text" x="210" y="195" textAnchor="middle">
          UniConnect
        </text>

        <Node cx={72} cy={66} title="Student" subtitle="Finds work" />
        <Node cx={348} cy={66} title="Lecturer" subtitle="Shares internships" />
        <Node cx={72} cy={314} title="Alumnus" subtitle="Refers students" />
        <Node cx={348} cy={314} title="Employer" subtitle="Hires students" />

        <rect className="diagram__badge" x="84" y="108" width="88" height="28" rx="14" />
        <text className="diagram__badge-text" x="128" y="127" textAnchor="middle">
          85% match
        </text>
      </svg>
      <figcaption className="diagram__caption">Example match, shown for illustration.</figcaption>
    </figure>
  )
}
