<template>
  <div class="ai-chat-container">
    <div class="chat-header">
      <h1 class="chat-title">AI 服饰助手</h1>
      <button @click="clearMessages" class="clear-button">清空记录</button>
    </div>
    
    <!-- 聊天消息区域 -->
    <div class="chat-messages" ref="chatMessages">
      <div v-for="(message, index) in messages" :key="index" :class="['message', message.type]">
        <div v-if="message.type === 'user'" class="user-message">
          <div class="message-content">
            <div class="message-text">{{ message.text }}</div>
          </div>
        </div>
        <div v-else class="ai-message">
          <div class="message-content">
            <div class="message-text">{{ message.text }}</div>
          </div>
        </div>
      </div>
      <!-- 加载状态指示器 -->
      <div v-if="isLoading" class="loading-indicator">
        <div class="loading-dots">
          <span></span>
          <span></span>
          <span></span>
        </div>
        <span class="loading-text">AI正在思考，请稍候...</span>
      </div>
    </div>
    
    <!-- 快捷问题 -->
    <div class="quick-questions">
      <button 
        v-for="(question, index) in quickQuestions" 
        :key="index" 
        @click="sendQuickQuestion(question)"
        class="quick-question-btn"
      >
        {{ question }}
      </button>
    </div>
    
    <!-- 输入区域 -->
    <div class="chat-input-area">
      <!-- 文本输入 -->
      <div class="text-input">
        <input 
          type="text" 
          v-model="inputText" 
          placeholder="输入消息..." 
          @keyup.enter="sendMessage"
        >
        <button @click="sendMessage" class="send-button">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="22" y1="2" x2="11" y2="13"></line>
            <polygon points="22 2 15 22 11 13 2 9 22 2"></polygon>
          </svg>
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { generateAIResponse, getAITaskStatus } from '../services/api';

