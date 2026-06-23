<template>
	<div class="mall-page layout-padding">
		<div class="mall-panel layout-padding-auto layout-padding-view">
			<div class="page-head">
				<div>
					<h2>处方审核页</h2>
					<p>基于智能识别风险结果，处理待审核中药订单。</p>
				</div>
				<el-button type="primary" class="theme-btn" @click="fetchOrders">刷新列表</el-button>
			</div>

			<el-table :data="orders" v-loading="loading" style="width: 100%">
				<el-table-column type="expand">
					<template #default="scope">
						<div class="expand-box">
							<div class="expand-title">订单药品明细</div>
							<div class="drug-list">
								<div v-for="item in scope.row.items" :key="item.id" class="drug-item">
									<div>
										<div class="drug-name">{{ item.productName }}</div>
										<div class="muted-line">{{ item.spec }} · 数量 x{{ item.quantity }} · 货位 {{ item.locationCode }}</div>
									</div>
									<div class="muted-line">禁忌：{{ item.taboo }}</div>
								</div>
							</div>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="orderNo" label="订单号" min-width="180" />
				<el-table-column prop="username" label="用户" width="100" align="center" />
				<el-table-column prop="receiverName" label="收货人" width="110" align="center" />
				<el-table-column prop="riskLevel" label="风险级别" width="110" align="center">
					<template #default="scope">
						<el-tag :type="riskTypeMap[scope.row.riskLevel] || 'success'">{{ scope.row.riskLevel }}风险</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="riskSummary" label="智能识别风险" min-width="320" show-overflow-tooltip />
				<el-table-column prop="status" label="状态" width="100" align="center">
					<template #default="scope">
						<el-tag :type="scope.row.status === '已拒绝' ? 'danger' : 'warning'">{{ scope.row.status }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="下单时间" width="180" align="center" />
				<el-table-column label="操作" width="320" fixed="right">
					<template #default="scope">
						<el-button size="small" type="primary" plain @click="analyzeRisk(scope.row)">智能识别风险</el-button>
						<el-button size="small" type="success" :disabled="scope.row.status !== '待审核'" @click="handleApprove(scope.row)">
							通过
						</el-button>
						<el-button size="small" type="danger" :disabled="scope.row.status !== '待审核'" @click="openRejectDialog(scope.row)">
							拒绝
						</el-button>
					</template>
				</el-table-column>
			</el-table>
		</div>

		<!-- 智能识别风险结果 -->
		<el-dialog v-model="riskDialog.visible" title="智能识别风险" width="540px">
			<div class="risk-sub" v-if="riskDialog.orderNo">订单号：{{ riskDialog.orderNo }}</div>
			<div v-loading="riskDialog.loading" class="risk-result" v-html="riskDialog.html"></div>
			<template #footer>
				<el-button @click="riskDialog.visible = false">关闭</el-button>
			</template>
		</el-dialog>

		<el-dialog v-model="rejectDialog.visible" title="拒绝订单" width="420px">
			<el-input
				v-model="rejectDialog.reason"
				type="textarea"
				:rows="4"
				placeholder="请输入拒绝原因，例如孕妇慎用、信息不完整等"
			/>
			<template #footer>
				<el-button @click="rejectDialog.visible = false">取消</el-button>
				<el-button type="danger" @click="submitReject">确认拒绝</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script setup lang="ts" name="orderReview">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { marked } from 'marked';
import { useMallApi } from '/@/api/mall/index';

const mallApi = useMallApi();
const loading = ref(false);
const orders = ref<any[]>([]);
const riskTypeMap: Record<string, 'success' | 'warning' | 'danger' | 'info'> = {
	低: 'success',
	中: 'warning',
	高: 'danger',
};

const rejectDialog = reactive({
	visible: false,
	orderId: 0,
	reason: '',
});

// 智能识别风险（复用「智能助手」AI 设置里保存的服务地址/模型/密钥）
const DEFAULT_BASE_URL = 'https://spark-api-open.xf-yun.com/v1/chat/completions';
const DEFAULT_MODEL = 'generalv3';
const RISK_PROMPT =
	'你是专业中药师，请针对用户提供的同购中药材，分析配伍禁忌、用药风险与注意事项，并给出简明用药建议。回答控制在 150 字以内，先给风险等级（低/中/高），再用要点列出，可用 Markdown。';

const riskDialog = reactive({
	visible: false,
	loading: false,
	orderNo: '',
	html: '',
});

// 读取 AI 配置
const getAiConfig = () => ({
	baseUrl: localStorage.getItem('aiBaseUrl') || DEFAULT_BASE_URL,
	model: localStorage.getItem('aiModel') || DEFAULT_MODEL,
	apiKey: localStorage.getItem('aiApiKey') || '',
});

// 对单个订单的药品做实时风险分析
const analyzeRisk = async (row: any) => {
	const names = (row.items || []).map((i: any) => i.productName).filter(Boolean);
	if (!names.length) {
		ElMessage.warning('该订单暂无药品信息');
		return;
	}
	const cfg = getAiConfig();
	if (!cfg.apiKey) {
		ElMessage.warning('请先在「智能助手」右上角的 AI 设置中配置密钥');
		return;
	}
	riskDialog.visible = true;
	riskDialog.loading = true;
	riskDialog.orderNo = row.orderNo || '';
	riskDialog.html = '';
	try {
		const response = await fetch(cfg.baseUrl, {
			method: 'POST',
			headers: { Authorization: `Bearer ${cfg.apiKey}`, 'Content-Type': 'application/json' },
			body: JSON.stringify({
				model: cfg.model,
				messages: [
					{ role: 'system', content: RISK_PROMPT },
					{ role: 'user', content: `请分析以下中药材同时服用的配伍禁忌、用药风险与注意事项：${names.join('、')}。` },
				],
				temperature: 0.7,
				max_tokens: 1024,
				stream: false,
			}),
		});
		if (!response.ok) {
			riskDialog.html = '<p>分析失败：AI 服务返回 ' + response.status + '，请检查 AI 设置。</p>';
			return;
		}
		const data = await response.json();
		const reply = data.choices?.[0]?.message?.content || '未获取到分析结果';
		riskDialog.html = marked(reply);
	} catch (error) {
		console.error(error);
		riskDialog.html = '<p>分析失败，请稍后重试或检查网络与 AI 配置。</p>';
	} finally {
		riskDialog.loading = false;
	}
};

const fetchOrders = async () => {
	loading.value = true;
	try {
		const res = await mallApi.getReviewOrders();
		orders.value = res.data || [];
	} catch (error) {
		console.error(error);
	} finally {
		loading.value = false;
	}
};

const handleApprove = async (row: any) => {
	const res = await mallApi.reviewOrder({
		orderId: row.id,
		approved: true,
		rejectReason: '',
	});
	if (res.code === '0' || res.code === 0) {
		ElMessage.success('审核通过，已进入待发货');
		fetchOrders();
	}
};

const openRejectDialog = (row: any) => {
	rejectDialog.visible = true;
	rejectDialog.orderId = row.id;
	rejectDialog.reason = row.rejectReason || '';
};

const submitReject = async () => {
	if (!rejectDialog.reason.trim()) {
		ElMessage.warning('请填写拒绝原因');
		return;
	}
	const res = await mallApi.reviewOrder({
		orderId: rejectDialog.orderId,
		approved: false,
		rejectReason: rejectDialog.reason,
	});
	if (res.code === '0' || res.code === 0) {
		ElMessage.success('订单已拒绝');
		rejectDialog.visible = false;
		rejectDialog.reason = '';
		fetchOrders();
	}
};

onMounted(() => {
	fetchOrders();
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
		margin-bottom: 18px;

		h2 {
			margin: 0 0 8px;
			font-size: 22px;
			color: #234b29;
		}

		p {
			margin: 0;
			color: #74806d;
		}
	}

	.expand-box {
		padding: 8px 18px 18px;
	}

	.expand-title {
		font-size: 15px;
		font-weight: 700;
		margin-bottom: 12px;
		color: #234b29;
	}

	.drug-list {
		display: grid;
		grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
		gap: 12px;
	}

	.drug-item {
		padding: 14px 16px;
		border-radius: 14px;
		background: #f7faf5;
		border: 1px solid #e3ede1;
	}

	.drug-name {
		font-size: 15px;
		font-weight: 700;
		margin-bottom: 8px;
	}

	.muted-line {
		font-size: 13px;
		line-height: 1.6;
		color: #6d7868;
	}
}

.theme-btn {
	background: #4caf50;
	border-color: #4caf50;

	&:hover {
		background: #2e7d32;
		border-color: #2e7d32;
	}
}

.risk-sub {
	font-size: 13px;
	color: #8a7a66;
	margin-bottom: 12px;
}

.risk-result {
	min-height: 80px;
	line-height: 1.75;
	color: #43382c;
	font-size: 14px;

	:deep(p) {
		margin: 6px 0;
	}

	:deep(ul),
	:deep(ol) {
		padding-left: 20px;
		margin: 6px 0;
	}
}
</style>
