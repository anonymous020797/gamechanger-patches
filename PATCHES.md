# Patches

> Generated from `patches-list.json` — **v1.0.11** (`main`) · **2 patches** across **2 apps** · back to [README](README.md)

---

## GameChanger (com.gc.teammanager)

**Supported versions:** `2026.49.0.0`

| Patch | Details |
|---|---|
| **God mode** | Ultimate entitlement: forces Premium + subscribed + staff on every team and unlocks all videos, clips, full events, stats, insights, scorekeeping and streaming. Kills every access wall, paywall, green lock and blur — including the audience authorization gates and direct member-flag reads that bypass the wall utility. |

---

## PepPedia (org.peppedia.peppedia)

**Supported versions:** `2.2.0`

| Patch | Details |
|---|---|
| **Premium Unlock** | Ultimate entitlement: fabricates an active Premium subscription (com.peppedia.pro.yearly, PURCHASED, auto-renewing) inside the OpenIAP purchase query callback, so getActiveSubscriptions, getAvailablePurchases and hasActiveSubscriptions all report a paid account. Unlocks unlimited protocols and inventory, the Half-Life Tracker, AI insights, lab uploads/imports, the interaction checker, audit logs and every other premium gate, and fires the unlockAllOnSubscribe server sync with the fabricated token. |

---
