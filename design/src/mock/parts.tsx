/**
 * Shared mockup parts.
 *
 * Geometry is written in px on purpose: these are Android screens at 360 dp
 * width, and the mockup is the spec the Compose build is measured against.
 * Every colour comes from a theme token - no literals below.
 */

import type { CSSProperties, ReactNode } from 'react';
import { HStack } from '@astryxdesign/core/HStack';
import { VStack } from '@astryxdesign/core/VStack';
import { StackItem } from '@astryxdesign/core/Stack';
import { Text } from '@astryxdesign/core/Text';
import { Badge } from '@astryxdesign/core/Badge';
/* ------------------------------------------------------------------ icons */

/**
 * Material Symbols (Google's variable icon font). The FILL axis is the one
 * designed for state transitions: the app animates it 0 → 1 on select, pin and
 * capture. Here it is set statically.
 */
export function Glyph({
  icon,
  size = 18,
  color = 'var(--color-icon-secondary)',
  fill = 0,
  weight = 400,
}: {
  icon: string;
  size?: number;
  color?: string;
  fill?: 0 | 1;
  weight?: number;
}) {
  return (
    <span
      aria-hidden="true"
      className="material-symbols-rounded ms-icon"
      style={{
        fontSize: size,
        color,
        fontVariationSettings: `'FILL' ${fill}, 'wght' ${weight}, 'GRAD' 0, 'opsz' ${Math.max(20, size)}`,
      }}
    >
      {icon}
    </span>
  );
}

export const typeGlyph = {
  text: 'description',
  link: 'link',
  image: 'image',
  code: 'code',
  intent: 'open_in_new',
} as const;

export type ClipKind = keyof typeof typeGlyph;

/* -------------------------------------------------------------- phone chrome */

export function StatusBar({ isLight = false }: { isLight?: boolean }) {
  const ink = isLight ? 'var(--color-on-light)' : 'var(--color-text-primary)';
  return (
    <HStack hAlign="between" vAlign="center" style={{ padding: '11px 22px 5px', flexShrink: 0 }}>
      <Text type="label" weight="semibold" color="inherit">
        <span style={{ color: ink }}>9:41</span>
      </Text>
      <HStack gap={1} vAlign="center">
        <Glyph icon="signal_cellular_alt" size={13} color={ink} weight={600} />
        <Glyph icon="wifi" size={13} color={ink} weight={600} />
        <Glyph icon="battery_full" size={16} color={ink} weight={500} />
      </HStack>
    </HStack>
  );
}

export function HomeBar({ isLight = false }: { isLight?: boolean }) {
  return (
    <VStack hAlign="center" style={{ padding: '6px 0 7px', flexShrink: 0 }}>
      <span
        style={{
          width: 108,
          height: 4,
          borderRadius: 999,
          background: isLight ? 'var(--color-on-light)' : 'var(--color-text-primary)',
          opacity: 0.28,
        }}
      />
    </VStack>
  );
}

/* ---------------------------------------------------------------- clip row */

