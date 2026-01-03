<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const marketList = ref([])

// 1. 加载市场里的单子
const loadMarket = async () => {
  try {
    const res = await axios.get('http://localhost:8080/market/list')
    marketList.value = res.data
  } catch (error) {
    ElMessage.error('无法加载交易市场')
  }
}

// 2. 抢单逻辑
const handleAccept = async (row) => {
  // 因为没有登录系统，我们弹窗问一下“你是谁”
  // 真实场景里，这里直接从登录信息里取 ID
  ElMessageBox.prompt('请输入你的员工ID (谁来接这个班？)', '抢单确认', {
    confirmButtonText: '确定抢单',
    cancelButtonText: '取消',
    inputPattern: /^[0-9]+$/,
    inputErrorMessage: '请输入数字ID'
  }).then(async ({ value }) => {
    const newUserId = value

    try {
      // 调用后端接口抢单
      // POST http://localhost:8080/market/accept?requestId=1&newUserId=2
      await axios.post(`http://localhost:8080/market/accept?requestId=${row.id}&newUserId=${newUserId}`)

      ElMessage.success('🎉 抢单成功！排班已转移到你名下。')
      loadMarket() // 刷新列表，这个单子应该会消失
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '抢单失败')
    }
  })
}

onMounted(() => {
  loadMarket()
})
</script>

<template>
  <el-card class="box-card" style="margin-top: 20px;">
    <template #header>
      <div class="card-header">
        <span>🏪 换班交易大厅 (Market)</span>
        <el-button type="primary" link @click="loadMarket">刷新</el-button>
      </div>
    </template>

    <el-empty v-if="marketList.length === 0" description="暂无转让申请" :image-size="60" />

    <el-table v-else :data="marketList" style="width: 100%">
      <el-table-column label="原班主" width="100">
        <template #default="scope">
          <el-tag type="info">{{ scope.row.ownerName }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="排班时间" width="220">
        <template #default="scope">
          <div>📅 {{ scope.row.work_date }}</div>
          <div style="color: #666; font-size: 12px;">
            ⏰ {{ scope.row.start_time }} - {{ scope.row.end_time }}
          </div>
        </template>
      </el-table-column>

      <el-table-column prop="reason" label="转让理由" />

      <el-table-column label="操作" width="100">
        <template #default="scope">
          <el-button type="danger" size="small" @click="handleAccept(scope.row)">
            ⚡ 抢单
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>