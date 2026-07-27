# Ranks

## Overview

Coda Ranks provides a complete rank management system with inheritance, temporary ranks, and persistent JSON storage.

## Rank Data Model

Each rank has:

| Field | Type | Description |
|-------|------|-------------|
| `id` | String | Lowercase identifier (e.g., `moderator`) |
| `displayName` | String | Human-readable name (e.g., `Moderator`) |
| `prefix` | String | Chat prefix (e.g., `[MOD]`) |
| `suffix` | String | Chat suffix |
| `color` | String | Hex color code (e.g., `#65D66E`) |
| `weight` | int | Priority for display ordering (higher = more important) |
| `parents` | List<String> | Parent rank IDs for inheritance |
| `permissions` | List<String> | Permission nodes (supports `-` prefix for denial) |

## Rank ID Rules

- Must be lowercase
- Can contain letters, digits, dashes, underscores
- Must start with a letter
- Pattern: `^[a-z][a-z0-9_-]*$`

Valid: `moderator`, `super-mod`, `rank_123`, `vip`
Invalid: `Moderator`, `mod rank`, `123rank`, `mod@rank`

## Inheritance

Ranks can inherit permissions from parent ranks:

```json
{
  "id": "moderator",
  "parents": ["member"]
}
```

The moderator rank inherits all permissions from the member rank, plus its own.

### Circular Inheritance Prevention

The system detects and prevents circular inheritance chains before saving:

- `a -> b -> c -> a` — detected as circular
- `a -> a` — detected as self-inheritance

Error message example:
```
Coda found a circular inheritance loop. moderator cannot inherit from itself.
```

## Temporary Ranks

Temporary ranks have an expiration timestamp and are automatically cleaned up:

- Stored in `temporary-ranks.json`
- Survive server restarts
- Expired ranks are removed on startup and can be cleaned manually
- Duration format: ISO-8601 (e.g., `1h`, `30m`, `7d`)

## User Rank Assignment

Each player can have:

- **One primary rank** — used for display (prefix, color)
- **Multiple additional ranks** — contribute permissions

### Primary Rank Selection

The primary rank is:
1. The explicitly set rank, or
2. The first additional rank if no primary is set, or
3. `null` if the player has no ranks

## Permission Integration

Rank permissions are checked through the `PermissionService`:

- Ranks provide permission nodes via the `permissions` list
- Negated permissions (`-node`) explicitly deny access
- Wildcards (`coda.admin.*`) grant broad access
- Exact nodes take precedence over wildcards
- Negated nodes take precedence over everything

## Commands

```
/rank list                                    — List all ranks
/rank create <id>                             — Create a new rank
/rank delete <id>                             — Delete a rank
/rank info <id>                               — Show rank details
/rank prefix <id> <prefix>                    — Set rank prefix
/rank suffix <id> <suffix>                    — Set rank suffix
/rank color <id> <color>                      — Set rank color
/rank weight <id> <number>                    — Set rank weight
/rank parent add <rank> <parent>              — Add parent rank
/rank parent remove <rank> <parent>           — Remove parent rank
/rank permission add <rank> <node>            — Add permission
/rank permission deny <rank> <node>           — Deny permission
/rank permission remove <rank> <node>         — Remove permission
/rank user set <player> <rank>                — Set primary rank
/rank user add <player> <rank>                — Add additional rank
/rank user remove <player> <rank>             — Remove rank
/rank user temporary <player> <rank> <time>   — Add temporary rank
/rank reload                                  — Reload from disk
```

## Storage

Rank data is stored in `mods/Coda/ranks/`:

```
ranks/
├── ranks.json              — All rank definitions
├── users.json              — Player rank assignments
└── temporary-ranks.json    — Temporary rank expirations
```

### Example ranks.json

```json
{
  "member": {
    "id": "member",
    "displayName": "Member",
    "prefix": "",
    "suffix": "",
    "color": "#AAAAAA",
    "weight": 0,
    "parents": [],
    "permissions": []
  },
  "moderator": {
    "id": "moderator",
    "displayName": "Moderator",
    "prefix": "[MOD]",
    "suffix": "",
    "color": "#65D66E",
    "weight": 50,
    "parents": ["member"],
    "permissions": [
      "coda.moderation.kick",
      "coda.moderation.mute",
      "-coda.ranks.delete"
    ]
  }
}
```

## API Usage

```java
RankService ranks = CodaAPI.getInstance()
    .getServiceRegistry()
    .requireService(RankService.class);

// Get all ranks
List<RankInfo> allRanks = ranks.getAllRanks();

// Get a specific rank
Optional<RankInfo> mod = ranks.getRank("moderator");

// Get player's ranks
List<RankInfo> playerRanks = ranks.getPlayerRanks(playerUuid);

// Get primary rank
Optional<RankInfo> primary = ranks.getPrimaryRank(playerUuid);

// Check for circular inheritance
boolean wouldLoop = ranks.wouldCreateCircularInheritance("a", "b");

// Validate rank ID
boolean valid = ranks.isValidRankId("moderator");
```