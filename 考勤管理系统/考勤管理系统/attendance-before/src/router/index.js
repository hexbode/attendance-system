import { createRouter, createWebHistory } from 'vue-router'

const routes = [{
        path: '/login',
        name: 'Login',
        component: () =>
            import ('../views/Login.vue'),
        meta: { title: '登录' },
    },
    {
        path: '/',
        component: () =>
            import ('../layout/Layout.vue'),
        redirect: '/dashboard',
        children: [{
                path: 'dashboard',
                name: 'Dashboard',
                component: () =>
                    import ('../views/Dashboard.vue'),
                meta: { title: '首页' },
            },
            {
                path: 'attandence',
                name: 'Attandence',
                component: () =>
                    import ('../views/Attandence.vue'),
                meta: { title: '考勤管理' },
            },
            {
                path: 'employee',
                name: 'Employee',
                component: () =>
                    import ('../views/Employee.vue'),
                meta: { title: '员工管理' },
            },
            {
                path: 'department',
                name: 'Department',
                component: () =>
                    import ('../views/Department.vue'),
                meta: { title: '部门管理' },
            },
        ],
    },
]

const router = createRouter({
    history: createWebHistory(),
    routes,
})

// 简单登录守卫：无 token 一律回登录页
// router.beforeEach((to, from, next) => {
//         const token = localStorage.getItem('token')
//         if (to.path !== '/login' && !token) {
//             next('/login')
//         } else if (to.path === '/login' && token) {
//             next('/dashboard')
//         } else {
//             next()
//         }
//     })
// 登录守卫：无 token 一律回登录页；已登录再访问 /login 直接进首页
router.beforeEach((to) => {
    const token = localStorage.getItem('token')
    if (to.path !== '/login' && !token) return '/login'
    if (to.path === '/login' && token) return '/dashboard'
})


export default router