export default {
  name: 'AIChat',
  data() {
    return {
      messages: [],
      inputText: '',
      isLoading: false,
      quickQuestions: [
        '唐代服饰有什么特点？',
        '汉服的历史演变',
        '如何区分宋明服饰？',
        '清代服饰的特点'
      ],
      isGenerating: false,
      generationTaskId: null,
      ws: null,
      pollTimeout: null // 轮询定时器
    };
  },
  mounted() {
    // 从localStorage加载聊天记录
    this.loadMessages();
    // 检查是否有正在进行的AI回复任务
    this.checkPendingGeneration();
    // 建立WebSocket连接
    this.connectWebSocket();
  },
  beforeUnmount() {
    // 页面离开时，保存生成状态
    this.saveGenerationState();
    // 关闭WebSocket连接
    if (this.ws) {
      this.ws.close();
    }
  },
  watch: {
    // 当messages变化时，保存到localStorage
    messages: {
      handler() {
        this.saveMessages();
      },
      deep: true
    }
  },
  methods: {
    // 解码Unicode转义字符
    unescapeUnicode(str) {
      try {
        return str.replace(/\\u([0-9a-fA-F]{4})/g, (match, p1) => {
          return String.fromCharCode(parseInt(p1, 16));
        });
      } catch (e) {
        console.error('Unicode解码失败:', e);
        return str;
      }
    },
    // 从localStorage加载聊天记录
    loadMessages() {
      try {
        const savedMessages = localStorage.getItem('aiChatMessages');
        if (savedMessages) {
          this.messages = JSON.parse(savedMessages);
        } else {
          // 如果没有保存的聊天记录，初始化默认消息
          this.messages = [
            {
              type: 'ai',
              text: '你好！我是服饰AI助手，你可以问我关于中国服饰的问题，比如朝代特点、文化背景等。'
            }
          ];
        }
      } catch (error) {
        console.error('加载聊天记录失败:', error);
        // 加载失败时，初始化默认消息
        this.messages = [
          {
            type: 'ai',
            text: '你好！我是服饰AI助手，你可以问我关于中国服饰的问题，比如朝代特点、文化背景等。'
          }
        ];
      }
    },
    // 保存聊天记录到localStorage
    saveMessages() {
      try {
        localStorage.setItem('aiChatMessages', JSON.stringify(this.messages));
      } catch (error) {
        console.error('保存聊天记录失败:', error);
      }
    },
    // 清空聊天记录
    clearMessages() {
      this.messages = [
        {
          type: 'ai',
          text: '你好！我是服饰AI助手，你可以问我关于中国服饰的问题，比如朝代特点、文化背景等。'
        }
      ];
      // 清空localStorage
      localStorage.removeItem('aiChatMessages');
    },
    // 保存生成状态到localStorage
    saveGenerationState() {
      try {
        const generationState = {
          isGenerating: this.isGenerating,
          generationTaskId: this.generationTaskId
        };
        localStorage.setItem('aiChatGenerationState', JSON.stringify(generationState));
      } catch (error) {
        console.error('保存生成状态失败:', error);
      }
    },
    // 检查是否有正在进行的AI回复任务
    checkPendingGeneration() {
      try {
        // 先从localStorage加载聊天记录
        this.loadMessages();
        
        const savedState = localStorage.getItem('aiChatGenerationState');
        if (savedState) {
          const generationState = JSON.parse(savedState);
          if (generationState.isGenerating && generationState.generationTaskId) {
            // 恢复生成状态
            this.isGenerating = generationState.isGenerating;
            this.generationTaskId = generationState.generationTaskId;
            
            console.log('[DEBUG] 恢复AI聊天生成状态:', generationState);
            
            // 如果正在生成，显示加载状态并开始轮询
            if (this.isGenerating) {
              this.isLoading = true;
              
              // 找到最后一条AI消息的位置（如果有正在思考的提示）
              const lastMessageIndex = this.messages.length - 1;
              const lastMessage = this.messages[lastMessageIndex];
              
              // 如果最后一条消息是AI的"正在思考"消息，更新它
              if (lastMessage && lastMessage.type === 'ai' && lastMessage.isThinking) {
                this.messages[lastMessageIndex] = {
                  type: 'ai',
                  text: 'AI正在恢复思考...',
                  isThinking: true
                };
              } else {
                // 否则添加一个新的思考消息
                this.messages.push({
                  type: 'ai',
                  text: 'AI正在恢复思考...',
                  isThinking: true
                });
              }
              this.scrollToBottom();
              
              // 开始轮询获取结果（用户返回页面后继续获取AI回答）
              const thinkingMessageId = this.messages.length - 1;
              this.pollTaskStatus(this.generationTaskId, thinkingMessageId, '');
            }
          }
        }
      } catch (error) {
        console.error('检查生成状态失败:', error);
      }
    },
    sendMessage() {
      if (this.inputText.trim() !== '') {
        this.messages.push({
          type: 'user',
          text: this.inputText
        });
        this.scrollToBottom();
        const message = this.inputText;
        this.inputText = '';
        this.getAIResponse(message);
      }
    },
    sendQuickQuestion(question) {
      this.messages.push({
        type: 'user',
        text: question
      });
      this.scrollToBottom();
      this.getAIResponse(question);
    },
    getAIResponse(message) {
      // console.log('=========================================');
      // console.log('[DEBUG] 开始处理用户消息:', message);
      // console.log('[DEBUG] 当前时间:', new Date().toISOString());
      
      this.isLoading = true;
      
      // 添加AI思考过程的消息
      const thinkingMessageId = this.messages.length;
      this.messages.push({
        type: 'ai',
        text: 'AI正在思考...',
        isThinking: true
      });
      // console.log('[DEBUG] 添加思考消息，索引:', thinkingMessageId);
      
      this.scrollToBottom();
      
      const prompt = `你是一个中国服饰专家，请回答以下问题：${message}`;
      // console.log('[DEBUG] 生成的prompt:', prompt);
      
      // 调用同步API
      this.generateWithDeepSeek(prompt, thinkingMessageId);
    },
    async generateWithDeepSeek(prompt, thinkingMessageId) {
      // 生成任务ID
      const taskId = Date.now().toString();
      this.generationTaskId = taskId;
      this.isGenerating = true;
      
      // 保存生成状态到localStorage
      this.saveGenerationState();
      
      // 立即显示思考状态，让用户知道AI已经开始处理
      this.messages[thinkingMessageId] = {
        type: 'ai',
        text: 'AI正在分析问题...',
        isThinking: true
      };
      
      this.scrollToBottom();
      
      const data = await generateAIResponse(prompt, 'deepseek-chat');
        
        if (data.error) {
          this.messages[thinkingMessageId] = {
            type: 'ai',
            text: data.error || '抱歉，AI服务暂时不可用，请稍后再试。',
            isThinking: false
          };
          this.isLoading = false;
          this.isGenerating = false;
          this.generationTaskId = null;
          this.saveGenerationState();
          this.scrollToBottom();
        } else if (data.status === 'pending') {
          this.generationTaskId = data.taskId;
          this.saveGenerationState();
          
          this.messages[thinkingMessageId] = {
            type: 'ai',
            text: 'AI正在分析问题，你可以先浏览其他页面...',
            isThinking: true
          };
          this.scrollToBottom();
          
          // 开始轮询任务状态（即使用户切换页面，返回后也能获取结果）
          this.pollTaskStatus(this.generationTaskId, thinkingMessageId, prompt);
        } else if (data.status === 'completed') {
          let responseText = data.response || '';
          
          if (responseText.trim() !== '') {
            try {
              // 处理Unicode转义字符（如 \u4F60\u597D 转成中文）
              responseText = this.unescapeUnicode(responseText);
              
              // 处理字符编码问题，尝试解码可能的双重编码
              try {
                responseText = decodeURIComponent(responseText);
              } catch (e) {
                // 解码失败，保持原样
              }
              
              // 尝试解析JSON格式的响应
              if (responseText.startsWith('{') && responseText.includes('"response"')) {
                try {
                  const parsedResponse = JSON.parse(responseText);
                  if (parsedResponse.response) {
                    responseText = parsedResponse.response;
                    // 处理嵌套response字段的Unicode编码
                    responseText = this.unescapeUnicode(responseText);
                  }
                } catch (e) {
                  console.error('解析JSON失败:', e);
                }
              }
              
              // 处理转义字符
              responseText = responseText.replace(/\\n/g, '\n');
              responseText = responseText.replace(/\\r/g, '\r');
              responseText = responseText.replace(/\\t/g, '\t');
              responseText = responseText.replace(/\\"/g, '"');
              responseText = responseText.replace(/\\\\/g, '\\');
              
              // 过滤掉thinking部分
              if (responseText.includes('"thinking"')) {
                const thinkingIndex = responseText.indexOf('"thinking"');
                responseText = responseText.substring(0, thinkingIndex).trim();
              }
              
              // 移除可能的JSON结束符
              responseText = responseText.replace(/,"done":true.*$/s, '').trim();
              
              // 移除可能的JSON包装
              if (responseText.startsWith('"') && responseText.endsWith('"')) {
                responseText = responseText.substring(1, responseText.length - 1);
              }
            } catch (error) {
              console.error('解析响应内容失败:', error);
            }
            
            this.messages[thinkingMessageId] = {
              type: 'ai',
              text: responseText,
              isThinking: false
            };
          } else {
            this.messages[thinkingMessageId] = {
              type: 'ai',
              text: '抱歉，未能获取到AI回复，请重新提问。',
              isThinking: false
            };
          }
          
          this.isLoading = false;
          this.isGenerating = false;
          this.generationTaskId = null;
          this.saveGenerationState();
          this.scrollToBottom();
        } else {
          this.messages[thinkingMessageId] = {
            type: 'ai',
            text: '抱歉，AI处理状态未知，请重新提问。',
            isThinking: false
          };
          this.isLoading = false;
          this.isGenerating = false;
          this.generationTaskId = null;
          this.saveGenerationState();
          this.scrollToBottom();
        }
    },
    // 轮询任务状态
    pollTaskStatus(taskId, thinkingMessageId, prompt) {
      let attempts = 0;
      const maxAttempts = 120; // 最多轮询120次（10分钟）
      const interval = 5000; // 每5秒轮询一次
      
      // console.log('=========================================');
      // console.log('[DEBUG] 开始轮询任务状态');
      // console.log('[DEBUG] 任务ID:', taskId);
      // console.log('[DEBUG] 思考消息索引:', thinkingMessageId);
      // console.log('[DEBUG] 最大尝试次数:', maxAttempts);
      // console.log('[DEBUG] 轮询间隔:', interval, 'ms');
      
      // 确保thinkingMessageId有效
      if (thinkingMessageId < 0 || thinkingMessageId >= this.messages.length) {
        // 如果没有有效的thinkingMessageId，添加一个
        console.log('[DEBUG] 思考消息索引无效，添加新的思考消息');
        thinkingMessageId = this.messages.length;
        this.messages.push({
          type: 'ai',
          text: 'AI正在思考...',
          isThinking: true
        });
        console.log('[DEBUG] 添加新的思考消息，索引:', thinkingMessageId);
        this.scrollToBottom();
      }
      
      const poll = async () => {
        // 如果isGenerating已被WebSocket设置为false，说明WebSocket已经处理完了
        if (!this.isGenerating) {
          console.log('[DEBUG] 轮询检测到isGenerating为false，WebSocket已处理，停止轮询');
          return;
        }
        
        attempts++;
        console.log('[DEBUG] 轮询尝试次数:', attempts, '/', maxAttempts);
        
        if (attempts > maxAttempts) {
          console.log('[DEBUG] 轮询超时，使用错误信息');
          this.messages[thinkingMessageId] = {
            type: 'ai',
            text: '抱歉，AI回复超时，请重新提问。',
            isThinking: false
          };
          this.isLoading = false;
          this.isGenerating = false;
          this.generationTaskId = null;
          this.saveGenerationState();
          console.log('[DEBUG] 轮询超时，更新状态并保存');
          this.scrollToBottom();
          return;
        }
        
        const data = await getAITaskStatus(taskId);
            
            if (data.error) {
              this.messages[thinkingMessageId] = {
                type: 'ai',
                text: '抱歉，查询状态失败，请重新提问。',
                isThinking: false
              };
              this.isLoading = false;
              this.isGenerating = false;
              this.generationTaskId = null;
              this.saveGenerationState();
              this.scrollToBottom();
              return;
            }
            
            if (data.status === 'completed') {
              let responseText = data.response || '';
              
              if (responseText.trim() !== '') {
                try {
                  // 处理Unicode转义字符（如 \u4F60\u597D 转成中文）
                  responseText = this.unescapeUnicode(responseText);
                  
                  // 处理字符编码问题，尝试解码可能的双重编码
                  try {
                    responseText = decodeURIComponent(responseText);
                  } catch (e) {
                    // 解码失败，保持原样
                  }
                  
                  // 尝试解析JSON格式的响应
                  if (responseText.startsWith('{') && responseText.includes('"response"')) {
                    try {
                      const parsedResponse = JSON.parse(responseText);
                      if (parsedResponse.response) {
                        responseText = parsedResponse.response;
                        // 处理嵌套response字段的Unicode编码
                        responseText = this.unescapeUnicode(responseText);
                      }
                    } catch (e) {
                      console.error('解析JSON失败:', e);
                    }
                  }
                  
                  // 处理转义字符
                  responseText = responseText.replace(/\\n/g, '\n');
                  responseText = responseText.replace(/\\r/g, '\r');
                  responseText = responseText.replace(/\\t/g, '\t');
                  responseText = responseText.replace(/\\"/g, '"');
                  responseText = responseText.replace(/\\\\/g, '\\');
                  
                  // 过滤掉thinking部分
                  if (responseText.includes('"thinking"')) {
                    const thinkingIndex = responseText.indexOf('"thinking"');
                    responseText = responseText.substring(0, thinkingIndex).trim();
                  }
                  
                  // 移除可能的JSON结束符
                  responseText = responseText.replace(/,"done":true.*$/s, '').trim();
                  
                  // 移除可能的JSON包装
                  if (responseText.startsWith('"') && responseText.endsWith('"')) {
                    responseText = responseText.substring(1, responseText.length - 1);
                  }
                } catch (error) {
                  console.error('解析响应内容失败:', error);
                }
                
                this.messages[thinkingMessageId] = {
                  type: 'ai',
                  text: responseText,
                  isThinking: false
                };
              } else {
                this.messages[thinkingMessageId] = {
                  type: 'ai',
                  text: '抱歉，未能获取到AI回复，请重新提问。',
                  isThinking: false
                };
              }
              
              this.isLoading = false;
              this.isGenerating = false;
              this.generationTaskId = null;
              this.saveGenerationState();
              this.scrollToBottom();
            } else if (data.status === 'error') {
              if (data.error === 'Task not found') {
                this.isLoading = false;
                this.isGenerating = false;
                this.generationTaskId = null;
                
                try {
                  localStorage.removeItem('aiChatGenerationState');
                } catch (error) {
                  console.error('清除localStorage失败:', error);
                }
                
                if (thinkingMessageId >= 0 && thinkingMessageId < this.messages.length) {
                  this.messages.splice(thinkingMessageId, 1);
                }
              } else {
                this.messages[thinkingMessageId] = {
                  type: 'ai',
                  text: data.error || '抱歉，AI处理失败，请重新提问。',
                  isThinking: false
                };
                
                this.isLoading = false;
                this.isGenerating = false;
                this.generationTaskId = null;
                this.saveGenerationState();
                this.scrollToBottom();
              }
            } else if (data.status === 'pending') {
              setTimeout(poll, interval);
            } else {
              this.messages[thinkingMessageId] = {
                type: 'ai',
                text: '抱歉，AI处理状态未知，请重新提问。',
                isThinking: false
              };
              this.isLoading = false;
              this.isGenerating = false;
              this.generationTaskId = null;
              this.saveGenerationState();
              this.scrollToBottom();
            }
      };
      
      // 开始轮询
      console.log('[DEBUG] 开始轮询，延迟', interval, 'ms');
      setTimeout(poll, interval);
    },

    scrollToBottom() {
      setTimeout(() => {
        if (this.$refs.chatMessages) {
          this.$refs.chatMessages.scrollTop = this.$refs.chatMessages.scrollHeight;
        }
      }, 100);
    },
    // 建立WebSocket连接
    connectWebSocket() {
      console.log('[DEBUG] 建立WebSocket连接');
      // 使用相对路径，通过Vite代理连接WebSocket
      const wsUrl = 'ws://localhost:8081/ws/chat';
      this.ws = new WebSocket(wsUrl);
      
      this.ws.onopen = () => {
        console.log('[DEBUG] WebSocket连接已建立');
      };
      
      this.ws.onmessage = (event) => {
        console.log('[DEBUG] 收到WebSocket消息:', event.data);
        try {
          const data = JSON.parse(event.data);
          if (data.taskId && data.status === 'completed') {
            // 查找对应的思考消息
            const thinkingMessageIndex = this.messages.findIndex(msg => msg.isThinking);
            if (thinkingMessageIndex !== -1) {
              // 处理响应内容
              let responseText = data.response || '抱歉，未能获取到AI回复，请重新提问。';
              console.log('[DEBUG] WebSocket响应内容:', responseText);
              
              // 尝试解析响应内容，处理可能的JSON格式
              try {
                // 检查是否是JSON格式
                if (responseText.startsWith('{') && responseText.includes('"response"')) {
                  console.log('[DEBUG] WebSocket响应是JSON格式，提取response字段');
                  const parsedResponse = JSON.parse(responseText);
                  // 提取response字段
                  if (parsedResponse.response) {
                    responseText = parsedResponse.response;
                    // console.log('[DEBUG] 提取后的response:', responseText);
                  }
                }
                
                // 替换转义字符
                responseText = responseText.replace(/\\n/g, '\n');
                // console.log('[DEBUG] 替换转义字符后的响应:', responseText);
                
                // 过滤掉thinking部分
                if (responseText.includes('"thinking"')) {
                  console.log('[DEBUG] WebSocket响应包含thinking部分，过滤掉');
                  const thinkingIndex = responseText.indexOf('"thinking"');
                  responseText = responseText.substring(0, thinkingIndex).trim();
                  // console.log('[DEBUG] 过滤后的响应:', responseText);
                }
                
                // 移除可能的JSON结束符
                responseText = responseText.replace(/,"done":true.*$/s, '').trim();
                // console.log('[DEBUG] 移除JSON结束符后的响应:', responseText);
              } catch (error) {
                console.error('[DEBUG] 解析WebSocket响应内容失败:', error);
                // 解析失败时，直接使用原始响应
                responseText = data.response || '抱歉，未能获取到AI回复，请重新提问。';
              }
              
              // 更新消息为AI回复
              this.messages[thinkingMessageIndex] = {
                type: 'ai',
                text: responseText,
                isThinking: false
              };
              this.isLoading = false;
              this.isGenerating = false;
              this.generationTaskId = null;
              this.saveGenerationState();
              this.scrollToBottom();
              
              // 停止轮询，避免WebSocket和轮询同时更新导致乱码
              console.log('[DEBUG] WebSocket已收到消息，停止轮询');
            }
          }
        } catch (error) {
          console.error('[DEBUG] 解析WebSocket消息失败:', error);
          // 解析失败时，直接显示错误信息
          const thinkingMessageIndex = this.messages.findIndex(msg => msg.isThinking);
          if (thinkingMessageIndex !== -1) {
            this.messages[thinkingMessageIndex] = {
              type: 'ai',
              text: '抱歉，WebSocket消息解析失败，请重新提问。',
              isThinking: false
            };
            this.isLoading = false;
            this.isGenerating = false;
            this.generationTaskId = null;
            this.saveGenerationState();
            this.scrollToBottom();
          }
        }
      };
      
      this.ws.onclose = () => {
        console.log('[DEBUG] WebSocket连接已关闭');
      };
      
      this.ws.onerror = (error) => {
        console.error('[DEBUG] WebSocket错误:', error);
      };
    }
  }
};
</script>

<style scoped>
.ai-chat-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  min-height: 80vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, 
    rgba(26, 10, 46, 0.85) 0%, 
    rgba(45, 27, 78, 0.85) 50%, 
    rgba(191, 149, 63, 0.7) 100%
  );
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 182, 193, 0.3);
  border-radius: 10px;
  box-shadow: 0 4px 20px rgba(155, 89, 182, 0.3);
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chat-title {
  color: #bf953f;
  font-size: 24px;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
  text-shadow: 0 0 10px rgba(191, 149, 63, 0.5);
  margin: 0;
}

