/**
 * The seven screens plus a states sheet. Content is real-ish so the density
 * reads true: if a row looks empty with this copy, it will look empty in the
 * app.
 */

import type { ReactNode } from 'react';
import { HStack } from '@astryxdesign/core/HStack';
import { VStack } from '@astryxdesign/core/VStack';
import { StackItem } from '@astryxdesign/core/Stack';
import { Text } from '@astryxdesign/core/Text';
import { Button } from '@astryxdesign/core/Button';
import { Divider } from '@astryxdesign/core/Divider';
import { Switch } from '@astryxdesign/core/Switch';

import { Mark, MarkFlat } from './Mark';
import {
  BottomNav,
  ClipRow,
  CountBadge,
  FilterChips,
  Glyph,
  HomeBar,
  IconSquare,
  Meta,
  SearchField,
  SectionLabel,
  StatusBar,
  StatusCard,
  type ClipKind,
} from './parts';

const NAV = [
  { id: 'history', label: 'History', icon: 'schedule' },
  { id: 'pinned', label: 'Pinned', icon: 'push_pin' },
  { id: 'settings', label: 'Settings', icon: 'settings' },
];

const CLIPS: {
  kind: ClipKind;
  title: string;
  preview?: string;
  meta: string;
  isPinned?: boolean;
  isSensitive?: boolean;
  isMono?: boolean;
  thumb?: boolean;
}[] = [
  {
    kind: 'link',
    title: 'developer.android.com/studio/releases/platform-tools',
    meta: 'Chrome · 2m · 412 B',
    isMono: true,
    isPinned: true,
  },
  {
    kind: 'code',
    title: 'adb shell dumpsys clipboard',
    meta: 'Termux · 8m · 27 B',
    isMono: true,
  },
  {
    kind: 'image',
    title: 'Screenshot 2026-11-30 09:12',
    preview: '1440 × 3120 · PNG',
    meta: 'Screenshots · 24m · 2.4 MB',
    thumb: true,
  },
  {
    kind: 'text',
    title: 'meeting moved to 4:30, room 2B - bring the deck',
    preview: 'Also: Priya wants the capture numbers before the review.',
    meta: 'Messages · 41m · 104 B',
    isSensitive: true,
  },
  {
    kind: 'code',
    title: 'com.clipdeck.app.permission.INGEST',
    meta: 'Android Studio · 1h · 36 B',
    isMono: true,
  },
  {
    kind: 'text',
    title: 'The hook must never block system_server. Enqueue, return, let the worker do the rest.',
    meta: 'Notes · 1h · 88 B',
    isPinned: true,
  },
  {
    kind: 'link',
    title: 'https://github.com/LSPosed/LSPosed/wiki/Develop-Module-for-LSPosed',
    meta: 'Chrome · 2h · 74 B',
    isMono: true,
  },
];

/* ------------------------------------------------------------------ history */

export function HistoryScreen() {
  return (
    <>
      <StatusBar />
      <VStack gap={0} style={{ flexShrink: 0, padding: '2px 16px 12px' }}>
        <HStack hAlign="between" vAlign="center">
          <HStack gap={2} vAlign="center">
            <Mark size={24} />
            <Text type="code" size="lg" weight="semibold" color="primary">
              clipdeck
            </Text>
          </HStack>
          <Glyph icon="settings" size={19} color="var(--color-icon-secondary)" />
        </HStack>
        <HStack gap={1.5} vAlign="center" style={{ paddingTop: 6 }}>
          <span style={{ width: 6, height: 6, borderRadius: 999, background: 'var(--color-accent)' }} />
          <Meta>1,284 clips · 4 pinned · capturing</Meta>
        </HStack>
      </VStack>

      <SearchField placeholder="Search 1,284 clips" />

      <VStack style={{ height: 10, flexShrink: 0 }} />
      <FilterChips items={['All', 'Text', 'Links', 'Images', 'Code']} active="All" />
      <VStack style={{ height: 12, flexShrink: 0 }} />

      <VStack gap={1.5} style={{ flexGrow: 1, overflow: 'hidden', padding: '0 16px' }}>
        <SectionLabel trailing={<Meta>7 today</Meta>}>Today</SectionLabel>
        {CLIPS.slice(0, 4).map((clip, i) => (
          <ClipRow key={clip.title} {...clip} isSelected={i === 0} />
        ))}
        <SectionLabel>Yesterday</SectionLabel>
        <ClipRow {...CLIPS[5]} />
      </VStack>

      {/* the 1.2 s "Copied" confirmation */}
      <VStack hAlign="center" vAlign="center" style={{ height: 44, flexShrink: 0 }}>
        <HStack
          gap={1.5}
          vAlign="center"
          style={{
            height: 32,
            padding: '0 14px',
            borderRadius: 999,
            background: 'var(--color-accent)',
            boxShadow: 'var(--shadow-med)',
          }}
        >
          <Glyph icon="check" size={13} color="var(--color-on-accent)" weight={700} />
          <Text type="label" size="xsm" weight="semibold" color="inherit">
            <span style={{ color: 'var(--color-on-accent)' }}>Copied · pasted</span>
          </Text>
        </HStack>
      </VStack>

      <BottomNav items={NAV} active="history" />
      <HomeBar />
    </>
  );
}

