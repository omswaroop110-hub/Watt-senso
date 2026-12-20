---
name: "WattSense"
description: "Warm, precision-crafted design system for an all-around energy waste detection platform serving homes, commercial buildings, and industrial facilities."
---

## Overview

WattSense is an energy waste detection and savings platform built for facility managers, homeowners, and plant operators who need clear answers on where power is being lost and how much it costs. The visual language pairs a warm stone-and-cream canvas with terracotta action accents and sage efficiency indicators, trading cold, dark-mode "cyber" clichés for an approachable, trustworthy editorial-utility aesthetic. Information breathes with generous gutters, crisp hairline dividers, and tabular telemetry figures so anomalies stand out immediately without visual clutter.

## Colors

The palette anchors on a warm cream surface (`#FCF9F4`) with deep terracotta (`#932C17` / `#B4432C`) for primary actions and active waste highlights, balanced by a calm sage green (`#276958`) for verified savings and healthy load states. Semantic warning and error hues are reserved strictly for anomaly severity and waste alerts.

- **Primary (Terracotta):** Signals primary actions, active waste spikes, and key interactive controls.
- **Secondary (Sage):** Represents energy saved, efficient baselines, and resolved optimizations.
- **Tertiary (Slate Teal):** Used for secondary telemetry series, HVAC/grid comparison lines, and informational callouts.
- **Warning (Amber):** Reserved for moderate-priority drift and off-hours idle draw notices.

```yaml
colors:
  warning: "#9A4D00"
  on-warning: "#FFFFFF"
  warning-container: "#FFE8CC"
  on-warning-container: "#5C2D00"
  success: "#276958"
  on-success: "#FFFFFF"
  success-container: "#AEF0DA"
  on-success-container: "#00382C"
  light:
    primary: "#932C17"
    on-primary: "#FFFFFF"
    primary-container: "#B4432C"
    on-primary-container: "#FFE2DC"
    secondary: "#276958"
    on-secondary: "#FFFFFF"
    secondary-container: "#AEF0DA"
    on-secondary-container: "#00382C"
    tertiary: "#005869"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#007288"
    on-tertiary-container: "#C1EFFF"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#FCF9F4"
    on-background: "#1C1C19"
    surface: "#FCF9F4"
    surface-dim: "#DCDAD5"
    surface-bright: "#FCF9F4"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F6F3EE"
    surface-container: "#F0EDE9"
    surface-container-high: "#EBE8E3"
    surface-container-highest: "#E5E2DD"
    on-surface: "#1C1C19"
    surface-variant: "#FCDBD5"
    on-surface-variant: "#58423D"
    outline: "#8B716C"
    outline-variant: "#DFC0B9"
    inverse-surface: "#31302D"
    inverse-on-surface: "#F3F0EB"
    inverse-primary: "#FFB4A4"
    shadow: "#000000"
    scrim: "#000000"
  dark:
    primary: "#FFB4A4"
    on-primary: "#640D00"
    primary-container: "#B4432C"
    on-primary-container: "#FFE2DC"
    secondary: "#92D3BF"
    on-secondary: "#00382C"
    secondary-container: "#035141"
    on-secondary-container: "#81C2AE"
    tertiary: "#80D2EB"
    on-tertiary: "#003641"
    tertiary-container: "#007288"
    on-tertiary-container: "#C1EFFF"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#131411"
    on-background: "#E5E2DD"
    surface: "#131411"
    surface-dim: "#131411"
    surface-bright: "#3A3936"
    surface-container-lowest: "#0E0E0C"
    surface-container-low: "#1C1C19"
    surface-container: "#20201D"
    surface-container-high: "#2A2A27"
    surface-container-highest: "#353532"
    on-surface: "#E5E2DD"
    surface-variant: "#58423D"
    on-surface-variant: "#DFC0B9"
    outline: "#A68A85"
    outline-variant: "#58423D"
    inverse-surface: "#E5E2DD"
    inverse-on-surface: "#31302D"
    inverse-primary: "#A73923"
    shadow: "#000000"
    scrim: "#000000"
```

## Typography

WattSense pairs **Red Hat Text** for geometric, approachable headlines with **Instrument Sans** for clean interface copy and **Source Code Pro** for kilowatt-hour readings, timestamps, and dollar figures. Every metric uses `tabular-nums` so live readings never jitter horizontally.

```yaml
typography:
  display-lg:
    fontFamily: "Red Hat Text"
    fontSize: 48px
    fontWeight: 700
    lineHeight: 54px
    letterSpacing: -0.75px
  display-lg-mobile:
    fontFamily: "Red Hat Text"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 38px
    letterSpacing: -0.5px
  display-md:
    fontFamily: "Red Hat Text"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 42px
    letterSpacing: -0.5px
  display-md-mobile:
    fontFamily: "Red Hat Text"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Red Hat Text"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Red Hat Text"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: -0.15px
  title-lg:
    fontFamily: "Red Hat Text"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 21px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Instrument Sans"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 19px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-lg:
    fontFamily: "Source Code Pro"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 30px
    letterSpacing: -0.25px
  mono-md:
    fontFamily: "Source Code Pro"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
  mono-sm:
    fontFamily: "Source Code Pro"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0px
```

## Layout & Spacing

Desktop screens use a centered max-width container (`1280px`) with a 12-column fluid CSS Grid, `24px`–`32px` gutters, and generous `48px` vertical section rhythm. On smaller viewports (`< 768px`), multi-column grids collapse cleanly to single-column stacks with `16px` page margins. A 4px/8px base unit governs all internal component padding and page-level spacing.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 48px
  page-margin: 32px
```

## Elevation & Depth

WattSense uses **Tonal Layers** paired with **Low-Contrast Hairline Outlines** (`1px` `outline-variant`) rather than heavy drop shadows. Primary cards sit on `surface-container-lowest` (`#FFFFFF`) over the warm `surface` (`#FCF9F4`) canvas, while nested summary bands use `surface-container-low` (`#F6F3EE`) to separate data groups without heavy box borders.

## Shapes

Soft Precision geometry keeps technical telemetry approachable: cards use `12px` (`rounded-md`) corners, buttons and inputs use `8px` (`rounded`), and status badges or filter pills use `9999px` (`rounded-full`).

```yaml
rounded:
  sm: 4px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Interactions are crisp and immediate. Hover and focus transitions resolve in `120ms`, while disclosure drawers and alert detail panels enter in `220ms` with a smooth deceleration curve. Telemetry indicators do not pulse or loop decoratively.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Direct, practical, and encouraging. Say "HVAC Unit 3 drew 4.2 kW overnight while the building was empty — est. $18.40 wasted," never "Synergistic anomaly detected in zone 3."
- **Capitalisation:** Sentence case across all headings, navigation tabs, buttons, and table headers.
- **Terminology:** Use "Waste" for avoidable consumption, "Baseline" for expected normal draw, "Zone" for a monitored area or circuit, and "Site" for a home, office, or plant.
- **Button and action labels:** Action-oriented verb phrases (`Export PDF Report`, `Isolate Circuit`, `Acknowledge Alert`, `Start Free Audit`).
- **Numbers, dates, and units:** Always include units (`kW`, `kWh`, `$/mo`, `%`). Format currency with two decimals on line items (`$18.40`) and whole dollars on big KPIs (`$1,240`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Table** → `@components/table.html` — `table-standard`, `table-interactive`, `table-selectable`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
