# Bark Notice App API 文档

> 本文档根据当前仓库中的 Spring Boot Controller、DTO、Security 配置和 MyBatis 映射生成。接口行为以代码实现为准，默认后端端口为 `8080`。

## 1. 基本信息

### 1.1 Base URL

```text
http://<host>:8080
```

如果通过前端开发服务器访问，前端通常使用 `/api` 作为代理前缀；直接调用后端时不需要 `/api`：

```text
前端代理：http://<host>:3000/api/notice
后端直连：http://<host>:8080/notice
```

### 1.2 请求约定

- JSON 请求使用 `Content-Type: application/json`。
- URL 查询参数和路径参数必须进行 URL 编码，尤其是通知标题、正文和分组。
- 需要登录的接口使用 JWT：`Authorization: Bearer <token>`。
- 服务使用无状态 JWT，不使用服务端 Session。
- 成功的业务响应通常使用 `code = "000000"`；业务失败通常使用 `code = "999999"`。
- `data` 为 `null` 时，基于 Jackson 的响应可能省略 `data` 字段；Security 直接生成的 401/403 响应会保留 `data: null`。

### 1.3 鉴权规则

| 接口范围 | 鉴权 | 说明 |
| --- | --- | --- |
| `/ping`、`/register` | 否 | 面向 Bark App |
| `/notice/**` | JWT / IP 白名单 / Bearer API Key | 满足任意一种即可放行；默认预置本机回环白名单 |
| `/api-key/**`、`/ip-whitelist/**` | 是（JWT） | API Key（按账号隔离）与 IP 白名单（全局共享）管理 |
| `/auth/login`、`/auth/captcha/**`、`/auth/checkInit`、`/auth/initRegister` | 否 | 登录和首次初始化 |
| `/status/endpoint` | JWT 否，API Token 是 | 必须传 `API-TOKEN` 请求头 |
| `/device/**`、`/user/**`、`/log/**` | 是 | 管理接口 |
| `/auth/info`、`/auth/changePassword`、`/auth/register` | 是 | `/auth/register` 是管理员创建用户接口 |
| `/jellyfin/**` | 是 | 当前 Security 配置未将 Jellyfin 专用接口加入公开白名单 |

`/actuator/**` 和 `/push/**` 在 Security 配置中被放行，但当前仓库没有对应的自定义 Controller；实际是否存在 Actuator 端点取决于依赖和运行配置。

### 1.4 通用响应格式

适用于大多数业务接口：

```json
{
  "code": "000000",
  "msg": "发送成功",
  "data": {}
}
```

字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `code` | string | `000000` 表示业务成功，`999999` 表示通用业务失败，`100001` 表示 IP 被封锁 |
| `msg` | string | 描述信息 |
| `data` | object/array/null | 业务数据 |

以下接口返回 Bark-Server 或状态对象，而不是 `BasicResponse` 包装：`GET /ping`、`GET /register`、`GET /status/endpoint`。

## 2. 通知接口

通知接口会读取设备配置，将消息按每台设备的加密配置加密后转发到 Bark-Server，并写入通知日志。

> 当前实现的 `noticeAll` 查询全部设备，不按 `status` 过滤。因此调用 `/device/stop` 后，设备仍可能被通知；`status` 目前主要用于管理展示和状态统计。

### 2.1 检查 Bark-Server 连通性

```http
GET /ping
```

服务端会透传请求到配置的 Bark-Server：`{BARK_SERVER_URL}/ping`。

响应示例：

```json
{
  "code": 200,
  "message": "pong",
  "timestamp": 1710000000000
}
```

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `code` | integer | Bark-Server 响应码；通常 `200` 表示成功 |
| `message` | string | Bark-Server 消息 |
| `timestamp` | integer | Bark-Server 返回的时间戳 |

### 2.2 GET 查询参数发送通知

```http
GET /notice?title=标题&body=正文&group=分组
```

| 参数 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- |
| `title` | 是 | string | 通知标题，不能为空 |
| `body` | 是 | string | 通知正文，不能为空 |
| `group` | 否 | string | Bark 分组 |

示例：

```bash
curl --get "http://localhost:8080/notice" \
  --data-urlencode "title=部署完成" \
  --data-urlencode "body=生产环境部署成功" \
  --data-urlencode "group=Deploy"
```

### 2.3 路径参数发送通知

```http
GET /notice/{title}/{body}?group={group}
```

