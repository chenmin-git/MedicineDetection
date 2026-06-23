<template>
	<div class="mall-page layout-padding">
		<div class="mall-panel layout-padding-auto layout-padding-view">
			<div class="page-tools">
				<el-button type="primary" class="theme-btn" @click="fetchOrders">刷新配货单</el-button>
			</div>

			<div class="order-grid" v-loading="loading">
				<div v-for="order in orders" :key="order.id" class="order-card">
					<div class="order-card-head">
						<div>
							<div class="order-no">{{ order.orderNo }}</div>
							<div class="order-meta">{{ order.receiverName }} · {{ order.phone }}</div>
						</div>
						<el-tag :type="order.status === '已发货' || order.status === '已完成' ? 'success' : 'warning'">
							{{ order.status }}
						</el-tag>
					</div>
					<div class="address">收货地址：{{ order.address }}</div>
					<div class="pick-list">
						<div v-for="item in order.items" :key="item.id" class="pick-item">
							<div class="item-left">
								<div class="drug-name">{{ item.productName }}</div>
								<div class="muted-line">{{ item.spec }} · 数量 x{{ item.quantity }} · 货位 {{ item.locationCode }}</div>
								<div class="muted-line">状态：{{ item.unlockStatus }}</div>
							</div>
							<div class="qr-block">
								<el-image :src="item.qrCodeUrl" fit="contain" class="qr-img" :preview-src-list="[item.qrCodeUrl]" preview-teleported />
								<div class="qr-text">扫码后可将药品状态从未解锁改为已解锁</div>
							</div>
						</div>
					</div>
					<div class="card-foot">
						<div class="muted-line">物流单号：{{ order.shippingNo || '待出药复核后生成' }}</div>
						<div class="muted-line">审方：{{ order.riskSummary }}</div>
					</div>
				</div>
			</div>
		</div>
	</div>
</template>

<script setup lang="ts" name="pickingList">
import { onMounted, ref } from 'vue';
import { useMallApi } from '/@/api/mall/index';

const mallApi = useMallApi();
const loading = ref(false);
const orders = ref<any[]>([]);

const fetchOrders = async () => {
	loading.value = true;
	try {
		const res = await mallApi.getPickingOrders();
		orders.value = res.data || [];
	} catch (error) {
		console.error(error);
	} finally {
		loading.value = false;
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
		height: 100%;
		display: flex;
		flex-direction: column;
		overflow: hidden;
	}

	.page-tools {
		flex-shrink: 0;
		display: flex;
		justify-content: flex-end;
		margin-bottom: 18px;
	}

	.order-grid {
		flex: 1;
		min-height: 0;
		display: grid;
		grid-template-columns: repeat(auto-fit, minmax(360px, 1fr));
		gap: 18px;
		align-content: start;
		overflow: auto;
		padding-right: 4px;
	}

	.order-card {
		padding: 18px;
		border-radius: 18px;
		background: linear-gradient(180deg, #fff 0%, #fbfdf9 100%);
		border: 1px solid #e3ede1;
		box-shadow: 0 12px 28px rgba(57, 81, 63, 0.08);
	}

	.order-card-head {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		gap: 12px;
		margin-bottom: 12px;
	}

	.order-no {
		font-size: 16px;
		font-weight: 700;
		margin-bottom: 6px;
	}

	.order-meta,
	.address,
	.muted-line,
	.qr-text {
		font-size: 13px;
		line-height: 1.6;
		color: #6d7868;
	}

	.address {
		margin-bottom: 14px;
	}

	.pick-list {
		display: flex;
		flex-direction: column;
		gap: 14px;
	}

	.pick-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		flex-wrap: wrap;
		gap: 14px;
		padding: 14px;
		border-radius: 14px;
		background: #f7faf5;
	}

	.item-left {
		flex: 1;
	}

	.drug-name {
		font-size: 15px;
		font-weight: 700;
		margin-bottom: 8px;
	}

	.qr-block {
		width: 132px;
		flex-shrink: 0;
		text-align: center;
	}

	.qr-img {
		width: 120px;
		height: 120px;
		padding: 6px;
		border-radius: 14px;
		background: #fff;
		border: 1px solid #edf2e6;
	}

	.card-foot {
		margin-top: 14px;
		padding-top: 12px;
		border-top: 1px dashed #dbe6d6;
	}

	@media (max-width: 768px) {
		.page-tools {
			justify-content: stretch;

			:deep(.el-button) {
				width: 100%;
			}
		}

		.order-grid {
			grid-template-columns: 1fr;
		}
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
