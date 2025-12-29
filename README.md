# 🍲 Hotpot Master (火锅大师)

> **拒绝把毛肚煮老！你的智能火锅伴侣。**
> Don't let your premium beef get tough! Your smart hotpot companion.

<div align="center">
    <img src="https://img.shields.io/badge/Platform-Android-green?style=flat-square" alt="Platform" />
    <img src="https://img.shields.io/badge/Language-Java-orange?style=flat-square" alt="Language" />
    <img src="https://img.shields.io/badge/Tools-Android_Studio-blue?style=flat-square" alt="Tools" />
</div>

## 📖 项目简介 (Introduction)

**Hotpot Master** 是一款专为火锅场景设计的极简 Android 计时工具。

吃火锅时，我们经常因为聊天而忘记锅里的食材，导致昂贵的雪花肥牛变老、毛肚变硬。这款 App 旨在解决这个问题：通过直观的 **点击交互** 和 **智能排序算法**，让你精准把控每一种食材的最佳口感。

## ✨ 核心功能 (Features)

* **⏱️ 一键计时**：点击食材卡片立即开始倒计时，无需繁琐设置。
* **🧠 智能排序**：
    * 正在煮的食材会自动**置顶**，一目了然。
    * 计时结束后，食材自动归位，不打乱菜单原本的分类节奏。
* **🔔 多重反馈**：
    * **视觉**：卡片颜色变化（⚪ 闲置 -> 🔴 烹饪中 -> 🟢 可食用）。
    * **触觉**：计时结束手机震动提醒。
    * **听觉**：清脆的“叮”声提示音。
* **🔍 极速搜索**：内置 70+ 种常见火锅食材，通过顶部搜索栏可快速定位目标。
* **📱 沉浸式体验**：适配全面屏，顶部沉浸式状态栏设计，视觉更通透。

## 📸 界面预览 (Screenshots)

| 主界面 (Main) | 计时中 (Cooking) | 搜索功能 (Search) |
|:---:|:---:|:---:|
| <img src="screenshot_1.jpg" width="260"/> | <img src="screenshot_2.jpg" width="260"/> | <img src="screenshot_3.jpg" width="260"/> |


## 🛠️ 技术栈 (Tech Stack)

* **开发语言**：Java
* **开发环境**：Android Studio
* **核心组件**：
    * `RecyclerView` & `GridLayoutManager`：实现高效的网格列表。
    * `CountDownTimer`：实现多线程精准倒计时。
    * `SearchView`：实现实时数据筛选。
    * `Material Design`：使用 CardView 和圆角设计构建现代 UI。
* **算法逻辑**：自定义 `Comparator` 实现基于状态（计时中/已完成/闲置）和原始索引的混合排序逻辑。

## 🚀 快速开始 (Getting Started)

1.  克隆项目到本地：
    ```bash
    git clone [https://github.com/gaosheng293/HotpotMaster.git]
    ```
2.  使用 **Android Studio** 打开项目根目录。
3.  等待 Gradle Sync 完成。
4.  连接 Android 手机或启动模拟器。
5.  点击 **Run** (▶️) 按钮即可运行。

## 📂 项目结构 (Project Structure)

```text
com.example.hotpotmaster
├── Ingredient.java        // 数据模型：定义食材属性、状态、排序索引
├── IngredientAdapter.java // 适配器：核心逻辑，包含倒计时管理、点击事件、UI刷新
└── MainActivity.java      // 主界面：数据初始化、搜索逻辑、生命周期管理
📝 待办计划 (To-Do)
[x] 基础计时功能

[x] 智能排序算法

[x] 搜索功能

[ ] 自定义添加食材功能

[ ] “七上八下”语音助手模式

📄 许可证 (License)
本项目采用 MIT 许可证，详情请参阅 LICENSE 文件。

Made with ❤️ and 🍲 by sheng