/* ------------------------------------------------------------- detail sheet */

export function DetailSheetScreen() {
  return (
    <>
      <StatusBar />
      <VStack gap={1.5} style={{ flexGrow: 1, padding: '8px 16px', opacity: 0.22, overflow: 'hidden' }}>
        <SectionLabel>Today</SectionLabel>
        {CLIPS.slice(0, 3).map((clip) => (
          <ClipRow key={clip.title} {...clip} />
        ))}
      </VStack>

      {/* scrim */}
      <span
        style={{
          position: 'absolute',
          inset: 0,
          background: 'var(--color-overlay)',
          opacity: 0.5,
          pointerEvents: 'none',
        }}
      />

      {/* sheet */}
      <VStack
        gap={0}
        style={{
          position: 'absolute',
          left: 0,
          right: 0,
          bottom: 0,
          top: 196,
          background: 'var(--color-background-muted)',
          borderTopLeftRadius: 28,
          borderTopRightRadius: 28,
          borderTop: '1px solid var(--color-border-emphasized)',
          boxShadow: 'var(--shadow-high)',
          padding: '0 20px',
        }}
      >
        <VStack hAlign="center" style={{ padding: '10px 0 12px', flexShrink: 0 }}>
          <span style={{ width: 36, height: 4, borderRadius: 999, background: 'var(--color-border-emphasized)' }} />
        </VStack>

        <HStack hAlign="between" vAlign="center" style={{ flexShrink: 0 }}>
          <HStack gap={2} vAlign="center">
            <IconSquare icon="link" tone="accent" />
            <VStack gap={0}>
              <Text type="body" size="sm" weight="semibold" color="primary">
                Link
              </Text>
              <Meta>8 minutes ago</Meta>
            </VStack>
          </HStack>
          <Glyph icon="close" size={17} color="var(--color-icon-secondary)" />
        </HStack>

        <VStack
          gap={1}
          style={{
            marginTop: 14,
            padding: '12px 14px',
            borderRadius: 12,
            background: 'var(--color-background-body)',
            border: '1px solid var(--color-border)',
            flexShrink: 0,
          }}
        >
          <Text type="code" size="sm" color="primary" maxLines={3} wordBreak="break-all">
            https://developer.android.com/studio/releases/platform-tools
          </Text>
          <Meta>tap to open · long-press to select</Meta>
        </VStack>

        <VStack gap={0} style={{ marginTop: 14, flexShrink: 0 }}>
          {[
            ['Type', 'Link (text/uri-list)'],
            ['Source', 'Chrome'],
            ['Size', '412 B · 62 chars'],
            ['Captured', '09:33 · from clipboard write'],
          ].map(([k, v], i, all) => (
            <HStack
              key={k}
              hAlign="between"
              vAlign="center"
              style={{
                padding: '7px 0',
                borderBottom: i === all.length - 1 ? 'none' : '1px solid var(--color-border)',
              }}
            >
              <Text type="body" size="base" color="secondary">
                {k}
              </Text>
              <Text type="code" size="sm" color="primary" maxLines={1}>
                {v}
              </Text>
            </HStack>
          ))}
        </VStack>

        <HStack gap={1.5} vAlign="center" style={{ paddingTop: 12, flexShrink: 0 }}>
          <span style={{ width: 6, height: 6, borderRadius: 999, background: 'var(--color-accent)' }} />
          <Meta>Copied 3× · deduped by hash</Meta>
        </HStack>

        <StackItem size="fill" />

        <HStack gap={2} style={{ flexShrink: 0, paddingTop: 12 }}>
          <StackItem size="fill">
            <Button label="Copy" variant="primary" width="100%" />
          </StackItem>
          <StackItem size="fill">
            <Button label="Paste" variant="secondary" width="100%" />
          </StackItem>
        </HStack>
        <HStack gap={2} style={{ flexShrink: 0, paddingTop: 8, paddingBottom: 4 }}>
          <StackItem size="fill">
            <Button label="Share" variant="ghost" width="100%" icon={<Glyph icon="upload" size={15} />} />
          </StackItem>
          <StackItem size="fill">
            <Button label="Pin" variant="ghost" width="100%" icon={<Glyph icon="push_pin" size={15} />} />
          </StackItem>
          <StackItem size="fill">
            <Button
              label="Delete"
              variant="ghost"
              width="100%"
              icon={<Glyph icon="delete" size={15} color="var(--color-text-error)" />}
            />
          </StackItem>
        </HStack>
      </VStack>
      <HomeBar />
    </>
  );
}

