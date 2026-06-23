<template>
	<div class="home-container layout-pd">
		<!-- 顶部统计卡片 -->
		<el-row :gutter="15" class="mb15">
			<el-col :xs="12" :sm="6" :md="6" :lg="6" :xl="6" v-for="(card, i) in statCards" :key="i">
				<div class="stat-card">
					<div class="stat-card-ico" :style="{ background: card.bg }">
						<i class="iconfont" :class="card.icon"></i>
					</div>
					<div class="stat-card-body">
						<div class="stat-card-num">{{ card.value }}</div>
						<div class="stat-card-label">{{ card.label }}</div>
					</div>
				</div>
			</el-col>
		</el-row>

		<!-- 图表行一：分类数量柱状图 + 分类占比饼图 -->
		<el-row :gutter="15" class="home-card-two mb15">
			<el-col :xs="24" :sm="14" :md="14" :lg="16" :xl="16">
				<div class="home-card-item">
					<div style="height: 100%" ref="homeBarRef"></div>
				</div>
			</el-col>
			<el-col :xs="24" :sm="10" :md="10" :lg="8" :xl="8" class="home-media">
				<div class="home-card-item">
					<div style="height: 100%" ref="homePieRef"></div>
				</div>
			</el-col>
		</el-row>

		<!-- 图表行二：热门症状雷达图 + 药材价目表 -->
		<el-row :gutter="15" class="home-card-three">
			<el-col :xs="24" :sm="10" :md="10" :lg="8" :xl="8" class="home-media">
				<div class="home-card-item">
					<div style="height: 100%" ref="homeradarRef"></div>
				</div>
			</el-col>
			<el-col :xs="24" :sm="14" :md="14" :lg="16" :xl="16">
				<div class="home-card-item">
					<div class="home-card-item-title">药材价目一览</div>
					<div class="home-monitor">
						<el-table :data="state.tableData" style="width: 100%" height="330">
							<el-table-column type="index" label="序号" width="60" align="center" />
							<el-table-column prop="name" label="药材名称" align="center" show-overflow-tooltip />
							<el-table-column prop="category" label="分类" align="center" show-overflow-tooltip />
							<el-table-column prop="spec" label="规格" align="center" show-overflow-tooltip />
							<el-table-column prop="symptomText" label="适用症状" align="center" show-overflow-tooltip />
							<el-table-column label="单价(元)" align="center" width="100">
								<template #default="scope">
									<span class="price-cell">¥{{ scope.row.price }}</span>
								</template>
							</el-table-column>
						</el-table>
					</div>
				</div>
			</el-col>
		</el-row>

		<!-- 图表行三：价格区间分布 -->
		<el-row :gutter="15" class="home-card-three" style="margin-top: 15px">
			<el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24">
				<div class="home-card-item">
					<div style="height: 100%" ref="homeLineRef"></div>
				</div>
			</el-col>
		</el-row>
	</div>
</template>

<script setup lang="ts" name="home">
import { reactive, onMounted, ref, watch, nextTick, onActivated, markRaw, computed } from 'vue';
import * as echarts from 'echarts';
import { storeToRefs } from 'pinia';
import { useThemeConfig } from '/@/stores/themeConfig';
import { useTagsViewRoutes } from '/@/stores/tagsViewRoutes';
import { useMallApi } from '/@/api/mall/index';

const mallApi = useMallApi();

// 图表 DOM 引用
const homeLineRef = ref();
const homePieRef = ref();
const homeBarRef = ref();
const homeradarRef = ref();
const storesTagsViewRoutes = useTagsViewRoutes();
const storesThemeConfig = useThemeConfig();
const { themeConfig } = storeToRefs(storesThemeConfig);
const { isTagsViewCurrenFull } = storeToRefs(storesTagsViewRoutes);

// 中药主题配色：深绿、草绿、浅绿、药褐、土黄、橙褐
const TCM_COLORS = ['#2E7D32', '#43A047', '#81C784', '#A1887F', '#C8B273', '#B5651D', '#6D9A52', '#9CCC65'];

