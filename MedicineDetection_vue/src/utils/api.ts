import request from '/@/utils/request';
import { runtimeConfig } from '/@/utils/runtime';

export function getUniteLoginUrl(params: any) {
	return request({
		url: runtimeConfig.springbootBaseUrl,
		method: 'GET',
		params,
	});
}
