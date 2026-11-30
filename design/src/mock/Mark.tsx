/**
 * The Clipdeck mark - "The Deck": an accent card lifted off two dark cards with a
 * slot cut into its top edge. Geometry mirrors brand/clipdeck-mark.svg, which
 * stays the source of truth; keep the two in sync if the mark changes.
 */

export function Mark({ size = 32 }: { size?: number }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 1024 1024"
      role="img"
      aria-label="Clipdeck"
      style={{ display: 'block', flexShrink: 0 }}
    >
      <rect x="216" y="216" width="656" height="656" rx="150" fill="#1E1E23" />
      <rect x="184" y="184" width="656" height="656" rx="150" fill="#2A2A30" />
      <path
        fill="#00B7C9"
        fillRule="evenodd"
        d="M302 152 H658 A150 150 0 0 1 808 302 V658 A150 150 0 0 1 658 808 H302 A150 150 0 0 1 152 658 V302 A150 150 0 0 1 302 152 Z
           M360 152 V224 Q360 240 376 240 H584 Q600 240 600 224 V152 Z"
      />
    </svg>
  );
}

/** Mark only, no stack - for tight spaces like the notification icon. */
export function MarkFlat({ size = 24 }: { size?: number }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 1024 1024"
      role="img"
      aria-label="Clipdeck"
      style={{ display: 'block', flexShrink: 0 }}
    >
      <path
        fill="#00B7C9"
        fillRule="evenodd"
        d="M302 152 H658 A150 150 0 0 1 808 302 V658 A150 150 0 0 1 658 808 H302 A150 150 0 0 1 152 658 V302 A150 150 0 0 1 302 152 Z
           M360 152 V224 Q360 240 376 240 H584 Q600 240 600 224 V152 Z"
      />
    </svg>
  );
}