const state = reactive({
	products: [] as any[],
	tableData: [] as any[],
	global: {
		homeChartOne: null,
		homeChartTwo: null,
		homeCharThree: null,
		homeCharFour: null,
		dispose: [null, '', undefined],
	} as any,
	myCharts: [] as EmptyArrayType,
	charts: {
		theme: '',
		bgColor: '',
		color: '#2E7D32',
	},
});

// 顶部统计卡片（药材总数 / 分类数 / 平均单价 / 症状覆盖数）
const statCards = computed(() => {
	const list = state.products;
	const total = list.length;
	const categories = new Set(list.map((p) => p.category).filter(Boolean)).size;
	const prices = list.map((p) => Number(p.price) || 0).filter((v) => v > 0);
	const avgPrice = prices.length ? (prices.reduce((a, b) => a + b, 0) / prices.length).toFixed(1) : '0';
	const symptomSet = new Set<string>();
	list.forEach((p) => symptomTagsOf(p).forEach((t) => symptomSet.add(t)));
	return [
		{ label: '在售药材', value: total, icon: 'icon-tupian', bg: '#E8F5E9' },
		{ label: '药材分类', value: categories, icon: 'icon-tupianjilu', bg: '#FFF3E0' },
		{ label: '平均单价(元)', value: avgPrice, icon: 'icon-yonghuguanli', bg: '#F1F8E9' },
		{ label: '覆盖症状', value: symptomSet.size, icon: 'icon-gerenzhongxin', bg: '#FBE9E7' },
	];
});

// 兼容数组或逗号/顿号分隔字符串的症状标签
const symptomTagsOf = (p: any): string[] => {
	if (Array.isArray(p.symptomTags)) return p.symptomTags.filter(Boolean);
	if (typeof p.symptomTags === 'string') return p.symptomTags.split(/[，,、\s]+/).filter(Boolean);
	return [];
};

// 按分类汇总药材数量
const categoryCounts = () => {
	const counts: Record<string, number> = {};
	state.products.forEach((p) => {
		const c = p.category || '未分类';
		counts[c] = (counts[c] || 0) + 1;
	});
	return counts;
};

// 柱状图：各分类药材数量
const initBarChart = () => {
	if (!state.global.dispose.some((b: any) => b === state.global.homeChartThree)) state.global.homeChartThree?.dispose();
	state.global.homeChartThree = markRaw(echarts.init(homeBarRef.value, state.charts.theme));
	const counts = categoryCounts();
	const names = Object.keys(counts);
	const values = names.map((n) => counts[n]);
	const option = {
		title: { text: '各分类药材数量', left: 'left', textStyle: { fontSize: 15, color: state.charts.color } },
		grid: { top: 60, right: 20, bottom: 40, left: 40 },
		tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
		xAxis: { type: 'category', data: names, axisLabel: { color: '#5a5246', interval: 0, rotate: names.length > 6 ? 30 : 0 } },
		yAxis: { type: 'value', name: '数量', splitLine: { lineStyle: { type: 'dashed', color: '#EFE7DC' } }, axisLabel: { color: '#5a5246' } },
		series: [
			{
				name: '药材数量',
				type: 'bar',
				barMaxWidth: 38,
				data: values.map((v, i) => ({ value: v, itemStyle: { color: TCM_COLORS[i % TCM_COLORS.length], borderRadius: [6, 6, 0, 0] } })),
			},
		],
	};
	state.global.homeChartThree.setOption(option);
	state.myCharts.push(state.global.homeChartThree);
};

// 饼图：药材分类占比
const initPieChart = () => {
	if (!state.global.dispose.some((b: any) => b === state.global.homeChartTwo)) state.global.homeChartTwo?.dispose();
	state.global.homeChartTwo = markRaw(echarts.init(homePieRef.value, state.charts.theme));
	const counts = categoryCounts();
	const pieData = Object.keys(counts).map((name) => ({ name, value: counts[name] }));
	const option = {
		title: { text: '药材分类占比', left: 'left', textStyle: { fontSize: 15, color: state.charts.color } },
		tooltip: { trigger: 'item', formatter: '{b}: {c} 款 ({d}%)' },
		legend: { bottom: 0, textStyle: { color: '#5a5246' }, type: 'scroll' },
		color: TCM_COLORS,
		series: [
			{
				name: '药材分类',
				type: 'pie',
				radius: ['40%', '66%'],
				center: ['50%', '46%'],
				avoidLabelOverlap: true,
				itemStyle: { borderColor: '#fff', borderWidth: 2 },
				label: { color: '#5a5246' },
				data: pieData,
			},
		],
	};
	state.global.homeChartTwo.setOption(option);
	state.myCharts.push(state.global.homeChartTwo);
};

