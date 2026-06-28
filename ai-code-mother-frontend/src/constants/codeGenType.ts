/**
 * 代码生成类型常量
 * 对应后端 CodeGenTypeEnum 枚举：
 *   HTML("原生 HTML 模式", "html"),
 *   MULTI_FILE("原生多文件模式", "multi_file")
 */

/** 代码类型 → 中文标签映射 */
export const CODE_GEN_TYPE_LABELS: Record<string, string> = {
  html: '原生 HTML 模式',
  multi_file: '原生多文件模式',
}

/** 代码类型选项（供 a-select 下拉使用） */
export const CODE_GEN_TYPE_OPTIONS = [
  { value: 'html', label: '原生 HTML 模式' },
  { value: 'multi_file', label: '原生多文件模式' },
]

/** 根据 codeGenType 值获取中文标签 */
export const getCodeGenTypeLabel = (codeGenType?: string): string => {
  if (!codeGenType) return '-'
  return CODE_GEN_TYPE_LABELS[codeGenType] || codeGenType
}
