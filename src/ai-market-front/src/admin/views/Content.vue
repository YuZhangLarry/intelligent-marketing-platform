<template>
  <div class="admin-page">
    <!-- Error Banner -->
    <div v-if="errorMsg" class="error-banner">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <span>{{ errorMsg }}</span>
      <button class="error-close" @click="errorMsg = ''">×</button>
    </div>

    <div class="page-header">
      <div class="page-search">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/>
        </svg>
        <input v-model="searchKeyword" type="text" placeholder="搜索内容..." @keyup.enter="handleSearch">
        <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">×</button>
      </div>
      <div class="filter-tabs">
        <button v-for="tab in typeTabs" :key="tab.value" class="filter-tab" :class="{ active: selectedType === tab.value }" @click="switchType(tab.value)">
          {{ tab.label }}
        </button>
      </div>
      <button class="add-btn" @click="openCreateDialog">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        发布内容
      </button>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>

    <!-- Content List -->
    <template v-else>
      <div v-if="articles.length === 0" class="empty-state">暂无内容数据</div>

      <div v-else class="content-list">
        <div v-for="item in articles" :key="item.id" class="content-item">
          <div class="content-cover">
            <img v-if="item.coverImage" :src="item.coverImage" class="cover-img" alt="">
            <div v-else class="cover-placeholder">{{ item.title?.[0] || 'A' }}</div>
          </div>
          <div class="content-info">
            <div class="content-meta">
              <span class="content-tag" :class="getTypeBadge(item.type)">{{ getTypeLabel(item.type) }}</span>
              <span class="content-date">{{ formatDate(item.createdAt) }}</span>
            </div>
            <h4 class="content-title">{{ item.title }}</h4>
            <p class="content-excerpt">{{ item.excerpt || (item.content || '').slice(0, 100) }}</p>
            <div class="content-stats">
              <span class="stat">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                </svg>
                {{ item.views || 0 }}
              </span>
              <span class="stat">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 15a2 2 0 01-2 2H7l-4 4V5a2 2 0 012-2h14a2 2 0 012 2z"/>
                </svg>
                {{ item.comments || 0 }}
              </span>
              <span class="stat">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20.84 4.61a5.5 5.5 0 00-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 00-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 000-7.78z"/>
                </svg>
                {{ item.likes || 0 }}
              </span>
              <span class="status-badge" :class="item.status === 1 ? 'published' : 'draft'">
                {{ item.status === 1 ? '已发布' : '草稿' }}
              </span>
            </div>
          </div>
          <div class="content-actions">
            <button class="icon-btn edit" @click="openEditDialog(item)" title="编辑">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/>
                <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
              </svg>
            </button>
            <button class="icon-btn delete" @click="openDeleteDialog(item)" title="删除">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="3 6 5 6 21 6"/>
                <path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </template>

    <!-- Pagination -->
    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">上一页</button>
      <span class="page-info">第 {{ currentPage }} 页，共 {{ totalPages }} 页</span>
      <button class="page-btn" :disabled="currentPage >= totalPages" @click="changePage(currentPage + 1)">下一页</button>
    </div>

    <!-- Create/Edit Dialog -->
    <div v-if="showDialog" class="dialog-overlay" @click.self="closeDialog">
      <div class="dialog dialog-lg">
        <div class="dialog-header">
          <h3>{{ dialogMode === 'create' ? '发布内容' : '编辑内容' }}</h3>
          <button class="close-btn" @click="closeDialog">×</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="saveArticle">
            <div class="form-row">
              <div class="form-group">
                <label>标题 <span class="required">*</span></label>
                <input v-model="form.title" type="text" placeholder="请输入标题" required maxlength="200">
              </div>
              <div class="form-group">
                <label>类型</label>
                <select v-model="form.type">
                  <option :value="1">文章</option>
                  <option :value="2">教程</option>
                  <option :value="3">公告</option>
                </select>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>封面图片URL</label>
                <input v-model="form.coverImage" type="text" placeholder="https://...">
              </div>
              <div class="form-group">
                <label>状态</label>
                <select v-model="form.status">
                  <option :value="1">发布</option>
                  <option :value="0">草稿</option>
                </select>
              </div>
            </div>
            <div class="form-group">
              <label>摘要</label>
              <textarea v-model="form.excerpt" placeholder="文章摘要..." rows="2" maxlength="500"></textarea>
            </div>
            <div class="form-group">
              <label>正文内容 <span class="required">*</span></label>
              <textarea v-model="form.content" placeholder="请输入正文内容..." rows="8" required></textarea>
            </div>
            <div class="dialog-footer">
              <button type="button" class="btn-secondary" @click="closeDialog">取消</button>
              <button type="submit" class="btn-primary" :disabled="saving">
                {{ saving ? '保存中...' : '保存' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Delete Confirm Dialog -->
    <div v-if="showDeleteDialog" class="dialog-overlay" @click.self="showDeleteDialog = false">
      <div class="dialog dialog-sm">
        <div class="dialog-header">
          <h3>确认删除</h3>
          <button class="close-btn" @click="showDeleteDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <p>确定要删除文章 <strong>{{ currentArticle?.title }}</strong> 吗？</p>
          <p class="text-warning">此操作不可恢复！</p>
          <div class="dialog-footer">
            <button type="button" class="btn-secondary" @click="showDeleteDialog = false">取消</button>
            <button type="button" class="btn-danger" :disabled="deleting" @click="confirmDelete">
              {{ deleting ? '删除中...' : '确定删除' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { adminArticleApi, type ArticleData, type PageResult } from '@/shared/api'

const TYPE_MAP: Record<number, string> = { 1: '文章', 2: '教程', 3: '公告' }
const TYPE_BADGE: Record<number, string> = { 1: 'article', 2: 'tutorial', 3: 'announcement' }
const typeTabs = [
  { label: '全部', value: undefined },
  { label: '文章', value: 1 },
  { label: '教程', value: 2 },
  { label: '公告', value: 3 }
]

const articles = ref<ArticleData[]>([])
const loading = ref(false)
const saving = ref(false)
const deleting = ref(false)
const errorMsg = ref('')
const total = ref(0)
const currentPage = ref(1)
const pageSize = 8
const searchKeyword = ref('')
const selectedType = ref<number | undefined>(undefined)

const showDialog = ref(false)
const showDeleteDialog = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const currentArticle = ref<ArticleData | null>(null)

const form = reactive({
  id: 0,
  title: '',
  content: '',
  excerpt: '',
  type: 1,
  coverImage: '',
  status: 1
})

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize)))

const loadArticles = async () => {
  loading.value = true
  errorMsg.value = ''
  try {
    const res = await adminArticleApi.getPage({
      page: currentPage.value,
      size: pageSize,
      keyword: searchKeyword.value || undefined,
      type: selectedType.value
    })
    const data = res.data as PageResult<ArticleData>
    articles.value = data.records || []
    total.value = data.total || 0
  } catch {
    errorMsg.value = '加载内容列表失败'
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { currentPage.value = 1; loadArticles() }
const clearSearch = () => { searchKeyword.value = ''; currentPage.value = 1; loadArticles() }
const switchType = (type: number | undefined) => { selectedType.value = type; currentPage.value = 1; loadArticles() }
const changePage = (page: number) => { if (page < 1 || page > totalPages.value) return; currentPage.value = page; loadArticles() }

const getTypeLabel = (type?: number) => TYPE_MAP[type ?? 1] || '未知'
const getTypeBadge = (type?: number) => TYPE_BADGE[type ?? 1] || 'article'
const formatDate = (dateStr?: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
}

const resetForm = () => { form.id = 0; form.title = ''; form.content = ''; form.excerpt = ''; form.type = 1; form.coverImage = ''; form.status = 1 }
const openCreateDialog = () => { dialogMode.value = 'create'; resetForm(); showDialog.value = true }
const openEditDialog = (article: ArticleData) => {
  dialogMode.value = 'edit'
  form.id = article.id || 0
  form.title = article.title
  form.content = article.content || ''
  form.excerpt = article.excerpt || ''
  form.type = article.type ?? 1
  form.coverImage = article.coverImage || ''
  form.status = article.status ?? 1
  currentArticle.value = article
  showDialog.value = true
}
const closeDialog = () => { showDialog.value = false; resetForm() }

const saveArticle = async () => {
  saving.value = true
  try {
    if (dialogMode.value === 'create') {
      await adminArticleApi.create({ ...form })
    } else {
      await adminArticleApi.update({ ...form })
    }
    closeDialog()
    await loadArticles()
  } catch {
    errorMsg.value = '保存内容失败'
  } finally {
    saving.value = false
  }
}

const openDeleteDialog = (article: ArticleData) => { currentArticle.value = article; showDeleteDialog.value = true }
const confirmDelete = async () => {
  if (!currentArticle.value?.id) return
  deleting.value = true
  try {
    await adminArticleApi.delete(currentArticle.value.id)
    showDeleteDialog.value = false
    currentArticle.value = null
    await loadArticles()
  } catch {
    errorMsg.value = '删除内容失败'
  } finally {
    deleting.value = false
  }
}

onMounted(() => { loadArticles() })
</script>

<style scoped>
.admin-page { display: flex; flex-direction: column; gap: 20px; }

.error-banner {
  display: flex; align-items: center; gap: 10px; padding: 12px 16px;
  background: rgba(239, 68, 68, 0.15); border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: 10px; color: #EF4444; font-size: 14px;
}
.error-banner span { flex: 1; }
.error-close { background: none; border: none; color: #EF4444; font-size: 18px; cursor: pointer; }

.page-header { display: flex; justify-content: space-between; align-items: center; gap: 20px; flex-wrap: wrap; }

.page-search {
  display: flex; align-items: center; gap: 10px; width: 280px;
  padding: 10px 16px; background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 10px; color: rgba(255, 255, 255, 0.5);
}
.page-search input { flex: 1; background: none; border: none; outline: none; color: #fff; font-size: 14px; }
.clear-btn { background: none; border: none; color: rgba(255, 255, 255, 0.5); font-size: 18px; cursor: pointer; }

.filter-tabs { display: flex; gap: 8px; }
.filter-tab {
  padding: 8px 16px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px; color: rgba(255, 255, 255, 0.6); font-size: 13px; cursor: pointer; transition: all 0.2s;
}
.filter-tab:hover { background: rgba(255, 255, 255, 0.1); color: rgba(255, 255, 255, 0.8); }
.filter-tab.active { background: linear-gradient(135deg, #F59E0B, #EF4444); border-color: transparent; color: #fff; }

.add-btn {
  display: flex; align-items: center; gap: 8px; padding: 10px 20px;
  background: linear-gradient(135deg, #F59E0B, #EF4444); border: none; border-radius: 10px;
  color: #fff; font-size: 14px; font-weight: 500; cursor: pointer; transition: all 0.2s;
}
.add-btn:hover { transform: translateY(-1px); box-shadow: 0 4px 20px rgba(245, 158, 11, 0.3); }

.loading-state, .empty-state {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 80px 20px; color: rgba(255, 255, 255, 0.4); gap: 12px;
}
.spinner { width: 24px; height: 24px; border: 2px solid rgba(255, 255, 255, 0.1); border-top-color: #F59E0B; border-radius: 50%; animation: spin 0.8s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

.content-list { display: flex; flex-direction: column; gap: 16px; }

.content-item {
  display: flex; gap: 20px; padding: 20px; background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05); border-radius: 16px; transition: all 0.2s;
}
.content-item:hover { border-color: rgba(255, 255, 255, 0.1); }

.content-cover {
  width: 140px; height: 100px; flex-shrink: 0;
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(239, 68, 68, 0.1));
  border-radius: 12px; display: flex; align-items: center; justify-content: center; overflow: hidden;
}
.cover-img { width: 100%; height: 100%; object-fit: cover; }
.cover-placeholder {
  width: 40px; height: 40px; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #F59E0B, #EF4444); border-radius: 10px; font-size: 18px; font-weight: 700; color: #fff;
}

.content-info { flex: 1; display: flex; flex-direction: column; }
.content-meta { display: flex; gap: 12px; margin-bottom: 8px; }
.content-tag { padding: 4px 10px; border-radius: 20px; font-size: 11px; font-weight: 500; }
.content-tag.article { background: rgba(59, 130, 246, 0.15); color: #3B82F6; }
.content-tag.tutorial { background: rgba(16, 185, 129, 0.15); color: #10B981; }
.content-tag.announcement { background: rgba(245, 158, 11, 0.15); color: #F59E0B; }
.content-date { font-size: 12px; color: rgba(255, 255, 255, 0.4); }
.content-title { font-size: 15px; font-weight: 600; color: #fff; margin-bottom: 6px; }
.content-excerpt { font-size: 13px; color: rgba(255, 255, 255, 0.5); margin-bottom: 12px; }
.content-stats { display: flex; gap: 16px; align-items: center; }
.content-stats .stat { display: flex; align-items: center; gap: 4px; font-size: 12px; color: rgba(255, 255, 255, 0.5); }

.status-badge { font-size: 11px; padding: 2px 8px; border-radius: 10px; }
.status-badge.published { background: rgba(16, 185, 129, 0.15); color: #10B981; }
.status-badge.draft { background: rgba(255, 255, 255, 0.05); color: rgba(255, 255, 255, 0.4); }

.content-actions { display: flex; flex-direction: column; gap: 8px; }
.icon-btn {
  width: 32px; height: 32px; display: flex; align-items: center; justify-content: center;
  background: rgba(255, 255, 255, 0.05); border: none; border-radius: 8px;
  color: rgba(255, 255, 255, 0.5); cursor: pointer; transition: all 0.2s;
}
.icon-btn:hover { background: rgba(255, 255, 255, 0.1); color: rgba(255, 255, 255, 0.8); }
.icon-btn.delete:hover { background: rgba(239, 68, 68, 0.15); color: #EF4444; }

.pagination {
  display: flex; justify-content: center; align-items: center; gap: 20px; padding: 16px;
  background: rgba(26, 26, 46, 0.6); border: 1px solid rgba(255, 255, 255, 0.05); border-radius: 16px;
}
.page-btn {
  padding: 8px 16px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px; color: rgba(255, 255, 255, 0.7); font-size: 13px; cursor: pointer; transition: all 0.2s;
}
.page-btn:hover:not(:disabled) { background: rgba(255, 255, 255, 0.1); color: #fff; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; }
.page-info { font-size: 13px; color: rgba(255, 255, 255, 0.5); }

/* Dialog */
.dialog-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.7); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.dialog { width: 500px; max-width: 90vw; max-height: 90vh; background: rgba(30, 30, 50, 0.95); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 16px; overflow: hidden; }
.dialog-lg { width: 650px; }
.dialog-sm { width: 400px; }
.dialog-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px; border-bottom: 1px solid rgba(255, 255, 255, 0.05); }
.dialog-header h3 { font-size: 18px; font-weight: 600; color: #fff; margin: 0; }
.close-btn { background: none; border: none; font-size: 24px; color: rgba(255, 255, 255, 0.5); cursor: pointer; }
.close-btn:hover { color: #fff; }
.dialog-body { padding: 24px; max-height: calc(90vh - 140px); overflow-y: auto; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; margin-bottom: 8px; font-size: 14px; color: rgba(255, 255, 255, 0.7); }
.required { color: #EF4444; }
.form-group input[type="text"],
.form-group select,
.form-group textarea {
  width: 100%; padding: 10px 12px; background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 8px; color: #fff; font-size: 14px; box-sizing: border-box;
}
.form-group input:focus, .form-group select:focus, .form-group textarea:focus { outline: none; border-color: rgba(245, 158, 11, 0.5); }
.form-group textarea { resize: vertical; }
.form-group select option { background: #1a1a2e; color: #fff; }
.dialog-footer { display: flex; justify-content: flex-end; gap: 12px; margin-top: 24px; }
.btn-secondary, .btn-primary, .btn-danger { padding: 10px 20px; border: none; border-radius: 8px; font-size: 14px; font-weight: 500; cursor: pointer; transition: all 0.2s; }
.btn-secondary { background: rgba(255, 255, 255, 0.1); color: rgba(255, 255, 255, 0.7); }
.btn-secondary:hover { background: rgba(255, 255, 255, 0.15); }
.btn-primary { background: linear-gradient(135deg, #F59E0B, #EF4444); color: #fff; }
.btn-primary:hover:not(:disabled) { transform: translateY(-1px); }
.btn-primary:disabled, .btn-danger:disabled { opacity: 0.6; cursor: not-allowed; }
.btn-danger { background: #EF4444; color: #fff; }
.btn-danger:hover:not(:disabled) { background: #DC2626; }
.text-warning { color: #F59E0B; }

@media (max-width: 768px) {
  .content-item { flex-direction: column; }
  .content-cover { width: 100%; height: 160px; }
  .form-row { grid-template-columns: 1fr; }
}
</style>
