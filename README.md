<img src="docs/project-cover.png" width="100%" alt="星轨面板 · Orbit Widgets">

**基于 RemoteViews 的 Android 组件集，包含时钟、天气、设备状态、双历月历和铭牌。**

各组件采用不同的刷新方式。时钟由系统更新，天气和设备状态支持点按刷新，月历通过 Android ICU 计算农历日期。静态铭牌无需定时任务。

![星轨面板预览](preview.png)

## 把壁纸留给桌面

| 组件 | 操作 | 实现 |
| --- | --- | --- |
| 时钟 | 跟随系统时间 | `TextClock` 直接显示日期和时间 |
| 天气 | 轻触定位并刷新 | 当前温度、天气及未来三天预报 |
| 状态 | 轻触刷新 | 电量、电池温度、可用存储 |
| 月历 | 左右翻月，点标题回本月 | 公历、农历与今天的标记 |
| 铭牌 | 在源码中换图 | 仅使用静态布局，无周期任务 |

月历点击日期区尝试打开 `com.android.calendar`，不会读取日程。其他日历包名需要调整 [Month.java](src/Month.java) 与清单的 `queries`。铭牌可替换 [wordmark.png](res/drawable-nodpi/wordmark.png)，请使用自己有权展示的透明图片。

## 天气与隐私

只有天气组件需要网络。首次添加以哈尔滨南岗区作为演示地点。手动刷新可选择授予大致位置权限，坐标保留两位小数后交给系统地理编码器，并随 HTTPS 请求发往 [Open-Meteo](https://open-meteo.com/)。位置和预报缓存在应用私有目录，后续自动更新会复用上次位置。撤销定位不会清空缓存，需要移除天气组件并清除应用数据才能重置。系统可能延后刷新。

天气端点面向非商业用途，商业部署前请核对[服务条款与资费](https://open-meteo.com/en/pricing)。

## Android 构建

使用 JDK 17、Android SDK 35、Gradle 8.9，在仓库根目录运行 `gradle assembleDebug`。项目使用 Android Gradle Plugin 8.7.3，不含 Gradle Wrapper 和发布签名。调试包位于 `build/outputs/apk/debug/`。 安装后从桌面的小组件列表添加，应用没有单独的启动页。

---

[黄震阳 · Walden](https://huangzhenyang.cn/)　·　[更多项目](https://github.com/pythonwalden)

此仓库未附开源许可证。商业使用或再分发请先联系作者取得授权。
