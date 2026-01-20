# 美术馆联合展览系统 - 前端应用

基于 Vue 3 + Vite 的美术馆联合展览管理系统前端应用。

## 技术栈

### 核心框架
- Vue 3.3.x
- Vite 4.x
- Vue Router 4.x
- Pinia

### UI框架
- Element Plus 2.x (管理端)
- TailwindCSS 3.x (用户端)
- Lucide Vue (图标库)

### 工具库
- Axios
- Day.js
- VueUse
- Lodash

## 环境要求

- Node.js 16+
- npm 8+
- 现代浏览器 (Chrome 90+, Firefox 88+, Safari 14+)

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd art-museum-ui
```

### 2. 安装依赖

```bash
npm install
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
```

## 配置说明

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
    assetsDir: 'assets'
  }
})
```

## 项目结构

```
art-museum-ui/
├── public/                      # 静态资源
├── src/
│   ├── api/                     # API接口
│   │   ├── auth.js             # 认证接口
│   │   ├── museum.js           # 美术馆接口
│   │   ├── artwork.js          # 艺术品接口
│   │   ├── exhibition.js       # 展览接口
│   │   └── reservation.js      # 预约接口
│   ├── components/              # 组件
│   │   ├── common/             # 公共组件
│   │   ├── user/               # 用户端组件
│   │   └── cms/                # CMS组件
│   ├── layouts/                 # 布局组件
│   │   ├── UserLayout.vue      # 用户端布局
│   │   └── AdminLayout.vue     # 管理端布局
│   ├── router/                  # 路由配置
│   ├── stores/                  # 状态管理
│   ├── styles/                  # 全局样式
│   ├── utils/                   # 工具函数
│   │   ├── request.js          # HTTP请求
│   │   ├── auth.js             # 认证工具
│   │   └── validators.js       # 表单验证
│   ├── views/                   # 页面视图
│   │   ├── login/              # 登录页
│   │   ├── user/               # 用户端页面
│   │   └── admin/              # 管理端页面
│   ├── App.vue                  # 根组件
│   └── main.js                  # 入口文件
├── .env.development             # 开发环境变量
├── .env.production              # 生产环境变量
├── index.html                   # HTML模板
├── package.json                 # 项目配置
├── vite.config.js              # Vite配置
└── tailwind.config.js          # TailwindCSS配置
```

## 页面路由

### 用户端路由

- `/` - 用户首页
- `/exhibitions` - 展览列表
- `/exhibitions/:id` - 展览详情
- `/artworks` - 艺术品列表
- `/artworks/:id` - 艺术品详情
- `/museums` - 美术馆列表
- `/museums/:id` - 美术馆详情
- `/news` - 新闻列表
- `/news/:id` - 新闻详情
- `/my-reservations` - 我的预约

### 管理端路由

- `/admin` - 管理首页
- `/admin/museums` - 美术馆管理
- `/admin/artworks` - 艺术品管理
- `/admin/exhibitions` - 展览管理
- `/admin/reservations` - 预约管理
- `/admin/news` - 新闻管理
- `/admin/banners` - 轮播图管理
- `/admin/users` - 用户管理
- `/admin/config` - 系统配置

### 公共路由

- `/login` - 登录页
- `/register` - 注册页

## 开发指南

### 代码规范

- 遵循 Vue 3 Composition API 风格
- 使用 ESLint + Prettier 进行代码检查和格式化
- 组件命名使用 PascalCase
- 文件命名使用 kebab-case

### 组件开发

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
```

```vue
<!-- 在组件中使用 -->
<script setup>
import { ref, onMounted } from 'vue'
import { getExhibitionList } from '@/api/exhibition'

const exhibitions = ref([])

const loadData = async () => {
  const res = await getExhibitionList({ pageNum: 1, pageSize: 10 })
  exhibitions.value = res.data.records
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

### 样式开发

#### TailwindCSS (用户端)

```vue
<template>
  <div class="container mx-auto px-4">
    <h1 class="text-3xl font-bold text-museum-900">标题</h1>
    <button class="px-6 py-3 bg-museum-gold text-white rounded-sm">
      按钮
    </button>
  </div>
</template>
```

#### Element Plus (管理端)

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

## 构建部署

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

#### Nginx部署

```bash
# 1. 构建项目
npm run build

# 2. 上传dist目录到服务器
scp -r dist/* user@server:/var/www/art-museum/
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

    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

#### Docker部署

```dockerfile
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

```bash
# 构建镜像
docker build -t art-museum-ui .

# 运行容器
docker run -d -p 80:80 art-museum-ui
```

## 常见问题

### Q1: 启动时报错 "Cannot find module"
删除 `node_modules` 和 `package-lock.json`，重新安装依赖：
```bash
rm -rf node_modules package-lock.json
npm install
```

### Q2: API请求跨域问题
检查 `vite.config.js` 中的代理配置，确保正确配置了后端地址。

### Q3: 图片上传失败
检查环境变量中的 `VITE_UPLOAD_URL` 配置是否正确。

### Q4: 构建后页面空白
检查路由模式，确保使用 `createWebHistory` 并配置了正确的 base 路径。

### Q5: Element Plus样式不生效
确保在 `main.js` 中正确引入了样式：
```javascript
import 'element-plus/dist/index.css'
```

### Q6: 如何修改主题颜色
修改 `tailwind.config.js` 中的颜色配置：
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

## 脚本命令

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

## 许可证

本项目采用 MIT 许可证。
