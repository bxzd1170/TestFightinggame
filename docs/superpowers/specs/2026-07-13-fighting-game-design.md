# Fighting Game Design Spec

## Overview

A console-based turn-based text RPG fighting game in Java. Players log in, create a character, distribute attribute points, and fight enemies in turn-based combat with skills, items, and growth systems.

## Architecture

```
src/
├── App.java                    # Entry point
├── domain/
│   ├── User.java               # User entity (login/registration)
│   ├── Player.java             # Player character
│   ├── Enemy.java              # Enemy entity
│   ├── Consumable.java         # Item entity
│   └── Skill.java              # Skill entity
├── service/
│   ├── UserService.java        # Login, register, forgot password
│   ├── GameService.java        # Game loop, enemy spawning, growth
│   ├── CombatService.java      # Battle logic, damage calculation
│   └── FileService.java        # File read/write for persistence
└── ui/
    ├── LoginUI.java            # Login/register/exit menus
    └── GameUI.java             # Game screens, combat display
```

Data flow: User inputs → UI layer → Service layer → Domain objects → UI display

## Domain Model

### User.java
- `String id` — Auto-generated: "heima" + 5 random digits
- `String username` — Unique, 3-16 chars, alphanumeric, not pure digits
- `String password` — 3-8 chars, alphanumeric only
- `boolean status` — true = active, false = locked
- `String phoneNumber` — 11 digits, starts with "1"

### Player.java
- `String name` — From login username
- `int hp, maxHp` — Base 100 + allocated × 10
- `int atk` — Base 10 + allocated × 2
- `int def` — Base 0 + allocated × 1
- `int mp, maxMp` — Blue bar (功能三)
- `int wins` — Victory count
- `ArrayList<Skill> skills` — 3 skills
- `ArrayList<Consumable> backpack` — Items

### Enemy.java
- `String name`
- `int hp, maxHp`
- `int atk, def`
- `Skill skill` — Enemy's special skill
- `boolean defending` — Tank's defense buff

### Skill.java
- `String name`
- `int mpCost` — MP cost (10 for skills)
- `double damageMultiplier` — 1.0 = normal, 1.5/1.8 = skill
- `String description`

### Consumable.java
- `String name` — 桃子, 煎蛋, 花酿鸡, 黑背鲈鱼, 白玉汤
- `int healAmount` — 10, 20, 30, 40, 50

## Login/Registration System

### Main Menu
```
╔═══════════════════════════════════╗
    🎮 欢迎来到文字格斗游戏 🎮
╚═══════════════════════════════════╝
请选择操作：1登录 2注册 3忘记密码 4退出
```

### Registration Flow
1. Enter username → validate (unique, 3-16 chars, alphanumeric, not pure digits)
2. Enter password twice → validate (3-8 chars, alphanumeric, must match)
3. Enter phone number → validate (11 digits, starts with "1")
4. Auto-generate ID ("heima" + 5 random digits)
5. Save to file, return to main menu

### Login Flow
1. Enter username → check exists, check not locked
2. Enter password → check correctness
3. Enter verification code → validate (5 chars: 4 letters + 1 digit)
4. 3 attempts max → lock account on 3rd failure
5. On success → proceed to game

### Forgot Password Flow
1. Enter username → check exists
2. Enter phone number → match against stored
3. Enter new password → save

### Verification Code
Random string, 4 letters (upper/lower) + 1 digit, 5 chars total. Regenerated on each attempt.

## Character Creation System

After login success, the player creates their character:

```
╔══════════════════════════════════════╗
    🎮 zhangsan欢迎来到文字格斗游戏 🎮
╚══════════════════════════════════════╝
创建你的角色:
您的角色名为: zhangsan
请分配属性点 (共20点):
1. 生命值 (每点+10 HP)
2. 攻击力 (每点+2 ATK)
3. 防御力 (每点+1 DEF)
分配点数到 生命值 (剩余点数: 20): 5
分配点数到 攻击力 (剩余点数: 15): 8
分配点数到 防御力 (剩余点数: 7): 7
角色创建成功！
🌟 初始属性: zhangsan [HP: 150/150, ATK: 26, DEF: 7]
🌟 拥有技能: 普通攻击, 强力一击, 生命汲取
```

### Validation
- Each input must be integer, 0 ≤ input ≤ remaining points
- Total allocated must equal exactly 20
- HP = 100 + hpPoints × 10, ATK = 10 + atkPoints × 2, DEF = 0 + defPoints × 1

### Skills Initialized
- 普通攻击: no cost, 100% ATK damage
- 强力一击: 10 HP cost, 180% ATK damage
- 生命汲取: 10 HP cost, recover 0-20 HP

## Combat System

### Battle Start
1. Randomly select an enemy from the pool (4 types)
2. Reset enemy stats, apply scaling: each win increases enemy HP+10, ATK+3, DEF+2
3. Display both sides' status with HP bars

### Turn Flow
```
Player turn → Check enemy HP → Enemy turn → Check player HP → Next round
```

### Player Turn
- Choose: 1. 普通攻击 / 2. 强力一击(10HP) / 3. 生命汲取(10HP) / 4. 使用道具
- Calculate damage: max(1, ATK × multiplier - enemy.DEF)
- Display result, update enemy HP

### Enemy Turn (50% normal / 50% skill)
- 初级战士: 猛击 (150% damage)
- 敏捷刺客: 快速攻击 (2 × 50% damage)
- 重装坦克: 防御姿态 (next turn damage halved) OR normal attack
- 神秘法师: 火球术 (180% damage)

### Damage Formula
- Normal: `damage = max(1, ATK - target.DEF)`
- Skill: `damage = max(1, ATK × multiplier - target.DEF)`

### Battle End
- Victory: recover 20-40 HP, wins++, check growth milestones, ask continue (y/n)
- Defeat: print enemy taunt, game over

### Player Growth
Every 3 wins → HP+30, ATK+5, DEF+3

### Enemy Growth
Each consecutive win → enemy base HP+10, ATK+3, DEF+2

## Item System (功能三)

### Consumable Pool
| Item | Heal |
|------|------|
| 桃子 | +10 HP |
| 煎蛋 | +20 HP |
| 花酿鸡 | +30 HP |
| 黑背鲈鱼 | +40 HP |
| 白玉汤 | +50 HP |

### Rules
- 30% chance to get a random item after each battle victory
- Items go to player's backpack
- During player turn, option 4 = "使用道具" shows backpack contents
- Player selects item → heal HP → item removed from backpack
- If backpack empty, show "背包为空"
- After using item, it's the enemy's turn

### Enemy Taunt
- Each enemy type has a list of taunt lines stored in an array
- When player loses, randomly pick one to display

## Data Persistence

### File: `users.txt` (in project root)
### Format: One user per line, fields separated by `|`
```
heima12345|zhangsan|pass123|true|13800138000
heima67890|lisi|abc456|false|13900139000
```

### Operations
- Register: append new user line
- Login: read all lines, find matching username
- Lock account: update the line's status field to `false`
- Forgot password: update the line's password field

### File I/O
`FileService` handles all file I/O using `BufferedReader`/`BufferedWriter`.

## Complete Game Flow

1. App starts → LoginUI.showMainMenu()
2. User logs in → UserService validates → returns User object
3. Player creates character → allocate 20 points → Player object created
4. Game loop starts:
   - Random enemy selected (scaled by win count)
   - Battle loop: player turn → enemy turn → repeat
   - Battle end: victory → heal + growth check + item drop; defeat → taunt + game over
   - Ask continue? → yes = next battle; no = final stats + exit
