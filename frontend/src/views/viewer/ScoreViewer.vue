<template>
  <div class="score-viewer-page">
    <div class="viewer-layout">
      <div class="sidebar-left" :class="{ collapsed: leftCollapsed }">
        <div class="sidebar-toggle" @click="leftCollapsed = !leftCollapsed">
          <el-icon><Fold v-if="!leftCollapsed" /><Expand v-else /></el-icon>
        </div>

        <div v-if="!leftCollapsed" class="sidebar-content">
          <div class="sidebar-section">
            <div class="section-title">乐谱选择</div>
            <el-select v-model="selectedScoreId" placeholder="选择乐谱"
                       filterable style="width: 100%;" clearable @change="onScoreChange">
              <el-option v-for="s in scoreList" :key="s.id" :label="s.title" :value="s.id" />
            </el-select>
          </div>

          <div class="sidebar-section" v-if="selectedScoreId">
            <div class="section-title">版本选择</div>
            <el-select v-model="selectedVersionId" placeholder="选择版本" style="width: 100%;" @change="onVersionChange">
              <el-option v-for="v in flatVersions" :key="v.id"
                         :label="v.versionNumber + (v.isDraft === 1 ? ' 草稿' : '')"
                         :value="v.id">
                <span>{{ v.versionNumber }}</span>
                <el-tag v-if="v.isDraft === 1" size="small" type="warning" style="margin-left: 8px;">草稿</el-tag>
              </el-option>
            </el-select>
          </div>

          <div class="sidebar-section" v-if="selectedVersionId">
            <div class="section-title">文件类型</div>
            <el-radio-group v-model="viewFileType" @change="onFileTypeChange">
              <el-radio-button label="FULL_SCORE">总谱</el-radio-button>
              <el-radio-button label="SECTION_PART">分谱</el-radio-button>
            </el-radio-group>
          </div>

          <div class="sidebar-section" v-if="viewFileType === 'SECTION_PART' && sectionPartOptions.length">
            <div class="section-title">声部分谱</div>
            <el-select v-model="selectedFileId" placeholder="选择声部" style="width: 100%;" @change="loadFile">
              <el-option v-for="f in sectionPartOptions" :key="f.id"
                         :label="getSectionName(f.sectionId)"
                         :value="f.id" />
            </el-select>
          </div>

          <div class="sidebar-section" v-if="totalPages > 0">
            <div class="section-title">页面导航</div>
            <div class="page-navigator">
              <el-input-number v-model="currentPage" :min="1" :max="totalPages"
                               controls-position="right" size="small" style="width: 100%;"
                               @change="goToPage(currentPage)" />
              <div class="page-thumbnails">
                <div v-for="p in totalPages" :key="p"
                     class="thumb-item"
                     :class="{ active: p === currentPage, 'has-annotation': hasAnnotationOnPage(p) }"
                     @click="goToPage(p)">
                  <span class="page-no">{{ p }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="sidebar-section">
            <div class="section-title">显示选项</div>
            <el-checkbox v-model="showGlobalAnnotations">显示全局批注</el-checkbox>
            <el-checkbox v-model="showPersonalAnnotations">显示我的笔记</el-checkbox>
          </div>
        </div>
      </div>

      <div class="viewer-main">
        <div class="viewer-toolbar">
          <div class="toolbar-left">
            <el-button size="small" :disabled="currentPage <= 1" @click="prevPage">
              <el-icon><ArrowLeft /></el-icon>
              上一页
            </el-button>
            <div class="page-indicator">
              <span class="current">{{ currentPage }}</span>
              <span class="sep">/</span>
              <span class="total">{{ totalPages || 0 }}</span>
            </div>
            <el-button size="small" :disabled="currentPage >= totalPages" @click="nextPage">
              下一页
              <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>

          <div class="toolbar-center">
            <el-button size="small" :disabled="scale <= 0.5" @click="zoomOut">
              <el-icon><ZoomOut /></el-icon>
            </el-button>
            <el-select v-model="scale" size="small" style="width: 100px;" @change="applyScale">
              <el-option :value="0.5" label="50%" />
              <el-option :value="0.75" label="75%" />
              <el-option :value="1" label="100%" />
              <el-option :value="1.25" label="125%" />
              <el-option :value="1.5" label="150%" />
              <el-option :value="2" label="200%" />
            </el-select>
            <el-button size="small" :disabled="scale >= 2" @click="zoomIn">
              <el-icon><ZoomIn /></el-icon>
            </el-button>
            <el-button size="small" @click="fitWidth">适应宽度</el-button>
          </div>

          <div class="toolbar-right">
            <el-button size="small" type="warning" :class="{ active: annotationMode }" @click="toggleAnnotationMode">
              <el-icon><EditPen /></el-icon>
              {{ annotationMode ? '退出标注' : '添加笔记' }}
            </el-button>
            <el-button size="small" type="danger"
                       v-if="userStore.isConductor || userStore.isAdmin"
                       :class="{ active: globalAnnotationMode }"
                       @click="toggleGlobalAnnotationMode">
              <el-icon><Flag /></el-icon>
              {{ globalAnnotationMode ? '退出全局' : '全局批注' }}
            </el-button>
          </div>
        </div>

        <div class="viewer-canvas-wrapper"
             ref="canvasWrapperRef"
             @click="handleCanvasClick"
             @wheel.prevent="handleWheel"
             @touchstart="handleTouchStart"
             @touchmove.prevent="handleTouchMove"
             @touchend="handleTouchEnd">
          <div v-loading="pdfLoading" class="pdf-loading" element-loading-text="正在加载乐谱...">
            <div v-if="pdfUrl" class="pdf-container" :style="{ transform: `scale(${scale})` }">
              <canvas ref="pdfCanvasRef" class="pdf-canvas" />
              <div v-if="showAnnotations" class="annotation-layer">
                <div v-for="ann in pageAnnotations" :key="ann.id"
                     class="annotation-marker"
                     :class="ann.annotationType"
                     :style="{ left: (ann.xPosition * 100) + '%', top: (ann.yPosition * 100) + '%', background: ann.color }"
                     @click.stop="openAnnotationDetail(ann)">
                  <el-icon size="14">
                    <component :is="ann.annotationType === 'GLOBAL' ? 'FlagFilled' : 'EditPen'" />
                  </el-icon>
                  <div class="annotation-popup">
                    <div class="popup-header">
                      <el-tag size="small" :type="ann.annotationType === 'GLOBAL' ? 'danger' : 'warning'">
                        {{ ann.annotationType === 'GLOBAL' ? '指挥批注' : '个人笔记' }}
                      </el-tag>
                      <span class="creator">{{ getCreatorName(ann.createdBy) }}</span>
                    </div>
                    <div class="popup-content">{{ ann.content }}</div>
                    <div class="popup-actions" v-if="canEditAnnotation(ann)">
                      <el-button size="small" link type="primary" @click.stop="editAnnotation(ann)">编辑</el-button>
                      <el-button size="small" link type="danger" @click.stop="removeAnnotation(ann)">删除</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div v-else-if="!pdfLoading" class="no-file-tip">
              <el-empty description="请先选择乐谱版本和文件" />
            </div>
          </div>
        </div>

        <div v-if="annotationMode || globalAnnotationMode" class="mode-tip">
          <el-alert
            :title="globalAnnotationMode ? '全局批注模式：点击乐谱任意位置添加指挥批注（所有乐手可见）' : '个人笔记模式：点击乐谱任意位置添加仅自己可见的练习笔记'"
            :type="globalAnnotationMode ? 'error' : 'warning'"
            show-icon
            :closable="false" />
        </div>
      </div>

      <div class="sidebar-right" :class="{ collapsed: rightCollapsed }">
        <div class="sidebar-toggle" @click="rightCollapsed = !rightCollapsed">
          <el-icon><Expand v-if="!rightCollapsed" /><Fold v-else /></el-icon>
        </div>

        <div v-if="!rightCollapsed" class="sidebar-content">
          <div class="sidebar-section">
            <div class="section-title">
              批注列表
              <el-tag size="small" type="info">{{ annotations.length }}</el-tag>
            </div>
            <div v-if="annotations.length === 0" class="empty-annotations">
              <el-empty description="暂无批注" :image-size="50" />
            </div>
            <div v-else class="annotations-list">
              <div v-for="ann in annotations" :key="ann.id"
                   class="annotation-item"
                   :class="{ active: currentAnnotationId === ann.id }"
                   @click="jumpToAnnotation(ann)">
                <div class="item-header">
                  <el-tag size="small" :type="ann.annotationType === 'GLOBAL' ? 'danger' : 'warning'">
                    P{{ ann.pageNumber }}
                  </el-tag>
                  <span class="type-text">{{ ann.annotationType === 'GLOBAL' ? '指挥批注' : '个人笔记' }}</span>
                </div>
                <div class="item-content" :style="{ borderLeftColor: ann.color }">
                  {{ ann.content }}
                </div>
                <div class="item-footer">
                  <span>{{ getCreatorName(ann.createdBy) }}</span>
                  <div class="actions" v-if="canEditAnnotation(ann)">
                    <el-button size="small" link @click.stop="editAnnotation(ann)">
                      <el-icon><Edit /></el-icon>
                    </el-button>
                    <el-button size="small" link type="danger" @click.stop="removeAnnotation(ann)">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="annotationDialogVisible"
               :title="editingAnnotation ? '编辑批注' : (globalAnnotationMode ? '添加全局批注' : '添加个人笔记')"
               width="500px">
      <el-form ref="annotationFormRef" :model="annotationForm" label-width="80px">
        <el-form-item label="位置">
          <span>第 {{ currentPage }} 页 ({{ (annotationForm.xPosition * 100).toFixed(0) }}%, {{ (annotationForm.yPosition * 100).toFixed(0) }}%)</span>
        </el-form-item>
        <el-form-item label="类型" v-if="userStore.isConductor || userStore.isAdmin">
          <el-radio-group v-model="annotationForm.annotationType">
            <el-radio value="PERSONAL">个人笔记 (仅自己可见)</el-radio>
            <el-radio value="GLOBAL">全局批注 (所有人可见)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="annotationForm.content" type="textarea" :rows="4"
                    :placeholder="globalAnnotationMode ? '请输入指挥批注内容...' : '请输入个人练习笔记...'" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="annotationForm.color" show-alpha />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="annotationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAnnotation">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as pdfjsLib from 'pdfjs-dist'
import {
  DocumentInitParameters,
  PDFDocumentProxy,
  PDFPageProxy
} from 'pdfjs-dist/types/src/display/api'
import { useUserStore } from '@/stores/user'
import {
  listScores,
  getVersionTree,
  getFilesByVersion,
  getSectionFiles
} from '@/api/score'
import { listSections } from '@/api/section'
import { listUsers } from '@/api/user'
import {
  getAllVisibleAnnotations,
  getAnnotationsByPage,
  createAnnotation,
  updateAnnotation,
  deleteAnnotation
} from '@/api/annotation'

// @ts-ignore
pdfjsLib.GlobalWorkerOptions.workerSrc = `https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js`

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const leftCollapsed = ref(false)
const rightCollapsed = ref(false)

const scoreList = ref([])
const sectionList = ref([])
const userList = ref([])
const selectedScoreId = ref(null)
const selectedVersionId = ref(null)
const versionTree = ref([])
const fileList = ref([])
const selectedFileId = ref(null)
const viewFileType = ref('FULL_SCORE')

const pdfCanvasRef = ref(null)
const canvasWrapperRef = ref(null)
const pdfLoading = ref(false)
let pdfDoc = null
const currentPage = ref(1)
const totalPages = ref(0)
const scale = ref(1)
const pdfUrl = ref(null)

const showGlobalAnnotations = ref(true)
const showPersonalAnnotations = ref(true)
const annotationMode = ref(false)
const globalAnnotationMode = ref(false)
const annotations = ref([])
const editingAnnotation = ref(null)
const currentAnnotationId = ref(null)
const annotationDialogVisible = ref(false)
const annotationFormRef = ref(null)
const annotationForm = ref({
  id: null,
  versionId: null,
  fileId: null,
  pageNumber: 1,
  xPosition: 0.5,
  yPosition: 0.5,
  annotationType: 'PERSONAL',
  content: '',
  color: '#FFE066'
})

let touchStartDist = 0
let touchStartScale = 1

const flatVersions = computed(() => {
  const result = []
  const flatten = (nodes) => {
    nodes.forEach(n => {
      result.push({ id: n.id, versionNumber: n.versionNumber, isDraft: n.isDraft })
      if (n.children) flatten(n.children)
    })
  }
  flatten(versionTree.value)
  return result
})

const sectionPartOptions = computed(() => {
  return fileList.value.filter(f => f.fileType === 'SECTION_PART')
})

const showAnnotations = computed(() => showGlobalAnnotations.value || showPersonalAnnotations.value)

const pageAnnotations = computed(() => {
  return annotations.value.filter(a => {
    if (a.pageNumber !== currentPage.value) return false
    if (a.annotationType === 'GLOBAL' && !showGlobalAnnotations.value) return false
    if (a.annotationType === 'PERSONAL' && !showPersonalAnnotations.value) return false
    return true
  })
})

const loadScores = async () => {
  try {
    const [scoresRes, sectionsRes, usersRes] = await Promise.all([
      listScores({}),
      listSections(),
      listUsers()
    ])
    scoreList.value = scoresRes.data || []
    sectionList.value = sectionsRes.data || []
    userList.value = usersRes.data || []

    if (route.query.scoreId) {
      selectedScoreId.value = Number(route.query.scoreId)
      await onScoreChange()
      if (route.query.versionId) {
        selectedVersionId.value = Number(route.query.versionId)
        await onVersionChange()
        if (route.query.fileId) {
          selectedFileId.value = Number(route.query.fileId)
          await loadFile()
        }
      }
    }
  } catch (e) {
    console.error(e)
  }
}

const onScoreChange = async () => {
  selectedVersionId.value = null
  versionTree.value = []
  fileList.value = []
  pdfUrl.value = null
  currentPage.value = 1
  totalPages.value = 0
  annotations.value = []
  if (!selectedScoreId.value) return
  try {
    const res = await getVersionTree(selectedScoreId.value)
    versionTree.value = res.data || []
    if (flatVersions.value.length > 0) {
      selectedVersionId.value = flatVersions.value[flatVersions.value.length - 1].id
      await onVersionChange()
    }
  } catch (e) {
    console.error(e)
  }
}

const onVersionChange = async () => {
  fileList.value = []
  pdfUrl.value = null
  currentPage.value = 1
  totalPages.value = 0
  annotations.value = []
  selectedFileId.value = null
  if (!selectedVersionId.value) return
  try {
    const res = await getFilesByVersion(selectedVersionId.value)
    fileList.value = res.data || []
    onFileTypeChange()
    loadAnnotations()
  } catch (e) {
    console.error(e)
  }
}

const onFileTypeChange = () => {
  if (viewFileType.value === 'FULL_SCORE') {
    const fullScore = fileList.value.find(f => f.fileType === 'FULL_SCORE')
    selectedFileId.value = fullScore ? fullScore.id : null
  } else {
    selectedFileId.value = sectionPartOptions.value.length ? sectionPartOptions.value[0].id : null
  }
  loadFile()
}

const loadFile = async () => {
  pdfUrl.value = null
  if (!selectedFileId.value) return
  const file = fileList.value.find(f => f.id === selectedFileId.value)
  if (!file) return
  pdfUrl.value = '/api/files/' + file.filePath
  await nextTick()
  renderPdf()
  loadAnnotations()
}

const renderPdf = async () => {
  if (!pdfUrl.value || !pdfCanvasRef.value) return
  pdfLoading.value = true
  try {
    if (pdfDoc) {
      try { pdfDoc.destroy() } catch (e) {}
    }
    const loadingTask = pdfjsLib.getDocument({ url: pdfUrl.value })
    pdfDoc = await loadingTask.promise
    totalPages.value = pdfDoc.numPages
    currentPage.value = 1
    await renderPage(currentPage.value)
  } catch (e) {
    console.error('PDF加载失败:', e)
    ElMessage.error('PDF加载失败')
  } finally {
    pdfLoading.value = false
  }
}

const renderPage = async (pageNum) => {
  if (!pdfDoc || !pdfCanvasRef.value) return
  const page = await pdfDoc.getPage(pageNum)
  const viewport = page.getViewport({ scale: 1.5 })
  const canvas = pdfCanvasRef.value
  const ctx = canvas.getContext('2d')
  canvas.width = viewport.width
  canvas.height = viewport.height
  await page.render({
    canvasContext: ctx,
    viewport: viewport
  }).promise
}

const goToPage = async (p) => {
  if (p < 1 || p > totalPages.value) return
  currentPage.value = p
  await renderPage(p)
  if (canvasWrapperRef.value) {
    canvasWrapperRef.value.scrollTop = 0
  }
}

const prevPage = () => goToPage(currentPage.value - 1)
const nextPage = () => goToPage(currentPage.value + 1)

const zoomIn = () => {
  if (scale.value < 2) {
    scale.value = Math.min(2, scale.value + 0.25)
    applyScale()
  }
}

const zoomOut = () => {
  if (scale.value > 0.5) {
    scale.value = Math.max(0.5, scale.value - 0.25)
    applyScale()
  }
}

const applyScale = () => {}

const fitWidth = async () => {
  if (!pdfDoc) return
  const page = await pdfDoc.getPage(1)
  const viewport = page.getViewport({ scale: 1 })
  if (canvasWrapperRef.value) {
    const wrapperWidth = canvasWrapperRef.value.clientWidth - 40
    scale.value = wrapperWidth / viewport.width
    scale.value = Math.max(0.5, Math.min(2, scale.value))
  }
}

const handleWheel = (e) => {
  if (e.ctrlKey) {
    e.preventDefault()
    if (e.deltaY < 0) zoomIn()
    else zoomOut()
  }
}

const handleTouchStart = (e) => {
  if (e.touches.length === 2) {
    const dx = e.touches[0].clientX - e.touches[1].clientX
    const dy = e.touches[0].clientY - e.touches[1].clientY
    touchStartDist = Math.sqrt(dx * dx + dy * dy)
    touchStartScale = scale.value
  }
}

const handleTouchMove = (e) => {
  if (e.touches.length === 2 && touchStartDist > 0) {
    const dx = e.touches[0].clientX - e.touches[1].clientX
    const dy = e.touches[0].clientY - e.touches[1].clientY
    const dist = Math.sqrt(dx * dx + dy * dy)
    const ratio = dist / touchStartDist
    scale.value = Math.max(0.5, Math.min(2, touchStartScale * ratio))
  }
}

const handleTouchEnd = () => {
  touchStartDist = 0
}

const handleCanvasClick = (e) => {
  if (!annotationMode.value && !globalAnnotationMode.value) return
  if (!canvasWrapperRef.value) return
  const rect = canvasWrapperRef.value.getBoundingClientRect()
  const x = (e.clientX - rect.left) / rect.width
  const y = (e.clientY - rect.top) / rect.height
  openAnnotationDialog(null, x, y)
}

const loadAnnotations = async () => {
  if (!selectedVersionId.value) return
  try {
    const res = await getAllVisibleAnnotations({
      versionId: selectedVersionId.value,
      fileId: selectedFileId.value || undefined
    })
    annotations.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const hasAnnotationOnPage = (p) => {
  return annotations.value.some(a => a.pageNumber === p)
}

const canEditAnnotation = (ann) => {
  if (ann.createdBy === userStore.user.id) return true
  if (ann.annotationType === 'GLOBAL' && (userStore.isConductor || userStore.isAdmin)) return true
  return false
}

const getCreatorName = (id) => {
  const u = userList.value.find(x => x.id === id)
  return u ? u.realName : '未知'
}

const getSectionName = (id) => {
  const s = sectionList.value.find(x => x.id === id)
  return s ? s.name : '未知声部'
}

const toggleAnnotationMode = () => {
  annotationMode.value = !annotationMode.value
  if (annotationMode.value) globalAnnotationMode.value = false
  annotationForm.value.annotationType = 'PERSONAL'
}

const toggleGlobalAnnotationMode = () => {
  globalAnnotationMode.value = !globalAnnotationMode.value
  if (globalAnnotationMode.value) annotationMode.value = false
  annotationForm.value.annotationType = 'GLOBAL'
}

const openAnnotationDialog = (ann = null, x = 0.5, y = 0.5) => {
  editingAnnotation.value = ann
  if (ann) {
    annotationForm.value = {
      id: ann.id,
      versionId: ann.versionId,
      fileId: ann.fileId,
      pageNumber: ann.pageNumber,
      xPosition: ann.xPosition,
      yPosition: ann.yPosition,
      annotationType: ann.annotationType,
      content: ann.content,
      color: ann.color
    }
  } else {
    annotationForm.value = {
      id: null,
      versionId: selectedVersionId.value,
      fileId: selectedFileId.value || null,
      pageNumber: currentPage.value,
      xPosition: x,
      yPosition: y,
      annotationType: globalAnnotationMode.value ? 'GLOBAL' : 'PERSONAL',
      content: '',
      color: globalAnnotationMode.value ? '#FF6B6B' : '#FFE066'
    }
  }
  annotationDialogVisible.value = true
}

const openAnnotationDetail = (ann) => {
  currentAnnotationId.value = ann.id
}

const editAnnotation = (ann) => {
  openAnnotationDialog(ann)
}

const jumpToAnnotation = async (ann) => {
  currentAnnotationId.value = ann.id
  if (ann.pageNumber !== currentPage.value) {
    await goToPage(ann.pageNumber)
  }
}

const removeAnnotation = async (ann) => {
  try {
    await ElMessageBox.confirm('确认删除此批注？', '提示', { type: 'warning' })
    await deleteAnnotation(ann.id)
    ElMessage.success('已删除')
    loadAnnotations()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const submitAnnotation = async () => {
  if (!annotationForm.value.content.trim()) {
    ElMessage.warning('请输入批注内容')
    return
  }
  try {
    if (editingAnnotation.value) {
      await updateAnnotation(annotationForm.value.id, annotationForm.value)
      ElMessage.success('修改成功')
    } else {
      await createAnnotation(annotationForm.value)
      ElMessage.success('保存成功')
    }
    annotationDialogVisible.value = false
    annotationMode.value = false
    globalAnnotationMode.value = false
    loadAnnotations()
  } catch (e) {
    console.error(e)
  }
}

onMounted(loadScores)
</script>

<style lang="scss" scoped>
.score-viewer-page {
  height: calc(100vh - 64px);
  overflow: hidden;

  .viewer-layout {
    display: flex;
    height: 100%;
    background: #424242;
  }

  .sidebar-left, .sidebar-right {
    width: 280px;
    background: #fff;
    display: flex;
    transition: width 0.3s;
    position: relative;
    border-right: 1px solid #e0e0e0;

    &.sidebar-right {
      border-right: none;
      border-left: 1px solid #e0e0e0;
    }

    &.collapsed {
      width: 40px;
      .sidebar-content { display: none; }
    }

    .sidebar-toggle {
      position: absolute;
      top: 8px;
      right: 0;
      width: 24px;
      height: 32px;
      background: #f5f5f5;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      border-radius: 4px 0 0 4px;
      z-index: 10;
      color: #666;
      &:hover { background: #e0e0e0; color: #1a237e; }
    }

    &.sidebar-right .sidebar-toggle {
      right: auto;
      left: 0;
      border-radius: 0 4px 4px 0;
    }

    .sidebar-content {
      flex: 1;
      padding: 16px;
      overflow-y: auto;
    }

    .sidebar-section {
      margin-bottom: 20px;
      .section-title {
        font-weight: 600;
        font-size: 13px;
        color: #263238;
        margin-bottom: 8px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        &::before {
          content: '';
          width: 3px;
          height: 14px;
          background: #1a237e;
          margin-right: 6px;
          display: inline-block;
          vertical-align: middle;
          border-radius: 2px;
        }
      }
    }

    .page-thumbnails {
      margin-top: 12px;
      display: grid;
      grid-template-columns: repeat(5, 1fr);
      gap: 6px;
      max-height: 200px;
      overflow-y: auto;

      .thumb-item {
        aspect-ratio: 3 / 4;
        background: #f5f5f5;
        border: 2px solid transparent;
        border-radius: 4px;
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        font-size: 12px;
        color: #666;
        position: relative;
        transition: all 0.2s;

        &:hover { background: #e8eaf6; }

        &.active {
          border-color: #1a237e;
          background: #e8eaf6;
          color: #1a237e;
          font-weight: 600;
        }

        &.has-annotation::after {
          content: '';
          position: absolute;
          top: 3px;
          right: 3px;
          width: 8px;
          height: 8px;
          background: #ff9800;
          border-radius: 50%;
        }

        .page-no { font-family: monospace; }
      }
    }

    .empty-annotations { padding: 20px 0; }

    .annotations-list {
      display: flex;
      flex-direction: column;
      gap: 10px;

      .annotation-item {
        padding: 10px;
        background: #fafafa;
        border-radius: 6px;
        border: 1px solid #eee;
        cursor: pointer;
        transition: all 0.2s;

        &:hover, &.active {
          border-color: #1a237e;
          background: #e8eaf6;
        }

        .item-header {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 6px;
          .type-text { font-size: 11px; color: #888; }
        }

        .item-content {
          padding: 8px 10px;
          background: #fff;
          border-left: 3px solid #ffa726;
          border-radius: 4px;
          font-size: 13px;
          line-height: 1.5;
          color: #333;
          margin-bottom: 6px;
          word-break: break-all;
        }

        .item-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          font-size: 11px;
          color: #888;

          .actions { display: flex; gap: 4px; }
        }
      }
    }
  }

  .viewer-main {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-width: 0;
    background: #424242;
  }

  .viewer-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 16px;
    background: #212121;
    color: #fff;
    border-bottom: 1px solid #333;
    gap: 12px;
    flex-wrap: wrap;

    .toolbar-left, .toolbar-center, .toolbar-right {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .page-indicator {
      font-family: monospace;
      font-size: 14px;
      color: #bbb;
      .current { color: #ffd04b; font-weight: 600; font-size: 16px; }
      .sep { margin: 0 4px; }
    }

    :deep(.el-button) {
      --el-button-bg-color: #424242;
      --el-button-border-color: #424242;
      --el-button-text-color: #fff;
      --el-button-hover-bg-color: #525252;
      --el-button-hover-border-color: #525252;
      --el-button-hover-text-color: #fff;

      &.active {
        --el-button-bg-color: #1a237e;
        --el-button-border-color: #1a237e;
      }
    }

    :deep(.el-input__wrapper) {
      background: #424242;
      box-shadow: none;
    }
  }

  .viewer-canvas-wrapper {
    flex: 1;
    overflow: auto;
    padding: 24px;
    display: flex;
    justify-content: center;
    align-items: flex-start;
    touch-action: pan-y;

    .pdf-loading { width: 100%; min-height: 100%; }

    .no-file-tip {
      padding: 80px;
      color: #888;
      background: #fff;
      border-radius: 8px;
    }

    .pdf-container {
      position: relative;
      background: #fff;
      box-shadow: 0 8px 32px rgba(0,0,0,0.3);
      transform-origin: top center;
      transition: transform 0.2s;
      border-radius: 2px;
      overflow: hidden;

      .pdf-canvas {
        display: block;
      }

      .annotation-layer {
        position: absolute;
        inset: 0;
        pointer-events: none;

        .annotation-marker {
          position: absolute;
          transform: translate(-50%, -50%);
          width: 28px;
          height: 28px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
          cursor: pointer;
          pointer-events: auto;
          box-shadow: 0 2px 8px rgba(0,0,0,0.3);
          border: 2px solid #fff;
          z-index: 5;
          transition: transform 0.2s;

          &:hover { transform: translate(-50%, -50%) scale(1.2); z-index: 10; }
          &:hover .annotation-popup { display: block; }

          &.GLOBAL { animation: pulse-red 2s infinite; }
          &.PERSONAL { animation: pulse-yellow 2s infinite; }

          .annotation-popup {
            display: none;
            position: absolute;
            left: 50%;
            bottom: calc(100% + 12px);
            transform: translateX(-50%);
            width: 260px;
            background: #fff;
            border-radius: 8px;
            padding: 12px;
            color: #333;
            font-size: 13px;
            box-shadow: 0 8px 24px rgba(0,0,0,0.2);
            z-index: 100;
            pointer-events: auto;

            &::after {
              content: '';
              position: absolute;
              top: 100%;
              left: 50%;
              transform: translateX(-50%);
              border: 8px solid transparent;
              border-top-color: #fff;
            }

            .popup-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              margin-bottom: 8px;
              padding-bottom: 6px;
              border-bottom: 1px dashed #eee;
              .creator { font-size: 11px; color: #888; }
            }

            .popup-content {
              line-height: 1.5;
              word-break: break-all;
              margin-bottom: 8px;
            }

            .popup-actions {
              display: flex;
              gap: 8px;
              justify-content: flex-end;
              border-top: 1px dashed #eee;
              padding-top: 6px;
            }
          }
        }
      }
    }
  }

  .mode-tip {
    padding: 8px 16px;
    background: #212121;
  }
}

@keyframes pulse-red {
  0%, 100% { box-shadow: 0 0 0 0 rgba(239, 83, 80, 0.7); }
  50% { box-shadow: 0 0 0 8px rgba(239, 83, 80, 0); }
}

@keyframes pulse-yellow {
  0%, 100% { box-shadow: 0 0 0 0 rgba(255, 235, 59, 0.7); }
  50% { box-shadow: 0 0 0 8px rgba(255, 235, 59, 0); }
}

@media (max-width: 768px) {
  .viewer-toolbar {
    padding: 8px;
    .toolbar-center { display: none; }
  }
  .sidebar-left, .sidebar-right { width: 240px; }
}
</style>
