# 编译阶段
FROM nginx:stable AS builder

RUN apt-get update && apt-get install -y --no-install-recommends \
    gcc libc-dev make wget git libpcre3-dev zlib1g-dev \
    && rm -rf /var/lib/apt/lists/*

RUN NGINX_VERSION=$(nginx -v 2>&1 | grep -oP 'nginx/\K[0-9]+\.[0-9]+\.[0-9]+') \
    && wget -O nginx.tar.gz "https://nginx.org/download/nginx-${NGINX_VERSION}.tar.gz" \
    && tar -zxvf nginx.tar.gz \
    && mv nginx-${NGINX_VERSION} /usr/src/nginx

RUN git clone https://github.com/vision5/ngx_devel_kit.git /usr/src/ngx_devel_kit
RUN git clone https://github.com/openresty/set-misc-nginx-module.git /usr/src/set-misc-nginx-module

WORKDIR /usr/src/nginx
RUN ./configure \
    --with-compat \
    --add-dynamic-module=/usr/src/ngx_devel_kit \
    --add-dynamic-module=/usr/src/set-misc-nginx-module \
    && make modules

# 最终镜像
FROM nginx:stable

# 复制模块
COPY --from=builder /usr/src/nginx/objs/ndk_http_module.so /etc/nginx/modules/
COPY --from=builder /usr/src/nginx/objs/ngx_http_set_misc_module.so /etc/nginx/modules/

# 加载模块（写到 nginx.conf 最顶部！唯一正确位置）
RUN sed -i '1i load_module modules/ndk_http_module.so;' /etc/nginx/nginx.conf
RUN sed -i '2i load_module modules/ngx_http_set_misc_module.so;' /etc/nginx/nginx.conf

# 模板
RUN mkdir -p /etc/nginx/templates
COPY deploy/nginx/default.conf.template /etc/nginx/templates/

# 启动脚本
COPY docker-entrypoint.sh /usr/local/bin/
RUN chmod +x /usr/local/bin/docker-entrypoint.sh

ENTRYPOINT ["docker-entrypoint.sh"]
CMD ["nginx", "-g", "daemon off;"]
