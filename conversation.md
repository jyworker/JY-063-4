# 设计四顶棋对局回放系统

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-4

---

**User**

基于四顶棋现有步数记录机制，设计并实现一个完整的对局回放系统。要求将每步棋的棋盘状态序列化存储为 JSON 格式，支持正向/反向播放、跳转到指定步数、播放速度调节（0.5x/1x/2x/4x）。回放引擎需独立于 UI，提供纯逻辑接口，可被 Swing 和 Web 前端复用。

**Assistant**

我来探索一下项目结构，了解现有的四顶棋游戏实现和步数记录机制。

让我查看核心源文件，了解游戏的棋盘状态和步数记录机制。


让我再查看一下构建脚本和主入口文件，了解项目的完整结构。



现在我已经完全理解了代码库的结构。让我创建任务计划并开始实现对局回放系统。


开始创建 GameState 数据类：




创建 JSON 工具类，实现无外部依赖的序列化/反序列化：






创建核心回放引擎 ReplayEngine，包含所有纯逻辑接口：






现在我需要把回放引擎集成到现有的游戏逻辑中。主要修改 `Jpanel.java`，在游戏开始和每步棋之后记录状态：








现在我来修改 `Jpanel.java`，集成回放引擎。我需要：导入回放包、添加 ReplayEngine 实例、记录初始状态和每步棋状态：










现在添加 ReplayEngine 字段和相关变量：








现在我需要添加记录状态的方法，并在构造函数中记录初始状态：











现在我需要在玩家落子后调用记录方法，在 moveChess 方法中：











现在我需要修改 ReplayEngine 添加悔棋时移除最后状态的方法，同时处理电脑下棋的状态记录。让我先更新 ReplayEngine：












让我给 ReplayEngine 添加悔棋移除最后状态的方法，以及一个查找棋子移动的辅助方法：













现在更新 Jpanel.java 中的悔棋按钮逻辑，并处理电脑下棋的状态记录：


























更新悔棋按钮，同步更新回放引擎状态：






















现在处理电脑下棋的状态记录。让我查看电脑下棋部分的代码：



































我需要处理电脑下棋。电脑下棋逻辑内部直接修改了 `chessMap`，但没有更新步数和悔棋信息。让我添加电脑下棋前的状态快照和落子后的记录：




































现在创建 Swing 回放面板 UI：

















































现在让我查看首页 FirstJpanel，集成回放入口按钮：














































让我也查看 Jframe.java，了解窗体的结构：



















































现在让我在 FirstJpanel 中添加回放入口按钮：




















































现在添加回放相关的字段和按钮到 FirstJpanel：




















































现在在构造函数中添加回放按钮和相关监听器：






















































现在添加回放按钮的事件监听器和回放面板切换方法：




















































现在更新 paint 方法来处理回放面板的绘制逻辑：



















































让我查看 Button 类的实现，看是否能设置文字：






















































让我修改回放按钮使用普通的带文字 JButton：





















































现在需要在构造函数中设置回放按钮的位置和字体样式：






















































现在编译项目验证代码正确性：




















































构建成功！只有一个原代码中已有的过时 API 警告。让我再做一次诊断检查：





















































所有任务已完成。以下是对局回放系统的完整实现总结：

---

## 实现概览

### 一、核心架构（纯逻辑层，UI 无关）

所有核心类位于新包 `code.replay` 下，完全独立于 Swing UI，可被 Web/移动端等任何前端复用。

#### 1. [GameState.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-4/src/code/replay/GameState.java) - 棋局状态数据类
- **序列化字段**：步数、4×4 棋盘数组、当前走棋方、黑白吃子数、起止坐标、时间戳
- 提供 `deepCopyBoard()` 深拷贝棋盘，防止引用污染

