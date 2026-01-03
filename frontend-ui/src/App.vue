<script setup>
import ShiftCalendar from './components/ShiftCalendar.vue'
import UserList from './components/UserList.vue'
import StatsPie from './components/StatsPie.vue'
import ShiftMarket from './components/ShiftMarket.vue' // 【新增】引入交易市场组件
</script>

<template>
  <div class="app-container">
    <el-container>
      <el-header class="main-header">
        <h1>🚀 灵活用工排班系统 (Gig Worker Scheduler)</h1>
      </el-header>

      <el-main>
        <el-row :gutter="20">
          <el-col :span="8">
            <UserList />
            <el-card style="margin-top: 20px;">
              <StatsPie />
            </el-card>
          </el-col>

          <el-col :span="16">
            <el-card>
              <ShiftCalendar />
            </el-card>

            <div style="margin-top: 20px;">
              <ShiftMarket />
            </div>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<style>
body { margin: 0; background-color: #f0f2f5; }
.main-header { background-color: #409EFF; color: white; text-align: center; line-height: 60px; }
.app-container { height: 100vh; }
</style>
