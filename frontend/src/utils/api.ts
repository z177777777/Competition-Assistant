import axios from 'axios'

// use relative path so Vite proxy can forward to backend/mock
const api = axios.create({ baseURL: '/api', timeout: 5000 })

export default api
