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
        <input v-model="searchKeyword" type="text" placeholder="搜索商品..." @keyup.enter="handleSearch">
        <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">×</button>
      </div>
      <button class="add-btn" @click="openCreateDialog">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        添加商品
      </button>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>

    <!-- Products Grid -->
    <template v-else>
      <div v-if="products.length === 0" class="empty-state">暂无商品数据</div>

      <div v-else class="products-grid">
        <div v-for="product in products" :key="product.id" class="product-card">
          <div class="product-image">
            <img v-if="product.imageUrl" :src="product.imageUrl" class="product-img">
            <div v-else class="product-placeholder">{{ product.name?.[0] || 'P' }}</div>
          </div>
          <div class="product-info">
            <h4 class="product-name">{{ product.name }}</h4>
            <p class="product-desc">{{ product.description || '暂无描述' }}</p>
            <div class="product-meta">
              <span class="product-price">¥{{ product.price }}</span>
              <span class="product-sales">已售 {{ product.sales || 0 }}</span>
            </div>
            <div class="product-tags">
              <span v-if="product.points" class="tag points">{{ product.points }} 积分</span>
              <span v-if="product.bonus" class="tag bonus">+{{ product.bonus }} 赠送</span>
              <span class="tag" :class="product.status === 1 ? 'on' : 'off'">
                {{ product.status === 1 ? '上架' : '下架' }}
              </span>
            </div>
            <div class="product-actions">
              <button class="action-btn edit" @click="openEditDialog(product)">编辑</button>
              <button class="action-btn delete" @click="openDeleteDialog(product)">删除</button>
            </div>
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
      <div class="dialog">
        <div class="dialog-header">
          <h3>{{ dialogMode === 'create' ? '添加商品' : '编辑商品' }}</h3>
          <button class="close-btn" @click="closeDialog">×</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="saveProduct">
            <div class="form-row">
              <div class="form-group">
                <label>商品名称 <span class="required">*</span></label>
                <input v-model="form.name" type="text" placeholder="请输入商品名称" required maxlength="100">
              </div>
              <div class="form-group">
                <label>价格(元) <span class="required">*</span></label>
                <input v-model.number="form.price" type="number" step="0.01" placeholder="0.00" required>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>积分数</label>
                <input v-model.number="form.points" type="number" placeholder="0">
              </div>
              <div class="form-group">
                <label>赠送积分</label>
                <input v-model.number="form.bonus" type="number" placeholder="0">
              </div>
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea v-model="form.description" placeholder="请输入商品描述" rows="3" maxlength="500"></textarea>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>图片URL</label>
                <input v-model="form.imageUrl" type="text" placeholder="https://...">
              </div>
              <div class="form-group">
                <label>排序号</label>
                <input v-model.number="form.sortOrder" type="number" placeholder="0">
              </div>
            </div>
            <div class="form-group">
              <label>状态</label>
              <select v-model="form.status">
                <option :value="1">上架</option>
                <option :value="0">下架</option>
              </select>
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
          <p>确定要删除商品 <strong>{{ currentProduct?.name }}</strong> 吗？</p>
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
import { adminProductApi, type ProductData, type PageResult } from '@/shared/api'

// State
const products = ref<ProductData[]>([])
const loading = ref(false)
const saving = ref(false)
const deleting = ref(false)
const errorMsg = ref('')
const total = ref(0)
const currentPage = ref(1)
const pageSize = 8
const searchKeyword = ref('')

// Dialog
const showDialog = ref(false)
const showDeleteDialog = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const currentProduct = ref<ProductData | null>(null)

// Form
const form = reactive({
  id: 0,
  name: '',
  description: '',
  price: 0,
  points: 0,
  bonus: 0,
  imageUrl: '',
  sortOrder: 0,
  status: 1
})

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize)))

// Load
const loadProducts = async () => {
  loading.value = true
  errorMsg.value = ''
  try {
    const res = await adminProductApi.getPage({ page: currentPage.value, size: pageSize, keyword: searchKeyword.value || undefined })
    const data = res.data as PageResult<ProductData>
    products.value = data.records || []
    total.value = data.total || 0
  } catch {
    errorMsg.value = '加载商品列表失败'
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadProducts()
}

const clearSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  loadProducts()
}

const changePage = (page: number) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  loadProducts()
}

// Form
const resetForm = () => {
  form.id = 0
  form.name = ''
  form.description = ''
  form.price = 0
  form.points = 0
  form.bonus = 0
  form.imageUrl = ''
  form.sortOrder = 0
  form.status = 1
}

const openCreateDialog = () => {
  dialogMode.value = 'create'
  resetForm()
  showDialog.value = true
}

const openEditDialog = (product: ProductData) => {
  dialogMode.value = 'edit'
  form.id = product.id || 0
  form.name = product.name
  form.description = product.description || ''
  form.price = product.price
  form.points = product.points || 0
  form.bonus = product.bonus || 0
  form.imageUrl = product.imageUrl || ''
  form.sortOrder = product.sortOrder || 0
  form.status = product.status ?? 1
  currentProduct.value = product
  showDialog.value = true
}

