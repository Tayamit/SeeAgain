# See Again 项目更新日志

## v1.0.0 (2024-11-30)

### 🎉 新功能

#### 后端
- **用户模块**
  - 用户注册、登录功能（MD5密码加密）
  - JWT Token认证
  - 用户信息获取与更新

- **问答模块**
  - 问题的创建、查询、分页列表
  - 回答的创建、查询
  - 问题/回答点赞功能
  - 答案采纳功能

- **地点模块**
  - 无障碍地点的创建、查询
  - 地点分页列表与详情
  - 推荐地点接口
  - 地点评价功能

- **分类模块**
  - 分类列表查询

#### 前端
- **首页 (Home.vue)**
  - 热门问题展示
  - 推荐地点卡片
  - 快速入口（社区、地图、提问）

- **学习中心 (Learn.vue)** 
  - 盲文学习模块（基础入门、字母数字、汉语盲文）
  - 互动练习区域
  - 学习资源展示

- **社区 (Community.vue)**
  - 问题列表展示
  - 分类筛选
  - 排序功能（最新、最热）

- **问题详情 (QADetail.vue)**
  - 问题内容展示
  - 回答列表
  - 点赞、采纳功能
  - 发布回答

- **提问页面 (Ask.vue)**
  - 富文本编辑器
  - 标签选择
  - 分类选择

- **无障碍地图 (Map.vue)**
  - 地点列表展示
  - 无障碍设施筛选
  - 地点详情

- **登录/注册 (Login.vue)**
  - 用户名密码登录
  - 用户注册
  - 记住密码功能

- **个人中心 (Profile.vue)**
  - 用户信息展示与编辑
  - 头像更换
  - 统计数据展示
  - 退出登录

- **导航栏 (NavBar.vue)**
  - 响应式导航
  - 当前页面高亮显示
  - 用户下拉菜单

---

### 🐛 Bug 修复

- 修复 `PlaceReviewMapper.xml` 中 `images` 字段类型映射错误
- 修复 `QuestionMapper.xml` 中 `tags` 字段类型映射错误
- 修复 `AnswerMapper.xml` 中取消采纳答案SQL错误（更新错误的表）
- 修复前端API调用参数传递问题（`params` vs `data`）
- 修复Spring Security与自定义MD5认证冲突问题
- 修复登录后用户信息未正确存储到Store的问题

---

### 🔧 优化

- **后端**
  - 统一JSON字段处理（`images`、`tags`存储为String，前端解析）
  - 添加Spring Security配置，禁用默认认证
  - 新增PlaceReviewService、CategoryService及对应Controller

- **前端**
  - 导航栏添加当前页面高亮效果
  - 优化登录流程，简化注册表单
  - 个人中心页面重新设计布局
  - 首页移除注册登录按钮，改为功能入口

---

### 📁 项目结构

```
SeeAgain/
├── BackEnd/SeeAgainBackEnd/
│   ├── src/main/java/xyz/seeagain/seeagainbackend/
│   │   ├── config/          # 配置类
│   │   ├── controller/      # 控制器
│   │   ├── Service/         # 服务层
│   │   ├── mapper/          # MyBatis Mapper
│   │   ├── pojo/            # 实体类、VO、DTO
│   │   └── interceptor/     # 拦截器
│   └── src/main/resources/
│       └── mapper/          # MyBatis XML映射文件
│
└── FrontEnd/see_again_fd/
    └── src/
        ├── api/             # API接口
        ├── components/      # 公共组件
        ├── views/           # 页面组件
        ├── stores/          # Pinia状态管理
        └── router/          # 路由配置
```

---

### 🛠 技术栈

**后端**
- Spring Boot 3.x
- MyBatis-Plus
- MySQL
- JWT认证
- MD5密码加密

**前端**
- Vue 3 + Composition API
- Vite
- Element Plus
- Pinia
- Vue Router
- Axios

---

### 📝 测试用户

| 用户名 | 密码 | 昵称 |
|--------|------|------|
| zhangxm | 123456 | 张小明 |
| lixiaohua | 123456 | 李晓华 |
| wangzq | 123456 | 王志强 |
| chenml | 123456 | 陈美玲 |
| liuwei | 123456 | 刘伟 |

---

### 🚀 启动方式

**后端**
```bash
cd BackEnd/SeeAgainBackEnd
mvn spring-boot:run
# 默认端口: 8080
```

**前端**
```bash
cd FrontEnd/see_again_fd
npm install
npm run dev
# 默认端口: 5173
```

---

### 📌 待开发功能

- [ ] 搜索功能
- [ ] 消息通知
- [ ] 图片上传（OSS）
- [ ] 盲文学习课程内容
- [ ] 互动练习功能
- [ ] 地图集成（高德/百度地图）
- [ ] 微信登录
- [ ] 邮箱验证
