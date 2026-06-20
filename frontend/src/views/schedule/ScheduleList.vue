<template>
  <div class="schedule-page">
    <el-card class="header-card">
      <div class="page-header">
        <div class="header-left">
          <h2 class="page-title">
            <el-icon><Calendar /></el-icon>
            排练日程管理
          </h2>
          <p class="page-subtitle">智能排练计划编排，自动检测声部与成员时间冲突</p>
        </div>
        <div class="header-right">
          <el-select v-model="viewMode" style="width: 120px; margin-right: 12px;">
            <el-option label="日历视图" value="calendar" />
            <el-option label="列表视图" value="list" />
          </el-select>
          <el-select v-model="filterSection" placeholder="按声部筛选" clearable style="width: 180px; margin-right: 12px;">
            <el-option v-for="s in sectionList" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
          <el-button @click="exportRangeICal" style="margin-right: 8px;">
            <el-icon><Download /></el-icon>
            导出日历
          </el-button>
          <el-button type="primary" @click="openCreateDialog">
            <el-icon><Plus /></el-icon>
            新建排练
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card class="calendar-card" style="margin-top: 16px;" v-loading="loading">
      <div class="calendar-toolbar">
        <el-button-group>
          <el-button @click="changeMonth(-1)">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
          <el-button @click="goToToday">今天</el-button>
          <el-button @click="changeMonth(1)">
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </el-button-group>
        <span class="current-month">{{ currentMonthText }}</span>
      </div>

      <div v-if="viewMode === 'calendar'" class="calendar-grid">
        <div class="calendar-weekdays">
          <div v-for="(day, idx) in weekdays" :key="idx" class="weekday-cell">
            {{ day }}
          </div>
        </div>
        <div class="calendar-days">
          <div v-for="(day, idx) in calendarDays" :key="idx"
               class="day-cell"
               :class="{ 'other-month': !day.inMonth, 'is-today': day.isToday }"
               @click="selectDate(day)">
            <div class="day-number">{{ day.date.getDate() }}</div>
            <div class="day-events">
              <div v-for="evt in day.events" :key="evt.id"
                   class="event-chip"
                   :class="{ 'has-conflict': evt.hasConflict }"
                   @click.stop="openScheduleDetail(evt)">
                <span class="event-time">{{ formatShortTime(evt.startTime) }}</span>
                <span class="event-title" :title="evt.title">{{ evt.title }}</span>
                <el-icon v-if="evt.hasConflict" size="12" color="#fff"><WarningFilled /></el-icon>
              </div>
              <div v-if="day.events.length > 3" class="more-events">
                +{{ day.events.length - 3 }} 更多
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="schedule-list">
        <el-table :data="scheduleList" style="width: 100%">
          <el-table-column label="日期" width="140">
            <template #default="{ row }">{{ formatShortDate(row.startTime) }}</template>
          </el-table-column>
          <el-table-column label="时间" width="160">
            <template #default="{ row }">
              <span class="time-range">
                {{ formatTime(row.startTime) }} - {{ formatTime(row.endTime) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="排练名称" min-width="180" />
          <el-table-column label="参演声部" min-width="240">
            <template #default="{ row }">
              <el-tag v-for="sec in row.sections" :key="sec.sectionId" size="small"
                      :style="{ margin: '2px' }">
                {{ sec.sectionName }}
              </el-tag>
              <span v-if="!row.sections || row.sections.length === 0" style="color: #888;">未指定</span>
            </template>
          </el-table-column>
          <el-table-column label="冲突" width="80" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.hasConflict" type="danger" size="small" effect="dark">
                <el-icon><WarningFilled /></el-icon>
                {{ row.conflicts?.length || 0 }}
              </el-tag>
              <el-tag v-else type="success" size="small">正常</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="location" label="地点" width="140" show-overflow-tooltip />
          <el-table-column label="操作" width="220" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" size="small" link @click="openScheduleDetail(row)">
                详情
              </el-button>
              <el-button type="success" size="small" link @click="exportSingleICal(row)">
                导出
              </el-button>
              <el-button type="danger" size="small" link @click="removeSchedule(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <el-dialog v-model="detailDialogVisible" :title="selectedSchedule?.title || '日程详情'" width="600px">
      <div v-if="selectedSchedule" class="schedule-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="时间" :span="2">
            {{ formatFullDate(selectedSchedule.startTime) }} ~ {{ formatTime(selectedSchedule.endTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="地点">{{ selectedSchedule.location || '未指定' }}</el-descriptions-item>
          <el-descriptions-item label="指挥">
            {{ selectedSchedule.conductorName || '未指定' }}
          </el-descriptions-item>
          <el-descriptions-item label="关联乐谱" :span="2">
            <span v-if="selectedSchedule.scoreTitle">
              {{ selectedSchedule.scoreTitle }}
              <el-tag v-if="selectedSchedule.versionNumber" size="small" type="info">
                {{ selectedSchedule.versionNumber }}
              </el-tag>
            </span>
            <span v-else style="color: #888;">未关联</span>
          </el-descriptions-item>
          <el-descriptions-item label="参演声部" :span="2">
            <div class="sections-grid">
              <div v-for="sec in selectedSchedule.sections" :key="sec.sectionId" class="section-item">
                <el-tag type="primary" effect="plain" size="small">{{ sec.sectionName }}</el-tag>
                <span class="section-category">{{ getCategoryText(sec.category) }}</span>
              </div>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="说明" :span="2">
            {{ selectedSchedule.description || '无' }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="selectedSchedule.hasConflict" class="conflict-section">
          <div class="conflict-title">
            <el-icon color="#e53935"><WarningFilled /></el-icon>
            时间冲突提醒
            <el-tag type="danger" size="small">{{ selectedSchedule.conflicts?.length || 0 }} 处</el-tag>
          </div>
          <el-alert v-for="(conflict, idx) in selectedSchedule.conflicts" :key="idx"
                    :title="conflict.conflictDetail"
                    :type="conflict.conflictType === 'MEMBER_TIME' ? 'warning' : 'error'"
                    :closable="false"
                    style="margin-bottom: 8px;">
            <template #icon>
              <el-icon>
                <component :is="conflict.conflictType === 'MEMBER_TIME' ? 'User' : 'UserFilled'" />
              </el-icon>
            </template>
          </el-alert>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="openEditDialog(selectedSchedule)">编辑</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="createDialogVisible" :title="isEditMode ? '编辑排练' : '新建排练'"
               width="700px" :close-on-click-modal="false">
      <el-form ref="scheduleFormRef" :model="scheduleForm" :rules="scheduleRules" label-width="100px">
        <el-form-item label="排练标题" prop="title">
          <el-input v-model="scheduleForm.title" placeholder="如：贝多芬第五交响曲全曲排练" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="scheduleForm.startTime" type="datetime"
                              placeholder="选择开始时间" value-format="YYYY-MM-DDTHH:mm:ss"
                              style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="scheduleForm.endTime" type="datetime"
                              placeholder="选择结束时间" value-format="YYYY-MM-DDTHH:mm:ss"
                              style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="排练地点">
          <el-input v-model="scheduleForm.location" placeholder="如：一号排练厅" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="关联乐谱">
              <el-select v-model="scheduleForm.scoreId" placeholder="选择乐谱"
                         filterable style="width: 100%;" clearable @change="onScoreChange">
                <el-option v-for="s in scoreList" :key="s.id" :label="s.title" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="使用版本">
              <el-select v-model="scheduleForm.versionId" placeholder="选择版本"
                         style="width: 100%;" clearable :disabled="!scheduleForm.scoreId">
                <el-option v-for="v in versionOptions" :key="v.id"
                           :label="v.versionNumber + (v.isDraft === 1 ? ' (草稿)' : '')"
                           :value="v.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="参演声部" prop="sectionIds">
          <el-select v-model="scheduleForm.sectionIds" multiple collapse-tags collapse-tags-tooltip
                     placeholder="选择参演的各声部" style="width: 100%;">
            <el-option-group v-for="group in groupedSections" :key="group.category"
                             :label="getCategoryText(group.category)">
              <el-option v-for="s in group.items" :key="s.id" :label="s.name" :value="s.id" />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item label="说明描述">
          <el-input v-model="scheduleForm.description" type="textarea" :rows="3"
                    placeholder="排练要点、注意事项等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitSchedule">
          {{ isEditMode ? '保存修改' : '创建并检测冲突' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  listSchedules,
  getSchedule,
  createSchedule,
  updateSchedule,
  deleteSchedule,
  listSchedulesBySection,
  exportICal,
  exportICalByRange
} from '@/api/schedule'
import { listSections } from '@/api/section'
import { listScores as getScoreList, getVersionTree } from '@/api/score'

const loading = ref(false)
const viewMode = ref('calendar')
const filterSection = ref(null)

const currentDate = ref(dayjs())
const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
const scheduleList = ref([])
const sectionList = ref([])
const scoreList = ref([])
const versionOptions = ref([])

const currentMonthText = computed(() => currentDate.value.format('YYYY年MM月'))

const calendarDays = computed(() => {
  const year = currentDate.value.year()
  const month = currentDate.value.month()
  const firstDay = dayjs(new Date(year, month, 1))
  const startDay = firstDay.day()
  const startDate = firstDay.subtract(startDay, 'day')
  const days = []
  for (let i = 0; i < 42; i++) {
    const date = startDate.add(i, 'day')
    const events = scheduleList.value.filter(s => {
      return dayjs(s.startTime).isSame(date, 'day')
    })
    days.push({
      date: date.toDate(),
      inMonth: date.month() === month,
      isToday: date.isSame(dayjs(), 'day'),
      events
    })
  }
  return days
})

const groupedSections = computed(() => {
  const map = {}
  sectionList.value.forEach(s => {
    if (!map[s.category]) map[s.category] = []
    map[s.category].push(s)
  })
  return Object.entries(map).map(([category, items]) => ({ category, items }))
})

const detailDialogVisible = ref(false)
const selectedSchedule = ref(null)

const createDialogVisible = ref(false)
const isEditMode = ref(false)
const editId = ref(null)
const scheduleFormRef = ref(null)
const submitting = ref(false)
const scheduleForm = ref({
  title: '',
  startTime: null,
  endTime: null,
  location: '',
  scoreId: null,
  versionId: null,
  sectionIds: [],
  description: ''
})
const scheduleRules = {
  title: [{ required: true, message: '请输入排练标题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  sectionIds: [{ required: true, type: 'array', message: '请选择至少一个声部', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const [sectionsRes, scoresRes] = await Promise.all([
      listSections(),
      getScoreList({})
    ])
    sectionList.value = sectionsRes.data || []
    scoreList.value = scoresRes.data || []
    await loadSchedules()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadSchedules = async () => {
  try {
    const start = currentDate.value.startOf('month').format('YYYY-MM-DDTHH:mm:ss')
    const end = currentDate.value.endOf('month').format('YYYY-MM-DDTHH:mm:ss')
    let res
    if (filterSection.value) {
      res = await listSchedulesBySection(filterSection.value, { start, end })
    } else {
      res = await listSchedules({ start, end })
    }
    scheduleList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const changeMonth = (delta) => {
  currentDate.value = currentDate.value.add(delta, 'month')
  loadSchedules()
}

const goToToday = () => {
  currentDate.value = dayjs()
  loadSchedules()
}

const selectDate = (day) => {
}

const openScheduleDetail = async (row) => {
  try {
    const res = await getSchedule(row.id)
    selectedSchedule.value = res.data
    detailDialogVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const openCreateDialog = () => {
  isEditMode.value = false
  editId.value = null
  scheduleForm.value = {
    title: '',
    startTime: null,
    endTime: null,
    location: '',
    scoreId: null,
    versionId: null,
    sectionIds: [],
    description: ''
  }
  versionOptions.value = []
  createDialogVisible.value = true
}

const openEditDialog = async (row) => {
  isEditMode.value = true
  editId.value = row.id
  try {
    const res = await getSchedule(row.id)
    const d = res.data
    scheduleForm.value = {
      title: d.title,
      startTime: d.startTime,
      endTime: d.endTime,
      location: d.location || '',
      scoreId: d.scoreId || null,
      versionId: d.versionId || null,
      sectionIds: (d.sections || []).map(s => s.sectionId),
      description: d.description || ''
    }
    if (d.scoreId) {
      await loadVersionOptions(d.scoreId)
    }
    detailDialogVisible.value = false
    createDialogVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const onScoreChange = async (scoreId) => {
  scheduleForm.value.versionId = null
  if (scoreId) {
    await loadVersionOptions(scoreId)
  } else {
    versionOptions.value = []
  }
}

const loadVersionOptions = async (scoreId) => {
  try {
    const res = await getVersionTree(scoreId)
    const versions = []
    const flatten = (nodes) => {
      nodes.forEach(n => {
        versions.push({ id: n.id, versionNumber: n.versionNumber, isDraft: n.isDraft })
        if (n.children) flatten(n.children)
      })
    }
    flatten(res.data || [])
    versionOptions.value = versions
  } catch (e) {
    console.error(e)
  }
}

const submitSchedule = async () => {
  await scheduleFormRef.value.validate()
  submitting.value = true
  try {
    if (isEditMode.value) {
      await updateSchedule(editId.value, scheduleForm.value)
      ElMessage.success('修改成功，已重新检测冲突')
    } else {
      await createSchedule(scheduleForm.value)
      ElMessage.success('创建成功，已检测声部冲突')
    }
    createDialogVisible.value = false
    loadSchedules()
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

const removeSchedule = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除排练「${row.title}」吗？`, '提示', { type: 'warning' })
    await deleteSchedule(row.id)
    ElMessage.success('已删除')
    loadSchedules()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const exportSingleICal = async (row) => {
  try {
    const res = await exportICal(row.id)
    downloadBlob(res, `排练-${row.title}.ics`)
    ElMessage.success('导出成功')
  } catch (e) {
    console.error(e)
  }
}

const exportRangeICal = async () => {
  try {
    const start = currentDate.value.startOf('month').format('YYYY-MM-DDTHH:mm:ss')
    const end = currentDate.value.endOf('month').format('YYYY-MM-DDTHH:mm:ss')
    const res = await exportICalByRange({ start, end })
    downloadBlob(res, `${currentMonthText.value}排练日程.ics`)
    ElMessage.success('导出成功')
  } catch (e) {
    console.error(e)
  }
}

const downloadBlob = (data, filename) => {
  const blob = new Blob([data], { type: 'text/calendar;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}

const getCategoryText = (c) => {
  const map = { STRINGS: '弦乐组', BRASS: '铜管组', WOODWINDOW: '木管组', PERCUSSION: '打击乐组', OTHER: '其他' }
  return map[c] || c
}

const formatShortDate = (d) => dayjs(d).format('MM月DD日')
const formatFullDate = (d) => dayjs(d).format('YYYY年MM月DD日 HH:mm')
const formatTime = (d) => dayjs(d).format('HH:mm')
const formatShortTime = (d) => dayjs(d).format('HH:mm')

onMounted(loadData)
</script>

<style lang="scss" scoped>
.schedule-page {
  .header-card, .calendar-card { border-radius: 8px; }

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
    .header-right { display: flex; align-items: center; }
  }

  .calendar-toolbar {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #eee;
    .current-month { font-size: 18px; font-weight: 600; color: #263238; }
  }

  .calendar-grid {
    .calendar-weekdays {
      display: grid;
      grid-template-columns: repeat(7, 1fr);
      margin-bottom: 8px;
      .weekday-cell {
        padding: 10px;
        text-align: center;
        font-weight: 600;
        color: #555;
        font-size: 14px;
      }
    }
    .calendar-days {
      display: grid;
      grid-template-columns: repeat(7, 1fr);
      gap: 2px;
      background: #e0e0e0;
      border: 1px solid #e0e0e0;
    }
    .day-cell {
      background: #fff;
      min-height: 110px;
      padding: 6px;
      cursor: pointer;
      transition: background 0.2s;

      &:hover { background: #f5f7fa; }
      &.other-month { background: #fafafa; opacity: 0.6; }
      &.is-today .day-number {
        background: #1a237e;
        color: #fff;
        border-radius: 50%;
        width: 26px;
        height: 26px;
        line-height: 26px;
        text-align: center;
      }

      .day-number { font-size: 14px; font-weight: 500; margin-bottom: 4px; }

      .day-events {
        .event-chip {
          display: flex;
          align-items: center;
          gap: 4px;
          padding: 2px 6px;
          background: linear-gradient(135deg, #e3f2fd, #bbdefb);
          color: #1565c0;
          border-radius: 4px;
          font-size: 11px;
          margin-bottom: 3px;
          cursor: pointer;
          overflow: hidden;

          &.has-conflict {
            background: linear-gradient(135deg, #ffebee, #ffcdd2);
            color: #c62828;
          }

          .event-time { flex-shrink: 0; font-weight: 600; }
          .event-title {
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            flex: 1;
          }
        }

        .more-events {
          font-size: 11px;
          color: #1565c0;
          text-align: center;
          padding: 2px;
          cursor: pointer;
        }
      }
    }
  }

  .time-range { font-family: monospace; color: #37474f; }

  .schedule-detail {
    .sections-grid {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      .section-item {
        display: flex;
        align-items: center;
        gap: 6px;
        .section-category { font-size: 11px; color: #888; }
      }
    }
    .conflict-section {
      margin-top: 20px;
      .conflict-title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 15px;
        font-weight: 600;
        margin-bottom: 12px;
        padding-bottom: 8px;
        border-bottom: 1px dashed #ffcdd2;
      }
    }
  }

  @media (max-width: 768px) {
    .page-header {
      flex-direction: column;
      align-items: flex-start !important;
      gap: 12px;
      .header-right { width: 100%; flex-wrap: wrap; gap: 8px; }
    }
    .calendar-grid .day-cell { min-height: 80px; }
  }
}
</style>
