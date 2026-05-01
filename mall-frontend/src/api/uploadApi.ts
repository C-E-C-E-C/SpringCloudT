import { http, resultData } from './http';
import type { ApiResult } from './types';

export type UploadResult = { url: string; filename?: string; size?: number; objectName?: string };

export const uploadApi = {
  uploadImage(file: File) {
    const form = new FormData();
    form.append('file', file);
    return resultData<UploadResult>(http.post<ApiResult<UploadResult>>('/upload/single', form));
  }
};
