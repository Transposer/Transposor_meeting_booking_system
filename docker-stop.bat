@echo off
chcp 65001 >nul
echo 停止并移除会议预约管理系统容器...
docker compose down
echo.
echo 完成！(数据卷已保留, 再次启动数据不丢失)
echo 如需连数据一起删除: docker compose down -v
pause
