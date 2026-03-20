# See Again 论坛 API 接口文档

## 一、概述

本文档详细描述了「看见」无障碍生活服务平台的后端 API 接口规范。前端项目位于 `FrontEnd/see_again_fd`，后端项目位于 `BackEnd/SeeAgainBackEnd`。

### 1.1 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 核心框架 | Spring Boot 3.5.5 | 基于 Java 17 |
| 安全框架 | Spring Security + JWT | 双令牌认证体系 |
| ORM框架 | MyBatis-Plus 3.5.7 | 简化数据库操作 |
| 数据库 | MySQL 8.0 | 关系型数据库 |
| 缓存 | Redis | 会话缓存（可选） |

### 1.2 认证机制

后端采用 JWT（JSON Web Token）进行身份认证：

- **用户令牌**：用于普通用户操作，有效期 8.3 天
- **管理员令牌**：用于后台管理操作，有效期 8.3 天

请求时需要在 Header 中携带令牌：

```
authentication: <用户JWT令牌>    // 用户端接口
token: <管理员JWT令牌>           // 管理端接口
```

### 1.3 统一响应格式

所有接口返回统一格式的 JSON 数据：

```json
{
  "code": 1,        // 1=成功，0=失败
  "msg": "操作成功", // 消息描述
  "data": {}        // 返回数据（可选）
}
```

### 1.4 错误码说明

| 错误码 | 说明 |
|--------|------|
| 1001 | 账号不存在 |
| 1002 | 密码错误 |
| 1003 | 用户名已存在 |
| 1004 | 邮箱已被注册 |
| 2001 | 权限不足 |

---

## 二、用户相关接口

**接口基础路径**：`/api/user/user`

### 2.1 用户登录

**请求路径**：`POST /user/user/login`

**请求参数**（JSON）：

```json
{
  "username": "string",   // 用户名（必填）
  "password": "string"    // 密码（必填，MD5加密传输）
}
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": {
    "userId": 1,
    "name": "张三",
    "username": "zhangsan",
    "email": "zhangsan@example.com",
    "avatar": "https://example.com/avatar.jpg",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

**错误响应**：

```json
{
  "code": 0,
  "msg": "账号不存在",
  "data": null
}
```

### 2.2 用户注册

**请求路径**：`POST /user/user/register`

**请求参数**（JSON）：

```json
{
  "username": "string",   // 用户名（必填，唯一）
  "name": "string",       // 昵称（可选，默认等于用户名）
  "password": "string",   // 密码（必填）
  "mail": "string"        // 邮箱（可选）
}
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": null
}
```

**错误响应**：

```json
{
  "code": 0,
  "msg": "用户名已存在",
  "data": null
}
```

### 2.3 获取用户信息

**请求路径**：`GET /user/user/info`

**请求参数**（Query）：

```
userId: number  // 用户ID（必填）
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": {
    "userId": 1,
    "name": "张三",
    "username": "zhangsan",
    "email": "zhangsan@example.com",
    "avatar": "https://example.com/avatar.jpg"
  }
}
```

### 2.4 更新用户信息

**请求路径**：`PUT /user/user/update`

**请求参数**（JSON）：

```json
{
  "userId": 1,           // 用户ID（必填）
  "name": "string",      // 昵称（可选）
  "avatar": "string",     // 头像URL（可选）
  "profile": "string"    // 个人简介（可选）
}
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": null
}
```

### 2.5 修改密码

**请求路径**：`PUT /user/user/password`

**请求参数**（JSON）：

```json
{
  "userId": 1,              // 用户ID（必填）
  "oldPassword": "string",  // 原密码（必填）
  "newPassword": "string"   // 新密码（必填）
}
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": null
}
```

---

## 三、问答社区接口

### 3.1 问题分类

**接口基础路径**：`/api/category`

#### 3.1.1 获取分类列表

**请求路径**：`GET /category/list`

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": [
    {
      "categoryId": 1,
      "name": "综合推荐",
      "description": "综合推荐内容",
      "icon": "Monitor"
    },
    {
      "categoryId": 2,
      "name": "盲文技术问答",
      "description": "盲文相关技术问题讨论",
      "icon": "QuestionFilled"
    }
  ]
}
```

### 3.2 问题管理

**接口基础路径**：`/api/qa/question`

#### 3.2.1 创建问题

**请求路径**：`POST /qa/question/create`

**请求参数**（JSON）：

```json
{
  "title": "string",       // 问题标题（必填，建议以问号结尾）
  "content": "string",     // 问题内容（必填，支持HTML）
  "authorId": 1,           // 作者ID（必填）
  "categoryId": 1,          // 分类ID（可选）
  "tags": ["盲文", "学习"]  // 标签数组（可选）
}
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": null
}
```

#### 3.2.2 获取问题列表

**请求路径**：`GET /qa/question/list`

**请求参数**（Query）：