| 参数 | 位置 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
| `title` | path | 是 | string | 通知标题；必须 URL 编码 |
| `body` | path | 是 | string | 通知正文；必须 URL 编码 |
| `group` | query | 否 | string | Bark 分组 |

示例：

```text
GET /notice/%E9%83%A8%E7%BD%B2%E5%AE%8C%E6%88%90/%E7%94%9F%E4%BA%A7%E7%8E%AF%E5%A2%83%E6%88%90%E5%8A%9F?group=Deploy
```

### 2.4 JSON 发送通知

```http
POST /notice
Content-Type: application/json
```

请求体：

```json
{
  "title": "部署完成",
  "body": "生产环境部署成功",
  "group": "Deploy",
  "url": "https://example.com/deployment/123"
}
```

| 字段 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- |
| `title` | 是 | string | 通知标题，不能为空 |
| `body` | 是 | string | 通知正文，不能为空 |
| `group` | 否 | string | Bark 分组 |
| `url` | 否 | string | Bark 点击通知时打开的链接 |

示例响应：

```json
{
  "code": "000000",
  "msg": "发送成功",
  "data": {
    "sendNum": 2,
    "successNum": 2
  }
}
```

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `sendNum` | integer | 本次尝试发送的设备配置数量 |
| `successNum` | integer | Bark-Server 返回成功的设备数量 |

注意：即使所有设备发送失败，Controller 仍会返回业务成功格式；请通过 `data.successNum` 和日志判断实际投递结果。

## 3. Bark App 注册接口

### 3.1 注册设备

```http
GET /register?devicetoken={devicetoken}&key={key}
```

此接口用于 Bark App 添加私人服务器时的注册流程。服务会请求 Bark-Server 的注册接口，并在成功后保存或更新本地设备的 `deviceKey`。

| 参数 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- |
| `devicetoken` | 是 | string | Bark App 的 DeviceToken |
| `key` | 是 | string | Bark 注册请求中的 key；当前 Controller 声明为必填 |

响应示例（Bark-Server 原始响应）：

```json
{
  "code": 200,
  "message": "注册成功",
  "timestamp": 1710000000000,
  "data": {
    "key": "device-key",
    "device_key": "device-key",
    "device_token": "device-token"
  }
}
```

当上游返回 `code = 200` 时，本地设备不存在则创建为 `ACTIVE`；已存在则只更新 `deviceKey`。

## 4. 认证与验证码接口

### 4.1 检查系统初始化状态

```http
GET /auth/checkInit
```

响应：

```json
{
  "code": "000000",
  "msg": "检查初始化请求成功",
  "data": {
    "isInit": false
  }
}
```

`isInit = true` 表示数据库中已有至少一个用户。

### 4.2 获取验证码

```http
GET /auth/captcha/generate
```

响应：

```json
{
  "code": "000000",
  "msg": "获取验证码成功",
  "data": {
    "key": "captcha-key",
    "image": "data:image/png;base64,..."
  }
}
```

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `key` | string | 登录时提交为 `captchaKey` |
| `image` | string | 可直接用于 `<img src="...">` 的 PNG Data URL |

验证码有效期为 10 分钟，成功校验后会删除；验证码错误或过期时不能继续使用，验证码不区分大小写。

### 4.3 首次初始化注册

```http
POST /auth/initRegister
Content-Type: application/json
```

请求体：

```json
{
  "username": "admin",
  "password": "change-me",
  "realName": "管理员",
  "email": "admin@example.com",
  "phone": "13800000000"
}
```

| 字段 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- |
| `username` | 是 | string | 用户名，不能为空 |
| `password` | 是 | string | 密码，不能为空 |
| `realName` | 否 | string | 真实姓名 |
| `email` | 否 | string | 邮箱 |
| `phone` | 否 | string | 手机号 |

初始化成功后返回用户信息和 JWT：

```json
{
  "code": "000000",
  "msg": "初始化注册成功",
  "data": {
    "userInfo": {
      "id": 1,
      "username": "admin",
      "realName": "管理员",
      "email": "admin@example.com",
      "phone": "13800000000",
      "status": "ACTIVE",
      "lastLoginTime": null,
      "lastLoginIp": null,
      "createdTime": "...",
      "updatedTime": "..."
    },
    "token": "eyJ..."
  }
}
```

系统已初始化时返回错误：`系统已初始化，不能重复注册`。

### 4.4 登录

```http
POST /auth/login
Content-Type: application/json
```

