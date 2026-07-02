//根据后端请求生成前端请求和TS模型代码
export default {
  requestLibPath: "import request from '@/request'",
  schemaPath: 'http://localhost:8123/api/v3/api-docs',
  serversPath: './src',
  // 增加钩子，将 int64 强制转为 string
  hook: {
    customType: (originType) => {
      // 如果原始类型为 integer/int64，则映射为 string
      if (originType === 'integer/int64') {
        return 'string';
      }
      // 其他类型保持原样返回
      return originType;
    },
  },
};
