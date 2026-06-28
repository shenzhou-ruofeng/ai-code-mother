import { computed, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'

/**
 * 通用分页查询 composable
 * 封装了分页查询中重复的 searchParams / data / total / pagination / fetchData / onPageChange 逻辑
 *
 * @param fetchFn  分页查询 API 函数，接收 searchParams 返回 Promise<AxiosResponse>
 * @param initialParams  初始查询参数（需包含 pageNum, pageSize）
 * @param options  可选配置
 * @returns { data, total, searchParams, pagination, loading, fetchData, onPageChange, doSearch }
 */
export function usePagedFetch<T, P extends Record<string, any>>(
  fetchFn: (params: P) => Promise<any>,
  initialParams: P,
  options?: {
    /** 失败时的错误提示，默认 '获取数据失败' */
    errorMsg?: string
    /** 是否显示每页条数切换器，默认 false */
    showSizeChanger?: boolean
    /** 自定义总数展示文案 */
    showTotal?: (total: number) => string
  },
) {
  const data = ref<T[]>([]) as ReturnType<typeof ref<T[]>>
  const total = ref(0)
  const loading = ref(false)

  const searchParams = reactive<P>({ ...initialParams }) as P

  const pagination = computed(() => ({
    current: (searchParams as any).pageNum ?? 1,
    pageSize: (searchParams as any).pageSize ?? 10,
    total: total.value,
    showSizeChanger: options?.showSizeChanger ?? false,
    showTotal: options?.showTotal ?? ((t: number) => `共 ${t} 条`),
  }))

  /** 获取数据 */
  const fetchData = async () => {
    loading.value = true
    try {
      const res = await fetchFn({ ...searchParams })
      if (res.data.code === 0 && res.data.data) {
        data.value = res.data.data.records ?? []
        total.value = res.data.data.totalRow ?? 0
      } else if (res.data.data) {
        // 兼容无 code 字段的响应
        data.value = res.data.data.records ?? []
        total.value = res.data.data.totalRow ?? 0
      } else {
        message.error((options?.errorMsg ?? '获取数据失败') + '，' + (res.data.message ?? ''))
      }
    } catch {
      message.error(options?.errorMsg ?? '获取数据失败')
    } finally {
      loading.value = false
    }
  }

  /** 分页变化处理 */
  const onPageChange = (page: number, pageSize: number) => {
    (searchParams as any).pageNum = page
    ;(searchParams as any).pageSize = pageSize
    fetchData()
  }

  /** 搜索（重置到第一页） */
  const doSearch = () => {
    (searchParams as any).pageNum = 1
    fetchData()
  }

  return { data, total, loading, searchParams, pagination, fetchData, onPageChange, doSearch }
}
