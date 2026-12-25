# OrbitWatch Design — Deep-Space Mission Console + Minimal Floating Glass

目标：克制、清晰、专业的深空任务控制台 + 极少量 Apple Liquid Glass 式浮动控制。不是全界面玻璃。
基线：2.6 Nothing+阅读器（36c8ae6），2.7-3.5 作废不叠加。回退分支 backup/pre-console-2.7。
技术栈：Android WebView，单文件 HTML/CSS/JS，手动 aapt2/javac/d8 打包。非 SwiftUI/React/Flutter。
orbit-glass.css 为 Web 克制模拟，不声称与 Apple 原生 Liquid Glass 等同。

## 硬规则（验收标准）
1. 不改数据/接口/路由/业务，不引入大型依赖。
2. 全屏最多一个浮动玻璃区域：底部主导航 dock。追踪控制并入同一容器，不叠第二块。
3. 玻璃严禁：正文、参数卡、表格、卫星/发射列表、图表、星图标注、设置、长表单、警报正文。
4. 禁止扫光、光斑、彩虹描边、斜向镜面、玻璃套玻璃、全屏 blur、持续漂浮玻璃卡。
5. Nothing 理性秩序保留；点阵仅低对比装饰/极短标签，不用于正文/长数字/关键操作。倒计时改 tabular 数字。
6. 玻璃后太花优先提高不透明度或退回不透明，不加高光反射补救。
7. 保留信息架构，适配安全区/移动/桌面，内容不被底栏遮挡（padding-bottom 112+safe）。
8. Token 见 orbit-glass.css：bg #070a0f surface #10161f raised #151d28 text #f3f6fa muted #a8b3c1 line .09 accent #8ce8d4 accent-ink #06231d warning #ffc66d danger #ff7a7a glass-bg rgba(12,18,27,.74) glass-line .14。
9. .ow-glass 仅 .ow-dock：blur22 saturate130 radius28 inset top highlight .10。Surface radius20 opaque。Dock bottom12 width min(100%-32,560) padding8。Primary min44 radius14 accent。Tabular nums。Focus-visible accent outline。无 blur 支持/减少透明度 -> 不透明。
10. 三轮自审：玻璃越界/层级；对比度/44px/焦点/减少动态与透明降级；模糊数量/滚动性能/无堆叠。

## v1.0 层级与规格（Derui 提供，验收标准）
- L0 背景 / L1 不透明内容 / L2 仅底部导航+追踪玻璃 / L3 不透明模态。
- 字体：系统字体，正文16，辅助12-14，关键数字28-34+，坐标等宽 tabular，点阵不用于正文。
- 间距 4/8 节奏，页边距16，卡片圆角20，玻璃圆角28，点击区44，一个强调色主操作。
- 首页下一次过境/发射突出，追踪详情参数不透明，发射列表无玻璃卡，设置不透明。
- 动效 160-240ms，无玻璃漂浮/呼吸/模糊动画。
- 对比度≥4.5，焦点可见，减少动态/透明度降级。
- 完成定义：以上全部逐项核查通过，未真机运行须明说。

## 2.8 Apple-inspired（2026-12-21，Derui 指令，覆盖 2.7 视觉层）
- 来源规范：https://stringers.io/brands/md/apple.md，已 curl 保存为项目根目录 `apple-design.md`；4 屏参考图 https://stringers.io/brands/refs-zh/apple.jpg 已查看校准比例与密度（大标题+右上玻璃圆钮、分段胶囊、白卡 26 圆角、内嵌 tile、浮动玻璃底栏、墨色主按钮）。
- 只借鉴设计语言：严禁 Apple 商标、Logo 与原业务素材；App 内无此类资产。WebView 玻璃为克制模拟，不声称原生 Liquid Glass 等同。
- 两层不混：内容层不透明白卡（26 圆角、同心内嵌 12、rim 发丝边+柔影）坐在 air 背景（#F3F4F6 + ice/silver/mint 低对比网格）；玻璃只在浮动控制层（顶栏圆钮、底栏胶囊、搜索/输入胶囊、阅读工具、照片上收藏/状态药丸），内容从其下滚过。
- 色彩：ink #111114 / titanium #63636A（小字用 #6E6E73 保对比）/ tile #F4F4F6 / hairline ink 7%；jade #1A9E6F 仅正向/GO/直播/当前信号（小字用深一档 #147A56 保 4.5:1），ember 仅错误；禁用 #0071E3/#007AFF 蓝填充与蓝选中态；主操作为墨色胶囊，非全宽饱和矩形。深色主题同语言适配（深 air、白字、深玻璃、主按钮反白）。
- 字体：系统字体栈（Android 系统无衬线 + PingFang/Noto CJK 回退），不用网页字体作正文；大标题 32/700、区块 20-22/600、卡题 17/600、正文 15-16、说明 13/500；数字 tabular；中文不加字距、不斜体、不小于 12。
- 几何：页边距 16，卡间距 12，区块间距 28-32，卡内边距 14-20，内嵌圆角=外圆角-内边距（26-14=12）；圆钮 44，底栏浮动胶囊内缩 16，选中为透镜药丸（墨色调），主按钮 54 高胶囊。
- 保留全部功能/数据/信息架构/中英/主题设置/平板横屏侧栏；不改接口与业务。
- 验收：对比度≥4.5（正文/说明/选中态）、点击区≥44、焦点可见、prefers-reduced-motion、prefers-reduced-transparency 与无 backdrop-filter 时玻璃退不透明、内容不被底栏遮挡（padding-bottom 112+safe）、无玻璃卡/玻璃套玻璃/蓝填充。未真机运行须明说。

