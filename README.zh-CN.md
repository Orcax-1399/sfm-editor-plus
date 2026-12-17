# SFM Editor Plus

[English](README.md) · [下载 v0.2.0 测试版](https://github.com/Orcax-1399/sfm-editor-plus/releases/tag/v0.2.0) · [反馈问题](https://github.com/Orcax-1399/sfm-editor-plus/issues)

在超级工厂管理器 **V1 文本编辑器**里按 **Ctrl + I**，输入 `@mekanism 氧`，选中化学品后按回车，就能在光标处插入 `chemical:mekanism:oxygen`。先选中文字可以直接替换，剪贴板内容保持不变。

![搜索氧并区分同名的流体和化学品](docs/zh/search.png)

## 安装

1. 使用 Minecraft Java 1.21.1、NeoForge 21.1.x 和 [Super Factory Manager 4.34.0](https://modrinth.com/mod/super-factory-manager)。当前版本仅适配这一版 SFM。
2. 将旧版移出客户端的 `mods`，放入 `sfm-editor-plus-1.21.1-0.2.0.jar` 后启动。服务端无需加装本附属。
3. 进入管理器文本编辑器，通过左下角 **#** 选择 **V1**。V2、智造工坊和节点编辑器暂不支持。

安装 Mekanism 可搜索化学品，安装 Just Enough Characters 可通过 PinIn 搜索拼音和首字母。两者均为可选模组。0.2.0 起无需安装 sfmgui。界面跟随游戏语言，提供简体中文和英文。

## 快捷键

在 **选项 → 控制 → 按键绑定 → SFM Editor Plus（编辑器增强）** 修改下列四个动作，也可绑定鼠标侧键。仅当 V1 代码框获得焦点时生效。如果其他模组全局注册了相同组合，游戏可能标红，实际发生冲突时可自行改键。

| 默认按键 | 功能 |
| --- | --- |
| Ctrl + I | 按名称、拼音、注册 ID 或 `@模组ID` 搜索资源 |
| Ctrl + L | 查询磁盘和当前代码里的标签，显示方块数或未绑定状态 |
| Ctrl + 空格 | 手动请求语法及标签提示 |
| Tab | 接受补全，无候选或有选区时保留缩进 |

资源弹窗内用 **Tab / Shift + Tab** 切换类别，方向键或滚轮选中候选，按 **Enter** 插入，按 **Esc** 取消。弹窗内这些导航键固定。

![磁盘和代码标签](docs/zh/labels.png)

代码中出现但尚未关联方块的标签会标为未绑定。未完成或语法有误的语句可能无法提取标签。插入时会按需添加双引号，绑定方块和保存程序仍由玩家操作。

SFM 自带提示为 OFF 时，默认按输入前缀显示建议。可在 `config/sfmplus-client.toml` 设置 `autoComplete = false` 关闭该功能。0.1.0 的自定义组合键需要在[游戏按键菜单](docs/zh/controls.png)重新设置。SFM 自带的接受建议键仍独立生效。

## 开发

[构建和测试](docs/development.md) · [MIT 许可证](LICENSE)

本项目是独立附属。项目发起人提出功能需求，Codex 生成代码、测试、翻译和文档。截图来自运行中的游戏客户端。