请求体：

```json
{
  "username": "admin",
  "password": "change-me",
  "captcha": "Ab3x",
  "captchaKey": "captcha-key"
}
```

| 字段 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- |
| `username` | 是 | string | 用户名 |
| `password` | 是 | string | 密码 |
| `captcha` | 是 | string | 验证码内容 |
| `captchaKey` | 是 | string | 获取验证码接口返回的 key |

响应结构与初始化注册相同，`data` 包含 `userInfo` 和 `token`。JWT 默认有效期为 86400 秒（1 天），具体以 `jwt.expiration` 配置为准。

登录失败保护：同一客户端 IP 在 24 小时内累计失败 3 次后封锁 30 天，返回 `code = "100001"`。

### 4.5 获取当前用户信息

```http
GET /auth/info
Authorization: Bearer <token>
```

响应：`data` 为用户对象。密码字段不会返回。

### 4.6 修改当前用户密码

```http
POST /auth/changePassword
Authorization: Bearer <token>
Content-Type: application/json
```

请求体：

```json
{
  "oldPassword": "old-password",
  "newPassword": "new-password"
}
```

| 字段 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- |
| `oldPassword` | 是 | string | 当前密码 |
| `newPassword` | 是 | string | 新密码 |

成功响应：

```json
{
  "code": "000000",
  "msg": "密码修改成功"
}
```

### 4.7 创建普通用户

```http
POST /auth/register
Authorization: Bearer <token>
Content-Type: application/json
```

请求体与 `/auth/initRegister` 相同。成功后返回新用户对象，密码不会返回。用户名已存在时返回错误。

## 5. 设备管理接口

除特别说明外，设备管理接口都需要 JWT。

### 5.1 查询单个设备

```http
GET /device/query?deviceToken={deviceToken}
Authorization: Bearer <token>
```

| 参数 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- |
| `deviceToken` | 是 | string | Bark DeviceToken |

查询成功时 `data` 为完整的 `DeviceConf`。当前实现不会对单设备查询结果中的密钥字段脱敏，请避免将响应暴露给不可信调用方。

### 5.2 查询所有设备

```http
GET /device/queryAll
Authorization: Bearer <token>
```

`data` 为设备配置数组。该接口使用 `DeviceConfDTO`，以下敏感字段会保留前 4 个字符，其余替换为 `*`：`deviceToken`、`deviceKey`、`encodeKey`、`iv`。

### 5.3 创建或更新设备加密配置

```http
POST /device/gen
Authorization: Bearer <token>
Content-Type: application/json
```

请求体：

```json
{
  "deviceToken": "DeviceToken",
  "name": "iPhone",
  "deviceKey": "DeviceKey",
  "algorithm": "AES",
  "model": "CBC",
  "padding": "PKCS7Padding",
  "encodeKey": "",
  "iv": ""
}
```

| 字段 | 必填 | 类型 | 默认值/说明 |
| --- | --- | --- | --- |
| `deviceToken` | 是 | string | Bark DeviceToken，不能为空 |
| `name` | 是 | string | 设备名称，不能为空 |
| `deviceKey` | 是 | string | Bark 注册得到的 DeviceKey，不能为空 |
| `algorithm` | 否 | string | 默认 `AES` |
| `model` | 否 | string | 默认 `CBC` |
| `padding` | 否 | string | 默认 `PKCS7Padding` |
| `encodeKey` | 否 | string | 为空时随机生成 32 位字符串 |
| `iv` | 否 | string | 为空时随机生成 16 位字符串 |

已存在的 `deviceToken` 会更新配置并设为 `ACTIVE`；不存在则创建并设为 `ACTIVE`。成功响应 `data` 为完整的设备配置对象。

### 5.4 激活设备

```http
GET /device/active?deviceToken={deviceToken}
Authorization: Bearer <token>
```

设备存在时将状态改为 `ACTIVE`。

### 5.5 停用设备

```http
GET /device/stop?deviceToken={deviceToken}
Authorization: Bearer <token>
```

设备存在时将状态改为 `STOP`。注意：当前通知实现仍会查询并尝试发送到全部设备，停用状态不会阻止通知投递。

设备状态值：`ACTIVE`、`STOP`。

## 6. 用户管理接口

所有用户管理接口都需要 JWT。

### 6.1 查询用户列表

```http
GET /user/list
Authorization: Bearer <token>
```

`data` 为用户数组，密码字段不会返回。