```
page: number        // 页码（默认1）
size: number        // 每页数量（默认20）
categoryId: number  // 分类ID（可选）
sort: string        // 排序方式（默认new）
                    //   - new: 最新
                    //   - hot: 热门
                    //   - unanswered: 待回答
keyword: string     // 搜索关键词（可选）
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": {
    "records": [
      {
        "questionId": 1,
        "title": "如何使用读屏软件浏览网页？",
        "content": "我是一名视障人士...",
        "authorId": 1,
        "authorName": "张三",
        "authorAvatar": "https://example.com/avatar.jpg",
        "categoryId": 2,
        "categoryName": "盲文技术问答",
        "tags": "[\"读屏软件\",\"无障碍\"]",
        "views": 120,
        "likes": 5,
        "answers": 8,
        "isSolved": 1,
        "acceptedAnswerId": 10,
        "createTime": "2024-01-15T10:30:00",
        "createTimeStr": "2024-01-15 10:30"
      }
    ],
    "total": 100,
    "size": 20,
    "current": 1,
    "pages": 5
  }
}
```

#### 3.2.3 获取问题详情

**请求路径**：`GET /qa/question/detail`

**请求参数**（Query）：

```
questionId: number  // 问题ID（必填）
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": {
    "questionId": 1,
    "title": "如何使用读屏软件浏览网页？",
    "content": "<p>我是一名视障人士，想学习如何使用读屏软件浏览网页...</p>",
    "authorId": 1,
    "authorName": "张三",
    "authorAvatar": "https://example.com/avatar.jpg",
    "categoryId": 2,
    "categoryName": "盲文技术问答",
    "tags": "[\"读屏软件\",\"无障碍\"]",
    "views": 121,
    "likes": 5,
    "answers": 8,
    "isSolved": 1,
    "isLiked": false,
    "createTime": "2024-01-15T10:30:00",
    "createTimeStr": "2024-01-15 10:30"
  }
}
```

#### 3.2.4 点赞问题

**请求路径**：`POST /qa/question/like`

**请求参数**（Query）：

```
questionId: number  // 问题ID（必填）
userId: number      // 用户ID（必填）
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": null
}
```

### 3.3 回答管理

**接口基础路径**：`/api/qa/answer`

#### 3.3.1 创建回答

**请求路径**：`POST /qa/answer/create`

**请求参数**（JSON）：

```json
{
  "questionId": 1,     // 问题ID（必填）
  "authorId": 1,       // 作者ID（必填）
  "content": "string"  // 回答内容（必填，支持HTML）
}
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": null
}
```

#### 3.3.2 获取回答列表

**请求路径**：`GET /qa/answer/list`

**请求参数**（Query）：

```
questionId: number  // 问题ID（必填）
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": [
    {
      "answerId": 1,
      "questionId": 1,
      "authorId": 2,
      "authorName": "李四",
      "authorAvatar": "https://example.com/avatar2.jpg",
      "content": "<p>推荐你使用以下几款读屏软件...</p>",
      "likes": 15,
      "isAccepted": 1,
      "createTime": "2024-01-15T11:00:00",
      "createTimeStr": "2024-01-15 11:00"
    }
  ]
}
```

**说明**：回答列表按「已采纳的回答优先，然后按时间升序」排序。

#### 3.3.3 点赞回答

**请求路径**：`POST /qa/answer/like`

**请求参数**（Query）：

```
answerId: number  // 回答ID（必填）
userId: number    // 用户ID（必填）
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": null
}
```

#### 3.3.4 采纳回答

**请求路径**：`POST /qa/answer/accept`

**请求参数**（Query）：

```
answerId: number          // 回答ID（必填）
questionAuthorId: number  // 问题作者ID（必填，用于权限校验）
```

**成功响应**：

```json
{
  "code": 1,
  "msg": "操作成功",
  "data": null
}
```

**业务规则**：

- 只有问题的作者可以采纳回答
- 采纳后会取消该问题之前的采纳答案
- 问题状态自动更新为「已解决」

---

## 四、地点相关接口

**说明**：前端已移除「无障碍地图」功能，但后端仍保留此模块以备后用。

**接口基础路径**：`/api/place`

### 4.1 获取地点列表

**请求路径**：`GET /place/list`

**请求参数**（Query）：

```
page: number       // 页码（默认1）
size: number       // 每页数量（默认20）
city: string       // 城市筛选（如：beijing, shanghai）
keyword: string    // 搜索关键词
hasRamp: boolean   // 筛选有无障碍通道
hasBraille: boolean // 筛选有盲文标识
```

### 4.2 获取地点详情

**请求路径**：`GET /place/detail`

**请求参数**（Query）：

```
placeId: number  // 地点ID（必填）
```

### 4.3 获取推荐地点

**请求路径**：`GET /place/recommended`

**请求参数**（Query）：

```
limit: number  // 返回数量（默认10）
```

### 4.4 获取附近地点

**请求路径**：`GET /place/nearby`

**请求参数**（Query）：

```
latitude: number   // 纬度（必填）
longitude: number  // 经度（必填）
radius: number     // 搜索半径_km（默认5.0）
```

---

## 五、管理员接口

**接口基础路径**：`/api/admin/admin`

### 5.1 管理员登录

**请求路径**：`POST /admin/admin/login`

**请求参数**（JSON）：

