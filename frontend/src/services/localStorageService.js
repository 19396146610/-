// 本地存储服务，使用IndexedDB存储数据

class LocalStorageService {
  constructor() {
    this.dbName = 'ChineseCostumeEvolution';
    this.dbVersion = 1;
    this.db = null;
  }

  // 初始化数据库
  async init() {
    return new Promise((resolve, reject) => {
      const request = indexedDB.open(this.dbName, this.dbVersion);

      request.onerror = (event) => {
        console.error('IndexedDB初始化失败:', event.target.error);
        reject(event.target.error);
      };

      request.onsuccess = (event) => {
        this.db = event.target.result;
        resolve(this.db);
      };

      request.onupgradeneeded = (event) => {
        const db = event.target.result;

        // 创建视频存储
        if (!db.objectStoreNames.contains('videos')) {
          db.createObjectStore('videos', { keyPath: 'videoId' });
        }

        // 创建图片存储
        if (!db.objectStoreNames.contains('images')) {
          db.createObjectStore('images', { autoIncrement: true });
        }

        // 创建播放历史存储
        if (!db.objectStoreNames.contains('playHistory')) {
          db.createObjectStore('playHistory', { autoIncrement: true });
        }

        // 创建收藏存储
        if (!db.objectStoreNames.contains('favorites')) {
          db.createObjectStore('favorites', { keyPath: 'id' });
        }
      };
    });
  }

  // 存储视频数据
  async storeVideos(videos) {
    if (!this.db) {
      await this.init();
    }

    return new Promise((resolve, reject) => {
      const transaction = this.db.transaction(['videos'], 'readwrite');
      const store = transaction.objectStore('videos');

      videos.forEach(video => {
        // 确保视频对象是可序列化的
        const serializableVideo = JSON.parse(JSON.stringify(video));
        store.put(serializableVideo);
      });

      transaction.oncomplete = () => {
        resolve();
      };

      transaction.onerror = (event) => {
        reject(event.target.error);
      };
    });
  }

  // 存储图片数据
  async storeImages(images) {
    if (!this.db) {
      await this.init();
    }

    return new Promise((resolve, reject) => {
      const transaction = this.db.transaction(['images'], 'readwrite');
      const store = transaction.objectStore('images');

      images.forEach(image => {
        store.put({ url: image, timestamp: Date.now() });
      });

      transaction.oncomplete = () => {
        resolve();
      };

      transaction.onerror = (event) => {
        reject(event.target.error);
      };
    });
  }

  // 获取所有视频
  async getVideos() {
    if (!this.db) {
      await this.init();
    }

    return new Promise((resolve, reject) => {
      const transaction = this.db.transaction(['videos'], 'readonly');
      const store = transaction.objectStore('videos');
      const request = store.getAll();

      request.onsuccess = () => {
        resolve(request.result);
      };

      request.onerror = (event) => {
        reject(event.target.error);
      };
    });
  }

  // 获取所有图片
  async getImages() {
    if (!this.db) {
      await this.init();
    }

    return new Promise((resolve, reject) => {
      const transaction = this.db.transaction(['images'], 'readonly');
      const store = transaction.objectStore('images');
      const request = store.getAll();

      request.onsuccess = () => {
        const images = request.result.map(item => item.url);
        resolve(images);
      };

      request.onerror = (event) => {
        reject(event.target.error);
      };
    });
  }

  // 清除过期数据
  async cleanupExpiredData(days = 7) {
    if (!this.db) {
      await this.init();
    }

    const cutoffTime = Date.now() - (days * 24 * 60 * 60 * 1000);

    // 清除过期图片
    const imageTransaction = this.db.transaction(['images'], 'readwrite');
    const imageStore = imageTransaction.objectStore('images');
    const imageRequest = imageStore.getAll();

    imageRequest.onsuccess = () => {
      const images = imageRequest.result;
      images.forEach(image => {
        if (image.timestamp < cutoffTime) {
          imageStore.delete(image.id);
        }
      });
    };

    // 清除过期播放历史
    const historyTransaction = this.db.transaction(['playHistory'], 'readwrite');
    const historyStore = historyTransaction.objectStore('playHistory');
    const historyRequest = historyStore.getAll();

    historyRequest.onsuccess = () => {
      const history = historyRequest.result;
      history.forEach(item => {
        if (item.timestamp < cutoffTime) {
          historyStore.delete(item.id);
        }
      });
    };
  }

  // 清空所有数据
  async clearAll() {
    if (!this.db) {
      await this.init();
    }

    return new Promise((resolve, reject) => {
      const stores = ['videos', 'images', 'playHistory', 'favorites'];
      const transaction = this.db.transaction(stores, 'readwrite');

      stores.forEach(storeName => {
        const store = transaction.objectStore(storeName);
        store.clear();
      });

      transaction.oncomplete = () => {
        resolve();
      };

      transaction.onerror = (event) => {
        reject(event.target.error);
      };
    });
  }
}

export default new LocalStorageService();