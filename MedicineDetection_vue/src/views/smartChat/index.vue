<template>
	<div class="chat-container">
		<div class="chat-header">
			<h3 class="chat-title">本草智能助手</h3>
			<el-button class="setting-btn" type="primary" link @click="openApiKeySetting">AI 设置</el-button>
		</div>

		<div class="chat-messages" ref="messageContainer">
			<div v-for="(message, index) in messages" :key="index"
				:class="['message', message.role === 'user' ? 'user-message' : 'assistant-message']">
				<div class="message-content">
					<div class="avatar">
						{{ message.role === 'user' ? '👤' : '🤖' }}
					</div>
					<div class="text" v-html="renderMarkdown(message.content)"></div>
				</div>
			</div>
			<div v-if="loading" class="message assistant-message">
				<div class="message-content">
					<div class="avatar">🤖</div>
					<div class="text" v-html="renderMarkdown(currentAssistantMessage || '思考中...')"></div>
				</div>
			</div>
		</div>

		<div class="suggested-questions" v-if="messages.length === 1">
			<div class="suggested-title" style="font-size: 1.2rem; font-weight: 550;">猜你想问</div>
			<div class="suggested-list">
				<div v-for="(question, index) in suggestedQuestions" :key="index" class="suggested-item"
					@click="selectQuestion(question)">
					{{ question }}
				</div>
			</div>
		</div>

		<div class="chat-input">
			<el-input v-model="userInput" type="textarea" :rows="3" placeholder="请输入您的问题..."
				@keyup.enter.ctrl="sendMessage" />
			<el-button type="primary" :loading="loading" @click="sendMessage" :disabled="!userInput.trim()">
				发送
			</el-button>
		</div>

		<!-- AI 服务配置：服务地址 / 模型 / 密钥 -->
		<el-dialog v-model="settingVisible" title="AI 设置" width="520px" :close-on-click-modal="false">
			<div class="setting-tip">配置兼容 OpenAI 协议的服务地址、模型与密钥，仅保存在本地浏览器。</div>
			<div class="preset-row">
				<span class="preset-label">快捷选择：</span>
				<el-button v-for="p in providers" :key="p.key" size="small" round @click="usePreset(p)">{{ p.label }}</el-button>
			</div>
			<el-form :model="settingForm" label-width="110px">
				<el-form-item label="服务地址">
					<el-input v-model="settingForm.baseUrl" placeholder="https://.../v1/chat/completions" />
				</el-form-item>
				<el-form-item label="模型名称">
					<el-input v-model="settingForm.model" placeholder="如 generalv3 / moonshot-v1-8k / deepseek-chat" />
				</el-form-item>
				<el-form-item label="API 密钥">
					<el-input v-model="settingForm.apiKey" placeholder="请填写服务商提供的密钥" />
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="settingVisible = false">取消</el-button>
				<el-button type="primary" @click="saveSetting">保存</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script>
import { marked } from 'marked'
import { ElMessage } from 'element-plus'

// AI 服务配置：服务地址 / 模型 / 密钥统一从本地配置读取，便于管理员自行设置
const URL_STORAGE = 'aiBaseUrl'
const MODEL_STORAGE = 'aiModel'
const KEY_STORAGE = 'aiApiKey'
// 默认服务地址与模型，仅作为公开版占位；密钥必须由使用者自行配置
const DEFAULT_BASE_URL = 'https://spark-api-open.xf-yun.com/v1/chat/completions'
const DEFAULT_MODEL = 'generalv3'
const DEFAULT_API_KEY = ''
// 服务商预设：点击快速填充地址/模型，密钥留给使用者自行填写
const PROVIDERS = [
	{ key: 'spark', label: '系统默认 AI 服务', baseUrl: 'https://spark-api-open.xf-yun.com/v1/chat/completions', model: 'generalv3' },
	{ key: 'kimi', label: 'Kimi', baseUrl: 'https://api.moonshot.cn/v1/chat/completions', model: 'moonshot-v1-8k' },
	{ key: 'deepseek', label: 'DeepSeek', baseUrl: 'https://api.deepseek.com/chat/completions', model: 'deepseek-chat' },
]
// 中药问诊系统提示词，约束助手围绕中药材答疑
const SYSTEM_PROMPT = '你是“本草药房”的中药智能助手，请用通俗中文回答中药材功效、适用症状、用法用量、配伍禁忌与日常调理建议，并提醒用户具体用药需遵医嘱。'