## 2.9 Liquid glass edge refinement（2026-12-22，Derui 指令）
- 参考工具：Amir Mushich liquid-glass lab（https://amirmushich.com/lab/liquid-glass/）。原理：WebGL2 shader 在静态照片上弯折图像，折射/色散/模糊可调，导出 HTML 组件以静图为背景，文字独立图层保持锐利。
- 不可直接套用：OrbitWatch 浮动控制层下方是实时滚动内容而非静图；逐控件 WebGL canvas 耗电且伤文字。只借原理：斜面边缘（顶亮 rim+底折射 rim）、克制色散（极边缘暖/冷发丝 fringe，远低于彩虹）、轻微亮度提升。
- 范围不变：仅浮动控制层（顶栏圆钮、底栏胶囊、搜索/AI 输入、阅读工具、照片药丸）；选中 tab 为 dock 内小透镜。无玻璃卡、无扫光/光斑/彩虹、无玻璃套玻璃。
- 降级：无 backdrop-filter 或 prefers-reduced-transparency 时退不透明，无 fringe。回退分支 backup/pre-glass-2.9，分支 glass/2.9。

## 3.0 Liquid Glass UI principles（2026-12-22，Derui 指令）
- 参考文档：https://liquidglass.onemorethink.dev/docs ，已深入 Tabs/Button/Search/Switch 页。原理：React WebGL2 组件、一个引擎、canvas 在 DOM 后、弹簧静止时渲染循环完全停止、无 WebGL2 时 CSS 兜底、reduced motion 弹簧静止；Tabs 选中透镜旅行并放大经过的标签、按住透镜在落点打开；Button 按压膨胀弯折后方；Search 空置层以水滴芽出、输入熔回、清除钮是水滴；Switch 旋钮穿越时膨胀成清玻璃再落白（lensScale 1.55）。
- 不可直接套用：OrbitWatch 是单文件 WebView 无 React，逐控件 WebGL canvas 压实时滚动内容耗电伤字。只借原理轻量适配：底栏一个弹簧透镜元素（rAF 仅运动时运行、静止停止，旅行拉伸+邻近图标/标签放大，横竖栏通用）、浮动按钮/芯片按压膨胀弹簧回弹、搜索清除水滴钮（芽出/熔回）、开关旋钮穿越拉伸落定。
- 范围不变：玻璃仅浮动控制层，内容不透明；透镜不叠加第二层 blur，无扫光/彩虹/玻璃套玻璃。降级：无 backdrop-filter 或 reduced-transparency 退不透明；reduced-motion 透镜直接跳位、无放大。回退分支 backup/pre-glass-3.0，分支 glass/3.0。

## 3.1 按压拖动液态透镜 + 平板缺陷修复（2026-12-22，Derui 截图）
- 参考 bilalgursen/liquid-glass（MIT，React+WebGL2 折射透镜+弹簧物理，与 onemorethink 文档同项目）：借透镜旅行/放大、按压膨胀、弹簧落定、静止免费、CSS 降级；不搬 WebGL 引擎（单文件 WebView、滚动内容上逐控件 WebGL 耗电伤字）。
- 新增：手指按住底栏/侧栏选中椭圆可拖动，透镜跟指、按速度沿轴拉伸、图标/标签按距离连续放大（smoothstep），松手带少量动量弹簧落到最近 tab 并切换；点按行为不变；reduced-motion 时不拖动、直接跳位。
- 反射光影：透镜顶部 rim 光 + 底部折射 rim + 极边缘发丝色散 + 柔和接触影；透镜本身不加第二层 blur（防玻璃套玻璃）。
- 平板横屏：内容区左边距 112px 清开侧栏（标题/eyebrow/hero 不再被遮），侧栏加宽至 76px、标签 10px 省略号兜底，文字不超出边框；全站 overflow-wrap/min-width:0 审计；倒计时单位与数字组对齐、日期行不裁切；状态药丸限宽换行。
- 回退分支 backup/pre-glass-3.1，分支 glass/3.1。

