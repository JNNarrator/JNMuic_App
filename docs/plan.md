# JNMusic App 开发计划

## 项目概况
- **项目名称**: JNMusic（听歌 App）
- **框架**: Kuikly (腾讯跨平台框架) + Kotlin Multiplatform
- **目标平台**: iOS（当前）/ Android（后续）
- **后端 API**: Spring Boot @ http://127.0.0.1:19001/music/api/v1
- **Bundle ID**: vip.jnmusic.app
- **最低版本**: iOS 14.0

## 技术栈
- **Kotlin**: 1.9.23
- **Kuikly**: 2.1.1-1.9.22
- **KSP**: 1.9.23-1.0.20
- **Gradle**: 8.10
- **网络**: Ktor Client 2.3.10 + kotlinx-serialization
- **播放器**: AVFoundation（iOS 原生）
- **本地存储**: multiplatform-settings
- **构建**: Xcode 26.2 + CocoaPods 1.16.2
- **代理**: Reqable CA 已导入 Java truststore（绕过代理 SSL 拦截）

## 开发里程碑

### M1 ✅ 项目脚手架 & 构建验证（已完成）
- [x] Kuikly KMP 项目结构搭建（iOS 版）
- [x] Gradle 构建通过（resolve SSL + 依赖 + 编译）
- [x] shared podspec 生成
- [x] CocoaPods 集成 (OpenKuiklyIOSRender 2.1.1, SDWebImage)
- [x] Xcode 工作区就绪

### M2 ✅ 后端数据层（已完成）
- [x] API Client（GET/POST/PUT/DELETE + 设备头）
- [x] 数据模型（TrackDTO, TrackSummaryDTO, MediaUrlDTO, PagedData等）
- [x] 接口实现：
  - [x] `GET /tracks/search` 搜索歌曲
  - [x] `GET /tracks/{id}` 歌曲详情
  - [x] `GET /tracks/batch` 批量元数据
  - [x] `GET /tracks/{id}/media-url` 播放地址
  - [x] `POST /history` 播放历史
  - [x] `POST /favorites` 收藏
  - [x] `GET /favorites` 收藏列表
  - [x] `DELETE /favorites/{id}` 取消收藏
  - [x] `GET /favorites/{id}/exists` 检查收藏状态
  - [x] `GET /search-history` 搜索历史
  - [x] `POST /search-history` 保存搜索关键词
  - [x] `DELETE /search-history` 清空搜索历史
  - [x] `PUT /queue` 重建播放队列
  - [x] `GET /queue` 获取队列
  - [x] `POST /queue/items` 追加到队列
  - [x] `DELETE /queue/items/{id}` 从队列移除

### M3 页面 & UI 开发
- [x] **路由页面** RouterPage (router) — 导航入口
- [x] **首页** HomePage — 歌曲发现 / 推荐（列表 + 搜索入口 + 播放跳转）
- [x] **搜索页面** SearchPage — 关键词搜索 + 搜索历史（含清空）
- [x] **歌曲详情页** DetailPage — 封面 + 播放/暂停 + 跳转全屏播放
- [x] **播放器页** PlayerPage — 全屏播放（进度条 + 播放/暂停/上下曲）
- [x] **收藏页** FavoritesPage — 收藏列表 + 取消收藏
- [x] **播放队列页** QueuePage — 队列展示 + 移除
- [x] **播放历史页** HistoryPage — 历史列表 + 清空
- [x] **矢量图标体系** Icons（Canvas 手绘图标，替代 emoji，解决 iOS 端渲染成 `?` 的问题；已修复 Canvas 拦截触摸的问题）

### M4 播放器核心功能
- [x] 播放/暂停（AVPlayer + `MusicPlayer` 封装，接入首页/详情/播放器页）
- [x] 上一首 / 下一首（`PlaybackController` 队列驱动，跨页共享）
- [x] 进度条拖拽（Slider begin/progress/end + `MusicPlayer.seekTo`）
- [x] 循环模式（LIST / SINGLE / SHUFFLE，播放器页可切换）
- [x] 后台播放（`Info.plist` 声明 `UIBackgroundModes=audio`，AVAudioSession playback 类别）
- [x] 锁屏控制（`MPRemoteCommandCenter` play/pause/next/prev + `MPNowPlayingInfoCenter` 元数据）

### M5 体验优化（后续）
- [ ] 搜索防抖与本地缓存
- [ ] 播放队列持久化
- [ ] 歌曲详情歌词展示
- [ ] UI 动效 & 过渡动画
- [x] 错误处理 & 空状态（各页面统一 `⚠️ 图标 + 文案 + 重试胶囊` / 空态大图标）

## 当前状态

**M1 / M2 / M3 / M4 已完成，进入 M5 体验优化**
- ✅ Gradle 构建通过（Ktor/Kuikly/KSP 等依赖）
- ✅ CocoaPods 集成完成（`pod install` OK）
- ✅ Xcode workspace 可用，`xcodebuild` 打包并部署到 iPhone 17 Pro (iOS 26.3) 模拟器通过
- ✅ 后端数据层全部实现
- ✅ 全部 8 个页面（Router / Home / Search / Detail / Player / Favorites / Queue / History）已可用
- ✅ Canvas 矢量图标体系 (`vip.jnmusic.ui.icons.Icon` + `IconName`) 落地
- ✅ 播放器核心：播放/暂停、上下曲、Seek、循环模式、后台播放、锁屏控制全部打通
- ⏳ 待推进：歌词展示、UI 动效、搜索防抖、队列持久化

### 最近变更（2026-07-06）
- 引入 `PlaybackController` 单例（`commonMain`），统一管理队列、`currentIndex`、`LoopMode`（LIST/SINGLE/SHUFFLE）、`isPlaying` 等状态流，各页面共享同一 `MusicPlayer` 实例
- 播放器页 Slider 接入 begin/progress/end 拖拽事件，拖动时暂停轮询，抬手后 `seekTo`；Timer 500ms 轮询更新进度
- iOS 端 `MusicPlayer` 集成 `MPRemoteCommandCenter`（play/pause/next/prev）+ `MPNowPlayingInfoCenter`（标题/艺术家/专辑/时长/进度），锁屏与控制中心可控
- `Info.plist` 添加 `UIBackgroundModes: [audio]`，AVAudioSession 设置为 `.playback` 类别，锁屏后音频继续
- 用 Canvas 矢量图标替换所有 emoji（🎵🔍⚠️🕒♥✕⏮⏭⏸▶ 等），修复 iOS 上部分 emoji 显示成 `?` 的问题
- 图标 Canvas 默认 `touchEnable(false)`，避免遮挡外层按钮点击（此前播放页按钮点不动即为此因）
- 各页面统一图标+文本组合按钮、圆角/间距调优，封面圆角从 8f 提到 12f

## 注意事项
- 系统使用 Reqable 代理（9000 端口），已通过自定义 truststore 解决 SSL 问题
- 恢复构建需要设置: `-Djavax.net.ssl.trustStore=/tmp/custom_truststore -Djavax.net.ssl.trustStorePassword=changeit`
- 这些参数在 `gradle.properties` 中已配置
