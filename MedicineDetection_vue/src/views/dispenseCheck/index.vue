<template>
	<div class="mall-page layout-padding">
		<div class="mall-panel layout-padding-auto layout-padding-view">
			<div class="page-head">
				<div>
					<h2>出药复核页</h2>
					<p>核对配货单与药盒是否一致，一致后录入物流单号并发货。</p>
				</div>
				<el-button type="primary" class="theme-btn" @click="fetchOrders">刷新待复核订单</el-button>
			</div>

			<el-table :data="orders" v-loading="loading" style="width: 100%">
				<el-table-column type="expand">
					<template #default="scope">
						<div class="expand-box">
							<div class="expand-title">待复核药品</div>
							<div class="drug-list">
								<div v-for="item in scope.row.items" :key="item.id" class="drug-item">
									<div class="drug-name">{{ item.productName }}</div>
									<div class="muted-line">{{ item.spec }} · 数量 x{{ item.quantity }} · 货位 {{ item.locationCode }}</div>
									<div class="muted-line">二维码：{{ item.qrCodeText }}</div>
								</div>
							</div>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="orderNo" label="订单号" min-width="180" />
				<el-table-column prop="receiverName" label="收货人" width="120" align="center" />
				<el-table-column prop="phone" label="电话" width="130" align="center" />
				<el-table-column prop="address" label="收货地址" min-width="220" show-overflow-tooltip />
				<el-table-column prop="unlockProgress" label="解锁准备" width="110" align="center" />
				<el-table-column label="复核结果" width="200" fixed="right">
					<template #default="scope">
						<el-button size="small" type="success" @click="openShipDialog(scope.row)">一致</el-button>
						<el-button size="small" type="danger" plain @click="handleMismatch()">不一致</el-button>
					</template>
				</el-table-column>
			</el-table>
		</div>

		<el-dialog v-model="shipDialog.visible" title="发货确认" width="420px">
			<el-input v-model="shipDialog.shippingNo" placeholder="请输入物流单号，例如 YD20260320001" />
			<div class="dialog-tip">确认后订单状态将改为“已发货”，用户收货后可扫码解锁药品状态。</div>
			<template #footer>
				<el-button @click="shipDialog.visible = false">取消</el-button>
				<el-button type="success" @click="submitShip">确认发货</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script setup lang="ts" name="dispenseCheck">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useMallApi } from '/@/api/mall/index';

const mallApi = useMallApi();
const loading = ref(false);
const orders = ref<any[]>([]);

const shipDialog = reactive({
	visible: false,
	orderId: 0,
	shippingNo: '',
});

const fetchOrders = async () => {
	loading.value = true;
	try {
		const res = await mallApi.getDispenseOrders();
		orders.value = res.data || [];
	} catch (error) {
		console.error(error);
	} finally {
		loading.value = false;
	}
};

const openShipDialog = (row: any) => {
	shipDialog.visible = true;
	shipDialog.orderId = row.id;
	shipDialog.shippingNo = row.shippingNo || '';
};

const submitShip = async () => {
	if (!shipDialog.shippingNo.trim()) {
		ElMessage.warning('请填写物流单号');
		return;
	}
	const res = await mallApi.verifyDispense({
		orderId: shipDialog.orderId,
		matched: true,
		shippingNo: shipDialog.shippingNo,
	});
	if (res.code === '0' || res.code === 0) {
		ElMessage.success('复核一致，订单已发货');
		shipDialog.visible = false;
		shipDialog.shippingNo = '';
		fetchOrders();
	}
};

const handleMismatch = () => {
	ElMessage.warning('已标记为不一致，请返回配货单页重新核对药品与货位');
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
		grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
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

	.muted-line,
	.dialog-tip {
		font-size: 13px;
		line-height: 1.6;
		color: #6d7868;
	}

	.dialog-tip {
		margin-top: 12px;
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
</style>
