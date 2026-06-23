import request from '/@/utils/request';

export function useMallApi() {
	return {
		getAdminCategories: () => request({ url: '/api/mall/admin/categories', method: 'get' }),
		getAdminProducts: (params: object) => request({ url: '/api/mall/admin/products', method: 'get', params }),
		createAdminProduct: (data: object) => request({ url: '/api/mall/admin/products', method: 'post', data }),
		updateAdminProduct: (id: number, data: object) => request({ url: `/api/mall/admin/products/${id}`, method: 'put', data }),
		deleteAdminProduct: (id: number) => request({ url: `/api/mall/admin/products/${id}`, method: 'delete' }),
		getReviewOrders: () => request({ url: '/api/mall/admin/reviews', method: 'get' }),
		reviewOrder: (data: object) => request({ url: '/api/mall/admin/reviews', method: 'post', data }),
		getPickingOrders: () => request({ url: '/api/mall/admin/picking', method: 'get' }),
		getDispenseOrders: () => request({ url: '/api/mall/admin/dispense', method: 'get' }),
		verifyDispense: (data: object) => request({ url: '/api/mall/admin/dispense', method: 'post', data }),
	};
}
