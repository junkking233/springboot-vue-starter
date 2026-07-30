# Goal 任务计划 GoalPlan

本文件保存业务任务、证据、缺陷和阻塞明细。阶段状态的唯一数据源是 `workflow/state.json`；下面的状态区由 `python3 scripts/workflow.py sync` 生成，`index.html` 也读取同一份生成数据。

阶段推进只检查“当前阶段”的门禁。未来阶段的空白或待开始项不参与当前阶段判断；当前阶段可以是 `pending`、`in_progress`、`blocked`、`completed` 或 `not_applicable`。阻塞项必须记录恢复动作，解除后才能恢复推进。

## 1. 当前状态与门禁

<!-- WORKFLOW:GENERATED:START -->

> 本区域由 `workflow/state.json` 通过 `python3 scripts/workflow.py sync` 生成，请勿手工修改。

| 项目 | 内容 |
| --- | --- |
| 项目模式 | `template` |
| 业务名称 | 尚未设置（模板模式） |
| 当前阶段 | 0. 初始化/恢复上下文 |
| 阶段状态 | 待开始 |
| 当前任务 | 模板已就绪；复制为业务项目后执行阶段 0 初始化预检。 |
| 总进度 | 0 / 6 阶段 |
| 最近完成 | 阶段 2 默认 Provider 已切换为 GPT Image；Lovart 原方案作为显式启用的备用 Provider 完整保留。 |
| 下一步 | 复制脚手架到真实业务目录并解除脚手架 Git remote；阶段 2 使用 GPT Image 生成单页设计稿，阶段 3 再同步为 Figma 可编辑 Frame。 |
| 阻塞项 | 暂无 |
| 最后更新 | 2026-07-30 |

### 阶段状态

- [ ] 0. 初始化/恢复上下文 — 待开始：业务克隆完成身份、仓库、数据库、密钥和运行环境隔离。
- [ ] 1. PRD 需求分析 — 待开始：生成 PRD，完成角色、功能和页面 ScopeBudget。
- [ ] 2. GPT Image Prompt 与设计稿 — 待开始：默认用 GPT Image 完成提示词、代表页确认和 P0/P1 单页设计稿；Lovart 保留为禁用的备用方案。
- [ ] 3. Stitch 重建与 Figma 设计确认 — 待开始：重建 Stitch screen，通过 Figma MCP 同步可编辑 Frame，并获得用户设计确认。
- [ ] 4. 基于 Figma 实现功能 — 待开始：逐页读取 Figma Frame，先完成任务拆解与串行/Worktree 模式选择，再实现页面、接口、数据库、状态和联调。
- [ ] 5. 对抗式审查、修复与提交 — 待开始：完成自动检查、权限与数据安全审查、视觉复核和 Git 安全提交。

### 当前阶段门禁

- [ ] `project_identity` 真实业务名称、业务目录和 project.mode=business 已设置（待开始）
- [ ] `git_isolation` 脚手架 Git 关联已移除，当前 remote 不指向脚手架仓库（待开始）
- [ ] `database_isolation` 独立数据库名已设置并完成存在性检查，未静默复用其他项目数据库（待开始）
- [ ] `runtime_isolation` Compose 项目名、Token 密钥、mysql-docker 和 shared-network 预检通过（待开始）

<!-- WORKFLOW:GENERATED:END -->

## 2. ScopeBudget 记录（阶段 1）

本节只在阶段 1 参与门禁。P2 和暂缓功能可以记录，但不得进入首版 GPT Image、Stitch、Figma、API、数据库或代码实现。

| 角色 | P0/P1 核心功能（最多 5 个） | P2/暂缓功能 | 合并/删减说明 | 状态 |
| --- | --- | --- | --- | --- |
|  |  |  |  | 待填写 |

| 端 | P0/P1 页面数 | 合并/删减说明 | 状态 |
| --- | --- | --- | --- |
| Web / 小程序 / APP |  |  | 待填写 |

## 3. 设计能力、配额与确认（阶段 2-3）

阶段 2 默认使用 `imagegen` Skill 的内置 `image_gen`，不要求 `OPENAI_API_KEY`。Lovart 保留为禁用备用方案；只有用户明确要求时才允许启用，并恢复其认证、计费、Project/thread 和 fast 模式记录。

| 阶段 | 服务/Provider | 实际能力标识/版本 | 认证状态 | 配额/计费模式 | 路径/画幅 | 用户批准批次 | Provider 状态 | 证据 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 2 | GPT Image（默认） | `imagegen` / `image_gen` | 内置路径不需要 API Key | 待检查 | 内置 / 9:16 或 16:9 | 未批准 | active |  |
| 2 备用 | Lovart |  | 待检查 | 待检查 | Seedream 5.0 Pro / 1K | 未批准 | disabled |  |
| 3 | Stitch |  | 待检查 | 待检查 |  | 未批准 | 不适用 |  |
| 3-4 | Figma |  | 待检查 | 不适用/待检查 |  | 不适用 | 不适用 |  |

