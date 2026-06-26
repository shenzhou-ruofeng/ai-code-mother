//根据后端请求生成前端请求和TS模型代码
export default {
  requestLibPath: "import request from '@/request'",
  schemaPath: 'http://localhost:8123/api/v3/api-docs',
  serversPath: './src',
  // 增加钩子，将 int64 强制转为 string
  hook: {
    customType: {
      // 将 integer/int64 映射为 string
      'integer/int64': 'string',
    },
  },
};
