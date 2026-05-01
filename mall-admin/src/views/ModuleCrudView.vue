<template>
  <div class="module-page">
    <el-card>
    <template #header>
      <div class="toolbar">
        <strong>{{ currentModule?.name || '模块管理' }}</strong>
        <div class="actions">
          <el-button @click="columnVisible = true">字段排序</el-button>
          <el-button type="primary" @click="openCreate">新增</el-button>
          <el-button @click="fetchList">刷新</el-button>
        </div>
      </div>
    </template>

    <div class="table-wrap">
      <el-table
        :data="records"
        stripe
        v-loading="loading"
        table-layout="fixed"
        :style="{ minWidth: `${Math.max(displayColumns.length * 150 + 260, 960)}px` }"
      >
        <el-table-column
          v-for="column in displayColumns"
          :key="column"
          :prop="column"
          :label="toFieldLabel(column)"
          width="150"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <el-image
              v-if="isImageField(column) && getImageSrc(row[column])"
              :src="getImageSrc(row[column])!"
              fit="cover"
              class="table-image"
              :preview-src-list="[getImageSrc(row[column])!]"
              preview-teleported
            />
            <span v-else>{{ formatColumnValue(column, row[column]) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="openDetail(row)">详情</el-button>
            <el-button text type="warning" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        background
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="onPageSizeChange"
        @current-change="fetchList"
      />
    </div>
    </el-card>
  </div>

  <el-dialog v-model="columnVisible" title="字段拖拽排序" width="560px">
    <div class="column-tip">拖动字段可调整表格列顺序，松开后立即生效。</div>
    <div class="column-sort-list">
      <div
        v-for="field in columnOrder"
        :key="field"
        class="column-item"
        draggable="true"
        @dragstart="onDragStart(field)"
        @dragover.prevent
        @drop="onDrop(field)"
      >
        <span class="drag-icon">☰</span>
        <span>{{ toFieldLabel(field) }}</span>
      </div>
    </div>
  </el-dialog>

  <el-dialog
    v-model="detailVisible"
    title="详情"
    width="680px"
    class="detail-dialog"
  >
    <el-descriptions :column="2" border>
      <el-descriptions-item
        v-for="field in detailFields"
        :key="field"
        :label="toFieldLabel(field)"
      >
        <el-image
          v-if="isImageField(field) && getImageSrc(detailData[field])"
          :src="getImageSrc(detailData[field])!"
          fit="cover"
          class="detail-image"
          :preview-src-list="[getImageSrc(detailData[field])!]"
          preview-teleported
        />
        <span v-else>{{ formatColumnValue(field, detailData[field]) }}</span>
      </el-descriptions-item>
    </el-descriptions>
  </el-dialog>

  <el-dialog v-model="editorVisible" :title="editorTitle" width="680px">
    <el-form label-width="110px">
      <el-row :gutter="16">
        <el-col
          v-for="field in editorFields"
          :key="field"
          :span="getFormItemSpan(field)"
        >
          <el-form-item :label="toFieldLabel(field)">
            <el-select
              v-if="getFieldType(field) === 'enum-order-status'"
              v-model="formData[field]"
              style="width: 100%"
            >
              <el-option label="待支付" :value="0" />
              <el-option label="待发货" :value="1" />
              <el-option label="待收货" :value="2" />
              <el-option label="已完成" :value="3" />
              <el-option label="已关闭" :value="4" />
            </el-select>
            <el-select
              v-else-if="getFieldType(field) === 'enum-order-pay-type'"
              v-model="formData[field]"
              style="width: 100%"
            >
              <el-option label="微信" :value="1" />
              <el-option label="支付宝" :value="2" />
            </el-select>
            <el-select
              v-else-if="getFieldType(field) === 'enum-product-status'"
              v-model="formData[field]"
              style="width: 100%"
            >
              <el-option label="已下架" :value="0" />
              <el-option label="已上架" :value="1" />
            </el-select>
            <el-select
              v-else-if="getFieldType(field) === 'enum-status'"
              v-model="formData[field]"
              style="width: 100%"
            >
              <el-option label="禁用/否" :value="0" />
              <el-option label="启用/是" :value="1" />
            </el-select>
            <el-select
              v-else-if="getFieldType(field) === 'enum-product-category'"
              v-model="formData[field]"
              style="width: 100%"
              clearable
              filterable
              placeholder="请选择分类"
            >
              <el-option
                v-for="opt in productCategorySelectOptions"
                :key="`c-${opt.value}`"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
            <el-select
              v-else-if="getFieldType(field) === 'enum-farmer-id'"
              v-model="formData[field]"
              style="width: 100%"
              clearable
              filterable
              placeholder="请选择商家/农户"
            >
              <el-option
                v-for="opt in farmerIdSelectOptions"
                :key="`f-${opt.value}`"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
            <el-select
              v-else-if="getFieldType(field) === 'enum-gender'"
              v-model="formData[field]"
              style="width: 100%"
            >
              <el-option label="未知" :value="0" />
              <el-option label="男" :value="1" />
              <el-option label="女" :value="2" />
            </el-select>
            <el-input-number
              v-else-if="getFieldType(field) === 'number'"
              v-model="formData[field]"
              :controls="false"
              style="width: 100%"
            />
            <el-date-picker
              v-else-if="getFieldType(field) === 'datetime'"
              v-model="formData[field]"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
            />
            <el-input
              v-else-if="getFieldType(field) === 'textarea'"
              v-model="formData[field]"
              type="textarea"
              :rows="3"
            />
            <div
              v-else-if="isImageField(field) && getFieldType(field) !== 'textarea'"
              class="image-field-editor"
            >
              <div
                v-loading="imageUploadingField === field"
                class="image-field-upload-wrap"
              >
                <el-upload
                  class="image-field-upload"
                  :show-file-list="false"
                  accept="image/*"
                  :http-request="makeImageRequest(field)"
                  :before-upload="beforeImageUpload"
                >
                  <div v-if="getImageSrc(formData[field])" class="form-upload-preview-wrap">
                    <el-image
                      :src="getImageSrc(formData[field])!"
                      fit="cover"
                      class="form-upload-preview"
                      :preview-src-list="[getImageSrc(formData[field])!]"
                      preview-teleported
                    />
                    <span class="form-upload-hint">点击可重新上传</span>
                  </div>
                  <div v-else class="form-upload-empty" tabindex="0">
                    <el-icon :size="28" class="form-upload-icon"><Plus /></el-icon>
                    <span>点击上传</span>
                  </div>
                </el-upload>
                <el-button
                  v-if="getImageSrc(formData[field])"
                  @click="clearImageField(field)"
                >
                  清除
                </el-button>
              </div>
              <el-input
                v-model="formData[field]"
                class="image-field-url"
                clearable
                placeholder="上传后自动填入地址，也可直接粘贴 https 图片地址"
              />
            </div>
            <div v-else>
              <el-input v-model="formData[field]" />
            </div>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="editorVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitLoading" @click="submitEditor">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { UploadRequestOptions, UploadProps } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { adminApi } from '../api';
import { moduleConfigMap } from '../config/modules';

type RowData = Record<string, unknown>;

const route = useRoute();

const currentModule = computed(() => {
  const moduleKey = route.params.moduleKey as string | undefined;
  return moduleKey ? moduleConfigMap[moduleKey] : undefined;
});

const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const loading = ref(false);
const records = ref<RowData[]>([]);
const columnVisible = ref(false);
const columnOrder = ref<string[]>([]);
const draggingField = ref('');

const detailVisible = ref(false);
const detailData = ref<RowData>({});

const editorVisible = ref(false);
const formData = ref<RowData>({});
const editorMode = ref<'create' | 'edit'>('create');
const submitLoading = ref(false);
const imageUploadingField = ref<string | null>(null);

const editorTitle = computed(() => (editorMode.value === 'create' ? '新增' : '编辑'));

const displayColumns = computed(() => {
  const first = records.value[0];
  if (!first) {
    return ['id'];
  }
  const allKeys = Object.keys(first);
  const orderedExisting = columnOrder.value.filter((field) => allKeys.includes(field));
  const appended = allKeys.filter((field) => !orderedExisting.includes(field));
  return [...orderedExisting, ...appended];
});

const detailFields = computed(() => Object.keys(detailData.value || {}));

const editorFields = computed(() => {
  const idField = currentModule.value?.idField || 'id';
  return Object.keys(formData.value).filter(field => {
    if (editorMode.value === 'create' && field === idField) {
      return false;
    }
    return true;
  });
});

const fieldLabelMap: Record<string, string> = {
  id: 'ID',
  userId: '用户ID',
  username: '用户名',
  password: '密码',
  nickname: '昵称',
  avatar: '头像',
  phone: '手机号',
  email: '邮箱',
  gender: '性别',
  signature: '个性签名',
  role: '角色',
  status: '状态',
  registerTime: '注册时间',
  updateTime: '更新时间',
  createTime: '创建时间',
  name: '名称',
  title: '标题',
  categoryId: '分类ID',
  price: '价格',
  marketPrice: '市场价',
  stock: '库存',
  detail: '详情',
  orderNo: '订单号',
  payType: '支付方式',
  payStatus: '支付状态',
  selected: '是否勾选',
  imageUrl: '图片地址',
  mainImage: '主图',
  sliderImages: '轮播图',
  farmerId: '商家/农户',
  sort: '排序',
  parentId: '父级ID'
};

const numericKeySet = new Set([
  'id',
  'userId',
  'farmerId',
  'gender',
  'status',
  'categoryId',
  'stock',
  'price',
  'marketPrice',
  'sort',
  'parentId',
  'payType',
  'payStatus',
  'selected'
]);

const toFieldLabel = (field: string) => {
  if (field === 'categoryId' && currentModule.value?.key === 'product') {
    return '分类';
  }
  if (field === 'farmerId' && currentModule.value?.key === 'product') {
    return '商家/农户';
  }
  return fieldLabelMap[field] || field;
};

const getFieldType = (field: string) => {
  const m = currentModule.value?.key;
  if (m === 'order' && field === 'status') {
    return 'enum-order-status';
  }
  if (m === 'order' && field === 'payType') {
    return 'enum-order-pay-type';
  }
  if (m === 'product' && field === 'categoryId') {
    return 'enum-product-category';
  }
  if (m === 'product' && field === 'farmerId') {
    return 'enum-farmer-id';
  }
  if (m === 'product' && field === 'status') {
    return 'enum-product-status';
  }
  if (field === 'status' || field === 'payStatus' || field === 'selected') {
    return 'enum-status';
  }
  if (field === 'gender') {
    return 'enum-gender';
  }
  if (field.toLowerCase().includes('time')) {
    return 'datetime';
  }
  if (field === 'detail' || field === 'signature' || field === 'sliderImages') {
    return 'textarea';
  }
  const value = formData.value[field];
  if (typeof value === 'number' || numericKeySet.has(field)) {
    return 'number';
  }
  return 'text';
};

const formatDisplay = (value: unknown) => {
  if (value === null || value === undefined || value === '') {
    return '-';
  }
  return String(value);
};

const productCategoryNameById = ref<Record<string, string>>({});
const userInfoNameById = ref<Record<string, string>>({});
const farmerIdSelectOptions = ref<{ value: number; label: string }[]>([]);

const productCategorySelectOptions = computed(() =>
  Object.entries(productCategoryNameById.value)
    .map(([id, name]) => ({ value: Number(id), label: name }))
    .filter((o) => !Number.isNaN(o.value))
    .sort((a, b) => a.value - b.value)
);

const loadUserInfoMapForProduct = async () => {
  if (currentModule.value?.key !== 'product') {
    return;
  }
  try {
    const res = (await adminApi.page('/user-info', {
      pageNum: 1,
      pageSize: 200
    })) as {
      data?: {
        records?: { id?: number; nickname?: string; username?: string; phone?: string }[];
      };
    };
    const byId: Record<string, string> = {};
    const opts: { value: number; label: string }[] = [];
    for (const u of res.data?.records || []) {
      if (u.id == null) {
        continue;
      }
      const name =
        (u.nickname && String(u.nickname).trim()) ||
        (u.username && String(u.username).trim()) ||
        (u.phone && String(u.phone).trim()) ||
        '未命名';
      byId[String(u.id)] = name;
      opts.push({ value: Number(u.id), label: name });
    }
    userInfoNameById.value = byId;
    opts.sort((a, b) => a.label.localeCompare(b.label, 'zh-Hans'));
    farmerIdSelectOptions.value = opts;
  } catch {
    /* 忽略 */
  }
};

const loadProductCategoryNameMap = async () => {
  if (currentModule.value?.key !== 'product') {
    return;
  }
  try {
    const res = (await adminApi.page('/product-category', {
      pageNum: 1,
      pageSize: 200
    })) as { data?: { records?: { id?: number; name?: string }[] } };
    const byId: Record<string, string> = {};
    for (const r of res.data?.records || []) {
      if (r.id != null && r.name != null) {
        byId[String(r.id)] = r.name;
      }
    }
    productCategoryNameById.value = byId;
  } catch {
    /* 分类接口失败时仍用 ID 占位 */
  }
};

const formatColumnValue = (column: string, value: unknown) => {
  if (value === null || value === undefined || value === '') {
    return '-';
  }
  const mKey = currentModule.value?.key;
  if (column === 'categoryId' && mKey === 'product') {
    const k = String(value);
    return productCategoryNameById.value[k] ?? k;
  }
  if (column === 'farmerId' && mKey === 'product') {
    const k = String(value);
    return userInfoNameById.value[k] ?? k;
  }
  if (column === 'status') {
    if (mKey === 'product') {
      if (value === 1 || value === '1') {
        return '已上架';
      }
      if (value === 0 || value === '0') {
        return '已下架';
      }
    } else if (mKey === 'order') {
      const s = Number(value);
      if (s === 0) {
        return '待支付';
      }
      if (s === 1) {
        return '待发货';
      }
      if (s === 2) {
        return '待收货';
      }
      if (s === 3) {
        return '已完成';
      }
      if (s === 4) {
        return '已关闭';
      }
    } else if (
      mKey === 'user-info' ||
      mKey === 'user-address' ||
      mKey === 'product-category' ||
      mKey === 'product-sub-image'
    ) {
      if (value === 1 || value === '1') {
        return '启用';
      }
      if (value === 0 || value === '0') {
        return '禁用';
      }
    }
  }
  if (column === 'payType' && mKey === 'order') {
    if (value === 1 || value === '1') {
      return '微信';
    }
    if (value === 2 || value === '2') {
      return '支付宝';
    }
  }
  if (column === 'gender' && mKey === 'user-info') {
    if (value === 0 || value === '0') {
      return '未知';
    }
    if (value === 1 || value === '1') {
      return '男';
    }
    if (value === 2 || value === '2') {
      return '女';
    }
  }
  return formatDisplay(value);
};

const isImageField = (field: string) => {
  const lower = field.toLowerCase();
  return lower.includes('image') || lower.includes('avatar');
};

const getImageSrc = (value: unknown) => {
  if (typeof value !== 'string') {
    return '';
  }
  const first = value.split(',')[0]?.trim();
  if (!first) {
    return '';
  }
  if (first.startsWith('//')) {
    return `https:${first}`;
  }
  if (/^https?:\/\//.test(first)) {
    return first;
  }
  if (first.startsWith('/')) {
    return first;
  }
  return '';
};

const handleImageUpload = async (options: UploadRequestOptions, field: string) => {
  const { file, onError, onSuccess } = options;
  imageUploadingField.value = field;
  try {
    const res = (await adminApi.uploadSingle(file as File)) as { data?: { url?: string } };
    const url = res.data?.url;
    if (!url) {
      throw new Error('上传未返回图片地址');
    }
    formData.value[field] = url;
    onSuccess(url);
    ElMessage.success('上传成功');
  } catch (e: unknown) {
    onError(
      (e instanceof Error
        ? e
        : new Error(typeof e === 'string' ? e : '上传失败')) as Parameters<UploadRequestOptions['onError']>[0]
    );
    const message = e instanceof Error ? e.message : '上传失败';
    ElMessage.error(message);
  } finally {
    imageUploadingField.value = null;
  }
};

const beforeImageUpload: UploadProps['beforeUpload'] = (rawFile) => {
  if (!rawFile.type.startsWith('image/')) {
    ElMessage.error('请上传图片文件');
    return false;
  }
  const max = 5 * 1024 * 1024;
  if (rawFile.size > max) {
    ElMessage.error('图片需小于 5MB');
    return false;
  }
  return true;
};

const clearImageField = (field: string) => {
  formData.value[field] = '';
};

const makeImageRequest = (field: string) => (options: UploadRequestOptions) =>
  handleImageUpload(options, field);

const getFormItemSpan = (field: string) => {
  if (getFieldType(field) === 'textarea') {
    return 24;
  }
  return editorFields.value.length > 8 ? 12 : 24;
};

const syncColumnOrder = (rows: RowData[]) => {
  const first = rows[0];
  if (!first) {
    columnOrder.value = [];
    return;
  }
  const keys = Object.keys(first);
  const existing = columnOrder.value.filter((field) => keys.includes(field));
  const append = keys.filter((field) => !existing.includes(field));
  columnOrder.value = [...existing, ...append];
};

const onDragStart = (field: string) => {
  draggingField.value = field;
};

const onDrop = (targetField: string) => {
  const sourceField = draggingField.value;
  draggingField.value = '';
  if (!sourceField || sourceField === targetField) {
    return;
  }
  const next = [...columnOrder.value];
  const sourceIndex = next.indexOf(sourceField);
  const targetIndex = next.indexOf(targetField);
  if (sourceIndex < 0 || targetIndex < 0) {
    return;
  }
  next.splice(sourceIndex, 1);
  next.splice(targetIndex, 0, sourceField);
  columnOrder.value = next;
};

const resolveId = (row: RowData) => {
  if (!currentModule.value) {
    return undefined;
  }
  const idField = currentModule.value.idField || 'id';
  return row[idField] as string | number | undefined;
};

type PageBlock = { records?: RowData[]; list?: RowData[]; total?: number };

const extractPageBlock = (res: unknown): { records: RowData[]; total: number } => {
  const r = res as { data?: PageBlock };
  const p = r?.data;
  if (!p || typeof p !== 'object') {
    return { records: [], total: 0 };
  }
  const rec = p.records ?? p.list ?? [];
  return {
    records: rec,
    total: typeof p.total === 'number' ? p.total : 0
  };
};

/** 商品列表配套：分类名、用户/农户名（仅在进入「商品管理」时拉取，不随翻页重复请求） */
const loadProductModuleAux = async () => {
  await Promise.all([loadProductCategoryNameMap(), loadUserInfoMapForProduct()]);
};

const onPageSizeChange = () => {
  pageNum.value = 1;
  void fetchList();
};

const fetchList = async () => {
  if (!currentModule.value) {
    records.value = [];
    total.value = 0;
    return;
  }
  loading.value = true;
  try {
    const res = await adminApi.page(currentModule.value.basePath, {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    });
    const { records: rec, total: tot } = extractPageBlock(res);
    records.value = rec;
    total.value = tot;
    syncColumnOrder(records.value);
  } catch (error: unknown) {
    const message = error instanceof Error ? error.message : '获取列表失败';
    ElMessage.error(message);
  } finally {
    loading.value = false;
  }
};

const openDetail = async (row: RowData) => {
  if (!currentModule.value) {
    return;
  }
  if (currentModule.value.key === 'product') {
    await loadProductModuleAux();
  }
  const id = resolveId(row);
  if (id === undefined || id === null) {
    detailData.value = { ...row };
    detailVisible.value = true;
    return;
  }
  try {
    const res = await adminApi.detail(currentModule.value.basePath, id);
    detailData.value = (res.data || {}) as RowData;
    detailVisible.value = true;
  } catch (error: unknown) {
    const message = error instanceof Error ? error.message : '获取详情失败';
    ElMessage.error(message);
  }
};

const openCreate = async () => {
  if (currentModule.value?.key === 'product') {
    await loadProductModuleAux();
  }
  editorMode.value = 'create';
  const first = records.value[0] || {};
  const defaults: RowData = {};
  Object.keys(first).forEach((key) => {
    if (key !== (currentModule.value?.idField || 'id')) {
      defaults[key] = null;
    }
  });
  formData.value = defaults;
  editorVisible.value = true;
};

const openEdit = async (row: RowData) => {
  if (currentModule.value?.key === 'product') {
    await loadProductModuleAux();
  }
  editorMode.value = 'edit';
  formData.value = { ...row };
  if (currentModule.value?.key === 'product') {
    const fd = formData.value;
    if (fd.categoryId != null && fd.categoryId !== '') {
      fd.categoryId = Number(fd.categoryId);
    }
    if (fd.farmerId != null && fd.farmerId !== '') {
      fd.farmerId = Number(fd.farmerId);
    }
    if (fd.status != null && fd.status !== '') {
      fd.status = Number(fd.status);
    }
  }
  if (currentModule.value?.key === 'order') {
    const fd = formData.value;
    if (fd.status != null && fd.status !== '') {
      fd.status = Number(fd.status);
    }
    if (fd.payType != null && fd.payType !== '') {
      fd.payType = Number(fd.payType);
    }
  }
  editorVisible.value = true;
};

const submitEditor = async () => {
  if (!currentModule.value) {
    return;
  }
  const payload: Record<string, unknown> = {};
  Object.keys(formData.value).forEach((key) => {
    const raw = formData.value[key];
    if (raw === '' || raw === undefined) {
      payload[key] = null;
      return;
    }
    if (numericKeySet.has(key) && raw !== null) {
      payload[key] = Number(raw);
      return;
    }
    payload[key] = raw;
  });

  submitLoading.value = true;
  try {
    if (editorMode.value === 'create') {
      await adminApi.create(currentModule.value.basePath, payload);
      ElMessage.success('新增成功');
    } else {
      await adminApi.update(currentModule.value.basePath, payload);
      ElMessage.success('更新成功');
    }
    editorVisible.value = false;
    fetchList();
  } catch (error: unknown) {
    const message = error instanceof Error ? error.message : '提交失败';
    ElMessage.error(message);
  } finally {
    submitLoading.value = false;
  }
};

const handleDelete = async (row: RowData) => {
  if (!currentModule.value) {
    return;
  }
  const id = resolveId(row);
  if (id === undefined || id === null) {
    ElMessage.error('缺少 ID，无法删除');
    return;
  }
  try {
    await ElMessageBox.confirm('确认删除该记录吗？', '提示', { type: 'warning' });
    await adminApi.remove(currentModule.value.basePath, id);
    ElMessage.success('删除成功');
    fetchList();
  } catch (error: unknown) {
    if (error && typeof error === 'object' && 'message' in error) {
      const message = (error as { message?: string }).message;
      if (message && !message.includes('cancel')) {
        ElMessage.error(message);
      }
    }
  }
};

watch(
  () => route.params.moduleKey,
  async (key) => {
    pageNum.value = 1;
    if (key === 'product') {
      await loadProductModuleAux();
    }
    await fetchList();
  }
);

onMounted(async () => {
  if (currentModule.value?.key === 'product') {
    await loadProductModuleAux();
  }
  await fetchList();
});
</script>

<style scoped>
/* 详情弹窗：去掉 body 默认 16px 内边距，避免表格外一圈「白边」 */
.detail-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.module-page {
  width: 100%;
  min-width: 0;
  max-width: 100%;
  overflow-x: hidden;
}

.actions {
  display: flex;
  gap: 8px;
}

.table-wrap {
  width: 100%;
  max-width: 100%;
  overflow-x: auto;
  overscroll-behavior-x: contain;
}

.pagination {
  display: flex;
  flex: 0 0 auto;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 16px;
  padding: 0 4px 8px;
}

.column-tip {
  color: #64748b;
  margin-bottom: 10px;
}

.column-sort-list {
  max-height: 420px;
  overflow: auto;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
}

.column-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-bottom: 1px solid #f1f5f9;
  background: #fff;
  cursor: move;
}

.column-item:last-child {
  border-bottom: none;
}

.column-item:hover {
  background: #f8fafc;
}

.drag-icon {
  color: #94a3b8;
}

.table-image {
  width: 44px;
  height: 44px;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
}

.detail-image {
  width: 88px;
  height: 88px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
}

.image-field-editor {
  width: 100%;
}

.image-field-upload-wrap {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  min-height: 32px;
  margin-bottom: 8px;
}

.image-field-upload :deep(.el-upload) {
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  transition: border-color 0.2s;
}

.image-field-upload :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

.form-upload-preview-wrap {
  position: relative;
  display: block;
  width: 120px;
  height: 120px;
}

.form-upload-preview {
  display: block;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
}

.form-upload-hint {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  font-size: 12px;
  line-height: 1.2;
  padding: 4px 6px;
  text-align: center;
  color: #fff;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.5));
  border-radius: 0 0 8px 8px;
  pointer-events: none;
}

.form-upload-empty {
  display: flex;
  width: 120px;
  height: 120px;
  box-sizing: border-box;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #909399;
  font-size: 12px;
  background: #fafafa;
  border-radius: 8px;
}

.form-upload-icon {
  color: #c0c4cc;
}

.image-field-url {
  width: 100%;
}

@media (max-width: 900px) {
  .table-wrap {
    max-width: 100%;
  }
}
</style>