const closeDialog = () => {
  showDialog.value = false
  resetForm()
}

// Save
const saveProduct = async () => {
  saving.value = true
  try {
    if (dialogMode.value === 'create') {
      await adminProductApi.create({ ...form })
    } else {
      await adminProductApi.update({ ...form })
    }
    closeDialog()
    await loadProducts()
  } catch {
    errorMsg.value = '保存商品失败'
  } finally {
    saving.value = false
  }
}

// Delete
const openDeleteDialog = (product: ProductData) => {
  currentProduct.value = product
  showDeleteDialog.value = true
}

const confirmDelete = async () => {
  if (!currentProduct.value?.id) return
  deleting.value = true
  try {
    await adminProductApi.delete(currentProduct.value.id)
    showDeleteDialog.value = false
    currentProduct.value = null
    await loadProducts()
  } catch {
    errorMsg.value = '删除商品失败'
  } finally {
    deleting.value = false
  }
}

onMounted(() => {
  loadProducts()
})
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

.page-header { display: flex; justify-content: space-between; align-items: center; gap: 16px; }

.page-search {
  display: flex; align-items: center; gap: 10px; width: 320px;
  padding: 10px 16px; background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 10px; color: rgba(255, 255, 255, 0.5);
}
.page-search input { flex: 1; background: none; border: none; outline: none; color: #fff; font-size: 14px; }
.page-search input::placeholder { color: rgba(255, 255, 255, 0.4); }
.clear-btn { background: none; border: none; color: rgba(255, 255, 255, 0.5); font-size: 18px; cursor: pointer; }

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

.products-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }

.product-card {
  background: rgba(26, 26, 46, 0.6); border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px; overflow: hidden; transition: all 0.2s;
}
.product-card:hover { border-color: rgba(245, 158, 11, 0.3); transform: translateY(-2px); }

.product-image { width: 100%; height: 160px; background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(239, 68, 68, 0.1)); display: flex; align-items: center; justify-content: center; overflow: hidden; }
.product-img { width: 100%; height: 100%; object-fit: cover; }
.product-placeholder { width: 60px; height: 60px; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #F59E0B, #EF4444); border-radius: 16px; font-size: 24px; font-weight: 700; color: #fff; }

.product-info { padding: 20px; }
.product-name { font-size: 16px; font-weight: 600; color: #fff; margin-bottom: 8px; }
.product-desc { font-size: 13px; color: rgba(255, 255, 255, 0.5); margin-bottom: 12px; line-height: 1.4; }
.product-meta { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.product-price { font-size: 20px; font-weight: 700; color: #F59E0B; }
.product-sales { font-size: 12px; color: rgba(255, 255, 255, 0.4); }

.product-tags { display: flex; gap: 6px; margin-bottom: 16px; flex-wrap: wrap; }
.tag { padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 500; }
.tag.points { background: rgba(59, 130, 246, 0.15); color: #3B82F6; }
.tag.bonus { background: rgba(16, 185, 129, 0.15); color: #10B981; }
.tag.on { background: rgba(16, 185, 129, 0.15); color: #10B981; }
.tag.off { background: rgba(255, 255, 255, 0.05); color: rgba(255, 255, 255, 0.4); }

.product-actions { display: flex; gap: 8px; padding-top: 12px; border-top: 1px solid rgba(255, 255, 255, 0.05); }
.action-btn { flex: 1; padding: 8px; border: none; border-radius: 8px; font-size: 13px; cursor: pointer; transition: all 0.2s; }
.action-btn.edit { background: rgba(59, 130, 246, 0.15); color: #3B82F6; }
.action-btn.edit:hover { background: rgba(59, 130, 246, 0.25); }
.action-btn.delete { background: rgba(239, 68, 68, 0.15); color: #EF4444; }
.action-btn.delete:hover { background: rgba(239, 68, 68, 0.25); }

.pagination { display: flex; justify-content: center; align-items: center; gap: 20px; padding: 16px; background: rgba(26, 26, 46, 0.6); border: 1px solid rgba(255, 255, 255, 0.05); border-radius: 16px; }
.page-btn { padding: 8px 16px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 8px; color: rgba(255, 255, 255, 0.7); font-size: 13px; cursor: pointer; transition: all 0.2s; }
.page-btn:hover:not(:disabled) { background: rgba(255, 255, 255, 0.1); color: #fff; }
.page-btn:disabled { opacity: 0.4; cursor: not-allowed; }
.page-info { font-size: 13px; color: rgba(255, 255, 255, 0.5); }

/* Dialog */
.dialog-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.7); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.dialog { width: 500px; max-width: 90vw; max-height: 90vh; background: rgba(30, 30, 50, 0.95); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 16px; overflow: hidden; }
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
.form-group input[type="number"],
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
  .products-grid { grid-template-columns: 1fr; }
  .form-row { grid-template-columns: 1fr; }
}
</style>
