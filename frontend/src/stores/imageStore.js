import { defineStore } from 'pinia';
import localStorageService from '../services/localStorageService';

export const useImageStore = defineStore('image', {
  state: () => ({
    images: [],
    loading: false,
    error: false,
    imageErrors: {},
    imageViewerVisible: false,
    selectedImageUrl: '',
    selectedImageAlt: '',
    selectedImageName: '',
    selectedImageDescription: ''
  }),
  
  getters: {
    allImages: (state) => state.images,
    isLoading: (state) => state.loading,
    hasError: (state) => state.error,
    isImageViewerVisible: (state) => state.imageViewerVisible,
    currentSelectedImage: (state) => ({
      url: state.selectedImageUrl,
      alt: state.selectedImageAlt,
      name: state.selectedImageName,
      description: state.selectedImageDescription
    })
  },
  
  actions: {
    async loadImages() {
      this.loading = true;
      this.error = false;
      this.images = [];
      
      try {
        // 尝试从后端加载数据
        const timestamp = new Date().getTime();
        let url = '/api/douyin/images';
        url += '?t=' + timestamp;
        
        await new Promise((resolve, reject) => {
          const eventSource = new EventSource(url);
          
          eventSource.onmessage = (event) => {
            try {
              const imageData = JSON.parse(event.data);
              if (imageData && imageData.url) {
                this.images.push(imageData.url);
                if (this.images.length === 1) {
                  this.loading = false;
                }
              }
            } catch (error) {
            }
          };
          
          eventSource.addEventListener('end', (event) => {
            eventSource.close();
            if (this.loading) {
              this.loading = false;
            }
            // 保存到本地存储
            localStorageService.storeImages(this.images).catch(err => {
              console.error('保存图片到本地存储失败:', err);
            });
            resolve();
          });
          
          eventSource.onerror = (error) => {
            this.error = true;
            this.loading = false;
            eventSource.close();
            // 尝试从本地存储加载
            this.loadImagesFromLocal().then(() => {
              resolve();
            }).catch(() => {
              reject(error);
            });
          };
        });
      } catch (error) {
        this.error = true;
        this.loading = false;
        // 尝试从本地存储加载
        await this.loadImagesFromLocal();
      }
    },
    
    // 从本地存储加载图片
    async loadImagesFromLocal() {
      try {
        const localImages = await localStorageService.getImages();
        if (localImages && localImages.length > 0) {
          this.images = localImages;
          this.error = false;
          this.loading = false;
        }
      } catch (error) {
        console.error('从本地存储加载图片失败:', error);
      }
    },
    
    handleImageError(event, index) {
      this.imageErrors = {
        ...this.imageErrors,
        [index]: true
      };
    },
    
    openImageViewer(image, index) {
      this.selectedImageUrl = image;
      this.selectedImageAlt = '中国服饰图片 ' + index;
      this.selectedImageName = '中国服饰图片 ' + (index + 1);
      this.selectedImageDescription = '';
      this.imageViewerVisible = true;
    },
    
    closeImageViewer() {
      this.imageViewerVisible = false;
      this.selectedImageUrl = '';
      this.selectedImageAlt = '';
      this.selectedImageName = '';
      this.selectedImageDescription = '';
    }
  }
});