// 雷达图：热门症状 Top6（按覆盖该症状的药材数量）
const initradarChart = () => {
	if (!state.global.dispose.some((b: any) => b === state.global.homeCharFour)) state.global.homeCharFour?.dispose();
	state.global.homeCharFour = markRaw(echarts.init(homeradarRef.value, state.charts.theme));
	const tagCounts: Record<string, number> = {};
	state.products.forEach((p) => symptomTagsOf(p).forEach((t) => (tagCounts[t] = (tagCounts[t] || 0) + 1)));
	const top = Object.keys(tagCounts)
		.sort((a, b) => tagCounts[b] - tagCounts[a])
		.slice(0, 6);
	const max = Math.max(1, ...top.map((t) => tagCounts[t]));
	const option = {
		title: { text: '热门症状分布', left: 'left', textStyle: { fontSize: 15, color: state.charts.color } },
		tooltip: {},
		radar: {
			center: ['50%', '56%'],
			radius: '62%',
			indicator: top.map((t) => ({ name: t, max })),
			axisName: { color: '#5a5246' },
			splitLine: { lineStyle: { color: '#E3D7C6' } },
			splitArea: { areaStyle: { color: ['#fbf7f0', '#fff'] } },
		},
		series: [
			{
				type: 'radar',
				data: [
					{
						value: top.map((t) => tagCounts[t]),
						name: '对症药材数',
						areaStyle: { color: 'rgba(46,125,50,0.25)' },
						lineStyle: { color: '#2E7D32' },
						itemStyle: { color: '#2E7D32' },
					},
				],
			},
		],
	};
	state.global.homeCharFour.setOption(option);
	state.myCharts.push(state.global.homeCharFour);
};

// 折线图：药材价格区间分布
const initLineChart = () => {
	if (!state.global.dispose.some((b: any) => b === state.global.homeChartOne)) state.global.homeChartOne?.dispose();
	state.global.homeChartOne = markRaw(echarts.init(homeLineRef.value, state.charts.theme));
	// 价格分桶：便于了解门店药材价位结构
	const buckets = [
		{ label: '0-20元', min: 0, max: 20 },
		{ label: '20-50元', min: 20, max: 50 },
		{ label: '50-100元', min: 50, max: 100 },
		{ label: '100-200元', min: 100, max: 200 },
		{ label: '200元以上', min: 200, max: Infinity },
	];
	const values = buckets.map((b) => state.products.filter((p) => {
		const price = Number(p.price) || 0;
		return price >= b.min && price < b.max;
	}).length);
	const option = {
		title: { text: '药材价格区间分布', left: 'left', textStyle: { fontSize: 15, color: state.charts.color } },
		grid: { top: 60, right: 30, bottom: 40, left: 40 },
		tooltip: { trigger: 'axis' },
		xAxis: { type: 'category', data: buckets.map((b) => b.label), axisLabel: { color: '#5a5246' } },
		yAxis: { type: 'value', name: '药材数量', splitLine: { lineStyle: { type: 'dashed', color: '#EFE7DC' } }, axisLabel: { color: '#5a5246' } },
		series: [
			{
				name: '药材数量',
				type: 'line',
				smooth: true,
				symbol: 'circle',
				symbolSize: 8,
				data: values,
				lineStyle: { color: '#5c4836', width: 3 },
				itemStyle: { color: '#2E7D32', borderColor: '#fff', borderWidth: 2 },
				areaStyle: {
					color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
						{ offset: 0, color: 'rgba(67,160,71,0.45)' },
						{ offset: 1, color: 'rgba(67,160,71,0.02)' },
					]),
				},
			},
		],
	};
	state.global.homeChartOne.setOption(option);
	state.myCharts.push(state.global.homeChartOne);
};