export default {
	name: 'SmartChat',
	data() {
		return {
			messages: [{
				role: 'assistant',
				content: '你好，我是本草药房的中药智能助手，可以咨询药材功效、对症选药、配伍禁忌等问题。'
			}],
			userInput: '',
			loading: false,
			suggestedQuestions: [
				'失眠多梦适合用哪些中药调理？',
				'黄芪有什么功效，怎么吃？',
				'风寒感冒和风热感冒用药有什么区别？',
				'气血不足平时可以怎么食补？',
				'孕妇用药有哪些禁忌？',
				'人参和西洋参有什么不同？'
			],
			currentAssistantMessage: '',
			// AI 配置：服务地址 / 模型 / 密钥
			config: { baseUrl: DEFAULT_BASE_URL, model: DEFAULT_MODEL, apiKey: '' },
			settingVisible: false,
			settingForm: { baseUrl: '', model: '', apiKey: '' },
			providers: PROVIDERS
		}
	},
	mounted() {
		// 读取已保存的配置；若未配置密钥则弹窗引导管理员设置
		this.config = {
			baseUrl: localStorage.getItem(URL_STORAGE) || DEFAULT_BASE_URL,
			model: localStorage.getItem(MODEL_STORAGE) || DEFAULT_MODEL,
			apiKey: localStorage.getItem(KEY_STORAGE) || ''
		}
		if (!this.config.apiKey) {
			this.openApiKeySetting()
		}
	},
	methods: {
		// 打开 AI 设置对话框（服务地址 / 模型 / 密钥）
		openApiKeySetting() {
			this.settingForm = {
				baseUrl: this.config.baseUrl || DEFAULT_BASE_URL,
				model: this.config.model || DEFAULT_MODEL,
				apiKey: this.config.apiKey || DEFAULT_API_KEY
			}
			this.settingVisible = true
		},
		// 选择服务商预设：填充地址与模型，密钥保留用户自行输入
		usePreset(item) {
			this.settingForm.baseUrl = item.baseUrl
			this.settingForm.model = item.model
		},
		// 保存 AI 配置
		saveSetting() {
			const baseUrl = (this.settingForm.baseUrl || '').trim()
			const model = (this.settingForm.model || '').trim()
			const apiKey = (this.settingForm.apiKey || '').trim()
			if (!/^https?:\/\//.test(baseUrl)) return ElMessage.warning('请输入正确的服务地址')
			if (!model) return ElMessage.warning('请输入模型名称')
			if (!apiKey) return ElMessage.warning('请输入密钥')
			localStorage.setItem(URL_STORAGE, baseUrl)
			localStorage.setItem(MODEL_STORAGE, model)
			localStorage.setItem(KEY_STORAGE, apiKey)
			this.config = { baseUrl, model, apiKey }
			this.settingVisible = false
			ElMessage.success('AI 配置已保存')
		},
		selectQuestion(question) {
			this.userInput = question
			this.sendMessage()
		},
		async sendMessage() {
			if (!this.userInput.trim() || this.loading) return
			// 发送前确认已配置密钥，未配置则引导设置
			if (!this.config.apiKey) {
				ElMessage.warning('请先在右上角“AI 设置”中配置密钥')
				this.openApiKeySetting()
				return
			}

			const userMessage = this.userInput.trim()
			this.messages.push({
				role: 'user',
				content: userMessage
			})

			this.userInput = ''
			this.loading = true
			this.currentAssistantMessage = ''

			try {
				const response = await fetch(this.config.baseUrl, {
					method: 'POST',
					headers: {
						'Authorization': `Bearer ${this.config.apiKey}`,
						'Content-Type': 'application/json'
					},
					body: JSON.stringify({
						model: this.config.model,
						messages: [
							{ role: 'system', content: SYSTEM_PROMPT },
							...this.messages.map(msg => ({
								role: msg.role,
								content: msg.content
							}))
						],
						temperature: 0.7,
						max_tokens: 2048,
						stream: true
					})
				})

				if (!response.ok) {
					// 401/403 多为密钥无效，提示重新配置
					if (response.status === 401 || response.status === 403) {
						ElMessage.error('AI 密钥无效或已过期，请重新设置')
						this.openApiKeySetting()
					} else {
						ElMessage.error('AI 服务请求失败（' + response.status + '）')
					}
					this.messages.pop()
					return
				}

				const reader = response.body.getReader()
				const decoder = new TextDecoder()

				while (true) {
					const { done, value } = await reader.read()
					if (done) break

					const chunk = decoder.decode(value)
					const lines = chunk.split('\n')

					for (const line of lines) {
						if (line.startsWith('data: ')) {
							const data = line.slice(6)
							if (data === '[DONE]') continue

							try {
								const parsed = JSON.parse(data)
								const content = parsed.choices[0]?.delta?.content || ''
								if (content) {
									this.currentAssistantMessage += content
									this.$nextTick(() => {
										this.scrollToBottom()
									})
								}
							} catch (e) {
								console.error('Error parsing chunk:', e)
							}
						}
					}
				}

				this.messages.push({
					role: 'assistant',
					content: this.currentAssistantMessage
				})
			} catch (error) {
				ElMessage.error('发送消息失败，请稍后重试')
				console.error('Error:', error)
			} finally {
				this.loading = false
				this.currentAssistantMessage = ''
				this.$nextTick(() => {
					this.scrollToBottom()
				})
			}
		},
		scrollToBottom() {
			const container = this.$refs.messageContainer
			container.scrollTop = container.scrollHeight
		},
		renderMarkdown(text) {
			return marked(text)
		}
	}
}
</script>

<style scoped>
.chat-container {
	height: calc(100vh - 60px);
	display: flex;
	flex-direction: column;
	background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
}

.chat-header {
	position: relative;
	padding: 10px 0;
	background: rgba(255, 255, 255, 0.9);
	backdrop-filter: blur(10px);
	box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
	border-bottom: 1px solid rgba(0, 0, 0, 0.05);
	display: flex;
	justify-content: center;
	align-items: center;
}

.setting-btn {
	position: absolute;
	right: 16px;
	top: 50%;
	transform: translateY(-50%);
	font-size: 0.9rem;
}

.setting-tip {
	font-size: 13px;
	color: #8a7a66;
	line-height: 1.7;
	margin-bottom: 14px;
}

.preset-row {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-bottom: 16px;
}

.preset-label {
	font-size: 13px;
	color: #5c4836;
}

.chat-title {
	margin: 0;
	color: #2E7D32;
	font-size: 1.1rem;
	font-weight: 550;
	text-align: center;
}

.chat-messages {
	flex: 1;
	overflow-y: auto;
	padding: 20px;
	scroll-behavior: smooth;
	width: 100%;
}

.message {
	margin-bottom: 24px;
	opacity: 0;
	transform: translateY(20px);
	animation: messageAppear 0.3s ease forwards;
	display: flex;
	justify-content: flex-start;
	width: 100%;
}

@keyframes messageAppear {
	to {
		opacity: 1;
		transform: translateY(0);
	}
}

.message-content {
	display: flex;
	align-items: flex-start;
	max-width: 70%;
	gap: 12px;
	word-break: break-word;
}

.user-message .message-content {
	flex-direction: row-reverse;
	margin-left: auto;
	padding-left: 10%;
}

.assistant-message .message-content {
	margin-right: auto;
	padding-right: 10%;
}

.avatar {
	width: 36px;
	height: 36px;
	min-width: 36px;
	flex-shrink: 0;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	background: rgba(255, 255, 255, 0.9);
	box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
	font-size: 1.1rem;
	transition: transform 0.2s ease;
}

.user-message .avatar {
	margin-right: 8px;
}

.assistant-message .avatar {
	margin-left: 8px;
}

.text {
	padding: 12px 16px;
	border-radius: 12px;
	background: rgba(255, 255, 255, 0.9);
	box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
	line-height: 1.6;
	font-size: 0.95rem;
	position: relative;
	transition: all 0.3s ease;
	flex: 1;
	min-width: 0;
	white-space: normal;
	word-wrap: break-word;
}

.user-message .text {
	background: linear-gradient(135deg, #2E7D32 0%, #256528 100%);
	color: #fff;
	border-top-right-radius: 4px;
}

.assistant-message .text {
	border-top-left-radius: 4px;
}

.chat-input {
	padding: 10px 10px 0 10px;
	background: rgba(255, 255, 255, 0.9);
	backdrop-filter: blur(10px);
	box-shadow: 0 -4px 6px rgba(0, 0, 0, 0.05);
	display: flex;
	gap: 8px;
}

.chat-input :deep(.el-textarea__inner) {
	border-radius: 12px;
	border: 1px solid rgba(0, 0, 0, 0.1);
	padding: 8px;
	font-size: 0.9rem;
	resize: none;
	transition: all 0.3s ease;
}

.chat-input :deep(.el-textarea__inner:focus) {
	border-color: #2E7D32;
	box-shadow: 0 0 0 2px rgba(46, 125, 50, 0.1);
}

.chat-input :deep(.el-button) {
	border-radius: 12px;
	padding: 0 16px;
	height: auto;
	background: linear-gradient(135deg, #2E7D32 0%, #256528 100%);
	border: none;
	transition: all 0.3s ease;
	font-size: 0.95rem;
}

.chat-input :deep(.el-button:hover) {
	transform: translateY(-1px);
	box-shadow: 0 4px 12px rgba(46, 125, 50, 0.2);
}

.chat-input :deep(.el-button:disabled) {
	background: #ccc;
	transform: none;
	box-shadow: none;
}

.loading-dots {
	display: inline-block;
	position: relative;
	color: #666;
}

.loading-dots::after {
	content: '...';
	animation: loading 1.5s infinite;
}

@keyframes loading {
	0% {
		content: '.';
	}

	33% {
		content: '..';
	}

	66% {
		content: '...';
	}
}

/* 自定义滚动条样式 */
.chat-messages::-webkit-scrollbar {
	width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
	background: rgba(0, 0, 0, 0.05);
	border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
	background: rgba(0, 0, 0, 0.2);
	border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
	background: rgba(0, 0, 0, 0.3);
}

.suggested-questions {
	padding: 10px 10px 20px 10px;
	background: rgba(255, 255, 255, 0.9);
	backdrop-filter: blur(10px);
	border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.suggested-title {
	font-size: 0.95rem !important;
	margin-bottom: 6px;
	font-weight: 500;
}

.suggested-list {
	display: flex;
	flex-wrap: wrap;
	gap: 4px;
}

.suggested-item {
	padding: 5px 10px;
	background: rgba(46, 125, 50, 0.1);
	border-radius: 20px;
	font-size: 0.85rem;
	color: #2E7D32;
	cursor: pointer;
	transition: all 0.3s ease;
}

.suggested-item:hover {
	background: rgba(46, 125, 50, 0.2);
	transform: translateY(-1px);
}

/* Markdown 样式 */
.text :deep(h1) {
	font-size: 1.5em;
	margin: 0.5em 0;
	color: #2c3e50;
}

.text :deep(h2) {
	font-size: 1.3em;
	margin: 0.5em 0;
	color: #2c3e50;
}

.text :deep(h3) {
	font-size: 1.1em;
	margin: 0.5em 0;
	color: #2c3e50;
}

.text :deep(p) {
	margin: 0.5em 0;
	line-height: 1.6;
}

.text :deep(ul), .text :deep(ol) {
	margin: 0.5em 0;
	padding-left: 1.5em;
}

.text :deep(li) {
	margin: 0.3em 0;
}

.text :deep(code) {
	background-color: rgba(0, 0, 0, 0.05);
	padding: 0.2em 0.4em;
	border-radius: 3px;
	font-family: monospace;
}

.text :deep(pre) {
	background-color: rgba(0, 0, 0, 0.05);
	padding: 1em;
	border-radius: 5px;
	overflow-x: auto;
	margin: 0.5em 0;
}

.text :deep(pre code) {
	background-color: transparent;
	padding: 0;
}

.text :deep(blockquote) {
	border-left: 4px solid #2E7D32;
	margin: 0.5em 0;
	padding-left: 1em;
	color: #666;
}

.text :deep(a) {
	color: #2E7D32;
	text-decoration: none;
}

.text :deep(a:hover) {
	text-decoration: underline;
}

.text :deep(img) {
	max-width: 100%;
	height: auto;
	border-radius: 5px;
	margin: 0.5em 0;
}

.text :deep(table) {
	border-collapse: collapse;
	width: 100%;
	margin: 0.5em 0;
}

.text :deep(th), .text :deep(td) {
	border: 1px solid #ddd;
	padding: 0.5em;
	text-align: left;
}

.text :deep(th) {
	background-color: rgba(46, 125, 50, 0.1);
}

.text :deep(hr) {
	border: none;
	border-top: 1px solid #ddd;
	margin: 1em 0;
}

/* 用户消息中的 Markdown 样式覆盖 */
.user-message .text :deep(h1),
.user-message .text :deep(h2),
.user-message .text :deep(h3),
.user-message .text :deep(p),
.user-message .text :deep(li),
.user-message .text :deep(blockquote) {
	color: #fff;
}

.user-message .text :deep(code),
.user-message .text :deep(pre) {
	background-color: rgba(255, 255, 255, 0.1);
}

.user-message .text :deep(a) {
	color: #fff;
	text-decoration: underline;
}

.user-message .text :deep(blockquote) {
	border-left-color: #fff;
}
</style>
