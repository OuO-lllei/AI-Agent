@echo off
echo 启动MCP服务器...
cd lei-image-search-mcp
mvn spring-boot:run -Dspring-boot.run.profiles=sse
pause
