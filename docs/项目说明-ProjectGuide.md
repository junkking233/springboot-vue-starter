# 项目说明 ProjectGuide

本文件给第一次接手项目的人看，说明这套脚手架怎么从需求走到代码。执行细节由 `AGENTS.md`、`workflow/state.json`、`templates/` 和实际可用的 Skills 承接。

脚手架地址：`https://github.com/junkking233/fullstack-app-starter.git`

## 先看哪里

| 想知道什么 | 看哪里 |
| --- | --- |
| 项目是什么、怎么启动 | `README.md` |
| AI 必须遵守的硬约束 | `AGENTS.md` |
| 机器可判定的阶段状态 | `workflow/state.json` |
| 当前进度；第 2 步 GPT Image 提示词翻页复制 | `index.html`（自动读取生成状态） |
| 任务清单、缺陷、阻塞 | `docs/Goal任务计划-GoalPlan.md` |
| 需求边界 | `docs/产品需求文档-PRD.md` |
| Figma 设计还原规则 | `docs/设计还原文档-UIDesign.md` |
| API / 数据库计划 | `docs/技术设计文档-TechDesign.md` |

## 6 步工作流

| 阶段 | 目标 | 产物 |
| --- | --- | --- |
| 0. 初始化/恢复上下文 | 解除脚手架 Git 关联，设置业务身份、独立数据库、Compose 项目名和密钥并执行预检 | `workflow/state.json`、`apps/.env`、`index.html`、`GoalPlan` |
| 1. PRD 需求分析 | 用第一性原理确认用户、问题、角色、流程和边界 | `产品需求文档-PRD.md` |
| 2. GPT Image Prompt 与设计稿 | 基于 PRD 生成受控单页提示词，并默认调用内置 GPT Image 生成 P0/P1 单页设计图；Lovart 保留为禁用的备用 Provider | `design/gpt-image/原型生图提示词-GPTImagePrompt.md`、`design/gpt-image/pages/`、`index.html`、GoalPlan 图片生成记录 |
| 3. Stitch 重建与 Figma 设计稿拆解 | 用 GPT Image 图片和页面提示词在 Stitch 重建 UI screen，再通过 Figma MCP 同步为目标 Figma 文件中的可编辑 Frame，最后拆解 Figma Frame | `design/stitch/`、`设计还原文档-UIDesign.md` |
| 4. 基于 Figma 实现功能 | 先拆分 P0/P1 任务并判断串行或 Git Worktree 并行模式，再实现页面、接口、数据库、状态、资源和联调 | `apps/`、`db/db.sql`、`技术设计文档-TechDesign.md`、`GoalPlan` |
| 5. 对抗式审查、修复与提交 | 查遗漏、范围膨胀、设计偏差、接口漂移、Worktree 合并/清理和运行风险 | 问题清单、Worktree 复核、修复提交 |

## 范围预算 ScopeBudget

PRD 阶段先控制范围，避免后续原型和代码变复杂。

- 默认角色不超过 3 个。
- 每个角色 P0/P1 核心功能最多 5 个。
- 页面数量由需求判断，但必须受控：单端首版建议不超过 8-10 个页面，多端合计超过 12 个页面时先合并页面、删减功能或延期角色。
- P0 是业务闭环必需，P1 是首版体验必需，P2 是后续迭代。
- 当前设计图 Provider、Stitch、Figma、API、DB 和代码只做 P0/P1。
- P2、暂缓功能和待确认功能只记录，不进入首版实现。
- PRD 里的“必须实现的页面、必须实现的接口、必须保存的数据、暂不开发范围、补充资料”由 AI 基于需求和 ScopeBudget 判断，不要求用户提前填完整。

## Figma-first UI 还原

