# LayerForge

**多层空间辅助模组** / Multi-Layer Space Utility Mod

为 Minecraft 红石电路设计而生的多层空间管理模组：在同一坐标叠加多个独立的虚拟层，彻底解决红石装置中方块位置互相挤占的问题。

A Minecraft Forge mod for redstone circuit design: stack multiple independent virtual layers at the same coordinates, solving the problem of block placement conflicts in redstone builds.

- **Minecraft**: 1.20.1
- **Forge**: 47.x
- **License**: MIT

---

## 核心特性

### 多层空间系统
- 以主世界为第 0 层，最多叠加 16 个独立的虚空维度层（`layerforge:layer_dim_0` ~ `layer_dim_15`）
- 每层拥有完全独立的方块空间，`[` / `]` 快速切层，玩家在相同坐标间无缝穿梭
- 非基础层自动启用飞行辅助，兼容喷气背包、鞘翅等其他飞行模组

### 共享区域
- 框选一块区域设为共享区域，区域内方块在所有参与的层之间实时同步
- 放置、破坏、活塞推动等方块变更自动同步到其他层，并正确更新周围方块（形状更新 / 邻居更新）
- 区域可视化渲染，选择模式下左键可取消部分区域

### 跨维度传送带
- `维度传送带`：普通传送带推动物品（Shift+右键旋转方向）
- 放置在共享区域内时，物品会自动传送到其他层的相同位置
- 传输基于实体持久化标记防循环，杜绝物品复制爆炸

### 胶水组
- 类似机械动力（Create）的超级胶水：将多个方块绑定为组，活塞推动时整组移动
- 左键添加、右键移除、`V` 完成当前组

### 工作流 UI
- `K` 打开工作流式管理界面，拖拽连线管理空间与层
- 层锁定、激活、重命名等操作可视化完成

## 快捷键

| 按键 | 功能 |
|------|------|
| `K` | 打开空间管理器（工作流界面） |
| `G` | 切换坐标选择模式（左键设点 1，右键设点 2） |
| `H` | 切换区域编辑模式（管理共享区域） |
| `B` | 切换胶水绑定模式（左键添加，右键移除） |
| `V` | 完成当前胶水组 |
| `[` / `]` | 切换到上一层 / 下一层 |
| `N` | 清除当前选择 |
| `P` | 切换飞行（非基础层） |
| `J` | 锁定 / 解锁当前层 |

## 安装

1. 安装 [Minecraft Forge 1.20.1](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html)（47.x）
2. 将 `layerforge-x.x.x.jar` 放入 `.minecraft/mods/`
3. 启动游戏

## 从源码构建

```bash
git clone https://github.com/layerforge/layerforge.git
cd layerforge
./gradlew build
# 产物位于 build/libs/layerforge-<version>.jar（已自动重混淆为 SRG 名）
```

要求：JDK 17。

## 项目结构

```
src/main/java/com/layerforge/layerspace/
├── LayerForgeMod.java          # 模组入口
├── block/                      # 维度传送带方块与方块实体
├── client/                     # 客户端：按键、HUD、渲染、界面
│   ├── render/                 # 共享区域可视化渲染
│   └── screen/                 # 工作流 / 共享方块管理界面
├── config/                     # 配置
├── data/                       # 核心数据层
│   ├── LayerSpaceManager.java  # 层空间管理器（存档持久化）
│   ├── LayerDimensionManager.java  # 维度映射与跨层方块同步
│   ├── SharedRegion.java       # 共享区域定义
│   └── ChunkLoadManager.java   # 共享区域区块常驻加载
├── event/                      # Forge 事件（放置/破坏/邻居更新/活塞）
├── flight/                     # 飞行管理
├── network/                    # 网络包
├── registry/                   # 注册（方块 / 方块实体 / 物品）
└── transport/                  # 跨维度物品传输
```

## 版本历史

### 1.2.1
- 修复：下界 / 末地等其他维度被误判为第 0 层，导致层锁定与共享区域逻辑错误干扰这些维度
- 修复：跨维度物品传输循环复制（物品指数级爆炸），改用实体持久化标记防止镜像物品被反复传输
- 修复：传送带物品同步的邻近检测误判（物品凭空消失或复制），统一为与全局传输一致的移动语义
- 加固：方块同步防回声窗口从 2 tick 提升到 6 tick，缓解红石装置（活塞/侦测器）同步回写导致的活塞"不回弹"问题
- 补全：区域编辑模式按键的中英文翻译

### 1.2.0
- 新增：维度传送带（跨维度物品传输）
- 新增：共享区域可视化渲染
- 新增：选择模式左键取消区域
- 新增：胶水组（参考机械动力）
- 修复：共享方块更新不传播到周围方块
- 修复：粘性活塞跨层同步
- 修复：快捷键与原版冲突

## License

[MIT](LICENSE)
