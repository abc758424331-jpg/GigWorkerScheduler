import { createApp } from 'vue'
import App from './App.vue'

// 【新增】引入 Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css' // 引入样式文件

const app = createApp(App)

app.use(ElementPlus) // 【新增】安装插件
app.mount('#app')