GPT Image 每个 P0/P1 页面使用一次独立调用，APP/小程序按 9:16、网页按 16:9 构图。必须先生成 1 张代表页面并获得用户方向确认，再按已批准的页面数量生成其余页面。内置结果验收后复制到 `design/gpt-image/pages/`；不得把“用户提出开发需求”等同于“用户已批准批量图片生成”。

### GPT Image 页面记录

| 页面 | Provider/路径 | 最终提示词 | 批次/调用 | 画幅 | 项目内输出文件 | 代表页确认 | 状态/失败原因 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Pxx |  |  |  |  |  | 待确认 | 待开始 |

### Stitch 与 Figma 同步记录

| 页面 | Stitch Project/screenId | 来源 GPT Image 图 | htmlCode/designSystem/截图 | Figma 文件/Page/Frame | nodeId | 同步方式 | 可编辑节点检查 | 用户设计确认 | 状态/恢复动作 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Pxx |  |  |  |  |  | Figma MCP / 降级手动 | 待检查 | 待确认 | 待开始 |

## 4. 实现与对照证据（阶段 4）

只有 PRD ScopeBudget 中的 P0/P1 页面进入本节。每个页面实现前必须重新读取 Figma Frame；用户设计确认和 Frame 存在性是两个独立门禁。

### Git Worktree 并行任务记录

阶段 4 开始开发前先填写本表，明确采用串行开发还是 Git Worktree 并行开发。未启用 Worktree 时，至少保留一行说明“串行开发”和原因；启用时，每个并行任务必须有独立分支和项目目录外部的 worktree 路径。

Worktree 是独立工作区，未跟踪的 `.env`、`node_modules` 和构建产物不会共享。Worker 局部检查前必须准备本地环境，且不得提交这些本地文件。

| 任务 | 执行模式 | 分支 | Worktree 路径 | 修改范围 | 依赖 | 局部检查 | 合并状态 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 示例任务 | 串行 / Worktree | `ai/task-name` | `../项目-worktrees/task-name` | 页面/API/DB/测试范围 | 前置任务 | 待执行 | 待合并 / 不适用 |

| 页面 | Figma Frame/nodeId | 读取时间 | 关键视觉 token/图层 | 实现文件 | 对照方式 | 结论 |
| --- | --- | --- | --- | --- | --- | --- |
| Pxx |  |  | 尺寸、颜色、字号、间距、圆角、图标、图片 |  | 截图/静态对照/阻塞 | 待验收 |

| 类型 | 名称 | 关联 P0/P1 功能 | 权限/数据/异常 | 实现位置 | 状态 |
| --- | --- | --- | --- | --- | --- |
| API |  |  |  |  | 待开始 |
| DB |  |  |  | `db/db.sql` | 待开始 |

## 5. 自动检查与对抗式审查（阶段 5）

| 检查 | 命令/方式 | 结果 | 证据/失败原因 |
| --- | --- | --- | --- |
| 工作流一致性 | `python3 scripts/workflow.py validate` | 待执行 |  |
| 后端测试 | `mvn test` | 待执行 |  |
| 前端类型检查与构建 | `npm run check` | 待执行 |  |
| 小程序静态检查 | `npm run check` | 待执行 |  |
| AI 服务测试 | `python3 -m unittest discover -s tests` | 待执行 |  |
| 页面检查 | Chrome DevTools/Browser 截图与主流程 | 待执行 |  |
| 安全检查 | 认证、授权、输入、敏感信息、限流、数据安全 | 待执行 |  |
| Worktree 检查 | `python3 scripts/workflow.py worktree-status`，并核对分支合并、冲突处理和临时 worktree 清理 | 待执行 |  |
| Git 安全 | remote、变更范围、提交记录 | 待执行 |  |

## 6. 缺陷与阻塞

阻塞必须同时写清原因和恢复动作。外部工具暂不可用时把当前阶段设为 `blocked`，恢复后改回 `in_progress`；不要把未来阶段的待开始项当成阻塞。

| 编号 | 类型 | 内容 | 影响阶段 | 责任层 | 状态 | 恢复动作 |
| --- | --- | --- | --- | --- | --- | --- |
| D1 | 缺陷/阻塞/待确认 | 暂无 |  |  | 已关闭 |  |

## 7. 数据库变更记录

`db/db.sql` 是当前数据库快照，不是可重复执行的迁移系统。对已存在数据库只允许前向、非破坏性变更；执行前先检查库名和现有结构，执行后立即按 README 中的安全参数重新导出快照。禁止把含 `DROP TABLE` 的 dump 导入已有数据库。

| 日期 | 数据库 | 变更 | 执行前检查 | 导出命令/文件 | 结果 |
| --- | --- | --- | --- | --- | --- |
|  |  |  |  | `db/db.sql` |  |
