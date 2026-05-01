import { defineStore } from 'pinia';

export const useAdminStore = defineStore('admin', {
  state: () => ({
    loggedIn: !!localStorage.getItem('adminToken'),
    name: localStorage.getItem('adminName') || '运营管理员'
  }),
  actions: {
    login(payload: { name: string; token: string }) {
      this.loggedIn = true;
      this.name = payload.name || '运营管理员';
      localStorage.setItem('adminToken', payload.token);
      localStorage.setItem('adminName', this.name);
    },
    logout() {
      this.loggedIn = false;
      this.name = '运营管理员';
      localStorage.removeItem('adminToken');
      localStorage.removeItem('adminName');
    }
  }
});
