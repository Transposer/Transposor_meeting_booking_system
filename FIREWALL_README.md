# 防火墙配置指南 - 会议预约管理系统

本文档详细说明如何配置Windows防火墙以允许局域网设备访问会议预约管理系统。

## 📋 端口说明

| 服务        | 端口 | 用途         | 协议 |
| ----------- | ---- | ------------ | ---- |
| 后端API服务 | 8080 | 提供API接口  | TCP  |
| 用户前端    | 3000 | 普通用户界面 | TCP  |
| 管理后台    | 3001 | 管理员界面   | TCP  |

## 🔧 Windows防火墙配置方法

### 方法一：使用PowerShell命令（推荐）

以**管理员身份**运行PowerShell，执行以下命令：

```powershell
# 配置用户前端端口3000
netsh advfirewall firewall add rule name="Meeting System Frontend User" dir=in action=allow protocol=TCP localport=3000

# 配置管理后台前端端口3001
netsh advfirewall firewall add rule name="Meeting System Frontend Admin" dir=in action=allow protocol=TCP localport=3001

# 配置后端端口8080
netsh advfirewall firewall add rule name="Meeting System Backend" dir=in action=allow protocol=TCP localport=8080

# 验证规则是否创建成功
Get-NetFirewallRule -DisplayName "Meeting-*"
```

### 方法二：使用Windows防火墙图形界面

1. **打开Windows Defender防火墙**
   - 按 `Win + R` 输入 `wf.msc`
   - 或者搜索"Windows Defender防火墙"

2. **添加入站规则**
   - 点击"入站规则" → "新建规则"
   - 选择"端口" → 下一步
   - 选择"TCP"，输入端口号（3000,3001,8080）
   - 选择"允许连接" → 下一步
   - 勾选所有配置文件（域、专用、公用）
   - 输入规则名称："会议系统-端口XXXX"
   - 完成

3. **为每个端口重复上述步骤**

### 方法三：使用批处理文件

创建 `open_ports.bat` 文件，内容如下：

```batch
@echo off
echo 正在配置Windows防火墙...
echo.

netsh advfirewall firewall add rule name="会议系统-用户前端" dir=in action=allow protocol=TCP localport=3000
if %errorlevel% equ 0 (echo ✓ 3000端口开放成功) else (echo ✗ 3000端口开放失败)

netsh advfirewall firewall add rule name="会议系统-管理后台" dir=in action=allow protocol=TCP localport=3001
if %errorlevel% equ 0 (echo ✓ 3001端口开放成功) else (echo ✗ 3001端口开放失败)

netsh advfirewall firewall add rule name="会议系统-后端API" dir=in action=allow protocol=TCP localport=8080
if %errorlevel% equ 0 (echo ✓ 8080端口开放成功) else (echo ✗ 8080端口开放失败)

echo.
echo 防火墙配置完成！
echo 按任意键退出...
pause >nul
```

## 🌐 局域网访问配置

### 1. 修改前端配置

**用户前端** (`frontend-user/vite.config.js`):
```javascript
server: {
  port: 3000,
  host: '0.0.0.0',  // 允许局域网访问
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
      rewrite: (path) => path.replace(/^\/api/, '')
    }
  }
}
```

**管理后台** (`frontend-admin/vite.config.js`):
```javascript
server: {
  port: 3001,
  host: '0.0.0.0',  // 允许局域网访问
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
      rewrite: (path) => path.replace(/^\/api/, '')
    }
  }
}
```

### 2. 修改后端配置

**后端** (`src/main/resources/application.yml`):
```yaml
server:
  port: 8080
  address: 0.0.0.0  # 允许局域网访问
```

## 📱 手机/其他设备访问

### 获取本机IP地址

```cmd
# 查看无线网络IP
ipconfig | findstr "IPv4"

# 查看所有网络接口IP
ipconfig
```

### 访问地址

- **普通用户界面**: `http://你的IP地址:3000`
- **管理后台**: `http://你的IP地址:3001`
- **API接口**: `http://你的IP地址:8080/api/xxx`

### 示例（假设IP为 10.198.193.121）