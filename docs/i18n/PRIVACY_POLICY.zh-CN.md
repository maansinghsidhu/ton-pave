# 隐私政策 — TonPave

**生效日期：** 2026年12月28日  
**开发商：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**联系邮箱：** maanindersinghsidhu@gmail.com

## 1. 本地优先的数据存储
TonPave 使用 Android Room 和 DataStore 将车道估算、拌合站级配预设以及承包商资料设置在本地设备上存储。核心的沥青、碎石及运输计算在无账号情况下100%离线运行。

## 2. 可选的云同步与 Google 登录
如果您选择在设置中登录 Google 账号，TonPave 仅会使用 Firebase 认证（Identity Platform 租户 `ton-pave-kgnan`）和 Cloud Firestore (`ton-pave`) 在您的多台设备间同步已保存的铺设报价。您的数据严格限定在您的已认证用户 ID 范围内。

## 3. 可选的 AI 地磅单扫描器
当您显式通过 Android 照片选择器选择一张照片以解析拌合站地磅单或车道草图时，所选图片将被发送至 Firebase AI Logic (`gemini-2.5-flash`)，仅用于提取混合物密度、拌合站单价及尺寸。TonPave 绝不会请求后台存储或相机权限。

## 4. 订阅与计费
应用内购及订阅（`tonpave_pro_monthly`、`tonpave_pro_yearly`、`tonpave_pro_lifetime`）由 Google Play 结算安全处理。我们不收集或存储支付卡号信息。

## 5. 数据删除
您随时可以在应用内删除已保存的报价，或发送电子邮件至 `maanindersinghsidhu@gmail.com` 请求删除云端同步的记录。