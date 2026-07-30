# 设计还原文档 UIDesign

本文件由阶段 3 基于 Stitch 输出和 Figma 页面 Frame 生成或更新。它把视觉设计系统和页面拆解合并到一份文档，服务代码还原，不写作品集说明。

## 1. 设计来源

| 类型 | 路径或链接 | 状态 |
| --- | --- | --- |
| PRD | `docs/产品需求文档-PRD.md` | 待确认 |
| GPT Image Prompt | `design/gpt-image/原型生图提示词-GPTImagePrompt.md` | 待确认 |
| 当前 Provider 单页稿 | 默认 `design/gpt-image/pages/`；Lovart fallback 为 `design/lovart/pages/` | 待确认 |
| Stitch UI screen / htmlCode/designSystem/截图备份 | `design/stitch/` 或 `.stitch/` | 待确认 |
| Stitch -> Figma MCP 同步 | 必须同步为目标 Figma 文件中的可编辑 Frame；记录 fileKey / Page / Frame / nodeId / 可编辑节点检查；缺失则阻塞 | 待确认 |
| 用户设计确认 | P0/P1 页面已明确确认可进入开发；不能用 Frame 存在替代 | 待确认 |
| Figma 文件 / Page / Frame |  | 待确认 |

## 2. Figma Frame 索引

只把 PRD ScopeBudget 中 P0/P1 页面列为有效。Figma 中额外存在但不属于 P0/P1 的页面，只记录为“仅参考/暂不开发”。

| 编号 | 页面 | 端 | 关联 P0/P1 功能 | Figma Frame | 匹配来源 | 置信度 | 是否有效 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| P01 |  | Web / 小程序 |  | Figma node 链接 | 用户直给 / metadata 自动匹配 | 高 / 中 / 低 | 有效 / 仅参考 / 缺失 |

匹配规则：

- 用户只提供 Figma 文件链接或 Page 根节点链接时，先读取 Figma metadata，不要直接要求用户逐页复制 Frame 链接。
- 按页面编号、页面中文名、当前 Provider 文件名、Stitch screen 名称和 Figma Frame 名称建立匹配表。
- Stitch 同步到 Figma 后，必须验证 Frame 内存在可编辑设计节点，例如 Frame、Text、Rectangle、Component；不能只是一张截图图片。
- 优先读取当前 Page 第一层 Frame 树；只有页面名匹配失败时，才少量下钻候选节点。
- 同一页面出现多个候选、找不到候选或命名明显冲突时，才向用户索要具体 Frame 链接。

## 3. 视觉 Token

| 类型 | 规格 |
| --- | --- |
| 设计基准 | 小程序按 750rpx 宽度换算；Web 按实际设计稿宽度换算 |
| 主色 |  |
| 辅助色 |  |
| 背景色 |  |
| 卡片/容器色 |  |
| 主文字 | 颜色、字号、行高、字重 |
| 次文字 | 颜色、字号、行高、字重 |
| 间距规则 | 页面边距、模块间距、卡片内边距 |
| 圆角 | 卡片、按钮、输入框、弹层 |
| 阴影/边框 | 卡片、浮层、底栏 |
| 图标风格 | 线性 / 面性 / 图片图标，来源路径 |

设计要求：

- 颜色、字号、间距、圆角和阴影优先从 Figma Frame 提取。
- 第 4 步实现时必须重新读取每个有效页面的 Figma Frame，不能只依赖本文件摘要。
- Vant Weapp / Element Plus 默认样式必须按 token 覆盖。
- 不要用组件库默认视觉替代 Figma。
- 可用时执行 `npx @google/design.md lint docs/设计还原文档-UIDesign.md`；无法运行时写明原因。

## 4. 导航与安全区

| 场景 | 规则 |
| --- | --- |
| 一级 Tab 页面 | 必须显示同一组底部 Tab，当前页高亮，内容区预留 Tab 高度 |
| 二级/详情/表单页面 | 默认顶部返回，不显示底部 Tab |
| 固定底部操作区 | 必须加 `env(safe-area-inset-bottom)`，内容区预留底部空间 |
| 微信小程序按钮 | 普通按钮优先用 `view/text + bindtap`，原生 `button` 只用于微信原生能力 |

## 5. 页面规格

每个有效页面单独写一节，不要只写“参考设计稿”。

### Pxx 页面名称

| 项 | 内容 |
| --- | --- |
| 页面路径 |  |
| Figma Frame |  |
| Figma nodeId |  |
| 第 4 步读取要求 | 实现前必须重新读取该 Frame；读取证据写入 GoalPlan |
| Frame 匹配来源 | Figma MCP 同步 / 用户直给 / metadata 自动匹配 / 待确认 |
| 匹配置信度 | 高 / 中 / 低 / 阻塞 |
| 来源设计图 | GPT Image / Lovart fallback；文件路径 |
| Stitch screen / htmlCode |  |
| Stitch -> Figma | Figma MCP 同步 / 用户明确降级手动 Copy/Paste / 阻塞 |
| 可编辑节点检查 | Frame / Text / Rectangle / Component 等节点数量与检查方式 |
| 用户设计确认 | 已确认可开发 / 需迭代 / 阻塞 |
| 页面类型 | 一级 Tab / 二级功能 / 详情 / 表单 |
| 范围状态 | P0/P1 有效 / P2 暂缓 / 仅参考 / 待确认 |
| 页面目标 |  |
| 顶部区域 | 高度、标题、返回、搜索、消息等 |
| 内容结构 | 从上到下列模块、卡片、列表、表单 |
| 底部区域 | Tab / 固定按钮 / 无 |
| 关键状态 | 空态、加载、错误、成功、弹层、筛选、输入态 |
| 使用组件 | Vant Weapp / Element Plus / 自定义组件 |
| 样式覆盖 | 需要覆盖的默认 padding、字号、圆角、颜色、边框、阴影 |
| 素材使用说明 | 图标、图片、插画、空状态，写清来源路径 |
| 接口需求 | 页面展示和操作需要的 API |

## 6. 逐页还原验收

| 页面 | 布局 | 颜色 | 字号 | 间距 | 圆角/阴影 | 图标/图片 | Tab/安全区 | 状态 | 结论 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Pxx | 待验收 | 待验收 | 待验收 | 待验收 | 待验收 | 待验收 | 待验收 | 待验收 | 待验收 |

验收规则：

- `已通过`：代码页面与 Figma Frame 主要视觉一致，只有可接受的小偏差。
- `待修复`：存在明显偏差，必须回到实现阶段修复。
- `阻塞`：缺设计稿、缺资源、无法截图或无法确认，应写清原因。

## 7. 资源规则

- 通用图标先检查根目录 `assets/icons/`。
- Web 图标副本放 `apps/frontend/src/assets/icons/`。
- 小程序图标副本放 `apps/miniprogram/assets/icons/`。
- 缺少图标时先补共享资源库，再复制到子应用。
- 无法直接取出的图片可先用稳定占位并写明阻塞。
