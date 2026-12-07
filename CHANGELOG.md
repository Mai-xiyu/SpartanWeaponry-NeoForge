# Changelog

## [1.0.9] - 2026-12-07 (Minecraft 26.1.2)

- Align gameplay and API 15 with the 1.21.1 baseline: crossbow ammunition and piercing, throwing-weapon recovery, quiver validation, sweeping, Shield Breach, enchantment rules and mob equipment.
- Add registered `Item.Properties` factory overloads, weapon classifications, material builders and grouped data tags; retain deprecated legacy factory signatures with migration errors.
- Restore server/client data generation, villager trades, head-drop modifiers, JEI, Curios quivers and Shoulder Surfing integration using 26.1 APIs.
- Declare and repair Mixins using non-obfuscated 26.1 names. Fix projectile persistence against the native pickup field, including older saves containing only custom projectile data.
- Restore throwing poses with the renamed trident animation, require Infinity for infinite bolts, and repair quiver screens, slot sprites and HUD text for the 26.1 renderer.
- Default weapon oil, two-handed traits and dagger throwing-enchantment acquisition to disabled; preserve existing coating and item data. Crossbows use bolts by default.
- Quiver protocol is now **2**: update both client and server. Existing registry IDs, persistence keys and flat tag aliases remain supported.

## [1.0.7] - 2026-03-17

### Fixed
- **Dimension Portal Crash**: Fixed `IllegalStateException: Cannot encode empty ItemStack` crash when any projectile entity (arrows, throwing weapons, bolts) enters a dimension portal (Nether, End, Aether, etc.). Root cause: `AbstractArrow.addAdditionalSaveData()` would call `save()` on an empty pickup ItemStack during dimension transitions.
- **维度传送门崩溃**: 修复了任何投射物实体（箭矢、投掷武器、弩箭）进入维度传送门（下界、末地、天境等）时 `IllegalStateException: Cannot encode empty ItemStack` 崩溃。根本原因：`AbstractArrow.addAdditionalSaveData()` 在维度转换时对空的 pickup ItemStack 调用 `save()`。
- **Bolt Persistence**: Fixed bolts losing their type (copper, diamond, netherite, etc.) after chunk unload/reload — `DATA_BOLT` was never saved to or loaded from NBT.
- **弩箭持久化**: 修复了弩箭在区块卸载/重载后丢失类型（铜、钻石、下界合金等）的问题 — `DATA_BOLT` 从未写入/读取 NBT。

---
