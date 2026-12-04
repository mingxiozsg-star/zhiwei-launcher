# 知微桌面 / Zhiwei Launcher

高度可自定义的 Android 桌面（Launcher），自带可调的打开动画与退出动画。

A highly customizable Android launcher with configurable open/exit animations.

---

## 功能 / Features

### 高度自定义 / Deep Customization

**布局 / Layout**
- 列数、行数（3–7 自由组合）
- 水平 / 垂直间距、页面左右边距

**图标 / Icons**
- 大小、内边距、按压缩放比例
- 形状：原始 / 圆角矩形 / 圆形 / 正方形 / 超椭圆（squircle，真实数学曲线）
- 圆角比例独立可调
- 图标着色（统一染色）、点击振动反馈

**名称标签 / Labels**
- 显示开关、字号、最多行数、四种字重

**停靠栏 / Dock**
- 开关、图标数量、高度、圆角
- 三档材质：无 / 轻玻璃 / 重玻璃

**背景 / Background**
- 纯色 / 渐变（含角度调节）/ 系统壁纸 / 自定义图片
- 壁纸模糊、暗化遮罩强度

**时钟 / Clock**
- 开关、字号、秒显示、日期显示、自定义文字

**其他 / Misc**
- 主题强调色、状态栏显隐、页面指示器
- 应用排序：按名称 / 按安装时间

### 动画 / Animations

**打开应用动画 / Launch Animation** —— 8 种

| 类型 | 说明 |
|---|---|
| 无动画 | 直接切换 |
| 缩放淡出 | 整体缩小并淡出 |
| 纯淡出 | 只做透明度变化 |
| 下坠收缩 | 缩小同时下移 |
| 放大模糊 | 缩小并叠加高斯模糊 |
| 旋转飞出 | 旋转 180° 缩小消失 |
| 上滑消失 | 向上位移淡出 |
| 向图标收拢 | 向被点击图标位置急剧收缩 |

**退出 / 回到桌面动画 / Enter Animation** —— 7 种

无动画、缩放浮现、纯淡入、自下上浮、弹性回弹、模糊聚焦、自上落下

**逐图标入场 / Staggered Intro**
- 单个图标时长、间隔延迟、从下方升起或上方落下

**缓动曲线 / Easing** —— 5 种
- 标准减速、强调曲线、回弹超调、蓄力回抽、线性
- 打开动画与退出动画可分别选择

> 所有动画参数（类型、时长、缓动）均独立可调，且打开/退出两套互不干扰。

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
密钥库通过仓库 Secrets 注入（`SIGNING_KEY_BASE64` / `SIGNING_STORE_PASSWORD` / `SIGNING_KEY_ALIAS` / `SIGNING_KEY_PASSWORD`），
不会出现在仓库中。未配置 Secrets 时 CI 仍可构建，但产物为 unsigned 包。

The keystore is injected via repository Secrets and never committed. Without Secrets the CI still builds, but the output is unsigned.

证书指纹 / Certificate SHA-256：`40:6F:59:13:23:CD:48:E9:7D:74:C0:A4:99:E2:0F:55:A2:E4:50:35:27:8B:75:A1:16:3D:F6:0A:24:38:F5:CA`

> 签名密钥一经发布不可更换，否则用户无法覆盖安装。
> The signing key must never be replaced after release, or users cannot upgrade in place.

---

## 使用 / Usage

1. 安装 APK
2. 按 Home 键 → 系统提示选择桌面 → 选「知微桌面」并设为默认
3. **长按桌面空白处** 进入设置，所有参数改动即时生效，无需重启

> 若想换回原桌面：设置 → 应用 → 默认应用 → 主屏幕。

---

## 技术栈 / Tech Stack

- Kotlin + Jetpack Compose
- Material 3
- HorizontalPager 分页
- SharedPreferences + StateFlow 配置持久化（改动实时重组）
- LruCache 图标位图缓存
- 自定义 `Shape` 实现超椭圆曲线

## 项目结构 / Structure

```
app/src/main/java/com/zhiwei/launcher/
├── MainActivity.kt              # 桌面入口（HOME Activity）
├── SettingsActivity.kt          # 设置页入口
├── data/
│   ├── LauncherConfig.kt        # 全部可配置项（数据类 + 枚举）
│   ├── ConfigStore.kt           # 持久化 + StateFlow
│   └── AppRepository.kt         # 应用扫描 / 图标缓存 / 启动
├── anim/
│   ├── LauncherAnimState.kt     # 三套动画状态机
│   ├── LauncherModifiers.kt     # 打开 / 进入 / 入场 Modifier
│   └── AnimUtils.kt             # 缓动曲线映射
└── ui/
    ├── LauncherScreen.kt        # 桌面主界面
    ├── components/              # 图标 / 背景 / 时钟 / Dock / 指示器
    └── settings/                # 设置页与控件
```

---

## 包名 / Package

`com.zhiwei.launcher`

## 许可 / License

MIT