// 构建表格数据：药材价目（按单价从高到低，便于查看主力药材）
const buildTable = () => {
	state.tableData = [...state.products]
		.map((p) => ({
			name: p.name,
			category: p.category || '未分类',
			spec: p.spec || '-',
			price: Number(p.price) || 0,
			symptomText: symptomTagsOf(p).slice(0, 4).join('、') || '-',
		}))
		.sort((a, b) => b.price - a.price)
		.slice(0, 30);
};

// 初始化全部图表
const renderAll = () => {
	if (!homeBarRef.value) return;
	initBarChart();
	initPieChart();
	initradarChart();
	initLineChart();
};

const initEchartsResizeFun = () => {
	nextTick(() => {
		for (let i = 0; i < state.myCharts.length; i++) {
			setTimeout(() => {
				state.myCharts[i].resize();
			}, i * 300);
		}
	});
};
const initEchartsResize = () => {
	window.addEventListener('resize', initEchartsResizeFun);
};

onMounted(() => {
	// 从商城药品接口拉取全部药材，驱动各统计图表（复用药品管理同款分页接口，取大页一次拉全）
	mallApi
		.getAdminProducts({ pageNum: 1, pageSize: 999 })
		.then((res: any) => {
			const data = (res && res.data) || {};
			state.products = data.records || [];
			buildTable();
			nextTick(() => renderAll());
		})
		.catch(() => {
			// 接口异常时保持空状态，不阻塞页面
		});
	initEchartsResize();
});
onActivated(() => {
	initEchartsResizeFun();
});
watch(
	() => isTagsViewCurrenFull.value,
	() => {
		initEchartsResizeFun();
	}
);
watch(
	() => themeConfig.value.isIsDark,
	(isIsDark) => {
		nextTick(() => {
			state.charts.theme = isIsDark ? 'dark' : '';
			state.charts.bgColor = isIsDark ? 'transparent' : '';
			state.charts.color = isIsDark ? '#C8E6C9' : '#2E7D32';
			setTimeout(() => renderAll(), 300);
		});
	},
	{ deep: true, immediate: true }
);
</script>

<style scoped lang="scss">
.home-container {
	overflow: hidden;

	/* 顶部统计卡片 */
	.stat-card {
		display: flex;
		align-items: center;
		gap: 14px;
		padding: 18px 20px;
		border-radius: 8px;
		background: #fff;
		border: 1px solid #ece2d3;
		transition: all ease 0.3s;

		&:hover {
			box-shadow: 0 4px 14px rgba(92, 72, 54, 0.12);
		}

		&-ico {
			width: 52px;
			height: 52px;
			border-radius: 12px;
			display: flex;
			align-items: center;
			justify-content: center;
			flex-shrink: 0;

			i {
				font-size: 26px;
				color: #2e7d32;
			}
		}

		&-num {
			font-size: 26px;
			font-weight: 700;
			color: #3d3026;
			line-height: 1.1;
		}

		&-label {
			margin-top: 6px;
			font-size: 13px;
			color: #8a7a66;
		}
	}

	.home-card-two,
	.home-card-three {
		.home-card-item {
			height: 400px;
			width: 100%;
			border-radius: 8px;
			padding: 20px;
			overflow: hidden;
			background: #fff;
			color: #2e7d32;
			border: 1px solid #ece2d3;
			transition: all ease 0.3s;

			&:hover {
				box-shadow: 0 2px 12px rgba(92, 72, 54, 0.12);
			}

			&-title {
				font-size: 15px;
				font-weight: bold;
				height: 30px;
				color: #2e7d32;
			}

			.home-monitor {
				height: calc(100% - 30px);
			}
		}
	}

	.price-cell {
		color: #98512b;
		font-weight: 600;
	}

	:deep(.el-table) {
		--el-table-header-bg-color: #f3ece1;
		--el-table-row-hover-bg-color: #faf5ec;
		--el-table-border-color: #ece2d3;
	}
}
</style>