## 3.2 平板横屏全面精修（2026-12-22，Derui 12 项）
- 环境光：橙黄尾焰+蓝灰云层+青色柔光弥散（blur 80px，透明度 .25–.35），全宽贯穿，删除左侧硬切蓝条与死黑底。
- 玻璃材质统一：linear-gradient(135deg, rgba(255,255,255,.10), rgba(255,255,255,.03)) + backdrop blur(24px) saturate(160%) + border rgba(255,255,255,.18) + inset 顶高光 .22 / 0 8px 32px rgba(0,0,0,.45)；容器含导航/工具组/分段轨道/倒计时/卡片（卡片手机端仅渐变保滚动性能，平板加 blur）。此项按 Derui 指令覆盖此前玻璃克制范围，文字对比与降级保留。
- 选中态/主按钮：高亮毛玻璃透镜 rgba(255,255,255,.22)+inset 0 1px 1px rgba(255,255,255,.45) 白字；Follow 为 rgba(240,244,250,.88)+blur16 微透亮白玻璃，已关注冷青微发光。
- 左导航：外层 padding 7px，选中竖向圆角矩形 radius 24，图标文字间距 4px，四项等距；按压拖动透镜保留。
- 左列：标题区收紧，倒计时内边距缩减，底部 24px 安全边距，弹性布局自适应高度，按钮首屏完整。
- 右侧：筛选上移与标题基线对齐；List|Calendar 与 All|China|USA|Other 分段玻璃轨道（padding 3px，radius 999，rgba(255,255,255,.06)，间距 10px），选中滑块透镜；右上工具分组长胶囊（搜索/刷新/设置）+ 铃铛/AI 组，组距 12px。
- 发射卡：左缩略图 88×88（平板 96×96，radius 14），右四行（日期时间+状态 / 标题 / T±·地点·机构 / 标签），高度压缩约三成；已完成任务无铃铛改回放/详情图标，未发射保留铃铛。
- 主视觉 16:8.5，object-position center 20%，底部 rgba(0,0,0,.45)→transparent 渐变；进度条轨道 rgba(255,255,255,.12)，青白渐变填充，末端 7px 微发光圆点。
- 日期全站统一 YYYY-MM-DD；时区标识仅倒计时右上 1 处可点击切换胶囊（北京→UTC→本地）；People's Republic of China 简写 China；(30)/(03/30) 无多余空格；倒计时与 T+ tabular-nums；右侧列表独立滚动+底部 mask 渐隐（black 85%→transparent）。
- 降级：无 backdrop-filter / prefers-reduced-transparency 退不透明、环境光减弱；reduced-motion 无过渡。回退分支 backup/pre-glass-3.2，分支 glass/3.2。

## 3.3 concentrated fixes (2026-12-22)
WWDC25-356: concentric radii, capsule=half height, grouping over decoration.
Unified dock radius, restrained single-rim glass, no fringe/AI gradient,
segmented press-drag, masonry content-height cards, right-list scroll,
detail spring+centered, Go pill halo removed, home Mission details removed.

## 3.4 radius restoration (2026-12-22)
Derui: whole app corners became right angles in 3.3. Cause:
corner-shape:squircle (his WebView parses but renders square).
Removed entirely; explicit border-radius audit block is final CSS:
dock 34 / lens 27 concentric / card 26 / inner 20 / thumb 14 /
pills 999 / circles 50% / sheet 28. No experimental corner props.

## 3.5 self-audit
Safe storage, settings validation, parallel refresh with race guard, catalog callback queue, reader/preload scroll stability, countdown hidden pause, future-only reminders, AI history cap, contrast/tap-target/focus/reduced-motion, content-card blur removed for scroll performance, invalid-date guards, T-PLUS label, calendar a11y, search debounce, stats race guard.

## 3.6 split-screen narrow-window repair (2026-12-22)
Derui screenshot (~1/3 tablet width): segmented filter tracks folded into
multi-line blobs. Root cause: inline-flex + flex-wrap:wrap in a 999px pill.
Fix: tracks are one row, fit-content capped at container, horizontal scroll
when overflowing, selected chip scrolled into view; overflowing tracks use
native pan-x (tap selects), fitting tracks keep press-drag. <=700px uses
phone layout at any orientation (bottom dock, single column, stacked
header); 480/360 compact rules; short+narrow keeps one-row header.

## 3.7 (2026-12-23)
Ambient gradient removed entirely. Accent/selected lens = App Store blue (#0A84FF dark / #007AFF light). One glass recipe functional layer only, single top rim reflection, no diagonal gradient/dispersion/halo. Dock cross-section 72 R36, lens 60 R30 concentric both orientations. Landscape scroll: body locked, one owner per column, right list scrolls alone, no negative-margin filters. Breakpoints <=700 / 701-839 / >=840 landscape.

## 3.8 report repair (code only, APK pending Derui approval)
P0/P1/P2 per Derui report screenshots 2026-12-23. Landscape full width, semantic status, selected淡蓝玻璃. No APK generated in this round.