### 6.2 查询用户详情

```http
GET /user/{id}
Authorization: Bearer <token>
```

路径参数 `id` 为用户 ID。用户不存在时返回 `用户不存在`。

### 6.3 激活用户

```http
POST /user/activate
Authorization: Bearer <token>
Content-Type: application/json
```

请求体：

```json
{
  "userId": 1
}
```

成功时返回 `用户激活成功`。

### 6.4 停用用户

```http
POST /user/deactivate
Authorization: Bearer <token>
Content-Type: application/json
```

请求体与激活用户相同。成功时返回 `用户停用成功`。

用户状态值：`ACTIVE`、`INACTIVE`。停用用户的 JWT 不会通过后续 JWT 过滤器校验。

## 7. 通知日志与统计接口

所有日志接口都需要 JWT。

### 7.1 分页查询日志

```http
GET /log/list
Authorization: Bearer <token>
```

查询参数：

| 参数 | 必填 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| `group` | 否 | string | - | 按通知分组过滤 |
| `beginTime` | 否 | string | - | 创建时间下限，传给 MySQL 比较 |
| `endTime` | 否 | string | - | 创建时间上限，传给 MySQL 比较 |
| `status` | 否 | string | - | 通常为 `SUCCESS` 或 `FAILED` |
| `page` | 否 | integer | `1` | 小于 1 时重置为 1 |
| `pageSize` | 否 | integer | `10` | 小于 1 或大于 100 时重置为 10 |

示例：

```text
GET /log/list?group=Deploy&status=SUCCESS&page=1&pageSize=20
```

响应：

```json
{
  "code": "000000",
  "msg": "获取日志列表成功",
  "data": {
    "data": [
      {
        "id": 1,
        "deviceKey": "device-key",
        "url": "http://bark-server/device-key",
        "title": "部署完成",
        "body": "生产环境部署成功",
        "group": "Deploy",
        "result": "{...}",
        "status": "SUCCESS",
        "recCreateTime": "...",
        "recUpdateTime": "..."
      }
    ],
    "total": 1,
    "pages": 1,
    "pageNum": 1,
    "pageSize": 20
  }
}
```

日志中的 `deviceKey`、请求 URL、通知正文和上游原始结果可能包含敏感信息，应限制管理接口访问权限。

### 7.2 按日期统计

```http
GET /log/count/date?dateType=day&beginTime={beginTime}&endTime={endTime}
Authorization: Bearer <token>
```

| 参数 | 必填 | 默认值 | 可选值/说明 |
| --- | --- | --- | --- |
| `dateType` | 否 | `day` | `year`、`month`、`day`；其他值按 `day` 处理 |
| `beginTime` | 否 | - | 创建时间下限 |
| `endTime` | 否 | - | 创建时间上限 |

`data` 数组元素格式：

```json
{
  "dateGroup": "2025-03-01",
  "count": 10,
  "successCount": 8,
  "failedCount": 2
}
```

`dateGroup` 在 `year`、`month`、`day` 下分别为 `YYYY`、`YYYY-MM`、`YYYY-MM-DD`。

### 7.3 按状态统计

```http
GET /log/count/status?beginTime={beginTime}&endTime={endTime}
Authorization: Bearer <token>
```

`data` 数组元素格式：

```json
{
  "name": "SUCCESS",
  "value": 8
}
```

### 7.4 按分组统计

```http
GET /log/count/group?beginTime={beginTime}&endTime={endTime}
Authorization: Bearer <token>
```

`data` 数组元素格式：

```json
{
  "name": "Deploy",
  "value": 8
}
```

未设置分组时，名称为 `未分组`。

### 7.5 按设备统计

```http
GET /log/count/device?beginTime={beginTime}&endTime={endTime}
Authorization: Bearer <token>
```

`data` 数组元素格式：

```json
{
  "name": "iPhone",
  "value": 8
}
```

无法关联设备名称时，名称为 `未知设备`。

## 8. Jellyfin 接口

### 8.1 通用 Webhook

Jellyfin 可以直接把 JSON Webhook 发送到公开的：

```http
POST /notice
Content-Type: application/json
```

请求体可以使用 Jellyfin 模板：

```json
{
  "group": "Jellyfin",
  "title": "Jellyfin {{NotificationType}}",
  "body": "用户：{{NotificationUsername}}\n媒体：{{{Name}}}\n设备：{{DeviceName}}"
}
```

