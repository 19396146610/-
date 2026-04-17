import { defineStore } from 'pinia';

export const useCartStore = defineStore('cart', {
  state: () => ({
    items: [],
  }),
  getters: {
    totalPrice: (state) => {
      return state.items.reduce((total, item) => total + item.price * (item.quantity || 1), 0);
    },
    totalQuantity: (state) => {
      return state.items.reduce((total, item) => total + (item.quantity || 1), 0);
    },
  },
  actions: {
    addItem(item) {
      const existingItem = this.items.find(i => i.id === item.id);
      if (existingItem) {
        existingItem.quantity += 1;
      } else {
        this.items.push({ ...item, quantity: 1 });
      }
      this.saveToLocalStorage();
    },
    removeItem(index) {
      this.items.splice(index, 1);
      this.saveToLocalStorage();
    },
    updateQuantity(index, quantity) {
      if (quantity > 0) {
        this.items[index].quantity = quantity;
      } else {
        this.removeItem(index);
      }
      this.saveToLocalStorage();
    },
    clearCart() {
      this.items = [];
      this.saveToLocalStorage();
    },
    saveToLocalStorage() {
      localStorage.setItem('cart', JSON.stringify(this.items));
    },
    loadFromLocalStorage() {
      const cartItems = JSON.parse(localStorage.getItem('cart') || '[]');
      this.items = cartItems;
    },
  },
});