# ===== 构建阶段: 打包前端静态资源 =====
FROM node:20-alpine AS build
WORKDIR /app

# 先装依赖, 利用 Docker 层缓存加速二次构建 (使用国内 npm 镜像)
COPY package.json package-lock.json ./
RUN npm ci --registry=https://registry.npmmirror.com

COPY . .
RUN npm run build

# ===== 运行阶段: Nginx 托管静态资源 =====
FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
