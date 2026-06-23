<template>
	<div class="mall-page layout-padding">
		<div class="mall-panel layout-padding-auto layout-padding-view">
			<div class="page-head">
				<div>
					<h2>药品管理</h2>
					<p>维护药品基础信息后，小程序首页、搜索结果和下单流程会直接读取这里的真实数据。</p>
				</div>
				<el-button type="success" class="success-btn" @click="openCreate">新增药品</el-button>
			</div>

			<div class="toolbar">
				<el-input v-model="query.keyword" clearable placeholder="搜索药名 / 别名 / 检测名 / 症状" @keyup.enter="fetchProducts" />
				<el-select v-model="query.category" clearable placeholder="全部分类">
					<el-option v-for="item in categories" :key="item" :label="item" :value="item" />
				</el-select>
				<el-select v-model="query.featured" clearable placeholder="推荐状态">
					<el-option label="推荐药品" value="1" />
					<el-option label="普通药品" value="0" />
				</el-select>
				<el-button type="primary" class="theme-btn" @click="fetchProducts">查询</el-button>
				<el-button @click="resetQuery">重置</el-button>
			</div>

			<el-table :data="products" v-loading="loading" style="width: 100%">
				<el-table-column prop="id" label="ID" width="70" align="center" />
				<el-table-column label="封面" width="96" align="center">
					<template #default="scope">
						<el-image v-if="scope.row.cover" :src="scope.row.cover" fit="cover" class="cover-image" :preview-src-list="[scope.row.cover]" />
						<span v-else class="muted-text">未上传</span>
					</template>
				</el-table-column>
				<el-table-column prop="name" label="药品名" min-width="120" />
				<el-table-column prop="aliasName" label="别名" min-width="110" show-overflow-tooltip />
				<el-table-column prop="detectName" label="检测名" min-width="110" show-overflow-tooltip />
				<el-table-column prop="category" label="分类" min-width="110" />
				<el-table-column prop="spec" label="规格" min-width="110" />
				<el-table-column prop="price" label="价格" width="100" align="center" />
				<el-table-column prop="stock" label="库存" width="90" align="center" />
				<el-table-column prop="locationCode" label="货位" width="110" align="center" />
				<el-table-column label="推荐" width="90" align="center">
					<template #default="scope">
						<el-tag :type="scope.row.featured ? 'success' : 'info'">{{ scope.row.featured ? '是' : '否' }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="symptomTagsText" label="症状标签" min-width="180" show-overflow-tooltip />
				<el-table-column prop="taboo" label="禁忌" min-width="200" show-overflow-tooltip />
				<el-table-column prop="description" label="简介" min-width="240" show-overflow-tooltip />
				<el-table-column prop="createTime" label="创建时间" width="180" align="center" />
				<el-table-column label="操作" width="150" fixed="right" align="center">
					<template #default="scope">
						<el-button size="small" text type="primary" @click="openEdit(scope.row)">编辑</el-button>
						<el-button size="small" text type="danger" @click="handleDelete(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</el-table>

			<el-pagination
				class="mt15"
				background
				layout="total, sizes, prev, pager, next, jumper"
				:total="total"
				:page-sizes="[10, 20, 30]"
				v-model:current-page="query.pageNum"
				v-model:page-size="query.pageSize"
				@size-change="fetchProducts"
				@current-change="fetchProducts"
			/>
		</div>

		<el-dialog v-model="dialog.visible" :title="dialog.title" width="780px" destroy-on-close>
			<el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
				<el-row :gutter="18">
					<el-col :span="12">
						<el-form-item label="药品名" prop="name">
							<el-input v-model="form.name" placeholder="请输入药品名" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="别名">
							<el-input v-model="form.aliasName" placeholder="请输入别名" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="检测名" prop="detectName">
							<el-input v-model="form.detectName" placeholder="请输入检测识别名称" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="分类" prop="category">
							<el-input v-model="form.category" placeholder="请输入分类，如补益类" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="规格" prop="spec">
							<el-input v-model="form.spec" placeholder="请输入规格" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="货位">
							<el-input v-model="form.locationCode" placeholder="请输入货位编码" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="价格" prop="price">
							<el-input-number v-model="form.price" :min="0" :precision="2" :step="1" controls-position="right" class="full-width" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="库存" prop="stock">
							<el-input-number v-model="form.stock" :min="0" :step="1" controls-position="right" class="full-width" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="症状标签">
							<el-input v-model="form.symptomTagsText" placeholder="多个标签用英文逗号分隔，例如 咳嗽,失眠,气虚" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="禁忌">
							<el-input v-model="form.taboo" type="textarea" :rows="2" placeholder="请输入药品禁忌说明" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="简介">
							<el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入药品简介" />
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="封面">
							<div class="cover-upload">
								<el-upload :action="runtimeConfig.uploadUrl" :show-file-list="false" :on-success="handleUploadSuccess">
									<el-button type="primary" plain>上传封面</el-button>
								</el-upload>
								<el-button v-if="form.cover" text type="danger" @click="form.cover = ''">移除封面</el-button>
								<el-image v-if="form.cover" :src="form.cover" fit="cover" class="cover-preview" :preview-src-list="[form.cover]" />
								<span v-else class="muted-text">未上传封面</span>
							</div>
						</el-form-item>
					</el-col>
					<el-col :span="24">
						<el-form-item label="首页推荐">
							<el-switch v-model="form.featured" :active-value="1" :inactive-value="0" />
						</el-form-item>
					</el-col>
				</el-row>
			</el-form>
			<template #footer>
				<el-button @click="dialog.visible = false">取消</el-button>
				<el-button type="primary" class="theme-btn" @click="submitForm">保存</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script setup lang="ts" name="medicineManage">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { FormInstance, FormRules, UploadProps } from 'element-plus';
import { useMallApi } from '/@/api/mall/index';
import { runtimeConfig } from '/@/utils/runtime';

const mallApi = useMallApi();
const loading = ref(false);
const products = ref<any[]>([]);
const categories = ref<string[]>([]);
const total = ref(0);
const formRef = ref<FormInstance>();

const query = reactive({
	keyword: '',
	category: '',
	featured: '',
	pageNum: 1,
	pageSize: 10,
});

const dialog = reactive({
	visible: false,
	title: '新增药品',
	editId: 0,
});

const createEmptyForm = () => ({
	name: '',
	aliasName: '',
	detectName: '',
	category: '',
	spec: '',
	price: 0,
	stock: 0,
	locationCode: '',
	taboo: '',
	symptomTagsText: '',
	cover: '',
	description: '',
	featured: 1,
});

const form = reactive(createEmptyForm());

const rules: FormRules = {
	name: [{ required: true, message: '请输入药品名', trigger: 'blur' }],
	detectName: [{ required: true, message: '请输入检测名', trigger: 'blur' }],
	category: [{ required: true, message: '请输入药品分类', trigger: 'blur' }],
	spec: [{ required: true, message: '请输入药品规格', trigger: 'blur' }],
	price: [{ required: true, message: '请输入药品价格', trigger: 'change' }],
	stock: [{ required: true, message: '请输入库存数量', trigger: 'change' }],
};

const fetchCategories = async () => {
	const res = await mallApi.getAdminCategories();
	categories.value = res.data || [];
};

const fetchProducts = async () => {
	loading.value = true;
	try {
		const params: Record<string, any> = {
			pageNum: query.pageNum,
			pageSize: query.pageSize,
			keyword: query.keyword,
			category: query.category,
		};
		if (query.featured !== '') {
			params.featured = Number(query.featured);
		}
		const res = await mallApi.getAdminProducts(params);
		const data = res.data || {};
		products.value = data.records || [];
		total.value = data.total || 0;
	} finally {
		loading.value = false;
	}
};

const resetQuery = () => {
	query.keyword = '';
	query.category = '';
	query.featured = '';
	query.pageNum = 1;
	query.pageSize = 10;
	fetchProducts();
};

const resetForm = () => {
	Object.assign(form, createEmptyForm());
	formRef.value?.clearValidate();
};

const openCreate = () => {
	resetForm();
	dialog.title = '新增药品';
	dialog.editId = 0;
	dialog.visible = true;
};

const openEdit = (row: any) => {
	resetForm();
	dialog.title = '编辑药品';
	dialog.editId = row.id;
	Object.assign(form, {
		name: row.name || '',
		aliasName: row.aliasName || '',
		detectName: row.detectName || '',
		category: row.category || '',
		spec: row.spec || '',
		price: Number(row.price || 0),
		stock: Number(row.stock || 0),
		locationCode: row.locationCode || '',
		taboo: row.taboo || '',
		symptomTagsText: row.symptomTagsText || '',
		cover: row.cover || '',
		description: row.description || '',
		featured: row.featured ? 1 : 0,
	});
	dialog.visible = true;
};

const handleUploadSuccess: UploadProps['onSuccess'] = (response: any) => {
	if (response.code === '0' || response.code === 0) {
		form.cover = response.data || '';
		ElMessage.success('封面上传成功');
		return;
	}
	ElMessage.error(response.msg || '封面上传失败');
};

const submitForm = async () => {
	if (!formRef.value) {
		return;
	}
	const valid = await formRef.value.validate().catch(() => false);
	if (!valid) {
		return;
	}
	const payload = {
		name: form.name,
		aliasName: form.aliasName,
		detectName: form.detectName,
		category: form.category,
		spec: form.spec,
		price: Number(form.price),
		stock: Number(form.stock),
		locationCode: form.locationCode,
		taboo: form.taboo,
		symptomTags: form.symptomTagsText,
		cover: form.cover,
		description: form.description,
		featured: form.featured,
	};
	const res = dialog.editId
		? await mallApi.updateAdminProduct(dialog.editId, payload)
		: await mallApi.createAdminProduct(payload);
	if (res.code === '0' || res.code === 0) {
		ElMessage.success(dialog.editId ? '药品信息已更新' : '药品已新增');
		dialog.visible = false;
		fetchProducts();
		fetchCategories();
	}
};

const handleDelete = async (row: any) => {
	try {
		await ElMessageBox.confirm(`确认删除药品“${row.name}”吗？`, '提示', {
			type: 'warning',
			confirmButtonText: '删除',
			cancelButtonText: '取消',
		});
		const res = await mallApi.deleteAdminProduct(row.id);
		if (res.code === '0' || res.code === 0) {
			ElMessage.success('药品已删除');
			if (products.value.length === 1 && query.pageNum > 1) {
				query.pageNum -= 1;
			}
			fetchProducts();
			fetchCategories();
		}
	} catch (error) {
		console.log(error);
	}
};

onMounted(() => {
	fetchCategories();
	fetchProducts();
});
</script>

<style scoped lang="scss">
.mall-page {
	.mall-panel {
		padding: 20px;
	}

	.page-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16px;
		margin-bottom: 18px;

		h2 {
			margin: 0 0 8px;
			font-size: 22px;
			color: #234b29;
		}

		p {
			margin: 0;
			color: #74806d;
			line-height: 1.6;
		}
	}

	.toolbar {
		display: grid;
		grid-template-columns: minmax(220px, 1.4fr) repeat(2, minmax(140px, 180px)) auto auto;
		gap: 12px;
		margin-bottom: 18px;
	}

	.cover-image {
		width: 54px;
		height: 54px;
		border-radius: 12px;
		border: 1px solid #e5eee3;
	}

	.cover-upload {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12px;
	}

	.cover-preview {
		width: 78px;
		height: 78px;
		border-radius: 14px;
		border: 1px solid #e5eee3;
	}

	.muted-text {
		color: #8a9385;
		font-size: 13px;
	}
}

.full-width {
	width: 100%;
}

.theme-btn {
	background: #4caf50;
	border-color: #4caf50;

	&:hover {
		background: #2e7d32;
		border-color: #2e7d32;
	}
}

.success-btn {
	background: #66bb6a;
	border-color: #66bb6a;

	&:hover {
		background: #43a047;
		border-color: #43a047;
	}
}

@media (max-width: 1200px) {
	.mall-page {
		.toolbar {
			grid-template-columns: repeat(2, minmax(160px, 1fr));
		}
	}
}

@media (max-width: 768px) {
	.mall-page {
		.page-head {
			flex-direction: column;
			align-items: flex-start;
		}

		.toolbar {
			grid-template-columns: 1fr;
		}
	}
}
</style>
