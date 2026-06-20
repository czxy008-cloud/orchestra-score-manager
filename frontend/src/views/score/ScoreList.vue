<template>
  <div class="score-list-page">
    <el-card class="header-card">
      <div class="page-header">
        <div class="header-left">
          <h2 class="page-title">
            <el-icon><FolderOpened /></el-icon>
            乐谱档案库
          </h2>
          <p class="page-subtitle">管理所有交响乐曲目乐谱及版本历史</p>
        </div>
        <div class="header-right">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索标题、作曲家、编曲..."
            style="width: 280px; margin-right: 12px;"
            clearable
            @clear="loadScores"
            @keyup.enter="loadScores"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="openCreateDialog">
            <el-icon><Plus /></el-icon>
            新建乐谱
          </el-button>
        </div>
      </div>
    </el-card>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col v-for="score in scoreList" :key="score.id" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card class="score-card" shadow="hover" @click="goToDetail(score.id)">
          <div class="card-header">
            <div class="score-icon">
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <div class="score-meta">
              <span class="opus-number">{{ score.opusNumber || '无编号' }}</span>
            </div>
          </div>
          <div class="card-body">
            <h3 class="score-title" :title="score.title">{{ score.title }}</h3>
            <div class="score-info">
              <div class="info-row">
                <el-icon><User /></el-icon>
                <span>{{ score.composer }}</span>
              </div>
              <div class="info-row" v-if="score.arranger">
                <el-icon><Edit /></el-icon>
                <span>{{ score.arranger }}</span>
              </div>
              <div class="info-row" v-if="score.movement">
                <el-icon><Collection /></el-icon>
                <span>{{ score.movement }}</span>
              </div>
            </div>
          </div>
          <div class="card-footer">
            <div class="footer-info">
              <el-icon><Clock /></el-icon>
              <span>{{ formatDate(score.updatedAt) }}</span>
            </div>
            <el-button type="primary" size="small" link @click.stop="goToDetail(score.id)">
              查看详情
              <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" v-if="scoreList.length === 0 && !loading">
        <el-empty description="暂无乐谱数据，点击右上角新建乐谱" />
      </el-col>
    </el-row>

    <el-dialog v-model="createDialogVisible" title="新建乐谱档案" width="600px" :close-on-click-modal="false">
      <el-form ref="scoreFormRef" :model="scoreForm" :rules="scoreRules" label-width="100px">
        <el-form-item label="乐谱标题" prop="title">
          <el-input v-model="scoreForm.title" placeholder="请输入乐谱标题" />
        </el-form-item>
        <el-form-item label="作曲家" prop="composer">
          <el-input v-model="scoreForm.composer" placeholder="请输入作曲家姓名" />
        </el-form-item>
        <el-form-item label="编曲者">
          <el-input v-model="scoreForm.arranger" placeholder="请输入编曲者姓名（可选）" />
        </el-form-item>
        <el-form-item label="作品编号">
          <el-input v-model="scoreForm.opusNumber" placeholder="如 Op.55, No.9 等（可选）" />
        </el-form-item>
        <el-form-item label="乐章">
          <el-input v-model="scoreForm.movement" placeholder="如 第一乐章：快板（可选）" />
        </el-form-item>
        <el-form-item label="说明描述">
          <el-input
            v-model="scoreForm.description"
            type="textarea"
            :rows="3"
            placeholder="乐谱背景、演奏要点等说明（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">确定创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  listScores,
  createScore,
  deleteScore
} from '@/api/score'

const router = useRouter()
const scoreList = ref([])
const loading = ref(false)
const searchKeyword = ref('')

const createDialogVisible = ref(false)
const scoreFormRef = ref(null)
const submitting = ref(false)
const scoreForm = ref({
  title: '',
  composer: '',
  arranger: '',
  opusNumber: '',
  movement: '',
  description: ''
})
const scoreRules = {
  title: [{ required: true, message: '请输入乐谱标题', trigger: 'blur' }],
  composer: [{ required: true, message: '请输入作曲家', trigger: 'blur' }]
}

const loadScores = async () => {
  loading.value = true
  try {
    const res = await listScores({ keyword: searchKeyword.value })
    scoreList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const formatDate = (d) => dayjs(d).format('YYYY-MM-DD HH:mm')

const goToDetail = (id) => {
  router.push(`/scores/${id}`)
}

const openCreateDialog = () => {
  scoreForm.value = {
    title: '',
    composer: '',
    arranger: '',
    opusNumber: '',
    movement: '',
    description: ''
  }
  createDialogVisible.value = true
}

const submitCreate = async () => {
  await scoreFormRef.value.validate()
  submitting.value = true
  try {
    await createScore(scoreForm.value)
    ElMessage.success('乐谱创建成功')
    createDialogVisible.value = false
    loadScores()
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

onMounted(loadScores)
</script>

<style lang="scss" scoped>
.score-list-page {
  .header-card {
    border-radius: 8px;
  }

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-left {
      .page-title {
        margin: 0;
        font-size: 22px;
        color: #1a237e;
        display: flex;
        align-items: center;
        gap: 8px;
      }
      .page-subtitle {
        margin: 4px 0 0;
        color: #888;
        font-size: 13px;
      }
    }

    .header-right {
      display: flex;
      align-items: center;
    }
  }

  .score-card {
    margin-top: 16px;
    cursor: pointer;
    transition: all 0.3s;
    border-radius: 8px;

    &:hover {
      transform: translateY(-4px);
      border-color: #1a237e;
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      padding-bottom: 12px;
      border-bottom: 1px dashed #eee;

      .score-icon {
        width: 56px;
        height: 56px;
        background: linear-gradient(135deg, #e8eaf6 0%, #c5cae9 100%);
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #3949ab;
      }

      .score-meta {
        .opus-number {
          font-size: 12px;
          color: #78909c;
          background: #f5f5f5;
          padding: 2px 8px;
          border-radius: 10px;
        }
      }
    }

    .card-body {
      padding: 12px 0;

      .score-title {
        margin: 0 0 8px;
        font-size: 16px;
        font-weight: 600;
        color: #263238;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        line-height: 1.4;
        min-height: 44px;
      }

      .score-info {
        .info-row {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 13px;
          color: #607d8b;
          margin-bottom: 4px;
        }
      }
    }

    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 10px;
      border-top: 1px dashed #eee;

      .footer-info {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        color: #90a4ae;
      }
    }
  }
}
</style>