.clear-button {
  padding: 6px 12px;
  background-color: rgba(255, 99, 71, 0.15);
  border: 1px solid rgba(255, 99, 71, 0.3);
  border-radius: 4px;
  color: #ff6347;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.clear-button:hover {
  background-color: rgba(255, 99, 71, 0.3);
  border-color: rgba(255, 99, 71, 0.5);
  transform: translateY(-2px);
  box-shadow: 0 4px 10px rgba(255, 99, 71, 0.2);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: rgba(20, 20, 20, 0.8);
  border: 1px solid rgba(191, 149, 63, 0.1);
  border-radius: 10px;
  margin-bottom: 20px;
  box-shadow: inset 0 0 10px rgba(0, 0, 0, 0.3);
}

.message {
  margin-bottom: 15px;
  display: flex;
}

.user-message {
  justify-content: flex-end;
}

.ai-message {
  justify-content: flex-start;
}

.message-content {
  max-width: 70%;
  min-width: 60px;
  width: fit-content;
  padding: 12px 18px;
  border-radius: 18px;
  line-height: 1.5;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 14px;
}

.user-message .message-content {
  background-color: rgba(33, 150, 243, 0.2);
  border: 1px solid rgba(33, 150, 243, 0.3);
  color: #e3f2fd;
  border-bottom-right-radius: 4px;
  white-space: normal;
  word-break: normal;
  overflow-wrap: break-word;
  writing-mode: horizontal-tb;
  text-orientation: mixed;
  font-family: 'Noto Sans SC', 'Microsoft YaHei', sans-serif;
  display: inline-block;
  min-width: fit-content;
}

