<template>
  <div class="score-detail-page" v-loading="loading">
    <el-card class="score-info-card">
      <div class="score-header">
        <div class="back-btn" @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </div>
        <div class="score-main-info">
          <h1 class="score-title">
            <el-icon :size="28" color="#1a237e"><Document /></el-icon>
            {{ scoreInfo?.title }}
          </h1>
          <div class="score-tags">
            <el-tag v-if="scoreInfo?.opusNumber" type="info" effect="plain">
              <el-icon><Collection /></el-icon>
              {{ scoreInfo?.opusNumber }}
            </el-tag>
            <el-tag v-if="scoreInfo?.movement" type="success" effect="plain">
              {{ scoreInfo?.movement }}
            </el-tag>
          </div>
        </div>
        <div class="score-meta-info">
          <div class="meta-item">
            <span class="label">作曲家</span>
            <span class="value">{{ scoreInfo?.composer }}</span>
          </div>
          <div class="meta-item" v-if="scoreInfo?.arranger">
            <span class="label">编曲者</span>
            <span class="value">{{ scoreInfo?.arranger }}</span>
          </div>
          <el-button type="primary" @click="goToViewer">
            <el-icon><Reading /></el-icon>
            阅览乐谱
          </el-button>
        </div>
      </div>
      <el-collapse v-model="activeCollapse" style="margin-top: 12px;">
        <el-collapse-item title="乐谱说明" name="desc">
          <p style="margin: 0; line-height: 1.8; color: #555;">
            {{ scoreInfo?.description || '暂无描述信息' }}
          </p>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :xs="24" :md="8">
        <el-card class="version-tree-card">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon color="#1a237e"><Share /></el-icon>
                版本历史树
              </span>
              <el-button type="primary" size="small" @click="openNewVersionDialog">
                <el-icon><Plus /></el-icon>
                新建版本
              </el-button>
            </div>
          </template>
          <div class="version-tree">
            <div v-if="versionTree.length === 0" class="empty-tip">
              <el-empty description="暂无版本" :image-size="60" />
            </div>
            <div v-else>
              <div v-for="version in flatVersions" :key="version.id"
                   class="version-node"
                   :class="{ 'is-selected': selectedVersionId === version.id, 'is-draft': version.isDraft === 1 }">
                <div class="node-line" v-if="version._level > 0">
                  <span class="branch-line"></span>
                </div>
                <div class="node-content" @click="selectVersion(version)">
                  <div class="node-header">
                    <el-tag size="small" :type="version.isDraft === 1 ? 'warning' : 'success'">
                      {{ version.isDraft === 1 ? '草稿' : '已发布' }}
                    </el-tag>
                    <span class="version-number">{{ version.versionNumber }}</span>
                  </div>
                  <div class="node-notes">{{ version.revisionNotes }}</div>
                  <div class="node-footer">
                    <span>{{ version.creatorName }}</span>
                    <span class="dot">·</span>
                    <span>{{ formatDate(version.createdAt) }}</span>
                    <span class="dot">·</span>
                    <span>{{ version.totalPages }}页</span>
                  </div>
                </div>
                <div class="node-actions" v-if="version.isDraft === 1 && selectedVersionId === version.id">
                  <el-button type="success" size="small" link @click.stop="publishVersion(version.id)">
                    <el-icon><Check /></el-icon>
                    发布
                  </el-button>
                  <el-button type="danger" size="small" link @click.stop="removeVersion(version.id)">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="16">
        <el-card class="files-card" v-if="selectedVersion">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon color="#1a237e"><Folder /></el-icon>
                版本文件 - {{ selectedVersion.versionNumber }}
              </span>
              <div class="header-actions">
                <el-dropdown @command="openUploadDialog">
                  <el-button type="primary" size="small">
                    <el-icon><Upload /></el-icon>
                    上传文件
                    <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="FULL_SCORE">上传总谱 (PDF)</el-dropdown-item>
                      <el-dropdown-item command="SECTION_PART">上传声部分谱 (PDF)</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
                <el-button size="small" :disabled="compareVersions.length !== 2" @click="doCompare">
                  <el-icon><Aim /></el-icon>
                  对比版本 ({{ compareVersions.length }}/2)
                </el-button>
              </div>
            </div>
          </template>

          <el-tabs v-model="activeFileTab">
            <el-tab-pane label="总谱" name="FULL_SCORE">
              <el-table :data="fullScoreFiles" style="width: 100%">
                <el-table-column prop="fileName" label="文件名" />
                <el-table-column prop="pageCount" label="页数" width="80" align="center" />
                <el-table-column label="大小" width="100" align="center">
                  <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
                </el-table-column>
                <el-table-column prop="createdAt" label="上传时间" width="160">
                  <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
                </el-table-column>
                <el-table-column label="操作" width="160" fixed="right" align="center">
                  <template #default="{ row }">
                    <el-button type="primary" size="small" link @click="previewFile(row)">
                      预览
                    </el-button>
                    <el-button type="danger" size="small" link @click="removeFile(row)">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-empty v-if="fullScoreFiles.length === 0" description="暂无总谱文件" :image-size="60" />
            </el-tab-pane>
            <el-tab-pane label="声部分谱" name="SECTION_PART">
              <el-table :data="sectionPartFiles" style="width: 100%">
                <el-table-column label="声部" width="140">
                  <template #default="{ row }">
                    <el-tag size="small">{{ getSectionName(row.sectionId) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="fileName" label="文件名" />
                <el-table-column prop="pageCount" label="页数" width="80" align="center" />
                <el-table-column label="大小" width="100" align="center">
                  <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
                </el-table-column>
                <el-table-column label="操作" width="160" fixed="right" align="center">
                  <template #default="{ row }">
                    <el-button type="primary" size="small" link @click="previewFile(row)">
                      预览
                    </el-button>
                    <el-button type="danger" size="small" link @click="removeFile(row)">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-empty v-if="sectionPartFiles.length === 0" description="暂无分谱文件" :image-size="60" />
            </el-tab-pane>
          </el-tabs>
        </el-card>

        <el-card class="compare-card" v-if="compareResult" style="margin-top: 16px;">
          <template #header>
            <div class="card-header">
              <span>
                <el-icon color="#e53935"><DataLine /></el-icon>
                版本对比结果
              </span>
              <el-button size="small" text @click="compareResult = null">关闭</el-button>
            </div>
          </template>
          <div class="compare-info">
            <div class="compare-version">
              <el-tag type="info">{{ compareResult.version1Number }}</el-tag>
              <span>共 {{ compareResult.version1TotalPages }} 页</span>
            </div>
            <el-icon :size="24"><Sort /></el-icon>
            <div class="compare-version">
              <el-tag type="info">{{ compareResult.version2Number }}</el-tag>
              <span>共 {{ compareResult.version2TotalPages }} 页</span>
            </div>
          </div>
          <div class="diff-pages">
            <div class="diff-label">
              差异页码 <el-tag size="small" type="danger">{{ compareResult.differentPages.length }}处</el-tag>
            </div>
            <div class="diff-pages-list">
              <el-tag v-for="p in compareResult.differentPages" :key="p" type="danger" effect="light" size="small"
                      style="margin: 4px;">
                第 {{ p }} 页
              </el-tag>
              <span v-if="compareResult.differentPages.length === 0" style="color: #888;">两版本无差异</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="newVersionDialogVisible" title="创建新版本" width="500px">
      <el-form ref="versionFormRef" :model="versionForm" label-width="100px">
        <el-form-item label="基于版本">
          <el-select v-model="versionForm.parentVersionId" placeholder="选择父版本（可选）" clearable>
            <el-option v-for="v in flatVersions" :key="v.id" :label="v.versionNumber + ' - ' + v.revisionNotes" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="版本号">
          <div style="display: flex; gap: 8px; width: 100%;">
            <el-input v-model="versionForm.versionNumber" placeholder="自动生成" style="flex: 1;" />
            <el-button @click="generateVersionNum">推荐</el-button>
          </div>
        </el-form-item>
        <el-form-item label="修订说明">
          <el-input v-model="versionForm.revisionNotes" type="textarea" :rows="3" placeholder="描述本次修改内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="newVersionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitNewVersion">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="uploadDialogVisible" :title="uploadForm.fileType === 'FULL_SCORE' ? '上传总谱' : '上传声部分谱'" width="500px">
      <el-upload
        drag
        :auto-upload="false"
        :show-file-list="false"
        accept=".pdf"
        :on-change="handleFileChange"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">将PDF文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip">仅支持PDF格式，单个文件不超过100MB</div>
        </template>
      </el-upload>
      <el-form v-if="uploadForm.fileType === 'SECTION_PART'" style="margin-top: 16px;" label-width="100px">
        <el-form-item label="所属声部" required>
          <el-select v-model="uploadForm.sectionId" placeholder="选择声部" style="width: 100%;">
            <el-option v-for="s in sectionList" :key="s.id" :label="s.name + ' - ' + s.category" :value="s.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <div v-if="uploadForm.file" style="margin-top: 12px; padding: 10px; background: #f5f7fa; border-radius: 4px;">
        <el-progress v-if="uploadProgress > 0 && uploadProgress < 100" :percentage="uploadProgress" style="margin-bottom: 8px;" />
        <div class="file-info">
          <el-icon color="#1976d2"><Document /></el-icon>
          <span>{{ uploadForm.file.name }}</span>
          <span class="file-size">({{ formatSize(uploadForm.file.size) }})</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" :disabled="!uploadForm.file" @click="submitUpload">上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  getScore,
  getVersionTree,
  createVersion,
  publishVersion as apiPublishVersion,
  deleteVersion as apiDeleteVersion,
  getNextVersionNumber,
  compareVersions as apiCompareVersions,
  getFilesByVersion,
  uploadScoreFile,
  deleteFile as apiDeleteFile
} from '@/api/score'
import { listSections } from '@/api/section'

const route = useRoute()
const router = useRouter()
const scoreId = computed(() => route.params.id)

const loading = ref(false)
const scoreInfo = ref(null)
const versionTree = ref([])
const sectionList = ref([])
const activeCollapse = ref(['desc'])

const selectedVersionId = ref(null)
const selectedVersion = computed(() => flatVersions.value.find(v => v.id === selectedVersionId.value))
const fileList = ref([])
const activeFileTab = ref('FULL_SCORE')
const compareVersions = ref([])
const compareResult = ref(null)

const newVersionDialogVisible = ref(false)
const versionFormRef = ref(null)
const submitting = ref(false)
const versionForm = ref({
  scoreId: scoreId.value,
  parentVersionId: null,
  versionNumber: '',
  revisionNotes: ''
})

const uploadDialogVisible = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadForm = ref({
  fileType: 'FULL_SCORE',
  sectionId: null,
  file: null
})

const flatVersions = computed(() => {
  const result = []
  const flatten = (nodes, level = 0) => {
    nodes.forEach(node => {
      result.push({ ...node, _level: level })
      if (node.children && node.children.length) {
        flatten(node.children, level + 1)
      }
    })
  }
  flatten(versionTree.value)
  return result
})

const fullScoreFiles = computed(() => fileList.value.filter(f => f.fileType === 'FULL_SCORE'))
const sectionPartFiles = computed(() => fileList.value.filter(f => f.fileType === 'SECTION_PART'))

const loadData = async () => {
  loading.value = true
  try {
    const [scoreRes, treeRes, sectionsRes] = await Promise.all([
      getScore(scoreId.value),
      getVersionTree(scoreId.value),
      listSections()
    ])
    scoreInfo.value = scoreRes.data
    versionTree.value = treeRes.data || []
    sectionList.value = sectionsRes.data || []

    if (flatVersions.value.length > 0 && !selectedVersionId.value) {
      selectVersion(flatVersions.value[flatVersions.value.length - 1])
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadFiles = async () => {
  if (!selectedVersionId.value) return
  try {
    const res = await getFilesByVersion(selectedVersionId.value)
    fileList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const selectVersion = (version) => {
  selectedVersionId.value = version.id
  const idx = compareVersions.value.indexOf(version.id)
  if (idx > -1) {
    compareVersions.value.splice(idx, 1)
  } else if (compareVersions.value.length < 2) {
    compareVersions.value.push(version.id)
  } else {
    compareVersions.value.shift()
    compareVersions.value.push(version.id)
  }
  compareResult.value = null
  loadFiles()
}

const publishVersion = async (id) => {
  try {
    await ElMessageBox.confirm('确认发布该版本？发布后无法再编辑', '提示', { type: 'warning' })
    await apiPublishVersion(id)
    ElMessage.success('版本已发布')
    loadData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const removeVersion = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除该版本？', '提示', { type: 'warning' })
    await apiDeleteVersion(id)
    ElMessage.success('已删除')
    selectedVersionId.value = null
    compareVersions.value = []
    loadData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const doCompare = async () => {
  if (compareVersions.value.length !== 2) return
  try {
    const res = await apiCompareVersions({
      version1Id: compareVersions.value[0],
      version2Id: compareVersions.value[1]
    })
    compareResult.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const openNewVersionDialog = () => {
  versionForm.value = {
    scoreId: scoreId.value,
    parentVersionId: selectedVersionId.value || null,
    versionNumber: '',
    revisionNotes: ''
  }
  newVersionDialogVisible.value = true
}

const generateVersionNum = async () => {
  try {
    const res = await getNextVersionNumber({
      scoreId: scoreId.value,
      parentVersionId: versionForm.value.parentVersionId
    })
    versionForm.value.versionNumber = res.data
  } catch (e) {
    console.error(e)
  }
}

const submitNewVersion = async () => {
  submitting.value = true
  try {
    await createVersion(versionForm.value)
    ElMessage.success('版本创建成功')
    newVersionDialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

const openUploadDialog = (fileType) => {
  uploadForm.value = {
    fileType,
    sectionId: null,
    file: null
  }
  uploadProgress.value = 0
  uploadDialogVisible.value = true
}

const handleFileChange = (file) => {
  uploadForm.value.file = file.raw
}

const submitUpload = async () => {
  if (!selectedVersionId.value) return
  if (uploadForm.value.fileType === 'SECTION_PART' && !uploadForm.value.sectionId) {
    ElMessage.warning('请选择声部')
    return
  }
  uploading.value = true
  uploadProgress.value = 0
  try {
    await uploadScoreFile({
      versionId: selectedVersionId.value,
      fileType: uploadForm.value.fileType,
      sectionId: uploadForm.value.sectionId,
      file: uploadForm.value.file
    }, (evt) => {
      uploadProgress.value = Math.round((evt.loaded / evt.total) * 100)
    })
    ElMessage.success('上传成功')
    uploadDialogVisible.value = false
    loadFiles()
    loadData()
  } catch (e) {
    console.error(e)
  } finally {
    uploading.value = false
  }
}

const previewFile = (row) => {
  router.push({
    path: '/viewer',
    query: { versionId: selectedVersionId.value, fileId: row.id, scoreId: scoreId.value }
  })
}

const goToViewer = () => {
  if (!selectedVersionId.value) {
    ElMessage.warning('请先选择一个版本')
    return
  }
  router.push({
    path: '/viewer',
    query: { versionId: selectedVersionId.value, scoreId: scoreId.value }
  })
}

const removeFile = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该文件？', '提示', { type: 'warning' })
    await apiDeleteFile(row.id)
    ElMessage.success('已删除')
    loadFiles()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const getSectionName = (id) => {
  const s = sectionList.value.find(x => x.id === id)
  return s ? s.name : '未知声部'
}

const formatDate = (d) => dayjs(d).format('YYYY-MM-DD HH:mm')
const formatSize = (bytes) => {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let size = bytes
  let i = 0
  while (size >= 1024 && i < 3) {
    size /= 1024
    i++
  }
  return size.toFixed(2) + ' ' + units[i]
}

onMounted(loadData)
</script>

<style lang="scss" scoped>
.score-detail-page {
  .score-info-card {
    border-radius: 8px;

    .score-header {
      display: flex;
      gap: 16px;
      align-items: flex-start;

      .back-btn {
        cursor: pointer;
        color: #666;
        display: flex;
        align-items: center;
        gap: 4px;
        padding: 6px 10px;
        border-radius: 6px;
        &:hover { background: #f5f5f5; color: #1a237e; }
      }

      .score-main-info {
        flex: 1;
        .score-title {
          margin: 0;
          font-size: 24px;
          display: flex;
          align-items: center;
          gap: 10px;
          color: #263238;
        }
        .score-tags { margin-top: 8px; display: flex; gap: 8px; }
      }

      .score-meta-info {
        display: flex;
        flex-direction: column;
        gap: 6px;
        align-items: flex-end;

        .meta-item {
          display: flex;
          gap: 8px;
          font-size: 13px;
          .label { color: #888; }
          .value { color: #333; font-weight: 500; }
        }
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;

    .header-actions { display: flex; gap: 8px; }
  }

  .version-tree-card {
    border-radius: 8px;
    height: calc(100vh - 320px);
    min-height: 400px;
    overflow: auto;

    .version-node {
      padding: 8px 0;

      .node-line {
        position: relative;
        padding-left: 20px;
        .branch-line {
          position: absolute;
          left: 8px;
          top: -8px;
          bottom: 50%;
          width: 2px;
          border-left: 2px dashed #c5cae9;
        }
      }

      .node-content {
        padding: 10px 12px;
        background: #fafafa;
        border: 1px solid #e8eaf6;
        border-radius: 6px;
        cursor: pointer;
        margin-left: 20px;
        position: relative;

        &::before {
          content: '';
          position: absolute;
          left: -16px;
          top: 18px;
          width: 14px;
          height: 2px;
          background: #c5cae9;
        }

        &:hover {
          border-color: #7986cb;
          background: #e8eaf6;
        }
      }

      &.is-selected .node-content {
        border-color: #3949ab;
        background: linear-gradient(135deg, #e8eaf6, #c5cae9);
        box-shadow: 0 2px 8px rgba(57, 73, 171, 0.15);
      }

      &.is-draft .node-content { border-left: 3px solid #ffa726; }

      .node-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 4px;

        .version-number { font-weight: 600; color: #283593; font-size: 14px; }
      }

      .node-notes {
        font-size: 13px;
        color: #555;
        margin-bottom: 4px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .node-footer {
        display: flex;
        align-items: center;
        font-size: 11px;
        color: #888;
        gap: 4px;
        .dot { color: #ccc; }
      }

      .node-actions {
        margin-left: 20px;
        margin-top: 4px;
        padding: 0 8px;
        display: flex;
        gap: 10px;
      }
    }
  }

  .files-card, .compare-card {
    border-radius: 8px;
  }

  .compare-card {
    .compare-info {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 16px;
      background: #f5f7fa;
      border-radius: 8px;

      .compare-version {
        display: flex;
        align-items: center;
        gap: 10px;
        flex: 1;
      }
    }

    .diff-pages {
      margin-top: 16px;
      .diff-label {
        margin-bottom: 8px;
        display: flex;
        align-items: center;
        gap: 8px;
        font-weight: 500;
      }
      .diff-pages-list {
        padding: 12px;
        background: #ffebee;
        border-radius: 6px;
        min-height: 50px;
      }
    }
  }
}
</style>
