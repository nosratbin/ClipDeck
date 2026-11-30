/**
 * The board: every screen in one wall, at true phone size, for sign-off.
 * Not the app - the Compose build is measured against these frames.
 */

import type { ReactNode } from 'react';
import { HStack } from '@astryxdesign/core/HStack';
import { VStack } from '@astryxdesign/core/VStack';
import { Text } from '@astryxdesign/core/Text';
import { Theme } from '@astryxdesign/core/theme';

import { themes, defaultThemeSlug } from './astryx-themes';
import { Mark } from './mock/Mark';
import {
  DetailSheetScreen,
  HistoryScreen,
  OnboardingScreen,
  PinnedScreen,
  QuickSheetScreen,
  SearchScreen,
  SettingsScreen,
  StatesScreen,
} from './mock/screens';

function Phone({ children }: { children: ReactNode }) {
  return (
    <VStack
      gap={0}
      style={{
        width: 360,
        height: 780,
        flexShrink: 0,
        position: 'relative',
        overflow: 'hidden',
        borderRadius: 38,
        background: 'var(--color-background-body)',
        border: '1px solid var(--color-border-emphasized)',
        boxShadow: 'var(--shadow-high)',
      }}
    >
      {children}
    </VStack>
  );
}

function Frame({
  label,
  note,
  mode,
  children,
}: {
  label: string;
  note: string;
  mode?: 'dark' | 'light';
  children: ReactNode;
}) {
  const phone = <Phone>{children}</Phone>;
  return (
    <VStack gap={3} style={{ width: 360 }}>
      {mode === 'light' ? (
        <Theme theme={themes[defaultThemeSlug]} mode="light">
          {phone}
        </Theme>
      ) : (
        phone
      )}
      <VStack gap={0.5} style={{ paddingLeft: 4 }}>
        <Text type="body" size="sm" weight="semibold" color="primary">
          {label}
        </Text>
        <Text type="code" size="2xs" color="secondary">
          {note}
        </Text>
      </VStack>
    </VStack>
  );
}

function Group({ title, children }: { title: string; children: ReactNode }) {
  return (
    <VStack gap={4}>
      <HStack gap={2} vAlign="center">
        <span style={{ width: 18, height: 2, background: 'var(--color-accent)' }} />
        <Text type="label" size="2xs" weight="semibold" color="secondary">
          <span style={{ letterSpacing: '0.14em', textTransform: 'uppercase' }}>{title}</span>
        </Text>
        <span style={{ flexGrow: 1, height: 1, background: 'var(--color-border)' }} />
      </HStack>
      <HStack gap={5} wrap="wrap" vAlign="start">
        {children}
      </HStack>
    </VStack>
  );
}

export function App() {
  return (
    <VStack gap={8} style={{ padding: '48px 48px 80px', maxWidth: 1720, margin: '0 auto' }}>
      {/* board header */}
      <HStack hAlign="between" vAlign="end" gap={6} wrap="wrap">
        <VStack gap={3}>
          <HStack gap={3} vAlign="center">
            <Mark size={40} />
            <Text type="code" size="2xl" weight="semibold" color="primary">
              clipdeck
            </Text>
          </HStack>
          <VStack gap={1.5} style={{ maxWidth: 560 }}>
            <Text type="display-3" color="primary">
              <span style={{ fontSize: 34, fontWeight: 600, letterSpacing: '-0.03em', lineHeight: 1.15 }}>
                Every clip, kept.
              </span>
            </Text>
            <Text type="body" size="base" color="secondary">
              <span style={{ lineHeight: 1.6 }}>
                Dark by default, light when the room is. One accent is the only signal colour and
                it is rationed: active nav, selected chip, pin, capture-ok. Everything else
                is surface and ink, in both modes.
              </span>
            </Text>
          </VStack>
        </VStack>

        <VStack gap={2} style={{ minWidth: 300 }}>
          {[
            ['Type', 'Inter 400 / 500 / 600'],
            ['Code & meta', 'Google Sans Code'],
            ['Grid', '8 pt · rows 64 dp'],
            ['Radii', '8 chip · 12 row · 28 sheet'],
            ['Motion', 'M3 Expressive, 160-320 ms'],
            ['Modes', 'dark (default) · light'],
            ['Icons', 'Material Symbols Rounded'],
          ].map(([k, v]) => (
            <HStack key={k} hAlign="between" gap={4} style={{ borderBottom: '1px solid var(--color-border)', paddingBottom: 6 }}>
              <Text type="label" size="2xs" weight="semibold" color="secondary">
                <span style={{ letterSpacing: '0.09em', textTransform: 'uppercase' }}>{k}</span>
              </Text>
              <Text type="code" size="2xs" color="primary">
                {v}
              </Text>
            </HStack>
          ))}
        </VStack>
      </HStack>

      <Group title="Core">
        <Frame label="History" note="search · chips · date headers · self-write bump">
          <HistoryScreen />
        </Frame>
        <Frame label="Detail sheet" note="copy · paste · share · pin · delete">
          <DetailSheetScreen />
        </Frame>
        <Frame label="Search" note="FTS4 · 200 ms debounce · mono hits">
          <SearchScreen />
        </Frame>
        <Frame label="Pinned" note="never pruned · survives clear all">
          <PinnedScreen />
        </Frame>
      </Group>

      <Group title="System surfaces">
        <Frame label="Settings" note="status card · capture · retention · storage">
          <SettingsScreen />
        </Frame>
        <Frame label="Onboarding · step 2" note="live status · one action · exact fix">
          <OnboardingScreen />
        </Frame>
        <Frame label="Quick sheet" note="bubble snapped right · tap = paste">
          <QuickSheetScreen />
        </Frame>
        <Frame label="States" note="paused · error · empty · loading">
          <StatesScreen />
        </Frame>
      </Group>

      <Group title="Light theme">
        <Frame label="History · light" note="warm paper · ink text · the accent stays the signal" mode="light">
          <HistoryScreen />
        </Frame>
        <Frame label="Detail sheet · light" note="same geometry, light surface stack" mode="light">
          <DetailSheetScreen />
        </Frame>
        <Frame label="Settings · light" note="status card flips to tinted paper" mode="light">
          <SettingsScreen />
        </Frame>
      </Group>

      <VStack gap={1} style={{ paddingTop: 8, borderTop: '1px solid var(--color-border)' }}>
        <Text type="code" size="2xs" color="secondary">
          clipdeck · mockup v2 · 360 × 780 dp · dark + light · tokens from the clipdeck Astryx theme
        </Text>
        <Text type="code" size="2xs" color="secondary">
          source of truth for visual decisions: docs/DESIGN.md
        </Text>
      </VStack>
    </VStack>
  );
}
