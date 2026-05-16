<template>
  <div class="admin-page permissions-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-search">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <path d="m21 21-4.35-4.35"/>
        </svg>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索权限名称、权限代码..."
          @input="handleSearch"
        >
        <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">×</button>
      </div>
      <div class="filter-tabs">
        <button class="filter-tab" :class="{ active: filterType === 'all' }" @click="filterType = 'all'">
          全部
        </button>
        <button class="filter-tab" :class="{ active: filterType === 'menu' }" @click="filterType = 'menu'">
          菜单
        </button>
        <button class="filter-tab" :class="{ active: filterType === 'button' }" @click="filterType = 'button'">
          按钮
        </button>
        <button class="filter-tab" :class="{ active: filterType === 'api' }" @click="filterType = 'api'">
          API
        </button>
      </div>
      <button class="add-btn" @click="openCreateDialog">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        添加权限
      </button>
    </div>

    <!-- Error Banner -->
    <div v-if="errorMsg" class="error-banner">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <span>{{ errorMsg }}</span>
      <button class="error-close" @click="errorMsg = ''">×</button>
    </div>

    <!-- Main Content -->
    <div class="permissions-content">
      <!-- Left: Permission Tree -->
      <div class="tree-panel">
        <div class="panel-header">
          <h3>权限结构</h3>
          <div class="tree-actions">
            <button class="icon-btn" title="展开全部" @click="expandAll">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="6 9 12 15 18 9"/>
              </svg>
            </button>
            <button class="icon-btn" title="收起全部" @click="collapseAll">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="18 15 12 9 6 15"/>
              </svg>
            </button>
          </div>
        </div>
        <div class="tree-container">
          <div v-if="loading" class="loading-state">
            <div class="spinner"></div>
            <span>加载中...</span>
          </div>
          <div v-else-if="filteredPermissions.length === 0" class="empty-state">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0110 0v4"/>
            </svg>
            <p>暂无权限数据</p>
          </div>
          <div v-else class="permission-tree">
            <TreeNode
              v-for="node in filteredPermissions"
              :key="node.id"
              :node="node"
              :selected-id="selectedPermission?.id"
              :expanded-nodes="expandedNodes"
              @select="selectPermission"
              @toggle="toggleNode"
            />
          </div>
        </div>
      </div>

      <!-- Right: Permission Detail -->
      <div class="detail-panel">
        <div v-if="!selectedPermission" class="no-selection">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
            <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
            <path d="M7 11V7a5 5 0 0110 0v4"/>
          </svg>
          <p>请选择一个权限查看详情</p>
        </div>
        <div v-else class="permission-detail">
          <div class="detail-header">
            <div class="permission-icon" :class="getTypeClass(selectedPermission.type)">
              <svg v-if="selectedPermission.type === 'menu'" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="7" height="7"/>
                <rect x="14" y="3" width="7" height="7"/>
                <rect x="14" y="14" width="7" height="7"/>
                <rect x="3" y="14" width="7" height="7"/>
              </svg>
              <svg v-else-if="selectedPermission.type === 'button'" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="4" y="4" width="16" height="16" rx="2"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              <svg v-else width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
              </svg>
            </div>
            <div class="permission-title">
              <h2>{{ selectedPermission.name }}</h2>
              <span class="permission-code">{{ selectedPermission.code }}</span>
            </div>
            <div class="detail-actions">
              <button class="action-btn edit" @click="editPermission" title="编辑">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/>
                  <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
                </svg>
              </button>
              <button class="action-btn add" @click="addChildPermission" title="添加子权限">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="12" y1="5" x2="12" y2="19"/>
                  <line x1="5" y1="12" x2="19" y2="12"/>
                </svg>
              </button>
              <button class="action-btn delete" @click="confirmDelete" title="删除">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="3 6 5 6 21 6"/>
                  <path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/>
                </svg>
              </button>
            </div>
          </div>

          <div class="detail-body">
            <div class="detail-section">
              <h4>基本信息</h4>
              <div class="info-grid">
                <div class="info-item">
                  <span class="label">权限名称</span>
                  <span class="value">{{ selectedPermission.name }}</span>
                </div>
                <div class="info-item">
                  <span class="label">权限代码</span>
                  <span class="value code">{{ selectedPermission.code }}</span>
                </div>
                <div class="info-item">
                  <span class="label">权限类型</span>
                  <span class="value">
                    <span class="type-badge" :class="getTypeClass(selectedPermission.type)">
                      {{ getTypeLabel(selectedPermission.type) }}
                    </span>
                  </span>
                </div>
                <div class="info-item">
                  <span class="label">排序</span>
                  <span class="value">{{ selectedPermission.sortOrder }}</span>
                </div>
                <div class="info-item">
                  <span class="label">状态</span>
                  <span class="value">
                    <span class="status-badge" :class="selectedPermission.status === 1 ? 'active' : 'inactive'">
                      {{ selectedPermission.status === 1 ? '启用' : '禁用' }}
                    </span>
                  </span>
                </div>
                <div class="info-item" v-if="selectedPermission.parentId">
                  <span class="label">父级权限</span>
                  <span class="value">{{ getParentName(selectedPermission.parentId) }}</span>
                </div>
              </div>
            </div>

            <div class="detail-section" v-if="selectedPermission.description">
              <h4>描述</h4>
              <p class="description">{{ selectedPermission.description }}</p>
            </div>

            <div class="detail-section" v-if="selectedPermission.path || selectedPermission.component">
              <h4>路由信息</h4>
              <div class="info-grid">
                <div class="info-item" v-if="selectedPermission.path">
                  <span class="label">路由路径</span>
                  <span class="value code">{{ selectedPermission.path }}</span>
                </div>
                <div class="info-item" v-if="selectedPermission.component">
                  <span class="label">组件路径</span>
                  <span class="value code">{{ selectedPermission.component }}</span>
                </div>
              </div>
            </div>

            <div class="detail-section" v-if="selectedPermission.icon">
              <h4>图标</h4>
              <div class="icon-preview">
                <span v-html="selectedPermission.icon"></span>
              </div>
            </div>

            <div class="detail-section" v-if="hasChildren(selectedPermission.id)">
              <h4>子权限 ({{ getChildren(selectedPermission.id).length }})</h4>
              <div class="children-list">
                <div v-for="child in getChildren(selectedPermission.id)" :key="child.id" class="child-item">
                  <span class="child-type" :class="getTypeClass(child.type)">{{ getTypeLabel(child.type) }}</span>
                  <span class="child-name">{{ child.name }}</span>
                  <span class="child-code">{{ child.code }}</span>
                </div>
              </div>
            </div>

            <div class="detail-section">
              <h4>元数据</h4>
              <div class="meta-info">
                <div class="meta-item">
                  <span class="label">创建时间</span>
                  <span class="value">{{ formatDate(selectedPermission.createdAt) }}</span>
                </div>
                <div class="meta-item">
                  <span class="label">更新时间</span>
                  <span class="value">{{ formatDate(selectedPermission.updatedAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Create/Edit Dialog -->
    <div v-if="showDialog" class="dialog-overlay" @click.self="closeDialog">
      <div class="dialog">
        <div class="dialog-header">
          <h3>{{ dialogMode === 'create' ? '添加权限' : '编辑权限' }}</h3>
          <button class="close-btn" @click="closeDialog">×</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="savePermission">
            <div class="form-group">
              <label>权限名称 <span class="required">*</span></label>
              <input
                v-model="formData.name"
                type="text"
                placeholder="请输入权限名称"
                required
                maxlength="50"
              >
            </div>
            <div class="form-group">
              <label>权限代码 <span class="required">*</span></label>
              <input
                v-model="formData.code"
                type="text"
                placeholder="如: user:view, user:create"
                required
                pattern="^[a-zA-Z0-9:_-]+$"
                title="只能包含字母、数字、冒号、下划线和连字符"
              >
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>权限类型 <span class="required">*</span></label>
                <select v-model="formData.type" required>
                  <option value="menu">菜单</option>
                  <option value="button">按钮</option>
                  <option value="api">API</option>
                </select>
              </div>
              <div class="form-group">
                <label>排序</label>
                <input
                  v-model.number="formData.sortOrder"
                  type="number"
                  min="0"
                  max="9999"
                  placeholder="0"
                >
              </div>
            </div>
            <div class="form-group">
              <label>父级权限</label>
              <select v-model="formData.parentId">
                <option :value="null">无（顶级权限）</option>
                <option v-for="perm in flatPermissions" :key="perm.id" :value="perm.id" :disabled="perm.id === formData.id">
                  {{ '  '.repeat(perm.level) }}{{ perm.name }}
                </option>
              </select>
            </div>
            <div class="form-group" v-if="formData.type === 'menu'">
              <label>路由路径</label>
              <input
                v-model="formData.path"
                type="text"
                placeholder="/users"
              >
            </div>
            <div class="form-group" v-if="formData.type === 'menu'">
              <label>组件路径</label>
              <input
                v-model="formData.component"
                type="text"
                placeholder="@/views/Users.vue"
              >
            </div>
            <div class="form-group">
              <label>图标</label>
              <input
                v-model="formData.icon"
                type="text"
                placeholder="SVG 图标代码"
              >
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea
                v-model="formData.description"
                rows="3"
                placeholder="请输入权限描述"
                maxlength="200"
              ></textarea>
            </div>
            <div class="form-group">
              <label>状态</label>
              <div class="radio-group">
                <label class="radio-label">
                  <input type="radio" :value="1" v-model="formData.status">
                  <span>启用</span>
                </label>
                <label class="radio-label">
                  <input type="radio" :value="0" v-model="formData.status">
                  <span>禁用</span>
                </label>
              </div>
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

    <!-- Delete Confirmation Dialog -->
    <div v-if="showDeleteDialog" class="dialog-overlay" @click.self="showDeleteDialog = false">
      <div class="dialog dialog-sm">
        <div class="dialog-header">
          <h3>确认删除</h3>
          <button class="close-btn" @click="showDeleteDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <p>确定要删除权限 <strong>{{ selectedPermission?.name }}</strong> 吗？</p>
          <p v-if="hasChildren(selectedPermission?.id)" class="text-warning">
            该权限下有 {{ getChildren(selectedPermission?.id).length }} 个子权限，删除后子权限也将被删除。
          </p>
          <p class="text-warning">此操作不可恢复！</p>
          <div class="dialog-footer">
            <button type="button" class="btn-secondary" @click="showDeleteDialog = false">取消</button>
            <button type="button" class="btn-danger" :disabled="deleting" @click="deletePermission">
              {{ deleting ? '删除中...' : '确定删除' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, h } from 'vue'
import { adminPermissionApi, type PermissionData } from '@/shared/api'

// Permission Type (frontend display format)
interface Permission {
  id: number
  name: string
  code: string
  type: 'menu' | 'button' | 'api'
  parentId: number | null
  path?: string
  component?: string
  icon?: string
  description?: string
  sortOrder: number
  status: number
  createdAt: string
  updatedAt: string
  children?: Permission[]
}

// Type mapping helpers
const TYPE_MAP: Record<number, 'menu' | 'button' | 'api'> = { 1: 'menu', 2: 'button', 3: 'api' }
const TYPE_REVERSE: Record<string, number> = { menu: 1, button: 2, api: 3 }

const toFrontendPerm = (data: PermissionData): Permission => ({
  id: data.id,
  name: data.permissionName,
  code: data.permissionCode,
  type: TYPE_MAP[data.permissionType ?? 1] || 'menu',
  parentId: data.parentId && data.parentId !== 0 ? data.parentId : null,
  path: data.path,
  icon: data.icon,
  sortOrder: data.sortOrder ?? 0,
  status: 1,
  createdAt: data.createdAt || '',
  updatedAt: data.createdAt || ''
})

// Tree Node Component
const TreeNode = {
  name: 'TreeNode',
  props: ['node', 'selectedId', 'expandedNodes', 'level'],
  emits: ['select', 'toggle'],
  setup(props: any, { emit }: any) {
    const isExpanded = computed(() => props.expandedNodes.has(props.node.id))
    const hasChildren = computed(() => props.node.children && props.node.children.length > 0)
    const level = props.level || 0

    const handleClick = () => {
      emit('select', props.node)
    }

    const handleToggle = (e: Event) => {
      e.stopPropagation()
      emit('toggle', props.node.id)
    }

    return () => h('div', { class: ['tree-node', { selected: props.selectedId === props.node.id }] }, [
      h('div', {
        class: 'tree-node-content',
        style: { paddingLeft: `${level * 16 + 8}px` },
        onClick: handleClick
      }, [
        hasChildren.value && h('button', {
          class: ['expand-btn', { expanded: isExpanded.value }],
          onClick: handleToggle
        }, [
          h('svg', { width: 14, height: 14, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
            h('polyline', { points: isExpanded.value ? '6 9 12 15 18 9' : '9 18 15 12 21 6' })
          ])
        ]),
        h('span', { class: ['type-icon', props.node.type] }, [
          props.node.type === 'menu' && h('svg', { width: 14, height: 14, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
            h('rect', { x: 3, y: 3, width: 7, height: 7 }),
            h('rect', { x: 14, y: 3, width: 7, height: 7 }),
            h('rect', { x: 14, y: 14, width: 7, height: 7 }),
            h('rect', { x: 3, y: 14, width: 7, height: 7 })
          ]),
          props.node.type === 'button' && h('svg', { width: 14, height: 14, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
            h('rect', { x: 4, y: 4, width: 16, height: 16, rx: 2 }),
            h('circle', { cx: 12, cy: 12, r: 3 })
          ]),
          props.node.type === 'api' && h('svg', { width: 14, height: 14, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
            h('path', { d: 'M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z' }),
            h('polyline', { points: '14 2 14 8 20 8' })
          ])
        ]),
        h('span', { class: 'node-name' }, props.node.name),
        h('span', { class: 'node-code' }, props.node.code)
      ]),
      hasChildren.value && isExpanded.value && h('div', { class: 'tree-children' },
        props.node.children.map((child: Permission) =>
          h(TreeNode, {
            key: child.id,
            node: child,
            selectedId: props.selectedId,
            expandedNodes: props.expandedNodes,
            level: level + 1,
            onSelect: emit,
            onToggle: emit
          })
        )
      )
    ])
  }
}

// State
const permissions = ref<Permission[]>([])
const loading = ref(false)
const saving = ref(false)
const deleting = ref(false)

// Search and Filter
const searchKeyword = ref('')
const filterType = ref<'all' | 'menu' | 'button' | 'api'>('all')
const expandedNodes = ref<Set<number>>(new Set([1, 2, 7, 10, 11]))

// Selection
const selectedPermission = ref<Permission | null>(null)

// Dialog
const showDialog = ref(false)
const showDeleteDialog = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')

// Form Data
const formData = reactive({
  id: 0,
  name: '',
  code: '',
  type: 'menu' as 'menu' | 'button' | 'api',
  parentId: null as number | null,
  path: '',
  component: '',
  icon: '',
  description: '',
  sortOrder: 0,
  status: 1
})

// Build tree from flat list
const buildTree = (items: Permission[]): Permission[] => {
  const map = new Map<number, Permission>()
  const roots: Permission[] = []

  // First pass: create map
  items.forEach(item => {
    map.set(item.id, { ...item, children: [] })
  })

  // Second pass: build tree
  items.forEach(item => {
    const node = map.get(item.id)!
    if (item.parentId === null) {
      roots.push(node)
    } else {
      const parent = map.get(item.parentId)
      if (parent) {
        parent.children!.push(node)
      }
    }
  })

  return roots
}

// Computed
const treePermissions = computed(() => buildTree(permissions.value))

const filteredPermissions = computed(() => {
  let filtered = treePermissions.value

  // Filter by type
  if (filterType.value !== 'all') {
    const filterTree = (nodes: Permission[]): Permission[] => {
      return nodes
        .map(node => {
          const matched = node.type === filterType.value
          const filteredChildren = filterTree(node.children || [])
          return {
            ...node,
            children: filteredChildren
          } as Permission
        })
        .filter(node => {
          if (node.type === filterType.value) return true
          return (node.children || []).length > 0
        })
    }
    filtered = filterTree(filtered)
  }

  // Filter by search keyword
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    const searchTree = (nodes: Permission[]): Permission[] => {
      return nodes
        .filter(node => {
          const matchesSearch =
            node.name.toLowerCase().includes(keyword) ||
            node.code.toLowerCase().includes(keyword)
          const hasMatchingChildren = (node.children || []).length > 0
          return matchesSearch || hasMatchingChildren
        })
        .map(node => ({
          ...node,
          children: searchTree(node.children || [])
        }))
    }
    filtered = searchTree(filtered)
  }

  return filtered
})

const flatPermissions = computed(() => {
  const flatten = (nodes: Permission[], level = 0): Array<Permission & { level: number }> => {
    const result: Array<Permission & { level: number }> = []
    nodes.forEach(node => {
      result.push({ ...node, level })
      if (node.children) {
        result.push(...flatten(node.children, level + 1))
      }
    })
    return result
  }
  return flatten(treePermissions.value)
})

// Error message
const errorMsg = ref('')

// Methods
const loadPermissions = async () => {
  loading.value = true
  errorMsg.value = ''
  try {
    const res = await adminPermissionApi.getList()
    permissions.value = (res.data as PermissionData[]).map(toFrontendPerm)
  } catch {
    errorMsg.value = '加载权限列表失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // Search is reactive via computed
}

const clearSearch = () => {
  searchKeyword.value = ''
}

const selectPermission = (permission: Permission) => {
  selectedPermission.value = permission
}

const toggleNode = (id: number) => {
  if (expandedNodes.value.has(id)) {
    expandedNodes.value.delete(id)
  } else {
    expandedNodes.value.add(id)
  }
  expandedNodes.value = new Set(expandedNodes.value)
}

const expandAll = () => {
  const allIds = new Set<number>()
  const collectIds = (nodes: Permission[]) => {
    nodes.forEach(node => {
      if (node.children && node.children.length > 0) {
        allIds.add(node.id)
        collectIds(node.children)
      }
    })
  }
  collectIds(treePermissions.value)
  expandedNodes.value = allIds
}

const collapseAll = () => {
  expandedNodes.value.clear()
}

const getTypeClass = (type: string) => {
  return {
    menu: 'type-menu',
    button: 'type-button',
    api: 'type-api'
  }[type] || ''
}

const getTypeLabel = (type: string) => {
  return {
    menu: '菜单',
    button: '按钮',
    api: 'API'
  }[type] || type
}

const getParentName = (parentId: number) => {
  const perm = permissions.value.find(p => p.id === parentId)
  return perm?.name || '-'
}

const hasChildren = (id?: number) => {
  if (id === undefined) return false
  return permissions.value.some(p => p.parentId === id)
}

const getChildren = (id: number) => {
  return permissions.value.filter(p => p.parentId === id).sort((a, b) => a.sortOrder - b.sortOrder)
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// Dialog Methods
const openCreateDialog = () => {
  dialogMode.value = 'create'
  resetForm()
  if (selectedPermission.value) {
    formData.parentId = selectedPermission.value.id
  }
  showDialog.value = true
}

const editPermission = () => {
  if (!selectedPermission.value) return
  dialogMode.value = 'edit'
  formData.id = selectedPermission.value.id
  formData.name = selectedPermission.value.name
  formData.code = selectedPermission.value.code
  formData.type = selectedPermission.value.type
  formData.parentId = selectedPermission.value.parentId
  formData.path = selectedPermission.value.path || ''
  formData.component = selectedPermission.value.component || ''
  formData.icon = selectedPermission.value.icon || ''
  formData.description = selectedPermission.value.description || ''
  formData.sortOrder = selectedPermission.value.sortOrder
  formData.status = selectedPermission.value.status
  showDialog.value = true
}

const addChildPermission = () => {
  if (!selectedPermission.value) return
  dialogMode.value = 'create'
  resetForm()
  formData.parentId = selectedPermission.value.id
  showDialog.value = true
}

const resetForm = () => {
  formData.id = 0
  formData.name = ''
  formData.code = ''
  formData.type = 'menu'
  formData.parentId = null
  formData.path = ''
  formData.component = ''
  formData.icon = ''
  formData.description = ''
  formData.sortOrder = 0
  formData.status = 1
}

const closeDialog = () => {
  showDialog.value = false
  resetForm()
}

const savePermission = async () => {
  saving.value = true
  try {
    const payload = {
      parentId: formData.parentId ?? 0,
      permissionCode: formData.code,
      permissionName: formData.name,
      permissionType: TYPE_REVERSE[formData.type] ?? 1,
      path: formData.path || undefined,
      icon: formData.icon || undefined,
      sortOrder: formData.sortOrder
    }
    if (dialogMode.value === 'create') {
      await adminPermissionApi.create(payload)
    } else {
      await adminPermissionApi.update({ id: formData.id, ...payload })
    }
    closeDialog()
    await loadPermissions()
  } catch {
    errorMsg.value = '保存权限失败，请稍后重试'
  } finally {
    saving.value = false
  }
}

const confirmDelete = () => {
  showDeleteDialog.value = true
}

const deletePermission = async () => {
  if (!selectedPermission.value) return
  deleting.value = true
  try {
    await adminPermissionApi.delete(selectedPermission.value.id)
    selectedPermission.value = null
    showDeleteDialog.value = false
    await loadPermissions()
  } catch {
    errorMsg.value = '删除权限失败，请稍后重试'
  } finally {
    deleting.value = false
  }
}

onMounted(() => {
  loadPermissions()
})
</script>

<style scoped>
.permissions-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* Error Banner */
.error-banner {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: rgba(239, 68, 68, 0.15);
  border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: 10px;
  color: #EF4444;
  font-size: 14px;
}

.error-banner span {
  flex: 1;
}

.error-close {
  background: none;
  border: none;
  color: #EF4444;
  font-size: 18px;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* Page Header */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.page-search {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  width: 320px;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.5);
}

.page-search input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 14px;
}

.page-search input::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.clear-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  font-size: 18px;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.clear-btn:hover {
  color: #fff;
}

.filter-tabs {
  display: flex;
  gap: 8px;
}

.filter-tab {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.filter-tab:hover {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.filter-tab.active {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-color: transparent;
  color: #fff;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.add-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px rgba(245, 158, 11, 0.3);
}

/* Main Content */
.permissions-content {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 20px;
  min-height: 500px;
}

/* Tree Panel */
.tree-panel {
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.panel-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.tree-actions {
  display: flex;
  gap: 4px;
}

.icon-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 6px;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.2s;
}

.icon-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.tree-container {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: rgba(255, 255, 255, 0.4);
  gap: 12px;
}

.spinner {
  width: 24px;
  height: 24px;
  border: 2px solid rgba(255, 255, 255, 0.1);
  border-top-color: #F59E0B;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Tree Node */
.permission-tree :deep(.tree-node) {
  user-select: none;
}

.permission-tree :deep(.tree-node-content) {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.permission-tree :deep(.tree-node-content:hover) {
  background: rgba(255, 255, 255, 0.05);
}

.permission-tree :deep(.tree-node.selected .tree-node-content) {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(239, 68, 68, 0.15));
}

.permission-tree :deep(.expand-btn) {
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  border-radius: 4px;
  color: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: all 0.2s;
}

.permission-tree :deep(.expand-btn:hover) {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.permission-tree :deep(.type-icon) {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.permission-tree :deep(.type-icon.menu) {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.permission-tree :deep(.type-icon.button) {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.permission-tree :deep(.type-icon.api) {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.permission-tree :deep(.node-name) {
  flex: 1;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.permission-tree :deep(.node-code) {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  font-family: monospace;
}

.permission-tree :deep(.tree-children) {
  margin-left: 0;
}

/* Detail Panel */
.detail-panel {
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  overflow: hidden;
}

.no-selection {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 400px;
  color: rgba(255, 255, 255, 0.3);
  gap: 16px;
}

.permission-detail {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.permission-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.permission-icon.type-menu {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.permission-icon.type-button {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.permission-icon.type-api {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.permission-title {
  flex: 1;
}

.permission-title h2 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 4px 0;
}

.permission-code {
  font-size: 13px;
  font-family: monospace;
  color: rgba(255, 255, 255, 0.5);
}

.detail-actions {
  display: flex;
  gap: 8px;
}

.detail-actions .action-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.detail-actions .action-btn.edit {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.detail-actions .action-btn.edit:hover {
  background: rgba(59, 130, 246, 0.25);
}

.detail-actions .action-btn.add {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.detail-actions .action-btn.add:hover {
  background: rgba(16, 185, 129, 0.25);
}

.detail-actions .action-btn.delete {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.detail-actions .action-btn.delete:hover {
  background: rgba(239, 68, 68, 0.25);
}

.detail-body {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.detail-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 16px 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-item .label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.info-item .value {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.info-item .value.code {
  font-family: monospace;
  background: rgba(0, 0, 0, 0.2);
  padding: 4px 8px;
  border-radius: 4px;
}

.type-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.type-badge.type-menu {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.type-badge.type-button {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.type-badge.type-api {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.active {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.status-badge.inactive {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.description {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.6;
  margin: 0;
}

.icon-preview {
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  display: inline-flex;
}

.icon-preview :deep(svg) {
  width: 24px;
  height: 24px;
  color: rgba(255, 255, 255, 0.7);
}

.children-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.child-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 8px;
  transition: all 0.2s;
}

.child-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.child-type {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
}

.child-type.type-menu {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.child-type.type-button {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.child-type.type-api {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.child-name {
  flex: 1;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.child-code {
  font-size: 12px;
  font-family: monospace;
  color: rgba(255, 255, 255, 0.4);
}

.meta-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.meta-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.meta-item .label {
  color: rgba(255, 255, 255, 0.5);
}

.meta-item .value {
  color: rgba(255, 255, 255, 0.7);
}

/* Dialog */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog {
  width: 500px;
  max-width: 90vw;
  max-height: 90vh;
  background: rgba(30, 30, 50, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.dialog-sm {
  width: 400px;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.dialog-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #fff;
}

.dialog-body {
  padding: 24px;
  overflow-y: auto;
  flex: 1;
}

.form-group {
  margin-bottom: 16px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.required {
  color: #EF4444;
}

.form-group input[type="text"],
.form-group input[type="number"],
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group select {
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='rgba(255,255,255,0.5)' stroke-width='2'%3E%3Cpolyline points='6 9 12 15 18 9'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  padding-right: 36px;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: rgba(245, 158, 11, 0.5);
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.radio-group {
  display: flex;
  gap: 16px;
}

.radio-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
}

.radio-label input[type="radio"] {
  cursor: pointer;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.btn-secondary,
.btn-primary,
.btn-danger {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.15);
}

.btn-primary {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.3);
}

.btn-primary:disabled,
.btn-danger:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-danger {
  background: #EF4444;
  color: #fff;
}

.btn-danger:hover:not(:disabled) {
  background: #DC2626;
}

.text-warning {
  color: #F59E0B;
}

/* Scrollbar Styling */
.tree-container::-webkit-scrollbar,
.detail-body::-webkit-scrollbar,
.dialog-body::-webkit-scrollbar {
  width: 6px;
}

.tree-container::-webkit-scrollbar-track,
.detail-body::-webkit-scrollbar-track,
.dialog-body::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.02);
}

.tree-container::-webkit-scrollbar-thumb,
.detail-body::-webkit-scrollbar-thumb,
.dialog-body::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}

.tree-container::-webkit-scrollbar-thumb:hover,
.detail-body::-webkit-scrollbar-thumb:hover,
.dialog-body::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.15);
}
</style>
