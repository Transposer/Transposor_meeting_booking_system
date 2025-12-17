<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="login-title">会议预约系统</h2>
      <div class="qr-code-section">
        <div class="qr-code-title">
          <el-icon><Iphone /></el-icon>
          <span>手机扫码登录</span>
        </div>
        <div class="qr-code-container">
          <canvas ref="qrCodeCanvas" class="qr-code-canvas"></canvas>
        </div>
        <div class="qr-code-tip">
          <p>使用手机扫描二维码快速访问登录页面</p>
          <div class="ip-info" v-if="currentIP">
            <el-tag type="success" size="small">当前IP: {{ currentIP }}</el-tag>
          </div>
          <el-button 
            type="text" 
            size="small" 
            @click="refreshQRCode"
            :loading="refreshingQRCode"
          >
            <el-icon><Refresh /></el-icon>
            刷新二维码
          </el-button>
        </div>
      </div>
      <el-divider>或</el-divider>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" class="login-form">
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-button"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="login-footer">
            <span>还没有账号？</span>
            <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import QRCode from 'qrcode'

export default {
  name: 'Login',
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    const loginFormRef = ref()
    const loading = ref(false)
    const qrCodeCanvas = ref(null)
    const refreshingQRCode = ref(false)
    const currentIP = ref('')
    
    const loginForm = reactive({
      username: '',
      password: ''
    })
    
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
      ]
    }
    
    // 动态获取本机IP地址 - 简化版本
    const getLocalIP = async () => {
      return new Promise((resolve, reject) => {
        console.log('开始动态获取IP地址...')
        
        // 方法1: 使用WebRTC获取局域网IP（最可靠的方法）
        const RTCPeerConnection = window.RTCPeerConnection || window.mozRTCPeerConnection || window.webkitRTCPeerConnection
        if (RTCPeerConnection) {
          const pc = new RTCPeerConnection({ iceServers: [] })
          let ipFound = false
          
          pc.createDataChannel('')
          pc.createOffer().then(offer => pc.setLocalDescription(offer))
          
          pc.onicecandidate = (ice) => {
            if (ice && ice.candidate && ice.candidate.candidate) {
              const match = ice.candidate.candidate.match(/([0-9]{1,3}(\.[0-9]{1,3}){3})/)
              if (match && match[1]) {
                const myIP = match[1]
                console.log('通过WebRTC获取到局域网IP:', myIP)
                ipFound = true
                pc.onicecandidate = null
                resolve(myIP)
                return
              }
            }
          }
          
          // 超时处理
          setTimeout(() => {
            if (!ipFound) {
              console.log('WebRTC获取IP超时，尝试其他方法...')
              // 方法2: 尝试从外部服务获取公网IP
              fetch('https://api.ipify.org?format=json', { timeout: 3000 })
                .then(response => {
                  if (!response.ok) throw new Error('网络请求失败')
                  return response.json()
                })
                .then(data => {
                  console.log('通过外部API获取到公网IP:', data.ip)
                  resolve(data.ip)
                })
                .catch(error => {
                  console.log('外部API获取失败:', error)
                  // 方法3: 使用当前访问的主机名
                  const hostname = window.location.hostname
                  if (hostname && hostname !== 'localhost' && hostname !== '127.0.0.1') {
                    console.log('使用当前访问的主机名:', hostname)
                    resolve(hostname)
                  } else {
                    // 如果所有方法都失败，提示用户手动输入
                    console.log('所有自动获取方法都失败，需要用户手动输入')
                    reject(new Error('无法自动获取IP地址'))
                  }
                })
            }
          }, 2000)
        } else {
          // 如果不支持WebRTC，直接使用外部API
          fetch('https://api.ipify.org?format=json', { timeout: 3000 })
            .then(response => {
              if (!response.ok) throw new Error('网络请求失败')
              return response.json()
            })
            .then(data => {
              console.log('通过外部API获取到公网IP:', data.ip)
              resolve(data.ip)
            })
            .catch(error => {
              console.log('外部API获取失败:', error)
              const hostname = window.location.hostname
              if (hostname && hostname !== 'localhost' && hostname !== '127.0.0.1') {
                console.log('使用当前访问的主机名:', hostname)
                resolve(hostname)
              } else {
                reject(new Error('无法自动获取IP地址'))
              }
            })
        }
      })
    }
    
    // 获取当前页面URL（使用动态获取的IP）
    const getCurrentPageUrl = async () => {
      const protocol = window.location.protocol
      const port = window.location.port || (protocol === 'https:' ? '443' : '80')
      
      try {
        // 动态获取当前IP
        if (!currentIP.value) {
          currentIP.value = await getLocalIP()
        }
        
        const url = `${protocol}//${currentIP.value}:${port}${window.location.pathname}`
        console.log('生成的动态二维码URL:', url)
        return url
        
      } catch (error) {
        console.error('动态获取IP失败:', error)
        // 如果动态获取失败，提示用户手动输入
        ElMessage.warning('无法自动获取IP地址，请输入当前服务器IP')
        const userIP = prompt('请输入当前服务器的IP地址:')
        if (userIP && userIP.trim()) {
          currentIP.value = userIP.trim()
          const url = `${protocol}//${currentIP.value}:${port}${window.location.pathname}`
          console.log('使用用户输入的IP生成URL:', url)
          return url
        } else {
          throw new Error('用户未输入IP地址，无法生成二维码')
        }
      }
    }
    
    // 生成二维码
    const generateQRCode = async () => {
      if (!qrCodeCanvas.value) return
      
      try {
        const url = await getCurrentPageUrl()
        await QRCode.toCanvas(qrCodeCanvas.value, url, {
          width: 200,
          height: 200,
          margin: 1,
          color: {
            dark: '#333333',
            light: '#FFFFFF'
          }
        })
        
        // 显示当前访问地址
        console.log('二维码URL:', url)
        ElMessage.info(`手机请访问: ${url}`)
      } catch (error) {
        console.error('生成二维码失败:', error)
        // 完全移除备用方案，如果生成失败则显示错误信息
        ElMessage.error('二维码生成失败，请刷新页面重试')
        throw error // 抛出错误让上层处理
      }
    }
    
    // 刷新二维码
    const refreshQRCode = async () => {
      refreshingQRCode.value = true
      try {
        await generateQRCode()
        ElMessage.success('二维码已刷新')
      } catch (error) {
        console.error('刷新二维码失败:', error)
      } finally {
        refreshingQRCode.value = false
      }
    }
    
    const handleLogin = async () => {
      if (!loginFormRef.value) return
      
      await loginFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            const response = await api.post('/user/login', loginForm)
            if (response.code === 200) {
              userStore.setToken(response.data.token)
              userStore.setUser(response.data.user)
              ElMessage.success('登录成功')
              router.push('/home')
            } else {
              ElMessage.error(response.message)
            }
          } catch (error) {
            ElMessage.error('登录失败，请检查用户名和密码')
          } finally {
            loading.value = false
          }
        }
      })
    }
    
    // 页面加载完成后生成二维码
    onMounted(() => {
      nextTick(() => {
        generateQRCode()
      })
    })
    
    return {
      loginFormRef,
      loading,
      loginForm,
      rules,
      qrCodeCanvas,
      refreshingQRCode,
      currentIP,
      handleLogin,
      refreshQRCode
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 450px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
  font-weight: 600;
}