export function ClipRow({
  kind,
  title,
  preview,
  meta,
  isPinned = false,
  isSensitive = false,
  isMono = false,
  isSelected = false,
  thumb = false,
  trailing,
}: {
  kind: ClipKind;
  title: string;
  preview?: string;
  meta: string;
  isPinned?: boolean;
  isSensitive?: boolean;
  isMono?: boolean;
  isSelected?: boolean;
  thumb?: boolean;
  trailing?: ReactNode;
}) {
  return (
    <HStack
      gap={3}
      vAlign="start"
      style={{
        padding: '10px 12px',
        borderRadius: 12,
        background: isSelected ? 'var(--color-background-muted)' : 'var(--color-background-card)',
        border: `1px solid ${isSelected ? 'var(--color-accent)' : 'var(--color-border)'}`,
        minHeight: 64,
        boxSizing: 'border-box',
      }}
    >
      {thumb ? (
        <VStack
          hAlign="center"
          vAlign="center"
          style={{
            width: 34,
            height: 34,
            borderRadius: 8,
            background: 'var(--color-background-muted)',
            flexShrink: 0,
          }}
        >
          <Glyph icon="image" size={16} color="var(--color-icon-accent)" fill={1} />
        </VStack>
      ) : (
        <VStack
          hAlign="center"
          vAlign="center"
          style={{ width: 20, height: 22, flexShrink: 0, paddingTop: 1 }}
        >
          <Glyph
            icon={typeGlyph[kind]}
            size={16}
            color={isSelected ? 'var(--color-icon-accent)' : 'var(--color-icon-secondary)'}
          />
        </VStack>
      )}

      <StackItem size="fill" style={{ minWidth: 0 }}>
        <VStack gap={0.5}>
          {isMono ? (
            <Text type="code" size="base" color="primary" maxLines={1} hasTruncateTooltip={false}>
              {title}
            </Text>
          ) : (
            <Text type="body" size="base" weight="medium" color="primary" maxLines={1} hasTruncateTooltip={false}>
              {title}
            </Text>
          )}
          {preview ? (
            <Text type="body" size="sm" color="secondary" maxLines={1} hasTruncateTooltip={false}>
              {preview}
            </Text>
          ) : null}
          <Text type="code" size="sm" color="secondary" maxLines={1}>
            {meta}
          </Text>
        </VStack>
      </StackItem>

      <HStack gap={1.5} vAlign="center" style={{ flexShrink: 0, paddingTop: 2 }}>
        {isSensitive ? <Glyph icon="lock" size={13} color="var(--color-text-warning)" fill={1} /> : null}
        {isPinned ? (
          <span style={{ width: 6, height: 6, borderRadius: 999, background: 'var(--color-accent)' }} />
        ) : null}
        {trailing}
      </HStack>
    </HStack>
  );
}

/* ------------------------------------------------------------------ chips */

export function FilterChips({
  items,
  active,
}: {
  items: string[];
  active: string;
}) {
  return (
    <HStack gap={2} style={{ padding: '0 16px 2px', overflow: 'hidden', flexShrink: 0 }}>
      {items.map((item) => {
        const isActive = item === active;
        return (
          <HStack
            key={item}
            vAlign="center"
            style={{
              height: 30,
              padding: '0 12px',
              borderRadius: 999,
              background: isActive ? 'var(--color-accent)' : 'var(--color-background-muted)',
              border: `1px solid ${isActive ? 'var(--color-accent)' : 'var(--color-border)'}`,
              flexShrink: 0,
            }}
          >
            <Text
              type="label"
              size="xsm"
              weight="medium"
              color={isActive ? 'inherit' : 'secondary'}
            >
              <span style={{ color: isActive ? 'var(--color-on-accent)' : 'var(--color-text-secondary)' }}>
                {item}
              </span>
            </Text>
          </HStack>
        );
      })}
    </HStack>
  );
}

/* ------------------------------------------------------------ search field */

export function SearchField({ value = '', placeholder }: { value?: string; placeholder: string }) {
  const isActive = value.length > 0;
  return (
    <HStack
      gap={2.5}
      vAlign="center"
      style={{
        margin: '0 16px',
        height: 44,
        padding: '0 12px',
        borderRadius: 14,
        background: 'var(--color-background-muted)',
        border: `1px solid ${isActive ? 'var(--color-accent)' : 'var(--color-border)'}`,
        flexShrink: 0,
      }}
    >
      <Glyph icon="search" size={16} color={isActive ? 'var(--color-icon-accent)' : 'var(--color-icon-secondary)'} />
      <StackItem size="fill">
        <Text type="body" size="base" color={isActive ? 'primary' : 'secondary'} maxLines={1}>
          {isActive ? value : placeholder}
        </Text>
      </StackItem>
      {isActive ? (
        <Text type="code" size="sm" color="secondary">
          ⌘K
        </Text>
      ) : null}
    </HStack>
  );
}

/* -------------------------------------------------------------- section label */

export function SectionLabel({ children, trailing }: { children: ReactNode; trailing?: ReactNode }) {
  return (
    <HStack hAlign="between" vAlign="center" style={{ padding: '0 4px' }}>
      <Text type="label" size="xsm" weight="semibold" color="secondary">
        <span style={{ letterSpacing: '0.09em', textTransform: 'uppercase' }}>{children}</span>
      </Text>
      {trailing}
    </HStack>
  );
}

/* --------------------------------------------------------------- bottom nav */

