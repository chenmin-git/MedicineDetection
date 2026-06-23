const trimSlash = (value: string) => value.replace(/\/+$/, '');

const readEnv = (key: string, fallback = '') => {
	const value = import.meta.env[key];
	return typeof value === 'string' && value ? value.trim() : fallback;
};

const springbootBaseUrl = readEnv('VITE_SPRINGBOOT_BASE_URL', 'http://localhost:9999');
const flaskBaseUrl = readEnv('VITE_FLASK_BASE_URL', 'http://localhost:5051');

export const runtimeConfig = {
	apiBaseUrl: readEnv('VITE_API_DOMAIN', readEnv('VITE_API_URL', '/')),
	socketUrl: readEnv('VITE_SOCKET_URL', flaskBaseUrl),
	springbootBaseUrl,
	flaskBaseUrl,
	uploadUrl: `${trimSlash(springbootBaseUrl)}/files/upload`,
	uploadFolderUrl: `${trimSlash(springbootBaseUrl)}/files/uploadFolder`,
	predictVideoUrl: `${trimSlash(flaskBaseUrl)}/predictVideo`,
	predictCameraUrl: `${trimSlash(flaskBaseUrl)}/predictCamera`,
};
