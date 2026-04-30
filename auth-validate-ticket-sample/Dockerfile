FROM amazoncorretto:21
ENV TZ="Asia/Shanghai"
LABEL maintainer="maintainer@example.com"

WORKDIR /workspace

# 创建日志目录并设置权限
RUN mkdir -p /workspace/logs && chmod 755 /workspace/logs

EXPOSE 8080
ADD ./rsc/fonts/* /usr/share/fonts/
RUN fc-cache -fv
ADD ./target/avt.jar run.jar
ENTRYPOINT ["java", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-Xms512m", \
    "-Xmx1536m", \
    "-XX:MaxMetaspaceSize=256m", \
    "-XX:+UseG1GC", \
    "-XX:MaxGCPauseMillis=200", \
    "-XX:G1HeapRegionSize=16m", \
    "-XX:ParallelGCThreads=4", \
    "-XX:ConcGCThreads=2", \
    "-XX:InitiatingHeapOccupancyPercent=35", \
    "-XX:+UseStringDeduplication", \
    "-XX:StringDeduplicationAgeThreshold=3", \
    "-Dio.netty.leakDetectionLevel=disabled", \
    "-Dio.netty.allocator.maxOrder=3", \
    "-Dfile.encoding=utf-8", \
    "-Dserver.port=8080", \
    "-jar", "run.jar"]
