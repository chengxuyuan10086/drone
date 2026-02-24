# Drone 电商平台前端

这是一个基于 Vue 3 + Vite + Element Plus 的电商平台前端项目。

## 项目说明

该模块虽然是项目结构的一部分，但不参与 Maven 构建过程。它是一个独立的前端项目，使用 npm 进行依赖管理和构建。

## 技术栈

- Vue 3 (Composition API)
- Vite
- Element Plus
- Axios

## 开发环境

确保已安装 Node.js (推荐版本 16+) 和 npm。

## 安装依赖

```bash
npm install
```

## 启动开发服务器

```bash
npm run dev
```

默认访问地址: http://localhost:3000

## 构建生产版本

```bash
npm run build
```

## 注意事项

1. 前端通过网关服务(端口9999)与后端微服务通信
2. 需要确保后端服务正常运行
3. 登录功能目前为模拟实现，实际使用时需要对接真实用户服务