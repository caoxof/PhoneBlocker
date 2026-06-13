# PhoneBlocker — pixle9 电话拦截 App

> **拦截陌生骚扰电话，保护每一天的安宁。**

## 功能概览

| 功能 | 说明 |
|------|------|
| 陌生号码拦截 | 自动识别通讯录，非联系人来电按规则处理 |
| 号段拦截 | 按前缀屏蔽营销专线（400、17x、16x 等） |
| 时段拦截 | 设置免打扰时段（支持跨午夜，如 22:00–08:00） |
| 组合规则 | 号段 + 时段叠加，精准过滤 |
| 拦截方式 | 直接挂断 / 静音振铃 / 静默拒接 |
| 拦截记录 | 完整日志，号码 + 命中规则 + 时间 |
| 总开关 | 一键暂停所有拦截，方便临时使用 |

## 项目结构

```
PhoneBlocker/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/pixle9/phoneblocker/
│   │   ├── data/          # Room 数据库（规则 + 日志）
│   │   ├── service/       # PhoneCallScreeningService（核心拦截）
│   │   ├── ui/
│   │   │   ├── rules/     # 规则列表 + 添加对话框
│   │   │   ├── log/       # 拦截日志
│   │   │   └── settings/  # 设置页（权限 + 总开关）
│   │   └── util/          # 联系人查询 + 时间工具
│   └── res/               # 布局 / 导航 / 资源
└── build.gradle
```

## 编译方式

### 前置要求
- Android Studio Hedgehog 或更新版本
- JDK 17
- Android SDK API 34

### 步骤
```bash
cd PhoneBlocker
./gradlew assembleDebug
# APK 输出：app/build/outputs/apk/debug/app-debug.apk

./gradlew assembleRelease
# 正式包（需配置签名 keystore）
```

## 安装与授权（关键步骤）

Android 的 `CallScreeningService` 需要系统级授权，安装后需手动完成：

1. 安装 APK
2. 打开 App → 设置 → 「设置为来电过滤应用」
3. 在系统设置找到 **「默认应用 → 来电过滤」**，选择「电话拦截」
4. 授予联系人、电话状态权限

> **各厂商路径：**
> - **MIUI（小米）**：设置 → 应用 → 默认应用 → 电话助手
> - **ColorOS（OPPO/一加）**：设置 → 应用管理 → 默认应用 → 来电助手
> - **EMUI/HarmonyOS（华为）**：设置 → 应用 → 默认应用 → 来电过滤
> - **原生 Android 10+**：设置 → 应用 → 默认应用 → 来电过滤服务

## 推荐规则配置

| 场景 | 规则类型 | 配置 | 拦截方式 |
|------|---------|------|---------|
| 营销专线 | 号段拦截 | 前缀：`400` | 直接挂断 |
| 虚拟运营商 | 号段拦截 | 前缀：`170`、`171` | 直接挂断 |
| 所有陌生号码 | 陌生来电 | — | 静音振铃 |
| 夜间骚扰 | 时段拦截 | 22:00–08:00 | 静默拒接 |
| 境外号码 | 号段拦截 | 前缀：`00`、`+` | 直接挂断 |

## 技术栈

- **Kotlin** + Coroutines
- **Room** 数据库（本地持久化）
- **Android CallScreeningService** (API 26+)
- **Material Design 3** UI
- **Navigation Component** + Bottom Navigation
- **ViewBinding** + ViewModel + LiveData

## 权限说明

| 权限 | 用途 |
|------|------|
| READ_CONTACTS | 判断来电号码是否在通讯录 |
| READ_PHONE_STATE | 监听来电状态 |
| READ_CALL_LOG | 辅助获取通话记录 |
| ANSWER_PHONE_CALLS | 执行挂断操作 |
| BIND_SCREENING_SERVICE | 注册为系统来电过滤服务 |

## 隐私

所有数据（规则、日志）**本地存储**，不联网，不上传任何号码信息。