```json
{
  "username": "string",   // 用户名
  "password": "string"    // 密码
}
```

### 5.2 管理员分页查询

**请求路径**：`GET /admin/admin/list`

**请求参数**（Query）：

```
page: number   // 页码
size: number   // 每页数量
name: string   // 姓名筛选
```

### 5.3 添加管理员

**请求路径**：`POST /admin/admin/add`

**请求参数**（JSON）：

```json
{
  "name": "string",
  "username": "string",
  "password": "string",
  "permissionLevel": 2
}
```

### 5.4 修改管理员

**请求路径**：`PUT /admin/admin/edit`

### 5.5 删除管理员

**请求路径**：`DELETE /admin/admin/delete`

**请求参数**（Query）：

```
deleteAdminIds: number[]  // 管理员ID数组
```

---

## 六、数据结构

### 6.1 用户信息（UserVO）

```json
{
  "userId": 1,
  "name": "张三",
  "username": "zhangsan",
  "email": "zhangsan@example.com",
  "avatar": "https://example.com/avatar.jpg"
}
```

### 6.2 问题信息（QuestionVO）

```json
{
  "questionId": 1,
  "title": "问题标题",
  "content": "问题内容（HTML格式）",
  "authorId": 1,
  "authorName": "作者昵称",
  "authorAvatar": "作者头像URL",
  "categoryId": 1,
  "categoryName": "分类名称",
  "tags": "[\"标签1\",\"标签2\"]",
  "views": 120,
  "likes": 5,
  "answers": 8,
  "isSolved": 0,
  "acceptedAnswerId": null,
  "createTime": "2024-01-15T10:30:00",
  "createTimeStr": "2024-01-15 10:30"
}
```

### 6.3 回答信息（AnswerVO）

```json
{
  "answerId": 1,
  "questionId": 1,
  "authorId": 2,
  "authorName": "回答者昵称",
  "authorAvatar": "回答者头像URL",
  "content": "回答内容（HTML格式）",
  "likes": 15,
  "isAccepted": 1,
  "createTime": "2024-01-15T11:00:00",
  "createTimeStr": "2024-01-15 11:00"
}
```

### 6.4 分类信息（CategoryVO）

```json
{
  "categoryId": 1,
  "name": "综合推荐",
  "description": "综合推荐内容",
  "icon": "Monitor"
}
```

---

## 七、数据库表结构

### 7.1 用户表（user）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| user_id | bigint | 用户ID（主键） |
| name | varchar(50) | 昵称 |
| username | varchar(30) | 用户名（唯一） |
| password | varchar(100) | 密码（MD5） |
| avatar | varchar(255) | 头像URL |
| mail | varchar(100) | 邮箱 |
| profile | varchar(500) | 个人简介 |

### 7.2 问题表（question）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| question_id | bigint | 问题ID（主键） |
| title | varchar(200) | 问题标题 |
| content | text | 问题内容 |
| author_id | bigint | 作者ID |
| category_id | bigint | 分类ID |
| tags | varchar(500) | 标签（JSON） |
| views | int | 浏览量 |
| likes | int | 点赞数 |
| answers | int | 回答数 |
| is_solved | tinyint | 是否解决（0/1） |
| accepted_answer_id | bigint | 采纳回答ID |

### 7.3 回答表（answer）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| answer_id | bigint | 回答ID（主键） |
| question_id | bigint | 问题ID |
| author_id | bigint | 作者ID |
| content | text | 回答内容 |
| likes | int | 点赞数 |
| is_accepted | tinyint | 是否采纳（0/1） |

### 7.4 分类表（category）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| category_id | bigint | 分类ID（主键） |
| name | varchar(50) | 分类名称 |
| description | varchar(200) | 分类描述 |
| icon | varchar(100) | 图标名称 |

---

## 八、初始数据

### 8.1 默认分类

| ID | 名称 | 图标 |
|----|------|------|
| 1 | 综合推荐 | Monitor |
| 2 | 盲文技术问答 | QuestionFilled |
| 3 | 生活闲聊 | Coffee |
| 4 | 资源分享 | ChatLineSquare |
| 5 | 活动赛事 | Trophy |

### 8.2 测试用户

| 用户名 | 密码 | 昵称 |
|--------|------|------|
| test | test | 测试用户 |

---

## 九、常见问题

### 9.1 前端如何传递 Token？

前端在 `request.js` 中通过请求拦截器自动附加 Token：

```javascript
config.headers['authentication'] = localStorage.getItem('token')
```

### 9.2 密码如何加密？

前端传输密码时使用 MD5 加密。后端验证时同样使用 MD5 比对：

```javascript
DigestUtils.md5DigestAsHex(password.getBytes())
```

### 9.3 如何处理跨域？

后端在 `WebConfig.java` 中配置了 CORS，允许以下来源：

- 生产环境：`http://47.122.120.169`
- 开发环境：`http://localhost:8081`
- Vite 开发：`http://localhost:5173`

### 9.4 分页参数格式

MyBatis-Plus 分页返回格式：

```json
{
  "records": [],
  "total": 100,
  "size": 20,
  "current": 1,
  "pages": 5
}
```