.qr-code-section {
  text-align: center;
  margin-bottom: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.qr-code-title {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 15px;
  font-size: 16px;
  font-weight: 600;
  color: #495057;
}

.qr-code-title .el-icon {
  margin-right: 8px;
  font-size: 18px;
  color: #409eff;
}

.qr-code-container {
  display: flex;
  justify-content: center;
  margin-bottom: 15px;
}

.qr-code-canvas {
  border: 1px solid #dee2e6;
  border-radius: 4px;
  background: white;
}

.qr-code-tip {
  font-size: 14px;
  color: #6c757d;
}

.qr-code-tip p {
  margin: 0 0 10px 0;
}

.qr-code-tip .ip-info {
  margin: 10px 0;
}

.qr-code-tip .el-tag {
  font-family: 'Courier New', monospace;
  font-weight: bold;
}

:deep(.el-divider) {
  margin: 25px 0;
}

:deep(.el-divider__text) {
  background: white;
  padding: 0 15px;
  color: #6c757d;
  font-size: 14px;
}

.login-form {
  width: 100%;
}

.login-button {
  width: 100%;
  height: 45px;
  font-size: 16px;
}

.login-footer {
  text-align: center;
  width: 100%;
}

.login-footer span {
  color: #666;
  margin-right: 5px;
}
</style>