.ai-message .message-content {
  background-color: rgba(241, 241, 241, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.2);
  color: #f5f5f5;
  border-bottom-left-radius: 4px;
}

.message-text {
  word-wrap: break-word;
  white-space: pre-wrap;
  word-break: break-all;
}

.quick-questions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 0 20px;
  margin-bottom: 15px;
}

.quick-question-btn {
  padding: 8px 16px;
  background-color: rgba(191, 149, 63, 0.15);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  color: #bf953f;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.quick-question-btn:hover {
  background-color: rgba(191, 149, 63, 0.3);
  border-color: rgba(191, 149, 63, 0.5);
  transform: translateY(-2px);
  box-shadow: 0 4px 10px rgba(191, 149, 63, 0.2);
}

.chat-input-area {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.text-input {
  display: flex;
  gap: 10px;
  padding: 0 20px;
}

.text-input input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  font-size: 14px;
  outline: none;
  transition: all 0.3s ease;
  background-color: rgba(30, 30, 40, 0.8);
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
}

.text-input input:focus {
  border-color: rgba(191, 149, 63, 0.6);
  box-shadow: 0 0 10px rgba(191, 149, 63, 0.3);
}

.send-button {
  padding: 12px 16px;
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  font-weight: bold;
}

.send-button:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: scale(1.05);
  box-shadow: 0 4px 15px rgba(191, 149, 63, 0.4);
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: rgba(30, 30, 40, 0.8);
  border-radius: 10px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(191, 149, 63, 0.5);
  border-radius: 10px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: rgba(191, 149, 63, 0.8);
}

/* 加载状态指示器样式 */
.loading-indicator {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 15px 20px;
  margin-top: 10px;
}

.loading-dots {
  display: flex;
  gap: 4px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background-color: #bf953f;
  border-radius: 50%;
  animation: loadingBounce 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

.loading-text {
  color: #bf953f;
  font-size: 14px;
  font-family: 'ZCOOL XiaoWei', serif;
}

@keyframes loadingBounce {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .ai-chat-container {
    padding: 10px;
    margin: 10px;
  }
  
  .chat-messages {
    padding: 15px;
  }
  
  .message-content {
    max-width: 85%;
    font-size: 13px;
  }
  
  .quick-questions {
    padding: 0 15px;
  }
  
  .text-input {
    padding: 0 15px;
  }
}
</style>