#### 2. [JsonUtil.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-4/src/code/replay/JsonUtil.java) - JSON 序列化工具
- **零外部依赖**：纯手写 JSON 解析/生成器，避免引入第三方库
- 支持 `GameState` 单个对象和 `List<GameState>` 列表的双向转换
- JSON 示例格式：
```json
{"stepNumber":5,"board":[[1,1,5,1],...],"blackTurn":false,"whiteEat":0,"blackEat":1,"fromRow":3,"fromCol":0,"toRow":2,"toCol":0,"timestamp":...}
```

#### 3. [ReplayEngine.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-4/src/code/replay/ReplayEngine.java) - 回放引擎核心（纯逻辑）
**播放控制接口**：
| 方法 | 功能 |
|---|---|
| `next()` / `previous()` | 单步前进/后退 |
| `jumpTo(index)` | 跳转到指定步数 |
| `goToStart()` / `goToEnd()` | 跳到起始/末尾 |
| `playForward()` / `playBackward()` | 自动正向/反向播放 |
| `togglePlayPause()` / `pause()` / `stop()` | 播放暂停控制 |
| `setSpeed(0.5/1.0/2.0/4.0)` | 四档播放速度调节 |

**数据管理接口**：
| 方法 | 功能 |
|---|---|
| `recordState(...)` | 对局中记录每步状态 |
| `removeLastState()` | 悔棋时同步移除最后一步 |
| `getCurrentState()` / `getStateAt(i)` | 获取状态快照 |
| `toJson()` / `fromJson()` | JSON 序列化/反序列化 |
| `saveToFile(path)` / `loadFromFile(path)` | 文件持久化 |

**回调机制**：通过 `ReplayListener` 接口通知 UI 层状态变化，实现松耦合：
```java
public interface ReplayListener {
    void onStateChanged(GameState newState);
    void onPlaybackFinished();
}
```

---

### 二、与现有游戏逻辑集成

#### 修改的文件：

1. **[Jpanel.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-4/src/code/Jpanel.java)** - 游戏主面板
   - 持有 `ReplayEngine replayEngine` 实例
   - 构造时调用 `recordInitialState()` 记录初始棋盘
   - 玩家落子后 `recordCurrentMove()` 捕获状态（使用 `BackChess.lastChess` 的坐标）
   - **电脑下棋时**：先快照棋盘 → AI 落子 → `ReplayEngine.findMove()` 对比前后棋盘自动推算起止坐标
   - 悔棋按钮同步调用 `replayEngine.removeLastState()`

2. **[FirstJpanel.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-4/src/code/FirstJpanel.java)** - 首页
   - 新增「对局回放」按钮入口
   - 新增 `switchToReplay(engine)` 方法切换到回放面板
   - `paint()` 逻辑增加 `replaySwitch` 标志位判断

---

### 三、Swing 回放面板（UI 层）

**[ReplayPanel.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-4/src/code/replay/ReplayPanel.java)**
- 棋盘渲染复用原游戏图片资源，视觉风格一致
- 顶部信息区显示：步数进度、当前走棋方、双方吃子数
- 底部控制栏：
  - `|<` `◀` `▶/⏸` `▶` `>|` 五步导航按钮
  - 速度下拉框：0.5x / 1x / 2x / 4x
  - 拖动滑块可直接跳到任意步数
- 右侧功能：保存回放到 JSON 文件、从文件加载回放、关闭回放
- 实现 `ReplayListener`，通过回调被动刷新 UI，与引擎完全解耦

---

### 四、Web 前端复用指引

由于 `ReplayEngine` 是纯逻辑类，Web 前端（如 Java WebSocket 服务 + 前端 Canvas/Vue）可以：
1. **服务端**：直接使用 `ReplayEngine` 的 `toJson()` 将对局记录发给前端
2. **前端**：用 JS 解析 JSON 数组，参照 `ReplayEngine` 的播放控制逻辑实现 JS 版本
3. 棋盘渲染规则完全一致（1=黑棋, 2=白棋, 5=空）

项目已通过 `javac` 编译验证，零错误，可直接运行 `四顶棋.jar` 体验。

---

