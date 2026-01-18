# 美术馆联合展览系统 - 前端应用

<div align="center">

![Vue](https://img.shields.io/badge/Vue-3.3.x-brightgreen)
![Vite](https://img.shields.io/badge/Vite-4.x-646CFF)
![Element Plus](https://img.shields.io/badge/Element%20Plus-2.x-409EFF)
![TailwindCSS](https://img.shields.io/badge/TailwindCSS-3.x-38B2AC)
![License](https://img.shields.io/badge/License-MIT-yellow)

基于 Vue 3 + Vite 的美术馆联合展览管理系统前端应用

[功能特性](#功能特性) • [技术栈](#技术栈) • [快速开始](#快速开始) • [项目结构](#项目结构) • [开发指南](#开发指南)

</div>

---

## 📋 目录

- [功能特性](#功能特性)
- [技术栈](#技术栈)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [项目结构](#项目结构)
- [页面路由](#页面路由)
- [开发指南](#开发指南)
- [构建部署](#构建部署)
- [常见问题](#常见问题)

---

## ✨ 功能特性

### 🎭 用户端功能

#### 首页展示
- 🎨 精美的轮播图展示
- 📰 最新新闻与公告
- 🖼️ 热门展览推荐
- 🏛️ 美术馆导航

#### 展览浏览
- 📅 展览列表与筛选
- 🔍 展览详情查看
- 🎨 精选艺术品展示
- 👨‍🎨 策展人寄语
- ⏰ 开放时间信息
- 📝 参观须知

#### 艺术品欣赏
- 🖼️ 艺术品列表浏览
- 🔎 详细信息查看
- 📖 作品故事与背景
- 👤 艺术家介绍
- 🎭 多种展示模板

#### 美术馆信息
- 🏛️ 美术馆列表
- 📍 位置与交通指南
- 🕐 开放时间
- 🚗 停车信息
- 🏢 设施服务

#### 在线预约
- 📅 选择参观日期
- ⏰ 选择时段
- 👥 填写参观人数
- 📱 联系方式
- ✅ 预约确认
- 📋 预约记录查看
- ❌ 预约取消

#### 新闻资讯
- 📰 新闻列表
- 📖 新闻详情
- 🏷️ 分类筛选
- 🔍 搜索功能

### 🔧 管理端功能

#### 美术馆管理
- ➕ 创建美术馆
- ✏️ 编辑美术馆信息
- 🗑️ 删除美术馆
- 📊 数据统计

#### 艺术品管理
- ➕ 添加艺术品
- ✏️ 编辑艺术品信息
- 🖼️ 图片上传
- 📝 内容编辑（CMS）
- 🗑️ 删除艺术品

#### 展览管理
- ➕ 创建展览
- ✏️ 编辑展览信息
- 🎨 关联艺术品
- 📅 设置开放时间
- 🔄 状态管理
- 📊 数据统计

#### 预约管理
- 📋 预约列表
- ✅ 预约审核
- 🎫 签到管理
- ❌ 取消预约
- 📊 统计分析

#### CMS内容管理
- 📰 新闻发布
- 🎨 轮播图管理
- 📄 页面模板
- ✏️ 富文本编辑

#### 用户管理
- 👥 用户列表
- 🔐 权限管理
- 📝 用户信息编辑

#### 系统管理
- ⚙️ 系统配置
- 📊 操作日志
- 📈 数据统计

---

## 🛠️ 技术栈

### 核心框架
- **Vue 3.3.x** - 渐进式JavaScript框架
- **Vite 4.x** - 下一代前端构建工具
- **Vue Router 4.x** - 官方路由管理器
- **Pinia** - 新一代状态管理

### UI框架
- **Element Plus 2.x** - Vue 3组件库（管理端）
- **TailwindCSS 3.x** - 原子化CSS框架（用户端）
- **Lucide Vue** - 图标库

### 工具库
- **Axios** - HTTP客户端
- **Day.js** - 日期处理
- **VueUse** - Vue组合式API工具集
- **Lodash** - JavaScript工具库

### 开发工具
- **ESLint** - 代码检查
- **Prettier** - 代码格式化
- **Sass** - CSS预处理器

---

## 📦 环境要求

| 软件 | 版本要求 | 说明 |
|------|---------|------|
| Node.js | 16+ | 推荐使用 18.x LTS |
| npm | 8+ | 或使用 yarn/pnpm |
| 浏览器 | 现代浏览器 | Chrome 90+, Firefox 88+, Safari 14+ |

---

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd art-museum-ui
```

### 2. 安装依赖

```bash
# 使用 npm
npm install

# 或使用 yarn
yarn install

# 或使用 pnpm
pnpm install
```

### 3. 配置环境变量

创建 `.env.development` 文件：

```env
# API地址
VITE_API_BASE_URL=http://localhost:8080/api

# 文件上传地址
VITE_UPLOAD_URL=http://localhost:8080/api/files/upload

# 静态资源地址
VITE_STATIC_URL=http://localhost:8080
```

### 4. 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:5173

### 5. 默认账号

```
管理员账号:
用户名: admin
密码: admin123

测试用户:
用户名: user
密码: user123
```

---

## ⚙️ 配置说明

### 环境变量

项目支持多环境配置：

- `.env` - 所有环境的默认配置
- `.env.development` - 开发环境配置
- `.env.production` - 生产环境配置

### Vite配置

`vite.config.js` 主要配置项：

```javascript
export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false
  }
})
```

### TailwindCSS配置

`tailwind.config.js` 自定义主题：

```javascript
module.exports = {
  theme: {
    extend: {
      colors: {
        'museum-900': '#1a1a2e',
        'museum-gold': '#D4AF37'
      }
    }
  }
}
```

---

## 📁 项目结构

```
art-museum-ui/
├── public/                      # 静态资源
│   └── favicon.ico
├── src/
│   ├── api/                     # API接口
│   │   ├── auth.js             # 认证接口
│   │   ├── museum.js           # 美术馆接口
│   │   ├── artwork.js          # 艺术品接口
│   │   ├── exhibition.js       # 展览接口
│   │   ├── reservation.js      # 预约接口
│   │   └── ...
│   ├── assets/                  # 资源文件
│   │   ├── images/             # 图片
│   │   └── styles/             # 样式
│   ├── components/              # 组件
│   │   ├── common/             # 公共组件
│   │   │   ├── Modal.vue
│   │   │   ├── Toast.vue
│   │   │   └── ...
│   │   ├── user/               # 用户端组件
│   │   │   ├── UserNavbar.vue
│   │   │   ├── UserFooter.vue
│   │   │   └── ...
│   │   └── cms/                # CMS组件
│   │       ├── RichTextEditor.vue
│   │       └── ...
│   ├── layouts/                 # 布局组件
│   │   ├── UserLayout.vue      # 用户端布局
│   │   └── AdminLayout.vue     # 管理端布局
│   ├── router/                  # 路由配置
│   │   └── index.js
│   ├── stores/                  # 状态管理
│   │   ├── user.js             # 用户状态
│   │   └── ...
│   ├── styles/                  # 全局样式
│   │   ├── index.scss          # 主样式
│   │   └── museum-theme.scss   # 主题样式
│   ├── utils/                   # 工具函数
│   │   ├── request.js          # HTTP请求
│   │   ├── auth.js             # 认证工具
│   │   ├── validators.js       # 表单验证
│   │   └── ...
│   ├── views/                   # 页面视图
│   │   ├── login/              # 登录页
│   │   ├── register/           # 注册页
│   │   ├── portal/             # 门户页面（旧版）
│   │   ├── user/               # 用户端页面
│   │   │   ├── UserHome.vue
│   │   │   ├── UserExhibitions.vue
│   │   │   ├── UserArtworks.vue
│   │   │   ├── UserMuseums.vue
│   │   │   └── ...
│   │   └── admin/              # 管理端页面
│   │       ├── Dashboard.vue
│   │       ├── museum/
│   │       ├── artwork/
│   │       ├── exhibition/
│   │       └── ...
│   ├── App.vue                  # 根组件
│   └── main.js                  # 入口文件
├── .env.development             # 开发环境变量
├── .env.production              # 生产环境变量
├── index.html                   # HTML模板
├── package.json                 # 项目配置
├── vite.config.js              # Vite配置
├── tailwind.config.js          # TailwindCSS配置
└── README.md                    # 项目说明
```

---

## 🗺️ 页面路由

### 用户端路由

| 路径 | 组件 | 说明 |
|------|------|------|
| `/` | UserHome | 用户首页 |
| `/exhibitions` | UserExhibitions | 展览列表 |
| `/exhibitions/:id` | UserExhibitionDetail | 展览详情 |
| `/artworks` | UserArtworks | 艺术品列表 |
| `/artworks/:id` | UserArtworkDetail | 艺术品详情 |
| `/museums` | UserMuseums | 美术馆列表 |
| `/museums/:id` | UserMuseumDetail | 美术馆详情 |
| `/news` | UserNewsList | 新闻列表 |
| `/news/:id` | UserNewsDetail | 新闻详情 |
| `/my-reservations` | UserReservations | 我的预约 |
| `/reservations/:id` | UserReservationDetail | 预约详情 |

### 管理端路由

| 路径 | 组件 | 说明 |
|------|------|------|
| `/admin` | Dashboard | 管理首页 |
| `/admin/museums` | MuseumManagement | 美术馆管理 |
| `/admin/artworks` | ArtworkManagement | 艺术品管理 |
| `/admin/exhibitions` | ExhibitionManagement | 展览管理 |
| `/admin/reservations` | ReservationManagement | 预约管理 |
| `/admin/news` | NewsManagement | 新闻管理 |
| `/admin/banners` | BannerManagement | 轮播图管理 |
| `/admin/users` | UserManagement | 用户管理 |
| `/admin/config` | SystemConfig | 系统配置 |

### 公共路由

| 路径 | 组件 | 说明 |
|------|------|------|
| `/login` | Login | 登录页 |
| `/register` | Register | 注册页 |

---

## 💻 开发指南

### 代码规范

- 遵循 Vue 3 Composition API 风格
- 使用 ESLint + Prettier 进行代码检查和格式化
- 组件命名使用 PascalCase
- 文件命名使用 kebab-case

### 组件开发

#### 创建新组件

```vue
<template>
  <div class="my-component">
    <h1>{{ title }}</h1>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  title: {
    type: String,
    required: true
  }
})

const emit = defineEmits(['update'])
</script>

<style scoped>
.my-component {
  /* 样式 */
}
</style>
```

### API调用

```javascript
// 在 api/ 目录下创建接口文件
import request from '@/utils/request'

export function getExhibitionList(params) {
  return request.get('/exhibitions', { params })
}

export function getExhibitionDetail(id) {
  return request.get(`/exhibitions/${id}`)
}
```

```vue
<!-- 在组件中使用 -->
<script setup>
import { ref, onMounted } from 'vue'
import { getExhibitionList } from '@/api/exhibition'

const exhibitions = ref([])

const loadData = async () => {
  try {
    const res = await getExhibitionList({ pageNum: 1, pageSize: 10 })
    exhibitions.value = res.data.records
  } catch (error) {
    console.error('加载失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>
```

### 状态管理

```javascript
// stores/exhibition.js
import { defineStore } from 'pinia'

export const useExhibitionStore = defineStore('exhibition', {
  state: () => ({
    currentExhibition: null
  }),
  
  actions: {
    setCurrentExhibition(exhibition) {
      this.currentExhibition = exhibition
    }
  }
})
```

```vue
<!-- 在组件中使用 -->
<script setup>
import { useExhibitionStore } from '@/stores/exhibition'

const exhibitionStore = useExhibitionStore()
exhibitionStore.setCurrentExhibition(data)
</script>
```

### 样式开发

#### TailwindCSS（用户端）

```vue
<template>
  <div class="container mx-auto px-4">
    <h1 class="text-3xl font-bold text-museum-900">标题</h1>
    <button class="px-6 py-3 bg-museum-gold text-white rounded-sm hover:opacity-90">
      按钮
    </button>
  </div>
</template>
```

#### Element Plus（管理端）

```vue
<template>
  <el-form :model="form" :rules="rules">
    <el-form-item label="名称" prop="name">
      <el-input v-model="form.name" />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="handleSubmit">提交</el-button>
    </el-form-item>
  </el-form>
</template>
```

### 表单验证

```javascript
import { ref } from 'vue'

const form = ref({
  name: '',
  email: ''
})

const rules = {
  name: [
    { required: true, message: '请输入名称', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}
```

---

## 🚢 构建部署

### 开发环境

```bash
npm run dev
```

### 生产构建

```bash
# 构建生产版本
npm run build

# 预览构建结果
npm run preview
```

### 部署到服务器

#### 方式1：Nginx部署

```bash
# 1. 构建项目
npm run build

# 2. 上传dist目录到服务器
scp -r dist/* user@server:/var/www/art-museum/

# 3. 配置Nginx
```

Nginx配置示例：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /var/www/art-museum;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

#### 方式2：Docker部署

创建 `Dockerfile`：

```dockerfile
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

```bash
# 构建镜像
docker build -t art-museum-ui .

# 运行容器
docker run -d -p 80:80 --name art-museum-ui art-museum-ui
```

#### 方式3：静态托管服务

支持部署到：
- Vercel
- Netlify
- GitHub Pages
- 阿里云OSS
- 腾讯云COS

---

## ❓ 常见问题

### Q1: 启动时报错 "Cannot find module"
**A**: 删除 `node_modules` 和 `package-lock.json`，重新安装依赖：
```bash
rm -rf node_modules package-lock.json
npm install
```

### Q2: API请求跨域问题
**A**: 检查 `vite.config.js` 中的代理配置，确保正确配置了后端地址。

### Q3: 图片上传失败
**A**: 检查环境变量中的 `VITE_UPLOAD_URL` 配置是否正确。

### Q4: 构建后页面空白
**A**: 检查路由模式，确保使用 `createWebHistory` 并配置了正确的 base 路径。

### Q5: Element Plus样式不生效
**A**: 确保在 `main.js` 中正确引入了样式：
```javascript
import 'element-plus/dist/index.css'
```

### Q6: TailwindCSS样式不生效
**A**: 检查 `tailwind.config.js` 中的 content 配置是否包含了所有组件文件。

### Q7: 如何修改主题颜色
**A**: 修改 `tailwind.config.js` 中的颜色配置：
```javascript
theme: {
  extend: {
    colors: {
      'museum-900': '#your-color',
      'museum-gold': '#your-color'
    }
  }
}
```

---

## 🔧 脚本命令

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览构建结果
npm run preview

# 代码检查
npm run lint

# 代码格式化
npm run format
```

---

## 📄 许可证

本项目采用 MIT 许可证。详见 [LICENSE](../LICENSE) 文件。

---

## 👥 贡献者

感谢所有为本项目做出贡献的开发者！

---

## 📞 联系方式

- **项目地址**: <repository-url>
- **问题反馈**: <issues-url>
- **技术支持**: <email>

---

<div align="center">

**[⬆ 回到顶部](#美术馆联合展览系统---前端应用)**

Made with ❤️ by Development Team

</div>
