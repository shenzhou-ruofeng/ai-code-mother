<template>
  <div id="appManagePage">
    <!-- 搜索表单 -->
    <a-form layout="inline" :model="searchParams" @finish="doSearch">
      <a-form-item label="应用名称">
        <a-input v-model:value="searchParams.appName" placeholder="输入应用名称" />
      </a-form-item>
      <a-form-item label="代码类型">
        <a-select
          v-model:value="searchParams.codeGenType"
          placeholder="选择代码类型"
          allow-clear
          style="width: 180px"
          :options="codeGenTypeOptions"
        />
        <div class="form-hint">支持：{{ supportedTypeLabels }}</div>
      </a-form-item>
      <a-form-item label="应用ID">
        <a-input v-model:value="searchParams.id" placeholder="输入应用ID" style="width: 180px" />
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit">搜索</a-button>
      </a-form-item>
    </a-form>
    <a-divider />

    <!-- 表格 -->
    <a-table
      :columns="columns"
      :data-source="data"
      :pagination="pagination"
      @change="doTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'cover'">
          <a-image v-if="record.cover" :src="record.cover" :width="80" />
          <span v-else>-</span>
        </template>
        <template v-else-if="column.dataIndex === 'codeGenType'">
          {{ isValidCodeGenType(record.codeGenType) ? formatCodeGenType(record.codeGenType) : (record.codeGenType || '-') }}
        </template>
        <template v-else-if="column.dataIndex === 'priority'">
          <a-tag v-if="record.priority === 99" color="gold">精选</a-tag>
          <span v-else>{{ record.priority ?? 0 }}</span>
        </template>
        <template v-else-if="column.dataIndex === 'deployedTime'">
          {{ formatTime(record.deployedTime) || '-' }}
        </template>
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ formatTime(record.createTime) }}
        </template>
        <template v-else-if="column.dataIndex === 'updateTime'">
          {{ formatTime(record.updateTime) }}
        </template>
        <template v-else-if="column.dataIndex === 'userName'">
          {{ record.userVO?.userName || record.user?.userName || '-' }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="link" @click="doEdit(record.id)">编辑</a-button>
            <a-button type="link" @click="doFeature(record)">
              <template v-if="record.priority === 99">取消精选</template>
              <template v-else>精选</template>
            </a-button>
            <a-button danger type="link" @click="doDelete(record.id)">删除</a-button>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import {
  listAppVoByPageByAdmin,
  deleteAppByAdmin,
  updateAppByAdmin,
} from '@/api/appController'
import { CODE_GEN_TYPE_OPTIONS, CODE_GEN_TYPE_CONFIG, formatCodeGenType, getAllCodeGenTypes, isValidCodeGenType } from '@/utils/codeGenTypes'
import { formatTime } from '@/utils/time'

const router = useRouter()

const codeGenTypeOptions = CODE_GEN_TYPE_OPTIONS

// 所有代码生成类型（用于展示和校验）
const allCodeGenTypes = getAllCodeGenTypes()

// 获取支持的类型描述信息
const supportedTypeLabels = Object.values(CODE_GEN_TYPE_CONFIG).map(c => c.label).join('、')

const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    width: 80,
  },
  {
    title: '应用名称',
    dataIndex: 'appName',
  },
  {
    title: '封面',
    dataIndex: 'cover',
    width: 120,
  },
  {
    title: '代码类型',
    dataIndex: 'codeGenType',
    width: 120,
  },
  {
    title: '优先级',
    dataIndex: 'priority',
    width: 100,
  },
  {
    title: '部署时间',
    dataIndex: 'deployedTime',
    width: 180,
  },
  {
    title: '创建者',
    dataIndex: 'userName',
    width: 120,
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 180,
  },
  {
    title: '操作',
    key: 'action',
    width: 200,
    fixed: 'right' as const,
  },
]

// 数据
const data = ref<API.AppVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  const res = await listAppVoByPageByAdmin({
    ...searchParams,
  })
  if (res.data.code === 0 && res.data.data) {
    data.value = res.data.data.records ?? []
    total.value = res.data.data.totalRow ?? 0
  } else {
    message.error('获取数据失败，' + res.data.message)
  }
}

// 分页参数
const pagination = computed(() => {
  return {
    current: searchParams.pageNum ?? 1,
    pageSize: searchParams.pageSize ?? 10,
    total: total.value,
    showSizeChanger: true,
    showTotal: (total: number) => `共 ${total} 条`,
  }
})

// 搜索
const doSearch = () => {
  searchParams.pageNum = 1
  fetchData()
}

// 编辑
const doEdit = (id: string) => {
  router.push(`/admin/app/edit/${id}`)
}

// 删除
const doDelete = (id: string) => {
  Modal.confirm({
    title: '确认删除',
    content: '确定要删除这个应用吗？此操作不可恢复。',
    okText: '确认',
    cancelText: '取消',
    onOk: async () => {
      const res = await deleteAppByAdmin({ id })
      if (res.data.code === 0) {
        message.success('删除成功')
        fetchData()
      } else {
        message.error('删除失败，' + res.data.message)
      }
    },
  })
}

// 精选 / 取消精选
const doFeature = (record: API.AppVO) => {
  const isFeatured = record.priority === 99
  Modal.confirm({
    title: isFeatured ? '取消精选' : '设为精选',
    content: isFeatured
      ? `确定要取消应用「${record.appName}」的精选状态吗？`
      : `确定要将应用「${record.appName}」设为精选吗？`,
    okText: '确认',
    cancelText: '取消',
    onOk: async () => {
      const res = await updateAppByAdmin({
        id: record.id,
        priority: isFeatured ? 0 : 99,
      })
      if (res.data.code === 0) {
        message.success(isFeatured ? '已取消精选' : '已设为精选')
        fetchData()
      } else {
        message.error('操作失败，' + res.data.message)
      }
    },
  })
}

// 表格变化处理
const doTableChange = (page: any) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
#appManagePage {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border-radius: 14px;
  padding: 20px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
}

.form-hint {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
