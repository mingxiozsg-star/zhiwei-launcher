# 知微桌面 / Zhiwei Launcher

高度可自定义的 Android 桌面（Launcher），iPhone 风格全平铺布局，可替换系统桌面，自带可调的打开动画与退出动画。

A highly customizable Android launcher with iPhone-style flat layout, real system launcher replacement, and configurable open/exit animations.

---

## 核心特性 / Highlights

### 1. 可以真正替换系统桌面 / Real launcher replacement

- 声明 `HOME` category，安装后可设为系统默认桌面
- 未设为默认时，桌面顶部常驻一条引导胶囊（点击即弹系统授权）
- Android 10+ 走 `RoleManager.ROLE_HOME` 角色请求（唯一可靠的系统级入口）
- 兜底链路：默认应用设置页 → Home 设置页 → 系统首页选择器 → 文字指引

### 2. 从图标位置真实展开 / Genuine scale-up from the icon

打开应用不再"桌面自己演一遍再跳转"。现在：

- 用 `ActivityOptions.makeScaleUpAnimation` 把起始矩形交给 WindowManager
- `startActivity` **先同步执行**，桌面收缩动画随后**并行**播放
- 起始坐标取 `boundsInWindow()` 的窗口矩形，与 source `decorView` 天然对齐

This is the real fix for the "jump" feeling: the system transition starts immediately, and the launcher's own collapse plays in parallel — not before.

### 3. 无应用抽屉，全平铺 / No drawer, everything on the desktop

所有图标按「列 × 行」均分在分页网格里平铺，垂直方向均分可用高度，不再挤在上半屏。

### 4. iPhone 风格 UI / iOS-style UI

设置页与桌面均按 iOS 设计语言重写，**不依赖 Material 组件**：

- 分组卡片 + 44dp 行高 + 32dp 区块间距
- `UISegmentedControl` 风格分段控件（超出自动换行）
- 51×31dp 胶囊开关，白色圆钮，开启态系统绿
- Canvas 绘制的细轨道滑块
- 圆形色板、iOS 勾选标记、`‹ 返回` 导航栏
- 应用多选页（隐藏应用 / Dock 应用）

---

## 功能 / Features

### 布局 / Layout
列数、行数（3–7 自由组合）、水平 / 垂直间距、页面左右边距。

### 图标 / Icons
大小、内边距、按压缩放比例、轻微投影开关；形状支持 原始 / 圆角矩形 / 圆形 / 正方形 / **超椭圆（squircle，n=5 真实数学曲线）**；圆角比例独立可调；图标着色与点击振动。

### 名称标签 / Labels
显示开关、字号、最多行数、四种字重。

### 停靠栏 / Dock
开关、**自定义 Dock 应用（逐项勾选）**、高度、圆角；三档材质：无 / 轻玻璃 / 重玻璃。

### 隐藏应用 / Hidden Apps
逐项勾选的隐藏列表，桌面即时生效。

### 背景 / Background
纯色 / 渐变（含角度调节）/ 系统壁纸 / 自定义图片；壁纸模糊、暗化遮罩强度。

### 时钟 / Clock
开关、字号、秒显示、日期显示、自定义文字。

### 其他 / Misc
主题强调色、状态栏显隐、页面指示器、应用排序（按名称 / 按安装时间）。

---

## 动画 / Animations

**打开应用动画 / Launch Animation** —— 8 种 + 系统展开开关

| 类型 | 说明 |
|---|---|
| 无动画 | 直接切换 |
| 缩放淡出 | 整体缩小并淡出 |
| 纯淡出 | 只做透明度变化 |
| 下坠收缩 | 缩小同时下移 |
| 放大模糊 | 缩小并叠加高斯模糊（Android 12+） |
| 旋转飞出 | 旋转 180° 缩小消失 |
| 上滑消失 | 向上位移淡出 |
| 向图标收拢 | 向被点击图标位置急剧收缩 |

**退出 / 回到桌面动画 / Enter Animation** —— 7 种

无动画、缩放浮现、纯淡入、自下上浮、弹性回弹、模糊聚焦、自上落下。

**逐图标入场 / Staggered Intro**
单个图标时长、间隔延迟、从下方升起或上方落下。

**缓动曲线 / Easing** —— 5 种
标准减速、强调曲线、回弹超调、蓄力回抽、线性；打开与退出可分别选择。