- 默认链路是 `GPT Image -> Stitch -> Figma -> 代码实现`。GPT Image 生成单页设计图；Stitch 用设计图和页面提示词重建 UI screen；Figma MCP 再把 Stitch 结果同步为目标 Figma 文件中的真实可编辑 Frame。
- 第 2 步生成正式提示词后，必须运行 `workflow.py sync`，从文档自动生成 `index.html` 的 GPT Image 翻页数据；每张卡片包含“全局设计系统 + 导航规则 + Pxx 页面完整提示词”。该区域仅第 2 步显示。
- `workflow/state.json` 的 `designImageProvider.active` 决定当前 Provider，默认是 `gpt-image`。GPT Image 使用 `imagegen` Skill 的内置 `image_gen` 路径，不要求 `OPENAI_API_KEY`；CLI/API fallback 只有在用户明确选择时才启用。
- 该默认路径减少 Lovart Project/thread 往返和长上下文消耗；GPT Image 仍消耗图片生成配额，因此继续保留页面预算、代表页和批次批准门禁。
- 先记录内置能力、图片生成配额、页面数量、预计调用数和用户批准；先生成 1 张代表页面并获得用户方向确认，再为其余页面各发起一次独立生成调用。
- APP/微信小程序按 9:16 完整页面构图，网页按 16:9 完整页面构图。提示词采用 `ui-mockup` 结构，包含真实中文示例、导航、安全区、禁止拼贴、禁止水印和禁止乱码等约束。
- 内置结果默认保存在 `$CODEX_HOME/generated_images/`。验收后的成品必须复制为 `design/gpt-image/pages/Pxx-页面名.png`；修订稿使用 `-v2` 等版本名，不覆盖已确认图。
- 每个页面只保留 1 张当前正式开发稿，不生成作品集、交互图、状态图或多变体。生成后检查端类型、页面完整性、文字、导航、遮挡、风格一致性和 Stitch 可重建性。
- 没有可用 GPT Image 能力、未获批、配额不足、生成失败或没有项目内输出文件时，阶段 2 必须记录阻塞和恢复动作，不得推进阶段 3。
- Lovart 原方案保留在 `templates/原型生图提示词模板-LovartPromptTemplate.md` 与 `design/lovart/`，默认不调用。只有用户明确要求恢复时，才运行 `python3 scripts/workflow.py design-provider --use lovart --enable-fallback` 并恢复 Lovart 的 Project/thread、Seedream 5.0 Pro、1K、fast 模式和额度门禁；恢复默认方案运行 `python3 scripts/workflow.py design-provider --use gpt-image`。
- 固定设计链路是 `GPT Image 单页图 -> Stitch UI screen -> Figma MCP 同步可编辑 Frame -> Figma Frame -> 代码实现`。
- Stitch 是必选重建层：先探测实际可执行的 Stitch 命名空间能力并检查 MCP/API Key 与额度；每张当前 Provider 的单页图和对应页面完整提示词都要上传到同名 Stitch Project，重建 1 个 UI screen。
- Stitch 完成后，AI 读取 Stitch Project、screenId、htmlCode/designSystem/screenMetadata 和截图备份；截图只用于视觉对照，不作为设计文件同步对象。
- `Stitch -> Figma` 默认由 AI 通过 Figma MCP 完成：在目标 Figma 文件中创建或更新 `Pxx-页面名称` Frame，并写入可编辑 Text、Rectangle、Frame、Component 等设计图层，而不是上传一整张截图。
- 同步完成后，AI 必须记录 Figma fileKey、Page、Frame 链接/nodeId、同步方式和可编辑节点检查结果，再更新 GoalPlan 和 UIDesign。
- 不得要求用户默认手动 Copy/Paste，不得伪造 Figma nodeId；只有 Figma MCP 权限、额度或工具能力不可用且用户明确同意时，手动 Copy/Paste 才能作为降级方案，否则阶段 3 必须标为阻塞。
- 真实 Figma Frame 只证明交接完成，不代表设计已经通过；必须再获得用户对 P0/P1 页面“可进入开发”的明确确认。
- Stitch 的 htmlCode、designSystem、截图和 screenId 保存到 `design/stitch/` 或 `.stitch/` 做备份，并写入 GoalPlan。不要让 Stitch 生成多变体、作品集拼贴、交互大图或额外状态图。
- 如果只有 Stitch HTML、截图、GPT Image PNG 或 Figma 中的一张截图图片，没有可访问且可编辑的 Figma Frame，第 4 步不能开始；必须阻塞等待真实 Figma Frame。
- 代码还原以具体 Figma 页面 Frame 为准。
- 第 4 步写页面代码前，AI 必须重新打开并读取当前页面的 Figma Frame；UIDesign 文档只是索引和摘要，不能替代 Figma 原型文件。
- 每个页面按“读取 Figma Frame -> 提取视觉 token 和图层结构 -> 实现代码 -> 截图或静态对照 -> 修复偏差 -> 在 GoalPlan 记录证据”循环推进。
- 如果无法访问 Figma、找不到 Frame、额度不足或无法截图，就把页面留在第 4 步阻塞，不能推进到对抗式审查。
- Figma 中多出来但不属于 P0/P1 的页面，只标记为“仅参考/暂不开发”。
- 每个页面实现后，要在 GoalPlan 中记录 UI 还原结果。
- 如果无法截图或访问 Figma，也要完成静态对照并写清阻塞。

## 阶段 4 Git Worktree 并行开发模式