/* ------------------------------------------------------------------- search */

export function SearchScreen() {
  return (
    <>
      <StatusBar />
      <HStack gap={2} vAlign="center" style={{ padding: '4px 16px 10px', flexShrink: 0 }}>
        <Glyph icon="arrow_back" size={18} color="var(--color-icon-primary)" />
        <StackItem size="fill">
          <SearchField value="adb" placeholder="Search clips" />
        </StackItem>
      </HStack>

      <HStack gap={1.5} vAlign="center" style={{ padding: '0 16px 10px', flexShrink: 0 }}>
        <Meta>3 results in 14 ms</Meta>
        <span style={{ width: 3, height: 3, borderRadius: 999, background: 'var(--color-text-secondary)' }} />
        <Meta>text · links · code</Meta>
      </HStack>

      <VStack gap={1.5} style={{ flexGrow: 1, padding: '0 16px', overflow: 'hidden' }}>
        {CLIPS.filter((c) => c.kind === 'code' || c.kind === 'link').slice(0, 4).map((clip, i) => (
          <ClipRow key={clip.title} {...clip} isSelected={i === 1} />
        ))}
        <VStack style={{ paddingTop: 6 }}>
          <SectionLabel>Recent searches</SectionLabel>
        </VStack>
        <HStack gap={2} wrap="wrap" style={{ paddingTop: 2 }}>
          {['keyevent 279', 'INGEST', 'screenshot', 'gradlew'].map((q) => (
            <HStack
              key={q}
              vAlign="center"
              style={{
                height: 28,
                padding: '0 10px',
                borderRadius: 999,
                background: 'var(--color-background-muted)',
                border: '1px solid var(--color-border)',
              }}
            >
              <Meta>{q}</Meta>
            </HStack>
          ))}
        </HStack>
      </VStack>

      {/* keyboard area, drawn flat so the layout above is measured against it */}
      <VStack
        gap={1.5}
        style={{
          flexShrink: 0,
          height: 214,
          background: 'var(--color-background-surface)',
          borderTop: '1px solid var(--color-border)',
          padding: '8px 6px 0',
        }}
      >
        {[
          ['q', 'w', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p'],
          ['a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l'],
          ['⇧', 'z', 'x', 'c', 'v', 'b', 'n', 'm', '⌫'],
        ].map((row, i) => (
          <HStack key={i} gap={1} hAlign="center">
            {row.map((key) => (
              <VStack
                key={key}
                hAlign="center"
                vAlign="center"
                style={{
                  width: 30,
                  height: 40,
                  borderRadius: 6,
                  background: 'var(--color-background-muted)',
                  flexShrink: 0,
                }}
              >
                <Text type="body" size="xsm" color="primary">
                  {key}
                </Text>
              </VStack>
            ))}
          </HStack>
        ))}
        <HStack gap={1} hAlign="center" style={{ paddingTop: 2 }}>
          <VStack hAlign="center" vAlign="center" style={{ width: 42, height: 38, borderRadius: 6, background: 'var(--color-background-muted)' }}>
            <Text type="label" size="2xs" color="secondary">123</Text>
          </VStack>
          <VStack hAlign="center" vAlign="center" style={{ width: 168, height: 38, borderRadius: 6, background: 'var(--color-background-muted)' }}>
            <Text type="label" size="2xs" color="secondary">space</Text>
          </VStack>
          <VStack hAlign="center" vAlign="center" style={{ width: 56, height: 38, borderRadius: 6, background: 'var(--color-accent)' }}>
            <Text type="label" size="2xs" weight="semibold" color="inherit">
              <span style={{ color: 'var(--color-on-accent)' }}>search</span>
            </Text>
          </VStack>
        </HStack>
      </VStack>
      <HomeBar />
    </>
  );
}

/* ------------------------------------------------------------------- pinned */

export function PinnedScreen() {
  const pinned = [
    CLIPS[0],
    CLIPS[5],
    {
      kind: 'image' as ClipKind,
      title: 'Clipboard stack concept',
      preview: '1200 × 800 · PNG',
      meta: 'Gallery · 3h · 890 KB',
      thumb: true,
    },
    {
      kind: 'text' as ClipKind,
      title: 'com.clipdeck.app.permission.INGEST - signature, never widen',
      meta: 'Notes · 5h · 61 B',
    },
  ];
  return (
    <>
      <StatusBar />
      <VStack gap={0} style={{ flexShrink: 0, padding: '2px 16px 12px' }}>
        <HStack hAlign="between" vAlign="center">
          <Text type="display-3" color="primary">
            <span style={{ fontSize: 26, fontWeight: 600, letterSpacing: '-0.02em' }}>Pinned</span>
          </Text>
          <CountBadge count={4} />
        </HStack>
        <HStack gap={1.5} vAlign="center" style={{ paddingTop: 4 }}>
          <Meta>Kept forever · long-press any clip to pin</Meta>
        </HStack>
      </VStack>

      <VStack gap={1.5} style={{ flexGrow: 1, padding: '0 16px', overflow: 'hidden' }}>
        {pinned.map((clip, i) => (
          <ClipRow key={clip.title} {...clip} isPinned isSelected={i === 0} />
        ))}
        <VStack
          gap={0.5}
          style={{
            marginTop: 6,
            padding: '12px 14px',
            borderRadius: 12,
            border: '1px dashed var(--color-border-emphasized)',
          }}
        >
          <Text type="body" size="sm" color="secondary">
            Pinned clips survive retention and “clear all”.
          </Text>
          <Meta>Long-press to pin · swipe to unpin</Meta>
        </VStack>
      </VStack>

      <BottomNav items={NAV} active="pinned" />
      <HomeBar />
    </>
  );
}

/* ----------------------------------------------------------------- settings */

function SettingRow({
  title,
  detail,
  trailing,
  isLast = false,
}: {
  title: string;
  detail?: string;
  trailing?: ReactNode;
  isLast?: boolean;
}) {
  return (
    <HStack
      gap={2}
      vAlign="center"
      style={{
        padding: '10px 0',
        borderBottom: isLast ? 'none' : '1px solid var(--color-border)',
        minHeight: 44,
        boxSizing: 'border-box',
      }}
    >
      <StackItem size="fill">
        <VStack gap={0.5}>
          <Text type="body" size="base" color="primary">
            {title}
          </Text>
          {detail ? <Meta>{detail}</Meta> : null}
        </VStack>
      </StackItem>
      {trailing ?? <Glyph icon="chevron_right" size={15} color="var(--color-icon-secondary)" />}
    </HStack>
  );
}

export function SettingsScreen() {
  return (
    <>
      <StatusBar />
      <VStack gap={0} style={{ flexShrink: 0, padding: '2px 16px 10px' }}>
        <Text type="display-3" color="primary">
          <span style={{ fontSize: 26, fontWeight: 600, letterSpacing: '-0.02em' }}>Settings</span>
        </Text>
      </VStack>

      <VStack gap={1.5} style={{ flexGrow: 1, padding: '0 16px', overflow: 'hidden' }}>
        <StatusCard
          title="Capture status"
          rows={[
            { label: 'Root', detail: 'Magisk 29.1', tone: 'ok' },
            { label: 'Zygisk', detail: 'enabled', tone: 'ok' },
            { label: 'LSPosed', detail: 'v1.9.4 · API 102', tone: 'ok' },
            { label: 'Module + scope', detail: 'system', tone: 'ok' },
          ]}
          action={
            <HStack gap={1} vAlign="center">
              <span style={{ width: 6, height: 6, borderRadius: 999, background: 'var(--color-accent)' }} />
              <Meta>live</Meta>
            </HStack>
          }
        />

        <VStack gap={0} style={{ padding: '0 14px', borderRadius: 12, background: 'var(--color-background-card)', border: '1px solid var(--color-border)' }}>
          <SettingRow
            title="Capture"
            detail="On · every app · 1,284 clips"
            trailing={<Switch label="Capture" isLabelHidden value onChange={() => {}} size="sm" />}
          />
          <SettingRow title="Retention" detail="Forever" />
          <SettingRow title="Excluded apps" detail="None" isLast />
        </VStack>

        <VStack gap={0} style={{ padding: '0 14px', borderRadius: 12, background: 'var(--color-background-card)', border: '1px solid var(--color-border)' }}>
          <SettingRow
            title="Hide sensitive previews"
            detail="Blur text flagged sensitive"
            trailing={<Switch label="Hide sensitive previews" isLabelHidden value onChange={() => {}} size="sm" />}
          />
          <SettingRow
            title="Floating bubble"
            detail="Right edge · 48 dp"
            trailing={<Switch label="Floating bubble" isLabelHidden value onChange={() => {}} size="sm" />}
            isLast
          />
        </VStack>

        <VStack
          gap={1.5}
          style={{ padding: '11px 14px', borderRadius: 12, background: 'var(--color-background-card)', border: '1px solid var(--color-border)' }}
        >
          <HStack hAlign="between" vAlign="center">
            <Text type="body" size="base" color="primary">
              Storage
            </Text>
            <Meta>18.4 MB · 1,284 clips</Meta>
          </HStack>
          <HStack gap={0.5} style={{ height: 5, borderRadius: 999, overflow: 'hidden' }}>
            <span style={{ flex: 62, background: 'var(--color-accent)' }} />
            <span style={{ flex: 24, background: 'var(--color-border-emphasized)' }} />
            <span style={{ flex: 14, background: 'var(--color-background-muted)' }} />
          </HStack>
        </VStack>

        <HStack gap={2}>
          <StackItem size="fill">
            <Button label="Export" variant="secondary" width="100%" icon={<Glyph icon="upload" size={15} />} />
          </StackItem>
          <StackItem size="fill">
            <Button label="Clear all" variant="ghost" width="100%" icon={<Glyph icon="delete" size={15} color="var(--color-text-error)" />} />
          </StackItem>
        </HStack>
      </VStack>

      <BottomNav items={NAV} active="settings" />
      <HomeBar />
    </>
  );
}

/* --------------------------------------------------------------- onboarding */

export function OnboardingScreen() {
  return (
    <>
      <StatusBar />
      <VStack gap={0} style={{ flexShrink: 0, padding: '6px 20px 0' }}>
        <HStack gap={1} vAlign="center">
          <span style={{ width: 28, height: 3, borderRadius: 999, background: 'var(--color-accent)' }} />
          <span style={{ width: 28, height: 3, borderRadius: 999, background: 'var(--color-accent)' }} />
          <span style={{ width: 28, height: 3, borderRadius: 999, background: 'var(--color-border-emphasized)' }} />
          <StackItem size="fill" />
          <Meta>step 2 of 3</Meta>
        </HStack>
      </VStack>

      <VStack gap={2} style={{ padding: '26px 20px 0', flexShrink: 0 }}>
        <Mark size={44} />
        <VStack gap={1.5}>
          <Text type="display-3" color="primary">
            <span style={{ fontSize: 28, fontWeight: 600, letterSpacing: '-0.025em', lineHeight: 1.2 }}>
              Turn the module on
            </span>
          </Text>
          <Text type="body" size="sm" color="secondary">
            <span style={{ lineHeight: 1.5 }}>
              Clipdeck catches copies inside <code style={{ fontFamily: 'var(--font-family-code)' }}>system_server</code>.
              Enable the module and tick <strong>System Framework</strong> in its scope, then reboot once.
            </span>
          </Text>
        </VStack>
      </VStack>

      <VStack gap={2} style={{ padding: '18px 20px 0', flexShrink: 0 }}>
        <StatusCard
          title="What we can see"
          rows={[
            { label: 'Root access', detail: 'granted', tone: 'ok' },
            { label: 'Zygisk', detail: 'running', tone: 'ok' },
            { label: 'LSPosed module', detail: 'not enabled yet', tone: 'warn' },
            { label: 'Scope: System Framework', detail: 'missing', tone: 'bad' },
          ]}
        />

        <VStack
          gap={1.5}
          style={{
            padding: '12px 14px',
            borderRadius: 12,
            background: 'var(--color-accent-muted)',
            border: '1px solid var(--color-border)',
          }}
        >
          <HStack gap={2} vAlign="center">
            <Glyph icon="warning" size={15} color="var(--color-icon-accent)" />
            <Text type="body" size="base" weight="medium" color="primary">
              Open LSPosed → Modules → Clipdeck
            </Text>
          </HStack>
          <Meta>Enable it, then tick System Framework. One reboot and it sticks.</Meta>
        </VStack>

        <VStack gap={1.5} style={{ paddingTop: 4 }}>
          <SectionLabel>After the reboot</SectionLabel>
          {[
            ['Copies are caught instantly', 'inside system_server, before the check'],
            ['No polling, no service', 'zero idle battery'],
            ['Nothing leaves the phone', 'no network permission at all'],
          ].map(([title, detail]) => (
            <HStack key={title} gap={2} vAlign="center">
              <Glyph icon="check" size={14} color="var(--color-icon-accent)" weight={600} />
              <StackItem size="fill">
                <VStack gap={0}>
                  <Text type="body" size="sm" color="primary">
                    {title}
                  </Text>
                  <Meta>{detail}</Meta>
                </VStack>
              </StackItem>
            </HStack>
          ))}
        </VStack>
      </VStack>

      <StackItem size="fill" />

      <VStack gap={2} style={{ padding: '0 20px', flexShrink: 0 }}>
        <Button label="I've done it - check again" variant="primary" width="100%" />
        <Button label="Test capture later" variant="ghost" width="100%" />
      </VStack>
      <VStack style={{ height: 8, flexShrink: 0 }} />
      <HomeBar />
    </>
  );
}

/* --------------------------------------------------------------- quick sheet */

export function QuickSheetScreen() {
  return (
    <>
      <StatusBar />
      {/* the app underneath, dimmed */}
      <VStack gap={2} style={{ flexGrow: 1, padding: '10px 16px', opacity: 0.3, overflow: 'hidden' }}>
        <HStack gap={2} vAlign="center">
          <VStack style={{ width: 26, height: 26, borderRadius: 999, background: 'var(--color-border-emphasized)' }} />
          <VStack gap={1} style={{ flexGrow: 1 }}>
            <span style={{ height: 8, width: '55%', borderRadius: 4, background: 'var(--color-border-emphasized)' }} />
            <span style={{ height: 8, width: '30%', borderRadius: 4, background: 'var(--color-background-muted)' }} />
          </VStack>
        </HStack>
        {[100, 92, 76, 100, 64, 88, 100, 54].map((w, i) => (
          <span
            key={i}
            style={{ height: 10, width: `${w}%`, borderRadius: 4, background: 'var(--color-border-emphasized)' }}
          />
        ))}
      </VStack>

      {/* bubble, snapped to the right edge */}
      <VStack
        hAlign="center"
        vAlign="center"
        style={{
          position: 'absolute',
          right: -8,
          top: 300,
          width: 52,
          height: 52,
          borderRadius: 999,
          background: 'var(--color-background-popover)',
          border: '2px solid var(--color-accent)',
          boxShadow: 'var(--shadow-high)',
        }}
      >
        <MarkFlat size={22} />
      </VStack>

      {/* quick sheet */}
      <VStack
        gap={0}
        style={{
          position: 'absolute',
          left: 0,
          right: 0,
          bottom: 0,
          top: 366,
          background: 'var(--color-background-muted)',
          borderTopLeftRadius: 28,
          borderTopRightRadius: 28,
          borderTop: '1px solid var(--color-border-emphasized)',
          boxShadow: 'var(--shadow-high)',
          padding: '0 16px',
        }}
      >
        <VStack hAlign="center" style={{ padding: '10px 0 10px', flexShrink: 0 }}>
          <span style={{ width: 36, height: 4, borderRadius: 999, background: 'var(--color-border-emphasized)' }} />
        </VStack>
        <HStack hAlign="between" vAlign="center" style={{ paddingBottom: 10, flexShrink: 0 }}>
          <Text type="body" size="sm" weight="semibold" color="primary">
            Recent clips
          </Text>
          <HStack gap={1} vAlign="center">
            <Meta>tap = paste</Meta>
            <Glyph icon="edit" size={13} color="var(--color-icon-secondary)" />
          </HStack>
        </HStack>

        <VStack gap={1.5} style={{ overflow: 'hidden' }}>
          {CLIPS.slice(0, 4).map((clip, i) => (
            <ClipRow key={clip.title} {...clip} isSelected={i === 0} />
          ))}
        </VStack>

        <StackItem size="fill" />
        <HStack gap={2} vAlign="center" style={{ padding: '10px 0 6px', flexShrink: 0 }}>
          <Glyph icon="add" size={14} color="var(--color-icon-secondary)" />
          <Meta>Open Clipdeck · 1,284 clips</Meta>
          <StackItem size="fill" />
          <Meta>⌘ 279</Meta>
        </HStack>
      </VStack>
      <HomeBar />
    </>
  );
}

/* ------------------------------------------------------------------- states */

export function StatesScreen() {
  return (
    <>
      <StatusBar />
      <VStack gap={0} style={{ flexShrink: 0, padding: '2px 16px 12px' }}>
        <Text type="display-3" color="primary">
          <span style={{ fontSize: 26, fontWeight: 600, letterSpacing: '-0.02em' }}>States</span>
        </Text>
        <Meta>empty · paused · error · loading</Meta>
      </VStack>

      <VStack gap={2.5} style={{ flexGrow: 1, padding: '0 16px', overflow: 'hidden' }}>
        {/* paused banner */}
        <HStack
          gap={2}
          vAlign="center"
          style={{
            padding: '10px 12px',
            borderRadius: 12,
            background: 'var(--color-background-card)',
            border: '1px solid var(--color-border)',
            borderLeft: '3px solid var(--color-text-warning)',
          }}
        >
          <Glyph icon="warning" size={16} color="var(--color-text-warning)" />
          <StackItem size="fill">
            <VStack gap={0.5}>
              <Text type="body" size="base" weight="medium" color="primary">
                Capture paused
              </Text>
              <Meta>Disabled in LSPosed · 14m</Meta>
            </VStack>
          </StackItem>
          <Text type="label" size="xsm" weight="semibold" color="accent">
            Fix
          </Text>
        </HStack>

        {/* error */}
        <HStack
          gap={2}
          vAlign="center"
          style={{
            padding: '10px 12px',
            borderRadius: 12,
            background: 'var(--color-background-card)',
            border: '1px solid var(--color-border)',
            borderLeft: '3px solid var(--color-text-error)',
          }}
        >
          <Glyph icon="close" size={16} color="var(--color-text-error)" />
          <StackItem size="fill">
            <VStack gap={0.5}>
              <Text type="body" size="base" weight="medium" color="primary">
                2 clips could not be read
              </Text>
              <Meta>URI grant revoked</Meta>
            </VStack>
          </StackItem>
          <Text type="label" size="xsm" weight="semibold" color="accent">
            Retry
          </Text>
        </HStack>

        {/* empty */}
        <VStack
          hAlign="center"
          gap={2}
          style={{
            padding: '24px 20px',
            borderRadius: 12,
            border: '1px dashed var(--color-border-emphasized)',
          }}
        >
          <span style={{ opacity: 0.12 }}>
            <Mark size={56} />
          </span>
          <VStack gap={1} hAlign="center">
            <Text type="body" size="sm" weight="semibold" color="primary">
              Nothing here yet
            </Text>
            <Text type="body" size="xsm" color="secondary">
              <span style={{ textAlign: 'center', display: 'block', maxWidth: 220, lineHeight: 1.5 }}>
                Copy something in any app and it lands here in under 200 ms.
              </span>
            </Text>
          </VStack>
          <Button label="Run a test copy" variant="secondary" size="sm" />
        </VStack>

        {/* loading skeleton */}
        <VStack gap={1.5}>
          {[100, 82].map((w, i) => (
            <VStack
              key={i}
              gap={1.5}
              style={{
                padding: '10px 12px',
                borderRadius: 12,
                background: 'var(--color-background-card)',
                border: '1px solid var(--color-border)',
              }}
            >
              <span style={{ height: 9, width: `${w}%`, borderRadius: 4, background: 'var(--color-border-emphasized)', opacity: 0.5 }} />
              <span style={{ height: 7, width: '42%', borderRadius: 4, background: 'var(--color-background-muted)', opacity: 0.7 }} />
            </VStack>
          ))}
        </VStack>
      </VStack>

      <Divider />
      <VStack style={{ padding: '8px 16px', flexShrink: 0 }}>
        <Meta>skeletons, never spinners</Meta>
      </VStack>
      <HomeBar />
    </>
  );
}
