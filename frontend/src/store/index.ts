import { defineStore } from 'pinia'


import api from '../utils/api'





export const useUserStore = defineStore('user', {


  state: () => ({


    token: localStorage.getItem('token') || '',


    user: JSON.parse(localStorage.getItem('user') || 'null') as any


  }),


  actions: {


    // Real API Login
    async login(credentials: any) {
      try {
        const res = await api.post('/auth/login', credentials)
        
        if (res.data.status && res.data.status !== 'ok') {
            const error: any = new Error(res.data.message || 'Login failed')
            error.response = { data: { message: res.data.message } } // Mock axios error structure
            throw error
        }

        const token = res.data.token
        const user = res.data.user
        
        if (!token || !user) {
             throw new Error('Invalid server response')
        }
        
        this.setSession(user, token)
        return true
      } catch (e) {
        throw e
      }
    },


    // Manual Session Set (for Mock Login in components)


    setSession(user: any, token: string) {


      this.token = token


      this.user = user


      localStorage.setItem('token', token)


      localStorage.setItem('user', JSON.stringify(user))


    },


    logout() {


      this.token = ''


      this.user = null


      localStorage.removeItem('token')


      localStorage.removeItem('user')


    }


  }


})


