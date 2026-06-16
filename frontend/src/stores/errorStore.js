import { defineStore } from 'pinia';

export const useErrorStore = defineStore('error', {
  state: () => ({
    errors: [],
    isError: false,
    errorMessage: '',
    errorType: '', // 错误类型：network, server, client
    errorDetails: null
  }),
  
  getters: {
    hasError: (state) => state.isError,
    errorMessages: (state) => state.errors,
    currentErrorMessage: (state) => state.errorMessage,
    currentErrorType: (state) => state.errorType,
    currentErrorDetails: (state) => state.errorDetails
  },
  
  actions: {
    addError(error, type = 'client', details = null) {
      const errorObj = {
        message: error.message || '发生错误',
        type,
        details,
        timestamp: Date.now()
      };
      this.errors.push(errorObj);
      this.isError = true;
      this.errorMessage = errorObj.message;
      this.errorType = type;
      this.errorDetails = details;
      
      // 限制错误记录数量
      if (this.errors.length > 10) {
        this.errors = this.errors.slice(-10);
      }
    },
    
    clearError() {
      this.errors = [];
      this.isError = false;
      this.errorMessage = '';
      this.errorType = '';
      this.errorDetails = null;
    },
    
    setErrorMessage(message, type = 'client', details = null) {
      this.errorMessage = message;
      this.errorType = type;
      this.errorDetails = details;
      this.isError = true;
      
      // 添加到错误记录
      this.addError({ message }, type, details);
    },
    
    // 处理网络错误
    handleNetworkError(error) {
      this.addError(
        error,
        'network',
        { status: error.status, url: error.url }
      );
    },
    
    // 处理服务器错误
    handleServerError(error) {
      this.addError(
        error,
        'server',
        { status: error.status, message: error.message }
      );
    }
  }
});