### 8.2 专用 Jellyfin Webhook

```http
POST /jellyfin/notice
Authorization: Bearer <token>
Content-Type: application/json
```

请求体：

```json
{
  "notificationType": "PlaybackStart",
  "itemType": "Episode",
  "seriesName": "三体",
  "seasonNumber": "01",
  "episodeNumber": "02",
  "name": "倒计时",
  "year": "2025",
  "deviceName": "Apple TV",
  "notificationUsername": "admin"
}
```

| 字段 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- |
| `notificationType` | 是 | string | 支持 `ItemAdded`、`PlaybackStart`、`PlaybackStop` |
| `itemType` | 是 | string | 支持 `Episode`、`Movie` |
| `seriesName` | 否 | string | 剧集名称 |
| `seasonNumber` | 否 | string | 季编号 |
| `episodeNumber` | 否 | string | 集编号 |
| `name` | 否 | string | 资源名称 |
| `year` | 否 | string | 年份 |
| `deviceName` | 否 | string | 播放设备名称 |
| `notificationUsername` | 否 | string | Jellyfin 用户名 |

生成规则：

- `Episode`：正文基础格式为 `电视剧：{seriesName}.S{seasonNumber}E{episodeNumber}.{name}`。
- `Movie`：正文基础格式为 `电影：{name}({year})`。
- `ItemAdded`：标题为 `🎬 Jellyfin 增加`。
- `PlaybackStart`：标题为 `🎬 Jellyfin 播放`，并在正文前后追加用户和设备信息。
- `PlaybackStop`：标题为 `🎬 Jellyfin 暂停`，并在正文前后追加用户和设备信息。

响应为普通通知响应，格式与 `POST /notice` 相同。当前实现会把专用 Jellyfin 通知发送到全部设备。

## 9. 状态接口

### 9.1 获取服务状态

```http
GET /status/endpoint
API-TOKEN: <BARK_SERVER_TOKEN>
```

此接口不要求 JWT，但必须传入 `API-TOKEN`，且值必须与服务配置中的 `BARK_SERVER_TOKEN`（开发环境对应 `api.token`）一致。

成功或 token 不正确时都返回 HTTP 200 的状态对象：

```json
{
  "status": "在线",
  "activeDeviceNum": 1,
  "allDeviceNum": 2
}
```

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `status` | string | `在线`、`离线` 或 token 错误时的 `未授权` |
| `activeDeviceNum` | integer | 状态为 `ACTIVE` 的设备数 |
| `allDeviceNum` | integer | 全部设备数 |

服务状态由后端访问 Bark-Server `/ping` 的结果决定。

## 10. 错误处理

### 10.1 业务错误

```json
{
  "code": "999999",
  "msg": "用户名或密码错误"
}
```

常见错误消息包括：

| code | 示例消息 | 触发场景 |
| --- | --- | --- |
| `999999` | `未授权`、`设备不存在`、`用户名或密码错误` | 通用业务错误 |
| `100001` | `IP已被封锁，请30天后再试` | IP 登录失败达到 3 次 |
| `999999` | `标题不能为空`、`消息不能为空` | JSON 参数校验失败 |
| `999999` | `缺少必填参数: title` | 缺少 GET 必填参数 |
| `999999` | `请求参数格式错误，请检查JSON格式或参数类型` | JSON 无法解析 |

### 10.2 HTTP 401/403

未携带 JWT、JWT 无效或用户已停用时，Spring Security 返回 HTTP `401`，常见响应为：

```json
{
  "code": "999999",
  "msg": "未授权，请登录",
  "data": null
}
```

访问被拒绝时返回 HTTP `403`：

```json
{
  "code": "999999",
  "msg": "无权限访问",
  "data": null
}
```

## 11. 典型调用流程

### 11.1 管理员初始化

```text
GET  /auth/checkInit
GET  /auth/captcha/generate
POST /auth/initRegister
```

初始化响应中的 `data.token` 可直接用于后续管理接口。

### 11.2 配置 Bark 设备

```text
GET  /register?devicetoken=...&key=...
POST /device/gen
```

`/device/gen` 需要补充设备名称和加密配置；`encodeKey`、`iv` 为空时由服务自动生成。

### 11.3 发送通知

```text
POST /notice
```

该接口公开放行，适合供 CI/CD、Jellyfin 和其他 webhook 系统调用。生产环境建议在反向代理层增加来源限制、HTTPS 和访问频率控制。