Git Worktree 是阶段 4 的可选执行模式，用于让多个 AI 任务在同一业务项目上并行开发，但各自拥有独立代码现场。它不是新增阶段，也不是替代分支；分支负责代码路线，Worktree 负责本地工作区。创建 worktree 前，先确认集成分支已经包含最新工作流、接口契约、设计还原文档和基础代码；主控目录未提交的修改不会自动进入新 worktree。

阶段 4 开始时，先完成任务拆解：

| 检查项 | 说明 |
| --- | --- |
| 任务边界 | 每个任务必须能说明修改哪些页面、接口、表、资源或测试 |
| 文件范围 | 多个任务不得同时修改同一批核心文件 |
| 依赖关系 | DB/API 等前置任务先做，页面任务按接口契约开发 |
| 执行模式 | 能并行则启用 Worktree；不能并行则串行并写清原因 |
| 合并顺序 | 先合并基础契约，再合并页面和测试，最后完整检查 |

推荐结构：

```text
真实业务项目/
../真实业务项目-worktrees/
  miniprogram-home/
  backend-order-api/
  db-schema/
```

推荐命令：

```bash
git switch -c stage4/integration
mkdir -p ../真实业务项目-worktrees
git worktree add ../真实业务项目-worktrees/miniprogram-home -b ai/miniprogram-home stage4/integration
git worktree add ../真实业务项目-worktrees/backend-order-api -b ai/backend-order-api stage4/integration
python3 scripts/workflow.py worktree-status
```

每个 worktree 都是独立工作区。`.env`、`node_modules`、构建产物和其他未跟踪本地文件不会共享；Worker 运行局部检查前，需要按任务范围复制或重建本地 `.env`，并在对应端执行必要的依赖安装，例如 `npm ci --ignore-scripts`。这些本地环境文件和依赖目录不得提交。

Worker 只在自己的 worktree 中开发分配任务，不推进 `workflow/state.json`，不手工修改 `workflow/state.generated.js`、`index.html` 或 GoalPlan 生成区域。主控目录负责记录任务证据、更新阶段状态、合并分支和运行完整检查。

阶段 5 必须复核 Worktree：

- 运行 `python3 scripts/workflow.py worktree-status`。
- 确认额外 worktree 没有放在项目目录内部。
- 如果启用过 Worktree，确认任务分支已合并、冲突已处理、临时 worktree 已移除或写明保留原因。
- 合并后运行项目完整检查，再决定是否提交。

## 阶段状态与门禁机制

`workflow/state.json` 是阶段状态的唯一数据源；`docs/Goal任务计划-GoalPlan.md` 是任务、证据、缺陷和阻塞的详细记录。

- 阶段状态使用 `pending / in_progress / blocked / completed / not_applicable`。
- 只检查当前阶段 gates；未来阶段的待开始项不参与当前门禁。
- `blocked` 必须记录原因与恢复动作；恢复后改回 `in_progress`。
- 修改状态或正式 GPT Image Prompt 后运行 `python3 scripts/workflow.py sync`，再运行 `validate`；不要手工维护第二份阶段摘要或 HTML 提示词数组。
- `index.html` 默认展示进度摘要、任务、缺陷和阻塞；只有阶段 2 额外展示由正式 Prompt 文档自动生成的翻页区。

## 初始化和数据库安全

- 模板仓库固定为 `project.mode=template`、阶段 0 待开始、进度 `0/6`。
- 业务副本先解除脚手架 Git 关联，再运行 `workflow.py init`；脚本会拒绝 `template_db`、脚手架 remote 和未经确认的已存在数据库。
- 阶段 0 使用 `workflow.py preflight` 只读检查 `mysql-docker`、`shared-network` 和数据库是否存在。
- 每个业务项目使用独立数据库和 Compose 项目名；`db/db.sql` 是快照，不是迁移系统。
- 已有数据库只做前向非破坏性变更；禁止导入含 `DROP TABLE` 的 dump。

## 模板使用

`templates/` 是脚手架给 AI 用的文档模板，不是业务项目交付物。

| 模板 | 用途 |
| --- | --- |
| `templates/原型生图提示词模板-GPTImagePromptTemplate.md` | 生成 GPT Image 单页原型提示词 |
| `templates/设计还原文档模板-UIDesignTemplate.md` | 生成 Figma 设计还原文档 |
| `templates/Goal任务计划模板-GoalPlanTemplate.md` | 生成长程任务计划和验收清单 |

业务项目在阶段 1-3 生成正式文件后、进入阶段 4 开发前，必须删除 `templates/`，避免模板内容干扰代码开发上下文。