> 所有动画参数（类型、时长、缓动）均独立可调，打开 / 退出两套互不干扰。
> 模糊类动画与壁纸模糊在 Android 12 以下自动降级（`Modifier.blur` 需 API 31+）。

---

## 构建与发布 / Build & Release

**本项目不在本地编译，统一由 GitHub Actions CI 构建并自动发布。**

This project is **not** built locally. All builds and releases go through GitHub Actions CI.

推送到 `main` 自动触发构建 → 签名 → 发布 Release；也可在 Actions 页手动运行 `workflow_dispatch`。

Pushing to `main` automatically builds, signs, and publishes a Release. Manual runs are available via `workflow_dispatch`.

**产物 / Artifacts**
- `zhiwei-launcher-v<版本>-release.apk` —— **已签名，可直接安装 / signed, directly installable**
- `zhiwei-launcher-v<版本>-debug.apk` —— 调试包，便于对比
- `build-info.txt` —— 版本号、SHA-256、签名证书指纹

**签名 / Signing**
密钥库通过仓库 Secrets 注入（`SIGNING_KEY_BASE64` / `SIGNING_STORE_PASSWORD` / `SIGNING_KEY_ALIAS` / `SIGNING_KEY_PASSWORD`），不会出现在仓库中。未配置 Secrets 时 CI 仍可构建，但产物为 unsigned 包。

The keystore is injected via repository Secrets and never committed. Without Secrets the CI still builds, but the output is unsigned.

证书指纹 / Certificate SHA-256：`40:6F:59:13:23:CD:48:E9:7D:74:C0:A4:99:E2:0F:55:A2:E4:50:35:27:8B:75:A1:16:3D:F6:0A:24:38:F5:CA`

> 签名密钥一经发布不可更换，否则用户无法覆盖安装。
> The signing key must never be replaced after release, or users cannot upgrade in place.

---

## 使用 / Usage

1. 安装 APK
2. 打开「知微桌面」，点顶部引导条上的「启用」→ 系统弹窗选「设为默认桌面」
   - 若未弹出：设置 → 应用 → 默认应用 → 桌面 → 选择「知微桌面」
3. **长按桌面空白处** 进入设置，所有参数改动即时生效，无需重启

> 若想换回原桌面：设置 → 应用 → 默认应用 → 主屏幕。

---

## 技术栈 / Tech Stack

- Kotlin + Jetpack Compose
- 自建 `ui/ios` 设计体系（不依赖 Material 组件实现 iOS 观感）
- HorizontalPager 分页 + 加权均分网格
- SharedPreferences + StateFlow 配置持久化（改动实时重组）
- LruCache 图标位图缓存
- 自定义 `Shape` 实现超椭圆曲线
- `ActivityOptions.makeScaleUpAnimation` 系统级窗口过渡

## 项目结构 / Structure

```
app/src/main/java/com/zhiwei/launcher/
├── MainActivity.kt              # 桌面入口（HOME Activity）
├── SettingsActivity.kt          # 设置页入口
├── data/
│   ├── LauncherConfig.kt        # 全部可配置项（数据类 + 枚举）
│   ├── ConfigStore.kt           # 持久化 + StateFlow
│   ├── AppRepository.kt         # 应用扫描 / 图标缓存
│   └── AppLauncher.kt           # 带系统展开过渡的启动 / 默认桌面判定
├── anim/
│   ├── LauncherAnimState.kt     # 动画状态机（启动与收缩并行）
│   ├── LauncherModifiers.kt     # 打开 / 进入 / 入场 Modifier
│   └── AnimUtils.kt             # 缓动曲线映射
└── ui/
    ├── LauncherScreen.kt        # 桌面主界面（全平铺分页网格）
    ├── ios/                     # iOS 设计体系
    │   ├── IOS.kt               # 设计令牌
    │   ├── IOSComponents.kt     # 卡片 / 行 / 开关 / 滑块
    │   ├── IOSMore.kt           # 分段控件 / 色板 / 文本框
    │   └── IOSAppPicker.kt      # 应用多选页
    ├── setup/
    │   └── DefaultLauncherPrompt.kt  # 未设为默认桌面时的引导条
    ├── components/              # 图标 / 背景 / 时钟 / Dock / 指示器
    └── settings/                # iOS 风格设置页
```

---

## 版本 / Version

当前版本 `2.0.0`（versionCode 2）

## 包名 / Package

`com.zhiwei.launcher`

## 许可 / License

MIT
