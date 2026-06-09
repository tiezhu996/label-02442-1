# 使用 Nginx 托管静态文件
FROM nginx:alpine

LABEL maintainer="Expense Tracker"
LABEL description="日常开销记录系统前端服务"

WORKDIR /usr/share/nginx/html

# 复制静态文件（CSS 已预编译）
COPY index.html .
COPY css/ ./css/
COPY js/ ./js/

# 复制 Nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
