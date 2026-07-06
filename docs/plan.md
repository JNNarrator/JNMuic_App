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
- [ ] **路由页面** RouterPage (router) — 导航入口
- [ ] **首页** HomePage — 歌曲发现 / 推荐
- [ ] **搜索页面** SearchPage — 搜索 + 搜索历史
- [ ] **歌曲详情页** DetailPage — 封面 + 歌词 + 操作
- [ ] **播放器页** PlayerPage — 全屏 / Mini 播放器
- [ ] **收藏页** FavoritesPage — 收藏列表
- [ ] **播放队列页** QueuePage — 队列管理
- [ ] **播放历史页** HistoryPage — 听歌历史

### M4 播放器核心功能
- [ ] 播放/暂停/上一首/下一首
- [ ] 进度条拖拽（Seek）
- [ ] 循环模式（单曲/列表/随机）
- [ ] 后台播放
- [ ] 锁屏控制

### M5 体验优化（后续）
- [ ] 搜索防抖与本地缓存
- [ ] 播放队列持久化
- [ ] 歌曲详情歌词展示
- [ ] UI 动效 & 过渡动画
- [ ] 错误处理 & 空状态

## 当前状态

**构建系统完全就绪** 🎉
- ✅ Gradle 构建通过（包含 Ktor/Kuikly/KSP 等依赖）
- ✅ CocoaPods 集成完成（pod install 成功）
- ✅ Xcode workspace 可用
- ✅ 后端数据层全部实现
- ⏳ UI 开发待开始

## 注意事项
- 系统使用 Reqable 代理（9000 端口），已通过自定义 truststore 解决 SSL 问题
- 恢复构建需要设置: `-Djavax.net.ssl.trustStore=/tmp/custom_truststore -Djavax.net.ssl.trustStorePassword=changeit`
- 这些参数在 `gradle.properties` 中已配置
