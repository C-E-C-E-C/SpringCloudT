import { ElMessage } from 'element-plus';

/** 全局统一气泡提示（替代 alert），与设计主题一致 */
export function toastSuccess(message: string) {
  ElMessage.success({
    message,
    duration: 2400,
    showClose: true,
    grouping: true
  });
}

export function toastError(message: string) {
  ElMessage.error({
    message,
    duration: 4200,
    showClose: true,
    grouping: true
  });
}

export function toastWarning(message: string) {
  ElMessage.warning({
    message,
    duration: 3400,
    showClose: true,
    grouping: true
  });
}

export function toastInfo(message: string) {
  ElMessage.info({ message, duration: 2600, showClose: true, grouping: true });
}
