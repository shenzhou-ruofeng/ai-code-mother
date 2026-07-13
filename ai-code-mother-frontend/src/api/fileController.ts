// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** 此处后端没有提供注释 GET /file/cover/${param0} */
export async function getCover(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getCoverParams,
  options?: { [key: string]: any }
) {
  const { filename: param0, ...queryParams } = params
  return request<string>(`/file/cover/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** 此处后端没有提供注释 POST /file/upload */
export async function uploadFile(body: {}, options?: { [key: string]: any }) {
  return request<API.BaseResponseString>('/file/upload', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
