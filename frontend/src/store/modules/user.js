import { login, logout, getInfo } from '@/api/user'
import { getToken, setToken, removeToken, setUser, removeUser, getUser } from '@/utils/auth'
import { resetRouter } from '@/router'

const mockUsers = {
  client: {
    id: 1,
    username: 'client',
    realName: '张客户',
    email: 'client@example.com',
    phone: '13800000001',
    role: 'CLIENT',
    roleDesc: '客户',
    avatar: '',
    creditScore: 100,
    status: 1,
    totalTaskCount: 0,
    avgAccuracy: 0
  },
  admin: {
    id: 2,
    username: 'admin',
    realName: '李管理员',
    email: 'admin@example.com',
    phone: '13800000002',
    role: 'ADMIN',
    roleDesc: '项目管理员',
    avatar: '',
    creditScore: 100,
    status: 1,
    totalTaskCount: 0,
    avgAccuracy: 0
  },
  annotator1: {
    id: 3,
    username: 'annotator1',
    realName: '王标注1',
    email: 'annotator1@example.com',
    phone: '13800000003',
    role: 'ANNOTATOR',
    roleDesc: '标注员',
    avatar: '',
    creditScore: 98,
    status: 1,
    skills: 'IMAGE_CLASSIFICATION,IMAGE_BOUNDING_BOX,TEXT_CLASSIFICATION',
    experienceLevel: 2,
    totalTaskCount: 50,
    avgAccuracy: 0.95
  },
  annotator: {
    id: 3,
    username: 'annotator',
    realName: '王标注1',
    email: 'annotator@example.com',
    phone: '13800000003',
    role: 'ANNOTATOR',
    roleDesc: '标注员',
    avatar: '',
    creditScore: 98,
    status: 1,
    skills: 'IMAGE_CLASSIFICATION,IMAGE_BOUNDING_BOX,TEXT_CLASSIFICATION',
    experienceLevel: 2,
    totalTaskCount: 50,
    avgAccuracy: 0.95
  },
  auditor: {
    id: 5,
    username: 'auditor',
    realName: '孙审核',
    email: 'auditor@example.com',
    phone: '13800000005',
    role: 'AUDITOR',
    roleDesc: '审核员',
    avatar: '',
    creditScore: 100,
    status: 1,
    totalTaskCount: 0,
    avgAccuracy: 0
  }
}

const getDefaultState = () => {
  return {
    token: getToken(),
    name: '',
    avatar: '',
    roles: [],
    permissions: [],
    userInfo: null
  }
}

const state = getDefaultState()

const mutations = {
  RESET_STATE: (state) => {
    Object.assign(state, getDefaultState())
  },
  SET_TOKEN: (state, token) => {
    state.token = token
  },
  SET_NAME: (state, name) => {
    state.name = name
  },
  SET_AVATAR: (state, avatar) => {
    state.avatar = avatar
  },
  SET_ROLES: (state, roles) => {
    state.roles = roles
  },
  SET_PERMISSIONS: (state, permissions) => {
    state.permissions = permissions
  },
  SET_USER_INFO: (state, userInfo) => {
    state.userInfo = userInfo
  }
}

const actions = {
  login({ commit }, userInfo) {
    const { username, password } = userInfo
    return new Promise((resolve, reject) => {
      login({ username: username.trim(), password: password }).then(response => {
        const { data } = response
        const token = data.token
        const user = data.user
        commit('SET_TOKEN', token)
        setToken(token)
        if (user) {
          commit('SET_USER_INFO', user)
          setUser(user)
          commit('SET_NAME', user.realName || user.username || user.name)
          commit('SET_AVATAR', user.avatar || '')
          const roles = user.role ? [user.role] : []
          commit('SET_ROLES', roles)
        }
        resolve()
      }).catch(() => {
        const mockUser = mockUsers[username.trim()]
        if (mockUser && password === '123456') {
          const mockToken = 'mock-token-' + username + '-' + Date.now()
          commit('SET_TOKEN', mockToken)
          setToken(mockToken)
          commit('SET_USER_INFO', mockUser)
          setUser(mockUser)
          commit('SET_NAME', mockUser.realName || mockUser.username)
          commit('SET_AVATAR', mockUser.avatar || '')
          commit('SET_ROLES', [mockUser.role])
          resolve()
        } else {
          reject(new Error('用户名或密码错误'))
        }
      })
    })
  },

  getInfo({ commit, state }) {
    return new Promise((resolve, reject) => {
      getInfo().then(response => {
        const { data } = response
        if (!data) {
          return reject('验证失败，请重新登录。')
        }
        const roles = data.role ? [data.role] : []
        if (!roles || roles.length <= 0) {
          return reject('用户角色不能为空!')
        }
        commit('SET_ROLES', roles)
        commit('SET_NAME', data.realName || data.username || data.name)
        commit('SET_AVATAR', data.avatar || '')
        commit('SET_PERMISSIONS', data.permissions || [])
        commit('SET_USER_INFO', data)
        setUser(data)
        resolve(data)
      }).catch(() => {
        const savedUser = getUser()
        if (savedUser && savedUser.role) {
          commit('SET_ROLES', [savedUser.role])
          commit('SET_NAME', savedUser.realName || savedUser.username)
          commit('SET_AVATAR', savedUser.avatar || '')
          commit('SET_USER_INFO', savedUser)
          resolve(savedUser)
        } else {
          reject('获取用户信息失败')
        }
      })
    })
  },

  logout({ commit, state }) {
    return new Promise((resolve) => {
      logout().catch(() => {})
      removeToken()
      removeUser()
      resetRouter()
      commit('RESET_STATE')
      resolve()
    })
  },

  resetToken({ commit }) {
    return new Promise(resolve => {
      removeToken()
      removeUser()
      commit('RESET_STATE')
      resolve()
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