export function BottomNav({
  items,
  active,
}: {
  items: { id: string; label: string; icon: string }[];
  active: string;
}) {
  return (
    <VStack style={{ flexShrink: 0, borderTop: '1px solid var(--color-border)' }}>
      <HStack hAlign="around" vAlign="center" style={{ padding: '8px 8px 2px' }}>
        {items.map((item) => {
          const isActive = item.id === active;
          return (
            <VStack key={item.id} hAlign="center" gap={0.5} style={{ width: 88, paddingTop: 2 }}>
              <Glyph
                icon={item.icon}
                size={21}
                fill={isActive ? 1 : 0}
                color={isActive ? 'var(--color-icon-accent)' : 'var(--color-icon-secondary)'}
              />
              <Text type="label" size="xsm" weight={isActive ? 'semibold' : 'normal'} color="inherit">
                <span
                  style={{
                    color: isActive ? 'var(--color-text-accent)' : 'var(--color-text-secondary)',
                  }}
                >
                  {item.label}
                </span>
              </Text>
            </VStack>
          );
        })}
      </HStack>
    </VStack>
  );
}

/* -------------------------------------------------------------- status card */

export type StatusTone = 'ok' | 'warn' | 'bad';

const toneColor: Record<StatusTone, string> = {
  ok: 'var(--color-accent)',
  warn: 'var(--color-text-warning)',
  bad: 'var(--color-text-error)',
};

export function StatusRow({
  label,
  detail,
  tone,
  isLast = false,
}: {
  label: string;
  detail: string;
  tone: StatusTone;
  isLast?: boolean;
}) {
  return (
    <HStack
      gap={2.5}
      vAlign="center"
      style={{
        padding: '7px 0',
        borderBottom: isLast ? 'none' : '1px solid var(--color-border)',
      }}
    >
      <span
        style={{
          width: 7,
          height: 7,
          borderRadius: 999,
          background: toneColor[tone],
          flexShrink: 0,
        }}
      />
      <StackItem size="fill">
        <Text type="body" size="base" color="primary">
          {label}
        </Text>
      </StackItem>
      <Text type="code" size="sm" color="secondary" maxLines={1}>
        {detail}
      </Text>
    </HStack>
  );
}

export function StatusCard({
  title,
  rows,
  action,
}: {
  title: string;
  rows: { label: string; detail: string; tone: StatusTone }[];
  action?: ReactNode;
}) {
  return (
    <VStack
      gap={0}
      style={{
        padding: '12px 14px',
        borderRadius: 12,
        background: 'var(--color-background-card)',
        border: '1px solid var(--color-border)',
      }}
    >
      <HStack hAlign="between" vAlign="center" style={{ paddingBottom: 4 }}>
        <Text type="label" size="xsm" weight="semibold" color="secondary">
          <span style={{ letterSpacing: '0.09em', textTransform: 'uppercase' }}>{title}</span>
        </Text>
        {action}
      </HStack>
      {rows.map((row, i) => (
        <StatusRow key={row.label} {...row} isLast={i === rows.length - 1} />
      ))}
    </VStack>
  );
}

/* -------------------------------------------------------------- misc bits */

export function CountBadge({ count }: { count: number }) {
  return <Badge variant="neutral" label={String(count)} />;
}

export function Dot() {
  return <span style={{ width: 3, height: 3, borderRadius: 999, background: 'currentColor', opacity: 0.45 }} />;
}

export function Meta({ children, style }: { children: ReactNode; style?: CSSProperties }) {
  return (
    <Text type="code" size="sm" color="secondary" maxLines={1}>
      <span style={style}>{children}</span>
    </Text>
  );
}

export function IconSquare({ icon, tone = 'muted' }: { icon: string; tone?: 'muted' | 'accent' }) {
  return (
    <VStack
      hAlign="center"
      vAlign="center"
      style={{
        width: 30,
        height: 30,
        borderRadius: 9,
        flexShrink: 0,
        background: tone === 'accent' ? 'var(--color-accent-muted)' : 'var(--color-background-muted)',
        border: '1px solid var(--color-border)',
      }}
    >
      <Glyph icon={icon} size={15} color={tone === 'accent' ? 'var(--color-icon-accent)' : 'var(--color-icon-secondary)'} />
    </VStack>
  );
}
